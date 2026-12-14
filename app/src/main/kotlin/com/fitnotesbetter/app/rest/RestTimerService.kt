package com.fitnotesbetter.app.rest

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

/**
 * Keeps the rest countdown visible in the notification shade while the app is in the background.
 * The notification uses a native countdown chronometer, so it ticks without updates from the app.
 * When the rest ends, a separate notification says so and the service stops.
 */
class RestTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val finish = Runnable { onRestOver() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopTimer()
            ACTION_START -> startTimer(intent.getIntExtra(EXTRA_SECONDS, 0))
            else -> stopTimer()
        }
        return START_NOT_STICKY
    }

    private fun startTimer(seconds: Int) {
        if (seconds !in 1..MAX_SECONDS) {
            stopTimer()
            return
        }
        createChannels()
        val endAtMillis = System.currentTimeMillis() + seconds * 1000L
        // The 2-argument form uses the service's manifest foreground type, which is special use.
        startForeground(NOTIFICATION_ID, runningNotification(endAtMillis))
        handler.removeCallbacks(finish)
        handler.postDelayed(finish, seconds * 1000L)
    }

    private fun onRestOver() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(DONE_NOTIFICATION_ID, NotificationCompat.Builder(this, CHANNEL_DONE)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Rest over")
            .setContentText("Time for your next set.")
            .setAutoCancel(true)
            .build())
        stopTimer()
    }

    private fun stopTimer() {
        handler.removeCallbacks(finish)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun runningNotification(endAtMillis: Long): Notification =
        NotificationCompat.Builder(this, CHANNEL_RUNNING)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Resting")
            .setWhen(endAtMillis)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()

    private fun createChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_RUNNING, "Rest timer", NotificationManager.IMPORTANCE_LOW)
                .apply { description = "Countdown between sets" },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, "Rest finished", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Alert when a rest ends" },
        )
    }

    override fun onDestroy() {
        handler.removeCallbacks(finish)
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.fitnotesbetter.app.rest.START"
        const val ACTION_STOP = "com.fitnotesbetter.app.rest.STOP"
        const val EXTRA_SECONDS = "seconds"
        private const val CHANNEL_RUNNING = "rest_running"
        private const val CHANNEL_DONE = "rest_done"
        private const val NOTIFICATION_ID = 4101
        private const val DONE_NOTIFICATION_ID = 4102
        private const val MAX_SECONDS = 1800

        /** Shows the countdown. Safe to call on any API level; the notification needs the notification permission on 33 and later. */
        fun start(context: Context, seconds: Int) {
            val intent = Intent(context, RestTimerService::class.java)
                .setAction(ACTION_START).putExtra(EXTRA_SECONDS, seconds)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, RestTimerService::class.java).setAction(ACTION_STOP))
        }
    }
}
