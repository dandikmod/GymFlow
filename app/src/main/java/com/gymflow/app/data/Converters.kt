package com.gymflow.app.data

import androidx.room.TypeConverter

/** Simple, dependency-free converters. Lists are stored as pipe separated text. */
class Converters {

    @TypeConverter fun stringsToString(v: List<String>?): String = v?.joinToString("|") ?: ""
    @TypeConverter fun stringToStrings(v: String?): List<String> =
        v?.split("|")?.filter { it.isNotBlank() } ?: emptyList()

    @TypeConverter fun intsToString(v: List<Int>?): String = v?.joinToString("|") ?: ""
    @TypeConverter fun stringToInts(v: String?): List<Int> =
        v?.split("|")?.mapNotNull { it.toIntOrNull() } ?: emptyList()

    @TypeConverter fun musclesToString(v: List<MuscleGroup>?): String = v?.joinToString("|") { it.name } ?: ""
    @TypeConverter fun stringToMuscles(v: String?): List<MuscleGroup> =
        v?.split("|")?.filter { it.isNotBlank() }?.mapNotNull { runCatching { MuscleGroup.valueOf(it) }.getOrNull() } ?: emptyList()

    @TypeConverter fun goalsToString(v: List<Goal>?): String = v?.joinToString("|") { it.name } ?: ""
    @TypeConverter fun stringToGoals(v: String?): List<Goal> =
        v?.split("|")?.filter { it.isNotBlank() }?.mapNotNull { runCatching { Goal.valueOf(it) }.getOrNull() } ?: emptyList()

    @TypeConverter fun equipmentListToString(v: List<Equipment>?): String = v?.joinToString("|") { it.name } ?: ""
    @TypeConverter fun stringToEquipmentList(v: String?): List<Equipment> =
        v?.split("|")?.filter { it.isNotBlank() }?.mapNotNull { runCatching { Equipment.valueOf(it) }.getOrNull() } ?: emptyList()

    @TypeConverter fun muscleToString(v: MuscleGroup): String = v.name
    @TypeConverter fun stringToMuscle(v: String): MuscleGroup =
        runCatching { MuscleGroup.valueOf(v) }.getOrDefault(MuscleGroup.FULL_BODY)

    @TypeConverter fun equipmentToString(v: Equipment): String = v.name
    @TypeConverter fun stringToEquipment(v: String): Equipment =
        runCatching { Equipment.valueOf(v) }.getOrDefault(Equipment.NONE)

    @TypeConverter fun difficultyToString(v: Difficulty): String = v.name
    @TypeConverter fun stringToDifficulty(v: String): Difficulty =
        runCatching { Difficulty.valueOf(v) }.getOrDefault(Difficulty.BEGINNER)

    @TypeConverter fun ageToString(v: AgeRange): String = v.name
    @TypeConverter fun stringToAge(v: String): AgeRange =
        runCatching { AgeRange.valueOf(v) }.getOrDefault(AgeRange.AGE_18_25)

    @TypeConverter fun locationToString(v: WorkoutLocation): String = v.name
    @TypeConverter fun stringToLocation(v: String): WorkoutLocation =
        runCatching { WorkoutLocation.valueOf(v) }.getOrDefault(WorkoutLocation.GYM)

    @TypeConverter fun experienceToString(v: ExperienceLevel): String = v.name
    @TypeConverter fun stringToExperience(v: String): ExperienceLevel =
        runCatching { ExperienceLevel.valueOf(v) }.getOrDefault(ExperienceLevel.BEGINNER)

    @TypeConverter fun languageToString(v: AppLanguage): String = v.name
    @TypeConverter fun stringToLanguage(v: String): AppLanguage =
        runCatching { AppLanguage.valueOf(v) }.getOrDefault(AppLanguage.TR)

    @TypeConverter fun themeToString(v: AppTheme): String = v.name
    @TypeConverter fun stringToTheme(v: String): AppTheme =
        runCatching { AppTheme.valueOf(v) }.getOrDefault(AppTheme.SYSTEM)

    @TypeConverter fun unitToString(v: WeightUnit): String = v.name
    @TypeConverter fun stringToUnit(v: String): WeightUnit =
        runCatching { WeightUnit.valueOf(v) }.getOrDefault(WeightUnit.KG)

    @TypeConverter fun statusToString(v: WorkoutStatus): String = v.name
    @TypeConverter fun stringToStatus(v: String): WorkoutStatus =
        runCatching { WorkoutStatus.valueOf(v) }.getOrDefault(WorkoutStatus.IN_PROGRESS)

    @TypeConverter fun kindToString(v: ProgramKind): String = v.name
    @TypeConverter fun stringToKind(v: String): ProgramKind =
        runCatching { ProgramKind.valueOf(v) }.getOrDefault(ProgramKind.GENERATED)

    @TypeConverter fun splitToString(v: SplitType): String = v.name
    @TypeConverter fun stringToSplit(v: String): SplitType =
        runCatching { SplitType.valueOf(v) }.getOrDefault(SplitType.FULL_BODY)
}
