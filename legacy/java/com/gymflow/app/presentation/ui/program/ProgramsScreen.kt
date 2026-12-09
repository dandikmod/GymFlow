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
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SectionHeader
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ProgramsScreen(
    onNavigateToWorkout: (Long, Long) -> Unit,
    viewModel: ProgramsViewModel = hiltViewModel()
) {
    val programs by viewModel.programs.collectAsStateWithLifecycle()
    val activeProgram by viewModel.activeProgram.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newProgramName by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Programlarım") },
                actions = {
                    androidx.compose.material3.IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = "Yeni Program"
                        )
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
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Active program
                    activeProgram?.let { program ->
                        SectionHeader(title = "Aktif Program") {
                            ProgramCard(
                                program = program,
                                isActive = true,
                                onClick = { /* Navigate to program detail */ },
                                onStartWorkout = { onNavigateToWorkout(program.id!!, getFirstDayId(program)) }
                            )
                        }
                    }

                    // My programs
                    val myPrograms = programs.filter { it.type != com.gymflow.app.data.database.entity.ProgramType.TEMPLATE }
                    if (myPrograms.isNotEmpty()) {
                        SectionHeader(title = "Programlarım") {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(myPrograms.filter { it.id != activeProgram?.id }) { program ->
                                    ProgramCard(
                                        program = program,
                                        isActive = false,
                                        onClick = { /* Navigate to program detail */ },
                                        onStartWorkout = { onNavigateToWorkout(program.id!!, getFirstDayId(program)) },
                                        onSetActive = { viewModel.setActiveProgram(program.id!!) },
                                        onDelete = { viewModel.deleteProgram(program.id!!) }
                                    )
                                }
                            }
                        }
                    }

                    // Templates
                    if (templates.isNotEmpty()) {
                        SectionHeader(title = "Hazır Şablonlar") {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(templates) { template ->
                                    ProgramCard(
                                        program = template,
                                        isActive = false,
                                        onClick = { /* Navigate to program detail */ },
                                        onStartWorkout = { onNavigateToWorkout(template.id!!, getFirstDayId(template)) },
                                        isTemplate = true
                                    )
                                }
                            }
                        }
                    }

                    if (myPrograms.isEmpty() && activeProgram == null) {
                        EmptyProgramsState(onCreateClick = { showCreateDialog = true })
                    }
                }
            }
        }

        // Create program dialog
        if (showCreateDialog) {
            CreateProgramDialog(
                onDismiss = { showCreateDialog = false; newProgramName = "" },
                onCreate = { name ->
                    // Create program logic
                    showCreateDialog = false
                    newProgramName = ""
                },
                name = newProgramName,
                onNameChange = { newProgramName = it }
            )
        }
    }
}

@Composable
fun ProgramCard(
    program: Program,
    isActive: Boolean,
    onClick: () -> Unit,
    onStartWorkout: () -> Unit,
    onSetActive: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    isTemplate: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isActive) GymFlowTheme.colorScheme.primaryContainer else GymFlowTheme.colorScheme.surface
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Column {
                    Text(
                        text = program.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) GymFlowTheme.colorScheme.onPrimaryContainer else GymFlowTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${program.split.displayNameTr} • ${program.daysPerWeek} gün/hafta",
                        fontSize = 13.sp,
                        color = if (isActive) GymFlowTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) else GymFlowTheme.colorScheme.onSurfaceVariant
                    )
                    if (isTemplate) {
                        androidx.compose.material3.Chip(
                            modifier = Modifier.padding(top = 4.dp),
                            onClick = {},
                            colors = androidx.compose.material3.ChipDefaults.chipColors(
                                containerColor = GymFlowTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Text(text = "Şablon", fontSize = 11.sp)
                        }
                    }
                }

                if (isActive) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Aktif",
                        tint = GymFlowTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartWorkout,
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = if (isActive) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.primaryContainer,
                        contentColor = if (isActive) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(text = if (isActive) "Devam Et" else "Başlat", fontWeight = FontWeight.Medium)
                }

                if (!isActive) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = onClick,
                        modifier = Modifier.width(48.dp)
                    ) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.Visibility, contentDescription = "Detay", modifier = Modifier.size(20.dp))
                    }
                }

                onSetActive?.let { setActive ->
                    if (!isActive) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = setActive,
                            modifier = Modifier.width(48.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                contentColor = GymFlowTheme.colorScheme.primary,
                                borderColor = GymFlowTheme.colorScheme.primary
                            )
                        ) {
                            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Star, contentDescription = "Aktif Yap", modifier = Modifier.size(20.dp))
                        }
                    }
                }

                onDelete?.let { delete ->
                    if (!isTemplate && !isActive) {
                        androidx.compose.material3.IconButton(
                            onClick = delete
                        ) {
                            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Sil", tint = GymFlowTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyProgramsState(onCreateClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        contentAlignment = Alignment.CenterHorizontals
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontals,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = GymFlowTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "Henüz programın yok",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = GymFlowTheme.colorScheme.onSurface
            )
            Text(
                text = "Kendi programını oluştur veya hazır şablonlardan birini kullan",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Button(onClick = onCreateClick) {
                Text(text = "Program Oluştur", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun CreateProgramDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
    name: String,
    onNameChange: (String) -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Program") },
        text = {
            androidx.compose.material3.TextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Program Adı") },
                placeholder = { Text("Örn: Upper/Lower 4 Gün") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = { onCreate(name) }, enabled = name.isNotBlank()) {
                Text("Oluştur")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

fun getFirstDayId(program: Program): Long {
    // This would fetch from database
    return 0
}