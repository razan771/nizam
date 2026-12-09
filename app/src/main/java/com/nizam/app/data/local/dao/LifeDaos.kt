package com.nizam.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nizam.app.data.local.entity.CulturalNoteEntity
import com.nizam.app.data.local.entity.GratitudeEntryEntity
import com.nizam.app.data.local.entity.PersonalCareEntity
import com.nizam.app.data.local.entity.ReadingItemEntity
import com.nizam.app.data.local.entity.SocialEventEntity
import com.nizam.app.data.local.entity.VoiceAlarmEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalDao {
    @Query("SELECT * FROM voice_alarms ORDER BY hour, minute")
    fun observeAlarms(): Flow<List<VoiceAlarmEntity>>

    @Query("SELECT * FROM voice_alarms WHERE isEnabled = 1")
    suspend fun getEnabledAlarms(): List<VoiceAlarmEntity>

    @Query("SELECT * FROM voice_alarms WHERE id = :id")
    suspend fun getAlarmById(id: Long): VoiceAlarmEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: VoiceAlarmEntity): Long

    @Update
    suspend fun updateAlarm(alarm: VoiceAlarmEntity)

    @Delete
    suspend fun deleteAlarm(alarm: VoiceAlarmEntity)

    @Query("SELECT * FROM personal_care_items ORDER BY category, id")
    fun observeCareItems(): Flow<List<PersonalCareEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareItems(items: List<PersonalCareEntity>)

    @Update
    suspend fun updateCareItem(item: PersonalCareEntity)
}

@Dao
interface SocialDao {
    @Query("SELECT * FROM social_events ORDER BY eventDateEpochDay ASC")
    fun observeEvents(): Flow<List<SocialEventEntity>>

    @Query("SELECT * FROM social_events WHERE id = :id")
    suspend fun getById(id: Long): SocialEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SocialEventEntity): Long

    @Update
    suspend fun updateEvent(event: SocialEventEntity)

    @Delete
    suspend fun deleteEvent(event: SocialEventEntity)
}

@Dao
interface EmotionalDao {
    @Query("SELECT * FROM gratitude_entries ORDER BY createdAt DESC")
    fun observeEntries(): Flow<List<GratitudeEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: GratitudeEntryEntity): Long

    @Delete
    suspend fun deleteEntry(entry: GratitudeEntryEntity)
}

@Dao
interface CulturalDao {
    @Query("SELECT * FROM reading_items ORDER BY isFinished ASC, id DESC")
    fun observeReadings(): Flow<List<ReadingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(item: ReadingItemEntity): Long

    @Update
    suspend fun updateReading(item: ReadingItemEntity)

    @Delete
    suspend fun deleteReading(item: ReadingItemEntity)

    @Query("SELECT * FROM cultural_notes ORDER BY createdAt DESC")
    fun observeNotes(): Flow<List<CulturalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CulturalNoteEntity): Long

    @Delete
    suspend fun deleteNote(note: CulturalNoteEntity)
}
