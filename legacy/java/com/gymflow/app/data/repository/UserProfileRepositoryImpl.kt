package com.gymflow.app.data.repository

import com.gymflow.app.data.database.dao.UserProfileDao
import com.gymflow.app.data.database.entity.UserProfile
import com.gymflow.app.data.preferences.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class UserProfileRepositoryImpl(
    private val userProfileDao: UserProfileDao,
    private val preferencesRepository: PreferencesRepository
) : UserProfileRepository {

    override fun getProfile(): Flow<UserProfile?> = userProfileDao.getProfile()

    override suspend fun getProfileSync(): UserProfile? = userProfileDao.getProfileSync()

    override suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.insert(profile.copy(updatedAt = System.currentTimeMillis()))
        syncPreferences(profile)
    }

    override suspend fun updateProfile(profile: UserProfile) {
        userProfileDao.update(profile.copy(updatedAt = System.currentTimeMillis()))
        syncPreferences(profile)
    }

    override suspend fun updateName(name: String) {
        userProfileDao.updateName(name)
        preferencesRepository.setUserName(name).await()
    }

    override suspend fun updateGoals(goals: List<UserProfile.Goal>) {
        val profile = getProfileSync() ?: return
        val updatedProfile = profile.copy(
            goals = goals,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.update(updatedProfile)
    }

    override suspend fun updateEquipment(equipment: List<UserProfile.Equipment>) {
        val profile = getProfileSync() ?: return
        val updatedProfile = profile.copy(
            availableEquipment = equipment,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.update(updatedProfile)
    }

    override suspend fun updateWorkoutDays(days: List<Int>) {
        val profile = getProfileSync() ?: return
        val updatedProfile = profile.copy(
            workoutDays = days,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.update(updatedProfile)
    }

    override suspend fun updateWeeklyFrequency(frequency: Int) {
        val profile = getProfileSync() ?: return
        val updatedProfile = profile.copy(
            weeklyFrequency = frequency,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.update(updatedProfile)
    }

    override suspend fun updatePreferences(
        language: UserProfile.Language,
        theme: UserProfile.Theme,
        weightUnit: UserProfile.WeightUnit
    ) {
        val profile = getProfileSync() ?: return
        val updatedProfile = profile.copy(
            language = language,
            theme = theme,
            weightUnit = weightUnit,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.update(updatedProfile)
        preferencesRepository.setLanguage(language).await()
        preferencesRepository.setTheme(theme).await()
        preferencesRepository.setWeightUnit(weightUnit).await()
    }

    override suspend fun updateOnboardingStatus(completed: Boolean, step: Int) {
        userProfileDao.updateOnboardingStatus(completed, step)
        preferencesRepository.setOnboardingCompleted(completed).await()
        preferencesRepository.setOnboardingStep(step).await()
    }

    override suspend fun resetProfile() {
        userProfileDao.delete()
        preferencesRepository.clearAll().await()
    }

    private fun syncPreferences(profile: UserProfile) {
        preferencesRepository.setUserName(profile.name).await()
        preferencesRepository.setLanguage(profile.language).await()
        preferencesRepository.setTheme(profile.theme).await()
        preferencesRepository.setWeightUnit(profile.weightUnit).await()
        preferencesRepository.setOnboardingCompleted(profile.onboardingCompleted).await()
        preferencesRepository.setOnboardingStep(profile.onboardingStep).await()
    }
}