package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.*
import com.gymflow.app.data.repository.ExerciseRepository
import com.gymflow.app.data.repository.ProgramRepository
import com.gymflow.app.data.repository.UserProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GenerateProgramUseCase(
    private val userProfileRepository: UserProfileRepository,
    private val exerciseRepository: ExerciseRepository,
    private val programRepository: ProgramRepository
) {

    operator fun invoke(): ProgramGenerationResult = withContext(Dispatchers.IO) {
        val profile = userProfileRepository.getProfileSync()
            ?: return@withContext ProgramGenerationResult.Error("User profile not found")

        val allExercises = exerciseRepository.getAllSync()
        val suitableExercises = filterExercises(allExercises, profile)

        if (suitableExercises.isEmpty()) {
            return@withContext ProgramGenerationResult.Error("No suitable exercises found for your profile")
        }

        val split = determineProgramSplit(profile)
        val program = createProgram(profile, split)
        val programId = programRepository.insert(program)

        val days = createProgramDays(profile, split, programId)
        programRepository.insertDays(days)

        for (day in days) {
            val exercisesForDay = selectExercisesForDay(suitableExercises, day, profile, split)
            val programExercises = exercisesForDay.mapIndexed { index, exercise ->
                ProgramExercise(
                    programDayId = day.id!!,
                    exerciseId = exercise.id,
                    exerciseNameTr = exercise.nameTr,
                    exerciseNameEn = exercise.nameEn,
                    orderIndex = index,
                    targetSets = calculateTargetSets(exercise, profile),
                    targetReps = calculateTargetReps(exercise, profile),
                    restTimeSeconds = calculateRestTime(exercise, profile),
                    isSuperset = shouldBeSuperset(exercise, index, exercisesForDay)
                )
            }
            programRepository.insertExercises(programExercises)
        }

        val updatedProgram = program.copy(isActive = true)
        programRepository.update(updatedProgram)
        userProfileRepository.updateOnboardingStatus(true, 13)

        ProgramGenerationResult.Success(updatedProgram)
    }

    private fun filterExercises(exercises: List<Exercise>, profile: UserProfile): List<Exercise> {
        return exercises.filter { exercise ->
            // Filter by available equipment
            val hasEquipment = profile.availableEquipment.contains(exercise.equipment) ||
                exercise.equipment == Equipment.BODYWEIGHT ||
                exercise.equipment == Equipment.NONE

            // Filter by disliked exercises
            val notDisliked = exercise.id !in profile.dislikedExercises

            // Filter by difficulty based on experience level
            val appropriateDifficulty = when (profile.experienceLevel) {
                ExperienceLevel.BEGINNER -> exercise.difficulty != Difficulty.ADVANCED
                ExperienceLevel.INTERMEDIATE -> true
                ExperienceLevel.ADVANCED -> true
            }

            // Filter by location (home vs gym)
            val locationMatch = when (profile.workoutLocation) {
                WorkoutLocation.HOME -> exercise.equipment in listOf(
                    Equipment.BODYWEIGHT, Equipment.DUMBBELL, Equipment.RESISTANCE_BAND,
                    Equipment.KETTLEBELL, Equipment.NONE
                )
                WorkoutLocation.GYM -> true
                WorkoutLocation.BOTH -> true
            }

            hasEquipment && notDisliked && appropriateDifficulty && locationMatch
        }
    }

    private fun determineProgramSplit(profile: UserProfile): ProgramSplit {
        return when {
            profile.workoutLocation == WorkoutLocation.HOME && profile.availableEquipment.none { it in listOf(Equipment.DUMBBELL, Equipment.KETTLEBELL, Equipment.RESISTANCE_BAND) } -> {
                if (profile.goals.contains(Goal.IMPROVE_CARDIO) || profile.goals.contains(Goal.IMPROVE_ENDURANCE)) {
                    ProgramSplit.CONDITIONING
                } else if (profile.goals.contains(Goal.IMPROVE_FLEXIBILITY)) {
                    ProgramSplit.MOBILITY
                } else {
                    ProgramSplit.HOME_BODYWEIGHT
                }
            }
            profile.workoutLocation == WorkoutLocation.HOME && profile.availableEquipment.any { it in listOf(Equipment.DUMBBELL, Equipment.KETTLEBELL) } -> {
                ProgramSplit.HOME_DUMBBELL
            }
            profile.weeklyFrequency <= 2 -> ProgramSplit.FULL_BODY
            profile.weeklyFrequency == 3 -> when {
                profile.experienceLevel == ExperienceLevel.BEGINNER -> ProgramSplit.FULL_BODY
                else -> ProgramSplit.UPPER_LOWER
            }
            profile.weeklyFrequency == 4 -> ProgramSplit.UPPER_LOWER
            profile.weeklyFrequency >= 5 -> when {
                profile.experienceLevel == ExperienceLevel.ADVANCED -> ProgramSplit.PUSH_PULL_LEGS
                else -> ProgramSplit.UPPER_LOWER
            }
            else -> ProgramSplit.FULL_BODY
        }
    }

    private fun createProgram(profile: UserProfile, split: ProgramSplit): Program {
        val name = when (split) {
            ProgramSplit.FULL_BODY -> "Full Body Program"
            ProgramSplit.UPPER_LOWER -> "Upper/Lower Split"
            ProgramSplit.PUSH_PULL_LEGS -> "Push/Pull/Legs"
            ProgramSplit.UPPER_BODY -> "Upper Body Focus"
            ProgramSplit.LOWER_BODY -> "Lower Body Focus"
            ProgramSplit.HOME_BODYWEIGHT -> "Home Bodyweight Program"
            ProgramSplit.HOME_DUMBBELL -> "Home Dumbbell Program"
            ProgramSplit.CONDITIONING -> "Conditioning Program"
            ProgramSplit.MOBILITY -> "Mobility & Flexibility"
        }
        return Program(
            name = name,
            description = generateDescription(profile, split),
            type = ProgramType.GENERATED,
            split = split,
            daysPerWeek = profile.weeklyFrequency,
            isActive = false
        )
    }

    private fun createProgramDays(profile: UserProfile, split: ProgramSplit, programId: Long): List<ProgramDay> {
        val workoutDays = if (profile.workoutDays.isNotEmpty()) {
            profile.workoutDays.sorted()
        } else {
            getDefaultWorkoutDays(profile.weeklyFrequency)
        }

        return split.daysForFrequency(profile.weeklyFrequency).mapIndexed { index, dayName ->
            val dayOfWeek = workoutDays.getOrElse(index) { (index % 7) + 1 }
            ProgramDay(
                programId = programId,
                name = dayName,
                dayOfWeek = dayOfWeek,
                orderIndex = index,
                isRestDay = dayName.contains("Rest", ignoreCase = true) || dayName.contains("Dinlenme", ignoreCase = true)
            )
        }
    }

    private fun selectExercisesForDay(
        exercises: List<Exercise>,
        day: ProgramDay,
        profile: UserProfile,
        split: ProgramSplit
    ): List<Exercise> {
        if (day.isRestDay) return emptyList()

        val targetMuscleGroups = split.muscleGroupsForDay(day.name)
        val filtered = exercises.filter { ex ->
            ex.muscleGroup in targetMuscleGroups ||
            ex.secondaryMuscleGroups.any { it in targetMuscleGroups }
        }

        // Prioritize preferred exercises
        val preferred = filtered.filter { ex -> ex.id in profile.preferredExercises }
        val others = filtered.filter { ex -> ex.id !in profile.preferredExercises }

        val selected = mutableListOf<Exercise>()
        selected.addAll(preferred)
        selected.addAll(others)

        // Limit exercises per day based on session duration
        val maxExercises = when (profile.sessionDuration) {
            SessionDuration.MIN_20 -> 4
            SessionDuration.MIN_30 -> 5
            SessionDuration.MIN_45 -> 6
            SessionDuration.MIN_60 -> 7
            SessionDuration.MIN_90 -> 9
        }

        return selected.take(maxExercises)
    }

    private fun calculateTargetSets(exercise: Exercise, profile: UserProfile): Int {
        return when (profile.experienceLevel) {
            ExperienceLevel.BEGINNER -> 3
            ExperienceLevel.INTERMEDIATE -> when (exercise.difficulty) {
                Difficulty.BEGINNER -> 4
                Difficulty.INTERMEDIATE -> 3
                Difficulty.ADVANCED -> 3
            }
            ExperienceLevel.ADVANCED -> when (exercise.difficulty) {
                Difficulty.BEGINNER -> 4
                Difficulty.INTERMEDIATE -> 4
                Difficulty.ADVANCED -> 3
            }
        }
    }

    private fun calculateTargetReps(exercise: Exercise, profile: UserProfile): String {
        val goalReps = if (profile.goals.contains(Goal.BUILD_MUSCLE)) "8-12"
        else if (profile.goals.contains(Goal.IMPROVE_ENDURANCE)) "12-15"
        else if (profile.goals.contains(Goal.IMPROVE_CARDIO)) "15-20"
        else "8-12"

        return when (exercise.difficulty) {
            Difficulty.ADVANCED -> "6-8"
            Difficulty.INTERMEDIATE -> goalReps
            Difficulty.BEGINNER -> "10-15"
        }
    }

    private fun calculateRestTime(exercise: Exercise, profile: UserProfile): Int {
        return when (exercise.difficulty) {
            Difficulty.ADVANCED -> 180
            Difficulty.INTERMEDIATE -> 120
            Difficulty.BEGINNER -> 90
        }
    }

    private fun shouldBeSuperset(exercise: Exercise, index: Int, allExercises: List<Exercise>): Boolean {
        if (index >= allExercises.size - 1) return false
        val nextExercise = allExercises[index + 1]
        // Superset opposing muscle groups
        return isOpposingMuscleGroup(exercise.muscleGroup, nextExercise.muscleGroup)
    }

    private fun isOpposingMuscleGroup(group1: MuscleGroup, group2: MuscleGroup): Boolean {
        return (group1 == MuscleGroup.CHEST && group2 == MuscleGroup.BACK) ||
            (group1 == MuscleGroup.BACK && group2 == MuscleGroup.CHEST) ||
            (group1 == MuscleGroup.BICEPS && group2 == MuscleGroup.TRICEPS) ||
            (group1 == MuscleGroup.TRICEPS && group2 == MuscleGroup.BICEPS) ||
            (group1 == MuscleGroup.QUADRICEPS && group2 == MuscleGroup.HAMSTRINGS) ||
            (group1 == MuscleGroup.HAMSTRINGS && group2 == MuscleGroup.QUADRICEPS)
    }

    private fun generateDescription(profile: UserProfile, split: ProgramSplit): String {
        val goalsText = profile.goals.joinToString(", ") { it.displayNameTr }
        return "Kişiselleştirilmiş $split antrenman programı. Hedefleriniz: $goalsText. " +
            "Deneyim seviyesi: ${profile.experienceLevel.displayNameTr}. " +
            "Haftada ${profile.weeklyFrequency} gün, seans başına ${profile.sessionDuration.minutes} dakika."
    }

    private fun getDefaultWorkoutDays(frequency: Int): List<Int> {
        return when (frequency) {
            1 -> listOf(2) // Monday
            2 -> listOf(2, 5) // Mon, Thu
            3 -> listOf(2, 4, 6) // Mon, Wed, Fri
            4 -> listOf(2, 3, 5, 6) // Mon, Tue, Thu, Fri
            5 -> listOf(2, 3, 4, 5, 6) // Mon-Fri
            6 -> listOf(1, 2, 3, 4, 5, 6) // Mon-Sat
            else -> listOf(2, 4, 6)
        }
    }

    sealed class ProgramGenerationResult {
        data class Success(val program: Program) : ProgramGenerationResult()
        data class Error(val message: String) : ProgramGenerationResult()
    }
}