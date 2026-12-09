package com.nizam.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.data.local.entity.AspectActivityEntity
import com.nizam.app.data.local.entity.AspectAssessmentEntity
import com.nizam.app.data.local.entity.SocialUsageEntity
import com.nizam.app.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface AspectActivityDao {
    @Query("SELECT * FROM aspect_activity WHERE dateEpochDay = :dateEpochDay")
    fun observeDayActivities(dateEpochDay: Long): Flow<List<AspectActivityEntity>>

    @Query("SELECT * FROM aspect_activity WHERE dateEpochDay = :dateEpochDay")
    suspend fun getDayActivities(dateEpochDay: Long): List<AspectActivityEntity>

    @Query("SELECT * FROM aspect_activity WHERE aspect = :aspect AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getActivity(aspect: LifeAspect, dateEpochDay: Long): AspectActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(activity: AspectActivityEntity)
}

@Dao
interface AspectAssessmentDao {
    @Query("SELECT * FROM aspect_assessments")
    fun observeAll(): Flow<List<AspectAssessmentEntity>>

    @Query("SELECT * FROM aspect_assessments")
    suspend fun getAll(): List<AspectAssessmentEntity>

    @Query("SELECT * FROM aspect_assessments WHERE aspect = :aspect LIMIT 1")
    suspend fun get(aspect: LifeAspect): AspectAssessmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(assessment: AspectAssessmentEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaults(assessments: List<AspectAssessmentEntity>)
}

@Dao
interface SocialUsageDao {
    @Query("SELECT * FROM social_usage_daily WHERE dateEpochDay = :dateEpochDay")
    fun observeDayUsage(dateEpochDay: Long): Flow<SocialUsageEntity?>

    @Query("SELECT * FROM social_usage_daily WHERE dateEpochDay = :dateEpochDay")
    suspend fun getDayUsage(dateEpochDay: Long): SocialUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usage: SocialUsageEntity)
}
