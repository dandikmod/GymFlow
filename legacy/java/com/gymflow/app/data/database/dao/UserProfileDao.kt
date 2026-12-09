package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfile): Long

    @Update
    suspend fun update(profile: UserProfile): Int

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileSync(): UserProfile?

    @Query("UPDATE user_profile SET onboardingCompleted = :completed, onboardingStep = :step WHERE id = 1")
    suspend fun updateOnboardingStatus(completed: Boolean, step: Int): Int

    @Query("UPDATE user_profile SET name = :name WHERE id = 1")
    suspend fun updateName(name: String): Int

    @Query("UPDATE user_profile SET goals = :goals WHERE id = 1")
    suspend fun updateGoals(goals: String): Int

    @Query("UPDATE user_profile SET availableEquipment = :equipment WHERE id = 1")
    suspend fun updateEquipment(equipment: String): Int

    @Query("UPDATE user_profile SET workoutDays = :days WHERE id = 1")
    suspend fun updateWorkoutDays(days: String): Int

    @Query("UPDATE user_profile SET weeklyFrequency = :frequency WHERE id = 1")
    suspend fun updateWeeklyFrequency(frequency: Int): Int

    @Query("UPDATE user_profile SET language = :language, theme = :theme, weightUnit = :weightUnit WHERE id = 1")
    suspend fun updatePreferences(language: String, theme: String, weightUnit: String): Int

    @Query("DELETE FROM user_profile WHERE id = 1")
    suspend fun delete(): Int
}