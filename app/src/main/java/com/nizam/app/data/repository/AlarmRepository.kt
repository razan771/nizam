package com.nizam.app.data.repository

import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.AlarmRepeatMode
import com.nizam.app.core.util.ArabicTextFormatter
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.dao.PersonalDao
import com.nizam.app.data.local.entity.VoiceAlarmEntity
import com.nizam.app.notification.VoiceAlarmScheduler
import com.nizam.app.notification.VoiceGenerationRequest
import com.nizam.app.notification.VoiceGenerator
import kotlinx.coroutines.flow.Flow

class AlarmRepository(
    private val personalDao: PersonalDao,
    private val contextRepository: ContextRepository,
    private val aspectsRepository: AspectsRepository,
    private val alarmScheduler: VoiceAlarmScheduler,
    private val voiceGenerator: VoiceGenerator
) {
    fun observeAlarms(): Flow<List<VoiceAlarmEntity>> = personalDao.observeAlarms()

    suspend fun createVoiceAlarm(
        rawText: String,
        scheduledDateEpochDay: Long,
        hour: Int,
        minute: Int,
        repeatMode: AlarmRepeatMode,
        repeatDaysOfWeek: Set<Int>
    ): VoiceAlarmEntity {
        val profile = contextRepository.getProfile()
        val spoken = ArabicTextFormatter.buildVoiceAlarmMessage(
            userName = profile.name,
            salutation = profile.salutation,
            gender = profile.grammaticalGender,
            rawTaskText = rawText
        )
        val triggerMillis = DateTimeUtils.nextAlarmOccurrenceMillis(
            scheduledDateEpochDay = scheduledDateEpochDay,
            hour = hour,
            minute = minute,
            repeatMode = repeatMode,
            repeatDaysOfWeek = repeatDaysOfWeek
        )
        require(repeatMode != AlarmRepeatMode.ONCE || triggerMillis > System.currentTimeMillis()) {
            "يجب اختيار موعد مستقبلي للمنبه."
        }
        val entity = VoiceAlarmEntity(
            rawText = rawText.trim(),
            spokenMessage = spoken,
            hour = hour,
            minute = minute,
            isEnabled = true,
            nextTriggerMillis = triggerMillis,
            scheduledDateEpochDay = scheduledDateEpochDay,
            repeatMode = repeatMode.name,
            repeatDaysOfWeek = repeatDaysOfWeek.sorted().joinToString(",")
        )
        val newId = personalDao.insertAlarm(entity)
        val generated = voiceGenerator.generate(
            VoiceGenerationRequest(
                alarmId = newId,
                recipientName = profile.salutation.ifBlank { profile.name },
                promptOrText = spoken,
                locale = "ar",
                styleHint = "هادئ وودود"
            )
        )
        val saved = entity.copy(
            id = newId,
            spokenMessage = generated.spokenScript,
            audioFilePath = generated.localAudioUri,
            audioGenerationError = generated.errorMessage
        )
        personalDao.updateAlarm(saved)
        alarmScheduler.schedule(saved)
        aspectsRepository.recordProgress(LifeAspect.PERSONAL, addUnits = 1, targetUnits = 2)
        return saved
    }

    suspend fun toggleAlarm(alarm: VoiceAlarmEntity, enabled: Boolean) {
        val updated = if (enabled) {
            alarm.copy(
                isEnabled = true,
                nextTriggerMillis = nextTriggerMillis(alarm)
            )
        } else {
            alarm.copy(isEnabled = false)
        }
        personalDao.updateAlarm(updated)
        if (enabled) alarmScheduler.schedule(updated) else alarmScheduler.cancel(updated.id)
    }

    suspend fun deleteAlarm(alarm: VoiceAlarmEntity) {
        alarmScheduler.cancel(alarm.id)
        personalDao.deleteAlarm(alarm)
    }

    suspend fun rescheduleAllEnabled() {
        personalDao.getEnabledAlarms().forEach { alarm ->
            if (AlarmRepeatMode.fromStoredValue(alarm.repeatMode) == AlarmRepeatMode.ONCE &&
                alarm.nextTriggerMillis <= System.currentTimeMillis()
            ) {
                personalDao.updateAlarm(alarm.copy(isEnabled = false))
            } else {
                val updated = alarm.copy(nextTriggerMillis = nextTriggerMillis(alarm))
                personalDao.updateAlarm(updated)
                alarmScheduler.schedule(updated)
            }
        }
    }

    suspend fun onAlarmTriggered(alarmId: Long) {
        val alarm = personalDao.getAlarmById(alarmId) ?: return
        if (!alarm.isEnabled) return
        if (AlarmRepeatMode.fromStoredValue(alarm.repeatMode) == AlarmRepeatMode.ONCE) {
            personalDao.updateAlarm(alarm.copy(isEnabled = false))
            return
        }
        val next = DateTimeUtils.nextAlarmOccurrenceMillis(
            scheduledDateEpochDay = alarm.scheduledDateEpochDay ?: DateTimeUtils.currentEpochDay(),
            hour = alarm.hour,
            minute = alarm.minute,
            repeatMode = AlarmRepeatMode.fromStoredValue(alarm.repeatMode),
            repeatDaysOfWeek = alarm.repeatDaysOfWeek.parseWeekdays(),
            nowMillis = System.currentTimeMillis() + 1_000L
        )
        val updated = alarm.copy(nextTriggerMillis = next)
        personalDao.updateAlarm(updated)
        alarmScheduler.schedule(updated)
    }

    private fun nextTriggerMillis(alarm: VoiceAlarmEntity): Long =
        DateTimeUtils.nextAlarmOccurrenceMillis(
            scheduledDateEpochDay = alarm.scheduledDateEpochDay ?: DateTimeUtils.currentEpochDay(),
            hour = alarm.hour,
            minute = alarm.minute,
            repeatMode = AlarmRepeatMode.fromStoredValue(alarm.repeatMode),
            repeatDaysOfWeek = alarm.repeatDaysOfWeek.parseWeekdays()
        )

    private fun String.parseWeekdays(): Set<Int> =
        split(',').mapNotNull { it.toIntOrNull()?.takeIf { day -> day in 1..7 } }.toSet()
}
