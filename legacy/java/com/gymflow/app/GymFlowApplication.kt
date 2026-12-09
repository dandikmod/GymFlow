package com.gymflow.app

import android.app.Application
import androidx.room.Room
import androidx.work.Configuration
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import com.gymflow.app.data.database.AppDatabase
import com.gymflow.app.data.preferences.PreferencesRepository
import com.gymflow.app.di.AppModule
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class GymFlowApplication @Inject constructor(
    workerFactory: WorkerFactory
) : Application(), Configuration.Provider {

    companion object {
        @Volatile
        private var INSTANCE: GymFlowApplication? = null
        fun getInstance(): GymFlowApplication = INSTANCE!!
    }

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this

        // Initialize database
        AppDatabase.initialize(this)

        // Initialize preferences
        PreferencesRepository.initialize(this)

        // Initialize WorkManager with Hilt
        WorkManager.initialize(this, Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build())
    }

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    }
}