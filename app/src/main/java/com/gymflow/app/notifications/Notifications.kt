package com.gymflow.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.gymflow.app.MainActivity
import com.gymflow.app.R

object Channels {
    const val REST_TIMER = "rest_timer"
    const val REST_DONE = "rest_done"
    const val REMINDER = "workout_reminder"
}

fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return

    val rest = NotificationChannel(
        Channels.REST_TIMER,
        "Dinlenme Sayacı / Rest Timer",
        NotificationManager.IMPORTANCE_LOW
    ).apply {
        description = "Çalışan dinlenme sayacı / Running rest timer"
        setShowBadge(false)
        enableVibration(false)
    }

    val done = NotificationChannel(
        Channels.REST_DONE,
        "Dinlenme Bitti / Rest Finished",
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        description = "Dinlenme süresi tamamlandığında bildirim / Alert when rest is over"
        enableVibration(true)
        vibrationPattern = longArrayOf(0, 250, 120, 250)
    }

    val reminder = NotificationChannel(
        Channels.REMINDER,
        "Antrenman Hatırlatması / Workout Reminder",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Planlanan antrenman günleri için nazik hatırlatma / Gentle reminder on planned workout days"
    }

    manager.createNotificationChannels(listOf(rest, done, reminder))
}

fun openAppIntent(context: Context, extraRoute: String? = null): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        extraRoute?.let { putExtra(MainActivity.EXTRA_ROUTE, it) }
    }
    return PendingIntent.getActivity(
        context,
        100,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

@Suppress("MissingPermission")
fun showRestFinished(context: Context, vibrate: Boolean) {
    if (!hasNotificationPermission(context)) return
    val notification = NotificationCompat.Builder(context, Channels.REST_DONE)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Dinlenme bitti / Rest complete")
        .setContentText("Sıradaki sete hazırsın. / Ready for your next set.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(openAppIntent(context, "workout"))
        .setVibrate(if (vibrate) longArrayOf(0, 250, 120, 250) else longArrayOf(0))
        .build()
    runCatching {
        NotificationManagerCompat.from(context).notify(NOTIFICATION_REST_DONE, notification)
    }
}

@Suppress("MissingPermission")
fun showWorkoutReminder(context: Context) {
    if (!hasNotificationPermission(context)) return
    val notification = NotificationCompat.Builder(context, Channels.REMINDER)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("Antrenman zamanı / Time to move")
        .setContentText("Bugünkü planını tamamlamak için birkaç dakika ayır. / A few minutes for today's plan.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .setContentIntent(openAppIntent(context))
        .build()
    runCatching {
        NotificationManagerCompat.from(context).notify(NOTIFICATION_REMINDER, notification)
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.POST_NOTIFICATIONS
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
}

const val NOTIFICATION_REST_DONE = 2001
const val NOTIFICATION_REMINDER = 2002
const val NOTIFICATION_REST_TIMER = 2003
