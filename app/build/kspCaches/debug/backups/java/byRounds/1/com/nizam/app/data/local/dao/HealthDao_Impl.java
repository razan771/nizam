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
import com.nizam.app.data.local.entity.HealthLogEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class HealthDao_Impl implements HealthDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<HealthLogEntity> __insertionAdapterOfHealthLogEntity;

  public HealthDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHealthLogEntity = new EntityInsertionAdapter<HealthLogEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `health_logs` (`dateEpochDay`,`waterCups`,`sleepHours`,`walkedMinutes`,`lateNightWarningsCount`,`screenMinutesBeforeSleep`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HealthLogEntity entity) {
        statement.bindLong(1, entity.getDateEpochDay());
        statement.bindLong(2, entity.getWaterCups());
        statement.bindDouble(3, entity.getSleepHours());
        statement.bindLong(4, entity.getWalkedMinutes());
        statement.bindLong(5, entity.getLateNightWarningsCount());
        statement.bindLong(6, entity.getScreenMinutesBeforeSleep());
      }
    };
  }

  @Override
  public Object upsert(final HealthLogEntity log, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfHealthLogEntity.insert(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<HealthLogEntity> observeDayLog(final long epochDay) {
    final String _sql = "SELECT * FROM health_logs WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, epochDay);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"health_logs"}, new Callable<HealthLogEntity>() {
      @Override
      @Nullable
      public HealthLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfWaterCups = CursorUtil.getColumnIndexOrThrow(_cursor, "waterCups");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepHours");
          final int _cursorIndexOfWalkedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "walkedMinutes");
          final int _cursorIndexOfLateNightWarningsCount = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightWarningsCount");
          final int _cursorIndexOfScreenMinutesBeforeSleep = CursorUtil.getColumnIndexOrThrow(_cursor, "screenMinutesBeforeSleep");
          final HealthLogEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpWaterCups;
            _tmpWaterCups = _cursor.getInt(_cursorIndexOfWaterCups);
            final float _tmpSleepHours;
            _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            final int _tmpWalkedMinutes;
            _tmpWalkedMinutes = _cursor.getInt(_cursorIndexOfWalkedMinutes);
            final int _tmpLateNightWarningsCount;
            _tmpLateNightWarningsCount = _cursor.getInt(_cursorIndexOfLateNightWarningsCount);
            final int _tmpScreenMinutesBeforeSleep;
            _tmpScreenMinutesBeforeSleep = _cursor.getInt(_cursorIndexOfScreenMinutesBeforeSleep);
            _result = new HealthLogEntity(_tmpDateEpochDay,_tmpWaterCups,_tmpSleepHours,_tmpWalkedMinutes,_tmpLateNightWarningsCount,_tmpScreenMinutesBeforeSleep);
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
  public Object getDayLog(final long epochDay,
      final Continuation<? super HealthLogEntity> $completion) {
    final String _sql = "SELECT * FROM health_logs WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, epochDay);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<HealthLogEntity>() {
      @Override
      @Nullable
      public HealthLogEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfWaterCups = CursorUtil.getColumnIndexOrThrow(_cursor, "waterCups");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepHours");
          final int _cursorIndexOfWalkedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "walkedMinutes");
          final int _cursorIndexOfLateNightWarningsCount = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightWarningsCount");
          final int _cursorIndexOfScreenMinutesBeforeSleep = CursorUtil.getColumnIndexOrThrow(_cursor, "screenMinutesBeforeSleep");
          final HealthLogEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpWaterCups;
            _tmpWaterCups = _cursor.getInt(_cursorIndexOfWaterCups);
            final float _tmpSleepHours;
            _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            final int _tmpWalkedMinutes;
            _tmpWalkedMinutes = _cursor.getInt(_cursorIndexOfWalkedMinutes);
            final int _tmpLateNightWarningsCount;
            _tmpLateNightWarningsCount = _cursor.getInt(_cursorIndexOfLateNightWarningsCount);
            final int _tmpScreenMinutesBeforeSleep;
            _tmpScreenMinutesBeforeSleep = _cursor.getInt(_cursorIndexOfScreenMinutesBeforeSleep);
            _result = new HealthLogEntity(_tmpDateEpochDay,_tmpWaterCups,_tmpSleepHours,_tmpWalkedMinutes,_tmpLateNightWarningsCount,_tmpScreenMinutesBeforeSleep);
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

  @Override
  public Flow<List<HealthLogEntity>> observeRecentLogs() {
    final String _sql = "SELECT * FROM health_logs ORDER BY dateEpochDay DESC LIMIT 7";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"health_logs"}, new Callable<List<HealthLogEntity>>() {
      @Override
      @NonNull
      public List<HealthLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfWaterCups = CursorUtil.getColumnIndexOrThrow(_cursor, "waterCups");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleepHours");
          final int _cursorIndexOfWalkedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "walkedMinutes");
          final int _cursorIndexOfLateNightWarningsCount = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightWarningsCount");
          final int _cursorIndexOfScreenMinutesBeforeSleep = CursorUtil.getColumnIndexOrThrow(_cursor, "screenMinutesBeforeSleep");
          final List<HealthLogEntity> _result = new ArrayList<HealthLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HealthLogEntity _item;
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpWaterCups;
            _tmpWaterCups = _cursor.getInt(_cursorIndexOfWaterCups);
            final float _tmpSleepHours;
            _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            final int _tmpWalkedMinutes;
            _tmpWalkedMinutes = _cursor.getInt(_cursorIndexOfWalkedMinutes);
            final int _tmpLateNightWarningsCount;
            _tmpLateNightWarningsCount = _cursor.getInt(_cursorIndexOfLateNightWarningsCount);
            final int _tmpScreenMinutesBeforeSleep;
            _tmpScreenMinutesBeforeSleep = _cursor.getInt(_cursorIndexOfScreenMinutesBeforeSleep);
            _item = new HealthLogEntity(_tmpDateEpochDay,_tmpWaterCups,_tmpSleepHours,_tmpWalkedMinutes,_tmpLateNightWarningsCount,_tmpScreenMinutesBeforeSleep);
            _result.add(_item);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
