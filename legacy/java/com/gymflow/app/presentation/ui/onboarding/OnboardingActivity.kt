package com.gymflow.app.presentation.ui.onboarding

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import kotlinx.coroutines.launch

class OnboardingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GymFlowTheme {
                OnboardingScreen(
                    onComplete = {
                        // Navigation handled by navigation graph
                    }
                )
            }
        }
    }
}