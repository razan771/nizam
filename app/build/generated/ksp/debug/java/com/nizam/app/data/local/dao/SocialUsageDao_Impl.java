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
import com.nizam.app.data.local.entity.SocialUsageEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SocialUsageDao_Impl implements SocialUsageDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SocialUsageEntity> __insertionAdapterOfSocialUsageEntity;

  public SocialUsageDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSocialUsageEntity = new EntityInsertionAdapter<SocialUsageEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `social_usage_daily` (`dateEpochDay`,`totalSocialMinutes`,`lateNightSocialMinutes`,`lastAlertAt`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SocialUsageEntity entity) {
        statement.bindLong(1, entity.getDateEpochDay());
        statement.bindLong(2, entity.getTotalSocialMinutes());
        statement.bindLong(3, entity.getLateNightSocialMinutes());
        statement.bindLong(4, entity.getLastAlertAt());
      }
    };
  }

  @Override
  public Object upsert(final SocialUsageEntity usage,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSocialUsageEntity.insert(usage);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<SocialUsageEntity> observeDayUsage(final long dateEpochDay) {
    final String _sql = "SELECT * FROM social_usage_daily WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dateEpochDay);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"social_usage_daily"}, new Callable<SocialUsageEntity>() {
      @Override
      @Nullable
      public SocialUsageEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfTotalSocialMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSocialMinutes");
          final int _cursorIndexOfLateNightSocialMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightSocialMinutes");
          final int _cursorIndexOfLastAlertAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastAlertAt");
          final SocialUsageEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpTotalSocialMinutes;
            _tmpTotalSocialMinutes = _cursor.getInt(_cursorIndexOfTotalSocialMinutes);
            final int _tmpLateNightSocialMinutes;
            _tmpLateNightSocialMinutes = _cursor.getInt(_cursorIndexOfLateNightSocialMinutes);
            final long _tmpLastAlertAt;
            _tmpLastAlertAt = _cursor.getLong(_cursorIndexOfLastAlertAt);
            _result = new SocialUsageEntity(_tmpDateEpochDay,_tmpTotalSocialMinutes,_tmpLateNightSocialMinutes,_tmpLastAlertAt);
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
  public Object getDayUsage(final long dateEpochDay,
      final Continuation<? super SocialUsageEntity> $completion) {
    final String _sql = "SELECT * FROM social_usage_daily WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dateEpochDay);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SocialUsageEntity>() {
      @Override
      @Nullable
      public SocialUsageEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfTotalSocialMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSocialMinutes");
          final int _cursorIndexOfLateNightSocialMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "lateNightSocialMinutes");
          final int _cursorIndexOfLastAlertAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastAlertAt");
          final SocialUsageEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpTotalSocialMinutes;
            _tmpTotalSocialMinutes = _cursor.getInt(_cursorIndexOfTotalSocialMinutes);
            final int _tmpLateNightSocialMinutes;
            _tmpLateNightSocialMinutes = _cursor.getInt(_cursorIndexOfLateNightSocialMinutes);
            final long _tmpLastAlertAt;
            _tmpLastAlertAt = _cursor.getLong(_cursorIndexOfLastAlertAt);
            _result = new SocialUsageEntity(_tmpDateEpochDay,_tmpTotalSocialMinutes,_tmpLateNightSocialMinutes,_tmpLastAlertAt);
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
