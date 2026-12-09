package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.animation.animateIntAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun WeeklyFrequencyStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val frequency by viewModel.weeklyFrequency.collectAsStateWithLifecycle()
    val animatedFrequency by animateIntAsState(
        targetValue = frequency,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontals,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Text(
            text = "Haftada kaç gün spor yapıyorsun?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Gerçekçi bir hedef belirle, haftalık programını buna göre planlayacağız.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        // Large number display with +/- buttons
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.setWeeklyFrequency(frequency - 1) },
                modifier = Modifier.size(56.dp),
                enabled = frequency > 1,
                shape = androidx.compose.material3.RoundedCornerShape(28.dp)
            ) {
                Text(text = "−", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "$animatedFrequency",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = GymFlowTheme.colorScheme.primary
            )

            Text(
                text = "gün/hafta",
                fontSize = 18.sp,
                color = GymFlowTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = { viewModel.setWeeklyFrequency(frequency + 1) },
                modifier = Modifier.size(56.dp),
                enabled = frequency < 7,
                shape = androidx.compose.material3.RoundedCornerShape(28.dp)
            ) {
                Text(text = "+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Quick select buttons
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(2, 3, 4, 5).forEach { days ->
                androidx.compose.material3.OutlinedButton(
                    onClick = { viewModel.setWeeklyFrequency(days) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = if (frequency == days) GymFlowTheme.colorScheme.primaryContainer else null,
                        contentColor = if (frequency == days) GymFlowTheme.colorScheme.onPrimaryContainer else null
                    )
                ) {
                    Text(text = "$days gün", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}