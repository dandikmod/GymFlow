package com.gymflow.app

import android.app.Application
import android.content.Context
import com.gymflow.app.data.ExerciseSeeder
import com.gymflow.app.data.GymFlowDatabase
import com.gymflow.app.data.GymRepository
import com.gymflow.app.data.NutritionRepository
import com.gymflow.app.data.NutritionSeeder
import com.gymflow.app.data.SettingsStore
import com.gymflow.app.domain.ProgramGenerator
import com.gymflow.app.notifications.ReminderScheduler
import com.gymflow.app.notifications.createNotificationChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GymFlowApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels(this)
        container.scope.launch {
            val settings = container.settingsStore.settings.first()
            ReminderScheduler.schedule(
                this@GymFlowApplication,
                settings.reminderHour,
                settings.reminderMinute,
                settings.notificationsEnabled
            )
        }
    }
}

class AppContainer(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database: GymFlowDatabase = GymFlowDatabase.create(context)
    val settingsStore = SettingsStore(context)
    val repository = GymRepository(database, settingsStore)
    val nutritionRepository = NutritionRepository(database)
    val generator = ProgramGenerator()

    private val seedJob = scope.async {
        ExerciseSeeder.seedIfNeeded(context, database)
        NutritionSeeder.seedIfNeeded(context, database)
    }

    /** Waits until the bundled exercise library is available. */
    suspend fun awaitSeeded() {
        seedJob.await()
    }
}
