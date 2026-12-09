package com.gymflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.EmptyState
import com.gymflow.app.ui.components.MiniBarChart
import com.gymflow.app.ui.components.MuscleDistributionBar
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.StatTile
import com.gymflow.app.ui.components.muscleColor
import com.gymflow.app.ui.components.unitString
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.formatDurationSeconds
import com.gymflow.app.ui.formatVolume
import com.gymflow.app.ui.formatWeight
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.StatsViewModel

@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    langText(language, "İstatistikler", "Statistics"),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    langText(
                        language,
                        "Yalnızca tamamladığın antrenmanlardan hesaplanır.",
                        "Calculated only from workouts you completed."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${state.totalWorkouts}",
                    label = langText(language, "Antrenman", "Workouts"),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${state.totalSets}",
                    label = langText(language, "Set", "Sets"),
                    modifier = Modifier.weight(1f),
                    accent = MaterialTheme.colorScheme.tertiary
                )
                StatTile(
                    value = "${state.streak}",
                    label = langText(language, "Seri (gün)", "Streak (days)"),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${formatVolume(state.totalVolume, state.unit)} ${unitString(state.unit)}",
                    label = langText(language, "Toplam hacim", "Total volume"),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${state.averageMinutes} ${langText(language, "dk", "min")}",
                    label = langText(language, "Ortalama süre", "Average length"),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.TrendingUp, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        langText(language, "Hacim gelişimi", "Volume trend"),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 8, 12).forEach { weeks ->
                        item(key = weeks) {
                            SelectChip(
                                label = "$weeks ${langText(language, "hafta", "weeks")}",
                                selected = state.rangeWeeks == weeks,
                                onClick = { viewModel.setRange(weeks) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (state.weekly.isEmpty()) {
                    Text(
                        langText(language, "Veri bekleniyor.", "Waiting for data."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    MiniBarChart(
                        values = state.weekly.map { it.volume.toFloat() },
                        labels = state.weekly.map { it.label },
                        unitLabel = unitString(state.unit)
                    )
                }
            }
        }

        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Text(
                    langText(language, "Kas dağılımı (30 gün)", "Muscle split (30 days)"),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                if (state.distribution.isEmpty()) {
                    Text(
                        langText(language, "Henüz set verisi yok.", "No set data yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    MuscleDistributionBar(
                        items = state.distribution.map { (muscle, count) ->
                            Triple(muscle, count, muscleColor(muscle))
                        }
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.width(8.dp))
                Text(
                    langText(language, "Kişisel rekorlar", "Personal records"),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        if (state.records.isEmpty()) {
            item {
                SoftCard {
                    Text(
                        langText(
                            language,
                            "Ağırlıkla tamamladığın ilk setten sonra rekorların burada görünür.",
                            "Your records appear here after your first weighted set."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.records, key = { it.exerciseId }) { record ->
                SoftCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.EmojiEvents,
                                null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (language == com.gymflow.app.data.AppLanguage.EN) record.nameEn
                                else record.nameTr,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                record.muscle.label(language) + " · " + formatDate(record.date, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${formatWeight(record.weight, state.unit)} ${record.unit.symbol}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "× ${record.reps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                langText(language, "Son antrenmanlar", "Recent workouts"),
                style = MaterialTheme.typography.titleLarge
            )
        }
        if (state.recent.isEmpty()) {
            item {
                EmptyState(
                    title = langText(language, "Henüz antrenman yok", "No workouts yet"),
                    message = langText(
                        language,
                        "İlk antrenmanını tamamladığında burada gerçek istatistikler göreceksin.",
                        "Complete your first workout to see real statistics here."
                    )
                )
            }
        } else {
            items(state.recent, key = { it.id }) { workout ->
                SoftCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                workout.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${formatDate(workout.endTime, language)} · ${formatDurationSeconds(workout.durationSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${workout.completedSets}/${workout.totalSets}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
