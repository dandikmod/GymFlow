package com.gymflow.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single source of truth for the app. Everything is local and offline.
 */
class GymRepository(
    private val db: GymFlowDatabase,
    val settingsStore: SettingsStore
) {
    private val profileDao get() = db.profileDao()
    private val exerciseDao get() = db.exerciseDao()
    private val workoutDao get() = db.workoutDao()
    private val workoutExerciseDao get() = db.workoutExerciseDao()
    private val setDao get() = db.setDao()
    private val programDao get() = db.programDao()
    private val programDayDao get() = db.programDayDao()
    private val programExerciseDao get() = db.programExerciseDao()

    val settings = settingsStore.settings
    val profile: Flow<ProfileEntity?> = profileDao.observe()
    val exercises: Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    val favorites: Flow<List<ExerciseEntity>> = exerciseDao.observeFavorites()
    val programs: Flow<List<ProgramEntity>> = programDao.observeAll()
    val activeProgram: Flow<ProgramEntity?> = programDao.observeActive()
    val completedWorkouts: Flow<List<WorkoutEntity>> = workoutDao.observeCompleted()
    val activeWorkoutFlow: Flow<WorkoutEntity?> = workoutDao.observeInProgress()
    val allHistory: Flow<List<HistorySet>> = setDao.observeAllHistory()

    // ------------------------------------------------------------------ profile
    suspend fun profileOnce(): ProfileEntity? = profileDao.get()

    suspend fun saveProfile(profile: ProfileEntity) {
        profileDao.save(profile)
        settingsStore.syncFromProfile(profile)
    }

    suspend fun updateProfile(transform: (ProfileEntity) -> ProfileEntity) {
        val current = profileDao.get() ?: ProfileEntity()
        val updated = transform(current)
        profileDao.save(updated)
        settingsStore.syncFromProfile(updated)
    }

    // ---------------------------------------------------------------- exercises
    suspend fun allExercisesOnce(): List<ExerciseEntity> = exerciseDao.getAll()
    suspend fun exerciseOnce(id: String): ExerciseEntity? = exerciseDao.getById(id)
    fun exercise(id: String): Flow<ExerciseEntity?> = exerciseDao.observeById(id)
    suspend fun toggleFavorite(id: String, favorite: Boolean) = exerciseDao.setFavorite(id, favorite)
    suspend fun setPersonalNote(id: String, note: String) = exerciseDao.setPersonalNote(id, note)
    suspend fun saveCustomExercise(exercise: ExerciseEntity) = exerciseDao.upsert(exercise)
    suspend fun deleteCustomExercise(id: String) = exerciseDao.deleteCustom(id)
    fun exerciseHistory(id: String): Flow<List<HistorySet>> = setDao.observeExerciseHistory(id)

    // ----------------------------------------------------------------- programs
    fun program(id: Long): Flow<ProgramEntity?> = programDao.observe(id)
    suspend fun programOnce(id: Long): ProgramEntity? = programDao.get(id)
    fun programDays(programId: Long): Flow<List<ProgramDayEntity>> = programDayDao.observeByProgram(programId)
    suspend fun programDaysOnce(programId: Long): List<ProgramDayEntity> = programDayDao.getByProgram(programId)
    fun dayExercises(dayId: Long): Flow<List<ProgramExerciseEntity>> = programExerciseDao.observeByDay(dayId)
    suspend fun dayExercisesOnce(dayId: Long): List<ProgramExerciseEntity> = programExerciseDao.getByDay(dayId)
    fun templates(): Flow<List<ProgramEntity>> = programDao.observeTemplates()

    suspend fun activateProgram(id: Long) {
        programDao.deactivateAll()
        programDao.activate(id)
    }

    suspend fun deleteProgram(id: Long) {
        db.withTransaction {
            programDaysOnce(id).forEach { programExerciseDao.deleteByDay(it.id) }
            programDayDao.deleteByProgram(id)
            workoutDao.getAll().filter { it.programId == id }.forEach { workout ->
                workoutExerciseDao.getByWorkout(workout.id).forEach { setDao.deleteByExercise(it.id) }
                workoutExerciseDao.deleteByWorkout(workout.id)
                workoutDao.delete(workout.id)
            }
            programDao.delete(id)
        }
    }

    suspend fun duplicateProgram(id: Long, newName: String): Long = db.withTransaction {
        val source = programDao.get(id) ?: return@withTransaction 0L
        val newId = programDao.insert(
            source.copy(
                id = 0,
                name = newName,
                isActive = false,
                kind = if (source.kind == ProgramKind.TEMPLATE) ProgramKind.CUSTOM else source.kind,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        programDayDao.getByProgram(id).forEach { day ->
            val newDayId = programDayDao.insert(day.copy(id = 0, programId = newId))
            val items = programExerciseDao.getByDay(day.id).map { it.copy(id = 0, programDayId = newDayId) }
            programExerciseDao.insertAll(items)
        }
        newId
    }

    suspend fun saveGeneratedProgram(
        program: ProgramEntity,
        days: List<ProgramDayEntity>,
        exercisesByDay: List<List<ProgramExerciseEntity>>
    ): Long = db.withTransaction {
        programDao.deactivateAll()
        val programId = programDao.insert(program.copy(id = 0, isActive = true))
        days.forEachIndexed { index, day ->
            val dayId = programDayDao.insert(day.copy(id = 0, programId = programId, orderIndex = index))
            val items = exercisesByDay.getOrElse(index) { emptyList() }
                .mapIndexed { order, item -> item.copy(id = 0, programDayId = dayId, orderIndex = order) }
            programExerciseDao.insertAll(items)
        }
        programId
    }

    /**
     * Creates or replaces a program. Returns the program id.
     */
    suspend fun saveProgramDetails(
        programId: Long?,
        name: String,
        description: String,
        split: SplitType,
        days: List<ProgramDayEntity>,
        exercisesByDay: Map<Int, List<ProgramExerciseEntity>>
    ): Long = db.withTransaction {
        val existing = programId?.let { programDao.get(it) }
        val id = if (existing == null) {
            programDao.insert(
                ProgramEntity(
                    name = name,
                    description = description,
                    kind = ProgramKind.CUSTOM,
                    split = split,
                    daysPerWeek = days.size,
                    isActive = programDao.getActive() == null
                )
            )
        } else {
            programDao.update(
                existing.copy(
                    name = name,
                    description = description,
                    kind = if (existing.kind == ProgramKind.TEMPLATE) ProgramKind.CUSTOM else existing.kind,
                    split = if (existing.kind == ProgramKind.TEMPLATE) split else existing.split,
                    daysPerWeek = days.size,
                    updatedAt = System.currentTimeMillis()
                )
            )
            programDaysOnce(existing.id).forEach { programExerciseDao.deleteByDay(it.id) }
            programDayDao.deleteByProgram(existing.id)
            existing.id
        }
        days.forEachIndexed { index, day ->
            val dayId = programDayDao.insert(day.copy(id = 0, programId = id, orderIndex = index))
            val items = exercisesByDay[index].orEmpty()
                .mapIndexed { order, item -> item.copy(id = 0, programDayId = dayId, orderIndex = order) }
            programExerciseDao.insertAll(items)
        }
        id
    }

    // ---------------------------------------------------------------- workouts
    fun workout(id: Long): Flow<WorkoutEntity?> = workoutDao.observe(id)
    suspend fun workoutOnce(id: Long): WorkoutEntity? = workoutDao.get(id)
    fun workoutExercises(workoutId: Long): Flow<List<WorkoutExerciseEntity>> =
        workoutExerciseDao.observe(workoutId)
    suspend fun workoutExercisesOnce(workoutId: Long): List<WorkoutExerciseEntity> =
        workoutExerciseDao.getByWorkout(workoutId)
    fun sets(workoutExerciseId: Long): Flow<List<SetEntity>> = setDao.observe(workoutExerciseId)
    suspend fun setsOnce(workoutExerciseId: Long): List<SetEntity> = setDao.getByExercise(workoutExerciseId)
    suspend fun activeWorkout(): WorkoutEntity? = workoutDao.getInProgress()
    suspend fun recentCompleted(limit: Int): List<WorkoutEntity> = workoutDao.getRecentCompleted(limit)

    suspend fun createWorkoutFromDay(
        program: ProgramEntity,
        day: ProgramDayEntity,
        units: WeightUnit
    ): Long {
        workoutDao.getInProgress()?.let { return it.id }
        val planned = programExerciseDao.getByDay(day.id)
        if (planned.isEmpty()) return 0L
        return db.withTransaction {
            val id = workoutDao.insert(
                WorkoutEntity(
                    name = if (day.nameTr.isNotBlank()) day.nameTr else program.name,
                    programId = program.id,
                    programDayId = day.id,
                    totalSets = planned.sumOf { it.targetSets },
                    muscles = planned.map { it.muscle }.distinct(),
                    estimatedMinutes = (planned.sumOf { it.targetSets } * 3).coerceAtLeast(20)
                )
            )
            planned.forEachIndexed { index, item ->
                val weId = workoutExerciseDao.insert(
                    WorkoutExerciseEntity(
                        workoutId = id,
                        exerciseId = item.exerciseId,
                        nameTr = item.nameTr,
                        nameEn = item.nameEn,
                        muscle = item.muscle,
                        orderIndex = index,
                        targetSets = item.targetSets,
                        restSeconds = item.restSeconds,
                        targetReps = item.targetReps
                    )
                )
                setDao.insertAll((1..item.targetSets).map { n ->
                    SetEntity(workoutExerciseId = weId, setNumber = n, unit = units)
                })
            }
            id
        }
    }

    suspend fun createQuickWorkout(
        profile: ProfileEntity,
        allExercises: List<ExerciseEntity>,
        units: WeightUnit
    ): Long {
        workoutDao.getInProgress()?.let { return it.id }
        val allowed = profile.equipment.toSet() + Equipment.BODYWEIGHT + Equipment.NONE
        val pool = allExercises.filter {
            it.muscle !in setOf(MuscleGroup.STRETCHING, MuscleGroup.CARDIO) &&
                (it.equipment in allowed || profile.location != WorkoutLocation.HOME)
        }
        val picks = listOf(
            MuscleGroup.FULL_BODY, MuscleGroup.CHEST, MuscleGroup.BACK,
            MuscleGroup.QUADRICEPS, MuscleGroup.ABS
        ).mapNotNull { m -> pool.firstOrNull { it.muscle == m } }
            .ifEmpty { pool.take(5) }
            .distinctBy { it.id }
            .take(5)
        if (picks.isEmpty()) return 0L
        return db.withTransaction {
            val id = workoutDao.insert(
                WorkoutEntity(
                    name = "Hızlı Antrenman / Quick Workout",
                    totalSets = picks.size * 3,
                    muscles = picks.map { it.muscle }.distinct(),
                    estimatedMinutes = 30
                )
            )
            picks.forEachIndexed { index, ex ->
                val weId = workoutExerciseDao.insert(
                    WorkoutExerciseEntity(
                        workoutId = id,
                        exerciseId = ex.id,
                        nameTr = ex.nameTr,
                        nameEn = ex.nameEn,
                        muscle = ex.muscle,
                        orderIndex = index,
                        targetSets = 3,
                        restSeconds = 90,
                        targetReps = "8-12"
                    )
                )
                setDao.insertAll((1..3).map { n -> SetEntity(workoutExerciseId = weId, setNumber = n, unit = units) })
            }
            id
        }
    }

    suspend fun startExerciseWorkout(exercise: ExerciseEntity, units: WeightUnit): Long {
        workoutDao.getInProgress()?.let { return it.id }
        return db.withTransaction {
            val id = workoutDao.insert(
                WorkoutEntity(
                    name = exercise.nameTr,
                    totalSets = 3,
                    muscles = listOf(exercise.muscle),
                    estimatedMinutes = 20
                )
            )
            val weId = workoutExerciseDao.insert(
                WorkoutExerciseEntity(
                    workoutId = id,
                    exerciseId = exercise.id,
                    nameTr = exercise.nameTr,
                    nameEn = exercise.nameEn,
                    muscle = exercise.muscle,
                    orderIndex = 0,
                    targetSets = 3,
                    restSeconds = 90
                )
            )
            setDao.insertAll((1..3).map { n -> SetEntity(workoutExerciseId = weId, setNumber = n, unit = units) })
            id
        }
    }

    suspend fun updateSet(set: SetEntity) {
        setDao.update(set)
        workoutExerciseDao.getById(set.workoutExerciseId)?.let { recalculateWorkout(it) }
    }

    suspend fun addSet(workoutExerciseId: Long, units: WeightUnit) {
        val max = setDao.maxSetNumber(workoutExerciseId) ?: 0
        setDao.insert(SetEntity(workoutExerciseId = workoutExerciseId, setNumber = max + 1, unit = units))
        workoutExerciseDao.getById(workoutExerciseId)?.let { recalculateWorkout(it) }
    }

    suspend fun removeSet(workoutExerciseId: Long, setId: Long) {
        setDao.delete(setId)
        workoutExerciseDao.getById(workoutExerciseId)?.let { recalculateWorkout(it) }
    }

    suspend fun updateWorkoutExercise(item: WorkoutExerciseEntity) {
        workoutExerciseDao.update(item)
    }

    suspend fun addExerciseToWorkout(workoutId: Long, exercise: ExerciseEntity, units: WeightUnit) {
        val current = workoutExerciseDao.getByWorkout(workoutId)
        val order = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val weId = workoutExerciseDao.insert(
            WorkoutExerciseEntity(
                workoutId = workoutId,
                exerciseId = exercise.id,
                nameTr = exercise.nameTr,
                nameEn = exercise.nameEn,
                muscle = exercise.muscle,
                orderIndex = order,
                targetSets = 3,
                restSeconds = 90
            )
        )
        setDao.insertAll((1..3).map { n -> SetEntity(workoutExerciseId = weId, setNumber = n, unit = units) })
    }

    suspend fun replaceExercise(workoutExerciseId: Long, replacement: ExerciseEntity, units: WeightUnit) {
        val item = workoutExerciseDao.getById(workoutExerciseId) ?: return
        db.withTransaction {
            workoutExerciseDao.update(
                item.copy(
                    exerciseId = replacement.id,
                    nameTr = replacement.nameTr,
                    nameEn = replacement.nameEn,
                    muscle = replacement.muscle,
                    isCompleted = false,
                    stoppedForPain = false
                )
            )
            setDao.deleteByExercise(item.id)
            setDao.insertAll((1..item.targetSets).map { n ->
                SetEntity(workoutExerciseId = item.id, setNumber = n, unit = units)
            })
        }
    }

    suspend fun removeWorkoutExercise(item: WorkoutExerciseEntity) {
        db.withTransaction {
            setDao.deleteByExercise(item.id)
            workoutExerciseDao.delete(item.id)
            recalculateWorkout(item)
        }
    }

    suspend fun moveWorkoutExercise(workoutId: Long, itemId: Long, delta: Int) {
        val items = workoutExerciseDao.getByWorkout(workoutId).toMutableList()
        val index = items.indexOfFirst { it.id == itemId }
        if (index < 0) return
        val target = (index + delta).coerceIn(0, items.lastIndex)
        if (target == index) return
        val moved = items.removeAt(index)
        items.add(target, moved)
        items.forEachIndexed { i, item -> workoutExerciseDao.update(item.copy(orderIndex = i)) }
    }

    suspend fun completeWorkout(workout: WorkoutEntity, rating: Int, notes: String) {
        val exercises = workoutExerciseDao.getByWorkout(workout.id)
        val sets = exercises.flatMap { setDao.getByExercise(it.id) }
        val completed = sets.filter { it.isCompleted }
        val end = System.currentTimeMillis()
        workoutDao.update(
            workout.copy(
                endTime = end,
                durationSeconds = ((end - workout.startTime) / 1000).coerceAtLeast(1),
                status = WorkoutStatus.COMPLETED,
                totalSets = sets.size,
                completedSets = completed.size,
                totalVolume = completed.sumOf { it.unit.toKilograms(it.weight) * it.reps },
                muscles = exercises.map { it.muscle }.distinct(),
                rating = rating,
                notes = notes
            )
        )
        exercises.forEach { item ->
            val done = setDao.getByExercise(item.id).count { it.isCompleted }
            workoutExerciseDao.update(item.copy(isCompleted = done >= item.targetSets))
        }
        settingsStore.clearRestTimer()
    }

    suspend fun discardWorkout(workoutId: Long) {
        db.withTransaction {
            workoutExerciseDao.getByWorkout(workoutId).forEach { setDao.deleteByExercise(it.id) }
            workoutExerciseDao.deleteByWorkout(workoutId)
            workoutDao.delete(workoutId)
        }
        settingsStore.clearRestTimer()
    }

    private suspend fun recalculateWorkout(item: WorkoutExerciseEntity) {
        val sets = setDao.getByExercise(item.id)
        val done = sets.count { it.isCompleted }
        workoutExerciseDao.update(
            item.copy(
                isCompleted = done >= item.targetSets,
                targetSets = sets.size.coerceAtLeast(1)
            )
        )
        val workout = workoutDao.get(item.workoutId) ?: return
        val allExercises = workoutExerciseDao.getByWorkout(workout.id)
        val allSets = allExercises.flatMap { setDao.getByExercise(it.id) }
        workoutDao.update(
            workout.copy(
                totalSets = allSets.size,
                completedSets = allSets.count { it.isCompleted },
                totalVolume = allSets.filter { it.isCompleted }
                    .sumOf { it.unit.toKilograms(it.weight) * it.reps }
            )
        )
    }

    // -------------------------------------------------------------- statistics
    suspend fun completedWorkoutsOnce(): List<WorkoutEntity> = workoutDao.getAllCompleted()

    // ------------------------------------------------------------------ backup
    /**
     * Full local backup as a JSON document. No network is used.
     */
    suspend fun exportJson(): String {
        val root = JSONObject()
        root.put("app", "GymFlow")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        profileDao.get()?.let { root.put("profile", it.toJson()) }

        val customExercises = JSONArray()
        exerciseDao.getAll().filter { it.isCustom }.forEach { customExercises.put(it.toJson()) }
        root.put("customExercises", customExercises)

        val favorites = JSONArray()
        exerciseDao.getAll().filter { it.isFavorite }.forEach { favorites.put(it.id) }
        root.put("favorites", favorites)

        val programs = JSONArray()
        val allPrograms = programDao.getAll()
        allPrograms.forEach { program ->
            val p = program.toJson()
            val days = JSONArray()
            programDayDao.getByProgram(program.id).forEach { day ->
                val d = day.toJson()
                val items = JSONArray()
                programExerciseDao.getByDay(day.id).forEach { items.put(it.toJson()) }
                d.put("exercises", items)
                days.put(d)
            }
            p.put("days", days)
            programs.put(p)
        }
        root.put("programs", programs)

        val workouts = JSONArray()
        workoutDao.getAll().forEach { workout ->
            val w = workout.toJson()
            val exercises = JSONArray()
            workoutExerciseDao.getByWorkout(workout.id).forEach { item ->
                val e = item.toJson()
                val sets = JSONArray()
                setDao.getByExercise(item.id).forEach { sets.put(it.toJson()) }
                e.put("sets", sets)
                exercises.put(e)
            }
            w.put("exercises", exercises)
            workouts.put(w)
        }
        root.put("workouts", workouts)
        return root.toString(2)
    }

    /**
     * Workout history as CSV, suitable for spreadsheets.
     */
    suspend fun exportCsv(): String {
        val sb = StringBuilder()
        sb.append("workout,date,exercise,muscle,set,reps,weight,unit\n")
        val df = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
        workoutDao.getAll().filter { it.status == WorkoutStatus.COMPLETED }.forEach { workout ->
            val date = df.format(java.util.Date(workout.endTime))
            workoutExerciseDao.getByWorkout(workout.id).forEach { item ->
                setDao.getByExercise(item.id).filter { it.isCompleted }.forEach { set ->
                    sb.append(csv(workout.name)).append(',')
                        .append(csv(date)).append(',')
                        .append(csv(item.nameEn)).append(',')
                        .append(csv(item.muscle.name)).append(',')
                        .append(set.setNumber).append(',')
                        .append(set.reps).append(',')
                        .append(set.weight).append(',')
                        .append(set.unit.symbol).append('\n')
                }
            }
        }
        return sb.toString()
    }

    /**
     * Restores a backup produced by [exportJson]. Existing data is replaced.
     */
    suspend fun importJson(text: String): ImportResult {
        val root = runCatching { JSONObject(text) }.getOrElse {
            return ImportResult(false, 0, "Dosya okunamadı / Could not read the file")
        }
        if (!root.has("app") || root.optString("app") != "GymFlow") {
            return ImportResult(false, 0, "GymFlow yedeği değil / Not a GymFlow backup")
        }
        return runCatching {
            var count = 0
            db.withTransaction {
                clearStructuredData()
                profileDao.clear()
                root.optJSONObject("profile")?.let { profileDao.save(it.toProfile()) }

                val custom = root.optJSONArray("customExercises")
                if (custom != null) {
                    val items = (0 until custom.length()).mapNotNull {
                        runCatching { custom.getJSONObject(it).toExercise() }.getOrNull()
                    }
                    exerciseDao.upsertAll(items)
                    count += items.size
                }
                root.optJSONArray("favorites")?.let { favs ->
                    for (i in 0 until favs.length()) {
                        exerciseDao.setFavorite(favs.getString(i), true)
                    }
                }

                workoutDao.clear()
                choosePrograms(root)
                root.optJSONArray("workouts")?.let { workouts ->
                    for (i in 0 until workouts.length()) {
                        val w = workouts.getJSONObject(i)
                        val workoutId = workoutDao.insert(w.toWorkout())
                        val exercises = w.optJSONArray("exercises") ?: JSONArray()
                        for (j in 0 until exercises.length()) {
                            val e = exercises.getJSONObject(j)
                            val itemId = workoutExerciseDao.insert(e.toWorkoutExercise(workoutId))
                            val sets = e.optJSONArray("sets") ?: JSONArray()
                            for (k in 0 until sets.length()) {
                                setDao.insert(sets.getJSONObject(k).toSet(itemId))
                            }
                        }
                        count++
                    }
                }
            }
            settingsStore.syncFromProfile(profileDao.get() ?: ProfileEntity())
            ImportResult(true, count, null)
        }.getOrElse { ImportResult(false, 0, it.message ?: "Import failed") }
    }

    private suspend fun choosePrograms(root: JSONObject) {
        val programs = root.optJSONArray("programs") ?: return
        for (i in 0 until programs.length()) {
            val p = programs.getJSONObject(i)
            val programId = programDao.insert(p.toProgram())
            val days = p.optJSONArray("days") ?: JSONArray()
            for (j in 0 until days.length()) {
                val d = days.getJSONObject(j)
                val dayId = programDayDao.insert(d.toProgramDay(programId))
                val exercises = d.optJSONArray("exercises") ?: JSONArray()
                for (k in 0 until exercises.length()) {
                    programExerciseDao.insert(exercises.getJSONObject(k).toProgramExercise(dayId))
                }
            }
        }
    }

    suspend fun clearEverything() {
        db.withTransaction {
            clearStructuredData()
            profileDao.clear()
        }
        settingsStore.resetAll()
    }

    private suspend fun clearStructuredData() {
        workoutDao.getAll().forEach { workout ->
            workoutExerciseDao.getByWorkout(workout.id).forEach { item ->
                setDao.deleteByExercise(item.id)
            }
            workoutExerciseDao.deleteByWorkout(workout.id)
        }
        workoutDao.clear()
        programDao.getAll().forEach { program ->
            programDaysOnce(program.id).forEach { day -> programExerciseDao.deleteByDay(day.id) }
            programDayDao.deleteByProgram(program.id)
        }
        programDao.clear()
    }

    private fun csv(value: String): String =
        if (value.contains(',') || value.contains('"')) "\"" + value.replace("\"", "\"\"") + "\"" else value
}

data class ImportResult(val success: Boolean, val itemCount: Int, val error: String?)

/* ---------------------------------------------------------------------- */
/* JSON helpers                                                           */
/* ---------------------------------------------------------------------- */

private fun ProfileEntity.toJson() = JSONObject().apply {
    put("name", name)
    put("ageRange", ageRange.name)
    put("location", location.name)
    put("experience", experience.name)
    put("goals", JSONArray(goals.map { it.name }))
    put("weeklyFrequency", weeklyFrequency)
    put("workoutDays", JSONArray(workoutDays))
    put("sessionMinutes", sessionMinutes)
    put("equipment", JSONArray(equipment.map { it.name }))
    put("preferredExerciseIds", JSONArray(preferredExerciseIds))
    put("dislikedExerciseIds", JSONArray(dislikedExerciseIds))
    put("hasLimitations", hasLimitations)
    put("limitations", limitations)
    put("language", language.name)
    put("theme", theme.name)
    put("weightUnit", weightUnit.name)
    put("notificationsEnabled", notificationsEnabled)
    put("reminderHour", reminderHour)
    put("reminderMinute", reminderMinute)
    put("onboardingDone", onboardingDone)
    put("createdAt", createdAt)
}

private fun JSONObject.toProfile() = ProfileEntity(
    name = optString("name"),
    ageRange = AgeRange.entries.firstOrNull { it.name == optString("ageRange") } ?: AgeRange.AGE_18_25,
    location = WorkoutLocation.entries.firstOrNull { it.name == optString("location") } ?: WorkoutLocation.GYM,
    experience = ExperienceLevel.entries.firstOrNull { it.name == optString("experience") } ?: ExperienceLevel.BEGINNER,
    goals = optJSONArray("goals")?.mapStrings { n -> Goal.entries.firstOrNull { it.name == n } } ?: emptyList(),
    weeklyFrequency = optInt("weeklyFrequency", 3),
    workoutDays = optJSONArray("workoutDays")?.mapInts() ?: emptyList(),
    sessionMinutes = optInt("sessionMinutes", 45),
    equipment = optJSONArray("equipment")?.mapStrings { n -> Equipment.entries.firstOrNull { it.name == n } } ?: emptyList(),
    preferredExerciseIds = optJSONArray("preferredExerciseIds")?.mapStrings { it } ?: emptyList(),
    dislikedExerciseIds = optJSONArray("dislikedExerciseIds")?.mapStrings { it } ?: emptyList(),
    hasLimitations = optBoolean("hasLimitations"),
    limitations = optString("limitations"),
    language = AppLanguage.entries.firstOrNull { it.name == optString("language") } ?: AppLanguage.TR,
    theme = AppTheme.entries.firstOrNull { it.name == optString("theme") } ?: AppTheme.SYSTEM,
    weightUnit = WeightUnit.entries.firstOrNull { it.name == optString("weightUnit") } ?: WeightUnit.KG,
    notificationsEnabled = optBoolean("notificationsEnabled", true),
    reminderHour = optInt("reminderHour", 19),
    reminderMinute = optInt("reminderMinute", 0),
    onboardingDone = optBoolean("onboardingDone", true),
    createdAt = optLong("createdAt", System.currentTimeMillis())
)

private fun ExerciseEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("nameTr", nameTr)
    put("nameEn", nameEn)
    put("muscle", muscle.name)
    put("secondaryMuscles", JSONArray(secondaryMuscles.map { it.name }))
    put("equipment", equipment.name)
    put("difficulty", difficulty.name)
    put("descriptionTr", descriptionTr)
    put("descriptionEn", descriptionEn)
    put("instructionsTr", JSONArray(instructionsTr))
    put("instructionsEn", JSONArray(instructionsEn))
    put("breathingTr", breathingTr)
    put("breathingEn", breathingEn)
    put("mistakesTr", JSONArray(mistakesTr))
    put("mistakesEn", JSONArray(mistakesEn))
    put("safetyTr", JSONArray(safetyTr))
    put("safetyEn", JSONArray(safetyEn))
    put("startImage", startImage)
    put("endImage", endImage)
    put("alternativeIds", JSONArray(alternativeIds))
    put("isFavorite", isFavorite)
    put("isCustom", isCustom)
    put("personalNote", personalNote)
    put("customImageUri", customImageUri ?: "")
    put("createdAt", createdAt)
}

private fun JSONObject.toExercise() = ExerciseEntity(
    id = getString("id"),
    nameTr = optString("nameTr"),
    nameEn = optString("nameEn"),
    muscle = MuscleGroup.entries.firstOrNull { it.name == optString("muscle") } ?: MuscleGroup.FULL_BODY,
    secondaryMuscles = optJSONArray("secondaryMuscles")?.mapStrings { n -> MuscleGroup.entries.firstOrNull { it.name == n } } ?: emptyList(),
    equipment = Equipment.entries.firstOrNull { it.name == optString("equipment") } ?: Equipment.NONE,
    difficulty = Difficulty.entries.firstOrNull { it.name == optString("difficulty") } ?: Difficulty.BEGINNER,
    descriptionTr = optString("descriptionTr"),
    descriptionEn = optString("descriptionEn"),
    instructionsTr = optJSONArray("instructionsTr")?.mapStrings { it } ?: emptyList(),
    instructionsEn = optJSONArray("instructionsEn")?.mapStrings { it } ?: emptyList(),
    breathingTr = optString("breathingTr"),
    breathingEn = optString("breathingEn"),
    mistakesTr = optJSONArray("mistakesTr")?.mapStrings { it } ?: emptyList(),
    mistakesEn = optJSONArray("mistakesEn")?.mapStrings { it } ?: emptyList(),
    safetyTr = optJSONArray("safetyTr")?.mapStrings { it } ?: emptyList(),
    safetyEn = optJSONArray("safetyEn")?.mapStrings { it } ?: emptyList(),
    startImage = optString("startImage"),
    endImage = optString("endImage"),
    alternativeIds = optJSONArray("alternativeIds")?.mapStrings { it } ?: emptyList(),
    isFavorite = optBoolean("isFavorite"),
    isCustom = true,
    personalNote = optString("personalNote"),
    customImageUri = optString("customImageUri").takeIf { it.isNotBlank() },
    createdAt = optLong("createdAt", System.currentTimeMillis())
)

private fun WorkoutEntity.toJson() = JSONObject().apply {
    put("name", name)
    put("programId", programId ?: -1)
    put("programDayId", programDayId ?: -1)
    put("startTime", startTime)
    put("endTime", endTime)
    put("durationSeconds", durationSeconds)
    put("status", status.name)
    put("totalSets", totalSets)
    put("completedSets", completedSets)
    put("totalVolume", totalVolume)
    put("muscles", JSONArray(muscles.map { it.name }))
    put("notes", notes)
    put("rating", rating)
    put("estimatedMinutes", estimatedMinutes)
}

private fun JSONObject.toWorkout() = WorkoutEntity(
    name = optString("name"),
    programId = optLong("programId", -1).takeIf { it >= 0 },
    programDayId = optLong("programDayId", -1).takeIf { it >= 0 },
    startTime = optLong("startTime", System.currentTimeMillis()),
    endTime = optLong("endTime"),
    durationSeconds = optLong("durationSeconds"),
    status = WorkoutStatus.entries.firstOrNull { it.name == optString("status") } ?: WorkoutStatus.COMPLETED,
    totalSets = optInt("totalSets"),
    completedSets = optInt("completedSets"),
    totalVolume = optDouble("totalVolume"),
    muscles = optJSONArray("muscles")?.mapStrings { n -> MuscleGroup.entries.firstOrNull { it.name == n } } ?: emptyList(),
    notes = optString("notes"),
    rating = optInt("rating"),
    estimatedMinutes = optInt("estimatedMinutes", 45)
)

private fun WorkoutExerciseEntity.toJson() = JSONObject().apply {
    put("exerciseId", exerciseId)
    put("nameTr", nameTr)
    put("nameEn", nameEn)
    put("muscle", muscle.name)
    put("orderIndex", orderIndex)
    put("targetSets", targetSets)
    put("restSeconds", restSeconds)
    put("targetReps", targetReps)
    put("notes", notes)
    put("difficultyRating", difficultyRating)
    put("isCompleted", isCompleted)
    put("stoppedForPain", stoppedForPain)
}

private fun JSONObject.toWorkoutExercise(workoutId: Long) = WorkoutExerciseEntity(
    workoutId = workoutId,
    exerciseId = optString("exerciseId"),
    nameTr = optString("nameTr"),
    nameEn = optString("nameEn"),
    muscle = MuscleGroup.entries.firstOrNull { it.name == optString("muscle") } ?: MuscleGroup.FULL_BODY,
    orderIndex = optInt("orderIndex"),
    targetSets = optInt("targetSets", 3),
    restSeconds = optInt("restSeconds", 90),
    targetReps = optString("targetReps"),
    notes = optString("notes"),
    difficultyRating = optInt("difficultyRating"),
    isCompleted = optBoolean("isCompleted"),
    stoppedForPain = optBoolean("stoppedForPain")
)

private fun SetEntity.toJson() = JSONObject().apply {
    put("setNumber", setNumber)
    put("reps", reps)
    put("weight", weight)
    put("unit", unit.name)
    put("isCompleted", isCompleted)
    put("rpe", rpe)
    put("restSeconds", restSeconds)
    put("completedAt", completedAt)
}

private fun JSONObject.toSet(workoutExerciseId: Long) = SetEntity(
    workoutExerciseId = workoutExerciseId,
    setNumber = optInt("setNumber", 1),
    reps = optInt("reps"),
    weight = optDouble("weight"),
    unit = WeightUnit.entries.firstOrNull { it.name == optString("unit") } ?: WeightUnit.KG,
    isCompleted = optBoolean("isCompleted"),
    rpe = optDouble("rpe"),
    restSeconds = optInt("restSeconds"),
    completedAt = optLong("completedAt")
)

private fun ProgramEntity.toJson() = JSONObject().apply {
    put("name", name)
    put("description", description)
    put("kind", kind.name)
    put("split", split.name)
    put("daysPerWeek", daysPerWeek)
    put("isActive", isActive)
    put("createdAt", createdAt)
    put("updatedAt", updatedAt)
}

private fun JSONObject.toProgram() = ProgramEntity(
    name = optString("name"),
    description = optString("description"),
    kind = ProgramKind.entries.firstOrNull { it.name == optString("kind") } ?: ProgramKind.CUSTOM,
    split = SplitType.entries.firstOrNull { it.name == optString("split") } ?: SplitType.CUSTOM,
    daysPerWeek = optInt("daysPerWeek", 3),
    isActive = optBoolean("isActive"),
    createdAt = optLong("createdAt", System.currentTimeMillis()),
    updatedAt = optLong("updatedAt", System.currentTimeMillis())
)

private fun ProgramDayEntity.toJson() = JSONObject().apply {
    put("nameTr", nameTr)
    put("nameEn", nameEn)
    put("dayOfWeek", dayOfWeek)
    put("orderIndex", orderIndex)
    put("isRestDay", isRestDay)
}

private fun JSONObject.toProgramDay(programId: Long) = ProgramDayEntity(
    programId = programId,
    nameTr = optString("nameTr"),
    nameEn = optString("nameEn"),
    dayOfWeek = optInt("dayOfWeek", 1),
    orderIndex = optInt("orderIndex"),
    isRestDay = optBoolean("isRestDay")
)

private fun ProgramExerciseEntity.toJson() = JSONObject().apply {
    put("exerciseId", exerciseId)
    put("nameTr", nameTr)
    put("nameEn", nameEn)
    put("muscle", muscle.name)
    put("orderIndex", orderIndex)
    put("targetSets", targetSets)
    put("targetReps", targetReps)
    put("restSeconds", restSeconds)
    put("notes", notes)
}

private fun JSONObject.toProgramExercise(dayId: Long) = ProgramExerciseEntity(
    programDayId = dayId,
    exerciseId = optString("exerciseId"),
    nameTr = optString("nameTr"),
    nameEn = optString("nameEn"),
    muscle = MuscleGroup.entries.firstOrNull { it.name == optString("muscle") } ?: MuscleGroup.FULL_BODY,
    orderIndex = optInt("orderIndex"),
    targetSets = optInt("targetSets", 3),
    targetReps = optString("targetReps"),
    restSeconds = optInt("restSeconds", 90),
    notes = optString("notes")
)

private fun <T> JSONArray.mapStrings(transform: (String) -> T?): List<T> {
    val out = mutableListOf<T>()
    for (i in 0 until length()) {
        val value = optString(i)
        transform(value)?.let { out.add(it) }
    }
    return out
}

private fun JSONArray.mapInts(): List<Int> {
    val out = mutableListOf<Int>()
    for (i in 0 until length()) {
        out.add(optInt(i))
    }
    return out
}
