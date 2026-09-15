package com.example.focusup

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * Canal de notificaciones del Pomodoro, compartido entre PomodoroActivity
 * (cuando la sesion termina con la app abierta) y PomodoroAlarmReceiver
 * (cuando termina con la app cerrada). Antes esta creacion de canal estaba
 * duplicada solo dentro de la Activity.
 */
object PomodoroNotifications {

    const val CHANNEL_ID = "focusup_pomodoro_channel"
    const val NOTIFICATION_ID = 1

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pomodoro",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Notificaciones del temporizador Pomodoro"
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
