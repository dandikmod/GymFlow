package com.gymflow.app.domain

import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.Goal
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.SplitType
import com.gymflow.app.data.WorkoutLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgramGeneratorTest {

    private val generator = ProgramGenerator()

    private fun exercise(
        id: String,
        muscle: MuscleGroup,
        equipment: Equipment = Equipment.BODYWEIGHT,
        difficulty: Difficulty = Difficulty.BEGINNER
    ) = ExerciseEntity(
        id = id,
        nameTr = id,
        nameEn = id,
        muscle = muscle,
        equipment = equipment,
        difficulty = difficulty
    )

    private val library = buildList {
        MuscleGroup.entries.forEach { muscle ->
            add(exercise("bw_${muscle.name}", muscle, Equipment.BODYWEIGHT))
            add(exercise("db_${muscle.name}", muscle, Equipment.DUMBBELL))
            add(exercise("bb_${muscle.name}", muscle, Equipment.BARBELL))
            add(exercise("mc_${muscle.name}", muscle, Equipment.MACHINE))
            add(exercise("cb_${muscle.name}", muscle, Equipment.CABLE))
        }
    }

    private fun profile(
        goals: List<Goal> = listOf(Goal.BUILD_MUSCLE),
        frequency: Int = 3,
        location: WorkoutLocation = WorkoutLocation.GYM,
        equipment: List<Equipment> = listOf(
            Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
            Equipment.CABLE, Equipment.BODYWEIGHT
        ),
        experience: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
        age: AgeRange = AgeRange.AGE_26_35
    ) = ProfileEntity(
        name = "Test",
        ageRange = age,
        location = location,
        experience = experience,
        goals = goals,
        weeklyFrequency = frequency,
        workoutDays = (1..frequency).toList(),
        sessionMinutes = 45,
        equipment = equipment,
        createdAt = 42L
    )

    @Test
    fun generatesRequestedNumberOfDaysWithRealExercises() {
        val result = generator.generate(profile(), library)
        assertNotNull(result)
        result!!
        assertEquals(3, result.days.size)
        assertEquals(3, result.program.daysPerWeek)
        assertEquals(result.days.size, result.exercisesByDay.size)
        result.exercisesByDay.forEach { day ->
            assertTrue("Every day should contain exercises", day.isNotEmpty())
            assertTrue(day.all { it.targetSets in 1..6 })
        }
    }

    @Test
    fun homeProfileOnlyUsesAvailableEquipment() {
        val home = profile(
            location = WorkoutLocation.HOME,
            equipment = listOf(Equipment.DUMBBELL, Equipment.BODYWEIGHT),
            experience = ExperienceLevel.BEGINNER
        )
        val result = generator.generate(home, library)!!
        val byId = library.associateBy { it.id }
        val used = result.exercisesByDay.flatten().mapNotNull { byId[it.exerciseId] }
        assertTrue(used.isNotEmpty())
        assertTrue(
            "Home plan must never require gym-only equipment",
            used.all {
                it.equipment in setOf(
                    Equipment.DUMBBELL,
                    Equipment.BODYWEIGHT,
                    Equipment.NONE,
                    Equipment.RESISTANCE_BAND
                )
            }
        )
    }

    @Test
    fun under18PlanIsConservativeAndNeverWeightLossFocused() {
        val minor = profile(
            age = AgeRange.UNDER_18,
            goals = listOf(Goal.HEALTHY_HABITS),
            experience = ExperienceLevel.ADVANCED
        )
        val result = generator.generate(minor, library)!!
        val byId = library.associateBy { it.id }

        assertEquals("10-15", generator.repRange(minor))
        assertTrue(result.program.description.contains("kilo kaybı hedeflemez"))

        val used = result.exercisesByDay.flatten().mapNotNull { byId[it.exerciseId] }
        assertTrue(used.all { it.difficulty != Difficulty.ADVANCED })
        assertTrue(result.exercisesByDay.flatten().all { it.targetSets <= 2 })
    }

    @Test
    fun dislikedExercisesAreNeverScheduled() {
        val disliked = "bw_CHEST"
        val base = profile(location = WorkoutLocation.HOME, equipment = listOf(Equipment.BODYWEIGHT))
        val result = generator.generate(base.copy(dislikedExerciseIds = listOf(disliked)), library)!!
        assertFalse(result.exercisesByDay.flatten().any { it.exerciseId == disliked })
    }

    @Test
    fun chooseSplitRespectsGoalFrequencyAndLocation() {
        assertEquals(
            SplitType.FULL_BODY,
            generator.chooseSplit(profile(frequency = 3, experience = ExperienceLevel.BEGINNER))
        )
        assertEquals(
            SplitType.UPPER_LOWER,
            generator.chooseSplit(profile(frequency = 4))
        )
        assertEquals(
            SplitType.PUSH_PULL_LEGS,
            generator.chooseSplit(profile(frequency = 5))
        )
        assertEquals(
            SplitType.HOME_BODYWEIGHT,
            generator.chooseSplit(
                profile(
                    frequency = 3,
                    location = WorkoutLocation.HOME,
                    equipment = listOf(Equipment.BODYWEIGHT)
                )
            )
        )
        assertEquals(
            SplitType.MOBILITY,
            generator.chooseSplit(profile(goals = listOf(Goal.IMPROVE_FLEXIBILITY), frequency = 3))
        )
    }

    @Test
    fun slotsAndRestScaleWithProfile() {
        assertEquals(3, generator.exerciseSlots(20))
        assertEquals(5, generator.exerciseSlots(45))
        assertEquals(8, generator.exerciseSlots(90))
        assertEquals(120, generator.restFor(profile(experience = ExperienceLevel.ADVANCED)))
        assertEquals(60, generator.restFor(profile(goals = listOf(Goal.IMPROVE_ENDURANCE))))
    }

    @Test
    fun emptyLibraryReturnsNull() {
        assertEquals(null, generator.generate(profile(), emptyList()))
    }
}
