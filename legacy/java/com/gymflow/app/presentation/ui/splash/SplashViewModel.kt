package com.gymflow.app.presentation.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.preferences.PreferencesRepository
import com.gymflow.app.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _navigateToOnboarding = MutableStateFlow(false)
    val navigateToOnboarding: StateFlow<Boolean> = _navigateToOnboarding

    private val _navigateToMain = MutableStateFlow(false)
    val navigateToMain: StateFlow<Boolean> = _navigateToMain

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        checkOnboardingStatus()
    }

    private fun checkOnboardingStatus() {
        viewModelScope.launch {
            // Simulate loading
            delay(1500)

            val onboardingCompleted = preferencesRepository.onboardingCompleted.first()
            val profile = userProfileRepository.getProfileSync()

            if (onboardingCompleted && profile?.onboardingCompleted == true) {
                _navigateToMain.value = true
            } else {
                _navigateToOnboarding.value = true
            }
            _isLoading.value = false
        }
    }

    fun onNavigationConsumed() {
        _navigateToOnboarding.value = false
        _navigateToMain.value = false
    }
}