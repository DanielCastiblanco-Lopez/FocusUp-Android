package com.example.focusup.data

import android.content.Context
import com.example.focusup.data.db.AppDatabase

/**
 * Punto de acceso a las cuentas de usuario. Ahora los datos viven en Room
 * (SQLite real) y las contrasenas se guardan como hash+sal, nunca en texto
 * plano (ver PasswordHasher).
 *
 * La sesion activa (que correo esta logueado) y la fecha de primer uso
 * siguen en SharedPreferences a proposito: son un par de valores sueltos,
 * no una coleccion de registros, asi que SharedPreferences sigue siendo la
 * herramienta correcta ahi.
 */
object UserStorage {

    private const val PREFS_NAME = "focusup_prefs"
    private const val KEY_LOGGED_IN_EMAIL = "logged_in_email"
    private const val KEY_FIRST_USE_DATE = "first_use_date"

    private fun dao(context: Context) = AppDatabase.getInstance(context).userDao()

    /** true si el correo ya esta registrado */
    fun emailExists(context: Context, email: String): Boolean =
        dao(context).findByEmail(email) != null

    /** Registra un usuario nuevo. Devuelve false si el correo ya existe.
     *  La contrasena que llega en `user.password` se recibe en texto plano
     *  (viene del formulario) y aqui mismo se hashea antes de guardar. */
    fun registerUser(context: Context, user: User): Boolean {
        if (emailExists(context, user.email)) return false
        val salt = PasswordHasher.generateSalt()
        val hashed = user.copy(
            password = PasswordHasher.hash(user.password, salt),
            passwordSalt = salt
        )
        dao(context).insert(hashed)
        setLoggedInUser(context, user.email)
        markFirstUseIfNeeded(context)
        return true
    }

    /** Guarda la fecha en que el usuario empezo a usar la app (solo la primera vez) */
    fun markFirstUseIfNeeded(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_FIRST_USE_DATE)) {
            prefs.edit().putLong(KEY_FIRST_USE_DATE, System.currentTimeMillis()).apply()
        }
    }

    /** Devuelve la fecha de inicio formateada, ej: "15 de junio de 2026" */
    fun getFirstUseDateFormatted(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val millis = prefs.getLong(KEY_FIRST_USE_DATE, System.currentTimeMillis())
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = millis
        val meses = arrayOf(
            "enero", "febrero", "marzo", "abril", "mayo", "junio",
            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
        )
        return "${cal.get(java.util.Calendar.DAY_OF_MONTH)} de ${meses[cal.get(java.util.Calendar.MONTH)]} de ${cal.get(java.util.Calendar.YEAR)}"
    }

    /** Intenta iniciar sesion. Devuelve el usuario si las credenciales son correctas, o null. */
    fun login(context: Context, email: String, password: String): User? {
        val user = dao(context).findByEmail(email) ?: return null
        if (!PasswordHasher.matches(password, user.passwordSalt, user.password)) return null
        setLoggedInUser(context, user.email)
        markFirstUseIfNeeded(context)
        return user
    }

    private fun setLoggedInUser(context: Context, email: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LOGGED_IN_EMAIL, email).apply()
    }

    fun logout(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_LOGGED_IN_EMAIL).apply()
    }

    /** Devuelve el usuario actualmente logueado, o null si no hay sesion activa */
    fun getCurrentUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val email = prefs.getString(KEY_LOGGED_IN_EMAIL, null) ?: return null
        return dao(context).findByEmail(email)
    }

    fun isLoggedIn(context: Context): Boolean = getCurrentUser(context) != null

    /** Actualiza los datos de perfil del usuario actualmente logueado.
     *  El email es la clave primaria en Room: si cambia, no basta con un
     *  UPDATE (no encontraria la fila vieja), asi que se borra la fila
     *  anterior y se inserta la nueva. */
    fun updateCurrentUser(context: Context, updated: User) {
        val currentEmail = getCurrentUser(context)?.email ?: return
        val anterior = dao(context).findByEmail(currentEmail) ?: return

        if (!updated.email.equals(anterior.email, ignoreCase = true)) {
            dao(context).delete(anterior)
            dao(context).insert(updated)
        } else {
            dao(context).update(updated)
        }
        setLoggedInUser(context, updated.email)
    }

    /** Cambia la contrasena del usuario actual. Devuelve false si la actual no coincide. */
    fun changePassword(context: Context, currentPassword: String, newPassword: String): Boolean {
        val user = getCurrentUser(context) ?: return false
        if (!PasswordHasher.matches(currentPassword, user.passwordSalt, user.password)) return false
        val salt = PasswordHasher.generateSalt()
        updateCurrentUser(context, user.copy(password = PasswordHasher.hash(newPassword, salt), passwordSalt = salt))
        return true
    }

    /** Cambia la contrasena de una cuenta por correo, sin necesidad de sesion activa
     * (usado en el flujo de "Olvidaste tu contrasena"). */
    fun resetPassword(context: Context, email: String, newPassword: String): Boolean {
        val user = dao(context).findByEmail(email) ?: return false
        val salt = PasswordHasher.generateSalt()
        dao(context).update(user.copy(password = PasswordHasher.hash(newPassword, salt), passwordSalt = salt))
        return true
    }
}
