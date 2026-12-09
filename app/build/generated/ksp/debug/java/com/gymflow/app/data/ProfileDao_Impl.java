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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ProfileDao_Impl implements ProfileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProfileEntity> __insertionAdapterOfProfileEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfClear;

  public ProfileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProfileEntity = new EntityInsertionAdapter<ProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `profile` (`id`,`name`,`ageRange`,`location`,`experience`,`goals`,`weeklyFrequency`,`workoutDays`,`sessionMinutes`,`equipment`,`preferredExerciseIds`,`dislikedExerciseIds`,`hasLimitations`,`limitations`,`language`,`theme`,`weightUnit`,`notificationsEnabled`,`reminderHour`,`reminderMinute`,`onboardingDone`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProfileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        final String _tmp = __converters.ageToString(entity.getAgeRange());
        statement.bindString(3, _tmp);
        final String _tmp_1 = __converters.locationToString(entity.getLocation());
        statement.bindString(4, _tmp_1);
        final String _tmp_2 = __converters.experienceToString(entity.getExperience());
        statement.bindString(5, _tmp_2);
        final String _tmp_3 = __converters.goalsToString(entity.getGoals());
        statement.bindString(6, _tmp_3);
        statement.bindLong(7, entity.getWeeklyFrequency());
        final String _tmp_4 = __converters.intsToString(entity.getWorkoutDays());
        statement.bindString(8, _tmp_4);
        statement.bindLong(9, entity.getSessionMinutes());
        final String _tmp_5 = __converters.equipmentListToString(entity.getEquipment());
        statement.bindString(10, _tmp_5);
        final String _tmp_6 = __converters.stringsToString(entity.getPreferredExerciseIds());
        statement.bindString(11, _tmp_6);
        final String _tmp_7 = __converters.stringsToString(entity.getDislikedExerciseIds());
        statement.bindString(12, _tmp_7);
        final int _tmp_8 = entity.getHasLimitations() ? 1 : 0;
        statement.bindLong(13, _tmp_8);
        statement.bindString(14, entity.getLimitations());
        final String _tmp_9 = __converters.languageToString(entity.getLanguage());
        statement.bindString(15, _tmp_9);
        final String _tmp_10 = __converters.themeToString(entity.getTheme());
        statement.bindString(16, _tmp_10);
        final String _tmp_11 = __converters.unitToString(entity.getWeightUnit());
        statement.bindString(17, _tmp_11);
        final int _tmp_12 = entity.getNotificationsEnabled() ? 1 : 0;
        statement.bindLong(18, _tmp_12);
        statement.bindLong(19, entity.getReminderHour());
        statement.bindLong(20, entity.getReminderMinute());
        final int _tmp_13 = entity.getOnboardingDone() ? 1 : 0;
        statement.bindLong(21, _tmp_13);
        statement.bindLong(22, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfClear = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM profile";
        return _query;
      }
    };
  }

  @Override
  public Object save(final ProfileEntity profile, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProfileEntity.insert(profile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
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
  public Flow<ProfileEntity> observe() {
    final String _sql = "SELECT * FROM profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"profile"}, new Callable<ProfileEntity>() {
      @Override
      @Nullable
      public ProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAgeRange = CursorUtil.getColumnIndexOrThrow(_cursor, "ageRange");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfExperience = CursorUtil.getColumnIndexOrThrow(_cursor, "experience");
          final int _cursorIndexOfGoals = CursorUtil.getColumnIndexOrThrow(_cursor, "goals");
          final int _cursorIndexOfWeeklyFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyFrequency");
          final int _cursorIndexOfWorkoutDays = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutDays");
          final int _cursorIndexOfSessionMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionMinutes");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfPreferredExerciseIds = CursorUtil.getColumnIndexOrThrow(_cursor, "preferredExerciseIds");
          final int _cursorIndexOfDislikedExerciseIds = CursorUtil.getColumnIndexOrThrow(_cursor, "dislikedExerciseIds");
          final int _cursorIndexOfHasLimitations = CursorUtil.getColumnIndexOrThrow(_cursor, "hasLimitations");
          final int _cursorIndexOfLimitations = CursorUtil.getColumnIndexOrThrow(_cursor, "limitations");
          final int _cursorIndexOfLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "language");
          final int _cursorIndexOfTheme = CursorUtil.getColumnIndexOrThrow(_cursor, "theme");
          final int _cursorIndexOfWeightUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "weightUnit");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationsEnabled");
          final int _cursorIndexOfReminderHour = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderHour");
          final int _cursorIndexOfReminderMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderMinute");
          final int _cursorIndexOfOnboardingDone = CursorUtil.getColumnIndexOrThrow(_cursor, "onboardingDone");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final AgeRange _tmpAgeRange;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfAgeRange);
            _tmpAgeRange = __converters.stringToAge(_tmp);
            final WorkoutLocation _tmpLocation;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfLocation);
            _tmpLocation = __converters.stringToLocation(_tmp_1);
            final ExperienceLevel _tmpExperience;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfExperience);
            _tmpExperience = __converters.stringToExperience(_tmp_2);
            final List<Goal> _tmpGoals;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfGoals);
            _tmpGoals = __converters.stringToGoals(_tmp_3);
            final int _tmpWeeklyFrequency;
            _tmpWeeklyFrequency = _cursor.getInt(_cursorIndexOfWeeklyFrequency);
            final List<Integer> _tmpWorkoutDays;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfWorkoutDays);
            _tmpWorkoutDays = __converters.stringToInts(_tmp_4);
            final int _tmpSessionMinutes;
            _tmpSessionMinutes = _cursor.getInt(_cursorIndexOfSessionMinutes);
            final List<Equipment> _tmpEquipment;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipmentList(_tmp_5);
            final List<String> _tmpPreferredExerciseIds;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfPreferredExerciseIds);
            _tmpPreferredExerciseIds = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpDislikedExerciseIds;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfDislikedExerciseIds);
            _tmpDislikedExerciseIds = __converters.stringToStrings(_tmp_7);
            final boolean _tmpHasLimitations;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfHasLimitations);
            _tmpHasLimitations = _tmp_8 != 0;
            final String _tmpLimitations;
            _tmpLimitations = _cursor.getString(_cursorIndexOfLimitations);
            final AppLanguage _tmpLanguage;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfLanguage);
            _tmpLanguage = __converters.stringToLanguage(_tmp_9);
            final AppTheme _tmpTheme;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfTheme);
            _tmpTheme = __converters.stringToTheme(_tmp_10);
            final WeightUnit _tmpWeightUnit;
            final String _tmp_11;
            _tmp_11 = _cursor.getString(_cursorIndexOfWeightUnit);
            _tmpWeightUnit = __converters.stringToUnit(_tmp_11);
            final boolean _tmpNotificationsEnabled;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp_12 != 0;
            final int _tmpReminderHour;
            _tmpReminderHour = _cursor.getInt(_cursorIndexOfReminderHour);
            final int _tmpReminderMinute;
            _tmpReminderMinute = _cursor.getInt(_cursorIndexOfReminderMinute);
            final boolean _tmpOnboardingDone;
            final int _tmp_13;
            _tmp_13 = _cursor.getInt(_cursorIndexOfOnboardingDone);
            _tmpOnboardingDone = _tmp_13 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ProfileEntity(_tmpId,_tmpName,_tmpAgeRange,_tmpLocation,_tmpExperience,_tmpGoals,_tmpWeeklyFrequency,_tmpWorkoutDays,_tmpSessionMinutes,_tmpEquipment,_tmpPreferredExerciseIds,_tmpDislikedExerciseIds,_tmpHasLimitations,_tmpLimitations,_tmpLanguage,_tmpTheme,_tmpWeightUnit,_tmpNotificationsEnabled,_tmpReminderHour,_tmpReminderMinute,_tmpOnboardingDone,_tmpCreatedAt);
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
  public Object get(final Continuation<? super ProfileEntity> $completion) {
    final String _sql = "SELECT * FROM profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProfileEntity>() {
      @Override
      @Nullable
      public ProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfAgeRange = CursorUtil.getColumnIndexOrThrow(_cursor, "ageRange");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfExperience = CursorUtil.getColumnIndexOrThrow(_cursor, "experience");
          final int _cursorIndexOfGoals = CursorUtil.getColumnIndexOrThrow(_cursor, "goals");
          final int _cursorIndexOfWeeklyFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyFrequency");
          final int _cursorIndexOfWorkoutDays = CursorUtil.getColumnIndexOrThrow(_cursor, "workoutDays");
          final int _cursorIndexOfSessionMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionMinutes");
          final int _cursorIndexOfEquipment = CursorUtil.getColumnIndexOrThrow(_cursor, "equipment");
          final int _cursorIndexOfPreferredExerciseIds = CursorUtil.getColumnIndexOrThrow(_cursor, "preferredExerciseIds");
          final int _cursorIndexOfDislikedExerciseIds = CursorUtil.getColumnIndexOrThrow(_cursor, "dislikedExerciseIds");
          final int _cursorIndexOfHasLimitations = CursorUtil.getColumnIndexOrThrow(_cursor, "hasLimitations");
          final int _cursorIndexOfLimitations = CursorUtil.getColumnIndexOrThrow(_cursor, "limitations");
          final int _cursorIndexOfLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "language");
          final int _cursorIndexOfTheme = CursorUtil.getColumnIndexOrThrow(_cursor, "theme");
          final int _cursorIndexOfWeightUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "weightUnit");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationsEnabled");
          final int _cursorIndexOfReminderHour = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderHour");
          final int _cursorIndexOfReminderMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderMinute");
          final int _cursorIndexOfOnboardingDone = CursorUtil.getColumnIndexOrThrow(_cursor, "onboardingDone");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final ProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final AgeRange _tmpAgeRange;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfAgeRange);
            _tmpAgeRange = __converters.stringToAge(_tmp);
            final WorkoutLocation _tmpLocation;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfLocation);
            _tmpLocation = __converters.stringToLocation(_tmp_1);
            final ExperienceLevel _tmpExperience;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfExperience);
            _tmpExperience = __converters.stringToExperience(_tmp_2);
            final List<Goal> _tmpGoals;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfGoals);
            _tmpGoals = __converters.stringToGoals(_tmp_3);
            final int _tmpWeeklyFrequency;
            _tmpWeeklyFrequency = _cursor.getInt(_cursorIndexOfWeeklyFrequency);
            final List<Integer> _tmpWorkoutDays;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfWorkoutDays);
            _tmpWorkoutDays = __converters.stringToInts(_tmp_4);
            final int _tmpSessionMinutes;
            _tmpSessionMinutes = _cursor.getInt(_cursorIndexOfSessionMinutes);
            final List<Equipment> _tmpEquipment;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfEquipment);
            _tmpEquipment = __converters.stringToEquipmentList(_tmp_5);
            final List<String> _tmpPreferredExerciseIds;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfPreferredExerciseIds);
            _tmpPreferredExerciseIds = __converters.stringToStrings(_tmp_6);
            final List<String> _tmpDislikedExerciseIds;
            final String _tmp_7;
            _tmp_7 = _cursor.getString(_cursorIndexOfDislikedExerciseIds);
            _tmpDislikedExerciseIds = __converters.stringToStrings(_tmp_7);
            final boolean _tmpHasLimitations;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfHasLimitations);
            _tmpHasLimitations = _tmp_8 != 0;
            final String _tmpLimitations;
            _tmpLimitations = _cursor.getString(_cursorIndexOfLimitations);
            final AppLanguage _tmpLanguage;
            final String _tmp_9;
            _tmp_9 = _cursor.getString(_cursorIndexOfLanguage);
            _tmpLanguage = __converters.stringToLanguage(_tmp_9);
            final AppTheme _tmpTheme;
            final String _tmp_10;
            _tmp_10 = _cursor.getString(_cursorIndexOfTheme);
            _tmpTheme = __converters.stringToTheme(_tmp_10);
            final WeightUnit _tmpWeightUnit;
            final String _tmp_11;
            _tmp_11 = _cursor.getString(_cursorIndexOfWeightUnit);
            _tmpWeightUnit = __converters.stringToUnit(_tmp_11);
            final boolean _tmpNotificationsEnabled;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp_12 != 0;
            final int _tmpReminderHour;
            _tmpReminderHour = _cursor.getInt(_cursorIndexOfReminderHour);
            final int _tmpReminderMinute;
            _tmpReminderMinute = _cursor.getInt(_cursorIndexOfReminderMinute);
            final boolean _tmpOnboardingDone;
            final int _tmp_13;
            _tmp_13 = _cursor.getInt(_cursorIndexOfOnboardingDone);
            _tmpOnboardingDone = _tmp_13 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new ProfileEntity(_tmpId,_tmpName,_tmpAgeRange,_tmpLocation,_tmpExperience,_tmpGoals,_tmpWeeklyFrequency,_tmpWorkoutDays,_tmpSessionMinutes,_tmpEquipment,_tmpPreferredExerciseIds,_tmpDislikedExerciseIds,_tmpHasLimitations,_tmpLimitations,_tmpLanguage,_tmpTheme,_tmpWeightUnit,_tmpNotificationsEnabled,_tmpReminderHour,_tmpReminderMinute,_tmpOnboardingDone,_tmpCreatedAt);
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
