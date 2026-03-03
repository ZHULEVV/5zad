package com.example.a5zad

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TimerService : Service() {

    private var seconds = 0
    private var timerJob: Job? = null
    private lateinit var notificationManager: NotificationManager

    companion object {
        const val CHANNEL_ID = "timer_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_TICK = "com.example.a5zad.TICK"
        const val EXTRA_SECONDS = "seconds"
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        seconds = 0
        startForeground(NOTIFICATION_ID, buildNotification(seconds))
        timerJob = CoroutineScope(Dispatchers.Default).launch {
            while (true) {
                delay(1000)
                seconds++
                updateNotification(seconds)
                sendTickBroadcast(seconds)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        timerJob?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Таймер",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)
    }

    private fun buildNotification(sec: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Счётчик времени")
            .setContentText("Прошло $sec секунд")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification(sec: Int) {
        notificationManager.notify(NOTIFICATION_ID, buildNotification(sec))
    }

    private fun sendTickBroadcast(sec: Int) {
        val intent = Intent(ACTION_TICK).apply {
            putExtra(EXTRA_SECONDS, sec)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }
}