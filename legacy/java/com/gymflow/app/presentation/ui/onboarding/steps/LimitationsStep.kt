package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun LimitationsStep(
    onComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val hasLimitations by viewModel.hasLimitations.collectAsStateWithLifecycle()
    val description by viewModel.limitationsDescription.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontals,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Herhangi bir hareket kısıtlılığın var mı?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Sakatlık, ağrı veya doktor uyarısı varsa belirt. Programını buna göre güvenli hale getireceğiz.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        // Yes/No selection
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SelectionCard(
                modifier = Modifier.weight(1f),
                isSelected = hasLimitations,
                onClick = { viewModel.setHasLimitations(true) }
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontals
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ReportProblem,
                        contentDescription = null,
                        tint = if (hasLimitations) GymFlowTheme.colorScheme.onError else GymFlowTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Evet, var",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (hasLimitations) GymFlowTheme.colorScheme.onError else GymFlowTheme.colorScheme.error
                    )
                }
            }

            SelectionCard(
                modifier = Modifier.weight(1f),
                isSelected = !hasLimitations,
                onClick = { viewModel.setHasLimitations(false) }
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontals
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (!hasLimitations) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hayır, yok",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (!hasLimitations) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.primary
                    )
                }
            }
        }

        if (hasLimitations) {
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.setLimitationsDescription(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(120.dp),
                label = { Text("Kısıtlılık detayı") },
                placeholder = { Text("Örn: Sağ diz menisküs yaralanması, omuz impingmanı...") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                singleLine = false,
                maxLines = 4
            )
        }

        // Complete button
        Button(
            onClick = { if (!hasLimitations || description.isNotBlank()) onComplete() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            enabled = !hasLimitations || description.isNotBlank(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = GymFlowTheme.colorScheme.primary,
                disabledContainerColor = GymFlowTheme.colorScheme.primary.copy(alpha = 0.4f),
                contentColor = GymFlowTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Programı Oluştur",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}