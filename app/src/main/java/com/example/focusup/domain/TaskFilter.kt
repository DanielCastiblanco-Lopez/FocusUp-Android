package com.example.focusup.domain

import com.example.focusup.data.Task

/**
 * Filtro de la lista de tareas ("Todas", "Pendientes", "Completadas") y
 * conteo de tareas completadas por periodo. Logica pura, probada con JUnit.
 */
object TaskFilter {

    const val ALL = "Todas"
    const val PENDING = "Pendientes"
    const val COMPLETED = "Completadas"

    fun apply(tasks: List<Task>, filter: String): List<Task> = when (filter) {
        PENDING -> tasks.filter { !it.isDone }
        COMPLETED -> tasks.filter { it.isDone }
        else -> tasks
    }

    /** Tareas completadas con fecha de cierre registrada desde [fromMillis] (inclusive). */
    fun completedSince(tasks: List<Task>, fromMillis: Long): Int =
        tasks.count { it.isDone && it.completedAtMillis > 0 && it.completedAtMillis >= fromMillis }
}
