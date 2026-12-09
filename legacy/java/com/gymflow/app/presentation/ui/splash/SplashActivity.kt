package com.gymflow.app.presentation.ui.splash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GymFlowTheme {
                SplashScreen(
                    onNavigateToOnboarding = {
                        // Navigation is handled by the navigation graph
                    }
                )
            }
        }
    }
}