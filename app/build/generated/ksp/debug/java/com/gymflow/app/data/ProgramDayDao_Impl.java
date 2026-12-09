package com.gymflow.app.data;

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
import java.lang.Class;
import java.lang.Exception;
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
public final class ProgramDayDao_Impl implements ProgramDayDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProgramDayEntity> __insertionAdapterOfProgramDayEntity;

  private final EntityDeletionOrUpdateAdapter<ProgramDayEntity> __updateAdapterOfProgramDayEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByProgram;

  public ProgramDayDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProgramDayEntity = new EntityInsertionAdapter<ProgramDayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `program_days` (`id`,`programId`,`nameTr`,`nameEn`,`dayOfWeek`,`orderIndex`,`isRestDay`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProgramDayEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProgramId());
        statement.bindString(3, entity.getNameTr());
        statement.bindString(4, entity.getNameEn());
        statement.bindLong(5, entity.getDayOfWeek());
        statement.bindLong(6, entity.getOrderIndex());
        final int _tmp = entity.isRestDay() ? 1 : 0;
        statement.bindLong(7, _tmp);
      }
    };
    this.__updateAdapterOfProgramDayEntity = new EntityDeletionOrUpdateAdapter<ProgramDayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `program_days` SET `id` = ?,`programId` = ?,`nameTr` = ?,`nameEn` = ?,`dayOfWeek` = ?,`orderIndex` = ?,`isRestDay` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProgramDayEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProgramId());
        statement.bindString(3, entity.getNameTr());
        statement.bindString(4, entity.getNameEn());
        statement.bindLong(5, entity.getDayOfWeek());
        statement.bindLong(6, entity.getOrderIndex());
        final int _tmp = entity.isRestDay() ? 1 : 0;
        statement.bindLong(7, _tmp);
        statement.bindLong(8, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteByProgram = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM program_days WHERE programId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProgramDayEntity day, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProgramDayEntity.insertAndReturnId(day);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ProgramDayEntity> days,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProgramDayEntity.insert(days);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ProgramDayEntity day, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProgramDayEntity.handle(day);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByProgram(final long programId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByProgram.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, programId);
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
          __preparedStmtOfDeleteByProgram.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProgramDayEntity>> observeByProgram(final long programId) {
    final String _sql = "SELECT * FROM program_days WHERE programId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, programId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"program_days"}, new Callable<List<ProgramDayEntity>>() {
      @Override
      @NonNull
      public List<ProgramDayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfDayOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "dayOfWeek");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfIsRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isRestDay");
          final List<ProgramDayEntity> _result = new ArrayList<ProgramDayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProgramDayEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProgramId;
            _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final int _tmpDayOfWeek;
            _tmpDayOfWeek = _cursor.getInt(_cursorIndexOfDayOfWeek);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final boolean _tmpIsRestDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRestDay);
            _tmpIsRestDay = _tmp != 0;
            _item = new ProgramDayEntity(_tmpId,_tmpProgramId,_tmpNameTr,_tmpNameEn,_tmpDayOfWeek,_tmpOrderIndex,_tmpIsRestDay);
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
  public Object getByProgram(final long programId,
      final Continuation<? super List<ProgramDayEntity>> $completion) {
    final String _sql = "SELECT * FROM program_days WHERE programId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, programId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ProgramDayEntity>>() {
      @Override
      @NonNull
      public List<ProgramDayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfDayOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "dayOfWeek");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfIsRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isRestDay");
          final List<ProgramDayEntity> _result = new ArrayList<ProgramDayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProgramDayEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProgramId;
            _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final int _tmpDayOfWeek;
            _tmpDayOfWeek = _cursor.getInt(_cursorIndexOfDayOfWeek);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final boolean _tmpIsRestDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRestDay);
            _tmpIsRestDay = _tmp != 0;
            _item = new ProgramDayEntity(_tmpId,_tmpProgramId,_tmpNameTr,_tmpNameEn,_tmpDayOfWeek,_tmpOrderIndex,_tmpIsRestDay);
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
  public Object getForWeekday(final long programId, final int dayOfWeek,
      final Continuation<? super ProgramDayEntity> $completion) {
    final String _sql = "SELECT * FROM program_days WHERE programId = ? AND dayOfWeek = ? ORDER BY orderIndex ASC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, programId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, dayOfWeek);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProgramDayEntity>() {
      @Override
      @Nullable
      public ProgramDayEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfDayOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "dayOfWeek");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfIsRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "isRestDay");
          final ProgramDayEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProgramId;
            _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final int _tmpDayOfWeek;
            _tmpDayOfWeek = _cursor.getInt(_cursorIndexOfDayOfWeek);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final boolean _tmpIsRestDay;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsRestDay);
            _tmpIsRestDay = _tmp != 0;
            _result = new ProgramDayEntity(_tmpId,_tmpProgramId,_tmpNameTr,_tmpNameEn,_tmpDayOfWeek,_tmpOrderIndex,_tmpIsRestDay);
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
