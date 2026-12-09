package com.gymflow.app.backup

import android.app.backup.BackupAgentHelper
import android.app.backup.SharedPreferencesBackupHelper
import android.content.Context

class GymFlowBackupAgent : BackupAgentHelper() {

    override fun onCreate() {
        super.onCreate()
        // Backup DataStore preferences
        val helper = SharedPreferencesBackupHelper(this, "gymflow_preferences")
        addHelper("preferences", helper)
    }
}