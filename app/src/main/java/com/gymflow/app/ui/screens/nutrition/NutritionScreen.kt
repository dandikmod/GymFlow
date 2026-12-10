@file:OptIn(ExperimentalMaterial3Api::class)

package com.gymflow.app.ui.screens.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.FoodCategory
import com.gymflow.app.data.FoodEntity
import com.gymflow.app.data.MealType
import com.gymflow.app.data.NutritionGoals
import com.gymflow.app.data.NutritionLogEntity
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.ProgressRing
import com.gymflow.app.ui.components.ScreenTitle
import com.gymflow.app.ui.components.SearchField
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.ToastMessage
import com.gymflow.app.ui.dayLabel
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.theme.Gold
import com.gymflow.app.ui.viewmodel.NutritionUiState
import com.gymflow.app.ui.viewmodel.NutritionViewModel
import com.gymflow.app.ui.viewmodel.weekdayOf
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(viewModel: NutritionViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    var showPicker by remember { mutableStateOf(false) }
    var pickerMeal by remember { mutableStateOf(MealType.BREAKFAST) }
    var selectedFood by remember { mutableStateOf<FoodEntity?>(null) }
    var showGoals by remember { mutableStateOf(false) }
    var showCustomFood by remember { mutableStateOf(false) }

    ToastMessage(message) { viewModel.clearMessage() }

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            ScreenTitle(
                title = langText(language, "Beslenme", "Nutrition"),
                subtitle = langText(
                    language,
                    "Kalori, makro ve su takibi",
                    "Calories, macros and water"
                ),
                trailing = {
                    IconButton(onClick = { showGoals = true }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Goals")
                    }
                }
            )
        }
        item { DateNavigator(state, language, viewModel) }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(6.dp))
                CalorieCard(state, language)
                Spacer(Modifier.height(12.dp))
                WaterCard(state, language) { viewModel.addWater(it) }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        langText(language, "Ã–ÄŸÃ¼nler", "Meals"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${state.logs.size} ${langText(language, "kayÄ±t", "entries")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                MealType.entries.forEach { meal ->
                    MealCard(
                        meal = meal,
                        state = state,
                        language = language,
                        onAdd = {
                            pickerMeal = meal
                            showPicker = true
                        },
                        onDelete = viewModel::deleteLog
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    langText(
                        language,
                        "DeÄŸerler 100 g baÅŸÄ±na yaklaÅŸÄ±k referans deÄŸerlerdir; markaya ve piÅŸirme yÃ¶ntemine gÃ¶re deÄŸiÅŸebilir.",
                        "Values are approximate per 100 g and can vary by brand and cooking method."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showPicker) {
        FoodPickerSheet(
            meal = pickerMeal,
            foods = state.foods,
            categories = state.foodCategories,
            language = language,
            onDismiss = { showPicker = false },
            onPick = { food ->
                selectedFood = food
                showPicker = false
            },
            onCustom = {
                showPicker = false
                showCustomFood = true
            }
        )
    }

    selectedFood?.let { food ->
        FoodAmountDialog(
            food = food,
            meal = pickerMeal,
            language = language,
            onDismiss = { selectedFood = null },
            onConfirm = { grams ->
                viewModel.addFood(food, pickerMeal, grams)
                selectedFood = null
            }
        )
    }

    if (showCustomFood) {
        CustomFoodDialog(
            meal = pickerMeal,
            language = language,
            onDismiss = { showCustomFood = false },
            onConfirm = { name, kcal, protein, carbs, fat ->
                viewModel.addCustomFood(
                    name = name,
                    caloriesPer100 = kcal,
                    proteinPer100 = protein,
                    carbsPer100 = carbs,
                    fatPer100 = fat,
                    meal = pickerMeal,
                    grams = 100.0
                )
                showCustomFood = false
            }
        )
    }

    if (showGoals) {
        GoalsDialog(
            goals = state.goals,
            language = language,
            onDismiss = { showGoals = false },
            onConfirm = {
                viewModel.saveGoals(it)
                showGoals = false
            }
        )
    }
}

/* -------------------------------------------------------------------------- */
/* Header                                                                     */
/* -------------------------------------------------------------------------- */

@Composable
private fun DateNavigator(
    state: NutritionUiState,
    language: AppLanguage,
    viewModel: NutritionViewModel
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = viewModel::previousDay) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day")
        }
        Column(
            Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (state.isToday) {
                    langText(language, "BugÃ¼n", "Today")
                } else {
                    dayLabel(weekdayOf(state.date), language)
                },
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                formatDate(state.date, language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (state.isToday) {
            IconButton(onClick = viewModel::nextDay, enabled = false) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day")
            }
        } else {
            IconButton(onClick = viewModel::nextDay) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day")
            }
        }
        if (!state.isToday) {
            TextButton(onClick = viewModel::goToday) {
                Text(langText(language, "BugÃ¼n", "Today"))
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Summary                                                                    */
/* -------------------------------------------------------------------------- */

@Composable
private fun CalorieCard(state: NutritionUiState, language: AppLanguage) {
    val goal = state.goals.calories.coerceAtLeast(1)
    val percent = (state.kcal / goal).toFloat()
    val remaining = state.caloriesRemaining
    val over = remaining < 0

    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(
                progress = percent,
                modifier = Modifier.size(106.dp),
                strokeWidth = 10.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${state.kcal.roundToInt()}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (over) {
                            langText(
                                language,
                                "Hedefin ${-remaining} kcal Ã¼zerinde",
                                "${-remaining} kcal over goal"
                            )
                        } else {
                            langText(
                                language,
                                "$remaining kcal kaldÄ±",
                                "$remaining kcal left"
                            )
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (over) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    langText(
                        language,
                        "Hedef ${state.goals.calories} kcal",
                        "Goal ${state.goals.calories} kcal"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                MacroProgress(
                    label = langText(language, "Protein", "Protein"),
                    value = state.protein,
                    goal = state.goals.proteinGrams,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                MacroProgress(
                    label = langText(language, "Karbonhidrat", "Carbs"),
                    value = state.carbs,
                    goal = state.goals.carbsGrams,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(8.dp))
                MacroProgress(
                    label = langText(language, "YaÄŸ", "Fat"),
                    value = state.fat,
                    goal = state.goals.fatGrams,
                    color = Gold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(10.dp))
        Row {
            Text(
                "${langText(language, "Lif", "Fiber")} ${state.fiber.roundToInt()} g",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${langText(language, "Su", "Water")} ${oneDecimal(state.waterMl / 1000.0)} L",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MacroProgress(label: String, value: Double, goal: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            "${value.roundToInt()} / ${goal.coerceAtLeast(1)} g",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Spacer(Modifier.height(3.dp))
    LinearProgressIndicator(
        progress = { (value / goal.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f) },
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape),
        color = color,
        trackColor = color.copy(alpha = 0.16f)
    )
}

@Composable
private fun WaterCard(state: NutritionUiState, language: AppLanguage, onWater: (Int) -> Unit) {
    val goal = state.goals.waterMl.coerceAtLeast(1)
    val progress = (state.waterMl.toFloat() / goal).coerceIn(0f, 1f)
    SoftCard(
        Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.WaterDrop,
                    null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    langText(language, "Su", "Water"),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "${state.waterMl} / ${state.goals.waterMl} ml",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onWater(-250) }, enabled = state.waterMl > 0) {
                Icon(Icons.Rounded.Remove, contentDescription = "Remove water")
            }
            IconButton(onClick = { onWater(250) }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add water")
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        )
    }
}

/* -------------------------------------------------------------------------- */
/* Meals                                                                      */
/* -------------------------------------------------------------------------- */

@Composable
private fun MealCard(
    meal: MealType,
    state: NutritionUiState,
    language: AppLanguage,
    onAdd: () -> Unit,
    onDelete: (NutritionLogEntity) -> Unit
) {
    val logs = state.logsFor(meal)
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(meal.label(language), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (logs.isEmpty()) {
                        langText(language, "HenÃ¼z kayÄ±t yok", "No entries yet")
                    } else {
                        "${logs.size} ${langText(language, "besin", "foods")} Â· " +
                            "${state.kcalFor(meal)} kcal"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onAdd) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(langText(language, "Ekle", "Add"))
            }
        }
        if (logs.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            logs.forEachIndexed { index, log ->
                if (index > 0) {
                    HorizontalDivider(
                        Modifier.padding(vertical = 2.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (language == AppLanguage.EN) log.nameEn else log.nameTr,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${oneDecimal(log.grams)} g Â· ${log.kcal.roundToInt()} kcal Â· " +
                                "P ${log.protein.roundToInt()} Â· K ${log.carbs.roundToInt()} Â· " +
                                "Y ${log.fat.roundToInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onDelete(log) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Food picker                                                                */
/* -------------------------------------------------------------------------- */

@Composable
private fun FoodPickerSheet(
    meal: MealType,
    foods: List<FoodEntity>,
    categories: List<FoodCategory>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onPick: (FoodEntity) -> Unit,
    onCustom: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<FoodCategory?>(null) }
    val needle = query.trim().lowercase(Locale.getDefault())

    val filtered = foods.filter { food ->
        (category == null || food.category == category) &&
            (needle.isBlank() ||
                food.nameTr.lowercase(Locale.getDefault()).contains(needle) ||
                food.nameEn.lowercase(Locale.getDefault()).contains(needle))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        langText(language, "Besin ekle", "Add food"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        meal.label(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onCustom) {
                    Text(langText(language, "Ã–zel besin", "Custom food"))
                }
            }
            Spacer(Modifier.height(10.dp))
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = langText(language, "Besin araâ€¦", "Search foodsâ€¦")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                item {
                    SelectChip(
                        label = langText(language, "TÃ¼mÃ¼", "All"),
                        selected = category == null,
                        onClick = { category = null }
                    )
                }
                items(categories, key = { it.name }) { item ->
                    SelectChip(
                        label = item.label(language),
                        selected = category == item,
                        onClick = { category = if (category == item) null else item }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(410.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        langText(
                            language,
                            "EÅŸleÅŸen besin yok. Ã–zel besin ekleyebilirsin.",
                            "No matching food. You can add a custom food."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            }
            items(filtered, key = { it.id }) { food ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onPick(food) }
                        .padding(horizontal = 6.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Restaurant,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (language == AppLanguage.EN) food.nameEn else food.nameTr,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "100 g Â· ${food.kcalPer100.roundToInt()} kcal Â· " +
                                "P ${food.proteinPer100.roundToInt()} Â· " +
                                "K ${food.carbsPer100.roundToInt()} Â· " +
                                "Y ${food.fatPer100.roundToInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

/* -------------------------------------------------------------------------- */
/* Dialogs                                                                    */
/* -------------------------------------------------------------------------- */

@Composable
private fun FoodAmountDialog(
    food: FoodEntity,
    meal: MealType,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var gramsText by remember(food.id) { mutableStateOf(oneDecimal(food.servingGrams)) }
    val grams = gramsText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val kcal = food.kcalPer100 * grams / 100.0
    val protein = food.proteinPer100 * grams / 100.0
    val carbs = food.carbsPer100 * grams / 100.0
    val fat = food.fatPer100 * grams / 100.0

    val quickAmounts = listOf(50.0, 100.0, 150.0, 200.0, food.servingGrams)
        .distinct()
        .sorted()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (language == AppLanguage.EN) food.nameEn else food.nameTr) },
        text = {
            Column {
                Text(
                    "${meal.label(language)} Â· ${langText(language, "miktar", "amount")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { text ->
                        gramsText = text.filter { it.isDigit() || it == '.' || it == ',' }.take(6)
                    },
                    label = { Text(langText(language, "Gram", "Grams")) },
                    suffix = { Text("g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickAmounts) { amount ->
                        SelectChip(
                            label = "${oneDecimal(amount)} g",
                            selected = gramsText.replace(',', '.').toDoubleOrNull() == amount,
                            onClick = { gramsText = oneDecimal(amount) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "${kcal.roundToInt()} kcal Â· P ${protein.roundToInt()} Â· " +
                        "K ${carbs.roundToInt()} Â· Y ${fat.roundToInt()}",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(grams) },
                enabled = grams > 0
            ) {
                Text(langText(language, "Ekle", "Add"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "VazgeÃ§", "Cancel"))
            }
        }
    )
}

@Composable
private fun CustomFoodDialog(
    meal: MealType,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    fun value(text: String): Double = text.replace(',', '.').toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(langText(language, "Ã–zel besin", "Custom food")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    langText(
                        language,
                        "${meal.label(language)} Ã¶ÄŸÃ¼nÃ¼ne 100 g olarak eklenecek.",
                        "Will be added to ${meal.label(language)} as 100 g."
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text(langText(language, "Besin adÄ±", "Food name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                NumberDialogField(kcal, { kcal = it }, langText(language, "Kalori (100 g)", "Calories (100 g)"))
                NumberDialogField(protein, { protein = it }, langText(language, "Protein (g)", "Protein (g)"))
                NumberDialogField(carbs, { carbs = it }, langText(language, "Karbonhidrat (g)", "Carbs (g)"))
                NumberDialogField(fat, { fat = it }, langText(language, "YaÄŸ (g)", "Fat (g)"))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, value(kcal), value(protein), value(carbs), value(fat)) },
                enabled = name.isNotBlank()
            ) {
                Text(langText(language, "Kaydet ve Ekle", "Save & add"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "VazgeÃ§", "Cancel"))
            }
        }
    )
}

@Composable
private fun NumberDialogField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { text ->
            onValueChange(text.filter { it.isDigit() || it == '.' || it == ',' }.take(6))
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun GoalsDialog(
    goals: NutritionGoals,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (NutritionGoals) -> Unit
) {
    var kcal by remember(goals) { mutableStateOf(goals.calories.toString()) }
    var protein by remember(goals) { mutableStateOf(goals.proteinGrams.toString()) }
    var carbs by remember(goals) { mutableStateOf(goals.carbsGrams.toString()) }
    var fat by remember(goals) { mutableStateOf(goals.fatGrams.toString()) }
    var water by remember(goals) { mutableStateOf(goals.waterMl.toString()) }

    val presets = listOf(
        Triple(
            langText(language, "Dengeli", "Balanced"),
            langText(language, "Genel saÄŸlÄ±k", "General health"),
            NutritionGoals(2200, 140, 240, 73, 2500)
        ),
        Triple(
            langText(language, "Kas", "Muscle"),
            langText(language, "Daha yÃ¼ksek protein", "Higher protein"),
            NutritionGoals(2600, 170, 270, 80, 3000)
        ),
        Triple(
            langText(language, "YaÄŸ yakÄ±mÄ±", "Fat loss"),
            langText(language, "Daha dÃ¼ÅŸÃ¼k kalori", "Lower calories"),
            NutritionGoals(1900, 150, 170, 60, 2500)
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(langText(language, "Beslenme hedefleri", "Nutrition goals")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    langText(
                        language,
                        "HazÄ±r bir hedef seÃ§ veya deÄŸerleri kendin ayarla.",
                        "Pick a preset or set your own values."
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets, key = { it.first }) { preset ->
                        SelectChip(
                            label = preset.first,
                            selected = false,
                            onClick = {
                                kcal = preset.third.calories.toString()
                                protein = preset.third.proteinGrams.toString()
                                carbs = preset.third.carbsGrams.toString()
                                fat = preset.third.fatGrams.toString()
                                water = preset.third.waterMl.toString()
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                NumberDialogField(kcal, { kcal = it }, langText(language, "Kalori (kcal)", "Calories (kcal)"))
                NumberDialogField(protein, { protein = it }, langText(language, "Protein (g)", "Protein (g)"))
                NumberDialogField(carbs, { carbs = it }, langText(language, "Karbonhidrat (g)", "Carbs (g)"))
                NumberDialogField(fat, { fat = it }, langText(language, "YaÄŸ (g)", "Fat (g)"))
                NumberDialogField(water, { water = it }, langText(language, "Su (ml)", "Water (ml)"))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    NutritionGoals(
                        calories = kcal.toIntOrNull() ?: goals.calories,
                        proteinGrams = protein.toIntOrNull() ?: goals.proteinGrams,
                        carbsGrams = carbs.toIntOrNull() ?: goals.carbsGrams,
                        fatGrams = fat.toIntOrNull() ?: goals.fatGrams,
                        waterMl = water.toIntOrNull() ?: goals.waterMl
                    )
                )
            }) {
                Text(langText(language, "Kaydet", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "VazgeÃ§", "Cancel"))
            }
        }
    )
}

private fun oneDecimal(value: Double): String {
    val rounded = (value * 10).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded)
    }
}
