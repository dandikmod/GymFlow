package com.gymflow.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun observeById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: String): ExerciseEntity?

    @Query("SELECT * FROM exercises WHERE isFavorite = 1 ORDER BY nameTr ASC")
    fun observeFavorites(): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ExerciseEntity)

    @Query("UPDATE exercises SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE exercises SET personalNote = :note WHERE id = :id")
    suspend fun setPersonalNote(id: String, note: String)

    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile WHERE id = 1")
    fun observe(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun get(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: ProfileEntity)

    @Query("DELETE FROM profile")
    suspend fun clear()
}

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity): Long

    @Update
    suspend fun update(workout: WorkoutEntity)

    @Query("SELECT * FROM workouts WHERE id = :id")
    fun observe(id: Long): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun get(id: Long): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE status = 'IN_PROGRESS' ORDER BY startTime DESC LIMIT 1")
    suspend fun getInProgress(): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE status = 'IN_PROGRESS' ORDER BY startTime DESC LIMIT 1")
    fun observeInProgress(): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC")
    fun observeCompleted(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY startTime DESC")
    fun observeAll(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC LIMIT :limit")
    suspend fun getRecentCompleted(limit: Int): List<WorkoutEntity>

    @Query("SELECT * FROM workouts WHERE status = 'COMPLETED' ORDER BY endTime DESC")
    suspend fun getAllCompleted(): List<WorkoutEntity>

    @Query("SELECT * FROM workouts ORDER BY startTime DESC")
    suspend fun getAll(): List<WorkoutEntity>

    @Query("SELECT * FROM workouts WHERE status = 'COMPLETED' AND endTime >= :since ORDER BY endTime DESC")
    fun observeCompletedSince(since: Long): Flow<List<WorkoutEntity>>

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM workouts")
    suspend fun clear()
}

@Dao
interface WorkoutExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WorkoutExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WorkoutExerciseEntity>)

    @Update
    suspend fun update(item: WorkoutExerciseEntity)

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    fun observe(workoutId: Long): Flow<List<WorkoutExerciseEntity>>

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    suspend fun getByWorkout(workoutId: Long): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercises WHERE id = :id")
    suspend fun getById(id: Long): WorkoutExerciseEntity?

    @Query("DELETE FROM workout_exercises WHERE workoutId = :workoutId")
    suspend fun deleteByWorkout(workoutId: Long)

    @Query("DELETE FROM workout_exercises WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface SetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SetEntity>)

    @Update
    suspend fun update(item: SetEntity)

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId = :exerciseId ORDER BY setNumber ASC")
    fun observe(exerciseId: Long): Flow<List<SetEntity>>

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId = :exerciseId ORDER BY setNumber ASC")
    suspend fun getByExercise(exerciseId: Long): List<SetEntity>

    @Query("SELECT * FROM workout_sets WHERE id = :id")
    suspend fun get(id: Long): SetEntity?

    @Query("DELETE FROM workout_sets WHERE workoutExerciseId = :exerciseId")
    suspend fun deleteByExercise(exerciseId: Long)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT MAX(setNumber) FROM workout_sets WHERE workoutExerciseId = :exerciseId")
    suspend fun maxSetNumber(exerciseId: Long): Int?

    @Query("""
        SELECT s.id AS setId, we.exerciseId AS exerciseId, we.nameTr AS nameTr, we.nameEn AS nameEn,
               we.muscle AS muscle, s.reps AS reps, s.weight AS weight, s.unit AS unit,
               s.completedAt AS completedAt, w.id AS workoutId, w.endTime AS workoutEndTime
        FROM workout_sets s
        JOIN workout_exercises we ON s.workoutExerciseId = we.id
        JOIN workouts w ON we.workoutId = w.id
        WHERE w.status = 'COMPLETED' AND s.isCompleted = 1 AND we.exerciseId = :exerciseId
        ORDER BY s.completedAt ASC
    """)
    fun observeExerciseHistory(exerciseId: String): Flow<List<HistorySet>>

    @Query("""
        SELECT s.id AS setId, we.exerciseId AS exerciseId, we.nameTr AS nameTr, we.nameEn AS nameEn,
               we.muscle AS muscle, s.reps AS reps, s.weight AS weight, s.unit AS unit,
               s.completedAt AS completedAt, w.id AS workoutId, w.endTime AS workoutEndTime
        FROM workout_sets s
        JOIN workout_exercises we ON s.workoutExerciseId = we.id
        JOIN workouts w ON we.workoutId = w.id
        WHERE w.status = 'COMPLETED' AND s.isCompleted = 1
        ORDER BY s.completedAt ASC
    """)
    fun observeAllHistory(): Flow<List<HistorySet>>

    @Query("SELECT COUNT(*) FROM workout_sets")
    suspend fun count(): Int

    @Query("DELETE FROM workout_sets")
    suspend fun clear()
}

data class HistorySet(
    val setId: Long,
    val exerciseId: String,
    val nameTr: String,
    val nameEn: String,
    val muscle: MuscleGroup,
    val reps: Int,
    val weight: Double,
    val unit: WeightUnit,
    val completedAt: Long,
    val workoutId: Long,
    val workoutEndTime: Long
)

@Dao
interface ProgramDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(program: ProgramEntity): Long

    @Update
    suspend fun update(program: ProgramEntity)

    @Query("SELECT * FROM programs WHERE id = :id")
    fun observe(id: Long): Flow<ProgramEntity?>

    @Query("SELECT * FROM programs WHERE id = :id")
    suspend fun get(id: Long): ProgramEntity?

    @Query("SELECT * FROM programs ORDER BY isActive DESC, createdAt DESC")
    fun observeAll(): Flow<List<ProgramEntity>>

    @Query("SELECT * FROM programs WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<ProgramEntity?>

    @Query("SELECT * FROM programs WHERE isActive = 1 LIMIT 1")
    suspend fun getActive(): ProgramEntity?

    @Query("SELECT * FROM programs ORDER BY isActive DESC, createdAt DESC")
    suspend fun getAll(): List<ProgramEntity>

    @Query("SELECT * FROM programs WHERE kind = 'TEMPLATE' ORDER BY createdAt ASC")
    fun observeTemplates(): Flow<List<ProgramEntity>>

    @Query("UPDATE programs SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE programs SET isActive = 1 WHERE id = :id")
    suspend fun activate(id: Long)

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM programs")
    suspend fun clear()
}

@Dao
interface ProgramDayDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(day: ProgramDayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(days: List<ProgramDayEntity>)

    @Update
    suspend fun update(day: ProgramDayEntity)

    @Query("SELECT * FROM program_days WHERE programId = :programId ORDER BY orderIndex ASC")
    fun observeByProgram(programId: Long): Flow<List<ProgramDayEntity>>

    @Query("SELECT * FROM program_days WHERE programId = :programId ORDER BY orderIndex ASC")
    suspend fun getByProgram(programId: Long): List<ProgramDayEntity>

    @Query("SELECT * FROM program_days WHERE programId = :programId AND dayOfWeek = :dayOfWeek ORDER BY orderIndex ASC LIMIT 1")
    suspend fun getForWeekday(programId: Long, dayOfWeek: Int): ProgramDayEntity?

    @Query("DELETE FROM program_days WHERE programId = :programId")
    suspend fun deleteByProgram(programId: Long)
}

@Dao
interface ProgramExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ProgramExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProgramExerciseEntity>)

    @Update
    suspend fun update(item: ProgramExerciseEntity)

    @Query("SELECT * FROM program_exercises WHERE programDayId = :dayId ORDER BY orderIndex ASC")
    fun observeByDay(dayId: Long): Flow<List<ProgramExerciseEntity>>

    @Query("SELECT * FROM program_exercises WHERE programDayId = :dayId ORDER BY orderIndex ASC")
    suspend fun getByDay(dayId: Long): List<ProgramExerciseEntity>

    @Query("DELETE FROM program_exercises WHERE programDayId = :dayId")
    suspend fun deleteByDay(dayId: Long)

    @Query("DELETE FROM program_exercises WHERE id = :id")
    suspend fun delete(id: Long)
}
