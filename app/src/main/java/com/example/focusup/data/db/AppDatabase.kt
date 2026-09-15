package com.example.focusup.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.focusup.data.Task
import com.example.focusup.data.User

/**
 * Base de datos SQLite real de FocusUp, manejada con Room.
 * Reemplaza el JSON guardado en SharedPreferences que usaba el proyecto antes.
 */
// version 2: Task.id paso de "System.currentTimeMillis() a mano" a
// autoGenerate=true (ver Task.kt). Es un cambio de esquema, asi que sube la
// version; fallbackToDestructiveMigration() ya cubre la migracion (borra y
// recrea la base local, aceptable en desarrollo/proyecto academico sin
// datos de produccion que proteger).
@Database(entities = [Task::class, User::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "focusup_db"
                )
                    // DEUDA TECNICA RECONOCIDA Y DOCUMENTADA:
                    // Las Activities actuales llaman a TaskStorage/UserStorage de forma
                    // sincrona en el hilo principal (igual que hacian antes con
                    // SharedPreferences). Room por diseno bloquea las consultas en el
                    // hilo principal salvo que se habilite explicitamente esto.
                    // Esto es un puente temporal para no tener que reescribir las 8
                    // Activities en el mismo paso que la migracion de datos.
                    // El siguiente paso de arquitectura (ViewModel + Repositorio +
                    // coroutines) debe eliminar allowMainThreadQueries() y mover el
                    // acceso a datos a un hilo de fondo real.
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
