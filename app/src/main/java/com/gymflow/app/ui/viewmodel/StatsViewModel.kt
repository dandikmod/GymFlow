package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.HistorySet
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.ui.formatShortDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class WeeklyBar(
    val label: String,
    val volume: Double,
    val workouts: Int
)

data class PersonalRecord(
    val exerciseId: String,
    val nameTr: String,
    val nameEn: String,
    val muscle: MuscleGroup,
    val weight: Double,
    val reps: Int,
    val date: Long,
    val unit: WeightUnit
)

data class StatsUiState(
    val totalWorkouts: Int = 0,
    val totalSets: Int = 0,
    val totalVolume: Double = 0.0,
    val averageMinutes: Int = 0,
    val streak: Int = 0,
    val weekly: List<WeeklyBar> = emptyList(),
    val records: List<PersonalRecord> = emptyList(),
    val distribution: List<Pair<MuscleGroup, Int>> = emptyList(),
    val recent: List<WorkoutEntity> = emptyList(),
    val rangeWeeks: Int = 8,
    val unit: WeightUnit = WeightUnit.KG,
    val language: AppLanguage = AppLanguage.TR,
    val loading: Boolean = true
)

class StatsViewModel(container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val rangeWeeks = MutableStateFlow(8)

    val state: StateFlow<StatsUiState> = combine(
        repo.completedWorkouts,
        repo.allHistory,
        repo.settings,
        rangeWeeks
    ) { workouts, history, settings, range ->
        build(workouts, history, settings, range)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun setRange(weeks: Int) {
        rangeWeeks.value = weeks.coerceIn(4, 16)
    }

    private fun build(
        workouts: List<WorkoutEntity>,
        history: List<HistorySet>,
        settings: AppSettings,
        range: Int
    ): StatsUiState {
        val unit = settings.weightUnit
        val language = settings.language
        val now = System.currentTimeMillis()
        val currentWeekStart = startOfWeek(now)

        val weeks = mutableListOf<WeeklyBar>()
        for (offset in (range - 1) downTo 0) {
            val start = shiftWeeks(currentWeekStart, -offset)
            val end = shiftWeeks(start, 1)
            val sets = history.filter { it.completedAt >= start && it.completedAt < end }
            val volume = sets.sumOf { set ->
                val converted = if (unit == WeightUnit.LB) set.weight * 2.2046226218 else set.weight
                converted * set.reps
            }
            val count = workouts.count { it.endTime >= start && it.endTime < end }
            weeks.add(
                WeeklyBar(
                    label = formatShortDate(start, language),
                    volume = volume,
                    workouts = count
                )
            )
        }

        val records = history.filter { it.weight > 0 && it.reps > 0 }
            .groupBy { it.exerciseId }
            .mapNotNull { (exerciseId, sets) ->
                val best = sets.maxByOrNull { it.weight } ?: return@mapNotNull null
                PersonalRecord(
                    exerciseId = exerciseId,
                    nameTr = best.nameTr,
                    nameEn = best.nameEn,
                    muscle = best.muscle,
                    weight = if (unit == WeightUnit.LB) best.weight * 2.2046226218 else best.weight,
                    reps = best.reps,
                    date = best.completedAt,
                    unit = unit
                )
            }
            .sortedByDescending { it.weight }
            .take(8)

        val cutoff = now - 30L * 24 * 60 * 60 * 1000
        val distribution = history.filter { it.completedAt >= cutoff }
            .groupBy { it.muscle }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(6)

        val averageMinutes = if (workouts.isEmpty()) {
            0
        } else {
            (workouts.sumOf { it.durationSeconds } / 60 / workouts.size).toInt()
        }

        return StatsUiState(
            totalWorkouts = workouts.size,
            totalSets = workouts.sumOf { it.completedSets },
            totalVolume = workouts.sumOf { workout ->
                if (unit == WeightUnit.LB) workout.totalVolume * 2.2046226218 else workout.totalVolume
            },
            averageMinutes = averageMinutes,
            streak = computeStreak(workouts),
            weekly = weeks,
            records = records,
            distribution = distribution,
            recent = workouts.take(6),
            rangeWeeks = range,
            unit = unit,
            language = language,
            loading = false
        )
    }

    private fun shiftWeeks(weekStart: Long, delta: Int): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = weekStart
            add(Calendar.DAY_OF_YEAR, delta * 7)
        }
        return calendar.timeInMillis
    }
}
