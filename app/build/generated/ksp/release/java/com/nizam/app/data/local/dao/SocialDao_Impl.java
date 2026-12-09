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
import com.nizam.app.data.local.entity.SocialEventEntity;
import com.nizam.app.data.local.entity.SocialRelationType;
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
public final class SocialDao_Impl implements SocialDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SocialEventEntity> __insertionAdapterOfSocialEventEntity;

  private final EntityDeletionOrUpdateAdapter<SocialEventEntity> __deletionAdapterOfSocialEventEntity;

  private final EntityDeletionOrUpdateAdapter<SocialEventEntity> __updateAdapterOfSocialEventEntity;

  public SocialDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSocialEventEntity = new EntityInsertionAdapter<SocialEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `social_events` (`id`,`title`,`relationType`,`eventDateEpochDay`,`isAnnual`,`notes`,`calendarEventId`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SocialEventEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, __SocialRelationType_enumToString(entity.getRelationType()));
        statement.bindLong(4, entity.getEventDateEpochDay());
        final int _tmp = entity.isAnnual() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindString(6, entity.getNotes());
        if (entity.getCalendarEventId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getCalendarEventId());
        }
      }
    };
    this.__deletionAdapterOfSocialEventEntity = new EntityDeletionOrUpdateAdapter<SocialEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `social_events` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SocialEventEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSocialEventEntity = new EntityDeletionOrUpdateAdapter<SocialEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `social_events` SET `id` = ?,`title` = ?,`relationType` = ?,`eventDateEpochDay` = ?,`isAnnual` = ?,`notes` = ?,`calendarEventId` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SocialEventEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, __SocialRelationType_enumToString(entity.getRelationType()));
        statement.bindLong(4, entity.getEventDateEpochDay());
        final int _tmp = entity.isAnnual() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindString(6, entity.getNotes());
        if (entity.getCalendarEventId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getCalendarEventId());
        }
        statement.bindLong(8, entity.getId());
      }
    };
  }

  @Override
  public Object insertEvent(final SocialEventEntity event,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSocialEventEntity.insertAndReturnId(event);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteEvent(final SocialEventEntity event,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSocialEventEntity.handle(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateEvent(final SocialEventEntity event,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSocialEventEntity.handle(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SocialEventEntity>> observeEvents() {
    final String _sql = "SELECT * FROM social_events ORDER BY eventDateEpochDay ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"social_events"}, new Callable<List<SocialEventEntity>>() {
      @Override
      @NonNull
      public List<SocialEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfRelationType = CursorUtil.getColumnIndexOrThrow(_cursor, "relationType");
          final int _cursorIndexOfEventDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "eventDateEpochDay");
          final int _cursorIndexOfIsAnnual = CursorUtil.getColumnIndexOrThrow(_cursor, "isAnnual");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCalendarEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "calendarEventId");
          final List<SocialEventEntity> _result = new ArrayList<SocialEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SocialEventEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final SocialRelationType _tmpRelationType;
            _tmpRelationType = __SocialRelationType_stringToEnum(_cursor.getString(_cursorIndexOfRelationType));
            final long _tmpEventDateEpochDay;
            _tmpEventDateEpochDay = _cursor.getLong(_cursorIndexOfEventDateEpochDay);
            final boolean _tmpIsAnnual;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsAnnual);
            _tmpIsAnnual = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Long _tmpCalendarEventId;
            if (_cursor.isNull(_cursorIndexOfCalendarEventId)) {
              _tmpCalendarEventId = null;
            } else {
              _tmpCalendarEventId = _cursor.getLong(_cursorIndexOfCalendarEventId);
            }
            _item = new SocialEventEntity(_tmpId,_tmpTitle,_tmpRelationType,_tmpEventDateEpochDay,_tmpIsAnnual,_tmpNotes,_tmpCalendarEventId);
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
  public Object getById(final long id, final Continuation<? super SocialEventEntity> $completion) {
    final String _sql = "SELECT * FROM social_events WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SocialEventEntity>() {
      @Override
      @Nullable
      public SocialEventEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfRelationType = CursorUtil.getColumnIndexOrThrow(_cursor, "relationType");
          final int _cursorIndexOfEventDateEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "eventDateEpochDay");
          final int _cursorIndexOfIsAnnual = CursorUtil.getColumnIndexOrThrow(_cursor, "isAnnual");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCalendarEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "calendarEventId");
          final SocialEventEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final SocialRelationType _tmpRelationType;
            _tmpRelationType = __SocialRelationType_stringToEnum(_cursor.getString(_cursorIndexOfRelationType));
            final long _tmpEventDateEpochDay;
            _tmpEventDateEpochDay = _cursor.getLong(_cursorIndexOfEventDateEpochDay);
            final boolean _tmpIsAnnual;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsAnnual);
            _tmpIsAnnual = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Long _tmpCalendarEventId;
            if (_cursor.isNull(_cursorIndexOfCalendarEventId)) {
              _tmpCalendarEventId = null;
            } else {
              _tmpCalendarEventId = _cursor.getLong(_cursorIndexOfCalendarEventId);
            }
            _result = new SocialEventEntity(_tmpId,_tmpTitle,_tmpRelationType,_tmpEventDateEpochDay,_tmpIsAnnual,_tmpNotes,_tmpCalendarEventId);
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

  private String __SocialRelationType_enumToString(@NonNull final SocialRelationType _value) {
    switch (_value) {
      case MOTHER: return "MOTHER";
      case FATHER: return "FATHER";
      case SPOUSE: return "SPOUSE";
      case CHILDREN: return "CHILDREN";
      case FAMILY: return "FAMILY";
      case FRIEND: return "FRIEND";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private SocialRelationType __SocialRelationType_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MOTHER": return SocialRelationType.MOTHER;
      case "FATHER": return SocialRelationType.FATHER;
      case "SPOUSE": return SocialRelationType.SPOUSE;
      case "CHILDREN": return SocialRelationType.CHILDREN;
      case "FAMILY": return SocialRelationType.FAMILY;
      case "FRIEND": return SocialRelationType.FRIEND;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
