@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.gymflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.breathing
import com.gymflow.app.ui.components.ExerciseImage
import com.gymflow.app.ui.components.InfoPill
import com.gymflow.app.ui.components.ScreenTitle
import com.gymflow.app.ui.components.SectionHeader
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.ToastMessage
import com.gymflow.app.ui.convertWeight
import com.gymflow.app.ui.description
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.instructions
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.mistakes
import com.gymflow.app.ui.safety
import com.gymflow.app.ui.viewmodel.ExerciseDetailViewModel

@Composable
fun ExerciseDetailScreen(
    viewModel: ExerciseDetailViewModel,
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
    onStartWorkout: (Long) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { id -> onStartWorkout(id) }
    }
    ToastMessage(message) { viewModel.clearMessage() }

    val exercise = state.exercise
    if (exercise == null && !state.loading) {
        Column(Modifier.fillMaxSize()) {
            ScreenTitle(title = langText(language, "Egzersiz", "Exercise"), onBack = onBack)
            Text(
                langText(language, "Egzersiz bulunamadı.", "Exercise not found."),
                modifier = Modifier.padding(20.dp)
            )
        }
        return
    }
    if (exercise == null) return

    var note by remember(exercise.id) { mutableStateOf(exercise.personalNote) }
    var noteEditing by remember(exercise.id) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTitle(
            title = exercise.displayName(language),
            subtitle = exercise.nameEn.takeIf { language == AppLanguage.TR && it != exercise.nameTr },
            onBack = onBack,
            trailing = {
                IconButton(onClick = viewModel::toggleFavorite) {
                    Icon(
                        if (exercise.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (exercise.isFavorite) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                ExerciseImage(
                    exercise = exercise,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoPill(exercise.muscle.label(language), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    InfoPill(exercise.equipment.label(language), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    InfoPill(exercise.difficulty.label(language), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            if (exercise.description(language).isNotBlank()) {
                item {
                    Text(
                        exercise.description(language),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item { SectionHeader(langText(language, "Nasıl yapılır", "How to perform")) }
            items(exercise.instructions(language).size) { index ->
                val text = exercise.instructions(language)[index]
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 2.dp))
                }
            }

            if (exercise.breathing(language).isNotBlank()) {
                item {
                    SoftCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    langText(language, "Nefes", "Breathing"),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(exercise.breathing(language), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            if (exercise.mistakes(language).isNotEmpty()) {
                item { SectionHeader(langText(language, "Sık yapılan hatalar", "Common mistakes")) }
                items(exercise.mistakes(language)) { mistake ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Rounded.Warning,
                            null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(mistake, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (exercise.safety(language).isNotEmpty()) {
                item { SectionHeader(langText(language, "Güvenlik", "Safety")) }
                item {
                    SoftCard(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            exercise.safety(language).forEach { item ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("•", color = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(6.dp))
                                    Text(item, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            if (state.alternatives.isNotEmpty()) {
                item { SectionHeader(langText(language, "Alternatifler", "Alternatives")) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.alternatives, key = { it.id }) { alternative ->
                            Column(
                                Modifier
                                    .width(140.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onOpenExercise(alternative.id) }
                            ) {
                                ExerciseImage(
                                    alternative,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(92.dp),
                                    autoplay = false,
                                    showHint = false
                                )
                                Text(
                                    alternative.displayName(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = langText(language, "Notlarım", "My notes"),
                    actionLabel = if (noteEditing) {
                        langText(language, "Kaydet", "Save")
                    } else {
                        langText(language, "Düzenle", "Edit")
                    },
                    onAction = {
                        if (noteEditing) {
                            viewModel.saveNote(note)
                            noteEditing = false
                        } else {
                            noteEditing = true
                        }
                    }
                )
            }
            item {
                if (noteEditing) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(langText(language, "Bu hareketle ilgili notun…", "Your note about this exercise…"))
                        },
                        minLines = 3
                    )
                } else {
                    Text(
                        note.ifBlank {
                            langText(language, "Henüz not yok.", "No notes yet.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SectionHeader(langText(language, "Geçmiş", "History"))
            }
            if (state.history.isEmpty()) {
                item {
                    Text(
                        langText(
                            language,
                            "Bu hareketi tamamladığında set geçmişi burada listelenir.",
                            "Completed sets for this exercise will be listed here."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.history.takeLast(12).reversed()) { set ->
                    val weight = convertWeight(set.weight, set.unit, state.unit)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${set.weight.toInt()} ${set.unit.symbol} × ${set.reps}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                formatDate(set.completedAt, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            if (state.unit != set.unit) {
                                "≈ ${weight.toInt()} ${state.unit.symbol}"
                            } else {
                                langText(language, "Tamamlandı", "Completed")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Button(
                onClick = viewModel::startWorkout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    langText(language, "Bu hareketle antrenman başlat", "Start a workout with this exercise"),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
