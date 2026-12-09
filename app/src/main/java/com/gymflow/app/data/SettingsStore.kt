package com.gymflow.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore("gymflow_settings")

data class AppSettings(
    val language: AppLanguage = AppLanguage.TR,
    val theme: AppTheme = AppTheme.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val defaultRestSeconds: Int = 90,
    val autoStartRest: Boolean = true,
    val restVibration: Boolean = true,
    val restSound: Boolean = true,
    val hapticFeedback: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val showPrevious: Boolean = true,
    val restEndAt: Long = 0L,
    val restDuration: Int = 0,
    val exercisesSeeded: Boolean = false
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val language = stringPreferencesKey("language")
        val theme = stringPreferencesKey("theme")
        val unit = stringPreferencesKey("unit")
        val rest = intPreferencesKey("default_rest")
        val autoRest = booleanPreferencesKey("auto_rest")
        val vibration = booleanPreferencesKey("rest_vibration")
        val sound = booleanPreferencesKey("rest_sound")
        val haptics = booleanPreferencesKey("haptics")
        val notifications = booleanPreferencesKey("notifications")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val showPrevious = booleanPreferencesKey("show_previous")
        val restEndAt = longPreferencesKey("rest_end_at")
        val restDuration = intPreferencesKey("rest_duration")
        val seeded = booleanPreferencesKey("seeded")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { p ->
        AppSettings(
            language = p[Keys.language]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.TR,
            theme = p[Keys.theme]?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() } ?: AppTheme.SYSTEM,
            weightUnit = p[Keys.unit]?.let { runCatching { WeightUnit.valueOf(it) }.getOrNull() } ?: WeightUnit.KG,
            defaultRestSeconds = p[Keys.rest] ?: 90,
            autoStartRest = p[Keys.autoRest] ?: true,
            restVibration = p[Keys.vibration] ?: true,
            restSound = p[Keys.sound] ?: true,
            hapticFeedback = p[Keys.haptics] ?: true,
            notificationsEnabled = p[Keys.notifications] ?: true,
            reminderHour = p[Keys.reminderHour] ?: 19,
            reminderMinute = p[Keys.reminderMinute] ?: 0,
            showPrevious = p[Keys.showPrevious] ?: true,
            restEndAt = p[Keys.restEndAt] ?: 0L,
            restDuration = p[Keys.restDuration] ?: 0,
            exercisesSeeded = p[Keys.seeded] ?: false
        )
    }

    suspend fun setLanguage(value: AppLanguage) = edit { it[Keys.language] = value.name }
    suspend fun setTheme(value: AppTheme) = edit { it[Keys.theme] = value.name }
    suspend fun setWeightUnit(value: WeightUnit) = edit { it[Keys.unit] = value.name }
    suspend fun setDefaultRest(value: Int) = edit { it[Keys.rest] = value.coerceIn(15, 600) }
    suspend fun setAutoRest(value: Boolean) = edit { it[Keys.autoRest] = value }
    suspend fun setRestVibration(value: Boolean) = edit { it[Keys.vibration] = value }
    suspend fun setRestSound(value: Boolean) = edit { it[Keys.sound] = value }
    suspend fun setHaptics(value: Boolean) = edit { it[Keys.haptics] = value }
    suspend fun setNotifications(value: Boolean) = edit { it[Keys.notifications] = value }
    suspend fun setReminderTime(hour: Int, minute: Int) = edit {
        it[Keys.reminderHour] = hour.coerceIn(0, 23)
        it[Keys.reminderMinute] = minute.coerceIn(0, 59)
    }
    suspend fun setShowPrevious(value: Boolean) = edit { it[Keys.showPrevious] = value }
    suspend fun setRestTimer(endAt: Long, duration: Int) = edit {
        it[Keys.restEndAt] = endAt
        it[Keys.restDuration] = duration
    }
    suspend fun clearRestTimer() = edit {
        it[Keys.restEndAt] = 0L
        it[Keys.restDuration] = 0
    }
    suspend fun markSeeded() = edit { it[Keys.seeded] = true }

    suspend fun syncFromProfile(profile: ProfileEntity) {
        context.settingsDataStore.edit {
            it[Keys.language] = profile.language.name
            it[Keys.theme] = profile.theme.name
            it[Keys.unit] = profile.weightUnit.name
            it[Keys.notifications] = profile.notificationsEnabled
            it[Keys.reminderHour] = profile.reminderHour
            it[Keys.reminderMinute] = profile.reminderMinute
        }
    }

    suspend fun resetAll() {
        context.settingsDataStore.edit { it.clear() }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.settingsDataStore.edit(block)
    }
}
