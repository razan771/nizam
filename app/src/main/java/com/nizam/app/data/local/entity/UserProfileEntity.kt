package com.nizam.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nizam.app.core.model.BusyWindow
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val salutation: String = "",
    val grammaticalGender: GrammaticalGender = GrammaticalGender.FEMALE,
    val maritalStatus: MaritalStatus = MaritalStatus.SINGLE,
    val sleepStartMinute: Int = 23 * 60,
    val sleepEndMinute: Int = 6 * 60 + 30,
    val busyWindows: List<BusyWindow> = emptyList(),
    val energyLevel: Int = 3,
    val stressLevel: Int = 3,
    val aspectPriorities: Map<LifeAspect, Int> = LifeAspect.entries.associateWith { 3 },
    val socialDailyLimitMinutes: Int = 60,
    val lateNightStartMinute: Int = 22 * 60 + 30,
    val monitoredPackages: List<String> = DEFAULT_SOCIAL_PACKAGES,
    val calendarSyncEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false
) {
    companion object {
        val DEFAULT_SOCIAL_PACKAGES = listOf(
            "com.instagram.android",
            "com.zhiliaoapp.musically",
            "com.snapchat.android",
            "com.twitter.android",
            "com.facebook.katana",
            "com.google.android.youtube"
        )
    }
}

@Entity(tableName = "aspect_activity")
data class AspectActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val aspect: LifeAspect,
    val dateEpochDay: Long,
    val completedUnits: Int = 0,
    val targetUnits: Int = 1,
    val lastInteractedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "aspect_assessments")
data class AspectAssessmentEntity(
    @PrimaryKey val aspect: LifeAspect,
    val score: Int = 5,
    val lastActivityIncrementEpochDay: Long = -1L
)
