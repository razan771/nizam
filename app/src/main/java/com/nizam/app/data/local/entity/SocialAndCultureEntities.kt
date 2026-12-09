package com.nizam.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SocialRelationType(val titleAr: String) {
    MOTHER("الأم"),
    FATHER("الأب"),
    SPOUSE("الزوج / الزوجة"),
    CHILDREN("الأبناء"),
    FAMILY("صلة رحم"),
    FRIEND("صديق")
}

@Entity(tableName = "social_events")
data class SocialEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val relationType: SocialRelationType,
    val eventDateEpochDay: Long,
    val isAnnual: Boolean = false,
    val notes: String = "",
    val calendarEventId: Long? = null
)

@Entity(tableName = "gratitude_entries")
data class GratitudeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val recipientName: String = "",
    val moodScore: Int = 4,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_items")
data class ReadingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String = "",
    val totalPages: Int = 100,
    val readPages: Int = 0,
    val isFinished: Boolean = false
)

@Entity(tableName = "cultural_notes")
data class CulturalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val readingItemId: Long? = null,
    val ideaText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_usage_daily")
data class SocialUsageEntity(
    @PrimaryKey val dateEpochDay: Long,
    val totalSocialMinutes: Int = 0,
    val lateNightSocialMinutes: Int = 0,
    val lastAlertAt: Long = 0L
)
