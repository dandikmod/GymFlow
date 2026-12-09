package com.gymflow.app.presentation.ui.onboarding

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.gymflow.app.presentation.ui.common.OnboardingProgressBar
import com.gymflow.app.presentation.ui.common.ComponentsKt
import com.gymflow.app.presentation.ui.onboarding.steps.*
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val isValid by viewModel.isCurrentStepValid.collectAsStateWithLifecycle()

    GymFlowTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                // Progress Bar
                OnboardingProgressBar(
                    currentStep = currentStep + 1,
                    totalSteps = viewModel.totalSteps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                )

                // Step Content
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    when (currentStep) {
                        0 -> NameStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        1 -> AgeRangeStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        2 -> WorkoutLocationStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        3 -> ExperienceLevelStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        4 -> GoalsStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        5 -> WeeklyFrequencyStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        6 -> WorkoutDaysStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        7 -> SessionDurationStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        8 -> AvailableEquipmentStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        9 -> CurrentExercisesStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        10 -> PreferredExercisesStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        11 -> DislikedExercisesStep(onNext = { viewModel.nextStep() }, onBack = { viewModel.previousStep() })
                        12 -> LimitationsStep(onComplete = { viewModel.saveProfile(); onComplete() }, onBack = { viewModel.previousStep() })
                    }
                }

                // Navigation Buttons
                if (currentStep < viewModel.totalSteps - 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { viewModel.previousStep() },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                                contentDescription = "Geri",
                                tint = ComponentsKt.MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { if (isValid) viewModel.nextStep() },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            enabled = isValid,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = ComponentsKt.MaterialTheme.colorScheme.primary,
                                disabledContainerColor = ComponentsKt.MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                contentColor = ComponentsKt.MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                text = "İleri",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // Last step - Complete button is inside LimitationsStep
                }
            }
        }
    }
}