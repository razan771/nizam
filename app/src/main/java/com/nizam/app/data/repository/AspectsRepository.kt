package com.nizam.app.data.repository

import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.NizamDatabase
import com.nizam.app.data.local.entity.AspectActivityEntity
import com.nizam.app.data.local.entity.AspectAssessmentEntity
import com.nizam.app.data.local.entity.CulturalNoteEntity
import com.nizam.app.data.local.entity.DhikrCategory
import com.nizam.app.data.local.entity.DhikrEntity
import com.nizam.app.data.local.entity.GratitudeEntryEntity
import com.nizam.app.data.local.entity.HabitEntity
import com.nizam.app.data.local.entity.HabitLogEntity
import com.nizam.app.data.local.entity.HabitType
import com.nizam.app.data.local.entity.HealthLogEntity
import com.nizam.app.data.local.entity.PersonalCareEntity
import com.nizam.app.data.local.entity.ReadingItemEntity
import com.nizam.app.data.local.entity.SavingsGoalEntity
import com.nizam.app.data.local.entity.SavingsTransactionEntity
import com.nizam.app.data.local.entity.SocialEventEntity
import com.nizam.app.data.local.entity.SocialRelationType
import com.nizam.app.data.system.CalendarContractDataSource
import com.nizam.app.domain.engine.BalanceSummary
import com.nizam.app.domain.engine.BalanceWheelCalculator
import com.nizam.app.domain.engine.AspectAssessmentUpdater
import com.nizam.app.domain.engine.HabitStreakCalculator
import com.nizam.app.domain.engine.SavingsGoalCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class AspectsRepository(
    private val db: NizamDatabase,
    private val calendarDataSource: CalendarContractDataSource,
    private val onWidgetStateChanged: suspend () -> Unit
) {
    private val activityDao = db.aspectActivityDao()
    private val assessmentDao = db.aspectAssessmentDao()
    private val dhikrDao = db.dhikrDao()
    private val savingsDao = db.savingsDao()
    private val habitDao = db.habitDao()
    private val healthDao = db.healthDao()
    private val personalDao = db.personalDao()
    private val socialDao = db.socialDao()
    private val emotionalDao = db.emotionalDao()
    private val culturalDao = db.culturalDao()

    fun observeBalanceSummary(): Flow<BalanceSummary> {
        val today = DateTimeUtils.currentEpochDay()
        return combine(
            activityDao.observeDayActivities(today),
            assessmentDao.observeAll()
        ) { activities, assessments ->
            BalanceWheelCalculator.calculate(
                activities,
                assessments.associate { it.aspect to it.score }
            )
        }
    }

    suspend fun getBalanceSummary(): BalanceSummary {
        val today = DateTimeUtils.currentEpochDay()
        val scores = assessmentDao.getAll().associate { it.aspect to it.score }
        return BalanceWheelCalculator.calculate(activityDao.getDayActivities(today), scores)
    }

    fun observeAspectScores(): Flow<Map<LifeAspect, Int>> =
        assessmentDao.observeAll().map { assessments ->
            assessments.associate { it.aspect to it.score }
        }

    suspend fun getAspectScores(): Map<LifeAspect, Int> =
        assessmentDao.getAll().associate { it.aspect to it.score }

    suspend fun setAspectScore(aspect: LifeAspect, score: Int) {
        val existing = assessmentDao.get(aspect) ?: AspectAssessmentEntity(aspect)
        assessmentDao.upsert(existing.copy(score = score.coerceIn(1, 10)))
        onWidgetStateChanged()
    }

    suspend fun recordProgress(aspect: LifeAspect, addUnits: Int = 1, targetUnits: Int = 2) {
        val today = DateTimeUtils.currentEpochDay()
        val existing = activityDao.getActivity(aspect, today)
        val updated = if (existing == null) {
            AspectActivityEntity(
                aspect = aspect,
                dateEpochDay = today,
                completedUnits = addUnits,
                targetUnits = targetUnits,
                lastInteractedAt = System.currentTimeMillis()
            )
        } else {
            existing.copy(
                completedUnits = existing.completedUnits + addUnits,
                targetUnits = maxOf(existing.targetUnits, targetUnits),
                lastInteractedAt = System.currentTimeMillis()
            )
        }
        activityDao.upsert(updated)
        val assessment = assessmentDao.get(aspect) ?: AspectAssessmentEntity(aspect)
        val scoreUpdate = AspectAssessmentUpdater.incrementForActivity(
            score = assessment.score,
            lastActivityIncrementEpochDay = assessment.lastActivityIncrementEpochDay,
            todayEpochDay = today
        )
        if (scoreUpdate != assessment.score ||
            scoreUpdate.lastActivityIncrementEpochDay != assessment.lastActivityIncrementEpochDay
        ) {
            assessmentDao.upsert(
                assessment.copy(
                    score = scoreUpdate.score,
                    lastActivityIncrementEpochDay = scoreUpdate.lastActivityIncrementEpochDay
                )
            )
        }
        onWidgetStateChanged()
    }

    // 1. Religious: Adhkar
    fun observeAdhkar(): Flow<List<DhikrEntity>> = dhikrDao.observeAll()

    suspend fun ensureDailyAdhkarReset() {
        dhikrDao.resetOutdatedCounts(DateTimeUtils.currentEpochDay())
    }

    suspend fun incrementDhikr(item: DhikrEntity) {
        val today = DateTimeUtils.currentEpochDay()
        val baseCount = if (item.lastResetEpochDay < today) 0 else item.currentCount
        val nextCount = (baseCount + 1).coerceAtMost(item.targetCount)
        dhikrDao.update(item.copy(currentCount = nextCount, lastResetEpochDay = today))
        if (nextCount > baseCount) {
            recordProgress(LifeAspect.RELIGIOUS, addUnits = 1, targetUnits = 5)
        }
    }

    suspend fun resetDhikr(item: DhikrEntity) {
        dhikrDao.update(item.copy(currentCount = 0, lastResetEpochDay = DateTimeUtils.currentEpochDay()))
    }

    // 2. Financial: Savings
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>> = savingsDao.observeGoals()
    fun observeTransactions(goalId: Long): Flow<List<SavingsTransactionEntity>> =
        savingsDao.observeTransactions(goalId)

    suspend fun addSavingsGoal(title: String, targetAmount: Double) {
        savingsDao.insertGoal(
            SavingsGoalEntity(title = title.trim(), targetAmount = targetAmount.coerceAtLeast(1.0))
        )
        recordProgress(LifeAspect.FINANCIAL, addUnits = 1, targetUnits = 2)
    }

    suspend fun addDeposit(goalId: Long, amount: Double, note: String) {
        if (amount <= 0.0) return
        val goal = savingsDao.getGoalById(goalId) ?: return
        val progress = SavingsGoalCalculator.applyDeposit(goal.currentAmount, goal.targetAmount, amount)
        savingsDao.updateGoal(goal.copy(currentAmount = progress.currentAmount))
        savingsDao.insertTransaction(
            SavingsTransactionEntity(goalId = goalId, amount = amount, note = note.trim())
        )
        recordProgress(LifeAspect.FINANCIAL, addUnits = 1, targetUnits = 1)
    }

    // 3. Psychological: Habits
    fun observeHabits(): Flow<List<HabitEntity>> = habitDao.observeActiveHabits()
    fun observeTodayHabitLogs(): Flow<List<HabitLogEntity>> =
        habitDao.observeDayLogs(DateTimeUtils.currentEpochDay())

    suspend fun addHabit(title: String, type: HabitType) {
        habitDao.insertHabit(HabitEntity(title = title.trim(), type = type))
    }

    suspend fun evaluateHabitEndOfDay(habitId: Long, keptHabit: Boolean) {
        val today = DateTimeUtils.currentEpochDay()
        val habit = habitDao.getById(habitId) ?: return
        val result = HabitStreakCalculator.evaluateEndOfDay(
            currentStreak = habit.currentStreak,
            bestStreak = habit.bestStreak,
            lastEvaluatedEpochDay = habit.lastEvaluatedEpochDay,
            evaluationEpochDay = today,
            keptHabit = keptHabit
        )
        habitDao.updateHabit(
            habit.copy(
                currentStreak = result.currentStreak,
                bestStreak = result.bestStreak,
                lastEvaluatedEpochDay = result.lastEvaluatedEpochDay
            )
        )
        habitDao.upsertLog(
            HabitLogEntity(habitId = habitId, dateEpochDay = today, keptHabit = keptHabit)
        )
        if (keptHabit) {
            recordProgress(LifeAspect.PSYCHOLOGICAL, addUnits = 1, targetUnits = 1)
        }
    }

    // 4. Health & Sleep
    fun observeTodayHealth(): Flow<HealthLogEntity?> =
        healthDao.observeDayLog(DateTimeUtils.currentEpochDay())

    fun observeRecentHealth(): Flow<List<HealthLogEntity>> = healthDao.observeRecentLogs()

    suspend fun updateHealthLog(
        addWaterCup: Int = 0,
        sleepHours: Float? = null,
        addWalkMinutes: Int = 0,
        lateNightWarningDelta: Int = 0,
        screenMinutesBeforeSleep: Int? = null
    ) {
        val today = DateTimeUtils.currentEpochDay()
        val current = healthDao.getDayLog(today) ?: HealthLogEntity(dateEpochDay = today)
        val updated = current.copy(
            waterCups = (current.waterCups + addWaterCup).coerceAtLeast(0),
            sleepHours = sleepHours ?: current.sleepHours,
            walkedMinutes = (current.walkedMinutes + addWalkMinutes).coerceAtLeast(0),
            lateNightWarningsCount = current.lateNightWarningsCount + lateNightWarningDelta,
            screenMinutesBeforeSleep = screenMinutesBeforeSleep ?: current.screenMinutesBeforeSleep
        )
        healthDao.upsert(updated)
        if (addWaterCup > 0 || sleepHours != null || addWalkMinutes > 0) {
            recordProgress(LifeAspect.HEALTH, addUnits = 1, targetUnits = 3)
        }
    }

    // 5. Personal Care
    fun observeCareItems(): Flow<List<PersonalCareEntity>> = personalDao.observeCareItems()

    suspend fun markCareDone(item: PersonalCareEntity) {
        personalDao.updateCareItem(item.copy(lastDoneAt = System.currentTimeMillis()))
        recordProgress(LifeAspect.PERSONAL, addUnits = 1, targetUnits = 2)
    }

    // 6. Social Events & Optional Calendar Sync
    fun observeSocialEvents(): Flow<List<SocialEventEntity>> = socialDao.observeEvents()

    suspend fun addSocialEvent(
        title: String,
        relationType: SocialRelationType,
        eventDateEpochDay: Long,
        isAnnual: Boolean,
        notes: String,
        syncToCalendar: Boolean
    ) {
        val calEventId = if (syncToCalendar) {
            calendarDataSource.exportSocialEvent(title, notes, eventDateEpochDay)
        } else {
            null
        }
        socialDao.insertEvent(
            SocialEventEntity(
                title = title.trim(),
                relationType = relationType,
                eventDateEpochDay = eventDateEpochDay,
                isAnnual = isAnnual,
                notes = notes.trim(),
                calendarEventId = calEventId
            )
        )
        recordProgress(LifeAspect.SOCIAL, addUnits = 1, targetUnits = 1)
    }

    // 7. Emotional: Gratitude
    fun observeGratitudeEntries(): Flow<List<GratitudeEntryEntity>> = emotionalDao.observeEntries()

    suspend fun addGratitude(content: String, recipientName: String, moodScore: Int) {
        emotionalDao.insertEntry(
            GratitudeEntryEntity(
                content = content.trim(),
                recipientName = recipientName.trim(),
                moodScore = moodScore.coerceIn(1, 5)
            )
        )
        recordProgress(LifeAspect.EMOTIONAL, addUnits = 1, targetUnits = 1)
    }

    // 8. Cultural: Reading & Notes
    fun observeReadings(): Flow<List<ReadingItemEntity>> = culturalDao.observeReadings()
    fun observeCulturalNotes(): Flow<List<CulturalNoteEntity>> = culturalDao.observeNotes()

    suspend fun addReading(title: String, author: String, totalPages: Int) {
        culturalDao.insertReading(
            ReadingItemEntity(
                title = title.trim(),
                author = author.trim(),
                totalPages = totalPages.coerceAtLeast(1)
            )
        )
        recordProgress(LifeAspect.CULTURAL, addUnits = 1, targetUnits = 2)
    }

    suspend fun updateReadingProgress(item: ReadingItemEntity, readPages: Int) {
        val clamped = readPages.coerceIn(0, item.totalPages)
        culturalDao.updateReading(
            item.copy(readPages = clamped, isFinished = clamped >= item.totalPages)
        )
        recordProgress(LifeAspect.CULTURAL, addUnits = 1, targetUnits = 2)
    }

    suspend fun addCulturalNote(ideaText: String, readingItemId: Long? = null) {
        culturalDao.insertNote(CulturalNoteEntity(readingItemId = readingItemId, ideaText = ideaText.trim()))
        recordProgress(LifeAspect.CULTURAL, addUnits = 1, targetUnits = 2)
    }
}
