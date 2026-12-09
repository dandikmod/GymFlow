package com.gymflow.app.timer

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.gymflow.app.MainActivity
import com.gymflow.app.R
import com.gymflow.app.notifications.NOTIFICATION_REST_DONE
import com.gymflow.app.notifications.NOTIFICATION_REST_TIMER
import com.gymflow.app.notifications.Channels
import com.gymflow.app.notifications.showRestFinished

/**
 * Counts down a rest period. The countdown is based on an absolute end time so
 * it stays correct while the app is in the background or the screen is locked.
 */
class RestTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var endAt: Long = 0L
    private var durationSeconds: Int = 0
    private var vibrate: Boolean = true
    private var finished = false

    private val ticker = object : Runnable {
        override fun run() {
            if (finished) return
            if (System.currentTimeMillis() >= endAt) {
                finishTimer()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        endAt = intent?.getLongExtra(EXTRA_END_AT, 0L) ?: 0L
        durationSeconds = intent?.getIntExtra(EXTRA_DURATION, 0) ?: 0
        vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true
        if (endAt <= System.currentTimeMillis()) {
            stopSelf()
            return START_NOT_STICKY
        }
        finished = false
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_REST_TIMER,
            buildNotification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
        )
        handler.removeCallbacks(ticker)
        handler.post(ticker)
        return START_NOT_STICKY
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this,
            101,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_ROUTE, "workout")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this,
            102,
            Intent(this, RestTimerService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, Channels.REST_TIMER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Dinlenme / Rest")
            .setContentText("Sıradaki set için hazırlan / Get ready for the next set")
            .setContentIntent(open)
            .addAction(0, "Bitir / Skip", stop)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setWhen(endAt)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .build()
    }

    private fun finishTimer() {
        finished = true
        handler.removeCallbacks(ticker)
        showRestFinished(this, vibrate)
        NotificationManagerCompat.from(this).cancel(NOTIFICATION_REST_TIMER)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.gymflow.app.STOP_REST_TIMER"
        const val EXTRA_END_AT = "end_at"
        const val EXTRA_DURATION = "duration"
        const val EXTRA_VIBRATE = "vibrate"

        fun start(context: Context, endAt: Long, durationSeconds: Int, vibrate: Boolean) {
            if (endAt <= System.currentTimeMillis()) return
            val intent = Intent(context, RestTimerService::class.java).apply {
                putExtra(EXTRA_END_AT, endAt)
                putExtra(EXTRA_DURATION, durationSeconds)
                putExtra(EXTRA_VIBRATE, vibrate)
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, RestTimerService::class.java))
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_REST_TIMER)
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_REST_DONE)
        }
    }
}
