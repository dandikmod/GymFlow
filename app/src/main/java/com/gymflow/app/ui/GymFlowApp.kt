package com.gymflow.app.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.AppTheme
import com.gymflow.app.ui.screens.CalendarScreen
import com.gymflow.app.ui.screens.ExerciseDetailScreen
import com.gymflow.app.ui.screens.ExercisesScreen
import com.gymflow.app.ui.screens.HomeScreen
import com.gymflow.app.ui.screens.OnboardingScreen
import com.gymflow.app.ui.screens.ProfileScreen
import com.gymflow.app.ui.screens.ProgramScreen
import com.gymflow.app.ui.screens.StatsScreen
import com.gymflow.app.ui.screens.WorkoutScreen
import com.gymflow.app.ui.screens.nutrition.NutritionScreen
import com.gymflow.app.ui.theme.GymFlowTheme
import com.gymflow.app.ui.theme.SageDeep
import com.gymflow.app.ui.viewmodel.CalendarViewModel
import com.gymflow.app.ui.viewmodel.ExerciseDetailViewModel
import com.gymflow.app.ui.viewmodel.ExercisesViewModel
import com.gymflow.app.ui.viewmodel.HomeViewModel
import com.gymflow.app.ui.viewmodel.NutritionViewModel
import com.gymflow.app.ui.viewmodel.OnboardingViewModel
import com.gymflow.app.ui.viewmodel.ProfileViewModel
import com.gymflow.app.ui.viewmodel.ProgramViewModel
import com.gymflow.app.ui.viewmodel.StatsViewModel
import com.gymflow.app.ui.viewmodel.WorkoutViewModel
import com.gymflow.app.ui.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.map

private enum class Tab(val icon: ImageVector, val tr: String, val en: String) {
    HOME(Icons.Rounded.Home, "Ana Sayfa", "Home"),
    PROGRAM(Icons.AutoMirrored.Rounded.EventNote, "Program", "Plan"),
    EXERCISES(Icons.Rounded.FitnessCenter, "Egzersizler", "Exercises"),
    NUTRITION(Icons.Rounded.Restaurant, "Beslenme", "Nutrition"),
    STATS(Icons.Rounded.Insights, "İstatistik", "Stats"),
    PROFILE(Icons.Rounded.Person, "Profil", "Profile")
}

@Composable
fun GymFlowApp(container: AppContainer, initialRoute: String? = null) {
    val settings by container.repository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val onboardingDone by remember(container) {
        container.repository.profile.map { profile -> profile?.onboardingDone == true }
    }.collectAsStateWithLifecycle(initialValue = null)

    val language = settings.language
    val dark = when (settings.theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    GymFlowTheme(darkTheme = dark) {
        CompositionLocalProvider(LocalLanguage provides language) {
            StatusBarTint(dark)
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                var forceOnboarding by rememberSaveable { mutableStateOf(false) }
                val showOnboarding = forceOnboarding || onboardingDone == false

                when {
                    onboardingDone == null && !forceOnboarding -> LoadingScreen()
                    showOnboarding -> {
                        val vm: OnboardingViewModel = viewModel(
                            factory = viewModelFactory { OnboardingViewModel(container) }
                        )
                        NotificationPermissionPrompt()
                        OnboardingScreen(
                            viewModel = vm,
                            onFinished = { forceOnboarding = false }
                        )
                    }
                    else -> MainRoot(
                        container = container,
                        initialRoute = initialRoute,
                        onRestartOnboarding = { forceOnboarding = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainRoot(
    container: AppContainer,
    initialRoute: String?,
    onRestartOnboarding: () -> Unit
) {
    val nav = rememberNavController()
    LaunchedEffect(initialRoute) {
        if (initialRoute == "workout") {
            nav.navigate("workout") { launchSingleTop = true }
        }
    }
    NavHost(navController = nav, startDestination = "tabs") {
        composable("tabs") {
            MainTabs(
                container = container,
                onOpenExercise = { id -> nav.navigate("exercise/$id") },
                onStartWorkout = { nav.navigate("workout") { launchSingleTop = true } },
                onOpenCalendar = { nav.navigate("calendar") },
                onOpenWorkout = { nav.navigate("workout") { launchSingleTop = true } },
                onRestartOnboarding = onRestartOnboarding
            )
        }
        composable("exercise/{exerciseId}") { entry ->
            val exerciseId = entry.arguments?.getString("exerciseId").orEmpty()
            val vm: ExerciseDetailViewModel = viewModel(
                factory = viewModelFactory { ExerciseDetailViewModel(container, exerciseId) }
            )
            ExerciseDetailScreen(
                viewModel = vm,
                onBack = { nav.popBackStack() },
                onOpenExercise = { id -> nav.navigate("exercise/$id") },
                onStartWorkout = { nav.navigate("workout") { launchSingleTop = true } }
            )
        }
        composable("workout") {
            val app = LocalContext.current.applicationContext as android.app.Application
            val vm: WorkoutViewModel = viewModel(
                factory = viewModelFactory {
                    WorkoutViewModel(app = app, container = container)
                }
            )
            WorkoutScreen(
                viewModel = vm,
                onBack = {
                    if (!nav.popBackStack()) nav.navigate("tabs")
                },
                onFinished = {
                    if (!nav.popBackStack()) nav.navigate("tabs")
                }
            )
        }
        composable("calendar") {
            val vm: CalendarViewModel = viewModel(
                factory = viewModelFactory { CalendarViewModel(container) }
            )
            CalendarScreen(viewModel = vm, onBack = { nav.popBackStack() })
        }
    }
}

@Composable
private fun MainTabs(
    container: AppContainer,
    onOpenExercise: (String) -> Unit,
    onStartWorkout: (Long) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenWorkout: () -> Unit,
    onRestartOnboarding: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(0) }
    val language = LocalLanguage.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                Tab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = langText(language, tab.tr, tab.en)
                            )
                        },
                        label = {
                            Text(
                                langText(language, tab.tr, tab.en),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selected) {
                0 -> {
                    val vm: HomeViewModel = viewModel(
                        factory = viewModelFactory { HomeViewModel(container) }
                    )
                    HomeScreen(
                        viewModel = vm,
                        onStartWorkout = onStartWorkout,
                        onOpenExercise = onOpenExercise,
                        onOpenCalendar = onOpenCalendar,
                        onOpenProgram = { selected = 1 }
                    )
                }
                1 -> {
                    val vm: ProgramViewModel = viewModel(
                        factory = viewModelFactory { ProgramViewModel(container) }
                    )
                    ProgramScreen(viewModel = vm, onStartWorkout = onStartWorkout)
                }
                2 -> {
                    val vm: ExercisesViewModel = viewModel(
                        factory = viewModelFactory { ExercisesViewModel(container) }
                    )
                    ExercisesScreen(viewModel = vm, onOpenExercise = onOpenExercise)
                }
                3 -> {
                    val vm: NutritionViewModel = viewModel(
                        factory = viewModelFactory { NutritionViewModel(container) }
                    )
                    NutritionScreen(viewModel = vm)
                }
                4 -> {
                    val vm: StatsViewModel = viewModel(
                        factory = viewModelFactory { StatsViewModel(container) }
                    )
                    StatsScreen(viewModel = vm)
                }
                else -> {
                    val app = LocalContext.current.applicationContext as android.app.Application
                    val vm: ProfileViewModel = viewModel(
                        factory = viewModelFactory {
                            ProfileViewModel(app = app, container = container)
                        }
                    )
                    ProfileScreen(
                        viewModel = vm,
                        onOpenCalendar = onOpenCalendar,
                        onRestartOnboarding = onRestartOnboarding
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SageDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.SelfImprovement,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp
            )
        }
    }
}

@Composable
private fun StatusBarTint(dark: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity() ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun NotificationPermissionPrompt() {
    val context = LocalContext.current
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) return
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(granted) {
        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
