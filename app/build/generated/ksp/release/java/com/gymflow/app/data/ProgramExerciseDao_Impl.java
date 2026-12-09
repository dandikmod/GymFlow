package com.gymflow.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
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
public final class ProgramExerciseDao_Impl implements ProgramExerciseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProgramExerciseEntity> __insertionAdapterOfProgramExerciseEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<ProgramExerciseEntity> __updateAdapterOfProgramExerciseEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByDay;

  private final SharedSQLiteStatement __preparedStmtOfDelete;

  public ProgramExerciseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProgramExerciseEntity = new EntityInsertionAdapter<ProgramExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `program_exercises` (`id`,`programDayId`,`exerciseId`,`nameTr`,`nameEn`,`muscle`,`orderIndex`,`targetSets`,`targetReps`,`restSeconds`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProgramExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProgramDayId());
        statement.bindString(3, entity.getExerciseId());
        statement.bindString(4, entity.getNameTr());
        statement.bindString(5, entity.getNameEn());
        final String _tmp = __converters.muscleToString(entity.getMuscle());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getOrderIndex());
        statement.bindLong(8, entity.getTargetSets());
        statement.bindString(9, entity.getTargetReps());
        statement.bindLong(10, entity.getRestSeconds());
        statement.bindString(11, entity.getNotes());
      }
    };
    this.__updateAdapterOfProgramExerciseEntity = new EntityDeletionOrUpdateAdapter<ProgramExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `program_exercises` SET `id` = ?,`programDayId` = ?,`exerciseId` = ?,`nameTr` = ?,`nameEn` = ?,`muscle` = ?,`orderIndex` = ?,`targetSets` = ?,`targetReps` = ?,`restSeconds` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProgramExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProgramDayId());
        statement.bindString(3, entity.getExerciseId());
        statement.bindString(4, entity.getNameTr());
        statement.bindString(5, entity.getNameEn());
        final String _tmp = __converters.muscleToString(entity.getMuscle());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getOrderIndex());
        statement.bindLong(8, entity.getTargetSets());
        statement.bindString(9, entity.getTargetReps());
        statement.bindLong(10, entity.getRestSeconds());
        statement.bindString(11, entity.getNotes());
        statement.bindLong(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteByDay = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM program_exercises WHERE programDayId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM program_exercises WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProgramExerciseEntity item,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProgramExerciseEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ProgramExerciseEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProgramExerciseEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ProgramExerciseEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProgramExerciseEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByDay(final long dayId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByDay.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, dayId);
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
          __preparedStmtOfDeleteByDay.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDelete.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDelete.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProgramExerciseEntity>> observeByDay(final long dayId) {
    final String _sql = "SELECT * FROM program_exercises WHERE programDayId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dayId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"program_exercises"}, new Callable<List<ProgramExerciseEntity>>() {
      @Override
      @NonNull
      public List<ProgramExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfTargetSets = CursorUtil.getColumnIndexOrThrow(_cursor, "targetSets");
          final int _cursorIndexOfTargetReps = CursorUtil.getColumnIndexOrThrow(_cursor, "targetReps");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<ProgramExerciseEntity> _result = new ArrayList<ProgramExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProgramExerciseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProgramDayId;
            _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            final String _tmpExerciseId;
            _tmpExerciseId = _cursor.getString(_cursorIndexOfExerciseId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final int _tmpTargetSets;
            _tmpTargetSets = _cursor.getInt(_cursorIndexOfTargetSets);
            final String _tmpTargetReps;
            _tmpTargetReps = _cursor.getString(_cursorIndexOfTargetReps);
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new ProgramExerciseEntity(_tmpId,_tmpProgramDayId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpOrderIndex,_tmpTargetSets,_tmpTargetReps,_tmpRestSeconds,_tmpNotes);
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
  public Object getByDay(final long dayId,
      final Continuation<? super List<ProgramExerciseEntity>> $completion) {
    final String _sql = "SELECT * FROM program_exercises WHERE programDayId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dayId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ProgramExerciseEntity>>() {
      @Override
      @NonNull
      public List<ProgramExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfTargetSets = CursorUtil.getColumnIndexOrThrow(_cursor, "targetSets");
          final int _cursorIndexOfTargetReps = CursorUtil.getColumnIndexOrThrow(_cursor, "targetReps");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<ProgramExerciseEntity> _result = new ArrayList<ProgramExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProgramExerciseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProgramDayId;
            _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            final String _tmpExerciseId;
            _tmpExerciseId = _cursor.getString(_cursorIndexOfExerciseId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final int _tmpTargetSets;
            _tmpTargetSets = _cursor.getInt(_cursorIndexOfTargetSets);
            final String _tmpTargetReps;
            _tmpTargetReps = _cursor.getString(_cursorIndexOfTargetReps);
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new ProgramExerciseEntity(_tmpId,_tmpProgramDayId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpOrderIndex,_tmpTargetSets,_tmpTargetReps,_tmpRestSeconds,_tmpNotes);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
