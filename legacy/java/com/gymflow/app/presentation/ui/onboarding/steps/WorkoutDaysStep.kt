package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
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
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun WorkoutDaysStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val selectedDays by viewModel.workoutDays.collectAsStateWithLifecycle()
    val frequency by viewModel.weeklyFrequency.collectAsStateWithLifecycle()

    val days = listOf(
        1 to "Pazartesi" to "Pzt",
        2 to "Salı" to "Sal",
        3 to "Çarşamba" to "Çar",
        4 to "Perşembe" to "Per",
        5 to "Cuma" to "Cum",
        6 to "Cumartesi" to "Cmt",
        7 to "Pazar" to "Paz"
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontals,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Hangi günlerde antrenman yapabilirsin?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "En az $frequency gün seçmelisin. Günler programını oluştururken dikkate alınacak.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days) { (dayNum, dayName, shortName) ->
                val isSelected = dayNum in selectedDays
                SelectionCard(
                    modifier = Modifier.padding(vertical = 4.dp),
                    isSelected = isSelected,
                    onClick = { viewModel.toggleWorkoutDay(dayNum) }
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = shortName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(48.dp)
                                    .background(
                                        if (isSelected) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.surfaceVariant,
                                        androidx.compose.foundation.shape.CircleShape
                                    )
                                    .padding(12.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = dayName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = GymFlowTheme.colorScheme.onSurface
                            )
                        }
                        if (isSelected) {
                            androidx.compose.material3.Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                contentDescription = "Seçili",
                                tint = GymFlowTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedDays.size < frequency) {
            Text(
                text = "En az $frequency gün seçmelisin (${selectedDays.size}/$frequency)",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.error,
                fontWeight = FontWeight.Medium
            )
        } else if (selectedDays.size > frequency) {
            Text(
                text = "$frequency gün önerildi, ${selectedDays.size} gün seçtin",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}