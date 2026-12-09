package com.gymflow.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

object ReminderScheduler {

    fun schedule(context: Context, hour: Int, minute: Int, enabled: Boolean) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
        }
        val pending = PendingIntent.getBroadcast(
            context,
            900,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }

        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    next.timeInMillis,
                    pending
                )
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, next.timeInMillis, pending)
            }
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val app = context.applicationContext as? com.gymflow.app.GymFlowApplication
            if (app == null) {
                pendingResult.finish()
                return
            }
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    var hour = 19
                    var minute = 0
                    var enabled = true
                    app.container.settingsStore.settings.firstOrNull()?.let { settings ->
                        hour = settings.reminderHour
                        minute = settings.reminderMinute
                        enabled = settings.notificationsEnabled
                    }
                    ReminderScheduler.schedule(app, hour, minute, enabled)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }
        showWorkoutReminder(context)
        val pendingResult = goAsync()
        val app = context.applicationContext as? com.gymflow.app.GymFlowApplication
        if (app == null) {
            pendingResult.finish()
            return
        }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                app.container.settingsStore.settings.firstOrNull()?.let { settings ->
                    ReminderScheduler.schedule(
                        context,
                        settings.reminderHour,
                        settings.reminderMinute,
                        settings.notificationsEnabled
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "com.gymflow.app.REMIND"
    }
}
