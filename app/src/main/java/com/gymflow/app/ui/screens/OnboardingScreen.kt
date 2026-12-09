@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.gymflow.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.Goal
import com.gymflow.app.data.WorkoutLocation
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.GradientCard
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.components.SearchField
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.dayShortLabel
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.theme.SageDeep
import com.gymflow.app.ui.viewmodel.OnboardingUiState
import com.gymflow.app.ui.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onFinished: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    LaunchedEffect(state.done) {
        if (state.done) onFinished()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingHeader(
            step = state.step,
            total = state.totalSteps,
            language = language,
            onLanguage = viewModel::setLanguage,
            onBack = viewModel::back,
            showBack = state.step > 0
        )

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = state.step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { if (forward) it / 5 else -it / 5 })
                        .togetherWith(
                            fadeOut(tween(160)) + slideOutHorizontally(tween(260)) { if (forward) -it / 5 else it / 5 }
                        )
                },
                label = "onboardingStep"
            ) { step ->
                StepContent(
                    step = step,
                    state = state,
                    language = language,
                    viewModel = viewModel
                )
            }
        }

        OnboardingFooter(
            state = state,
            language = language,
            onContinue = {
                if (state.step == state.totalSteps - 1) {
                    viewModel.save(language)
                } else {
                    viewModel.next()
                }
            }
        )
    }
}

@Composable
private fun OnboardingHeader(
    step: Int,
    total: Int,
    language: AppLanguage,
    onLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    showBack: Boolean
) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBack) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    langText(language, "Kişisel plan", "Personal plan"),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    langText(language, "Adım ${step + 1} / $total", "Step ${step + 1} / $total"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLanguage.entries.forEach { item ->
                    val active = item == language
                    Text(
                        item.code.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                            .clickable { onLanguage(item) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { (step + 1).toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun OnboardingFooter(
    state: OnboardingUiState,
    language: AppLanguage,
    onContinue: () -> Unit
) {
    Column(Modifier.padding(20.dp)) {
        state.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        Button(
            onClick = onContinue,
            enabled = state.canContinue && !state.saving,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            if (state.saving) {
                Text(langText(language, "Program hazırlanıyor…", "Building your plan…"))
            } else {
                Text(
                    if (state.step == state.totalSteps - 1) {
                        langText(language, "Programımı Oluştur", "Create my plan")
                    } else if (state.step == 0) {
                        langText(language, "Başla", "Get started")
                    } else {
                        langText(language, "Devam", "Continue")
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        if (state.step == 13) {
            Text(
                langText(
                    language,
                    "Plan daha sonra Program sekmesinden yeniden oluşturulabilir.",
                    "You can regenerate the plan later from the Program tab."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun StepContent(
    step: Int,
    state: OnboardingUiState,
    language: AppLanguage,
    viewModel: OnboardingViewModel
) {
    when (step) {
        0 -> WelcomeStep(language)
        1 -> NameStep(state, language, viewModel::setName)
        2 -> ChoiceStep(
            title = langText(language, "Kaç yaşındasın?", "How old are you?"),
            subtitle = langText(
                language,
                "Yaş aralığı; güvenli program ve toparlanma süreleri için kullanılır.",
                "Your age range shapes safe programming and recovery."
            )
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgeRange.entries.forEach { age ->
                    SelectChip(
                        label = age.label(language),
                        selected = state.ageRange == age,
                        onClick = { viewModel.setAge(age) }
                    )
                }
            }
            if (state.isMinor) {
                InfoNote(
                    langText(
                        language,
                        "18 yaş altı kullanıcılar için kilo kaybı hedefi sunulmaz; plan güvenli teknik ve düzenli alışkanlıklara odaklanır.",
                        "Weight-loss goals are not offered to under-18 users; the plan focuses on safe technique and consistent habits."
                    )
                )
            }
        }
        3 -> ChoiceStep(
            title = langText(language, "Nerede çalışacaksın?", "Where will you train?"),
            subtitle = langText(
                language,
                "Plan, mevcut ekipmanına göre uyarlanır.",
                "Your plan adapts to the equipment you actually have."
            )
        ) {
            WorkoutLocation.entries.forEach { location ->
                OptionCard(
                    title = location.label(language),
                    subtitle = when (location) {
                        WorkoutLocation.GYM -> langText(language, "Geniş ekipman seçenekleri", "Full equipment access")
                        WorkoutLocation.HOME -> langText(language, "Sınırlı alan ve ekipman", "Limited space and gear")
                        WorkoutLocation.BOTH -> langText(language, "Esnek plan", "Flexible setup")
                    },
                    selected = state.location == location,
                    icon = if (location == WorkoutLocation.HOME) Icons.Rounded.Home else Icons.Rounded.Spa,
                    onClick = { viewModel.setLocation(location) }
                )
            }
        }
        4 -> ChoiceStep(
            title = langText(language, "Deneyim seviyen?", "Your experience?"),
            subtitle = langText(
                language,
                "Doğru zorlukta egzersizler seçilir.",
                "We choose exercises at the right difficulty."
            )
        ) {
            ExperienceLevel.entries.forEach { level ->
                OptionCard(
                    title = level.label(language),
                    subtitle = when (level) {
                        ExperienceLevel.BEGINNER -> langText(language, "Yeni başlıyorum", "Just starting out")
                        ExperienceLevel.INTERMEDIATE -> langText(language, "Düzenli antrenman yapıyorum", "I train regularly")
                        ExperienceLevel.ADVANCED -> langText(language, "İleri seviye", "Advanced")
                    },
                    selected = state.experience == level,
                    icon = Icons.Rounded.SelfImprovement,
                    onClick = { viewModel.setExperience(level) }
                )
            }
        }
        5 -> ChoiceStep(
            title = langText(language, "Hedefin ne?", "What is your goal?"),
            subtitle = langText(
                language,
                "Birden fazla seçebilirsin.",
                "You can choose more than one."
            )
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Goal.entries.forEach { goal ->
                    if (goal == Goal.WEIGHT_MANAGEMENT && state.isMinor) return@forEach
                    SelectChip(
                        label = goal.label(language),
                        selected = goal in state.goals,
                        onClick = { viewModel.toggleGoal(goal) }
                    )
                }
            }
            if (state.isMinor) {
                InfoNote(
                    langText(
                        language,
                        "Kilo kaybı hedefi yerine sağlıklı alışkanlıklar ve güçlenme önerilir.",
                        "Instead of a weight-loss goal, healthy habits and getting stronger are recommended."
                    )
                )
            }
        }
        6 -> ChoiceStep(
            title = langText(language, "Haftada kaç gün?", "How many days per week?"),
            subtitle = langText(
                language,
                "2–6 gün arası seçebilirsin.",
                "Choose between 2 and 6 days."
            )
        ) {
            FrequencyStepper(state.frequency, onMinus = { viewModel.setFrequency(state.frequency - 1) }, onPlus = { viewModel.setFrequency(state.frequency + 1) })
        }
        7 -> ChoiceStep(
            title = langText(language, "Hangi günler?", "Which days?"),
            subtitle = langText(
                language,
                "${state.frequency} gün seç. Şu an ${state.days.size} gün seçili.",
                "Pick ${state.frequency} days. ${state.days.size} selected."
            )
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..7).forEach { day ->
                    SelectChip(
                        label = dayShortLabel(day, language),
                        selected = day in state.days,
                        onClick = { viewModel.toggleDay(day) }
                    )
                }
            }
        }
        8 -> ChoiceStep(
            title = langText(language, "Antrenman süresi?", "Session length?"),
            subtitle = langText(
                language,
                "Süre, egzersiz sayısını belirler.",
                "Session length sets the number of exercises."
            )
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 30, 45, 60, 75, 90).forEach { minutes ->
                    SelectChip(
                        label = "$minutes ${langText(language, "dk", "min")}",
                        selected = state.sessionMinutes == minutes,
                        onClick = { viewModel.setSessionMinutes(minutes) }
                    )
                }
            }
        }
        9 -> ChoiceStep(
            title = langText(language, "Ekipmanın ne?", "What equipment do you have?"),
            subtitle = langText(
                language,
                "Vücut ağırlığı her zaman dahil.",
                "Bodyweight is always included."
            )
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Equipment.entries.forEach { item ->
                    SelectChip(
                        label = item.label(language),
                        selected = item in state.equipment,
                        onClick = { viewModel.toggleEquipment(item) }
                    )
                }
            }
        }
        10 -> ExercisePickerStep(
            state = state,
            language = language,
            mode = ExercisePickMode.PREFERRED,
            onToggle = viewModel::togglePreferred
        )
        11 -> ExercisePickerStep(
            state = state,
            language = language,
            mode = ExercisePickMode.DISLIKED,
            onToggle = viewModel::toggleDisliked
        )
        12 -> ChoiceStep(
            title = langText(language, "Sağlık durumun", "Health check"),
            subtitle = langText(
                language,
                "Sakatlık veya kısıt varsa plan daha temkinli hazırlanır.",
                "If you have an injury or restriction, the plan is more conservative."
            )
        ) {
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            langText(language, "Sakatlık / kısıtım var", "I have an injury / restriction"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            langText(language, "Daha stabil hareketler ve daha az set", "More stable movements and fewer sets"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = state.hasLimitations, onCheckedChange = viewModel::setLimitations)
                }
                if (state.hasLimitations) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.limitations,
                        onValueChange = viewModel::setLimitationsText,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                langText(
                                    language,
                                    "Örn. sol dizde ağrı, omuz sıkışması…",
                                    "e.g. left knee pain, shoulder impingement…"
                                )
                            )
                        },
                        minLines = 3
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    langText(
                        language,
                        "GymFlow tıbbi tavsiye vermez. Ağrı varsa durun.",
                        "GymFlow does not provide medical advice. Stop if it hurts."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        else -> SummaryStep(state, language)
    }
}

@Composable
private fun WelcomeStep(language: AppLanguage) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        GradientCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                Box(
                    Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SelfImprovement, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    langText(language, "Sana özel, tamamen çevrimdışı", "Personal, fully offline"),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    langText(
                        language,
                        "GymFlow; hedeflerine, ekipmanına ve süresine göre gerçek bir antrenman planı oluşturur. Veriler yalnızca cihazında kalır.",
                        "GymFlow builds a real training plan around your goals, equipment and schedule. Your data stays on your device."
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        FeatureRow(Icons.Rounded.Shield, langText(language, "Hesap yok, bulut yok", "No account, no cloud"))
        FeatureRow(Icons.Rounded.Spa, langText(language, "150+ gerçek egzersiz görseli", "150+ real exercise photos"))
        FeatureRow(Icons.Rounded.DarkMode, langText(language, "Türkçe / English, açık / koyu", "Turkish / English, light / dark"))
        FeatureRow(Icons.Rounded.Info, langText(language, "Bilimsel değil, güvenli prensipler", "Safety-first programming"))
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun NameStep(state: OnboardingUiState, language: AppLanguage, onName: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            langText(language, "Sana nasıl hitap edelim?", "What should we call you?"),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            langText(language, "İstersen boş bırakabilirsin.", "You can leave this blank."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = state.name,
            onValueChange = onName,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(langText(language, "Adın", "Your name")) },
            singleLine = true,
            shape = CircleShape
        )
    }
}

@Composable
private fun ChoiceStep(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    SoftCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        onClick = onClick,
        containerColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun FrequencyStepper(value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepperButton(Icons.Rounded.Remove, enabled = value > 2, onClick = onMinus)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$value", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    langText(LocalLanguage.current, "gün / hafta", "days / week"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StepperButton(Icons.Rounded.Add, enabled = value < 6, onClick = onPlus)
        }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            null,
            tint = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private enum class ExercisePickMode { PREFERRED, DISLIKED }

@Composable
private fun ExercisePickerStep(
    state: OnboardingUiState,
    language: AppLanguage,
    mode: ExercisePickMode,
    onToggle: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val selected = if (mode == ExercisePickMode.PREFERRED) state.preferred else state.disliked
    val needle = query.trim().lowercase()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text(
            if (mode == ExercisePickMode.PREFERRED) {
                langText(language, "En sevdiğin hareketler", "Exercises you enjoy")
            } else {
                langText(language, "Yapmak istemediklerin", "Exercises to avoid")
            },
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (mode == ExercisePickMode.PREFERRED) {
                langText(language, "İsteğe bağlı. Plan bu hareketlere öncelik verir.", "Optional. The plan prioritises these.")
            } else {
                langText(language, "İsteğe bağlı. Bu hareketler plandan çıkarılır.", "Optional. These are left out of the plan.")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SearchField(query, { query = it }, langText(language, "Ara…", "Search…"))
        Spacer(Modifier.height(10.dp))
        if (state.loadingExercises) {
            Text(
                langText(language, "Kütüphane yükleniyor…", "Loading library…"),
                modifier = Modifier.padding(top = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    state.exercises.filter {
                        needle.isBlank() || it.nameTr.lowercase().contains(needle) || it.nameEn.lowercase().contains(needle)
                    },
                    key = { it.id }
                ) { exercise ->
                    PickRow(
                        exercise = exercise,
                        checked = exercise.id in selected,
                        language = language,
                        onClick = { onToggle(exercise.id) }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PickRow(
    exercise: ExerciseEntity,
    checked: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                exercise.displayName(language),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${exercise.muscle.label(language)} · ${exercise.equipment.label(language)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (checked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (checked) Icons.Rounded.Check else Icons.Rounded.Add,
                null,
                tint = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun SummaryStep(state: OnboardingUiState, language: AppLanguage) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            langText(language, "Planın hazır", "Your plan is ready"),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            langText(
                language,
                "Seçimlerini kontrol et. Oluşturduğunda program ve ilk antrenmanın hazır olacak.",
                "Review your choices. When you create it, your plan and first workout will be ready."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        SummaryLine(langText(language, "İsim", "Name"), state.name.ifBlank { "—" })
        SummaryLine(langText(language, "Yaş", "Age"), state.ageRange?.label(language) ?: "—")
        SummaryLine(langText(language, "Yer", "Location"), state.location.label(language))
        SummaryLine(langText(language, "Seviye", "Experience"), state.experience.label(language))
        SummaryLine(
            langText(language, "Hedefler", "Goals"),
            state.goals.joinToString(", ") { it.label(language) }.ifBlank { "—" }
        )
        SummaryLine(langText(language, "Sıklık", "Frequency"), "${state.frequency} / ${langText(language, "hafta", "week")}")
        SummaryLine(
            langText(language, "Süre", "Session"),
            "${state.sessionMinutes} ${langText(language, "dk", "min")}"
        )
        SummaryLine(
            langText(language, "Ekipman", "Equipment"),
            state.equipment.joinToString(", ") { it.label(language) }.ifBlank { "—" }
        )
        SummaryLine(
            langText(language, "Favoriler", "Preferred"),
            "${state.preferred.size} ${langText(language, "hareket", "exercises")}"
        )
        SummaryLine(
            langText(language, "Kaçınılan", "Avoided"),
            "${state.disliked.size} ${langText(language, "hareket", "exercises")}"
        )
        SummaryLine(
            langText(language, "Sağlık kısıtı", "Health restriction"),
            if (state.hasLimitations) langText(language, "Var", "Yes") else langText(language, "Yok", "No")
        )
        Spacer(Modifier.height(16.dp))
        GradientCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text(
                    langText(
                        language,
                        "Verilerin cihazda kalır. Bildirim izni verirsen dinlenme sayacı kilit ekranında da çalışır.",
                        "Your data stays on device. With notification permission the rest timer also works on the lock screen."
                    ),
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun InfoNote(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Rounded.Info,
            null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}
