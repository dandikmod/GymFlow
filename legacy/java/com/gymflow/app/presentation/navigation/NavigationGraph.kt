package com.gymflow.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import com.gymflow.app.presentation.ui.common.LoadingOverlay
import com.gymflow.app.presentation.ui.exercises.ExerciseDetailScreen
import com.gymflow.app.presentation.ui.exercises.ExercisesScreen
import com.gymflow.app.presentation.ui.home.HomeScreen
import com.gymflow.app.presentation.ui.main.MainScreen
import com.gymflow.app.presentation.ui.onboarding.OnboardingScreen
import com.gymflow.app.presentation.ui.profile.ProfileScreen
import com.gymflow.app.presentation.ui.program.ProgramDetailScreen
import com.gymflow.app.presentation.ui.program.ProgramEditorScreen
import com.gymflow.app.presentation.ui.program.ProgramsScreen
import com.gymflow.app.presentation.ui.splash.SplashScreen
import com.gymflow.app.presentation.ui.statistics.StatisticsScreen
import com.gymflow.app.presentation.ui.workout.WorkoutScreen
import com.gymflow.app.presentation.ui.workout.WorkoutSummaryScreen
import dagger.hilt.android.AndroidEntryPoint

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = NavigationRoutes.SPLASH
) {
    NavHost(navController, startDestination) {
        composable(NavigationRoutes.SPLASH) {
            SplashScreen(onNavigateToOnboarding = {
                navController.navigate(NavigationRoutes.ONBOARDING) {
                    popUpTo(NavigationRoutes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(NavigationRoutes.ONBOARDING) {
            OnboardingScreen(onComplete = {
                navController.navigate(NavigationRoutes.MAIN) {
                    popUpTo(NavigationRoutes.ONBOARDING) { inclusive = true }
                }
            })
        }

        composable(NavigationRoutes.MAIN) {
            MainScreen(navController = navController)
        }

        composable(
            route = NavigationRoutes.EXERCISE_DETAIL,
            arguments = listOf(navArgument("exerciseId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val exerciseId = backStackEntry.getString()!!
            ExerciseDetailScreen(exerciseId = exerciseId)
        }

        composable(
            route = NavigationRoutes.WORKOUT,
            arguments = listOf(
                navArgument("programId") { type = androidx.navigation.NavType.LongType; defaultValue = "-1" },
                navArgument("programDayId") { type = androidx.navigation.NavType.LongType; defaultValue = "-1" }
            )
        ) { backStackEntry ->
            val programId = backStackEntry.getLong()
            val programDayId = backStackEntry.getLong()
            WorkoutScreen(
                programId = if (programId == -1L) null else programId,
                programDayId = if (programDayId == -1L) null else programDayId
            )
        }

        composable(
            route = NavigationRoutes.WORKOUT_SUMMARY,
            arguments = listOf(navArgument("workoutId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val workoutId = backStackEntry.getLong()
            WorkoutSummaryScreen(workoutId = workoutId)
        }

        composable(
            route = NavigationRoutes.PROGRAM_DETAIL,
            arguments = listOf(navArgument("programId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val programId = backStackEntry.getLong()
            ProgramDetailScreen(programId = programId)
        }

        composable(
            route = NavigationRoutes.PROGRAM_EDITOR,
            arguments = listOf(navArgument("programId") { type = androidx.navigation.NavType.LongType; defaultValue = "-1" })
        ) { backStackEntry ->
            val programId = backStackEntry.getLong()
            ProgramEditorScreen(programId = if (programId == -1L) null else programId)
        }
    }
}

object NavigationRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val WORKOUT = "workout/{programId}/{programDayId}"
    const val WORKOUT_SUMMARY = "workout_summary/{workoutId}"
    const val PROGRAM_DETAIL = "program_detail/{programId}"
    const val PROGRAM_EDITOR = "program_editor/{programId}"
}

@Composable
fun LoadingWrapper(
    isLoading: Boolean,
    content: @Composable () -> Unit
) {
    LoadingOverlay(isLoading, content = content)
}