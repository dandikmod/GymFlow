package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CalendarDay(
    val epoch: Long,
    val dayOfMonth: Int,
    val workouts: List<WorkoutEntity>,
    val isToday: Boolean
)

data class CalendarUiState(
    val title: String = "",
    val leadingBlanks: Int = 0,
    val days: List<CalendarDay> = emptyList(),
    val selectedDay: CalendarDay? = null,
    val selectedWorkouts: List<WorkoutEntity> = emptyList(),
    val unit: WeightUnit = WeightUnit.KG,
    val language: AppLanguage = AppLanguage.TR,
    val monthOffset: Int = 0
)

class CalendarViewModel(container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val monthOffset = MutableStateFlow(0)
    private val selectedEpoch = MutableStateFlow(dayStart(System.currentTimeMillis()))

    val state: StateFlow<CalendarUiState> = combine(
        repo.completedWorkouts,
        repo.settings,
        monthOffset,
        selectedEpoch
    ) { workouts, settings, offset, selected ->
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, offset)
        }
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val leading = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val today = dayStart(System.currentTimeMillis())
        val byDay = workouts.filter { it.endTime > 0 }.groupBy { dayStart(it.endTime) }

        val days = (0 until daysInMonth).map { index ->
            val day = Calendar.getInstance().apply {
                timeInMillis = calendar.timeInMillis
                add(Calendar.DAY_OF_MONTH, index)
            }
            val epoch = dayStart(day.timeInMillis)
            CalendarDay(
                epoch = epoch,
                dayOfMonth = index + 1,
                workouts = byDay[epoch].orEmpty(),
                isToday = epoch == today
            )
        }

        val selected = days.firstOrNull { it.epoch == selectedEpoch.value } ?: days.firstOrNull()

        CalendarUiState(
            title = SimpleDateFormat(
                "MMMM yyyy",
                if (settings.language == AppLanguage.EN) Locale.US else Locale("tr", "TR")
            ).format(Date(calendar.timeInMillis)),
            leadingBlanks = leading,
            days = days,
            selectedDay = selected,
            selectedWorkouts = selected?.workouts.orEmpty(),
            unit = settings.weightUnit,
            language = settings.language,
            monthOffset = offset
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun previousMonth() {
        monthOffset.value -= 1
    }

    fun nextMonth() {
        monthOffset.value += 1
    }

    fun today() {
        monthOffset.value = 0
        selectedEpoch.value = dayStart(System.currentTimeMillis())
    }

    fun select(epoch: Long) {
        selectedEpoch.value = dayStart(epoch)
    }
}
