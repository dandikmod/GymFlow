package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.FoodEntity
import com.gymflow.app.data.FoodCategory
import com.gymflow.app.data.MealType
import com.gymflow.app.data.NutritionGoals
import com.gymflow.app.data.NutritionLogEntity
import com.gymflow.app.data.macrosFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class NutritionUiState(
    val date: Long = nutritionDayStart(),
    val logs: List<NutritionLogEntity> = emptyList(),
    val foods: List<FoodEntity> = emptyList(),
    val goals: NutritionGoals = NutritionGoals(),
    val waterMl: Int = 0,
    val language: AppLanguage = AppLanguage.TR,
    val loading: Boolean = true
) {
    val kcal: Double get() = logs.sumOf { it.kcal }
    val protein: Double get() = logs.sumOf { it.protein }
    val carbs: Double get() = logs.sumOf { it.carbs }
    val fat: Double get() = logs.sumOf { it.fat }
    val fiber: Double get() = logs.sumOf { it.fiber }

    val caloriesRemaining: Int
        get() = (goals.calories - kcal).toInt()

    val isToday: Boolean get() = date == nutritionDayStart()

    fun logsFor(meal: MealType): List<NutritionLogEntity> = logs.filter { it.meal == meal }

    fun kcalFor(meal: MealType): Int = logs.filter { it.meal == meal }.sumOf { it.kcal }.toInt()

    val foodCategories: List<FoodCategory>
        get() = foods.map { it.category }.distinct().sortedBy { it.ordinal }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.nutritionRepository
    private val _date = MutableStateFlow(nutritionDayStart())
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val dayData = _date.flatMapLatest { date ->
        combine(repo.logs(date), repo.day(date)) { logs, day ->
            logs to (day?.waterMl ?: 0)
        }
    }

    val state: StateFlow<NutritionUiState> = combine(
        _date,
        dayData,
        repo.foods,
        container.repository.settings
    ) { date, (logs, water), foods, settings ->
        NutritionUiState(
            date = date,
            logs = logs,
            foods = foods,
            goals = NutritionGoals(
                calories = settings.calorieGoal,
                proteinGrams = settings.proteinGoal,
                carbsGrams = settings.carbsGoal,
                fatGrams = settings.fatGoal,
                waterMl = settings.waterGoalMl
            ),
            waterMl = water,
            language = settings.language,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutritionUiState())

    fun previousDay() {
        _date.update { shiftDay(it, -1) }
    }

    fun nextDay() {
        _date.update { if (it < nutritionDayStart()) shiftDay(it, 1) else it }
    }

    fun goToday() {
        _date.value = nutritionDayStart()
    }

    fun addFood(food: FoodEntity, meal: MealType, grams: Double) {
        val safeGrams = grams.coerceIn(1.0, 2_000.0)
        val macros = food.macrosFor(safeGrams)
        viewModelScope.launch {
            val date = state.value.date
            repo.addLog(
                NutritionLogEntity(
                    date = date,
                    meal = meal,
                    foodId = food.id,
                    nameTr = food.nameTr,
                    nameEn = food.nameEn,
                    grams = safeGrams,
                    kcal = macros.kcal,
                    protein = macros.protein,
                    carbs = macros.carbs,
                    fat = macros.fat,
                    fiber = macros.fiber
                )
            )
            _message.value = "Eklendi / Added"
        }
    }

    fun addCustomFood(
        name: String,
        caloriesPer100: Double,
        proteinPer100: Double,
        carbsPer100: Double,
        fatPer100: Double,
        meal: MealType,
        grams: Double
    ) {
        val cleanName = name.trim().take(60)
        if (cleanName.isBlank()) return
        val food = FoodEntity(
            id = "custom_${System.currentTimeMillis()}",
            nameTr = cleanName,
            nameEn = cleanName,
            category = FoodCategory.OTHER,
            kcalPer100 = caloriesPer100.coerceIn(0.0, 1_000.0),
            proteinPer100 = proteinPer100.coerceIn(0.0, 100.0),
            carbsPer100 = carbsPer100.coerceIn(0.0, 100.0),
            fatPer100 = fatPer100.coerceIn(0.0, 100.0),
            servingGrams = 100.0,
            isCustom = true
        )
        viewModelScope.launch {
            repo.addCustomFood(food)
            addFood(food, meal, grams)
        }
    }

    fun deleteLog(log: NutritionLogEntity) {
        viewModelScope.launch { repo.deleteLog(log) }
    }

    fun addWater(deltaMl: Int) {
        viewModelScope.launch {
            val current = state.value
            repo.setWater(current.date, current.waterMl + deltaMl)
        }
    }

    fun saveGoals(goals: NutritionGoals) {
        viewModelScope.launch {
            container.settingsStore.setNutritionGoals(goals)
            _message.value = "Hedefler güncellendi / Goals updated"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

internal fun nutritionDayStart(time: Long = System.currentTimeMillis()): Long =
    Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

internal fun shiftDay(dayStart: Long, delta: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = dayStart
        add(Calendar.DAY_OF_YEAR, delta)
    }.timeInMillis

internal fun weekdayOf(dayStart: Long): Int {
    val calendarDay = Calendar.getInstance().apply { timeInMillis = dayStart }
        .get(Calendar.DAY_OF_WEEK)
    return ((calendarDay + 5) % 7) + 1
}
