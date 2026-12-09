package com.gymflow.app.presentation.ui.splash

import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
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
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val navigateToOnboarding by viewModel.navigateToOnboarding.collectAsStateWithLifecycle()
    val navigateToMain by viewModel.navigateToMain.collectAsStateWithLifecycle()

    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )

    val animatedRotation by animateFloatAsState(
        targetValue = 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    if (navigateToOnboarding) {
        onNavigateToOnboarding()
        return
    }

    if (navigateToMain) {
        // Navigation handled by MainActivity
        return
    }

    GymFlowTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = animatedScale
                        scaleY = animatedScale
                        rotationZ = animatedRotation
                    }
            ) {
                // App Logo/Icon
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Placeholder for logo - would be an actual image in production
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(120.dp)) {
                        val center = size.center
                        val radius = 50f
                        drawCircle(
                            color = Color(0xFF4CAF7A),
                            center = center,
                            radius = radius
                        )
                        drawCircle(
                            color = Color.White,
                            center = center,
                            radius = radius * 0.6f,
                            style = androidx.compose.ui.graphics.DrawingStyle.Stroke(8f)
                        )
                        // Draw dumbbell icon
                        drawLine(
                            color = Color(0xFF4CAF7A),
                            start = androidx.compose.ui.geometry.Offset(center.x - 25f, center.y),
                            end = androidx.compose.ui.geometry.Offset(center.x + 25f, center.y),
                            strokeWidth = 6f
                        )
                        drawCircle(
                            color = Color(0xFF4CAF7A),
                            center = androidx.compose.ui.geometry.Offset(center.x - 30f, center.y),
                            radius = 12f
                        )
                        drawCircle(
                            color = Color(0xFF4CAF7A),
                            center = androidx.compose.ui.geometry.Offset(center.x + 30f, center.y),
                            radius = 12f
                        )
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "GymFlow",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121)
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Akıllı Antrenman Asistanınız",
                    fontSize = 16.sp,
                    color = Color(0xFF757575)
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(48.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = Color(0xFF4CAF7A),
                        strokeWidth = 4.dp
                    )
                }
            }
        }
    }
}