package com.gymflow.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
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
public final class ExerciseDao_Impl implements ExerciseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ExerciseEntity> __insertionAdapterOfExerciseEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfSetFavorite;

  private final SharedSQLiteStatement __preparedStmtOfSetPersonalNote;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCustom;

  public ExerciseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfExerciseEntity = new EntityInsertionAdapter<ExerciseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `exercises` (`id`,`nameTr`,`nameEn`,`muscle`,`secondaryMuscles`,`equipment`,`difficulty`,`descriptionTr`,`descriptionEn`,`instructionsTr`,`instructionsEn`,`breathingTr`,`breathingEn`,`mistakesTr`,`mistakesEn`,`safetyTr`,`safetyEn`,`startImage`,`endImage`,`alternativeIds`,`isFavorite`,`isCustom`,`personalNote`,`customImageUri`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ExerciseEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getNameTr());
        statement.bindString(3, entity.getNameEn());
        final String _tmp = __converters.muscleToString(entity.getMuscle());
        statement.bindString(4, _tmp);
        final String _tmp_1 = __converters.musclesToString(entity.getSecondaryMuscles());
        statement.bindString(5, _tmp_1);
        final String _tmp_2 = __converters.equipmentToString(entity.getEquipment());
        statement.bindString(6, _tmp_2);
        final String _tmp_3 = __converters.difficultyToString(entity.getDifficulty());
        statement.bindString(7, _tmp_3);
        statement.bindString(8, entity.getDescriptionTr());
        statement.bindString(9, entity.getDescriptionEn());
        final String _tmp_4 = __converters.stringsToString(entity.getInstructionsTr());
        statement.bindString(10, _tmp_4);
        final String _tmp_5 = __converters.stringsToString(entity.getInstructionsEn());
        statement.bindString(11, _tmp_5);
        statement.bindString(12, entity.getBreathingTr());
        statement.bindString(13, entity.getBreathingEn());
        final String _tmp_6 = __converters.stringsToString(entity.getMistakesTr());
        statement.bindString(14, _tmp_6);
        final String _tmp_7 = __converters.stringsToString(entity.getMistakesEn());
        statement.bindString(15, _tmp_7);
        final String _tmp_8 = __converters.stringsToString(entity.getSafetyTr());
        statement.bindString(16, _tmp_8);
        final String _tmp_9 = __converters.stringsToString(entity.getSafetyEn());
        statement.bindString(17, _tmp_9);
        statement.bindString(18, entity.getStartImage());
        statement.bindString(19, entity.getEndImage());
        final String _tmp_10 = __converters.stringsToString(entity.getAlternativeIds());
        statement.bindString(20, _tmp_10);
        final int _tmp_11 = entity.isFavorite() ? 1 : 0;
        statement.bindLong(21, _tmp_11);
        final int _tmp_12 = entity.isCustom() ? 1 : 0;
        statement.bindLong(22, _tmp_12);
        statement.bindString(23, entity.getPersonalNote());
        if (entity.getCustomImageUri() == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.getCustomImageUri());
        }
        statement.bindLong(25, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfSetFavorite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE exercises SET isFavorite = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetPersonalNote = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE exercises SET personalNote = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteCustom = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM exercises WHERE id = ? AND isCustom = 1";
        return _query;
      }
    };
  }

  @Override
  public Object upsertAll(final List<ExerciseEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExerciseEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final ExerciseEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfExerciseEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setFavorite(final String id, final boolean favorite,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetFavorite.acquire();
        int _argIndex = 1;
        final int _tmp = favorite ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfSetFavorite.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setPersonalNote(final String id, final String note,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetPersonalNote.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, note);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfSetPersonalNote.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCustom(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCustom.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfDeleteCustom.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ExerciseEntity>> observeAll() {
    final String _sql = "SELECT * FROM exercises ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"exercises"}, new Callable<List<ExerciseEntity>>() {
      @Override
      @NonNull
      public List<ExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfSecondaryMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "secondaryMuscles");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfDescriptionTr = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionTr");
          final int _cursorIndexOfDescriptionEn = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionEn");
          final int _cursorIndexOfInstructionsTr = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsTr");
          final int _cursorIndexOfInstructionsEn = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsEn");
          final int _cursorIndexOfBreathingTr = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingTr");
          final int _cursorIndexOfBreathingEn = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingEn");
          final int _cursorIndexOfMistakesTr = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesTr");
          final int _cursorIndexOfMistakesEn = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesEn");
          final int _cursorIndexOfSafetyTr = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyTr");
          final int _cursorIndexOfSafetyEn = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyEn");
          final int _cursorIndexOfStartImage = CursorUtil.getColumnIndexOrThrow(_cursor, "startImage");
          final int _cursorIndexOfEndImage = CursorUtil.getColumnIndexOrThrow(_cursor, "endImage");
          final int _cursorIndexOfAlternativeIds = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeIds");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfCustomImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "customImageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ExerciseEntity> _result = new ArrayList<ExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExerciseEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final List<MuscleGroup> _tmpSecondaryMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSecondaryMuscles);
            _tmpSecondaryMuscles = __converters.stringToMuscles(_tmp_1);
            final Equipment _tmpEquipment;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipment(_tmp_2);
            final Difficulty _tmpDifficulty;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfDifficulty);
            _tmpDifficulty = __converters.stringToDifficulty(_tmp_3);
            final String _tmpDescriptionTr;
            _tmpDescriptionTr = _cursor.getString(_cursorIndexOfDescriptionTr);
            final String _tmpDescriptionEn;
            _tmpDescriptionEn = _cursor.getString(_cursorIndexOfDescriptionEn);
            final List<String> _tmpInstructionsTr;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfInstructionsTr);
            _tmpInstructionsTr = __converters.stringToStrings(_tmp_4);
            final List<String> _tmpInstructionsEn;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfInstructionsEn);
            _tmpInstructionsEn = __converters.stringToStrings(_tmp_5);
            final String _tmpBreathingTr;
            _tmpBreathingTr = _cursor.getString(_cursorIndexOfBreathingTr);
            final String _tmpBreathingEn;
            _tmpBreathingEn = _cursor.getString(_cursorIndexOfBreathingEn);
            final List<String> _tmpMistakesTr;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfMistakesTr);
            _tmpMistakesTr = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpMistakesEn;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfMistakesEn);
            _tmpMistakesEn = __converters.stringToStrings(_tmp_7);
            final List<String> _tmpSafetyTr;
            final String _tmp_8;
            _tmp_8 = _cursor.getString(_cursorIndexOfSafetyTr);
            _tmpSafetyTr = __converters.stringToStrings(_tmp_8);
            final List<String> _tmpSafetyEn;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfSafetyEn);
            _tmpSafetyEn = __converters.stringToStrings(_tmp_9);
            final String _tmpStartImage;
            _tmpStartImage = _cursor.getString(_cursorIndexOfStartImage);
            final String _tmpEndImage;
            _tmpEndImage = _cursor.getString(_cursorIndexOfEndImage);
            final List<String> _tmpAlternativeIds;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfAlternativeIds);
            _tmpAlternativeIds = __converters.stringToStrings(_tmp_10);
            final boolean _tmpIsFavorite;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp_11 != 0;
            final boolean _tmpIsCustom;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_12 != 0;
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final String _tmpCustomImageUri;
            if (_cursor.isNull(_cursorIndexOfCustomImageUri)) {
              _tmpCustomImageUri = null;
            } else {
              _tmpCustomImageUri = _cursor.getString(_cursorIndexOfCustomImageUri);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ExerciseEntity(_tmpId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpSecondaryMuscles,_tmpEquipment,_tmpDifficulty,_tmpDescriptionTr,_tmpDescriptionEn,_tmpInstructionsTr,_tmpInstructionsEn,_tmpBreathingTr,_tmpBreathingEn,_tmpMistakesTr,_tmpMistakesEn,_tmpSafetyTr,_tmpSafetyEn,_tmpStartImage,_tmpEndImage,_tmpAlternativeIds,_tmpIsFavorite,_tmpIsCustom,_tmpPersonalNote,_tmpCustomImageUri,_tmpCreatedAt);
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
  public Object getAll(final Continuation<? super List<ExerciseEntity>> $completion) {
    final String _sql = "SELECT * FROM exercises ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ExerciseEntity>>() {
      @Override
      @NonNull
      public List<ExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfSecondaryMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "secondaryMuscles");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfDescriptionTr = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionTr");
          final int _cursorIndexOfDescriptionEn = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionEn");
          final int _cursorIndexOfInstructionsTr = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsTr");
          final int _cursorIndexOfInstructionsEn = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsEn");
          final int _cursorIndexOfBreathingTr = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingTr");
          final int _cursorIndexOfBreathingEn = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingEn");
          final int _cursorIndexOfMistakesTr = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesTr");
          final int _cursorIndexOfMistakesEn = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesEn");
          final int _cursorIndexOfSafetyTr = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyTr");
          final int _cursorIndexOfSafetyEn = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyEn");
          final int _cursorIndexOfStartImage = CursorUtil.getColumnIndexOrThrow(_cursor, "startImage");
          final int _cursorIndexOfEndImage = CursorUtil.getColumnIndexOrThrow(_cursor, "endImage");
          final int _cursorIndexOfAlternativeIds = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeIds");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfCustomImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "customImageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ExerciseEntity> _result = new ArrayList<ExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExerciseEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final List<MuscleGroup> _tmpSecondaryMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSecondaryMuscles);
            _tmpSecondaryMuscles = __converters.stringToMuscles(_tmp_1);
            final Equipment _tmpEquipment;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipment(_tmp_2);
            final Difficulty _tmpDifficulty;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfDifficulty);
            _tmpDifficulty = __converters.stringToDifficulty(_tmp_3);
            final String _tmpDescriptionTr;
            _tmpDescriptionTr = _cursor.getString(_cursorIndexOfDescriptionTr);
            final String _tmpDescriptionEn;
            _tmpDescriptionEn = _cursor.getString(_cursorIndexOfDescriptionEn);
            final List<String> _tmpInstructionsTr;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfInstructionsTr);
            _tmpInstructionsTr = __converters.stringToStrings(_tmp_4);
            final List<String> _tmpInstructionsEn;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfInstructionsEn);
            _tmpInstructionsEn = __converters.stringToStrings(_tmp_5);
            final String _tmpBreathingTr;
            _tmpBreathingTr = _cursor.getString(_cursorIndexOfBreathingTr);
            final String _tmpBreathingEn;
            _tmpBreathingEn = _cursor.getString(_cursorIndexOfBreathingEn);
            final List<String> _tmpMistakesTr;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfMistakesTr);
            _tmpMistakesTr = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpMistakesEn;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfMistakesEn);
            _tmpMistakesEn = __converters.stringToStrings(_tmp_7);
            final List<String> _tmpSafetyTr;
            final String _tmp_8;
            _tmp_8 = _cursor.getString(_cursorIndexOfSafetyTr);
            _tmpSafetyTr = __converters.stringToStrings(_tmp_8);
            final List<String> _tmpSafetyEn;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfSafetyEn);
            _tmpSafetyEn = __converters.stringToStrings(_tmp_9);
            final String _tmpStartImage;
            _tmpStartImage = _cursor.getString(_cursorIndexOfStartImage);
            final String _tmpEndImage;
            _tmpEndImage = _cursor.getString(_cursorIndexOfEndImage);
            final List<String> _tmpAlternativeIds;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfAlternativeIds);
            _tmpAlternativeIds = __converters.stringToStrings(_tmp_10);
            final boolean _tmpIsFavorite;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp_11 != 0;
            final boolean _tmpIsCustom;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_12 != 0;
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final String _tmpCustomImageUri;
            if (_cursor.isNull(_cursorIndexOfCustomImageUri)) {
              _tmpCustomImageUri = null;
            } else {
              _tmpCustomImageUri = _cursor.getString(_cursorIndexOfCustomImageUri);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ExerciseEntity(_tmpId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpSecondaryMuscles,_tmpEquipment,_tmpDifficulty,_tmpDescriptionTr,_tmpDescriptionEn,_tmpInstructionsTr,_tmpInstructionsEn,_tmpBreathingTr,_tmpBreathingEn,_tmpMistakesTr,_tmpMistakesEn,_tmpSafetyTr,_tmpSafetyEn,_tmpStartImage,_tmpEndImage,_tmpAlternativeIds,_tmpIsFavorite,_tmpIsCustom,_tmpPersonalNote,_tmpCustomImageUri,_tmpCreatedAt);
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
  public Flow<ExerciseEntity> observeById(final String id) {
    final String _sql = "SELECT * FROM exercises WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"exercises"}, new Callable<ExerciseEntity>() {
      @Override
      @Nullable
      public ExerciseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfSecondaryMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "secondaryMuscles");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfDescriptionTr = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionTr");
          final int _cursorIndexOfDescriptionEn = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionEn");
          final int _cursorIndexOfInstructionsTr = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsTr");
          final int _cursorIndexOfInstructionsEn = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsEn");
          final int _cursorIndexOfBreathingTr = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingTr");
          final int _cursorIndexOfBreathingEn = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingEn");
          final int _cursorIndexOfMistakesTr = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesTr");
          final int _cursorIndexOfMistakesEn = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesEn");
          final int _cursorIndexOfSafetyTr = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyTr");
          final int _cursorIndexOfSafetyEn = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyEn");
          final int _cursorIndexOfStartImage = CursorUtil.getColumnIndexOrThrow(_cursor, "startImage");
          final int _cursorIndexOfEndImage = CursorUtil.getColumnIndexOrThrow(_cursor, "endImage");
          final int _cursorIndexOfAlternativeIds = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeIds");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfCustomImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "customImageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ExerciseEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final List<MuscleGroup> _tmpSecondaryMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSecondaryMuscles);
            _tmpSecondaryMuscles = __converters.stringToMuscles(_tmp_1);
            final Equipment _tmpEquipment;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipment(_tmp_2);
            final Difficulty _tmpDifficulty;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfDifficulty);
            _tmpDifficulty = __converters.stringToDifficulty(_tmp_3);
            final String _tmpDescriptionTr;
            _tmpDescriptionTr = _cursor.getString(_cursorIndexOfDescriptionTr);
            final String _tmpDescriptionEn;
            _tmpDescriptionEn = _cursor.getString(_cursorIndexOfDescriptionEn);
            final List<String> _tmpInstructionsTr;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfInstructionsTr);
            _tmpInstructionsTr = __converters.stringToStrings(_tmp_4);
            final List<String> _tmpInstructionsEn;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfInstructionsEn);
            _tmpInstructionsEn = __converters.stringToStrings(_tmp_5);
            final String _tmpBreathingTr;
            _tmpBreathingTr = _cursor.getString(_cursorIndexOfBreathingTr);
            final String _tmpBreathingEn;
            _tmpBreathingEn = _cursor.getString(_cursorIndexOfBreathingEn);
            final List<String> _tmpMistakesTr;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfMistakesTr);
            _tmpMistakesTr = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpMistakesEn;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfMistakesEn);
            _tmpMistakesEn = __converters.stringToStrings(_tmp_7);
            final List<String> _tmpSafetyTr;
            final String _tmp_8;
            _tmp_8 = _cursor.getString(_cursorIndexOfSafetyTr);
            _tmpSafetyTr = __converters.stringToStrings(_tmp_8);
            final List<String> _tmpSafetyEn;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfSafetyEn);
            _tmpSafetyEn = __converters.stringToStrings(_tmp_9);
            final String _tmpStartImage;
            _tmpStartImage = _cursor.getString(_cursorIndexOfStartImage);
            final String _tmpEndImage;
            _tmpEndImage = _cursor.getString(_cursorIndexOfEndImage);
            final List<String> _tmpAlternativeIds;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfAlternativeIds);
            _tmpAlternativeIds = __converters.stringToStrings(_tmp_10);
            final boolean _tmpIsFavorite;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp_11 != 0;
            final boolean _tmpIsCustom;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_12 != 0;
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final String _tmpCustomImageUri;
            if (_cursor.isNull(_cursorIndexOfCustomImageUri)) {
              _tmpCustomImageUri = null;
            } else {
              _tmpCustomImageUri = _cursor.getString(_cursorIndexOfCustomImageUri);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ExerciseEntity(_tmpId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpSecondaryMuscles,_tmpEquipment,_tmpDifficulty,_tmpDescriptionTr,_tmpDescriptionEn,_tmpInstructionsTr,_tmpInstructionsEn,_tmpBreathingTr,_tmpBreathingEn,_tmpMistakesTr,_tmpMistakesEn,_tmpSafetyTr,_tmpSafetyEn,_tmpStartImage,_tmpEndImage,_tmpAlternativeIds,_tmpIsFavorite,_tmpIsCustom,_tmpPersonalNote,_tmpCustomImageUri,_tmpCreatedAt);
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
  public Object getById(final String id, final Continuation<? super ExerciseEntity> $completion) {
    final String _sql = "SELECT * FROM exercises WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ExerciseEntity>() {
      @Override
      @Nullable
      public ExerciseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfSecondaryMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "secondaryMuscles");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfDescriptionTr = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionTr");
          final int _cursorIndexOfDescriptionEn = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionEn");
          final int _cursorIndexOfInstructionsTr = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsTr");
          final int _cursorIndexOfInstructionsEn = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsEn");
          final int _cursorIndexOfBreathingTr = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingTr");
          final int _cursorIndexOfBreathingEn = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingEn");
          final int _cursorIndexOfMistakesTr = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesTr");
          final int _cursorIndexOfMistakesEn = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesEn");
          final int _cursorIndexOfSafetyTr = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyTr");
          final int _cursorIndexOfSafetyEn = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyEn");
          final int _cursorIndexOfStartImage = CursorUtil.getColumnIndexOrThrow(_cursor, "startImage");
          final int _cursorIndexOfEndImage = CursorUtil.getColumnIndexOrThrow(_cursor, "endImage");
          final int _cursorIndexOfAlternativeIds = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeIds");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfCustomImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "customImageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ExerciseEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final List<MuscleGroup> _tmpSecondaryMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSecondaryMuscles);
            _tmpSecondaryMuscles = __converters.stringToMuscles(_tmp_1);
            final Equipment _tmpEquipment;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipment(_tmp_2);
            final Difficulty _tmpDifficulty;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfDifficulty);
            _tmpDifficulty = __converters.stringToDifficulty(_tmp_3);
            final String _tmpDescriptionTr;
            _tmpDescriptionTr = _cursor.getString(_cursorIndexOfDescriptionTr);
            final String _tmpDescriptionEn;
            _tmpDescriptionEn = _cursor.getString(_cursorIndexOfDescriptionEn);
            final List<String> _tmpInstructionsTr;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfInstructionsTr);
            _tmpInstructionsTr = __converters.stringToStrings(_tmp_4);
            final List<String> _tmpInstructionsEn;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfInstructionsEn);
            _tmpInstructionsEn = __converters.stringToStrings(_tmp_5);
            final String _tmpBreathingTr;
            _tmpBreathingTr = _cursor.getString(_cursorIndexOfBreathingTr);
            final String _tmpBreathingEn;
            _tmpBreathingEn = _cursor.getString(_cursorIndexOfBreathingEn);
            final List<String> _tmpMistakesTr;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfMistakesTr);
            _tmpMistakesTr = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpMistakesEn;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfMistakesEn);
            _tmpMistakesEn = __converters.stringToStrings(_tmp_7);
            final List<String> _tmpSafetyTr;
            final String _tmp_8;
            _tmp_8 = _cursor.getString(_cursorIndexOfSafetyTr);
            _tmpSafetyTr = __converters.stringToStrings(_tmp_8);
            final List<String> _tmpSafetyEn;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfSafetyEn);
            _tmpSafetyEn = __converters.stringToStrings(_tmp_9);
            final String _tmpStartImage;
            _tmpStartImage = _cursor.getString(_cursorIndexOfStartImage);
            final String _tmpEndImage;
            _tmpEndImage = _cursor.getString(_cursorIndexOfEndImage);
            final List<String> _tmpAlternativeIds;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfAlternativeIds);
            _tmpAlternativeIds = __converters.stringToStrings(_tmp_10);
            final boolean _tmpIsFavorite;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp_11 != 0;
            final boolean _tmpIsCustom;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_12 != 0;
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final String _tmpCustomImageUri;
            if (_cursor.isNull(_cursorIndexOfCustomImageUri)) {
              _tmpCustomImageUri = null;
            } else {
              _tmpCustomImageUri = _cursor.getString(_cursorIndexOfCustomImageUri);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ExerciseEntity(_tmpId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpSecondaryMuscles,_tmpEquipment,_tmpDifficulty,_tmpDescriptionTr,_tmpDescriptionEn,_tmpInstructionsTr,_tmpInstructionsEn,_tmpBreathingTr,_tmpBreathingEn,_tmpMistakesTr,_tmpMistakesEn,_tmpSafetyTr,_tmpSafetyEn,_tmpStartImage,_tmpEndImage,_tmpAlternativeIds,_tmpIsFavorite,_tmpIsCustom,_tmpPersonalNote,_tmpCustomImageUri,_tmpCreatedAt);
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
  public Flow<List<ExerciseEntity>> observeFavorites() {
    final String _sql = "SELECT * FROM exercises WHERE isFavorite = 1 ORDER BY nameTr ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"exercises"}, new Callable<List<ExerciseEntity>>() {
      @Override
      @NonNull
      public List<ExerciseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNameTr = CursorUtil.getColumnIndexOrThrow(_cursor, "nameTr");
          final int _cursorIndexOfNameEn = CursorUtil.getColumnIndexOrThrow(_cursor, "nameEn");
          final int _cursorIndexOfMuscle = CursorUtil.getColumnIndexOrThrow(_cursor, "muscle");
          final int _cursorIndexOfSecondaryMuscles = CursorUtil.getColumnIndexOrThrow(_cursor, "secondaryMuscles");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfDescriptionTr = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionTr");
          final int _cursorIndexOfDescriptionEn = CursorUtil.getColumnIndexOrThrow(_cursor, "descriptionEn");
          final int _cursorIndexOfInstructionsTr = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsTr");
          final int _cursorIndexOfInstructionsEn = CursorUtil.getColumnIndexOrThrow(_cursor, "instructionsEn");
          final int _cursorIndexOfBreathingTr = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingTr");
          final int _cursorIndexOfBreathingEn = CursorUtil.getColumnIndexOrThrow(_cursor, "breathingEn");
          final int _cursorIndexOfMistakesTr = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesTr");
          final int _cursorIndexOfMistakesEn = CursorUtil.getColumnIndexOrThrow(_cursor, "mistakesEn");
          final int _cursorIndexOfSafetyTr = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyTr");
          final int _cursorIndexOfSafetyEn = CursorUtil.getColumnIndexOrThrow(_cursor, "safetyEn");
          final int _cursorIndexOfStartImage = CursorUtil.getColumnIndexOrThrow(_cursor, "startImage");
          final int _cursorIndexOfEndImage = CursorUtil.getColumnIndexOrThrow(_cursor, "endImage");
          final int _cursorIndexOfAlternativeIds = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeIds");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfPersonalNote = CursorUtil.getColumnIndexOrThrow(_cursor, "personalNote");
          final int _cursorIndexOfCustomImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "customImageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ExerciseEntity> _result = new ArrayList<ExerciseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ExerciseEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpNameTr;
            _tmpNameTr = _cursor.getString(_cursorIndexOfNameTr);
            final String _tmpNameEn;
            _tmpNameEn = _cursor.getString(_cursorIndexOfNameEn);
            final MuscleGroup _tmpMuscle;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMuscle);
            _tmpMuscle = __converters.stringToMuscle(_tmp);
            final List<MuscleGroup> _tmpSecondaryMuscles;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSecondaryMuscles);
            _tmpSecondaryMuscles = __converters.stringToMuscles(_tmp_1);
            final Equipment _tmpEquipment;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipment(_tmp_2);
            final Difficulty _tmpDifficulty;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfDifficulty);
            _tmpDifficulty = __converters.stringToDifficulty(_tmp_3);
            final String _tmpDescriptionTr;
            _tmpDescriptionTr = _cursor.getString(_cursorIndexOfDescriptionTr);
            final String _tmpDescriptionEn;
            _tmpDescriptionEn = _cursor.getString(_cursorIndexOfDescriptionEn);
            final List<String> _tmpInstructionsTr;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfInstructionsTr);
            _tmpInstructionsTr = __converters.stringToStrings(_tmp_4);
            final List<String> _tmpInstructionsEn;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfInstructionsEn);
            _tmpInstructionsEn = __converters.stringToStrings(_tmp_5);
            final String _tmpBreathingTr;
            _tmpBreathingTr = _cursor.getString(_cursorIndexOfBreathingTr);
            final String _tmpBreathingEn;
            _tmpBreathingEn = _cursor.getString(_cursorIndexOfBreathingEn);
            final List<String> _tmpMistakesTr;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfMistakesTr);
            _tmpMistakesTr = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpMistakesEn;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfMistakesEn);
            _tmpMistakesEn = __converters.stringToStrings(_tmp_7);
            final List<String> _tmpSafetyTr;
            final String _tmp_8;
            _tmp_8 = _cursor.getString(_cursorIndexOfSafetyTr);
            _tmpSafetyTr = __converters.stringToStrings(_tmp_8);
            final List<String> _tmpSafetyEn;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfSafetyEn);
            _tmpSafetyEn = __converters.stringToStrings(_tmp_9);
            final String _tmpStartImage;
            _tmpStartImage = _cursor.getString(_cursorIndexOfStartImage);
            final String _tmpEndImage;
            _tmpEndImage = _cursor.getString(_cursorIndexOfEndImage);
            final List<String> _tmpAlternativeIds;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfAlternativeIds);
            _tmpAlternativeIds = __converters.stringToStrings(_tmp_10);
            final boolean _tmpIsFavorite;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp_11 != 0;
            final boolean _tmpIsCustom;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_12 != 0;
            final String _tmpPersonalNote;
            _tmpPersonalNote = _cursor.getString(_cursorIndexOfPersonalNote);
            final String _tmpCustomImageUri;
            if (_cursor.isNull(_cursorIndexOfCustomImageUri)) {
              _tmpCustomImageUri = null;
            } else {
              _tmpCustomImageUri = _cursor.getString(_cursorIndexOfCustomImageUri);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new ExerciseEntity(_tmpId,_tmpNameTr,_tmpNameEn,_tmpMuscle,_tmpSecondaryMuscles,_tmpEquipment,_tmpDifficulty,_tmpDescriptionTr,_tmpDescriptionEn,_tmpInstructionsTr,_tmpInstructionsEn,_tmpBreathingTr,_tmpBreathingEn,_tmpMistakesTr,_tmpMistakesEn,_tmpSafetyTr,_tmpSafetyEn,_tmpStartImage,_tmpEndImage,_tmpAlternativeIds,_tmpIsFavorite,_tmpIsCustom,_tmpPersonalNote,_tmpCustomImageUri,_tmpCreatedAt);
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
    final String _sql = "SELECT COUNT(*) FROM exercises";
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
