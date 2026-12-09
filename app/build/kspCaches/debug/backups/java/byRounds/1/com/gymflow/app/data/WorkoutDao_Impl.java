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
public final class WorkoutDao_Impl implements WorkoutDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WorkoutEntity> __insertionAdapterOfWorkoutEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<WorkoutEntity> __updateAdapterOfWorkoutEntity;

  private final SharedSQLiteStatement __preparedStmtOfDelete;

  private final SharedSQLiteStatement __preparedStmtOfClear;

  public WorkoutDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWorkoutEntity = new EntityInsertionAdapter<WorkoutEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `workouts` (`id`,`name`,`programId`,`programDayId`,`startTime`,`endTime`,`durationSeconds`,`status`,`totalSets`,`completedSets`,`totalVolume`,`muscles`,`notes`,`rating`,`estimatedMinutes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getProgramId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getProgramId());
        }
        if (entity.getProgramDayId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getProgramDayId());
        }
        statement.bindLong(5, entity.getStartTime());
        statement.bindLong(6, entity.getEndTime());
        statement.bindLong(7, entity.getDurationSeconds());
        final String _tmp = __converters.statusToString(entity.getStatus());
        statement.bindString(8, _tmp);
        statement.bindLong(9, entity.getTotalSets());
        statement.bindLong(10, entity.getCompletedSets());
        statement.bindDouble(11, entity.getTotalVolume());
        final String _tmp_1 = __converters.musclesToString(entity.getMuscles());
        statement.bindString(12, _tmp_1);
        statement.bindString(13, entity.getNotes());
        statement.bindLong(14, entity.getRating());
        statement.bindLong(15, entity.getEstimatedMinutes());
      }
    };
    this.__updateAdapterOfWorkoutEntity = new EntityDeletionOrUpdateAdapter<WorkoutEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `workouts` SET `id` = ?,`name` = ?,`programId` = ?,`programDayId` = ?,`startTime` = ?,`endTime` = ?,`durationSeconds` = ?,`status` = ?,`totalSets` = ?,`completedSets` = ?,`totalVolume` = ?,`muscles` = ?,`notes` = ?,`rating` = ?,`estimatedMinutes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WorkoutEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getProgramId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getProgramId());
        }
        if (entity.getProgramDayId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getProgramDayId());
        }
        statement.bindLong(5, entity.getStartTime());
        statement.bindLong(6, entity.getEndTime());
        statement.bindLong(7, entity.getDurationSeconds());
        final String _tmp = __converters.statusToString(entity.getStatus());
        statement.bindString(8, _tmp);
        statement.bindLong(9, entity.getTotalSets());
        statement.bindLong(10, entity.getCompletedSets());
        statement.bindDouble(11, entity.getTotalVolume());
        final String _tmp_1 = __converters.musclesToString(entity.getMuscles());
        statement.bindString(12, _tmp_1);
        statement.bindString(13, entity.getNotes());
        statement.bindLong(14, entity.getRating());
        statement.bindLong(15, entity.getEstimatedMinutes());
        statement.bindLong(16, entity.getId());
      }
    };
    this.__preparedStmtOfDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workouts WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClear = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM workouts";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final WorkoutEntity workout, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfWorkoutEntity.insertAndReturnId(workout);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final WorkoutEntity workout, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfWorkoutEntity.handle(workout);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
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
  public Flow<WorkoutEntity> observe(final long id) {
    final String _sql = "SELECT * FROM workouts WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workouts"}, new Callable<WorkoutEntity>() {
      @Override
      @Nullable
      public WorkoutEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final WorkoutEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _result = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Object get(final long id, final Continuation<? super WorkoutEntity> $completion) {
    final String _sql = "SELECT * FROM workouts WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WorkoutEntity>() {
      @Override
      @Nullable
      public WorkoutEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final WorkoutEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _result = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Object getInProgress(final Continuation<? super WorkoutEntity> $completion) {
    final String _sql = "SELECT * FROM workouts WHERE status = 'IN_PROGRESS' ORDER BY startTime DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WorkoutEntity>() {
      @Override
      @Nullable
      public WorkoutEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final WorkoutEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _result = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Flow<WorkoutEntity> observeInProgress() {
    final String _sql = "SELECT * FROM workouts WHERE status = 'IN_PROGRESS' ORDER BY startTime DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workouts"}, new Callable<WorkoutEntity>() {
      @Override
      @Nullable
      public WorkoutEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final WorkoutEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _result = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Flow<List<WorkoutEntity>> observeCompleted() {
    final String _sql = "SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workouts"}, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Flow<List<WorkoutEntity>> observeAll() {
    final String _sql = "SELECT * FROM workouts ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workouts"}, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Object getRecentCompleted(final int limit,
      final Continuation<? super List<WorkoutEntity>> $completion) {
    final String _sql = "SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Object getAllCompleted(final Continuation<? super List<WorkoutEntity>> $completion) {
    final String _sql = "SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Object getAll(final Continuation<? super List<WorkoutEntity>> $completion) {
    final String _sql = "SELECT * FROM workouts ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
  public Flow<List<WorkoutEntity>> observeCompletedSince(final long since) {
    final String _sql = "SELECT * FROM workouts WHERE status = 'COMPLETED' AND endTime >= ? ORDER BY endTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"workouts"}, new Callable<List<WorkoutEntity>>() {
      @Override
      @NonNull
      public List<WorkoutEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfProgramId = CursorUtil.getColumnIndexOrThrow(_cursor, "programId");
          final int _cursorIndexOfProgramDayId = CursorUtil.getColumnIndexOrThrow(_cursor, "programDayId");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTotalSets = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSets");
          final int _cursorIndexOfCompletedSets = CursorUtil.getColumnIndexOrThrow(_cursor, "completedSets");
          final int _cursorIndexOfTotalVolume = CursorUtil.getColumnIndexOrThrow(_cursor, "totalVolume");
          final int _cursorIndexOfMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "muscles");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfEstimatedMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedMinutes");
          final List<WorkoutEntity> _result = new ArrayList<WorkoutEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WorkoutEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Long _tmpProgramId;
            if (_cursor.isNull(_cursorIndexOfProgramId)) {
              _tmpProgramId = null;
            } else {
              _tmpProgramId = _cursor.getLong(_cursorIndexOfProgramId);
            }
            final Long _tmpProgramDayId;
            if (_cursor.isNull(_cursorIndexOfProgramDayId)) {
              _tmpProgramDayId = null;
            } else {
              _tmpProgramDayId = _cursor.getLong(_cursorIndexOfProgramDayId);
            }
            final long _tmpStartTime;
            _tmpStartTime = _cursor.getLong(_cursorIndexOfStartTime);
            final long _tmpEndTime;
            _tmpEndTime = _cursor.getLong(_cursorIndexOfEndTime);
            final long _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getLong(_cursorIndexOfDurationSeconds);
            final WorkoutStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.stringToStatus(_tmp);
            final int _tmpTotalSets;
            _tmpTotalSets = _cursor.getInt(_cursorIndexOfTotalSets);
            final int _tmpCompletedSets;
            _tmpCompletedSets = _cursor.getInt(_cursorIndexOfCompletedSets);
            final double _tmpTotalVolume;
            _tmpTotalVolume = _cursor.getDouble(_cursorIndexOfTotalVolume);
            final List<MuscleGroup> _tmpMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMuscles);
            _tmpMuscles = __converters.stringToMuscles(_tmp_1);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final int _tmpRating;
            _tmpRating = _cursor.getInt(_cursorIndexOfRating);
            final int _tmpEstimatedMinutes;
            _tmpEstimatedMinutes = _cursor.getInt(_cursorIndexOfEstimatedMinutes);
            _item = new WorkoutEntity(_tmpId,_tmpName,_tmpProgramId,_tmpProgramDayId,_tmpStartTime,_tmpEndTime,_tmpDurationSeconds,_tmpStatus,_tmpTotalSets,_tmpCompletedSets,_tmpTotalVolume,_tmpMuscles,_tmpNotes,_tmpRating,_tmpEstimatedMinutes);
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
