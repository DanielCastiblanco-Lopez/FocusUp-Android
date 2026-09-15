package com.example.focusup

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * Programa, con AlarmManager, el aviso de "tu Pomodoro termino" para que
 * suene incluso si el usuario cierra la app o el sistema mata el proceso.
 * Antes, si la Activity se destruia, el CountDownTimer local se cancelaba
 * con ella (ver onDestroy de PomodoroActivity) y el aviso solo aparecia si
 * el usuario volvia a abrir la pantalla del Pomodoro.
 *
 * Usamos setAndAllowWhileIdle (NO setExactAndAllowWhileIdle): para un aviso
 * de "termino tu sesion de estudio" no necesitamos precision al segundo, y
 * asi evitamos pedirle al usuario el permiso especial de alarmas exactas
 * (SCHEDULE_EXACT_ALARM), que en Android 12+ solo se puede conceder desde
 * los ajustes del sistema.
 */
object PomodoroAlarmScheduler {

    private const val REQUEST_CODE = 42

    private fun buildPendingIntent(context: Context, totalMillis: Long, taskName: String): PendingIntent {
        val intent = Intent(context, PomodoroAlarmReceiver::class.java).apply {
            putExtra(PomodoroAlarmReceiver.EXTRA_TOTAL_MILLIS, totalMillis)
            putExtra(PomodoroAlarmReceiver.EXTRA_TASK_NAME, taskName)
        }
        // Los extras no forman parte de la igualdad de un PendingIntent (solo
        // accion/componente/datos/categoria + request code), asi que el mismo
        // request code siempre apunta al mismo PendingIntent para poder
        // actualizarlo o cancelarlo.
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, triggerAtMillis: Long, totalMillis: Long, taskName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, totalMillis, taskName)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context, 0L, ""))
    }
}
