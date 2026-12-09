package com.gymflow.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.label
import com.gymflow.app.ui.theme.Peach
import com.gymflow.app.ui.theme.Sage
import com.gymflow.app.ui.theme.SageDeep
import com.gymflow.app.ui.theme.SageSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.max

/* -------------------------------------------------------------------------- */
/* Cards & layout                                                             */
/* -------------------------------------------------------------------------- */

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 18.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    val base = modifier
        .clip(MaterialTheme.shapes.large)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
        .background(containerColor)
    Box(modifier = base) {
        Column(Modifier.padding(padding)) { content() }
    }
}

@Composable
fun GradientCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    colors: List<Color> = listOf(SageDeep, Sage),
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.large)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(Brush.linearGradient(colors))
    ) {
        content()
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

/* -------------------------------------------------------------------------- */
/* Buttons / chips                                                            */
/* -------------------------------------------------------------------------- */

@Composable
fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null
) {
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "chipBg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "chipFg"
    )
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(
                1.dp,
                if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Icon(leading, null, modifier = Modifier.size(15.dp), tint = fg)
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

@Composable
fun InfoPill(text: String, color: Color = SageSoft, textColor: Color = SageDeep) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = textColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.FitnessCenter
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, null) },
        singleLine = true,
        shape = CircleShape
    )
}

@Composable
fun RowChevron(onClick: () -> Unit) {
    Icon(
        Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(4.dp)
            .size(20.dp)
    )
}

/* -------------------------------------------------------------------------- */
/* Messages                                                                   */
/* -------------------------------------------------------------------------- */

@Composable
fun ToastMessage(message: String?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            onShown()
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Exercise imagery                                                           */
/* -------------------------------------------------------------------------- */

private val bitmapCache = object : android.util.LruCache<String, ImageBitmap>(48) {}

@Composable
fun rememberAssetBitmap(path: String?): ImageBitmap? {
    val context = LocalContext.current
    val key = path.orEmpty()
    return produceState<ImageBitmap?>(initialValue = if (key.isBlank()) null else bitmapCache.get(key), key1 = key) {
        if (key.isBlank()) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            bitmapCache.get(key) ?: runCatching {
                context.assets.open(key).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()?.also { bitmapCache.put(key, it) }
        }
    }.value
}

/**
 * Real start/end photos from the bundled public-domain library, with a gentle
 * auto-crossfade so the movement reads as an animation.
 */
@Composable
fun ExerciseImage(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier,
    autoplay: Boolean = true,
    showHint: Boolean = true
) {
    val start = rememberAssetBitmap(exercise.startImage)
    val end = rememberAssetBitmap(exercise.endImage)
    var showingEnd by remember(exercise.id) { mutableStateOf(false) }

    LaunchedEffect(exercise.id, autoplay) {
        if (!autoplay) return@LaunchedEffect
        while (true) {
            delay(1900)
            showingEnd = !showingEnd
        }
    }

    val language = LocalLanguage.current
    val bitmap = if (showingEnd && end != null) end else start ?: end
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Color(0xFF0D1110)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Crossfade(targetState = bitmap, animationSpec = tween(650), label = "exercisePhoto") { image ->
                Image(
                    bitmap = image,
                    contentDescription = exercise.displayName(language),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            if (showHint) {
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (showingEnd) {
                            if (language == AppLanguage.EN) "End position" else "Bitiş"
                        } else {
                            if (language == AppLanguage.EN) "Start position" else "Başlangıç"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceVariant)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
fun ExerciseRowCard(
    exercise: ExerciseEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFavorite: (() -> Unit)? = null
) {
    val language = LocalLanguage.current
    val favorite = exercise.isFavorite
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseImage(
                exercise = exercise,
                modifier = Modifier.size(74.dp),
                autoplay = false,
                showHint = false
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    exercise.displayName(language),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "${exercise.muscle.label(language)} · ${exercise.equipment.label(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoPill(exercise.difficulty.label(language))
                }
            }
            if (onFavorite != null) {
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (favorite) Peach else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Charts                                                                     */
/* -------------------------------------------------------------------------- */

@Composable
fun MiniBarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    unitLabel: String = ""
) {
    val maxValue = max(values.maxOrNull() ?: 0f, 1f)
    val primary = MaterialTheme.colorScheme.primary
    val primarySoft = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(120.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            values.forEachIndexed { index, value ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (value > 0f) {
                        Text(
                            text = value.toInt().toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    val fraction = (value / maxValue).coerceIn(0.04f, 1f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((6 + 92 * fraction).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (index == values.lastIndex) primary else primarySoft)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEach { label ->
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1
                )
            }
        }
        if (unitLabel.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(unitLabel, style = MaterialTheme.typography.labelSmall, color = textColor)
        }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 10.dp,
    content: @Composable () -> Unit = {}
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), animationSpec = tween(600), label = "ring")
    val track = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val indicator = MaterialTheme.colorScheme.primary
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = indicator,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
        content()
    }
}

@Composable
fun MuscleDistributionBar(
    items: List<Triple<MuscleGroup, Int, Color>>,
    modifier: Modifier = Modifier
) {
    val total = items.sumOf { it.second }.coerceAtLeast(1)
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            items.forEach { (_, count, color) ->
                if (count > 0) {
                    Box(
                        Modifier
                            .weight(count.toFloat() / total)
                            .fillMaxSize()
                            .background(color)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val language = LocalLanguage.current
        items.take(5).forEach { (muscle, count, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(8.dp))
                Text(muscle.label(language), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text("$count", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun smallMinutesLabel(seconds: Long): String =
    String.format(Locale.US, "%d", (seconds / 60).coerceAtLeast(1))

fun muscleColor(muscle: MuscleGroup): Color = when (muscle) {
    MuscleGroup.CHEST -> Color(0xFF7FB3A0)
    MuscleGroup.BACK -> Color(0xFF6B9AA6)
    MuscleGroup.SHOULDERS -> Color(0xFFE0A778)
    MuscleGroup.BICEPS -> Color(0xFFB294C4)
    MuscleGroup.TRICEPS -> Color(0xFFC89B8C)
    MuscleGroup.FOREARMS -> Color(0xFFA7BFA0)
    MuscleGroup.QUADRICEPS -> Color(0xFF8CB37F)
    MuscleGroup.HAMSTRINGS -> Color(0xFF9EA9C9)
    MuscleGroup.CALVES -> Color(0xFFCFC18C)
    MuscleGroup.GLUTES -> Color(0xFFD9A0A7)
    MuscleGroup.ABS -> Color(0xFF8FBFC0)
    MuscleGroup.CARDIO -> Color(0xFFE0C07E)
    MuscleGroup.STRETCHING -> Color(0xFFB7C7B0)
    MuscleGroup.FULL_BODY -> Color(0xFF6FA88A)
}

fun difficultyColor(difficulty: Difficulty): Color = when (difficulty) {
    Difficulty.BEGINNER -> Color(0xFF6FA88A)
    Difficulty.INTERMEDIATE -> Color(0xFFD8B25A)
    Difficulty.ADVANCED -> Color(0xFFC97A6A)
}

fun unitString(unit: WeightUnit): String = if (unit == WeightUnit.LB) "lb" else "kg"
