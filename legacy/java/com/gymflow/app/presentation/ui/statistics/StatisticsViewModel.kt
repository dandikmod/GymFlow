package com.gymflow.app.presentation.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.repository.WorkoutRepository
import com.gymflow.app.domain.usecase.GetStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getStatisticsUseCase: GetStatisticsUseCase,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _statistics = MutableStateFlow<GetStatisticsUseCase.Statistics?>(null)
    val statistics: StateFlow<GetStatisticsUseCase.Statistics?> = _statistics

    private val _selectedExerciseHistory = MutableStateFlow<GetStatisticsUseCase.ExerciseHistory?>(null)
    val selectedExerciseHistory: StateFlow<GetStatisticsUseCase.ExerciseHistory?> = _selectedExerciseHistory

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _timeRange = MutableStateFlow(TimeRange.MONTHLY)
    val timeRange: StateFlow<TimeRange> = _timeRange

    enum class TimeRange(val displayName: String) {
        WEEKLY("Haftalık"),
        MONTHLY("Aylık"),
        YEARLY("Yıllık"),
        ALL_TIME("Tümü")
    }

    init {
        loadStatistics()
    }

    fun loadStatistics() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = getStatisticsUseCase()
            when (result) {
                is GetStatisticsUseCase.StatisticsResult.Success -> {
                    _statistics.value = result.statistics
                }
                is GetStatisticsUseCase.StatisticsResult.Error -> {
                    // Handle error
                }
            }
            _isLoading.value = false
        }
    }

    fun loadExerciseHistory(exerciseId: String) {
        viewModelScope.launch {
            val result = getStatisticsUseCase.getExerciseHistory(exerciseId, 50)
            when (result) {
                is GetStatisticsUseCase.ExerciseHistoryResult.Success -> {
                    _selectedExerciseHistory.value = result.history
                }
                is GetStatisticsUseCase.ExerciseHistoryResult.Error -> {
                    // Handle error
                }
            }
        }
    }

    fun setTimeRange(range: TimeRange) {
        _timeRange.value = range
    }

    // Computed properties for charts
    val weeklyWorkoutCounts: List<Int> get() = statistics.value?.let { stats ->
        // This would be computed from actual workout dates
        List(7) { 0 }
    } ?: List(7) { 0 }

    val monthlyWorkoutCounts: List<Int> get() = statistics.value?.let { stats ->
        List(12) { 0 }
    } ?: List(12) { 0 }

    val muscleGroupDistribution: List<Pair<MuscleGroup, Int>> get() = statistics.value?.muscleGroupDistribution.toList()?.sortedByDescending { it.second } ?: emptyList()

    val topExercises: List<String> get() = statistics.value?.topExercises ?: emptyList()

    val personalRecords: Map<String, Double> get() = statistics.value?.personalRecords ?: emptyMap()
}