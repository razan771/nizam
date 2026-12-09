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
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.nizam.app.data.local.entity.CareCategory;
import com.nizam.app.data.local.entity.PersonalCareEntity;
import com.nizam.app.data.local.entity.VoiceAlarmEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Long;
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
public final class PersonalDao_Impl implements PersonalDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<VoiceAlarmEntity> __insertionAdapterOfVoiceAlarmEntity;

  private final EntityInsertionAdapter<PersonalCareEntity> __insertionAdapterOfPersonalCareEntity;

  private final EntityDeletionOrUpdateAdapter<VoiceAlarmEntity> __deletionAdapterOfVoiceAlarmEntity;

  private final EntityDeletionOrUpdateAdapter<VoiceAlarmEntity> __updateAdapterOfVoiceAlarmEntity;

  private final EntityDeletionOrUpdateAdapter<PersonalCareEntity> __updateAdapterOfPersonalCareEntity;

  public PersonalDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVoiceAlarmEntity = new EntityInsertionAdapter<VoiceAlarmEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `voice_alarms` (`id`,`rawText`,`spokenMessage`,`hour`,`minute`,`isEnabled`,`nextTriggerMillis`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VoiceAlarmEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getRawText());
        statement.bindString(3, entity.getSpokenMessage());
        statement.bindLong(4, entity.getHour());
        statement.bindLong(5, entity.getMinute());
        final int _tmp = entity.isEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getNextTriggerMillis());
      }
    };
    this.__insertionAdapterOfPersonalCareEntity = new EntityInsertionAdapter<PersonalCareEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `personal_care_items` (`id`,`title`,`category`,`frequencyDays`,`lastDoneAt`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonalCareEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, __CareCategory_enumToString(entity.getCategory()));
        statement.bindLong(4, entity.getFrequencyDays());
        statement.bindLong(5, entity.getLastDoneAt());
      }
    };
    this.__deletionAdapterOfVoiceAlarmEntity = new EntityDeletionOrUpdateAdapter<VoiceAlarmEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `voice_alarms` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VoiceAlarmEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfVoiceAlarmEntity = new EntityDeletionOrUpdateAdapter<VoiceAlarmEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `voice_alarms` SET `id` = ?,`rawText` = ?,`spokenMessage` = ?,`hour` = ?,`minute` = ?,`isEnabled` = ?,`nextTriggerMillis` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VoiceAlarmEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getRawText());
        statement.bindString(3, entity.getSpokenMessage());
        statement.bindLong(4, entity.getHour());
        statement.bindLong(5, entity.getMinute());
        final int _tmp = entity.isEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getNextTriggerMillis());
        statement.bindLong(8, entity.getId());
      }
    };
    this.__updateAdapterOfPersonalCareEntity = new EntityDeletionOrUpdateAdapter<PersonalCareEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `personal_care_items` SET `id` = ?,`title` = ?,`category` = ?,`frequencyDays` = ?,`lastDoneAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonalCareEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, __CareCategory_enumToString(entity.getCategory()));
        statement.bindLong(4, entity.getFrequencyDays());
        statement.bindLong(5, entity.getLastDoneAt());
        statement.bindLong(6, entity.getId());
      }
    };
  }

  @Override
  public Object insertAlarm(final VoiceAlarmEntity alarm,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfVoiceAlarmEntity.insertAndReturnId(alarm);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertCareItems(final List<PersonalCareEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPersonalCareEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAlarm(final VoiceAlarmEntity alarm,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfVoiceAlarmEntity.handle(alarm);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateAlarm(final VoiceAlarmEntity alarm,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfVoiceAlarmEntity.handle(alarm);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCareItem(final PersonalCareEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPersonalCareEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<VoiceAlarmEntity>> observeAlarms() {
    final String _sql = "SELECT * FROM voice_alarms ORDER BY hour, minute";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"voice_alarms"}, new Callable<List<VoiceAlarmEntity>>() {
      @Override
      @NonNull
      public List<VoiceAlarmEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRawText = CursorUtil.getColumnIndexOrThrow(_cursor, "rawText");
          final int _cursorIndexOfSpokenMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "spokenMessage");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfNextTriggerMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "nextTriggerMillis");
          final List<VoiceAlarmEntity> _result = new ArrayList<VoiceAlarmEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VoiceAlarmEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpRawText;
            _tmpRawText = _cursor.getString(_cursorIndexOfRawText);
            final String _tmpSpokenMessage;
            _tmpSpokenMessage = _cursor.getString(_cursorIndexOfSpokenMessage);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final boolean _tmpIsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp != 0;
            final long _tmpNextTriggerMillis;
            _tmpNextTriggerMillis = _cursor.getLong(_cursorIndexOfNextTriggerMillis);
            _item = new VoiceAlarmEntity(_tmpId,_tmpRawText,_tmpSpokenMessage,_tmpHour,_tmpMinute,_tmpIsEnabled,_tmpNextTriggerMillis);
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
  public Object getEnabledAlarms(final Continuation<? super List<VoiceAlarmEntity>> $completion) {
    final String _sql = "SELECT * FROM voice_alarms WHERE isEnabled = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VoiceAlarmEntity>>() {
      @Override
      @NonNull
      public List<VoiceAlarmEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRawText = CursorUtil.getColumnIndexOrThrow(_cursor, "rawText");
          final int _cursorIndexOfSpokenMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "spokenMessage");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfNextTriggerMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "nextTriggerMillis");
          final List<VoiceAlarmEntity> _result = new ArrayList<VoiceAlarmEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VoiceAlarmEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpRawText;
            _tmpRawText = _cursor.getString(_cursorIndexOfRawText);
            final String _tmpSpokenMessage;
            _tmpSpokenMessage = _cursor.getString(_cursorIndexOfSpokenMessage);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final boolean _tmpIsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp != 0;
            final long _tmpNextTriggerMillis;
            _tmpNextTriggerMillis = _cursor.getLong(_cursorIndexOfNextTriggerMillis);
            _item = new VoiceAlarmEntity(_tmpId,_tmpRawText,_tmpSpokenMessage,_tmpHour,_tmpMinute,_tmpIsEnabled,_tmpNextTriggerMillis);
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
  public Object getAlarmById(final long id,
      final Continuation<? super VoiceAlarmEntity> $completion) {
    final String _sql = "SELECT * FROM voice_alarms WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<VoiceAlarmEntity>() {
      @Override
      @Nullable
      public VoiceAlarmEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRawText = CursorUtil.getColumnIndexOrThrow(_cursor, "rawText");
          final int _cursorIndexOfSpokenMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "spokenMessage");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfNextTriggerMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "nextTriggerMillis");
          final VoiceAlarmEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpRawText;
            _tmpRawText = _cursor.getString(_cursorIndexOfRawText);
            final String _tmpSpokenMessage;
            _tmpSpokenMessage = _cursor.getString(_cursorIndexOfSpokenMessage);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final boolean _tmpIsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp != 0;
            final long _tmpNextTriggerMillis;
            _tmpNextTriggerMillis = _cursor.getLong(_cursorIndexOfNextTriggerMillis);
            _result = new VoiceAlarmEntity(_tmpId,_tmpRawText,_tmpSpokenMessage,_tmpHour,_tmpMinute,_tmpIsEnabled,_tmpNextTriggerMillis);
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
  public Flow<List<PersonalCareEntity>> observeCareItems() {
    final String _sql = "SELECT * FROM personal_care_items ORDER BY category, id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"personal_care_items"}, new Callable<List<PersonalCareEntity>>() {
      @Override
      @NonNull
      public List<PersonalCareEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFrequencyDays = CursorUtil.getColumnIndexOrThrow(_cursor, "frequencyDays");
          final int _cursorIndexOfLastDoneAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastDoneAt");
          final List<PersonalCareEntity> _result = new ArrayList<PersonalCareEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonalCareEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final CareCategory _tmpCategory;
            _tmpCategory = __CareCategory_stringToEnum(_cursor.getString(_cursorIndexOfCategory));
            final int _tmpFrequencyDays;
            _tmpFrequencyDays = _cursor.getInt(_cursorIndexOfFrequencyDays);
            final long _tmpLastDoneAt;
            _tmpLastDoneAt = _cursor.getLong(_cursorIndexOfLastDoneAt);
            _item = new PersonalCareEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpFrequencyDays,_tmpLastDoneAt);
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

  private String __CareCategory_enumToString(@NonNull final CareCategory _value) {
    switch (_value) {
      case FITRAH: return "FITRAH";
      case SELF_CARE: return "SELF_CARE";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private CareCategory __CareCategory_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "FITRAH": return CareCategory.FITRAH;
      case "SELF_CARE": return CareCategory.SELF_CARE;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
