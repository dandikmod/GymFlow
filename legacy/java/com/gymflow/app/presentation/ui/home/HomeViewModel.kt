package com.gymflow.app.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.UserProfile
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.repository.UserProfileRepository
import com.gymflow.app.data.repository.WorkoutRepository
import com.gymflow.app.domain.usecase.GetStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val workoutRepository: WorkoutRepository,
    private val getStatisticsUseCase: GetStatisticsUseCase
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _todayWorkout = MutableStateFlow<Workout?>(null)
    val todayWorkout: StateFlow<Workout?> = _todayWorkout

    private val _lastWorkout = MutableStateFlow<Workout?>(null)
    val lastWorkout: StateFlow<Workout?> = _lastWorkout

    private val _weeklyStats = MutableStateFlow<WeeklyStats>(WeeklyStats())
    val weeklyStats: StateFlow<WeeklyStats> = _weeklyStats

    private val _totalWorkouts = MutableStateFlow(0)
    val totalWorkouts: StateFlow<Int> = _totalWorkouts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _activeWorkout = MutableStateFlow<Workout?>(null)
    val activeWorkout: StateFlow<Workout?> = _activeWorkout

    data class WeeklyStats(
        val workoutsThisWeek: Int = 0,
        val durationThisWeek: Long = 0,
        val streak: Int = 0,
        val plannedWorkouts: Int = 0,
        val completedWorkouts: Int = 0
    )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true

            // Load user profile
            userProfileRepository.getProfile().collect { profile ->
                _userProfile.value = profile
            }.also { job ->
                // Load active workout
                workoutRepository.getActiveWorkout()?.let { workout ->
                    _activeWorkout.value = workout
                }

                // Load last workout
                workoutRepository.getRecent(1).firstOrNull()?.let { workout ->
                    _lastWorkout.value = workout
                }

                // Load statistics
                val statsResult = getStatisticsUseCase()
                when (statsResult) {
                    is GetStatisticsUseCase.StatisticsResult.Success -> {
                        _totalWorkouts.value = statsResult.statistics.totalWorkouts
                        _weeklyStats.value = WeeklyStats(
                            workoutsThisWeek = statsResult.statistics.weeklyCount,
                            durationThisWeek = statsResult.statistics.weeklyDuration,
                            streak = statsResult.statistics.streak
                        )
                    }
                    is GetStatisticsUseCase.StatisticsResult.Error -> {
                        // Handle error
                    }
                }

                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        loadData()
    }

    fun getGreeting(): String {
        val name = _userProfile.value?.name ?: "Sporcu"
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Günaydın"
            hour < 17 -> "İyi Günler"
            else -> "İyi Akşamlar"
        }
        return "$greeting, $name! 👋"
    }
}