package com.example.focusup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.focusup.data.PomodoroSession
import com.example.focusup.data.PomodoroState
import com.example.focusup.data.PomodoroStorage
import com.example.focusup.data.StreakStorage
import java.util.Calendar

/**
 * Se dispara con AlarmManager cuando termina una sesion Pomodoro, la tenga
 * abierta el usuario o no. Antes, cerrar la app durante una sesion podia
 * hacer que la notificacion final y el guardado de la sesion no ocurrieran
 * nunca (o solo al reabrir la app, si el usuario se acordaba de hacerlo).
 */
class PomodoroAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_TOTAL_MILLIS = "extra_total_millis"
        const val EXTRA_TASK_NAME = "extra_task_name"
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Si el usuario ya reabrio la app y pauso/reinicio la sesion antes de
        // que sonara esta alarma, PomodoroState ya no estara "corriendo" (y
        // la alarma ya deberia haberse cancelado desde la Activity). Esta
        // comprobacion es una segunda red de seguridad para no guardar ni
        // notificar una sesion que el usuario ya cambio.
        val estadoActual = PomodoroState.load(context)
        if (!estadoActual.isRunning && !estadoActual.alreadyFinished) return

        val totalMillisFromAlarm = intent.getLongExtra(EXTRA_TOTAL_MILLIS, 0L)
        val totalMillis = if (totalMillisFromAlarm > 0) totalMillisFromAlarm else estadoActual.totalMillis
        val taskName = (intent.getStringExtra(EXTRA_TASK_NAME) ?: estadoActual.taskName)
            .ifEmpty { "Sesion libre" }

        guardarSesionCompletada(context, totalMillis, taskName)
        mostrarNotificacionFin(context)
        PomodoroState.clear(context)
    }

    private fun guardarSesionCompletada(context: Context, totalMillis: Long, taskName: String) {
        val minutosCompletados = (totalMillis / 1000 / 60).toInt()
        val calendar = Calendar.getInstance()
        PomodoroStorage.addSession(
            context,
            PomodoroSession(
                taskName = taskName,
                minutes = minutosCompletados,
                dateLabel = "",
                dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            )
        )
        StreakStorage.markActiveToday(context)
    }

    private fun mostrarNotificacionFin(context: Context) {
        PomodoroNotifications.createChannel(context)

        val builder = NotificationCompat.Builder(context, PomodoroNotifications.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("FocusUp")
            .setContentText("Tu sesion Pomodoro ha terminado!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val manager = NotificationManagerCompat.from(context)
        if (Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(PomodoroNotifications.NOTIFICATION_ID, builder.build())
        }
    }
}
