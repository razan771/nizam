package com.nizam.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

enum class DhikrCategory(val titleAr: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    SLEEP("أذكار النوم"),
    GENERAL("تسبيح وذكر عام")
}

@Entity(tableName = "dhikr_items")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: DhikrCategory,
    val text: String,
    val benefitNote: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val lastResetEpochDay: Long = 0
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDateEpochDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "savings_transactions",
    foreignKeys = [
        ForeignKey(
            entity = SavingsGoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId")]
)
data class SavingsTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class HabitType(val labelAr: String) {
    BUILD_GOOD("اكتساب عادة طيبة"),
    QUIT_BAD("ترك عادة مشتتة")
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: HabitType,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastEvaluatedEpochDay: Long = -1L,
    val isActive: Boolean = true
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateEpochDay: Long,
    val keptHabit: Boolean
)

@Entity(tableName = "health_logs")
data class HealthLogEntity(
    @PrimaryKey val dateEpochDay: Long,
    val waterCups: Int = 0,
    val sleepHours: Float = 7.0f,
    val walkedMinutes: Int = 0,
    val lateNightWarningsCount: Int = 0,
    val screenMinutesBeforeSleep: Int = 0
)

@Entity(tableName = "voice_alarms")
data class VoiceAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rawText: String,
    val spokenMessage: String,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val nextTriggerMillis: Long,
    val scheduledDateEpochDay: Long? = null,
    @ColumnInfo(defaultValue = "'ONCE'")
    val repeatMode: String = "ONCE",
    @ColumnInfo(defaultValue = "''")
    val repeatDaysOfWeek: String = "",
    val audioFilePath: String? = null,
    val audioGenerationError: String? = null
)

enum class CareCategory(val titleAr: String) {
    FITRAH("سنن الفطرة"),
    SELF_CARE("العناية الشخصية")
}

@Entity(tableName = "personal_care_items")
data class PersonalCareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: CareCategory,
    val frequencyDays: Int = 1,
    val lastDoneAt: Long = 0L
)
