package com.nizam.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.nizam.app.data.local.entity.DhikrCategory;
import com.nizam.app.data.local.entity.DhikrEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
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
public final class DhikrDao_Impl implements DhikrDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DhikrEntity> __insertionAdapterOfDhikrEntity;

  private final EntityDeletionOrUpdateAdapter<DhikrEntity> __updateAdapterOfDhikrEntity;

  private final SharedSQLiteStatement __preparedStmtOfResetOutdatedCounts;

  public DhikrDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDhikrEntity = new EntityInsertionAdapter<DhikrEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `dhikr_items` (`id`,`category`,`text`,`benefitNote`,`targetCount`,`currentCount`,`lastResetEpochDay`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DhikrEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, __DhikrCategory_enumToString(entity.getCategory()));
        statement.bindString(3, entity.getText());
        statement.bindString(4, entity.getBenefitNote());
        statement.bindLong(5, entity.getTargetCount());
        statement.bindLong(6, entity.getCurrentCount());
        statement.bindLong(7, entity.getLastResetEpochDay());
      }
    };
    this.__updateAdapterOfDhikrEntity = new EntityDeletionOrUpdateAdapter<DhikrEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `dhikr_items` SET `id` = ?,`category` = ?,`text` = ?,`benefitNote` = ?,`targetCount` = ?,`currentCount` = ?,`lastResetEpochDay` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DhikrEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, __DhikrCategory_enumToString(entity.getCategory()));
        statement.bindString(3, entity.getText());
        statement.bindString(4, entity.getBenefitNote());
        statement.bindLong(5, entity.getTargetCount());
        statement.bindLong(6, entity.getCurrentCount());
        statement.bindLong(7, entity.getLastResetEpochDay());
        statement.bindLong(8, entity.getId());
      }
    };
    this.__preparedStmtOfResetOutdatedCounts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE dhikr_items SET currentCount = 0, lastResetEpochDay = ? WHERE lastResetEpochDay < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<DhikrEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDhikrEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final DhikrEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDhikrEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object resetOutdatedCounts(final long epochDay,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetOutdatedCounts.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, epochDay);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, epochDay);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfResetOutdatedCounts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DhikrEntity>> observeAll() {
    final String _sql = "SELECT * FROM dhikr_items ORDER BY category, id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"dhikr_items"}, new Callable<List<DhikrEntity>>() {
      @Override
      @NonNull
      public List<DhikrEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfBenefitNote = CursorUtil.getColumnIndexOrThrow(_cursor, "benefitNote");
          final int _cursorIndexOfTargetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "targetCount");
          final int _cursorIndexOfCurrentCount = CursorUtil.getColumnIndexOrThrow(_cursor, "currentCount");
          final int _cursorIndexOfLastResetEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastResetEpochDay");
          final List<DhikrEntity> _result = new ArrayList<DhikrEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DhikrEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DhikrCategory _tmpCategory;
            _tmpCategory = __DhikrCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpBenefitNote;
            _tmpBenefitNote = _cursor.getString(_cursorIndexOfBenefitNote);
            final int _tmpTargetCount;
            _tmpTargetCount = _cursor.getInt(_cursorIndexOfTargetCount);
            final int _tmpCurrentCount;
            _tmpCurrentCount = _cursor.getInt(_cursorIndexOfCurrentCount);
            final long _tmpLastResetEpochDay;
            _tmpLastResetEpochDay = _cursor.getLong(_cursorIndexOfLastResetEpochDay);
            _item = new DhikrEntity(_tmpId,_tmpCategory,_tmpText,_tmpBenefitNote,_tmpTargetCount,_tmpCurrentCount,_tmpLastResetEpochDay);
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
  public Flow<List<DhikrEntity>> observeByCategory(final DhikrCategory category) {
    final String _sql = "SELECT * FROM dhikr_items WHERE category = ? ORDER BY id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, __DhikrCategory_enumToString(category));
    return CoroutinesRoom.createFlow(__db, false, new String[] {"dhikr_items"}, new Callable<List<DhikrEntity>>() {
      @Override
      @NonNull
      public List<DhikrEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfBenefitNote = CursorUtil.getColumnIndexOrThrow(_cursor, "benefitNote");
          final int _cursorIndexOfTargetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "targetCount");
          final int _cursorIndexOfCurrentCount = CursorUtil.getColumnIndexOrThrow(_cursor, "currentCount");
          final int _cursorIndexOfLastResetEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastResetEpochDay");
          final List<DhikrEntity> _result = new ArrayList<DhikrEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DhikrEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DhikrCategory _tmpCategory;
            _tmpCategory = __DhikrCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpBenefitNote;
            _tmpBenefitNote = _cursor.getString(_cursorIndexOfBenefitNote);
            final int _tmpTargetCount;
            _tmpTargetCount = _cursor.getInt(_cursorIndexOfTargetCount);
            final int _tmpCurrentCount;
            _tmpCurrentCount = _cursor.getInt(_cursorIndexOfCurrentCount);
            final long _tmpLastResetEpochDay;
            _tmpLastResetEpochDay = _cursor.getLong(_cursorIndexOfLastResetEpochDay);
            _item = new DhikrEntity(_tmpId,_tmpCategory,_tmpText,_tmpBenefitNote,_tmpTargetCount,_tmpCurrentCount,_tmpLastResetEpochDay);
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
  public Object getAll(final Continuation<? super List<DhikrEntity>> $completion) {
    final String _sql = "SELECT * FROM dhikr_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DhikrEntity>>() {
      @Override
      @NonNull
      public List<DhikrEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfBenefitNote = CursorUtil.getColumnIndexOrThrow(_cursor, "benefitNote");
          final int _cursorIndexOfTargetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "targetCount");
          final int _cursorIndexOfCurrentCount = CursorUtil.getColumnIndexOrThrow(_cursor, "currentCount");
          final int _cursorIndexOfLastResetEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastResetEpochDay");
          final List<DhikrEntity> _result = new ArrayList<DhikrEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DhikrEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DhikrCategory _tmpCategory;
            _tmpCategory = __DhikrCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpBenefitNote;
            _tmpBenefitNote = _cursor.getString(_cursorIndexOfBenefitNote);
            final int _tmpTargetCount;
            _tmpTargetCount = _cursor.getInt(_cursorIndexOfTargetCount);
            final int _tmpCurrentCount;
            _tmpCurrentCount = _cursor.getInt(_cursorIndexOfCurrentCount);
            final long _tmpLastResetEpochDay;
            _tmpLastResetEpochDay = _cursor.getLong(_cursorIndexOfLastResetEpochDay);
            _item = new DhikrEntity(_tmpId,_tmpCategory,_tmpText,_tmpBenefitNote,_tmpTargetCount,_tmpCurrentCount,_tmpLastResetEpochDay);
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
  public Object getById(final long id, final Continuation<? super DhikrEntity> $completion) {
    final String _sql = "SELECT * FROM dhikr_items WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DhikrEntity>() {
      @Override
      @Nullable
      public DhikrEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfBenefitNote = CursorUtil.getColumnIndexOrThrow(_cursor, "benefitNote");
          final int _cursorIndexOfTargetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "targetCount");
          final int _cursorIndexOfCurrentCount = CursorUtil.getColumnIndexOrThrow(_cursor, "currentCount");
          final int _cursorIndexOfLastResetEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastResetEpochDay");
          final DhikrEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DhikrCategory _tmpCategory;
            _tmpCategory = __DhikrCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpBenefitNote;
            _tmpBenefitNote = _cursor.getString(_cursorIndexOfBenefitNote);
            final int _tmpTargetCount;
            _tmpTargetCount = _cursor.getInt(_cursorIndexOfTargetCount);
            final int _tmpCurrentCount;
            _tmpCurrentCount = _cursor.getInt(_cursorIndexOfCurrentCount);
            final long _tmpLastResetEpochDay;
            _tmpLastResetEpochDay = _cursor.getLong(_cursorIndexOfLastResetEpochDay);
            _result = new DhikrEntity(_tmpId,_tmpCategory,_tmpText,_tmpBenefitNote,_tmpTargetCount,_tmpCurrentCount,_tmpLastResetEpochDay);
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

  private String __DhikrCategory_enumToString(@NonNull final DhikrCategory _value) {
    switch (_value) {
      case MORNING: return "MORNING";
      case EVENING: return "EVENING";
      case SLEEP: return "SLEEP";
      case GENERAL: return "GENERAL";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private DhikrCategory __DhikrCategory_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MORNING": return DhikrCategory.MORNING;
      case "EVENING": return DhikrCategory.EVENING;
      case "SLEEP": return DhikrCategory.SLEEP;
      case "GENERAL": return DhikrCategory.GENERAL;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
