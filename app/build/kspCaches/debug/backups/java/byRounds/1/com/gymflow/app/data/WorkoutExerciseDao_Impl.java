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
public final class WorkoutExerciseDao_Impl implements WorkoutExerciseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WorkoutExerciseEntity> __insertionAdapterOfWorkoutExerciseEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<WorkoutExerciseEntity> __updateAdapterOfWorkoutExerciseEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByWorkout;

  private final SharedSQLiteStatement __preparedStmtOfDelete;

  public WorkoutExerciseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWorkoutExerciseEntity = new EntityInsertionAdapter<WorkoutExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `workout_exercises` (`id`,`workoutId`,`exerciseId`,`nameTr`,`nameEn`,`muscle`,`orderIndex`,`targetSets`,`restSeconds`,`targetReps`,`notes`,`difficultyRating`,`isCompleted`,`stoppedForPain`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getWorkoutId());
        statement.bindString(3, entity.getExerciseId());
        statement.bindString(4, entity.getNameTr());
        statement.bindString(5, entity.getNameEn());
        final String _tmp = __converters.muscleToString(entity.getMuscle());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getOrderIndex());
        statement.bindLong(8, entity.getTargetSets());
        statement.bindLong(9, entity.getRestSeconds());
        statement.bindString(10, entity.getTargetReps());
        statement.bindString(11, entity.getNotes());
        statement.bindLong(12, entity.getDifficultyRating());
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        final int _tmp_2 = entity.getStoppedForPain() ? 1 : 0;
        statement.bindLong(14, _tmp_2);
      }
    };
    this.__updateAdapterOfWorkoutExerciseEntity = new EntityDeletionOrUpdateAdapter<WorkoutExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `workout_exercises` SET `id` = ?,`workoutId` = ?,`exerciseId` = ?,`nameTr` = ?,`nameEn` = ?,`muscle` = ?,`orderIndex` = ?,`targetSets` = ?,`restSeconds` = ?,`targetReps` = ?,`notes` = ?,`difficultyRating` = ?,`isCompleted` = ?,`stoppedForPain` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutExerciseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getWorkoutId());
        statement.bindString(3, entity.getExerciseId());
        statement.bindString(4, entity.getNameTr());
        statement.bindString(5, entity.getNameEn());
        final String _tmp = __converters.muscleToString(entity.getMuscle());
        statement.bindString(6, _tmp);
        statement.bindLong(7, entity.getOrderIndex());
        statement.bindLong(8, entity.getTargetSets());
        statement.bindLong(9, entity.getRestSeconds());
        statement.bindString(10, entity.getTargetReps());
        statement.bindString(11, entity.getNotes());
        statement.bindLong(12, entity.getDifficultyRating());
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        final int _tmp_2 = entity.getStoppedForPain() ? 1 : 0;
        statement.bindLong(14, _tmp_2);
        statement.bindLong(15, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteByWorkout = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_exercises WHERE workoutId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workout_exercises WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final WorkoutExerciseEntity item,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfWorkoutExerciseEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<WorkoutExerciseEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWorkoutExerciseEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final WorkoutExerciseEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfWorkoutExerciseEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByWorkout(final long workoutId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByWorkout.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, workoutId);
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
          __preparedStmtOfDeleteByWorkout.release(_stmt);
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
  public Flow<List<WorkoutExerciseEntity>> observe(final long workoutId) {
    final String _sql = "SELECT * FROM workout_exercises WHERE workoutId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, workoutId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workout_exercises"}, new Callable<List<WorkoutExerciseEntity>>() {
      @Override
      @NonNull
      public List<WorkoutExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfTargetSets = CursorUtil.getColumnIndexOrThrow(_cursor, "targetSets");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfTargetReps = CursorUtil.getColumnIndexOrThrow(_cursor, "targetReps");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfDifficultyRating = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyRating");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfStoppedForPain = CursorUtil.getColumnIndexOrThrow(_cursor, "stoppedForPain");
          final List<WorkoutExerciseEntity> _result = new ArrayList<WorkoutExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutExerciseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutId;
            _tmpWorkoutId = _cursor.getLong(_cursorIndexOfWorkoutId);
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
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final String _tmpTargetReps;
            _tmpTargetReps = _cursor.getString(_cursorIndexOfTargetReps);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpDifficultyRating;
            _tmpDifficultyRating = _cursor.getInt(_cursorIndexOfDifficultyRating);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final boolean _tmpStoppedForPain;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfStoppedForPain);
            _tmpStoppedForPain = _tmp_2 != 0;
            _item = new WorkoutExerciseEntity(_tmpId,_tmpWorkoutId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpOrderIndex,_tmpTargetSets,_tmpRestSeconds,_tmpTargetReps,_tmpNotes,_tmpDifficultyRating,_tmpIsCompleted,_tmpStoppedForPain);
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
  public Object getByWorkout(final long workoutId,
      final Continuation<? super List<WorkoutExerciseEntity>> $completion) {
    final String _sql = "SELECT * FROM workout_exercises WHERE workoutId = ? ORDER BY orderIndex ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, workoutId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WorkoutExerciseEntity>>() {
      @Override
      @NonNull
      public List<WorkoutExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfTargetSets = CursorUtil.getColumnIndexOrThrow(_cursor, "targetSets");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfTargetReps = CursorUtil.getColumnIndexOrThrow(_cursor, "targetReps");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfDifficultyRating = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyRating");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfStoppedForPain = CursorUtil.getColumnIndexOrThrow(_cursor, "stoppedForPain");
          final List<WorkoutExerciseEntity> _result = new ArrayList<WorkoutExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutExerciseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutId;
            _tmpWorkoutId = _cursor.getLong(_cursorIndexOfWorkoutId);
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
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final String _tmpTargetReps;
            _tmpTargetReps = _cursor.getString(_cursorIndexOfTargetReps);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpDifficultyRating;
            _tmpDifficultyRating = _cursor.getInt(_cursorIndexOfDifficultyRating);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final boolean _tmpStoppedForPain;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfStoppedForPain);
            _tmpStoppedForPain = _tmp_2 != 0;
            _item = new WorkoutExerciseEntity(_tmpId,_tmpWorkoutId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpOrderIndex,_tmpTargetSets,_tmpRestSeconds,_tmpTargetReps,_tmpNotes,_tmpDifficultyRating,_tmpIsCompleted,_tmpStoppedForPain);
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
  public Object getById(final long id,
      final Continuation<? super WorkoutExerciseEntity> $completion) {
    final String _sql = "SELECT * FROM workout_exercises WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WorkoutExerciseEntity>() {
      @Override
      @Nullable
      public WorkoutExerciseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWorkoutId = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutId");
          final int _cursorIndexOfExerciseId = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseId");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfTargetSets = CursorUtil.getColumnIndexOrThrow(_cursor, "targetSets");
          final int _cursorIndexOfRestSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "restSeconds");
          final int _cursorIndexOfTargetReps = CursorUtil.getColumnIndexOrThrow(_cursor, "targetReps");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfDifficultyRating = CursorUtil.getColumnIndexOrThrow(_cursor, "difficultyRating");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfStoppedForPain = CursorUtil.getColumnIndexOrThrow(_cursor, "stoppedForPain");
          final WorkoutExerciseEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpWorkoutId;
            _tmpWorkoutId = _cursor.getLong(_cursorIndexOfWorkoutId);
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
            final int _tmpRestSeconds;
            _tmpRestSeconds = _cursor.getInt(_cursorIndexOfRestSeconds);
            final String _tmpTargetReps;
            _tmpTargetReps = _cursor.getString(_cursorIndexOfTargetReps);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpDifficultyRating;
            _tmpDifficultyRating = _cursor.getInt(_cursorIndexOfDifficultyRating);
            final boolean _tmpIsCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_1 != 0;
            final boolean _tmpStoppedForPain;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfStoppedForPain);
            _tmpStoppedForPain = _tmp_2 != 0;
            _result = new WorkoutExerciseEntity(_tmpId,_tmpWorkoutId,_tmpExerciseId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpOrderIndex,_tmpTargetSets,_tmpRestSeconds,_tmpTargetReps,_tmpNotes,_tmpDifficultyRating,_tmpIsCompleted,_tmpStoppedForPain);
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
