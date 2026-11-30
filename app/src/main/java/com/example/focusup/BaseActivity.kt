package com.example.focusup

import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView


abstract class BaseActivity : AppCompatActivity() {

    protected fun setupBottomNav(currentItemId: Int) {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav) ?: return
        bottomNav.selectedItemId = currentItemId

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == currentItemId) {
                // Ya estamos en esta pantalla: no navegar a ningun lado.
                true
            } else {
                val destino = destinoParaItem(item.itemId)
                if (destino != null) {
                    NavUtils.goTo(this, destino)
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun destinoParaItem(itemId: Int): Class<*>? = when (itemId) {
        R.id.nav_home -> HomeActivity::class.java
        R.id.nav_tasks -> DashboardActivity::class.java
        R.id.nav_pomodoro -> PomodoroActivity::class.java
        R.id.nav_statistics -> StatisticsActivity::class.java
        R.id.nav_profile -> ProfileActivity::class.java
        else -> null
    }
}
