package com.nizam.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.dao.AspectActivityDao
import com.nizam.app.data.local.dao.AspectAssessmentDao
import com.nizam.app.data.local.dao.CulturalDao
import com.nizam.app.data.local.dao.DhikrDao
import com.nizam.app.data.local.dao.EmotionalDao
import com.nizam.app.data.local.dao.HabitDao
import com.nizam.app.data.local.dao.HealthDao
import com.nizam.app.data.local.dao.PersonalDao
import com.nizam.app.data.local.dao.SavingsDao
import com.nizam.app.data.local.dao.SocialDao
import com.nizam.app.data.local.dao.SocialUsageDao
import com.nizam.app.data.local.dao.UserProfileDao
import com.nizam.app.data.local.entity.AspectActivityEntity
import com.nizam.app.data.local.entity.AspectAssessmentEntity
import com.nizam.app.data.local.entity.CulturalNoteEntity
import com.nizam.app.data.local.entity.DhikrEntity
import com.nizam.app.data.local.entity.GratitudeEntryEntity
import com.nizam.app.data.local.entity.HabitEntity
import com.nizam.app.data.local.entity.HabitLogEntity
import com.nizam.app.data.local.entity.HealthLogEntity
import com.nizam.app.data.local.entity.PersonalCareEntity
import com.nizam.app.data.local.entity.ReadingItemEntity
import com.nizam.app.data.local.entity.SavingsGoalEntity
import com.nizam.app.data.local.entity.SavingsTransactionEntity
import com.nizam.app.data.local.entity.SocialEventEntity
import com.nizam.app.data.local.entity.SocialUsageEntity
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.local.entity.VoiceAlarmEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        AspectActivityEntity::class,
        AspectAssessmentEntity::class,
        DhikrEntity::class,
        SavingsGoalEntity::class,
        SavingsTransactionEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        HealthLogEntity::class,
        VoiceAlarmEntity::class,
        PersonalCareEntity::class,
        SocialEventEntity::class,
        GratitudeEntryEntity::class,
        ReadingItemEntity::class,
        CulturalNoteEntity::class,
        SocialUsageEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class NizamDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun aspectActivityDao(): AspectActivityDao
    abstract fun aspectAssessmentDao(): AspectAssessmentDao
    abstract fun socialUsageDao(): SocialUsageDao
    abstract fun dhikrDao(): DhikrDao
    abstract fun savingsDao(): SavingsDao
    abstract fun habitDao(): HabitDao
    abstract fun healthDao(): HealthDao
    abstract fun personalDao(): PersonalDao
    abstract fun socialDao(): SocialDao
    abstract fun emotionalDao(): EmotionalDao
    abstract fun culturalDao(): CulturalDao

    companion object {
        @Volatile
        private var INSTANCE: NizamDatabase? = null

        fun getInstance(context: Context): NizamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): NizamDatabase {
            lateinit var db: NizamDatabase
            db = Room.databaseBuilder(
                appContext,
                NizamDatabase::class.java,
                "nizam_database"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            val today = DateTimeUtils.currentEpochDay()
                            db.userProfileDao().upsertProfile(SeedData.defaultUserProfile())
                            db.aspectAssessmentDao().insertDefaults(
                                com.nizam.app.core.model.LifeAspect.entries.map {
                                    AspectAssessmentEntity(aspect = it)
                                }
                            )
                            db.dhikrDao().insertAll(SeedData.defaultAdhkar(today))
                            db.personalDao().insertCareItems(SeedData.defaultPersonalCare())
                            SeedData.defaultHabits().forEach { db.habitDao().insertHabit(it) }
                        }
                    }
                })
                    .addMigrations(MIGRATION_1_2)
                .build()
            return db
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS `aspect_assessments` (`aspect` TEXT NOT NULL, `score` INTEGER NOT NULL, `lastActivityIncrementEpochDay` INTEGER NOT NULL, PRIMARY KEY(`aspect`))"
                    )
                    listOf("religious", "health", "personal", "social", "financial", "psychological", "emotional", "cultural")
                        .forEach { aspect ->
                            database.execSQL(
                                "INSERT INTO `aspect_assessments` (`aspect`, `score`, `lastActivityIncrementEpochDay`) VALUES ('$aspect', 5, -1)"
                            )
                        }
                    database.execSQL(
                        "ALTER TABLE `voice_alarms` ADD COLUMN `scheduledDateEpochDay` INTEGER"
                    )
                    database.execSQL(
                        "ALTER TABLE `voice_alarms` ADD COLUMN `repeatMode` TEXT NOT NULL DEFAULT 'ONCE'"
                    )
                    database.execSQL(
                        "ALTER TABLE `voice_alarms` ADD COLUMN `repeatDaysOfWeek` TEXT NOT NULL DEFAULT ''"
                    )
                    database.execSQL(
                        "ALTER TABLE `voice_alarms` ADD COLUMN `audioFilePath` TEXT"
                    )
                    database.execSQL(
                        "ALTER TABLE `voice_alarms` ADD COLUMN `audioGenerationError` TEXT"
                    )
                }
        }
    }
}
