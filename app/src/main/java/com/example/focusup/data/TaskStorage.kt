package com.example.focusup.data

import android.content.Context
import com.example.focusup.data.db.AppDatabase
import java.util.Calendar

/**
 * Punto de acceso a las tareas. Antes serializaba una lista completa a JSON
 * en SharedPreferences en cada operacion; ahora delega en Room (SQLite real),
 * con consultas independientes por operacion.
 *
 * Se mantienen exactamente las mismas firmas publicas que tenia la version
 * anterior para que ninguna Activity necesite cambiar.
 */
object TaskStorage {

    private fun dao(context: Context) = AppDatabase.getInstance(context).taskDao()

    fun getTasks(context: Context): MutableList<Task> =
        dao(context).getAll().toMutableList()

    fun addTask(context: Context, task: Task) {
        dao(context).insert(task)
    }

    fun updateTask(context: Context, updated: Task) {
        val tasks = getTasks(context)
        val anterior = tasks.find { it.id == updated.id } ?: run {
            dao(context).insert(updated)
            return
        }
        val tareaFinal = if (updated.isDone && !anterior.isDone) {
            updated.copy(completedAtMillis = System.currentTimeMillis())
        } else if (!updated.isDone) {
            updated.copy(completedAtMillis = 0L)
        } else {
            updated
        }
        dao(context).update(tareaFinal)
    }

    fun deleteTask(context: Context, task: Task) {
        dao(context).delete(task)
    }

    fun getPendingCount(context: Context): Int = dao(context).getPendingCount()

    fun getCompletedCount(context: Context): Int = dao(context).getCompletedCount()

    fun getTasksForDay(context: Context, dayMillis: Long): List<Task> {
        val cal = Calendar.getInstance()
        cal.timeInMillis = dayMillis
        val targetDay = cal.get(Calendar.DAY_OF_YEAR)
        val targetYear = cal.get(Calendar.YEAR)

        return getTasks(context).filter { task ->
            if (task.deadlineMillis == 0L) return@filter false
            val taskCal = Calendar.getInstance()
            taskCal.timeInMillis = task.deadlineMillis
            taskCal.get(Calendar.DAY_OF_YEAR) == targetDay &&
                taskCal.get(Calendar.YEAR) == targetYear
        }
    }

    private fun inicioSemanaActual(): Long {
        val cal = Calendar.getInstance()
        val diaSemana = cal.get(Calendar.DAY_OF_WEEK)
        val diasARetroceder = if (diaSemana == Calendar.SUNDAY) 6 else diaSemana - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_YEAR, -diasARetroceder)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun inicioMesActual(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getCompletedCountForPeriod(context: Context, period: PomodoroStorage.Period): Int {
        val completadas = getTasks(context).filter { it.isDone && it.completedAtMillis > 0 }
        return when (period) {
            PomodoroStorage.Period.WEEK -> completadas.count { it.completedAtMillis >= inicioSemanaActual() }
            PomodoroStorage.Period.MONTH -> completadas.count { it.completedAtMillis >= inicioMesActual() }
            PomodoroStorage.Period.ALL -> completadas.size
        }
    }
}
