package com.gymflow.app.presentation.ui.program

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.Program
import com.gymflow.app.data.database.entity.ProgramDay
import com.gymflow.app.data.database.entity.ProgramExercise
import com.gymflow.app.data.database.entity.ProgramSplit
import com.gymflow.app.data.database.entity.ProgramType
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SectionHeader
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ProgramEditorScreen(
    programId: Long? = null,
    viewModel: ProgramEditorViewModel = hiltViewModel()
) {
    val program by viewModel.program.collectAsStateWithLifecycle()
    val days by viewModel.days.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val showAddDayDialog by viewModel.showAddDayDialog.collectAsStateWithLifecycle()
    val newDayName by viewModel.newDayName.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(programId) {
        if (programId != null) {
            viewModel.loadProgram(programId)
        } else {
            viewModel.createNewProgram()
        }
    }

    var programName by remember { mutableStateOf(program?.name ?: "") }
    var programDescription by remember { mutableStateOf(program?.description ?: "") }
    var selectedSplit by remember { mutableStateOf(program?.split ?: ProgramSplit.FULL_BODY) }
    var daysPerWeek by remember { mutableStateOf(program?.daysPerWeek ?: 3) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text(programId == null ? "Yeni Program" : "Programı Düzenle") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* Navigate back */ }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    Button(onClick = { viewModel.saveProgram(programName, programDescription, selectedSplit, daysPerWeek) }) {
                        Text(text = "Kaydet", fontWeight = FontWeight.Medium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Basic info
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedTextField(
                                value = programName,
                                onValueChange = { programName = it },
                                label = { Text("Program Adı") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = programDescription,
                                onValueChange = { programDescription = it },
                                label = { Text("Açıklama") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = false,
                                maxLines = 3
                            )

                            // Split selection
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "Program Sistemi:", fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(end = 8.dp))
                                ProgramSplit.values().forEach { split ->
                                    androidx.compose.material3.FilterChip(
                                        selected = selectedSplit == split,
                                        onClick = { selectedSplit = split },
                                        label = { Text(split.displayNameTr) }
                                    )
                                }
                            }

                            // Days per week
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "Haftalık Gün:", fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(end = 8.dp))
                                (2..6).forEach { day ->
                                    androidx.compose.material3.Chip(
                                        selected = daysPerWeek == day,
                                        onClick = { daysPerWeek = day },
                                        label = { Text("$day") }
                                    )
                                }
                            }
                        }
                    }

                    // Days
                    SectionHeader(
                        title = "Antrenman Günleri",
                        actionText = "Gün Ekle",
                        onAction = { viewModel.showAddDayDialog(true) }
                    ) {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(days) { day ->
                                EditorDayCard(
                                    day = day,
                                    onEdit = { /* Edit day */ },
                                    onDelete = { viewModel.deleteDay(day.id!!) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add day dialog
        if (showAddDayDialog) {
            AddDayDialog(
                onDismiss = { viewModel.showAddDayDialog(false) },
                onAdd = { name, dayOfWeek, isRest ->
                    viewModel.addDay(name, dayOfWeek, isRest)
                    viewModel.showAddDayDialog(false)
                },
                dayName = newDayName,
                onNameChange = { viewModel.newDayName.value = it }
            )
        }
    }
}

@Composable
fun EditorDayCard(
    day: ProgramDay,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = day.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Gün: ${dayOfWeekToString(day.dayOfWeek)} • Sıra: ${day.orderIndex + 1}", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                    if (day.isRestDay) {
                        Text(text = "😴 Dinlenme Günü", fontSize = 12.sp, color = GymFlowTheme.colorScheme.secondary)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Düzenle")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Sil", tint = GymFlowTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun AddDayDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Boolean) -> Unit,
    dayName: String,
    onNameChange: (String) -> Unit
) {
    var selectedDayOfWeek by remember { mutableStateOf(1) }
    var isRestDay by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(isRestDay ? "Dinlenme Günü Ekle" : "Antrenman Günü Ekle") },
        text = {
            Column(
                modifier = Modifier.padding(16.dp).width(280.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = dayName,
                    onValueChange = onNameChange,
                    label = { Text("Gün Adı") },
                    placeholder = { Text(isRestDay ? "Örn: Dinlenme" : "Örn: Üst Vücut") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (!isRestDay) {
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Gün:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        (1..7).forEach { day ->
                            androidx.compose.material3.Chip(
                                selected = selectedDayOfWeek == day,
                                onClick = { selectedDayOfWeek = day },
                                label = { Text(dayOfWeekToStringShort(day)) }
                            )
                        }
                    }
                }

                androidx.compose.material3.Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = isRestDay,
                        onCheckedChange = { isRestDay = it },
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = GymFlowTheme.colorScheme.primary
                        )
                    )
                    Text(text = "Dinlenme Günü", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(dayName, selectedDayOfWeek, isRestDay) }, enabled = dayName.isNotBlank()) {
                Text("Ekle")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

fun dayOfWeekToString(day: Int): String {
    return arrayOf("", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")[day]
}

fun dayOfWeekToStringShort(day: Int): String {
    return arrayOf("", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")[day]
}

class ProgramEditorViewModel @Inject constructor(
    private val programRepository: com.gymflow.app.data.repository.ProgramRepository
) : androidx.lifecycle.ViewModel() {

    private val _program = androidx.lifecycle.mutableStateOf<Program?>(null)
    val program: androidx.lifecycle.StateFlow<Program?> = _program

    private val _days = androidx.lifecycle.mutableStateOf<List<ProgramDay>>(emptyList())
    val days: androidx.lifecycle.StateFlow<List<ProgramDay>> = _days

    private val _isLoading = androidx.lifecycle.mutableStateOf(false)
    val isLoading: androidx.lifecycle.StateFlow<Boolean> = _isLoading

    val showAddDayDialog = androidx.lifecycle.mutableStateOf(false)
    val newDayName = androidx.lifecycle.mutableStateOf("")

    fun loadProgram(programId: Long) {
        androidx.lifecycle.viewModelScope.launch {
            _isLoading.value = true
            _program.value = programRepository.getByIdSync(programId)
            if (_program.value != null) {
                _days.value = programRepository.getDaysByProgramIdSync(programId)
            }
            _isLoading.value = false
        }
    }

    fun createNewProgram() {
        _program.value = Program(
            name = "",
            type = ProgramType.CUSTOM,
            split = ProgramSplit.FULL_BODY,
            daysPerWeek = 3
        )
        _days.value = emptyList()
    }

    fun saveProgram(name: String, description: String, split: ProgramSplit, daysPerWeek: Int) {
        val program = _program.value ?: return
        val updated = program.copy(
            name = name,
            description = description,
            split = split,
            daysPerWeek = daysPerWeek,
            updatedAt = System.currentTimeMillis()
        )
        programRepository.insert(updated)
    }

    fun addDay(name: String, dayOfWeek: Int, isRestDay: Boolean) {
        val program = _program.value ?: return
        val day = ProgramDay(
            programId = program.id!!,
            name = name,
            dayOfWeek = dayOfWeek,
            orderIndex = _days.value.size,
            isRestDay = isRestDay
        )
        programRepository.insertDay(day)
        _days.value = _days.value + day
    }

    fun deleteDay(dayId: Long) {
        programRepository.deleteDay(dayId)
        _days.value = _days.value.filter { it.id != dayId }
    }
}