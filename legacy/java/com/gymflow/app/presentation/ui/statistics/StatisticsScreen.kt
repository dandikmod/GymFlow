package com.gymflow.app.presentation.ui.statistics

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
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.common.StatTile
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val statistics by viewModel.statistics.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val timeRange by viewModel.timeRange.collectAsStateWithLifecycle()

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    val stats = statistics ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("İstatistikler") },
                actions = {
                    androidx.compose.material3.DropdownMenu(
                        expanded = true,
                        onDismissRequest = {},
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        viewModel.TimeRange.values().forEach { range ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(text = range.displayName) },
                                onClick = { viewModel.setTimeRange(range) },
                                trailingIcon = {
                                    if (timeRange == range) {
                                        Icon(
                                            imageVector = androidx.compose.material.icons.Icons.Default.Check,
                                            contentDescription = "Seçili"
                                        )
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Overview stats
                SectionHeader(title = "Genel Bakış") {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = "Toplam Antrenman",
                            value = stats.totalWorkouts.toString(),
                            icon = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                            color = GymFlowTheme.colorScheme.primary
                        )
                        StatTile(
                            title = "Toplam Süre",
                            value = formatDuration(stats.totalDuration),
                            icon = androidx.compose.material.icons.Icons.Default.Timer,
                            color = GymFlowTheme.colorScheme.tertiary
                        )
                    }
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            title = "Toplam Set",
                            value = stats.totalSets.toString(),
                            icon = androidx.compose.material.icons.Icons.Default.FormatListNumbered,
                            color = GymFlowTheme.colorScheme.error
                        )
                        StatTile(
                            title = "Seri",
                            value = "${stats.streak} gün",
                            icon = androidx.compose.material.icons.Icons.Default.LocalFireDepartment,
                            color = GymFlowTheme.colorScheme.tertiary
                        )
                    }
                }

                // Weekly progress
                SectionHeader(title = "Haftalık İlerleme") {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(text = "Bu Hafta: ${stats.weeklyCount} antrenman, ${formatDuration(stats.weeklyDuration)}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            // Chart placeholder
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .background(GymFlowTheme.colorScheme.surfaceVariant, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = "Grafik: Haftalık antrenman dağılımı",
                                    fontSize = 14.sp,
                                    color = GymFlowTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }

                // Monthly progress
                SectionHeader(title = "Aylık İlerleme") {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(text = "Bu Ay: ${stats.monthlyCount} antrenman", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            // Chart placeholder
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .background(GymFlowTheme.colorScheme.surfaceVariant, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = "Grafik: Aylık antrenman trendi",
                                    fontSize = 14.sp,
                                    color = GymFlowTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }

                // Muscle group distribution
                if (stats.muscleGroupDistribution.isNotEmpty()) {
                    SectionHeader(title = "Kas Grubu Dağılımı") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(stats.muscleGroupDistribution.entries.toList()) { (muscleGroup, count) ->
                                        MuscleGroupDistributionRow(muscleGroup = muscleGroup, count = count, total = stats.totalWorkouts)
                                    }
                                }
                            }
                        }
                    }
                }

                // Top exercises
                if (stats.topExercises.isNotEmpty()) {
                    SectionHeader(title = "En Çok Yapılan Egzersizler") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                stats.topExercises.take(10).forEachIndexed { index, exerciseId ->
                                    // Would need to fetch exercise name
                                    androidx.compose.foundation.layout.Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "${index + 1}. $exerciseId", fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }

                // Personal records
                if (stats.personalRecords.isNotEmpty()) {
                    SectionHeader(title = "Kişisel Rekorlar") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                stats.personalRecords.entries.toList()
                                    .sortedByDescending { it.value }
                                    .take(10)
                                    .forEach { (exerciseId, weight) ->
                                        androidx.compose.foundation.layout.Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = exerciseId, fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurface)
                                            Text(text = "${weight.toInt()} kg", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.primary)
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MuscleGroupDistributionRow(
    muscleGroup: MuscleGroup,
    count: Int,
    total: Int
) {
    val percentage = if (total > 0) count.toFloat() / total else 0f

    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MuscleGroupBadge(muscleGroup = muscleGroup, modifier = Modifier.width(80.dp))
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp)
        ) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = percentage,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = muscleGroup.getColor(),
                trackColor = GymFlowTheme.colorScheme.surfaceVariant
            )
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "$count antrenman", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                Text(text = "%${(percentage * 100).roundToInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onSurface)
            }
        }
    }
}

fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return if (hours > 0) "${hours}s ${minutes}dk" else "${minutes}dk"
}