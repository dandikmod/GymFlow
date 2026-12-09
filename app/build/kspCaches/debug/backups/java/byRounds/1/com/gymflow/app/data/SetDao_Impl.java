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
import java.lang.Integer;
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
public final class SetDao_Impl implements SetDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SetEntity> __insertionAdapterOfSetEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<SetEntity> __updateAdapterOfSetEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByExercise;

  private final SharedSQLiteStatement __preparedStmtOfDelete;

  private final SharedSQLiteStatement __preparedStmtOfClear;

  public SetDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSetEntity = new EntityInsertionAdapter<SetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `workout_sets` (`id`,`workoutExerciseId`,`setNumber`,`reps`,`weight`,`unit`,`isCompleted`,`rpe`,`restSeconds`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getWorkoutExerciseId());
        statement.bindLong(3, entity.getSetNumber());
        statement.bindLong(4, entity.getReps());
        statement.bindDouble(5, entity.getWeight());
        final String _tmp = __converters.unitToString(entity.getUnit());
        statement.bindString(6, _tmp);
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindDouble(8, entity.getRpe());
        statement.bindLong(9, entity.getRestSeconds());
        statement.bindLong(10, entity.getCompletedAt());
      }
    };
    this.__updateAdapterOfSetEntity = new EntityDeletionOrUpdateAdapter<SetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `workout_sets` SET `id` = ?,`workoutExerciseId` = ?,`setNumber` = ?,`reps` = ?,`weight` = ?,`unit` = ?,`isCompleted` = ?,`rpe` = ?,`restSeconds` = ?,`completedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getWorkoutExerciseId());
        statement.bindLong(3, entity.getSetNumber());
        statement.bindLong(4, entity.getReps());
        statement.bindDouble(5, entity.getWeight());
        final String _tmp = __converters.unitToString(entity.getUnit());
        statement.bindString(6, _tmp);
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindDouble(8, entity.getRpe());
        statement.bindLong(9, entity.getRestSeconds());
        statement.bindLong(10, entity.getCompletedAt());
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteByExercise = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_sets WHERE workoutExerciseId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_sets WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClear = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_sets";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final SetEntity item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSetEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<SetEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSetEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final SetEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSetEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByExercise(final long exerciseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByExercise.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, exerciseId);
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
          __preparedStmtOfDeleteByExercise.release(_stmt);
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
  public Object clear(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClear.acquire();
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
          __preparedStmtOfClear.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SetEntity>> observe(final long exerciseId) {
    final String _sql = "SELECT * FROM workout_sets WHERE workoutExerciseId = ? ORDER BY setNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workout_sets"}, new Callable<List<SetEntity>>() {
      @Override
      @NonNull
      public List<SetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutExerciseId");
          final int _cursorIndexOfSetNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "setNumber");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "weight");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfRpe = CursorUtil.getColumnIndexOrThrow(_cursor, "rpe");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<SetEntity> _result = new ArrayList<SetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SetEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutExerciseId;
            _tmpWorkoutExerciseId = _cursor.getLong(_cursorIndexOfWorkoutExerciseId);
            final int _tmpSetNumber;
            _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeight;
            _tmpWeight = _cursor.getDouble(_cursorIndexOfWeight);
            final WeightUnit _tmpUnit;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnit);
            _tmpUnit = __converters.stringToUnit(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final double _tmpRpe;
            _tmpRpe = _cursor.getDouble(_cursorIndexOfRpe);
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _item = new SetEntity(_tmpId,_tmpWorkoutExerciseId,_tmpSetNumber,_tmpReps,_tmpWeight,_tmpUnit,_tmpIsCompleted,_tmpRpe,_tmpRestSeconds,_tmpCompletedAt);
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
  public Object getByExercise(final long exerciseId,
      final Continuation<? super List<SetEntity>> $completion) {
    final String _sql = "SELECT * FROM workout_sets WHERE workoutExerciseId = ? ORDER BY setNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SetEntity>>() {
      @Override
      @NonNull
      public List<SetEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutExerciseId");
          final int _cursorIndexOfSetNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "setNumber");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "weight");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfRpe = CursorUtil.getColumnIndexOrThrow(_cursor, "rpe");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final List<SetEntity> _result = new ArrayList<SetEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SetEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutExerciseId;
            _tmpWorkoutExerciseId = _cursor.getLong(_cursorIndexOfWorkoutExerciseId);
            final int _tmpSetNumber;
            _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeight;
            _tmpWeight = _cursor.getDouble(_cursorIndexOfWeight);
            final WeightUnit _tmpUnit;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnit);
            _tmpUnit = __converters.stringToUnit(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final double _tmpRpe;
            _tmpRpe = _cursor.getDouble(_cursorIndexOfRpe);
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _item = new SetEntity(_tmpId,_tmpWorkoutExerciseId,_tmpSetNumber,_tmpReps,_tmpWeight,_tmpUnit,_tmpIsCompleted,_tmpRpe,_tmpRestSeconds,_tmpCompletedAt);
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
  public Object get(final long id, final Continuation<? super SetEntity> $completion) {
    final String _sql = "SELECT * FROM workout_sets WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SetEntity>() {
      @Override
      @Nullable
      public SetEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutExerciseId");
          final int _cursorIndexOfSetNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "setNumber");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "weight");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfRpe = CursorUtil.getColumnIndexOrThrow(_cursor, "rpe");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final SetEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutExerciseId;
            _tmpWorkoutExerciseId = _cursor.getLong(_cursorIndexOfWorkoutExerciseId);
            final int _tmpSetNumber;
            _tmpSetNumber = _cursor.getInt(_cursorIndexOfSetNumber);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeight;
            _tmpWeight = _cursor.getDouble(_cursorIndexOfWeight);
            final WeightUnit _tmpUnit;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnit);
            _tmpUnit = __converters.stringToUnit(_tmp);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final double _tmpRpe;
            _tmpRpe = _cursor.getDouble(_cursorIndexOfRpe);
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _result = new SetEntity(_tmpId,_tmpWorkoutExerciseId,_tmpSetNumber,_tmpReps,_tmpWeight,_tmpUnit,_tmpIsCompleted,_tmpRpe,_tmpRestSeconds,_tmpCompletedAt);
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
  public Object maxSetNumber(final long exerciseId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT MAX(setNumber) FROM workout_sets WHERE workoutExerciseId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, exerciseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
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
  public Flow<List<HistorySet>> observeExerciseHistory(final String exerciseId) {
    final String _sql = "\n"
            + "        SELECT s.id AS setId, we.exerciseId AS exerciseId, we.nameTr AS nameTr, we.nameEn AS nameEn,\n"
            + "               we.muscle AS muscle, s.reps AS reps, s.weight AS weight, s.unit AS unit,\n"
            + "               s.completedAt AS completedAt, w.id AS workoutId, w.endTime AS workoutEndTime\n"
            + "        FROM workout_sets s\n"
            + "        JOIN workout_exercises we ON s.workoutExerciseId = we.id\n"
            + "        JOIN workouts w ON we.workoutId = w.id\n"
            + "        WHERE w.status = 'COMPLETED' AND s.isCompleted = 1 AND we.exerciseId = ?\n"
            + "        ORDER BY s.completedAt ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, exerciseId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workout_sets", "workout_exercises",
        "workouts"}, new Callable<List<HistorySet>>() {
      @Override
      @NonNull
      public List<HistorySet> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSetId = 0;
          final int _cursorIndexOfExerciseId = 1;
          final int _cursorIndexOfNameTr = 2;
          final int _cursorIndexOfNameEn = 3;
          final int _cursorIndexOfMuscle = 4;
          final int _cursorIndexOfReps = 5;
          final int _cursorIndexOfWeight = 6;
          final int _cursorIndexOfUnit = 7;
          final int _cursorIndexOfCompletedAt = 8;
          final int _cursorIndexOfWorkoutId = 9;
          final int _cursorIndexOfWorkoutEndTime = 10;
          final List<HistorySet> _result = new ArrayList<HistorySet>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HistorySet _item;
            final long _tmpSetId;
            _tmpSetId = _cursor.getLong(_cursorIndexOfSetId);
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
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeight;
            _tmpWeight = _cursor.getDouble(_cursorIndexOfWeight);
            final WeightUnit _tmpUnit;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfUnit);
            _tmpUnit = __converters.stringToUnit(_tmp_1);
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            final long _tmpWorkoutId;
            _tmpWorkoutId = _cursor.getLong(_cursorIndexOfWorkoutId);
            final long _tmpWorkoutEndTime;
            _tmpWorkoutEndTime = _cursor.getLong(_cursorIndexOfWorkoutEndTime);
            _item = new HistorySet(_tmpSetId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpReps,_tmpWeight,_tmpUnit,_tmpCompletedAt,_tmpWorkoutId,_tmpWorkoutEndTime);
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
  public Flow<List<HistorySet>> observeAllHistory() {
    final String _sql = "\n"
            + "        SELECT s.id AS setId, we.exerciseId AS exerciseId, we.nameTr AS nameTr, we.nameEn AS nameEn,\n"
            + "               we.muscle AS muscle, s.reps AS reps, s.weight AS weight, s.unit AS unit,\n"
            + "               s.completedAt AS completedAt, w.id AS workoutId, w.endTime AS workoutEndTime\n"
            + "        FROM workout_sets s\n"
            + "        JOIN workout_exercises we ON s.workoutExerciseId = we.id\n"
            + "        JOIN workouts w ON we.workoutId = w.id\n"
            + "        WHERE w.status = 'COMPLETED' AND s.isCompleted = 1\n"
            + "        ORDER BY s.completedAt ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workout_sets", "workout_exercises",
        "workouts"}, new Callable<List<HistorySet>>() {
      @Override
      @NonNull
      public List<HistorySet> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSetId = 0;
          final int _cursorIndexOfExerciseId = 1;
          final int _cursorIndexOfNameTr = 2;
          final int _cursorIndexOfNameEn = 3;
          final int _cursorIndexOfMuscle = 4;
          final int _cursorIndexOfReps = 5;
          final int _cursorIndexOfWeight = 6;
          final int _cursorIndexOfUnit = 7;
          final int _cursorIndexOfCompletedAt = 8;
          final int _cursorIndexOfWorkoutId = 9;
          final int _cursorIndexOfWorkoutEndTime = 10;
          final List<HistorySet> _result = new ArrayList<HistorySet>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HistorySet _item;
            final long _tmpSetId;
            _tmpSetId = _cursor.getLong(_cursorIndexOfSetId);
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
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final double _tmpWeight;
            _tmpWeight = _cursor.getDouble(_cursorIndexOfWeight);
            final WeightUnit _tmpUnit;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfUnit);
            _tmpUnit = __converters.stringToUnit(_tmp_1);
            final long _tmpCompletedAt;
            _tmpCompletedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            final long _tmpWorkoutId;
            _tmpWorkoutId = _cursor.getLong(_cursorIndexOfWorkoutId);
            final long _tmpWorkoutEndTime;
            _tmpWorkoutEndTime = _cursor.getLong(_cursorIndexOfWorkoutEndTime);
            _item = new HistorySet(_tmpSetId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpReps,_tmpWeight,_tmpUnit,_tmpCompletedAt,_tmpWorkoutId,_tmpWorkoutEndTime);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM workout_sets";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
