package com.gymflow.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.rxjava3.RxDataStoreBuilder
import com.gymflow.app.data.database.entity.Language
import com.gymflow.app.data.database.entity.Theme
import com.gymflow.app.data.database.entity.WeightUnit
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepository @Inject constructor(
    private val context: Context
) {

    companion object {
        @Volatile
        private var INSTANCE: PreferencesRepository? = null

        fun initialize(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        INSTANCE = PreferencesRepository(context.applicationContext)
                    }
                }
            }
        }

        fun getInstance(context: Context): PreferencesRepository {
            if (INSTANCE == null) {
                initialize(context)
            }
            return INSTANCE!!
        }
    }

    private val Context.dataStore by preferencesDataStore("gymflow_preferences")

    private val dataStore = context.dataStore

    // Keys
    private val KEY_LANGUAGE = PreferencesKeys.stringKey("language")
    private val KEY_THEME = PreferencesKeys.stringKey("theme")
    private val KEY_WEIGHT_UNIT = PreferencesKeys.stringKey("weight_unit")
    private val KEY_NOTIFICATIONS_ENABLED = PreferencesKeys.booleanKey("notifications_enabled")
    private val KEY_REMINDER_TIME = PreferencesKeys.stringKey("reminder_time")
    private val KEY_ONBOARDING_COMPLETED = PreferencesKeys.booleanKey("onboarding_completed")
    private val KEY_ONBOARDING_STEP = PreferencesKeys.intKey("onboarding_step")
    private val KEY_USER_NAME = PreferencesKeys.stringKey("user_name")
    private val KEY_HAPTIC_FEEDBACK = PreferencesKeys.booleanKey("haptic_feedback")
    private val KEY_AUTO_START_TIMER = PreferencesKeys.booleanKey("auto_start_timer")
    private val KEY_SOUND_ENABLED = PreferencesKeys.booleanKey("sound_enabled")
    private val KEY_ANIMATIONS_ENABLED = PreferencesKeys.booleanKey("animations_enabled")
    private val KEY_REST_TIMER_VIBRATION = PreferencesKeys.booleanKey("rest_timer_vibration")
    private val KEY_REST_TIMER_SOUND = PreferencesKeys.booleanKey("rest_timer_sound")
    private val KEY_KEEP_SCREEN_ON = PreferencesKeys.booleanKey("keep_screen_on")
    private val KEY_DEFAULT_REST_TIME = PreferencesKeys.intKey("default_rest_time")
    private val KEY_SHOW_PREVIOUS_WEIGHT = PreferencesKeys.booleanKey("show_previous_weight")
    private val KEY_SHOW_PREVIOUS_REPS = PreferencesKeys.booleanKey("show_previous_reps")
    private val KEY_UNITS_SYSTEM = PreferencesKeys.stringKey("units_system") // metric/imperial

    // Language
    val language: Flowable<Language> = dataStore.data
        .map { prefs -> Language.valueOf(prefs[KEY_LANGUAGE] ?: Language.TURKISH.name) }

    suspend fun setLanguage(language: Language) {
        dataStore.edit { it[KEY_LANGUAGE] = language.name }
    }

    // Theme
    val theme: Flowable<Theme> = dataStore.data
        .map { prefs -> Theme.valueOf(prefs[KEY_THEME] ?: Theme.SYSTEM.name) }

    suspend fun setTheme(theme: Theme) {
        dataStore.edit { it[KEY_THEME] = theme.name }
    }

    // Weight Unit
    val weightUnit: Flowable<WeightUnit> = dataStore.data
        .map { prefs -> WeightUnit.valueOf(prefs[KEY_WEIGHT_UNIT] ?: WeightUnit.KG.name) }

    suspend fun setWeightUnit(unit: WeightUnit) {
        dataStore.edit { it[KEY_WEIGHT_UNIT] = unit.name }
    }

    // Notifications
    val notificationsEnabled: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_NOTIFICATIONS_ENABLED] ?: true }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_NOTIFICATIONS_ENABLED] = enabled }
    }

    // Reminder Time
    val reminderTime: Flowable<String> = dataStore.data
        .map { prefs -> prefs[KEY_REMINDER_TIME] ?: "19:00" }

    suspend fun setReminderTime(time: String) {
        dataStore.edit { it[KEY_REMINDER_TIME] = time }
    }

    // Onboarding
    val onboardingCompleted: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_ONBOARDING_COMPLETED] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }

    val onboardingStep: Flowable<Int> = dataStore.data
        .map { prefs -> prefs[KEY_ONBOARDING_STEP] ?: 0 }

    suspend fun setOnboardingStep(step: Int) {
        dataStore.edit { it[KEY_ONBOARDING_STEP] = step }
    }

    // User Name
    val userName: Flowable<String> = dataStore.data
        .map { prefs -> prefs[KEY_USER_NAME] ?: "" }

    suspend fun setUserName(name: String) {
        dataStore.edit { it[KEY_USER_NAME] = name }
    }

    // Haptic Feedback
    val hapticFeedback: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_HAPTIC_FEEDBACK] ?: true }

    suspend fun setHapticFeedback(enabled: Boolean) {
        dataStore.edit { it[KEY_HAPTIC_FEEDBACK] = enabled }
    }

    // Auto Start Timer
    val autoStartTimer: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_AUTO_START_TIMER] ?: true }

    suspend fun setAutoStartTimer(enabled: Boolean) {
        dataStore.edit { it[KEY_AUTO_START_TIMER] = enabled }
    }

    // Sound Enabled
    val soundEnabled: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_SOUND_ENABLED] ?: true }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_SOUND_ENABLED] = enabled }
    }

    // Animations Enabled
    val animationsEnabled: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_ANIMATIONS_ENABLED] ?: true }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ANIMATIONS_ENABLED] = enabled }
    }

    // Rest Timer Vibration
    val restTimerVibration: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_REST_TIMER_VIBRATION] ?: true }

    suspend fun setRestTimerVibration(enabled: Boolean) {
        dataStore.edit { it[KEY_REST_TIMER_VIBRATION] = enabled }
    }

    // Rest Timer Sound
    val restTimerSound: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_REST_TIMER_SOUND] ?: true }

    suspend fun setRestTimerSound(enabled: Boolean) {
        dataStore.edit { it[KEY_REST_TIMER_SOUND] = enabled }
    }

    // Keep Screen On
    val keepScreenOn: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_KEEP_SCREEN_ON] ?: true }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[KEY_KEEP_SCREEN_ON] = enabled }
    }

    // Default Rest Time
    val defaultRestTime: Flowable<Int> = dataStore.data
        .map { prefs -> prefs[KEY_DEFAULT_REST_TIME] ?: 90 }

    suspend fun setDefaultRestTime(seconds: Int) {
        dataStore.edit { it[KEY_DEFAULT_REST_TIME] = seconds }
    }

    // Show Previous Weight
    val showPreviousWeight: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_SHOW_PREVIOUS_WEIGHT] ?: true }

    suspend fun setShowPreviousWeight(enabled: Boolean) {
        dataStore.edit { it[KEY_SHOW_PREVIOUS_WEIGHT] = enabled }
    }

    // Show Previous Reps
    val showPreviousReps: Flowable<Boolean> = dataStore.data
        .map { prefs -> prefs[KEY_SHOW_PREVIOUS_REPS] ?: true }

    suspend fun setShowPreviousReps(enabled: Boolean) {
        dataStore.edit { it[KEY_SHOW_PREVIOUS_REPS] = enabled }
    }

    // Units System
    val unitsSystem: Flowable<String> = dataStore.data
        .map { prefs -> prefs[KEY_UNITS_SYSTEM] ?: "metric" }

    suspend fun setUnitsSystem(system: String) {
        dataStore.edit { it[KEY_UNITS_SYSTEM] = system }
    }

    // Clear all (for reset)
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}