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
import com.gymflow.app.data.database.entity.ExperienceLevel
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ExperienceLevelStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val selectedLevel by viewModel.experienceLevel.collectAsStateWithLifecycle()

    val levels = listOf(
        ExperienceLevel.BEGINNER to androidx.compose.material.icons.Icons.Default.SentimentSatisfied to "Spor yapmaya yeni başladım, temelleri öğrenmek istiyorum",
        ExperienceLevel.INTERMEDIATE to androidx.compose.material.icons.Icons.Default.FitnessCenter to "Düzenli spor yapıyorum, programları takip edebiliyorum",
        ExperienceLevel.ADVANCED to androidx.compose.material.icons.Icons.Default.EmojiEvents to "Deneyimli sporcum, zorlu programlar uygulayabilirim"
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Antrenman deneyimin ne kadar?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Seviyene uygun zorlukta bir program hazırlayacağız.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(levels) { (level, icon, description) ->
                SelectionCard(
                    isSelected = selectedLevel == level,
                    onClick = { viewModel.setExperienceLevel(level) }
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.fillMaxWidth()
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
                                    tint = GymFlowTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp).padding(end = 16.dp)
                                )
                                Text(
                                    text = level.displayNameTr,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GymFlowTheme.colorScheme.onSurface
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            fontSize = 13.sp,
                            color = GymFlowTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 40.dp)
                        )
                    }
                }
            }
        }
    }
}