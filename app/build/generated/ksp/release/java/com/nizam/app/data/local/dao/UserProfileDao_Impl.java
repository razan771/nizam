package com.nizam.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.nizam.app.core.model.BusyWindow;
import com.nizam.app.core.model.GrammaticalGender;
import com.nizam.app.core.model.LifeAspect;
import com.nizam.app.core.model.MaritalStatus;
import com.nizam.app.data.local.Converters;
import com.nizam.app.data.local.entity.UserProfileEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UserProfileDao_Impl implements UserProfileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserProfileEntity> __insertionAdapterOfUserProfileEntity;

  private final Converters __converters = new Converters();

  public UserProfileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserProfileEntity = new EntityInsertionAdapter<UserProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `user_profile` (`id`,`name`,`salutation`,`grammaticalGender`,`maritalStatus`,`sleepStartMinute`,`sleepEndMinute`,`busyWindows`,`energyLevel`,`stressLevel`,`aspectPriorities`,`socialDailyLimitMinutes`,`lateNightStartMinute`,`monitoredPackages`,`calendarSyncEnabled`,`onboardingCompleted`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserProfileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getSalutation());
        final String _tmp = __converters.fromGender(entity.getGrammaticalGender());
        statement.bindString(4, _tmp);
        final String _tmp_1 = __converters.fromMaritalStatus(entity.getMaritalStatus());
        statement.bindString(5, _tmp_1);
        statement.bindLong(6, entity.getSleepStartMinute());
        statement.bindLong(7, entity.getSleepEndMinute());
        final String _tmp_2 = __converters.fromBusyWindows(entity.getBusyWindows());
        statement.bindString(8, _tmp_2);
        statement.bindLong(9, entity.getEnergyLevel());
        statement.bindLong(10, entity.getStressLevel());
        final String _tmp_3 = __converters.fromAspectPriorities(entity.getAspectPriorities());
        statement.bindString(11, _tmp_3);
        statement.bindLong(12, entity.getSocialDailyLimitMinutes());
        statement.bindLong(13, entity.getLateNightStartMinute());
        final String _tmp_4 = __converters.fromStringList(entity.getMonitoredPackages());
        statement.bindString(14, _tmp_4);
        final int _tmp_5 = entity.getCalendarSyncEnabled() ? 1 : 0;
        statement.bindLong(15, _tmp_5);
        final int _tmp_6 = entity.getOnboardingCompleted() ? 1 : 0;
        statement.bindLong(16, _tmp_6);
      }
    };
  }

  @Override
  public Object upsertProfile(final UserProfileEntity profile,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserProfileEntity.insert(profile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<UserProfileEntity> observeProfile() {
    final String _sql = "SELECT * FROM user_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_profile"}, new Callable<UserProfileEntity>() {
      @Override
      @Nullable
      public UserProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSalutation = CursorUtil.getColumnIndexOrThrow(_cursor, "salutation");
          final int _cursorIndexOfGrammaticalGender = CursorUtil.getColumnIndexOrThrow(_cursor, "grammaticalGender");
          final int _cursorIndexOfMaritalStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "maritalStatus");
          final int _cursorIndexOfSleepStartMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepStartMinute");
          final int _cursorIndexOfSleepEndMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepEndMinute");
          final int _cursorIndexOfBusyWindows = CursorUtil.getColumnIndexOrThrow(_cursor, "busyWindows");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energyLevel");
          final int _cursorIndexOfStressLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "stressLevel");
          final int _cursorIndexOfAspectPriorities = CursorUtil.getColumnIndexOrThrow(_cursor, "aspectPriorities");
          final int _cursorIndexOfSocialDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "socialDailyLimitMinutes");
          final int _cursorIndexOfLateNightStartMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightStartMinute");
          final int _cursorIndexOfMonitoredPackages = CursorUtil.getColumnIndexOrThrow(_cursor, "monitoredPackages");
          final int _cursorIndexOfCalendarSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "calendarSyncEnabled");
          final int _cursorIndexOfOnboardingCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "onboardingCompleted");
          final UserProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpSalutation;
            _tmpSalutation = _cursor.getString(_cursorIndexOfSalutation);
            final GrammaticalGender _tmpGrammaticalGender;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfGrammaticalGender);
            _tmpGrammaticalGender = __converters.toGender(_tmp);
            final MaritalStatus _tmpMaritalStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMaritalStatus);
            _tmpMaritalStatus = __converters.toMaritalStatus(_tmp_1);
            final int _tmpSleepStartMinute;
            _tmpSleepStartMinute = _cursor.getInt(_cursorIndexOfSleepStartMinute);
            final int _tmpSleepEndMinute;
            _tmpSleepEndMinute = _cursor.getInt(_cursorIndexOfSleepEndMinute);
            final List<BusyWindow> _tmpBusyWindows;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfBusyWindows);
            _tmpBusyWindows = __converters.toBusyWindows(_tmp_2);
            final int _tmpEnergyLevel;
            _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            final int _tmpStressLevel;
            _tmpStressLevel = _cursor.getInt(_cursorIndexOfStressLevel);
            final Map<LifeAspect, Integer> _tmpAspectPriorities;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfAspectPriorities);
            _tmpAspectPriorities = __converters.toAspectPriorities(_tmp_3);
            final int _tmpSocialDailyLimitMinutes;
            _tmpSocialDailyLimitMinutes = _cursor.getInt(_cursorIndexOfSocialDailyLimitMinutes);
            final int _tmpLateNightStartMinute;
            _tmpLateNightStartMinute = _cursor.getInt(_cursorIndexOfLateNightStartMinute);
            final List<String> _tmpMonitoredPackages;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfMonitoredPackages);
            _tmpMonitoredPackages = __converters.toStringList(_tmp_4);
            final boolean _tmpCalendarSyncEnabled;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfCalendarSyncEnabled);
            _tmpCalendarSyncEnabled = _tmp_5 != 0;
            final boolean _tmpOnboardingCompleted;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfOnboardingCompleted);
            _tmpOnboardingCompleted = _tmp_6 != 0;
            _result = new UserProfileEntity(_tmpId,_tmpName,_tmpSalutation,_tmpGrammaticalGender,_tmpMaritalStatus,_tmpSleepStartMinute,_tmpSleepEndMinute,_tmpBusyWindows,_tmpEnergyLevel,_tmpStressLevel,_tmpAspectPriorities,_tmpSocialDailyLimitMinutes,_tmpLateNightStartMinute,_tmpMonitoredPackages,_tmpCalendarSyncEnabled,_tmpOnboardingCompleted);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getProfile(final Continuation<? super UserProfileEntity> $completion) {
    final String _sql = "SELECT * FROM user_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UserProfileEntity>() {
      @Override
      @Nullable
      public UserProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSalutation = CursorUtil.getColumnIndexOrThrow(_cursor, "salutation");
          final int _cursorIndexOfGrammaticalGender = CursorUtil.getColumnIndexOrThrow(_cursor, "grammaticalGender");
          final int _cursorIndexOfMaritalStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "maritalStatus");
          final int _cursorIndexOfSleepStartMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepStartMinute");
          final int _cursorIndexOfSleepEndMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepEndMinute");
          final int _cursorIndexOfBusyWindows = CursorUtil.getColumnIndexOrThrow(_cursor, "busyWindows");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energyLevel");
          final int _cursorIndexOfStressLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "stressLevel");
          final int _cursorIndexOfAspectPriorities = CursorUtil.getColumnIndexOrThrow(_cursor, "aspectPriorities");
          final int _cursorIndexOfSocialDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "socialDailyLimitMinutes");
          final int _cursorIndexOfLateNightStartMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightStartMinute");
          final int _cursorIndexOfMonitoredPackages = CursorUtil.getColumnIndexOrThrow(_cursor, "monitoredPackages");
          final int _cursorIndexOfCalendarSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "calendarSyncEnabled");
          final int _cursorIndexOfOnboardingCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "onboardingCompleted");
          final UserProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpSalutation;
            _tmpSalutation = _cursor.getString(_cursorIndexOfSalutation);
            final GrammaticalGender _tmpGrammaticalGender;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfGrammaticalGender);
            _tmpGrammaticalGender = __converters.toGender(_tmp);
            final MaritalStatus _tmpMaritalStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMaritalStatus);
            _tmpMaritalStatus = __converters.toMaritalStatus(_tmp_1);
            final int _tmpSleepStartMinute;
            _tmpSleepStartMinute = _cursor.getInt(_cursorIndexOfSleepStartMinute);
            final int _tmpSleepEndMinute;
            _tmpSleepEndMinute = _cursor.getInt(_cursorIndexOfSleepEndMinute);
            final List<BusyWindow> _tmpBusyWindows;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfBusyWindows);
            _tmpBusyWindows = __converters.toBusyWindows(_tmp_2);
            final int _tmpEnergyLevel;
            _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            final int _tmpStressLevel;
            _tmpStressLevel = _cursor.getInt(_cursorIndexOfStressLevel);
            final Map<LifeAspect, Integer> _tmpAspectPriorities;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfAspectPriorities);
            _tmpAspectPriorities = __converters.toAspectPriorities(_tmp_3);
            final int _tmpSocialDailyLimitMinutes;
            _tmpSocialDailyLimitMinutes = _cursor.getInt(_cursorIndexOfSocialDailyLimitMinutes);
            final int _tmpLateNightStartMinute;
            _tmpLateNightStartMinute = _cursor.getInt(_cursorIndexOfLateNightStartMinute);
            final List<String> _tmpMonitoredPackages;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfMonitoredPackages);
            _tmpMonitoredPackages = __converters.toStringList(_tmp_4);
            final boolean _tmpCalendarSyncEnabled;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfCalendarSyncEnabled);
            _tmpCalendarSyncEnabled = _tmp_5 != 0;
            final boolean _tmpOnboardingCompleted;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfOnboardingCompleted);
            _tmpOnboardingCompleted = _tmp_6 != 0;
            _result = new UserProfileEntity(_tmpId,_tmpName,_tmpSalutation,_tmpGrammaticalGender,_tmpMaritalStatus,_tmpSleepStartMinute,_tmpSleepEndMinute,_tmpBusyWindows,_tmpEnergyLevel,_tmpStressLevel,_tmpAspectPriorities,_tmpSocialDailyLimitMinutes,_tmpLateNightStartMinute,_tmpMonitoredPackages,_tmpCalendarSyncEnabled,_tmpOnboardingCompleted);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
