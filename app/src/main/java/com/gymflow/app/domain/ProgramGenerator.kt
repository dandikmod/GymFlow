package com.gymflow.app.domain

import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.Goal
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.ProgramDayEntity
import com.gymflow.app.data.ProgramEntity
import com.gymflow.app.data.ProgramExerciseEntity
import com.gymflow.app.data.ProgramKind
import com.gymflow.app.data.SplitType
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.data.WorkoutLocation
import kotlin.random.Random

data class GeneratedProgram(
    val program: ProgramEntity,
    val days: List<ProgramDayEntity>,
    val exercisesByDay: List<List<ProgramExerciseEntity>>
)

/**
 * Builds a personalised, fully local training plan.
 *
 * The generator is deterministic for a given profile + seed, which makes it
 * testable, while the seed (profile creation time) keeps repeated generations
 * from producing the exact same session order.
 */
class ProgramGenerator {

    private enum class DayKind { STRENGTH, CONDITIONING, MOBILITY }

    private data class DayPlan(
        val nameTr: String,
        val nameEn: String,
        val groups: List<MuscleGroup>,
        val kind: DayKind = DayKind.STRENGTH
    )

    fun generate(
        profile: ProfileEntity,
        exercises: List<ExerciseEntity>,
        recentWorkouts: List<WorkoutEntity> = emptyList(),
        now: Long = System.currentTimeMillis(),
        seed: Long = profile.createdAt
    ): GeneratedProgram? {
        if (exercises.isEmpty()) return null

        val random = Random(seed)
        val split = chooseSplit(profile)
        val plans = dayPlans(profile, split)
        if (plans.isEmpty()) return null

        val slots = exerciseSlots(profile.sessionMinutes)
        val excluded = profile.dislikedExerciseIds.toSet()
        val recentMuscles = recoveryMuscles(recentWorkouts, now)
        val equipment = allowedEquipment(profile)
        val counts = if (profile.isMinor || profile.ageRange in setOf(AgeRange.AGE_56_65, AgeRange.OVER_65)) {
            2
        } else {
            when (profile.experience) {
                ExperienceLevel.BEGINNER -> 3
                ExperienceLevel.INTERMEDIATE -> 3
                ExperienceLevel.ADVANCED -> 4
            }
        }
        val restSeconds = restFor(profile)
        val reps = repRange(profile)
        val usedIds = mutableMapOf<String, Int>()

        val days = mutableListOf<ProgramDayEntity>()
        val dayExercises = mutableListOf<List<ProgramExerciseEntity>>()
        val weekdays = chooseWeekdays(profile, plans.size)

        val order = rotateForRecovery(plans, recentMuscles)

        order.forEachIndexed { index, plan ->
            val picked = pickExercises(
                plan = plan,
                profile = profile,
                exercises = exercises,
                equipment = equipment,
                excluded = excluded,
                slots = slots,
                random = random,
                usedIds = usedIds
            )
            if (picked.isEmpty()) return@forEachIndexed

            val day = ProgramDayEntity(
                programId = 0,
                nameTr = plan.nameTr,
                nameEn = plan.nameEn,
                dayOfWeek = weekdays.getOrElse(index) { ((index % 7) + 1) },
                orderIndex = index
            )
            days.add(day)
            dayExercises.add(
                picked.mapIndexed { order, exercise ->
                    val isCardio = exercise.muscle == MuscleGroup.CARDIO
                    val isMobility = exercise.muscle == MuscleGroup.STRETCHING
                    val recentlyTrained = exercise.muscle in recentMuscles
                    val sets = when {
                        isCardio || isMobility -> 1
                        recentlyTrained || profile.hasLimitations -> (counts - 1).coerceAtLeast(2)
                        else -> counts
                    }
                    ProgramExerciseEntity(
                        programDayId = 0,
                        exerciseId = exercise.id,
                        nameTr = exercise.nameTr,
                        nameEn = exercise.nameEn,
                        muscle = exercise.muscle,
                        orderIndex = order,
                        targetSets = sets,
                        targetReps = when {
                            isCardio -> if (profile.sessionMinutes >= 45) "15-20 dk" else "10-15 dk"
                            isMobility -> "30-45 sn"
                            else -> reps
                        },
                        restSeconds = when {
                            isCardio || isMobility -> 0
                            exercise.muscle in setOf(MuscleGroup.ABS, MuscleGroup.FOREARMS, MuscleGroup.CALVES) -> 60
                            else -> restSeconds
                        },
                        notes = if (profile.hasLimitations && exercise.equipment == Equipment.BARBELL) {
                            "Sakatlık durumunda daha stabil bir alternatif seçin / Choose a more stable alternative if you have limitations."
                        } else ""
                    )
                }
            )
        }

        if (days.isEmpty()) return null

        val name = when (split) {
            SplitType.FULL_BODY -> "Full Body"
            SplitType.UPPER_LOWER -> "Upper / Lower"
            SplitType.PUSH_PULL_LEGS -> "Push / Pull / Legs"
            SplitType.HOME_BODYWEIGHT -> "Evde Vücut Ağırlığı / Home Bodyweight"
            SplitType.HOME_DUMBBELL -> "Evde Dumbbell / Home Dumbbell"
            SplitType.CONDITIONING -> "Kondisyon / Conditioning"
            SplitType.MOBILITY -> "Hareketlilik / Mobility"
            SplitType.CUSTOM -> "Özel Program / Custom"
        }

        val program = ProgramEntity(
            name = name,
            description = description(profile, split, days.size),
            kind = ProgramKind.GENERATED,
            split = split,
            daysPerWeek = days.size,
            isActive = true
        )

        return GeneratedProgram(program, days, dayExercises)
    }

    /* ------------------------------------------------------------------ */
    /* Split & day plans                                                   */
    /* ------------------------------------------------------------------ */

    fun chooseSplit(profile: ProfileEntity): SplitType {
        val wantsMobility = profile.goals.contains(Goal.IMPROVE_FLEXIBILITY)
        val wantsCardio = profile.goals.contains(Goal.IMPROVE_CARDIO)
        val home = profile.location == WorkoutLocation.HOME
        val hasGymEquipment = profile.equipment.any {
            it in setOf(Equipment.BARBELL, Equipment.CABLE, Equipment.MACHINE)
        }

        return when {
            wantsMobility && profile.weeklyFrequency <= 3 -> SplitType.MOBILITY
            wantsCardio && !wantsMobility && profile.weeklyFrequency >= 3 &&
                profile.goals.size == 1 -> SplitType.CONDITIONING
            home && (!hasGymEquipment || profile.weeklyFrequency <= 2) -> SplitType.HOME_BODYWEIGHT
            home && hasGymEquipment -> SplitType.HOME_DUMBBELL
            profile.weeklyFrequency <= 2 -> SplitType.FULL_BODY
            profile.experience == ExperienceLevel.BEGINNER && profile.weeklyFrequency <= 3 -> SplitType.FULL_BODY
            profile.weeklyFrequency == 3 -> SplitType.PUSH_PULL_LEGS
            profile.weeklyFrequency == 4 -> SplitType.UPPER_LOWER
            else -> SplitType.PUSH_PULL_LEGS
        }
    }

    private fun dayPlans(profile: ProfileEntity, split: SplitType): List<DayPlan> {
        val fullBody = listOf(
            DayPlan(
                "Full Body A", "Full Body A",
                listOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.QUADRICEPS, MuscleGroup.ABS, MuscleGroup.SHOULDERS)
            ),
            DayPlan(
                "Full Body B", "Full Body B",
                listOf(MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.ABS)
            ),
            DayPlan(
                "Full Body C", "Full Body C",
                listOf(MuscleGroup.SHOULDERS, MuscleGroup.BACK, MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.ABS)
            )
        )
        val upper = DayPlan(
            "Üst Vücut / Upper Body", "Upper Body",
            listOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS, MuscleGroup.BICEPS)
        )
        val lower = DayPlan(
            "Alt Vücut / Lower Body", "Lower Body",
            listOf(MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES, MuscleGroup.ABS)
        )
        val push = DayPlan(
            "İtiş / Push", "Push",
            listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS, MuscleGroup.ABS)
        )
        val pull = DayPlan(
            "Çekiş / Pull", "Pull",
            listOf(MuscleGroup.BACK, MuscleGroup.BICEPS, MuscleGroup.FOREARMS, MuscleGroup.ABS)
        )
        val legs = DayPlan(
            "Bacak / Legs", "Legs",
            listOf(MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES, MuscleGroup.ABS)
        )
        val conditioning = listOf(
            DayPlan(
                "Kondisyon A / Conditioning A", "Conditioning A",
                listOf(MuscleGroup.CARDIO, MuscleGroup.FULL_BODY, MuscleGroup.ABS), DayKind.CONDITIONING
            ),
            DayPlan(
                "Kondisyon B / Conditioning B", "Conditioning B",
                listOf(MuscleGroup.FULL_BODY, MuscleGroup.CARDIO, MuscleGroup.GLUTES), DayKind.CONDITIONING
            ),
            DayPlan(
                "Kondisyon C / Conditioning C", "Conditioning C",
                listOf(MuscleGroup.CARDIO, MuscleGroup.QUADRICEPS, MuscleGroup.ABS), DayKind.CONDITIONING
            )
        )
        val mobility = listOf(
            DayPlan(
                "Hareketlilik A / Mobility A", "Mobility A",
                listOf(MuscleGroup.STRETCHING, MuscleGroup.HAMSTRINGS, MuscleGroup.SHOULDERS), DayKind.MOBILITY
            ),
            DayPlan(
                "Hareketlilik B / Mobility B", "Mobility B",
                listOf(MuscleGroup.STRETCHING, MuscleGroup.GLUTES, MuscleGroup.BACK), DayKind.MOBILITY
            ),
            DayPlan(
                "Hareketlilik C / Mobility C", "Mobility C",
                listOf(MuscleGroup.STRETCHING, MuscleGroup.QUADRICEPS, MuscleGroup.CALVES), DayKind.MOBILITY
            )
        )

        val base = when (split) {
            SplitType.FULL_BODY -> fullBody
            SplitType.UPPER_LOWER -> listOf(upper, lower, upper, lower)
            SplitType.PUSH_PULL_LEGS -> listOf(push, pull, legs, push, pull, legs)
            SplitType.HOME_BODYWEIGHT, SplitType.HOME_DUMBBELL -> fullBody
            SplitType.CONDITIONING -> conditioning
            SplitType.MOBILITY -> mobility
            SplitType.CUSTOM -> fullBody
        }

        // Ensure enough distinct sessions for the requested frequency.
        val frequency = profile.weeklyFrequency.coerceIn(2, 6)
        val result = mutableListOf<DayPlan>()
        var i = 0
        while (result.size < frequency) {
            result.add(base[i % base.size])
            i++
        }
        return result
    }

    /* ------------------------------------------------------------------ */
    /* Selection                                                           */
    /* ------------------------------------------------------------------ */

    private fun pickExercises(
        plan: DayPlan,
        profile: ProfileEntity,
        exercises: List<ExerciseEntity>,
        equipment: Set<Equipment>,
        excluded: Set<String>,
        slots: Int,
        random: Random,
        usedIds: MutableMap<String, Int>
    ): List<ExerciseEntity> {
        val available = exercises.filter { ex ->
            ex.id !in excluded &&
                isEquipmentAllowed(ex, profile, equipment) &&
                isDifficultyAllowed(ex, profile) &&
                (ex.muscle != MuscleGroup.STRETCHING || plan.kind == DayKind.MOBILITY)
        }
        if (available.isEmpty()) return emptyList()

        if (plan.kind == DayKind.MOBILITY) {
            val stretches = available.filter { it.muscle == MuscleGroup.STRETCHING }.shuffled(random)
            val pool = if (stretches.size >= 2) stretches else available
            return pool.distinctBy { it.id }.take(slots)
        }

        val result = mutableListOf<ExerciseEntity>()
        val perGroup = mutableListOf<MutableList<ExerciseEntity>>()
        val groups = plan.groups.distinct()
        groups.forEach { _ -> perGroup.add(mutableListOf()) }

        // Round 1: one exercise per muscle group in priority order.
        groups.forEachIndexed { index, group ->
            val candidates = candidatesFor(group, available, profile, random, usedIds)
            candidates.firstOrNull()?.let {
                perGroup[index].add(it)
                usedIds[it.id] = (usedIds[it.id] ?: 0) + 1
            }
        }

        // Round 2: fill remaining slots with the least represented group,
        // preferring compound movements (more secondary muscles) first.
        var guard = 0
        while (result.size + perGroup.sumOf { it.size } < slots && guard < 60) {
            guard++
            val groupIndex = perGroup.indices
                .filter { groups[it] != MuscleGroup.ABS }
                .minByOrNull { perGroup[it].size }
                ?: break
            val group = groups[groupIndex]
            val chosenIds = perGroup.flatten().map { it.id }.toSet()
            val candidate = candidatesFor(group, available, profile, random, usedIds)
                .firstOrNull { it.id !in chosenIds }
            if (candidate == null) {
                if (perGroup.all { it.isNotEmpty() }) break else continue
            } else {
                perGroup[groupIndex].add(candidate)
                usedIds[candidate.id] = (usedIds[candidate.id] ?: 0) + 1
            }
        }

        // Flatten and order: big compound movements first, isolation last.
        val flattened = perGroup.flatten().distinctBy { it.id }
        val ordered = flattened.sortedWith(
            compareByDescending<ExerciseEntity> { it.secondaryMuscles.size }
                .thenByDescending { primaryOrder(it.muscle) }
        )
        result.addAll(ordered.take(slots))

        if (result.isEmpty()) {
            // Last resort: any allowed exercise.
            result.addAll(available.shuffled(random).take(slots))
        }
        return result
    }

    private fun candidatesFor(
        group: MuscleGroup,
        available: List<ExerciseEntity>,
        profile: ProfileEntity,
        random: Random,
        usedIds: Map<String, Int>
    ): List<ExerciseEntity> {
        val preferred = profile.preferredExerciseIds.toSet()
        return available.filter { it.muscle == group || (group == MuscleGroup.FULL_BODY && it.muscle == MuscleGroup.FULL_BODY) }
            .shuffled(random)
            .sortedWith(
                compareByDescending<ExerciseEntity> { it.id in preferred }
                    .thenBy { usedIds[it.id] ?: 0 }
                    .thenBy { difficultyDistance(it.difficulty, profile.experience) }
                    .thenByDescending { it.secondaryMuscles.size }
            )
    }

    private fun primaryOrder(muscle: MuscleGroup): Int = when (muscle) {
        MuscleGroup.FULL_BODY -> 10
        MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES -> 9
        MuscleGroup.CHEST, MuscleGroup.BACK -> 8
        MuscleGroup.SHOULDERS -> 7
        MuscleGroup.TRICEPS, MuscleGroup.BICEPS -> 6
        MuscleGroup.ABS -> 5
        MuscleGroup.CALVES, MuscleGroup.FOREARMS -> 4
        MuscleGroup.CARDIO -> 3
        MuscleGroup.STRETCHING -> 2
    }

    /* ------------------------------------------------------------------ */
    /* Filters & parameters                                                */
    /* ------------------------------------------------------------------ */

    private fun allowedEquipment(profile: ProfileEntity): Set<Equipment> {
        val chosen = if (profile.equipment.isEmpty()) {
            when (profile.location) {
                WorkoutLocation.GYM -> setOf(
                    Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
                    Equipment.CABLE, Equipment.KETTLEBELL, Equipment.BODYWEIGHT
                )
                WorkoutLocation.HOME -> setOf(Equipment.DUMBBELL, Equipment.BODYWEIGHT, Equipment.RESISTANCE_BAND)
                WorkoutLocation.BOTH -> setOf(
                    Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
                    Equipment.CABLE, Equipment.KETTLEBELL, Equipment.BODYWEIGHT, Equipment.RESISTANCE_BAND
                )
            }
        } else {
            profile.equipment.toSet()
        }
        return chosen + Equipment.BODYWEIGHT + Equipment.NONE
    }

    private fun isEquipmentAllowed(
        exercise: ExerciseEntity,
        profile: ProfileEntity,
        equipment: Set<Equipment>
    ): Boolean {
        if (exercise.equipment in equipment) return true
        // A gym user with at least one free-weight tool can use machines,
        // but a pure home plan never silently requires a machine.
        return profile.location == WorkoutLocation.GYM && exercise.equipment == Equipment.MACHINE
    }

    private fun isDifficultyAllowed(exercise: ExerciseEntity, profile: ProfileEntity): Boolean {
        val max = when {
            profile.isMinor -> Difficulty.INTERMEDIATE
            profile.ageRange in setOf(AgeRange.AGE_56_65, AgeRange.OVER_65) -> Difficulty.INTERMEDIATE
            profile.hasLimitations -> Difficulty.INTERMEDIATE
            profile.experience == ExperienceLevel.BEGINNER -> Difficulty.INTERMEDIATE
            else -> Difficulty.ADVANCED
        }
        return exercise.difficulty.ordinal <= max.ordinal
    }

    private fun difficultyDistance(difficulty: Difficulty, experience: ExperienceLevel): Int {
        val target = when (experience) {
            ExperienceLevel.BEGINNER -> Difficulty.BEGINNER
            ExperienceLevel.INTERMEDIATE -> Difficulty.INTERMEDIATE
            ExperienceLevel.ADVANCED -> Difficulty.ADVANCED
        }
        return kotlin.math.abs(difficulty.ordinal - target.ordinal)
    }

    fun exerciseSlots(minutes: Int): Int = when {
        minutes <= 20 -> 3
        minutes <= 30 -> 4
        minutes <= 45 -> 5
        minutes <= 60 -> 6
        minutes <= 75 -> 7
        else -> 8
    }

    fun repRange(profile: ProfileEntity): String {
        val goal = profile.goals.firstOrNull() ?: Goal.HEALTHY_HABITS
        return when {
            profile.isMinor -> "10-15"
            goal == Goal.BUILD_MUSCLE -> "8-12"
            goal == Goal.IMPROVE_ENDURANCE -> "12-20"
            goal == Goal.IMPROVE_CARDIO -> "12-15"
            goal == Goal.WEIGHT_MANAGEMENT -> "10-15"
            goal == Goal.IMPROVE_FLEXIBILITY -> "10-12"
            else -> "10-15"
        }
    }

    fun restFor(profile: ProfileEntity): Int {
        val goal = profile.goals.firstOrNull() ?: Goal.HEALTHY_HABITS
        return when {
            profile.experience == ExperienceLevel.ADVANCED && goal == Goal.BUILD_MUSCLE -> 120
            goal == Goal.IMPROVE_ENDURANCE || goal == Goal.IMPROVE_CARDIO -> 60
            profile.ageRange in setOf(AgeRange.AGE_56_65, AgeRange.OVER_65) -> 120
            else -> 90
        }
    }

    private fun recoveryMuscles(workouts: List<WorkoutEntity>, now: Long): Set<MuscleGroup> {
        val cutoff = now - 48 * 60 * 60 * 1000L
        return workouts.filter { it.endTime >= cutoff }.flatMap { it.muscles }.distinct().toSet()
    }

    /** Moves recently trained sessions later in the week. */
    private fun rotateForRecovery(plans: List<DayPlan>, recent: Set<MuscleGroup>): List<DayPlan> {
        if (recent.isEmpty()) return plans
        val (loaded, fresh) = plans.partition { plan -> plan.groups.count { it in recent } >= 2 }
        return (fresh + loaded).ifEmpty { plans }
    }

    private fun chooseWeekdays(profile: ProfileEntity, sessionCount: Int): List<Int> {
        val days = profile.workoutDays.distinct().sorted()
        if (days.size >= sessionCount) return days.take(sessionCount)
        val defaults = when (sessionCount) {
            1 -> listOf(3)
            2 -> listOf(2, 5)
            3 -> listOf(1, 3, 5)
            4 -> listOf(1, 2, 4, 5)
            5 -> listOf(1, 2, 3, 4, 5)
            else -> listOf(1, 2, 3, 4, 5, 6)
        }
        return days + defaults.filter { it !in days }.take(sessionCount - days.size)
    }

    private fun description(profile: ProfileEntity, split: SplitType, dayCount: Int): String {
        val goal = profile.goals.firstOrNull() ?: Goal.HEALTHY_HABITS
        val equipment = profile.equipment.joinToString(", ") { it.en }.ifBlank { "Vücut Ağırlığı / Bodyweight" }
        val safety = if (profile.isMinor) {
            " Bu plan 18 yaş altı için kilo kaybı hedeflemez; güvenli teknik, düzenli uyku ve yeterli beslenme vurgulanır."
        } else {
            ""
        }
        return "Hedef / Goal: ${goal.en} • ${dayCount} gün/hafta • Ekipman / Equipment: $equipment. " +
            "Seviyenize, sürenize ve ekipmanınıza göre oluşturuldu; ağrı olursa durun ve bir uzmana danışın.$safety"
    }
}
