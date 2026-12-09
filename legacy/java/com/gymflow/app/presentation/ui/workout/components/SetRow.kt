package com.gymflow.app.presentation.ui.workout.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.presentation.ui.common.GymFlowTheme

@Composable
fun SetRow(
    set: Set,
    exerciseId: Long,
    onClick: (Int, Double, Double) -> Unit,
    onRemove: () -> Unit
) {
    var reps by remember { mutableStateOf(set.reps) }
    var weight by remember { mutableStateOf(set.weight) }
    var rpe by remember { mutableStateOf(set.rpe) }

    val isCompleted = set.isCompleted
    val animatedBackground by animateColorAsState(
        targetValue = if (isCompleted) GymFlowTheme.colorScheme.primaryContainer else GymFlowTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(animatedBackground, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Set number
            Text(
                text = "${set.setNumber}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) GymFlowTheme.colorScheme.onPrimaryContainer else GymFlowTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(32.dp)
            )

            // Reps
            OutlinedTextField(
                value = reps.toString(),
                onValueChange = { reps = it.toIntOrNull() ?: 0 },
                modifier = Modifier.width(60.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = VisualTransformation.None,
                singleLine = true,
                label = { Text("Tekrar", fontSize = 10.sp) },
                placeholder = { Text("-") }
            )

            // Weight
            OutlinedTextField(
                value = if (weight > 0) weight.toString() else "",
                onValueChange = { weight = it.toDoubleOrNull() ?: 0.0 },
                modifier = Modifier.width(80.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = VisualTransformation.None,
                singleLine = true,
                label = { Text("Kilo (kg)", fontSize = 10.sp) },
                placeholder = { Text("0") }
            )

            // RPE
            OutlinedTextField(
                value = if (rpe > 0) rpe.toString() else "",
                onValueChange = { rpe = it.toDoubleOrNull() ?: 0.0 },
                modifier = Modifier.width(60.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = VisualTransformation.None,
                singleLine = true,
                label = { Text("RPE", fontSize = 10.sp) },
                placeholder = { Text("-") }
            )

            // Rest timer indicator
            if (set.restTimeSeconds > 0 && !isCompleted) {
                RestTimerIndicator(set = set)
            }

            // Complete button
            if (!isCompleted) {
                Button(
                    onClick = { onClick(set.setNumber, weight, rpe) },
                    modifier = Modifier.width(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = GymFlowTheme.colorScheme.primary,
                        contentColor = GymFlowTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Check,
                        contentDescription = "Tamamla",
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                // Completed indicator
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .background(GymFlowTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Check,
                        contentDescription = "Tamamlandı",
                        tint = GymFlowTheme.colorScheme.onPrimary,
                        modifier = Modifier.align(Alignment.Center).size(20.dp)
                    )
                }
            }

            // Remove button
            if (set.setNumber > 1) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                        contentDescription = "Seti Sil",
                        tint = GymFlowTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun RestTimerIndicator(set: Set) {
    var remainingSeconds by remember { mutableStateOf(set.restTimeSeconds) }
    var isRunning by remember { mutableStateOf(false) }

    val progress = if (set.restTimeSeconds > 0) 1f - remainingSeconds.toFloat() / set.restTimeSeconds else 1f

    Column(
        modifier = Modifier.width(48.dp),
        horizontalAlignment = Alignment.CenterHorizontals
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.size(36.dp)) {
                val center = size.center
                val radius = 14f
                val strokeWidth = 4f

                // Background circle
                drawCircle(
                    color = GymFlowTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                    center = center,
                    radius = radius,
                    style = androidx.compose.ui.graphics.DrawingStyle.Stroke(strokeWidth)
                )

                // Progress circle
                val sweepAngle = 360f * progress
                drawArc(
                    color = GymFlowTheme.colorScheme.primary,
                    center = center,
                    radius = radius,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.DrawingStyle.Stroke(strokeWidth)
                )
            }

            if (isRunning) {
                Text(
                    text = "${remainingSeconds}s",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onSurface
                )
            }
        }

        // Start/Stop timer button
        Button(
            onClick = { isRunning = !isRunning },
            modifier = Modifier.height(28.dp).fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = if (isRunning) GymFlowTheme.colorScheme.error else GymFlowTheme.colorScheme.primary,
                contentColor = GymFlowTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(text = if (isRunning) "Durdur" : "Başlat", fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// Rest timer logic would be in a separate ViewModel/Service
// This is a simplified UI component