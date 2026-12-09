package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.repository.ExerciseRepository
import com.gymflow.app.data.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GetStatisticsUseCase(
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository
) {

    operator fun invoke(): StatisticsResult = withContext(Dispatchers.IO) {
        val allWorkouts = workoutRepository.getAllSync()
        val completedWorkouts = allWorkouts.filter { it.status == com.gymflow.app.data.database.entity.WorkoutStatus.COMPLETED }

        val totalWorkouts = completedWorkouts.size
        val totalDuration = completedWorkouts.sumOf { it.duration }
        val totalVolume = completedWorkouts.sumOf { it.totalVolume }
        val totalSets = completedWorkouts.sumOf { it.completedSets }

        // Weekly stats (last 7 days)
        val now = System.currentTimeMillis()
        val weekAgo = now - (7 * 24 * 60 * 60 * 1000)
        val thisWeekWorkouts = completedWorkouts.filter { it.startTime >= weekAgo }
        val weeklyCount = thisWeekWorkouts.size
        val weeklyDuration = thisWeekWorkouts.sumOf { it.duration }

        // Monthly stats (last 30 days)
        val monthAgo = now - (30 * 24 * 60 * 60 * 1000)
        val thisMonthWorkouts = completedWorkouts.filter { it.startTime >= monthAgo }
        val monthlyCount = thisMonthWorkouts.size

        // Yearly stats (last 365 days)
        val yearAgo = now - (365 * 24 * 60 * 60 * 1000)
        val thisYearWorkouts = completedWorkouts.filter { it.startTime >= yearAgo }
        val yearlyCount = thisYearWorkouts.size

        // Muscle group distribution
        val muscleGroupCounts = mutableMapOf<com.gymflow.app.data.database.entity.MuscleGroup, Int>()
        for (workout in completedWorkouts) {
            for (muscle in workout.musclesWorked) {
                muscleGroupCounts[muscle] = muscleGroupCounts.getOrDefault(muscle, 0) + 1
            }
        }

        // Most performed exercises
        val exerciseCounts = mutableMapOf<String, Int>()
        for (workout in completedWorkouts) {
            val exercises = workoutRepository.getExercisesByWorkoutIdSync(workout.id!!)
            for (exercise in exercises) {
                if (exercise.completedSets > 0) {
                    exerciseCounts[exercise.exerciseId] = exerciseCounts.getOrDefault(exercise.exerciseId, 0) + exercise.completedSets
                }
            }
        }
        val topExercises = exerciseCounts.entries.sortedByDescending { it.value }.take(10)

        // Workout streak
        val streak = calculateStreak(completedWorkouts)

        // Personal records (max weight per exercise)
        val personalRecords = mutableMapOf<String, Double>()
        for (workout in completedWorkouts) {
            val exercises = workoutRepository.getExercisesByWorkoutIdSync(workout.id!!)
            for (exercise in exercises) {
                val sets = workoutRepository.getSetsByWorkoutExerciseIdSync(exercise.id!!)
                val maxWeight = sets.filter { it.isCompleted }.maxByOrNull { it.weight }?.weight ?: 0.0
                if (maxWeight > personalRecords.getOrDefault(exercise.exerciseId, 0.0)) {
                    personalRecords[exercise.exerciseId] = maxWeight
                }
            }
        }

        StatisticsResult.Success(Statistics(
            totalWorkouts = totalWorkouts,
            totalDuration = totalDuration,
            totalVolume = totalVolume,
            totalSets = totalSets,
            weeklyCount = weeklyCount,
            weeklyDuration = weeklyDuration,
            monthlyCount = monthlyCount,
            yearlyCount = yearlyCount,
            muscleGroupDistribution = muscleGroupCounts,
            topExercises = topExercises.map { it.key },
            streak = streak,
            personalRecords = personalRecords
        ))
    }

    private fun calculateStreak(workouts: List<Workout>): Int {
        if (workouts.isEmpty()) return 0

        val sortedWorkouts = workouts.sortedByDescending { it.startTime }
        var streak = 0
        var currentDate = System.currentTimeMillis()

        // Normalize to start of day
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = currentDate
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        currentDate = cal.timeInMillis

        for (workout in sortedWorkouts) {
            val workoutDate = workout.startTime
            cal.timeInMillis = workoutDate
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val normalizedWorkoutDate = cal.timeInMillis

            if (normalizedWorkoutDate == currentDate || normalizedWorkoutDate == currentDate - 24 * 60 * 60 * 1000) {
                streak++
                currentDate = normalizedWorkoutDate
            } else if (normalizedWorkoutDate < currentDate - 24 * 60 * 60 * 1000) {
                break
            }
        }

        return streak
    }

    data class Statistics(
        val totalWorkouts: Int,
        val totalDuration: Long,
        val totalVolume: Double,
        val totalSets: Int,
        val weeklyCount: Int,
        val weeklyDuration: Long,
        val monthlyCount: Int,
        val yearlyCount: Int,
        val muscleGroupDistribution: Map<com.gymflow.app.data.database.entity.MuscleGroup, Int>,
        val topExercises: List<String>,
        val streak: Int,
        val personalRecords: Map<String, Double>
    )

    sealed class StatisticsResult {
        data class Success(val statistics: Statistics) : StatisticsResult()
        data class Error(val message: String) : StatisticsResult()
    }

    // Exercise history for specific exercise
    operator fun getExerciseHistory(exerciseId: String, limit: Int = 50): ExerciseHistoryResult = withContext(Dispatchers.IO) {
        val history = workoutRepository.getExerciseHistoryLimited(exerciseId, limit)
        val exercise = exerciseRepository.getByIdSync(exerciseId)

        if (exercise == null) {
            return@withContext ExerciseHistoryResult.Error("Exercise not found")
        }

        val sessions = mutableListOf<ExerciseSession>()
        var currentWorkoutId: Long = -1
        var sessionSets = mutableListOf<Set>()
        var sessionDate = 0L

        for (set in history) {
            if (set.workoutExerciseId != currentWorkoutId) {
                // Save previous session
                if (sessionSets.isNotEmpty()) {
                    sessions.add(ExerciseSession(
                        date = sessionDate,
                        sets = sessionSets.toList(),
                        maxWeight = sessionSets.maxByOrNull { it.weight }?.weight ?: 0.0,
                        totalReps = sessionSets.sumOf { it.reps },
                        totalVolume = sessionSets.sumOf { it.weight * it.reps }
                    ))
                }
                // Start new session (we'd need to fetch workout date)
                // For now, approximate
                sessionSets = mutableListOf()
                sessionDate = System.currentTimeMillis() // Placeholder
                currentWorkoutId = set.workoutExerciseId
            }
            if (set.isCompleted) {
                sessionSets.add(set)
            }
        }
        // Add last session
        if (sessionSets.isNotEmpty()) {
            sessions.add(ExerciseSession(
                date = sessionDate,
                sets = sessionSets.toList(),
                maxWeight = sessionSets.maxByOrNull { it.weight }?.weight ?: 0.0,
                totalReps = sessionSets.sumOf { it.reps },
                totalVolume = sessionSets.sumOf { it.weight * it.reps }
            ))
        }

        ExerciseHistoryResult.Success(ExerciseHistory(
            exerciseId = exerciseId,
            exerciseNameTr = exercise.nameTr,
            exerciseNameEn = exercise.nameEn,
            sessions = sessions.reversed() // Oldest first for charts
        ))
    }

    data class ExerciseHistory(
        val exerciseId: String,
        val exerciseNameTr: String,
        val exerciseNameEn: String,
        val sessions: List<ExerciseSession>
    )

    data class ExerciseSession(
        val date: Long,
        val sets: List<Set>,
        val maxWeight: Double,
        val totalReps: Int,
        val totalVolume: Double
    )

    sealed class ExerciseHistoryResult {
        data class Success(val history: ExerciseHistory) : ExerciseHistoryResult()
        data class Error(val message: String) : ExerciseHistoryResult()
    }
}