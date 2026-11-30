package com.example.focusup.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.focusup.data.db.AppDatabase
import com.example.focusup.data.db.TaskDao
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba real sobre una base de datos Room en memoria: antes del cambio a
 * Room esto no era posible probar de forma aislada (todo dependia de
 * SharedPreferences con Context real).
 */
@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: TaskDao

    @Before
    fun crearBaseDeDatosEnMemoria() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.taskDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    @Test
    fun insertarYLeerTarea_devuelveLaMismaTarea() {
        val tarea = Task(id = 1L, title = "Estudiar Room", deadline = "hoy", priority = "Alta")
        dao.insert(tarea)

        val todas = dao.getAll()

        assertEquals(1, todas.size)
        assertEquals("Estudiar Room", todas.first().title)
    }

    @Test
    fun actualizarTarea_reflejaCambios() {
        dao.insert(Task(id = 2L, title = "Tarea original", deadline = "hoy", priority = "Media"))

        dao.update(Task(id = 2L, title = "Tarea editada", deadline = "hoy", priority = "Media", isDone = true))

        val actualizada = dao.getAll().first { it.id == 2L }
        assertEquals("Tarea editada", actualizada.title)
        assertTrue(actualizada.isDone)
    }

    @Test
    fun eliminarTarea_yaNoApareceEnLaLista() {
        val tarea = Task(id = 3L, title = "Tarea a borrar", deadline = "hoy", priority = "Baja")
        dao.insert(tarea)

        dao.delete(tarea)

        assertNull(dao.getAll().find { it.id == 3L })
    }

    @Test
    fun contarPendientesYCompletadas_esCorrecto() {
        dao.insert(Task(id = 4L, title = "Pendiente 1", deadline = "hoy", priority = "Alta", isDone = false))
        dao.insert(Task(id = 5L, title = "Pendiente 2", deadline = "hoy", priority = "Alta", isDone = false))
        dao.insert(Task(id = 6L, title = "Completada", deadline = "hoy", priority = "Baja", isDone = true))

        assertEquals(2, dao.getPendingCount())
        assertEquals(1, dao.getCompletedCount())
    }

    @Test
    fun insertarDosTareasSinIdExplicito_generaIdsDistintos() {
        // Regresion del bug real: antes Task.id se generaba con
        // System.currentTimeMillis(), asi que dos tareas creadas muy rapido
        // (mismo milisegundo) podian terminar con el mismo id y, con
        // OnConflictStrategy.REPLACE, una silenciosamente pisaba a la otra.
        // Con autoGenerate=true, Room nunca repite un id aunque el default
        // (0) sea el mismo para las dos antes de insertar.
        dao.insert(Task(title = "Tarea A", deadline = "hoy", priority = "Alta"))
        dao.insert(Task(title = "Tarea B", deadline = "hoy", priority = "Media"))

        val todas = dao.getAll()

        assertEquals(2, todas.size)
        assertTrue(todas[0].id != todas[1].id)
        assertTrue(todas.all { it.id != 0L })
    }
}
