package com.gymflow.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.AppTheme
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutLocation
import com.gymflow.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: ProfileEntity? = null,
    val settings: AppSettings = AppSettings(),
    val saving: Boolean = false,
    val loading: Boolean = true
)

class ProfileViewModel(
    private val app: Application,
    private val container: AppContainer
) : ViewModel() {

    private val repo = container.repository
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    val state: StateFlow<ProfileUiState> = combine(repo.profile, repo.settings) { profile, settings ->
        ProfileUiState(profile = profile, settings = settings, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setName(value: String) = updateProfile { it.copy(name = value.take(40)) }

    fun setAgeRange(value: AgeRange) = updateProfile { profile ->
        profile.copy(
            ageRange = value,
            goals = if (value == AgeRange.UNDER_18) {
                profile.goals - com.gymflow.app.data.Goal.WEIGHT_MANAGEMENT
            } else {
                profile.goals
            }
        )
    }

    fun setExperience(value: ExperienceLevel) = updateProfile { it.copy(experience = value) }

    fun setLocation(value: WorkoutLocation) = updateProfile { it.copy(location = value) }

    fun setFrequency(value: Int) = updateProfile {
        it.copy(weeklyFrequency = value.coerceIn(2, 6))
    }

    fun setSessionMinutes(value: Int) = updateProfile {
        it.copy(sessionMinutes = value.coerceIn(15, 120))
    }

    fun setLanguage(value: AppLanguage) {
        viewModelScope.launch {
            repo.settingsStore.setLanguage(value)
            repo.updateProfile { it.copy(language = value) }
        }
    }

    fun setTheme(value: AppTheme) {
        viewModelScope.launch {
            repo.settingsStore.setTheme(value)
            repo.updateProfile { it.copy(theme = value) }
        }
    }

    fun setWeightUnit(value: WeightUnit) {
        viewModelScope.launch {
            repo.settingsStore.setWeightUnit(value)
            repo.updateProfile { it.copy(weightUnit = value) }
        }
    }

    fun setNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repo.settingsStore.setNotifications(enabled)
            repo.updateProfile { it.copy(notificationsEnabled = enabled) }
            val settings = state.value.settings
            ReminderScheduler.schedule(app, settings.reminderHour, settings.reminderMinute, enabled)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.settingsStore.setReminderTime(hour, minute)
            repo.updateProfile { it.copy(reminderHour = hour, reminderMinute = minute) }
            ReminderScheduler.schedule(app, hour, minute, state.value.settings.notificationsEnabled)
        }
    }

    fun setAutoRest(value: Boolean) = settingsOnly { repo.settingsStore.setAutoRest(value) }

    fun setRestVibration(value: Boolean) = settingsOnly { repo.settingsStore.setRestVibration(value) }

    fun setRestSound(value: Boolean) = settingsOnly { repo.settingsStore.setRestSound(value) }

    fun setHaptics(value: Boolean) = settingsOnly { repo.settingsStore.setHaptics(value) }

    fun setShowPrevious(value: Boolean) = settingsOnly { repo.settingsStore.setShowPrevious(value) }

    fun setDefaultRest(seconds: Int) = settingsOnly {
        repo.settingsStore.setDefaultRest(seconds)
    }

    private fun updateProfile(transform: (ProfileEntity) -> ProfileEntity) {
        viewModelScope.launch { repo.updateProfile(transform) }
    }

    private fun settingsOnly(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    suspend fun exportJson(): String = repo.exportJson()

    suspend fun exportCsv(): String = repo.exportCsv()

    suspend fun import(text: String): Boolean {
        val result = repo.importJson(text)
        _message.value = if (result.success) {
            "Yedek geri yüklendi (${result.itemCount} öğe) / Backup restored (${result.itemCount} items)"
        } else {
            result.error ?: "Geri yükleme başarısız / Import failed"
        }
        return result.success
    }

    fun clearAll() {
        viewModelScope.launch {
            repo.clearEverything()
            _message.value = "Tüm veriler silindi / All data deleted"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
