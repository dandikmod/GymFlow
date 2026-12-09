package com.gymflow.app

import com.gymflow.app.data.database.entity.*
import com.gymflow.app.domain.usecase.GenerateProgramUseCase
import com.gymflow.app.data.repository.ExerciseRepository
import com.gymflow.app.data.repository.ProgramRepository
import com.gymflow.app.data.repository.UserProfileRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

class GenerateProgramUseCaseTest {

    @Mock
    lateinit var userProfileRepository: UserProfileRepository

    @Mock
    lateinit var exerciseRepository: ExerciseRepository

    @Mock
    lateinit var programRepository: ProgramRepository

    private lateinit var useCase: GenerateProgramUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        useCase = GenerateProgramUseCase(userProfileRepository, exerciseRepository, programRepository)
    }

    @Test
    fun `should generate full body program for beginner with 3 days`() = runBlocking {
        // Given
        val profile = UserProfile(
            name = "Test",
            ageRange = AgeRange.AGE_18_25,
            workoutLocation = WorkoutLocation.GYM,
            experienceLevel = ExperienceLevel.BEGINNER,
            goals = listOf(Goal.BUILD_MUSCLE),
            weeklyFrequency = 3,
            workoutDays = listOf(2, 4, 6),
            sessionDuration = SessionDuration.MIN_45,
            availableEquipment = listOf(Equipment.DUMBBELL, Equipment.BARBELL, Equipment.MACHINE),
            onboardingCompleted = false,
            onboardingStep = 12
        )

        val exercises = listOf(
            createExercise("Bench Press", MuscleGroup.CHEST, Equipment.BARBELL, Difficulty.BEGINNER),
            createExercise("Squat", MuscleGroup.QUADRICEPS, Equipment.BARBELL, Difficulty.BEGINNER),
            createExercise("Deadlift", MuscleGroup.BACK, Equipment.BARBELL, Difficulty.INTERMEDIATE),
            createExercise("Overhead Press", MuscleGroup.SHOULDERS, Equipment.BARBELL, Difficulty.BEGINNER),
            createExercise("Row", MuscleGroup.BACK, Equipment.DUMBBELL, Difficulty.BEGINNER),
            createExercise("Lunge", MuscleGroup.QUADRICEPS, Equipment.DUMBBELL, Difficulty.BEGINNER)
        )

        Mockito.`when`(userProfileRepository.getProfileSync()).thenReturn(profile)
        Mockito.`when`(exerciseRepository.getAllSync()).thenReturn(exercises)
        Mockito.`when`(programRepository.insert(Mockito.any())).thenReturn(1L)
        Mockito.`when`(programRepository.insertDays(Mockito.any())).thenReturn(listOf(1L, 2L, 3L))
        Mockito.`when`(programRepository.insertExercises(Mockito.any())).thenReturn(listOf(1L, 2L, 3L, 4L, 5L, 6L))
        Mockito.`when`(programRepository.update(Mockito.any())).thenReturn(1)

        // When
        val result = useCase()

        // Then
        assertTrue(result is GenerateProgramUseCase.ProgramGenerationResult.Success)
        val program = (result as GenerateProgramUseCase.ProgramGenerationResult.Success).program
        assertEquals(ProgramSplit.FULL_BODY, program.split)
        assertEquals(3, program.daysPerWeek)
    }

    @Test
    fun `should generate upper lower program for intermediate with 4 days`() = runBlocking {
        // Given
        val profile = UserProfile(
            name = "Test",
            ageRange = AgeRange.AGE_26_35,
            workoutLocation = WorkoutLocation.GYM,
            experienceLevel = ExperienceLevel.INTERMEDIATE,
            goals = listOf(Goal.BUILD_MUSCLE, Goal.IMPROVE_ENDURANCE),
            weeklyFrequency = 4,
            workoutDays = listOf(2, 3, 5, 6),
            sessionDuration = SessionDuration.MIN_60,
            availableEquipment = listOf(Equipment.DUMBBELL, Equipment.BARBELL, Equipment.CABLE, Equipment.MACHINE),
            onboardingCompleted = false,
            onboardingStep = 12
        )

        val exercises = (1..20).map { i ->
            val muscleGroup = when (i % 4) {
                0 -> MuscleGroup.CHEST
                1 -> MuscleGroup.BACK
                2 -> MuscleGroup.QUADRICEPS
                else -> MuscleGroup.SHOULDERS
            }
            createExercise("Exercise $i", muscleGroup, Equipment.DUMBBELL, Difficulty.INTERMEDIATE)
        }

        Mockito.`when`(userProfileRepository.getProfileSync()).thenReturn(profile)
        Mockito.`when`(exerciseRepository.getAllSync()).thenReturn(exercises)
        Mockito.`when`(programRepository.insert(Mockito.any())).thenReturn(1L)
        Mockito.`when`(programRepository.insertDays(Mockito.any())).thenReturn(listOf(1L, 2L, 3L, 4L))
        Mockito.`when`(programRepository.insertExercises(Mockito.any())).thenReturn((1..20).map { it.toLong() })
        Mockito.`when`(programRepository.update(Mockito.any())).thenReturn(1)

        // When
        val result = useCase()

        // Then
        assertTrue(result is GenerateProgramUseCase.ProgramGenerationResult.Success)
        val program = (result as GenerateProgramUseCase.ProgramGenerationResult.Success).program
        assertEquals(ProgramSplit.UPPER_LOWER, program.split)
        assertEquals(4, program.daysPerWeek)
    }

    @Test
    fun `should generate home bodyweight program when no equipment`() = runBlocking {
        // Given
        val profile = UserProfile(
            name = "Test",
            ageRange = AgeRange.AGE_18_25,
            workoutLocation = WorkoutLocation.HOME,
            experienceLevel = ExperienceLevel.BEGINNER,
            goals = listOf(Goal.HEALTHY_HABITS),
            weeklyFrequency = 3,
            workoutDays = listOf(2, 4, 6),
            sessionDuration = SessionDuration.MIN_30,
            availableEquipment = listOf(Equipment.NONE),
            onboardingCompleted = false,
            onboardingStep = 12
        )

        val exercises = listOf(
            createExercise("Push-up", MuscleGroup.CHEST, Equipment.BODYWEIGHT, Difficulty.BEGINNER),
            createExercise("Squat", MuscleGroup.QUADRICEPS, Equipment.BODYWEIGHT, Difficulty.BEGINNER),
            createExercise("Plank", MuscleGroup.ABS, Equipment.BODYWEIGHT, Difficulty.BEGINNER),
            createExercise("Lunge", MuscleGroup.QUADRICEPS, Equipment.BODYWEIGHT, Difficulty.BEGINNER),
            createExercise("Glute Bridge", MuscleGroup.GLUTES, Equipment.BODYWEIGHT, Difficulty.BEGINNER)
        )

        Mockito.`when`(userProfileRepository.getProfileSync()).thenReturn(profile)
        Mockito.`when`(exerciseRepository.getAllSync()).thenReturn(exercises)
        Mockito.`when`(programRepository.insert(Mockito.any())).thenReturn(1L)
        Mockito.`when`(programRepository.insertDays(Mockito.any())).thenReturn(listOf(1L, 2L, 3L))
        Mockito.`when`(programRepository.insertExercises(Mockito.any())).thenReturn(listOf(1L, 2L, 3L, 4L, 5L))
        Mockito.`when`(programRepository.update(Mockito.any())).thenReturn(1)

        // When
        val result = useCase()

        // Then
        assertTrue(result is GenerateProgramUseCase.ProgramGenerationResult.Success)
        val program = (result as GenerateProgramUseCase.ProgramGenerationResult.Success).program
        assertEquals(ProgramSplit.HOME_BODYWEIGHT, program.split)
    }

    private fun createExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        difficulty: Difficulty
    ): Exercise {
        return Exercise(
            id = "ex_$name",
            nameTr = name,
            nameEn = name,
            muscleGroup = muscleGroup,
            equipment = equipment,
            difficulty = difficulty,
            descriptionTr = "Açıklama",
            descriptionEn = "Description",
            instructionsTr = listOf("Adım 1", "Adım 2"),
            instructionsEn = listOf("Step 1", "Step 2"),
            breathingTr = "Nefes alıp ver",
            breathingEn = "Breathe in and out",
            commonMistakesTr = listOf(),
            commonMistakesEn = listOf(),
            safetyWarningsTr = listOf(),
            safetyWarningsEn = listOf()
        )
    }
}