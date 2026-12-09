package com.nizam.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.nizam.app.data.local.dao.AspectActivityDao;
import com.nizam.app.data.local.dao.AspectActivityDao_Impl;
import com.nizam.app.data.local.dao.CulturalDao;
import com.nizam.app.data.local.dao.CulturalDao_Impl;
import com.nizam.app.data.local.dao.DhikrDao;
import com.nizam.app.data.local.dao.DhikrDao_Impl;
import com.nizam.app.data.local.dao.EmotionalDao;
import com.nizam.app.data.local.dao.EmotionalDao_Impl;
import com.nizam.app.data.local.dao.HabitDao;
import com.nizam.app.data.local.dao.HabitDao_Impl;
import com.nizam.app.data.local.dao.HealthDao;
import com.nizam.app.data.local.dao.HealthDao_Impl;
import com.nizam.app.data.local.dao.PersonalDao;
import com.nizam.app.data.local.dao.PersonalDao_Impl;
import com.nizam.app.data.local.dao.SavingsDao;
import com.nizam.app.data.local.dao.SavingsDao_Impl;
import com.nizam.app.data.local.dao.SocialDao;
import com.nizam.app.data.local.dao.SocialDao_Impl;
import com.nizam.app.data.local.dao.SocialUsageDao;
import com.nizam.app.data.local.dao.SocialUsageDao_Impl;
import com.nizam.app.data.local.dao.UserProfileDao;
import com.nizam.app.data.local.dao.UserProfileDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class NizamDatabase_Impl extends NizamDatabase {
  private volatile UserProfileDao _userProfileDao;

  private volatile AspectActivityDao _aspectActivityDao;

  private volatile SocialUsageDao _socialUsageDao;

  private volatile DhikrDao _dhikrDao;

  private volatile SavingsDao _savingsDao;

  private volatile HabitDao _habitDao;

  private volatile HealthDao _healthDao;

  private volatile PersonalDao _personalDao;

  private volatile SocialDao _socialDao;

  private volatile EmotionalDao _emotionalDao;

  private volatile CulturalDao _culturalDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `salutation` TEXT NOT NULL, `grammaticalGender` TEXT NOT NULL, `maritalStatus` TEXT NOT NULL, `sleepStartMinute` INTEGER NOT NULL, `sleepEndMinute` INTEGER NOT NULL, `busyWindows` TEXT NOT NULL, `energyLevel` INTEGER NOT NULL, `stressLevel` INTEGER NOT NULL, `aspectPriorities` TEXT NOT NULL, `socialDailyLimitMinutes` INTEGER NOT NULL, `lateNightStartMinute` INTEGER NOT NULL, `monitoredPackages` TEXT NOT NULL, `calendarSyncEnabled` INTEGER NOT NULL, `onboardingCompleted` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `aspect_activity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `aspect` TEXT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `completedUnits` INTEGER NOT NULL, `targetUnits` INTEGER NOT NULL, `lastInteractedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `dhikr_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `category` TEXT NOT NULL, `text` TEXT NOT NULL, `benefitNote` TEXT NOT NULL, `targetCount` INTEGER NOT NULL, `currentCount` INTEGER NOT NULL, `lastResetEpochDay` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `targetAmount` REAL NOT NULL, `currentAmount` REAL NOT NULL, `targetDateEpochDay` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `savings_transactions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `goalId` INTEGER NOT NULL, `amount` REAL NOT NULL, `note` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, FOREIGN KEY(`goalId`) REFERENCES `savings_goals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_transactions_goalId` ON `savings_transactions` (`goalId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `type` TEXT NOT NULL, `currentStreak` INTEGER NOT NULL, `bestStreak` INTEGER NOT NULL, `lastEvaluatedEpochDay` INTEGER NOT NULL, `isActive` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `habit_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitId` INTEGER NOT NULL, `dateEpochDay` INTEGER NOT NULL, `keptHabit` INTEGER NOT NULL, FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_logs_habitId` ON `habit_logs` (`habitId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `health_logs` (`dateEpochDay` INTEGER NOT NULL, `waterCups` INTEGER NOT NULL, `sleepHours` REAL NOT NULL, `walkedMinutes` INTEGER NOT NULL, `lateNightWarningsCount` INTEGER NOT NULL, `screenMinutesBeforeSleep` INTEGER NOT NULL, PRIMARY KEY(`dateEpochDay`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `voice_alarms` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `rawText` TEXT NOT NULL, `spokenMessage` TEXT NOT NULL, `hour` INTEGER NOT NULL, `minute` INTEGER NOT NULL, `isEnabled` INTEGER NOT NULL, `nextTriggerMillis` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `personal_care_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `frequencyDays` INTEGER NOT NULL, `lastDoneAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `social_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `relationType` TEXT NOT NULL, `eventDateEpochDay` INTEGER NOT NULL, `isAnnual` INTEGER NOT NULL, `notes` TEXT NOT NULL, `calendarEventId` INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `gratitude_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `content` TEXT NOT NULL, `recipientName` TEXT NOT NULL, `moodScore` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `reading_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `author` TEXT NOT NULL, `totalPages` INTEGER NOT NULL, `readPages` INTEGER NOT NULL, `isFinished` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `cultural_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `readingItemId` INTEGER, `ideaText` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `social_usage_daily` (`dateEpochDay` INTEGER NOT NULL, `totalSocialMinutes` INTEGER NOT NULL, `lateNightSocialMinutes` INTEGER NOT NULL, `lastAlertAt` INTEGER NOT NULL, PRIMARY KEY(`dateEpochDay`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a6ef40a7b9355eefe96cafbdacb3b200')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `user_profile`");
        db.execSQL("DROP TABLE IF EXISTS `aspect_activity`");
        db.execSQL("DROP TABLE IF EXISTS `dhikr_items`");
        db.execSQL("DROP TABLE IF EXISTS `savings_goals`");
        db.execSQL("DROP TABLE IF EXISTS `savings_transactions`");
        db.execSQL("DROP TABLE IF EXISTS `habits`");
        db.execSQL("DROP TABLE IF EXISTS `habit_logs`");
        db.execSQL("DROP TABLE IF EXISTS `health_logs`");
        db.execSQL("DROP TABLE IF EXISTS `voice_alarms`");
        db.execSQL("DROP TABLE IF EXISTS `personal_care_items`");
        db.execSQL("DROP TABLE IF EXISTS `social_events`");
        db.execSQL("DROP TABLE IF EXISTS `gratitude_entries`");
        db.execSQL("DROP TABLE IF EXISTS `reading_items`");
        db.execSQL("DROP TABLE IF EXISTS `cultural_notes`");
        db.execSQL("DROP TABLE IF EXISTS `social_usage_daily`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsUserProfile = new HashMap<String, TableInfo.Column>(16);
        _columnsUserProfile.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("salutation", new TableInfo.Column("salutation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("grammaticalGender", new TableInfo.Column("grammaticalGender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("maritalStatus", new TableInfo.Column("maritalStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("sleepStartMinute", new TableInfo.Column("sleepStartMinute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("sleepEndMinute", new TableInfo.Column("sleepEndMinute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("busyWindows", new TableInfo.Column("busyWindows", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("energyLevel", new TableInfo.Column("energyLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("stressLevel", new TableInfo.Column("stressLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("aspectPriorities", new TableInfo.Column("aspectPriorities", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("socialDailyLimitMinutes", new TableInfo.Column("socialDailyLimitMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("lateNightStartMinute", new TableInfo.Column("lateNightStartMinute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("monitoredPackages", new TableInfo.Column("monitoredPackages", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("calendarSyncEnabled", new TableInfo.Column("calendarSyncEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("onboardingCompleted", new TableInfo.Column("onboardingCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUserProfile = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUserProfile = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUserProfile = new TableInfo("user_profile", _columnsUserProfile, _foreignKeysUserProfile, _indicesUserProfile);
        final TableInfo _existingUserProfile = TableInfo.read(db, "user_profile");
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return new RoomOpenHelper.ValidationResult(false, "user_profile(com.nizam.app.data.local.entity.UserProfileEntity).\n"
                  + " Expected:\n" + _infoUserProfile + "\n"
                  + " Found:\n" + _existingUserProfile);
        }
        final HashMap<String, TableInfo.Column> _columnsAspectActivity = new HashMap<String, TableInfo.Column>(6);
        _columnsAspectActivity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAspectActivity.put("aspect", new TableInfo.Column("aspect", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAspectActivity.put("dateEpochDay", new TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAspectActivity.put("completedUnits", new TableInfo.Column("completedUnits", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAspectActivity.put("targetUnits", new TableInfo.Column("targetUnits", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAspectActivity.put("lastInteractedAt", new TableInfo.Column("lastInteractedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAspectActivity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAspectActivity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAspectActivity = new TableInfo("aspect_activity", _columnsAspectActivity, _foreignKeysAspectActivity, _indicesAspectActivity);
        final TableInfo _existingAspectActivity = TableInfo.read(db, "aspect_activity");
        if (!_infoAspectActivity.equals(_existingAspectActivity)) {
          return new RoomOpenHelper.ValidationResult(false, "aspect_activity(com.nizam.app.data.local.entity.AspectActivityEntity).\n"
                  + " Expected:\n" + _infoAspectActivity + "\n"
                  + " Found:\n" + _existingAspectActivity);
        }
        final HashMap<String, TableInfo.Column> _columnsDhikrItems = new HashMap<String, TableInfo.Column>(7);
        _columnsDhikrItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("text", new TableInfo.Column("text", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("benefitNote", new TableInfo.Column("benefitNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("targetCount", new TableInfo.Column("targetCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("currentCount", new TableInfo.Column("currentCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDhikrItems.put("lastResetEpochDay", new TableInfo.Column("lastResetEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDhikrItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDhikrItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDhikrItems = new TableInfo("dhikr_items", _columnsDhikrItems, _foreignKeysDhikrItems, _indicesDhikrItems);
        final TableInfo _existingDhikrItems = TableInfo.read(db, "dhikr_items");
        if (!_infoDhikrItems.equals(_existingDhikrItems)) {
          return new RoomOpenHelper.ValidationResult(false, "dhikr_items(com.nizam.app.data.local.entity.DhikrEntity).\n"
                  + " Expected:\n" + _infoDhikrItems + "\n"
                  + " Found:\n" + _existingDhikrItems);
        }
        final HashMap<String, TableInfo.Column> _columnsSavingsGoals = new HashMap<String, TableInfo.Column>(6);
        _columnsSavingsGoals.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("targetAmount", new TableInfo.Column("targetAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("currentAmount", new TableInfo.Column("currentAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("targetDateEpochDay", new TableInfo.Column("targetDateEpochDay", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsGoals.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSavingsGoals = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSavingsGoals = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSavingsGoals = new TableInfo("savings_goals", _columnsSavingsGoals, _foreignKeysSavingsGoals, _indicesSavingsGoals);
        final TableInfo _existingSavingsGoals = TableInfo.read(db, "savings_goals");
        if (!_infoSavingsGoals.equals(_existingSavingsGoals)) {
          return new RoomOpenHelper.ValidationResult(false, "savings_goals(com.nizam.app.data.local.entity.SavingsGoalEntity).\n"
                  + " Expected:\n" + _infoSavingsGoals + "\n"
                  + " Found:\n" + _existingSavingsGoals);
        }
        final HashMap<String, TableInfo.Column> _columnsSavingsTransactions = new HashMap<String, TableInfo.Column>(5);
        _columnsSavingsTransactions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsTransactions.put("goalId", new TableInfo.Column("goalId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsTransactions.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsTransactions.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSavingsTransactions.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSavingsTransactions = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysSavingsTransactions.add(new TableInfo.ForeignKey("savings_goals", "CASCADE", "NO ACTION", Arrays.asList("goalId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesSavingsTransactions = new HashSet<TableInfo.Index>(1);
        _indicesSavingsTransactions.add(new TableInfo.Index("index_savings_transactions_goalId", false, Arrays.asList("goalId"), Arrays.asList("ASC")));
        final TableInfo _infoSavingsTransactions = new TableInfo("savings_transactions", _columnsSavingsTransactions, _foreignKeysSavingsTransactions, _indicesSavingsTransactions);
        final TableInfo _existingSavingsTransactions = TableInfo.read(db, "savings_transactions");
        if (!_infoSavingsTransactions.equals(_existingSavingsTransactions)) {
          return new RoomOpenHelper.ValidationResult(false, "savings_transactions(com.nizam.app.data.local.entity.SavingsTransactionEntity).\n"
                  + " Expected:\n" + _infoSavingsTransactions + "\n"
                  + " Found:\n" + _existingSavingsTransactions);
        }
        final HashMap<String, TableInfo.Column> _columnsHabits = new HashMap<String, TableInfo.Column>(7);
        _columnsHabits.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("currentStreak", new TableInfo.Column("currentStreak", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("bestStreak", new TableInfo.Column("bestStreak", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("lastEvaluatedEpochDay", new TableInfo.Column("lastEvaluatedEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabits.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHabits = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHabits = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHabits = new TableInfo("habits", _columnsHabits, _foreignKeysHabits, _indicesHabits);
        final TableInfo _existingHabits = TableInfo.read(db, "habits");
        if (!_infoHabits.equals(_existingHabits)) {
          return new RoomOpenHelper.ValidationResult(false, "habits(com.nizam.app.data.local.entity.HabitEntity).\n"
                  + " Expected:\n" + _infoHabits + "\n"
                  + " Found:\n" + _existingHabits);
        }
        final HashMap<String, TableInfo.Column> _columnsHabitLogs = new HashMap<String, TableInfo.Column>(4);
        _columnsHabitLogs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabitLogs.put("habitId", new TableInfo.Column("habitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabitLogs.put("dateEpochDay", new TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHabitLogs.put("keptHabit", new TableInfo.Column("keptHabit", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHabitLogs = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysHabitLogs.add(new TableInfo.ForeignKey("habits", "CASCADE", "NO ACTION", Arrays.asList("habitId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesHabitLogs = new HashSet<TableInfo.Index>(1);
        _indicesHabitLogs.add(new TableInfo.Index("index_habit_logs_habitId", false, Arrays.asList("habitId"), Arrays.asList("ASC")));
        final TableInfo _infoHabitLogs = new TableInfo("habit_logs", _columnsHabitLogs, _foreignKeysHabitLogs, _indicesHabitLogs);
        final TableInfo _existingHabitLogs = TableInfo.read(db, "habit_logs");
        if (!_infoHabitLogs.equals(_existingHabitLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "habit_logs(com.nizam.app.data.local.entity.HabitLogEntity).\n"
                  + " Expected:\n" + _infoHabitLogs + "\n"
                  + " Found:\n" + _existingHabitLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsHealthLogs = new HashMap<String, TableInfo.Column>(6);
        _columnsHealthLogs.put("dateEpochDay", new TableInfo.Column("dateEpochDay", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHealthLogs.put("waterCups", new TableInfo.Column("waterCups", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHealthLogs.put("sleepHours", new TableInfo.Column("sleepHours", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHealthLogs.put("walkedMinutes", new TableInfo.Column("walkedMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHealthLogs.put("lateNightWarningsCount", new TableInfo.Column("lateNightWarningsCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHealthLogs.put("screenMinutesBeforeSleep", new TableInfo.Column("screenMinutesBeforeSleep", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHealthLogs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHealthLogs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHealthLogs = new TableInfo("health_logs", _columnsHealthLogs, _foreignKeysHealthLogs, _indicesHealthLogs);
        final TableInfo _existingHealthLogs = TableInfo.read(db, "health_logs");
        if (!_infoHealthLogs.equals(_existingHealthLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "health_logs(com.nizam.app.data.local.entity.HealthLogEntity).\n"
                  + " Expected:\n" + _infoHealthLogs + "\n"
                  + " Found:\n" + _existingHealthLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsVoiceAlarms = new HashMap<String, TableInfo.Column>(7);
        _columnsVoiceAlarms.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("rawText", new TableInfo.Column("rawText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("spokenMessage", new TableInfo.Column("spokenMessage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("hour", new TableInfo.Column("hour", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("minute", new TableInfo.Column("minute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("isEnabled", new TableInfo.Column("isEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVoiceAlarms.put("nextTriggerMillis", new TableInfo.Column("nextTriggerMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVoiceAlarms = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVoiceAlarms = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVoiceAlarms = new TableInfo("voice_alarms", _columnsVoiceAlarms, _foreignKeysVoiceAlarms, _indicesVoiceAlarms);
        final TableInfo _existingVoiceAlarms = TableInfo.read(db, "voice_alarms");
        if (!_infoVoiceAlarms.equals(_existingVoiceAlarms)) {
          return new RoomOpenHelper.ValidationResult(false, "voice_alarms(com.nizam.app.data.local.entity.VoiceAlarmEntity).\n"
                  + " Expected:\n" + _infoVoiceAlarms + "\n"
                  + " Found:\n" + _existingVoiceAlarms);
        }
        final HashMap<String, TableInfo.Column> _columnsPersonalCareItems = new HashMap<String, TableInfo.Column>(5);
        _columnsPersonalCareItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPersonalCareItems.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPersonalCareItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPersonalCareItems.put("frequencyDays", new TableInfo.Column("frequencyDays", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPersonalCareItems.put("lastDoneAt", new TableInfo.Column("lastDoneAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPersonalCareItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPersonalCareItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPersonalCareItems = new TableInfo("personal_care_items", _columnsPersonalCareItems, _foreignKeysPersonalCareItems, _indicesPersonalCareItems);
        final TableInfo _existingPersonalCareItems = TableInfo.read(db, "personal_care_items");
        if (!_infoPersonalCareItems.equals(_existingPersonalCareItems)) {
          return new RoomOpenHelper.ValidationResult(false, "personal_care_items(com.nizam.app.data.local.entity.PersonalCareEntity).\n"
                  + " Expected:\n" + _infoPersonalCareItems + "\n"
                  + " Found:\n" + _existingPersonalCareItems);
        }
        final HashMap<String, TableInfo.Column> _columnsSocialEvents = new HashMap<String, TableInfo.Column>(7);
        _columnsSocialEvents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("relationType", new TableInfo.Column("relationType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("eventDateEpochDay", new TableInfo.Column("eventDateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("isAnnual", new TableInfo.Column("isAnnual", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialEvents.put("calendarEventId", new TableInfo.Column("calendarEventId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSocialEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSocialEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSocialEvents = new TableInfo("social_events", _columnsSocialEvents, _foreignKeysSocialEvents, _indicesSocialEvents);
        final TableInfo _existingSocialEvents = TableInfo.read(db, "social_events");
        if (!_infoSocialEvents.equals(_existingSocialEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "social_events(com.nizam.app.data.local.entity.SocialEventEntity).\n"
                  + " Expected:\n" + _infoSocialEvents + "\n"
                  + " Found:\n" + _existingSocialEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsGratitudeEntries = new HashMap<String, TableInfo.Column>(5);
        _columnsGratitudeEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGratitudeEntries.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGratitudeEntries.put("recipientName", new TableInfo.Column("recipientName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGratitudeEntries.put("moodScore", new TableInfo.Column("moodScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGratitudeEntries.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysGratitudeEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesGratitudeEntries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoGratitudeEntries = new TableInfo("gratitude_entries", _columnsGratitudeEntries, _foreignKeysGratitudeEntries, _indicesGratitudeEntries);
        final TableInfo _existingGratitudeEntries = TableInfo.read(db, "gratitude_entries");
        if (!_infoGratitudeEntries.equals(_existingGratitudeEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "gratitude_entries(com.nizam.app.data.local.entity.GratitudeEntryEntity).\n"
                  + " Expected:\n" + _infoGratitudeEntries + "\n"
                  + " Found:\n" + _existingGratitudeEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsReadingItems = new HashMap<String, TableInfo.Column>(6);
        _columnsReadingItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReadingItems.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReadingItems.put("author", new TableInfo.Column("author", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReadingItems.put("totalPages", new TableInfo.Column("totalPages", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReadingItems.put("readPages", new TableInfo.Column("readPages", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReadingItems.put("isFinished", new TableInfo.Column("isFinished", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReadingItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesReadingItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoReadingItems = new TableInfo("reading_items", _columnsReadingItems, _foreignKeysReadingItems, _indicesReadingItems);
        final TableInfo _existingReadingItems = TableInfo.read(db, "reading_items");
        if (!_infoReadingItems.equals(_existingReadingItems)) {
          return new RoomOpenHelper.ValidationResult(false, "reading_items(com.nizam.app.data.local.entity.ReadingItemEntity).\n"
                  + " Expected:\n" + _infoReadingItems + "\n"
                  + " Found:\n" + _existingReadingItems);
        }
        final HashMap<String, TableInfo.Column> _columnsCulturalNotes = new HashMap<String, TableInfo.Column>(4);
        _columnsCulturalNotes.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCulturalNotes.put("readingItemId", new TableInfo.Column("readingItemId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCulturalNotes.put("ideaText", new TableInfo.Column("ideaText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCulturalNotes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCulturalNotes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCulturalNotes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCulturalNotes = new TableInfo("cultural_notes", _columnsCulturalNotes, _foreignKeysCulturalNotes, _indicesCulturalNotes);
        final TableInfo _existingCulturalNotes = TableInfo.read(db, "cultural_notes");
        if (!_infoCulturalNotes.equals(_existingCulturalNotes)) {
          return new RoomOpenHelper.ValidationResult(false, "cultural_notes(com.nizam.app.data.local.entity.CulturalNoteEntity).\n"
                  + " Expected:\n" + _infoCulturalNotes + "\n"
                  + " Found:\n" + _existingCulturalNotes);
        }
        final HashMap<String, TableInfo.Column> _columnsSocialUsageDaily = new HashMap<String, TableInfo.Column>(4);
        _columnsSocialUsageDaily.put("dateEpochDay", new TableInfo.Column("dateEpochDay", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialUsageDaily.put("totalSocialMinutes", new TableInfo.Column("totalSocialMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialUsageDaily.put("lateNightSocialMinutes", new TableInfo.Column("lateNightSocialMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSocialUsageDaily.put("lastAlertAt", new TableInfo.Column("lastAlertAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSocialUsageDaily = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSocialUsageDaily = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSocialUsageDaily = new TableInfo("social_usage_daily", _columnsSocialUsageDaily, _foreignKeysSocialUsageDaily, _indicesSocialUsageDaily);
        final TableInfo _existingSocialUsageDaily = TableInfo.read(db, "social_usage_daily");
        if (!_infoSocialUsageDaily.equals(_existingSocialUsageDaily)) {
          return new RoomOpenHelper.ValidationResult(false, "social_usage_daily(com.nizam.app.data.local.entity.SocialUsageEntity).\n"
                  + " Expected:\n" + _infoSocialUsageDaily + "\n"
                  + " Found:\n" + _existingSocialUsageDaily);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "a6ef40a7b9355eefe96cafbdacb3b200", "472668b8104e533601a599168d38a83b");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "user_profile","aspect_activity","dhikr_items","savings_goals","savings_transactions","habits","habit_logs","health_logs","voice_alarms","personal_care_items","social_events","gratitude_entries","reading_items","cultural_notes","social_usage_daily");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `user_profile`");
      _db.execSQL("DELETE FROM `aspect_activity`");
      _db.execSQL("DELETE FROM `dhikr_items`");
      _db.execSQL("DELETE FROM `savings_goals`");
      _db.execSQL("DELETE FROM `savings_transactions`");
      _db.execSQL("DELETE FROM `habits`");
      _db.execSQL("DELETE FROM `habit_logs`");
      _db.execSQL("DELETE FROM `health_logs`");
      _db.execSQL("DELETE FROM `voice_alarms`");
      _db.execSQL("DELETE FROM `personal_care_items`");
      _db.execSQL("DELETE FROM `social_events`");
      _db.execSQL("DELETE FROM `gratitude_entries`");
      _db.execSQL("DELETE FROM `reading_items`");
      _db.execSQL("DELETE FROM `cultural_notes`");
      _db.execSQL("DELETE FROM `social_usage_daily`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(UserProfileDao.class, UserProfileDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AspectActivityDao.class, AspectActivityDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SocialUsageDao.class, SocialUsageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DhikrDao.class, DhikrDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SavingsDao.class, SavingsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HabitDao.class, HabitDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HealthDao.class, HealthDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PersonalDao.class, PersonalDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SocialDao.class, SocialDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(EmotionalDao.class, EmotionalDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CulturalDao.class, CulturalDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public UserProfileDao userProfileDao() {
    if (_userProfileDao != null) {
      return _userProfileDao;
    } else {
      synchronized(this) {
        if(_userProfileDao == null) {
          _userProfileDao = new UserProfileDao_Impl(this);
        }
        return _userProfileDao;
      }
    }
  }

  @Override
  public AspectActivityDao aspectActivityDao() {
    if (_aspectActivityDao != null) {
      return _aspectActivityDao;
    } else {
      synchronized(this) {
        if(_aspectActivityDao == null) {
          _aspectActivityDao = new AspectActivityDao_Impl(this);
        }
        return _aspectActivityDao;
      }
    }
  }

  @Override
  public SocialUsageDao socialUsageDao() {
    if (_socialUsageDao != null) {
      return _socialUsageDao;
    } else {
      synchronized(this) {
        if(_socialUsageDao == null) {
          _socialUsageDao = new SocialUsageDao_Impl(this);
        }
        return _socialUsageDao;
      }
    }
  }

  @Override
  public DhikrDao dhikrDao() {
    if (_dhikrDao != null) {
      return _dhikrDao;
    } else {
      synchronized(this) {
        if(_dhikrDao == null) {
          _dhikrDao = new DhikrDao_Impl(this);
        }
        return _dhikrDao;
      }
    }
  }

  @Override
  public SavingsDao savingsDao() {
    if (_savingsDao != null) {
      return _savingsDao;
    } else {
      synchronized(this) {
        if(_savingsDao == null) {
          _savingsDao = new SavingsDao_Impl(this);
        }
        return _savingsDao;
      }
    }
  }

  @Override
  public HabitDao habitDao() {
    if (_habitDao != null) {
      return _habitDao;
    } else {
      synchronized(this) {
        if(_habitDao == null) {
          _habitDao = new HabitDao_Impl(this);
        }
        return _habitDao;
      }
    }
  }

  @Override
  public HealthDao healthDao() {
    if (_healthDao != null) {
      return _healthDao;
    } else {
      synchronized(this) {
        if(_healthDao == null) {
          _healthDao = new HealthDao_Impl(this);
        }
        return _healthDao;
      }
    }
  }

  @Override
  public PersonalDao personalDao() {
    if (_personalDao != null) {
      return _personalDao;
    } else {
      synchronized(this) {
        if(_personalDao == null) {
          _personalDao = new PersonalDao_Impl(this);
        }
        return _personalDao;
      }
    }
  }

  @Override
  public SocialDao socialDao() {
    if (_socialDao != null) {
      return _socialDao;
    } else {
      synchronized(this) {
        if(_socialDao == null) {
          _socialDao = new SocialDao_Impl(this);
        }
        return _socialDao;
      }
    }
  }

  @Override
  public EmotionalDao emotionalDao() {
    if (_emotionalDao != null) {
      return _emotionalDao;
    } else {
      synchronized(this) {
        if(_emotionalDao == null) {
          _emotionalDao = new EmotionalDao_Impl(this);
        }
        return _emotionalDao;
      }
    }
  }

  @Override
  public CulturalDao culturalDao() {
    if (_culturalDao != null) {
      return _culturalDao;
    } else {
      synchronized(this) {
        if(_culturalDao == null) {
          _culturalDao = new CulturalDao_Impl(this);
        }
        return _culturalDao;
      }
    }
  }
}
