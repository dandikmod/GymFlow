package com.gymflow.app.presentation.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gymflow.app.presentation.navigation.NavigationGraph.Composable
import com.gymflow.app.presentation.navigation.NavigationRoutes
import com.gymflow.app.presentation.navigation.AppNavHost
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.splash.SplashViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val splashViewModel: SplashViewModel by hiltViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GymFlowTheme {
                val navigateToMain by splashViewModel.navigateToMain.collectAsStateWithLifecycle()
                val navigateToOnboarding by splashViewModel.navigateToOnboarding.collectAsStateWithLifecycle()
                val isLoading by splashViewModel.isLoading.collectAsStateWithLifecycle()

                val navController = rememberNavController()
                AppNavHost(navController)
            }
        }
    }
}