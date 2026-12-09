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
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.ProgramDay
import com.gymflow.app.data.database.entity.ProgramExercise
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ProgramDetailScreen(
    programId: Long,
    viewModel: ProgramDetailViewModel = hiltViewModel()
) {
    val program by viewModel.program.collectAsStateWithLifecycle()
    val days by viewModel.days.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(programId) {
        viewModel.loadProgram(programId)
    }

    if (isLoading || program == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text(program.name) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* Navigate back */ }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(onClick = { /* Edit program */ }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Düzenle")
                    }
                    androidx.compose.material3.IconButton(onClick = { /* Delete program */ }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Sil", tint = GymFlowTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            // Program info header
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = program.description, fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoItem(label = "Tür", value = program.type.displayNameTr)
                        InfoItem(label = "Sistem", value = program.split.displayNameTr)
                        InfoItem(label = "Haftalık", value = "${program.daysPerWeek} gün")
                    }
                }
            }

            // Days list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(days) { day ->
                    ProgramDayCard(day = day)
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontals
    ) {
        Text(text = label, fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = GymFlowTheme.colorScheme.onSurface)
    }
}

@Composable
fun ProgramDayCard(day: ProgramDay) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = day.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (day.isRestDay) GymFlowTheme.colorScheme.onSurfaceVariant else GymFlowTheme.colorScheme.onSurface
                )
                if (day.isRestDay) {
                    Text(text = "😴 Dinlenme", fontSize = 12.sp, color = GymFlowTheme.colorScheme.secondary)
                }
            }

            if (!day.isRestDay) {
                // Exercises would be loaded here
                Text(text = "Hareketler yükleniyor...", fontSize = 13.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

class ProgramDetailViewModel @Inject constructor(
    private val programRepository: com.gymflow.app.data.repository.ProgramRepository
) : androidx.lifecycle.ViewModel() {

    private val _program = androidx.lifecycle.mutableStateOf<com.gymflow.app.data.database.entity.Program?>(null)
    val program: androidx.lifecycle.StateFlow<com.gymflow.app.data.database.entity.Program?> = _program

    private val _days = androidx.lifecycle.mutableStateOf<List<ProgramDay>>(emptyList())
    val days: androidx.lifecycle.StateFlow<List<ProgramDay>> = _days

    private val _isLoading = androidx.lifecycle.mutableStateOf(true)
    val isLoading: androidx.lifecycle.StateFlow<Boolean> = _isLoading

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
}