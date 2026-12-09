package com.gymflow.app.data.repository

import com.gymflow.app.data.database.entity.UserProfile
import com.gymflow.app.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {

    fun getProfile(): Flow<UserProfile?>

    suspend fun getProfileSync(): UserProfile?

    suspend fun saveProfile(profile: UserProfile)

    suspend fun updateProfile(profile: UserProfile)

    suspend fun updateName(name: String)

    suspend fun updateGoals(goals: List<UserProfile.Goal>)

    suspend fun updateEquipment(equipment: List<UserProfile.Equipment>)

    suspend fun updateWorkoutDays(days: List<Int>)

    suspend fun updateWeeklyFrequency(frequency: Int)

    suspend fun updatePreferences(
        language: UserProfile.Language,
        theme: UserProfile.Theme,
        weightUnit: UserProfile.WeightUnit
    )

    suspend fun updateOnboardingStatus(completed: Boolean, step: Int)

    suspend fun resetProfile()
}