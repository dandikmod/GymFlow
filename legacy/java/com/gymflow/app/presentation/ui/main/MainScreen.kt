package com.gymflow.app.presentation.ui.main

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentDestination
import androidx.navigation.compose.rememberNavController
import com.gymflow.app.presentation.navigation.NavigationRoutes
import com.gymflow.app.presentation.ui.calendar.CalendarScreen
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.exercises.ExercisesScreen
import com.gymflow.app.presentation.ui.home.HomeScreen
import com.gymflow.app.presentation.ui.profile.ProfileScreen
import com.gymflow.app.presentation.ui.program.ProgramsScreen
import com.gymflow.app.presentation.ui.statistics.StatisticsScreen
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun MainScreen(
    navController: androidx.navigation.NavHostController = rememberNavController()
) {
    val items = listOf(
        NavigationItem(NavigationRoutes.MAIN_HOME, "Ana Sayfa", androidx.compose.material.icons.Icons.Default.Home),
        NavigationItem(NavigationRoutes.MAIN_PROGRAM, "Programım", androidx.compose.material.icons.Icons.Default.FitnessCenter),
        NavigationItem(NavigationRoutes.MAIN_EXERCISES, "Egzersizler", androidx.compose.material.icons.Icons.Default.ListAlt),
        NavigationItem(NavigationRoutes.MAIN_STATISTICS, "İstatistikler", androidx.compose.material.icons.Icons.Default.BarChart),
        NavigationItem(NavigationRoutes.MAIN_PROFILE, "Profil", androidx.compose.material.icons.Icons.Default.Person)
    )

    val selectedItem by remember { mutableStateOf(0) }

    NavHost(navController, NavigationRoutes.MAIN_HOME) {
        composable(NavigationRoutes.MAIN_HOME) {
            HomeScreen(onNavigateToWorkout = { programId, dayId ->
                navController.navigate("${NavigationRoutes.WORKOUT}/$programId/$dayId")
            })
        }
        composable(NavigationRoutes.MAIN_PROGRAM) {
            ProgramsScreen(onNavigateToWorkout = { programId, dayId ->
                navController.navigate("${NavigationRoutes.WORKOUT}/$programId/$dayId")
            })
        }
        composable(NavigationRoutes.MAIN_EXERCISES) {
            ExercisesScreen()
        }
        composable(NavigationRoutes.MAIN_STATISTICS) {
            StatisticsScreen()
        }
        composable(NavigationRoutes.MAIN_PROFILE) {
            ProfileScreen()
        }
    }

    // Bottom Navigation
    BottomNavigation(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        backgroundColor = GymFlowTheme.colorScheme.surface,
        contentColor = GymFlowTheme.colorScheme.onSurface
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = selectedItem == index
            val animatedScale by androidx.compose.animation.animateFloatAsState(
                targetValue = if (isSelected) 1.15f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )

            BottomNavigationItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier
                            .graphicsLayer { scaleX = animatedScale; scaleY = animatedScale }
                            .size(24.dp)
                    )
                },
                label = { Text(text = item.label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                selected = isSelected,
                onClick = { selectedItem = index },
                selectedContentColor = GymFlowTheme.colorScheme.primary,
                unselectedContentColor = GymFlowTheme.colorScheme.onSurfaceVariant,
                alwaysShowLabel = true
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

object NavigationRoutes {
    const val MAIN_HOME = "main_home"
    const val MAIN_PROGRAM = "main_program"
    const val MAIN_EXERCISES = "main_exercises"
    const val MAIN_STATISTICS = "main_statistics"
    const val MAIN_PROFILE = "main_profile"
}