package com.gymflow.app.presentation.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.UserProfile
import com.gymflow.app.data.preferences.PreferencesRepository
import com.gymflow.app.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _theme = MutableStateFlow<UserProfile.Theme>(UserProfile.Theme.SYSTEM)
    val theme: StateFlow<UserProfile.Theme> = _theme

    private val _language = MutableStateFlow<UserProfile.Language>(UserProfile.Language.TURKISH)
    val language: StateFlow<UserProfile.Language> = _language

    private val _weightUnit = MutableStateFlow<UserProfile.WeightUnit>(UserProfile.WeightUnit.KG)
    val weightUnit: StateFlow<UserProfile.WeightUnit> = _weightUnit

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled

    private val _reminderTime = MutableStateFlow("19:00")
    val reminderTime: StateFlow<String> = _reminderTime

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            userProfileRepository.getProfile().collect { profile ->
                _userProfile.value = profile
                if (profile != null) {
                    _theme.value = profile.theme
                    _language.value = profile.language
                    _weightUnit.value = profile.weightUnit
                }
            }.also {
                preferencesRepository.notificationsEnabled.collect { _notificationsEnabled.value = it }
                preferencesRepository.reminderTime.collect { _reminderTime.value = it }
            }
            _isLoading.value = false
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            userProfileRepository.updateName(name)
            _userProfile.value = _userProfile.value?.copy(name = name)
        }
    }

    fun updateTheme(newTheme: UserProfile.Theme) {
        viewModelScope.launch {
            val profile = _userProfile.value ?: return@launch
            userProfileRepository.updatePreferences(profile.language, newTheme, profile.weightUnit)
            _theme.value = newTheme
            _userProfile.value = profile.copy(theme = newTheme)
        }
    }

    fun updateLanguage(newLanguage: UserProfile.Language) {
        viewModelScope.launch {
            val profile = _userProfile.value ?: return@launch
            userProfileRepository.updatePreferences(newLanguage, profile.theme, profile.weightUnit)
            _language.value = newLanguage
            _userProfile.value = profile.copy(language = newLanguage)
        }
    }

    fun updateWeightUnit(newUnit: UserProfile.WeightUnit) {
        viewModelScope.launch {
            val profile = _userProfile.value ?: return@launch
            userProfileRepository.updatePreferences(profile.language, profile.theme, newUnit)
            _weightUnit.value = newUnit
            _userProfile.value = profile.copy(weightUnit = newUnit)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
            _notificationsEnabled.value = enabled
        }
    }

    fun updateReminderTime(time: String) {
        viewModelScope.launch {
            preferencesRepository.setReminderTime(time)
            _reminderTime.value = time
        }
    }

    fun resetProfile() {
        viewModelScope.launch {
            userProfileRepository.resetProfile()
            loadProfile()
        }
    }

    fun exportData(): String {
        // Export as JSON
        return "{}" // Placeholder
    }

    fun importData(json: String) {
        // Import from JSON
    }
}