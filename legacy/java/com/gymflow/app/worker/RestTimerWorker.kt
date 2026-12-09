package com.gymflow.app.worker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gymflow.app.R
import kotlinx.coroutines.delay

class RestTimerWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "rest_timer_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_SECONDS = "seconds"
        const val EXTRA_EXERCISE_NAME = "exercise_name"
        const val EXTRA_SET_NUMBER = "set_number"
    }

    override suspend fun doWork(): Result {
        val seconds = inputData.getInt(EXTRA_SECONDS, 0)
        val exerciseName = inputData.getString(EXTRA_EXERCISE_NAME) ?: ""
        val setNumber = inputData.getInt(EXTRA_SET_NUMBER, 0)

        if (seconds <= 0) {
            return Result.success()
        }

        createNotificationChannel()

        var remaining = seconds
        while (remaining > 0 && !isStopped) {
            updateNotification(remaining, exerciseName, setNumber)
            delay(1000)
            remaining--
        }

        // Final notification
        if (!isStopped) {
            showCompletionNotification(exerciseName, setNumber)
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Dinlenme Sayacı",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Antrenman setleri arası dinlenme süreleri"
                enableVibration(false)
                setShowBadge(false)
            }
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(seconds: Int, exerciseName: String, setNumber: Int) {
        val minutes = seconds / 60
        val secs = seconds % 60
        val timeText = if (minutes > 0) "$minutes:$secs" else "${secs}s"

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_splash_logo)
            .setContentTitle("Dinlenme Sayacı")
            .setContentText("$exerciseName - Set ${setNumber + 1}: $timeText kaldı")
            .setProgress(seconds, seconds, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    private fun showCompletionNotification(exerciseName: String, setNumber: Int) {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_splash_logo)
            .setContentTitle("Dinlenme Bitti!")
            .setContentText("$exerciseName - Set ${setNumber + 1} için hazırsınız")
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }
}

class WorkoutReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "workout_reminder_channel"
        const val NOTIFICATION_ID = 1002
    }

    override suspend fun doWork(): Result {
        createNotificationChannel()

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_splash_logo)
            .setContentTitle("Antrenman Zamanı!")
            .setContentText("Bugün planlı antrenmanınız var. Hadi başlayalım! 💪")
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Antrenman Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Günlük antrenman hatırlatmaları"
                enableVibration(true)
                setShowBadge(true)
            }
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}