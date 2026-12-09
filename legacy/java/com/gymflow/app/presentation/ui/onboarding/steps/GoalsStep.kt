package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.gymflow.app.data.database.entity.Goal
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun GoalsStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val selectedGoals by viewModel.goals.collectAsStateWithLifecycle()

    val goalsWithIcons = listOf(
        Goal.BUILD_MUSCLE to androidx.compose.material.icons.Icons.Default.FitnessCenter,
        Goal.WEIGHT_MANAGEMENT to androidx.compose.material.icons.Icons.Default.MonitorWeight,
        Goal.IMPROVE_CARDIO to androidx.compose.material.icons.Icons.Default.Favorite,
        Goal.IMPROVE_ENDURANCE to androidx.compose.material.icons.Icons.Default.Timer,
        Goal.IMPROVE_FLEXIBILITY to androidx.compose.material.icons.Icons.Default.SelfImprovement,
        Goal.HEALTHY_HABITS to androidx.compose.material.icons.Icons.Default.LocalHospital
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Antrenman hedeflerin neler?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Birden fazla hedef seçebilirsin. Heheflerine özel bir program oluşturacağız.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(goalsWithIcons) { (goal, icon) ->
                val isSelected = goal in selectedGoals
                SelectionCard(
                    isSelected = isSelected,
                    onClick = { viewModel.toggleGoal(goal) }
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp).padding(end = 16.dp)
                            )
                            Text(
                                text = goal.displayNameTr,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = GymFlowTheme.colorScheme.onSurface
                            )
                        }
                        if (isSelected) {
                            Icon(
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

        // Selected count
        if (selectedGoals.isNotEmpty()) {
            Text(
                text = "${selectedGoals.size} hedef seçildi",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}