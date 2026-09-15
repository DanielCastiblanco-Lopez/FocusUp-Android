package com.example.focusup.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    // autoGenerate=true: Room asigna un id unico real al insertar (id = 0
    // significa "todavia sin id"). Antes se usaba System.currentTimeMillis()
    // como id, lo que podia colisionar si dos tareas se creaban en el mismo
    // milisegundo (por ejemplo, doble tap en "Guardar"): con
    // OnConflictStrategy.REPLACE eso pisaba una tarea sin ningun aviso.
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val deadline: String,        // texto mostrado, ej: "20 jun 2026"
    val deadlineMillis: Long = 0L,  // fecha real para comparar con el calendario
    val priority: String,        // "Alta", "Media" o "Baja"
    val isDone: Boolean = false,
    val completedAtMillis: Long = 0L,  // momento exacto en que se marco como completada
    val note: String = ""        // nota/contexto opcional sobre la tarea
)
