package com.gymflow.app.presentation.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutStatus
import com.gymflow.app.presentation.ui.common.CircularProgressWithPercent
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.common.StatTile
import com.gymflow.app.presentation.ui.workout.WorkoutScreen
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    onNavigateToWorkout: (Long, Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val todayWorkout by viewModel.todayWorkout.collectAsStateWithLifecycle()
    val lastWorkout by viewModel.lastWorkout.collectAsStateWithLifecycle()
    val weeklyStats by viewModel.weeklyStats.collectAsStateWithLifecycle()
    val totalWorkouts by viewModel.totalWorkouts.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val greeting = viewModel.getGreeting()

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // Greeting
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = greeting,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onSurface
                )
            }

            // Stats row
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    title = "Bu Hafta",
                    value = weeklyStats.workoutsThisWeek.toString(),
                    icon = androidx.compose.material.icons.Icons.Default.CalendarToday,
                    color = GymFlowTheme.colorScheme.primary
                )
                StatTile(
                    title = "Toplam",
                    value = totalWorkouts.toString(),
                    icon = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                    color = GymFlowTheme.colorScheme.tertiary
                )
                StatTile(
                    title = "Seri",
                    value = "${weeklyStats.streak} gün",
                    icon = androidx.compose.material.icons.Icons.Default.LocalFireDepartment,
                    color = GymFlowTheme.colorScheme.error
                )
            }

            // Active workout or today's workout
            if (activeWorkout != null) {
                ActiveWorkoutCard(activeWorkout = activeWorkout, onNavigateToWorkout = onNavigateToWorkout)
            } else if (todayWorkout != null) {
                TodayWorkoutCard(todayWorkout = todayWorkout, onNavigateToWorkout = onNavigateToWorkout)
            } else {
                QuickStartCard(onNavigateToWorkout = onNavigateToWorkout)
            }

            // Last workout
            lastWorkout?.let { workout ->
                SectionHeader(title = "Son Antrenman") {
                    LastWorkoutCard(workout = workout)
                }
            }

            // Weekly summary
            SectionHeader(title = "Haftalık Özet") {
                WeeklySummaryCard(weeklyStats = weeklyStats)
            }
        }
    }
}

@Composable
fun ActiveWorkoutCard(
    activeWorkout: Workout,
    onNavigateToWorkout: (Long, Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = GymFlowTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Devam Eden Antrenman",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onPrimaryContainer
                )
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = GymFlowTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = activeWorkout.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GymFlowTheme.colorScheme.onPrimaryContainer
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = if (activeWorkout.totalSets > 0) activeWorkout.completedSets.toFloat() / activeWorkout.totalSets else 0f,
                modifier = Modifier.fillMaxWidth(),
                color = GymFlowTheme.colorScheme.primary,
                trackColor = GymFlowTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onNavigateToWorkout(activeWorkout.id, activeWorkout.programDayId ?: 0) },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = GymFlowTheme.colorScheme.primary,
                    contentColor = GymFlowTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "Devam Et", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TodayWorkoutCard(
    todayWorkout: Workout,
    onNavigateToWorkout: (Long, Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bugünkü Antrenman",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onSurface
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = todayWorkout.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GymFlowTheme.colorScheme.onSurface
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onNavigateToWorkout(todayWorkout.id, todayWorkout.programDayId ?: 0) },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = GymFlowTheme.colorScheme.primary,
                    contentColor = GymFlowTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "Başla", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QuickStartCard(
    onNavigateToWorkout: (Long, Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = GymFlowTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontals
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = GymFlowTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bugün için planlı antrenman yok",
                fontSize = 16.sp,
                color = GymFlowTheme.colorScheme.onPrimaryContainer
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Hızlı antrenman başlat veya programını oluştur",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onNavigateToWorkout(0, 0) }, // Quick start
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = GymFlowTheme.colorScheme.primary,
                        contentColor = GymFlowTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(text = "Hızlı Başlat", fontWeight = FontWeight.Medium)
                }
                androidx.compose.material3.OutlinedButton(
                    onClick = { /* Navigate to programs */ },
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        contentColor = GymFlowTheme.colorScheme.primary,
                        borderColor = GymFlowTheme.colorScheme.primary
                    )
                ) {
                    Text(text = "Programlar", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun LastWorkoutCard(workout: Workout) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = workout.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onSurface
                )
                Text(
                    text = formatDuration(workout.duration),
                    fontSize = 14.sp,
                    color = GymFlowTheme.colorScheme.onSurfaceVariant
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(icon = androidx.compose.material.icons.Icons.Default.FitnessCenter, value = "${workout.completedSets}/${workout.totalSets}", label = "Set")
                StatItem(icon = androidx.compose.material.icons.Icons.Default.Straighten, value = "${(workout.totalVolume / 1000).toString().substringBeforeLast(".")}k", label = "Volüm (kg)")
                StatItem(icon = androidx.compose.material.icons.Icons.Default.Timer, value = formatDuration(workout.duration), label = "Süre")
            }
        }
    }
}

@Composable
fun WeeklySummaryCard(weeklyStats: HomeViewModel.WeeklyStats) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                        .background(GymFlowTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontals
                    ) {
                        Text(text = weeklyStats.workoutsThisWeek.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onPrimaryContainer)
                        Text(text = "Antrenman", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    }
                }
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                        .background(GymFlowTheme.colorScheme.tertiaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontals
                    ) {
                        Text(text = formatDuration(weeklyStats.durationThisWeek), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onTertiaryContainer)
                        Text(text = "Toplam Süre", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f))
                    }
                }
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                        .background(GymFlowTheme.colorScheme.errorContainer, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontals
                    ) {
                        Text(text = "${weeklyStats.streak}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onErrorContainer)
                        Text(text = "Gün Serisi", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontals
    ) {
        androidx.compose.material3.Icon(imageVector = icon, contentDescription = null, tint = GymFlowTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onSurface)
        Text(text = label, fontSize = 11.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
    }
}

fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return if (hours > 0) "${hours}s ${minutes}dk" else "${minutes}dk"
}