package com.gymflow.app.di

import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.components.ApplicationComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp
@Singleton
class HiltEntryPoint @Inject constructor() {
    // Hilt entry point - WorkManager is configured in GymFlowApplication
}