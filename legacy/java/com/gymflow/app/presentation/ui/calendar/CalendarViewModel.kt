package com.gymflow.app.presentation.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.ProgramDay
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutStatus
import com.gymflow.app.data.repository.ProgramRepository
import com.gymflow.app.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val programRepository: ProgramRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate

    private val _workoutsForMonth = MutableStateFlow<Map<LocalDate, List<Workout>>>(emptyMap())
    val workoutsForMonth: StateFlow<Map<LocalDate, List<Workout>>> = _workoutsForMonth

    private val _programDays = MutableStateFlow<List<ProgramDay>>(emptyList())
    val programDays: StateFlow<List<ProgramDay>> = _programDays

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val month = _currentMonth.value
            val startOfMonth = month.atDay(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
            val endOfMonth = month.atEndOfMonth().atTime(23, 59, 59).atOffset(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()

            workoutRepository.getByDateRange(startOfMonth, endOfMonth).collect { workouts ->
                val grouped = workouts.groupBy { workout ->
                    LocalDate.ofEpochDay(workout.startTime / (1000 * 60 * 60 * 24))
                }
                _workoutsForMonth.value = grouped
            }

            programRepository.getActiveProgram().collect { program ->
                program?.let { p ->
                    programRepository.getDaysByProgramIdSync(p.id!!).also { days ->
                        _programDays.value = days
                    }
                }
            }

            _isLoading.value = false
        }
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
        loadData()
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
        loadData()
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun getWorkoutsForDate(date: LocalDate): List<Workout> {
        return _workoutsForMonth.value[date] ?: emptyList()
    }

    fun getProgramDayForDate(date: LocalDate): ProgramDay? {
        val dayOfWeek = date.dayOfWeek.value // 1-7 (Monday-Sunday)
        return _programDays.value.find { it.dayOfWeek == dayOfWeek }
    }

    fun getDayStatus(date: LocalDate): DayStatus {
        val workouts = getWorkoutsForDate(date)
        val completedWorkout = workouts.find { it.status == WorkoutStatus.COMPLETED }
        val programDay = getProgramDayForDate(date)

        return when {
            completedWorkout != null -> DayStatus.COMPLETED
            programDay != null && !programDay.isRestDay -> DayStatus.PLANNED
            programDay != null && programDay.isRestDay -> DayStatus.REST_DAY
            else -> DayStatus.EMPTY
        }
    }

    enum class DayStatus {
        COMPLETED,
        PLANNED,
        REST_DAY,
        EMPTY
    }

    fun getMonthName(): String {
        return _currentMonth.value.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + _currentMonth.value.year
    }

    fun getDaysInMonth(): List<LocalDate> {
        val month = _currentMonth.value
        val daysInMonth = month.lengthOfMonth()
        val firstDayOfWeek = month.atDay(1).dayOfWeek.value // 1-7

        val dates = mutableListOf<LocalDate?>()

        // Add empty days for first week
        repeat(firstDayOfWeek - 1) { dates.add(null) }

        // Add actual days
        (1..daysInMonth).forEach { day ->
            dates.add(month.atDay(day))
        }

        // Add empty days for last week
        while (dates.size % 7 != 0) {
            dates.add(null)
        }

        return dates.filterNotNull()
    }
}