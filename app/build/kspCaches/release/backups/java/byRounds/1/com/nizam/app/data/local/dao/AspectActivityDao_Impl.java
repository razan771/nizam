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
import com.nizam.app.core.model.LifeAspect;
import com.nizam.app.data.local.Converters;
import com.nizam.app.data.local.entity.AspectActivityEntity;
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
public final class AspectActivityDao_Impl implements AspectActivityDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AspectActivityEntity> __insertionAdapterOfAspectActivityEntity;

  private final Converters __converters = new Converters();

  public AspectActivityDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAspectActivityEntity = new EntityInsertionAdapter<AspectActivityEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `aspect_activity` (`id`,`aspect`,`dateEpochDay`,`completedUnits`,`targetUnits`,`lastInteractedAt`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AspectActivityEntity entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromLifeAspect(entity.getAspect());
        statement.bindString(2, _tmp);
        statement.bindLong(3, entity.getDateEpochDay());
        statement.bindLong(4, entity.getCompletedUnits());
        statement.bindLong(5, entity.getTargetUnits());
        statement.bindLong(6, entity.getLastInteractedAt());
      }
    };
  }

  @Override
  public Object upsert(final AspectActivityEntity activity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAspectActivityEntity.insert(activity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AspectActivityEntity>> observeDayActivities(final long dateEpochDay) {
    final String _sql = "SELECT * FROM aspect_activity WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dateEpochDay);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"aspect_activity"}, new Callable<List<AspectActivityEntity>>() {
      @Override
      @NonNull
      public List<AspectActivityEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAspect = CursorUtil.getColumnIndexOrThrow(_cursor, "aspect");
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfCompletedUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "completedUnits");
          final int _cursorIndexOfTargetUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "targetUnits");
          final int _cursorIndexOfLastInteractedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastInteractedAt");
          final List<AspectActivityEntity> _result = new ArrayList<AspectActivityEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AspectActivityEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LifeAspect _tmpAspect;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfAspect);
            _tmpAspect = __converters.toLifeAspect(_tmp);
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpCompletedUnits;
            _tmpCompletedUnits = _cursor.getInt(_cursorIndexOfCompletedUnits);
            final int _tmpTargetUnits;
            _tmpTargetUnits = _cursor.getInt(_cursorIndexOfTargetUnits);
            final long _tmpLastInteractedAt;
            _tmpLastInteractedAt = _cursor.getLong(_cursorIndexOfLastInteractedAt);
            _item = new AspectActivityEntity(_tmpId,_tmpAspect,_tmpDateEpochDay,_tmpCompletedUnits,_tmpTargetUnits,_tmpLastInteractedAt);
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

  @Override
  public Object getDayActivities(final long dateEpochDay,
      final Continuation<? super List<AspectActivityEntity>> $completion) {
    final String _sql = "SELECT * FROM aspect_activity WHERE dateEpochDay = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dateEpochDay);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AspectActivityEntity>>() {
      @Override
      @NonNull
      public List<AspectActivityEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAspect = CursorUtil.getColumnIndexOrThrow(_cursor, "aspect");
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfCompletedUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "completedUnits");
          final int _cursorIndexOfTargetUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "targetUnits");
          final int _cursorIndexOfLastInteractedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastInteractedAt");
          final List<AspectActivityEntity> _result = new ArrayList<AspectActivityEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AspectActivityEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LifeAspect _tmpAspect;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfAspect);
            _tmpAspect = __converters.toLifeAspect(_tmp);
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpCompletedUnits;
            _tmpCompletedUnits = _cursor.getInt(_cursorIndexOfCompletedUnits);
            final int _tmpTargetUnits;
            _tmpTargetUnits = _cursor.getInt(_cursorIndexOfTargetUnits);
            final long _tmpLastInteractedAt;
            _tmpLastInteractedAt = _cursor.getLong(_cursorIndexOfLastInteractedAt);
            _item = new AspectActivityEntity(_tmpId,_tmpAspect,_tmpDateEpochDay,_tmpCompletedUnits,_tmpTargetUnits,_tmpLastInteractedAt);
            _result.add(_item);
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
  public Object getActivity(final LifeAspect aspect, final long dateEpochDay,
      final Continuation<? super AspectActivityEntity> $completion) {
    final String _sql = "SELECT * FROM aspect_activity WHERE aspect = ? AND dateEpochDay = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    final String _tmp = __converters.fromLifeAspect(aspect);
    _statement.bindString(_argIndex, _tmp);
    _argIndex = 2;
    _statement.bindLong(_argIndex, dateEpochDay);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AspectActivityEntity>() {
      @Override
      @Nullable
      public AspectActivityEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAspect = CursorUtil.getColumnIndexOrThrow(_cursor, "aspect");
          final int _cursorIndexOfDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "dateEpochDay");
          final int _cursorIndexOfCompletedUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "completedUnits");
          final int _cursorIndexOfTargetUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "targetUnits");
          final int _cursorIndexOfLastInteractedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastInteractedAt");
          final AspectActivityEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LifeAspect _tmpAspect;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfAspect);
            _tmpAspect = __converters.toLifeAspect(_tmp_1);
            final long _tmpDateEpochDay;
            _tmpDateEpochDay = _cursor.getLong(_cursorIndexOfDateEpochDay);
            final int _tmpCompletedUnits;
            _tmpCompletedUnits = _cursor.getInt(_cursorIndexOfCompletedUnits);
            final int _tmpTargetUnits;
            _tmpTargetUnits = _cursor.getInt(_cursorIndexOfTargetUnits);
            final long _tmpLastInteractedAt;
            _tmpLastInteractedAt = _cursor.getLong(_cursorIndexOfLastInteractedAt);
            _result = new AspectActivityEntity(_tmpId,_tmpAspect,_tmpDateEpochDay,_tmpCompletedUnits,_tmpTargetUnits,_tmpLastInteractedAt);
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
