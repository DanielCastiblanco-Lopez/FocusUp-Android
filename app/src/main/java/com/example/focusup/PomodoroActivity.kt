package com.example.focusup

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.app.NotificationCompat
import com.example.focusup.data.PomodoroSession
import com.example.focusup.data.PomodoroState
import com.example.focusup.data.PomodoroStorage
import com.example.focusup.data.StreakStorage
import com.example.focusup.data.TaskStorage
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import java.util.Calendar

class PomodoroActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var tvSessionStatus: TextView
    private lateinit var progressTimer: CircularProgressView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnPause: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var actvTask: AutoCompleteTextView

    private var timer: android.os.CountDownTimer? = null
    private var totalMillis: Long = 25 * 60 * 1000L   // 25 minutos por defecto
    private var remainingMillis: Long = totalMillis
    private var isRunning = false
    private var isPaused = false

    // En Android 13+ (API 33) el permiso de notificaciones es "peligroso":
    // no basta con declararlo en el Manifest, hay que pedirlo en tiempo de
    // ejecucion con este dialogo del sistema. Sin esto, checkSelfPermission
    // queda denegado por defecto y manager.notify(...) no hace nada, ni con
    // la app abierta (showNotification) ni cerrada (PomodoroAlarmReceiver).
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (!concedido) {
            android.widget.Toast.makeText(
                this,
                "Sin el permiso de notificaciones no podras saber cuando termina tu sesion",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun pedirPermisoNotificacionesSiHaceFalta() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro)



        tvTimer = findViewById(R.id.tvTimer)
        tvSessionStatus = findViewById(R.id.tvSessionStatus)
        progressTimer = findViewById(R.id.progressTimer)
        btnStart = findViewById(R.id.btnStart)
        btnPause = findViewById(R.id.btnPause)
        btnReset = findViewById(R.id.btnReset)
        actvTask = findViewById(R.id.actvTask)

        PomodoroNotifications.createChannel(this)
        pedirPermisoNotificacionesSiHaceFalta()
        setupTaskDropdown()

        val timerCircle = findViewById<CardView>(R.id.cardTimerCenter)
        timerCircle.setOnClickListener {
            if (!isRunning) {
                showEditTimeDialog()
            }
        }

        btnStart.setOnClickListener {
            if (isRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        btnReset.setOnClickListener {
            resetTimer()
        }

        btnPause.setOnClickListener {
            pauseTimer()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_pomodoro

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    NavUtils.goTo(this, HomeActivity::class.java)
                    true
                }
                R.id.nav_tasks -> {
                    NavUtils.goTo(this, DashboardActivity::class.java)
                    true
                }
                R.id.nav_pomodoro -> true
                R.id.nav_statistics -> {
                    NavUtils.goTo(this, StatisticsActivity::class.java)
                    true
                }
                R.id.nav_profile -> {
                    NavUtils.goTo(this, ProfileActivity::class.java)
                    true
                }
                else -> false
            }
        }

        restaurarEstadoGuardado()
    }

    override fun onResume() {
        super.onResume()
        mostrarUltimasSesiones()
    }

    override fun onPause() {
        super.onPause()
        guardarEstadoActual()
    }

    private fun restaurarEstadoGuardado() {
        val estado = PomodoroState.load(this)

        totalMillis = estado.totalMillis
        remainingMillis = estado.remainingMillis

        if (estado.taskName.isNotEmpty()) {
            actvTask.setText(estado.taskName, false)
        }

        when {
            // Red de seguridad: en el caso normal, PomodoroAlarmReceiver ya
            // guardo la sesion y mostro la notificacion aunque la app
            // estuviera cerrada, y dejo el estado "vacio" (isRunning=false).
            // Esta rama solo se activa si, por lo que sea (reinicio del
            // telefono, un fabricante que bloquea hasta las alarmas), la
            // alarma nunca llego a sonar.
            estado.alreadyFinished -> {
                isRunning = false
                isPaused = false
                remainingMillis = 0
                updateTimerText()
                updateProgressRing()
                actualizarEstadoVisual()
                onPomodoroFinished()
                resetTimer()
            }
            estado.isRunning -> {
                isRunning = false
                isPaused = false
                updateTimerText()
                updateProgressRing()
                startTimer()
            }
            estado.isPaused -> {
                isRunning = false
                isPaused = true
                updateTimerText()
                updateProgressRing()
                actualizarEstadoVisual()
            }
            else -> {
                isRunning = false
                isPaused = false
                updateTimerText()
                updateProgressRing()
                actualizarEstadoVisual()
            }
        }

        mostrarUltimasSesiones()
    }

    private fun guardarEstadoActual() {
        val tareaNombre = actvTask.text?.toString() ?: ""
        when {
            isRunning -> {
                val tiempoFin = System.currentTimeMillis() + remainingMillis
                PomodoroState.saveRunning(this, tiempoFin, totalMillis, tareaNombre)
            }
            isPaused -> {
                PomodoroState.savePaused(this, remainingMillis, totalMillis, tareaNombre)
            }
            else -> {
                PomodoroState.saveStopped(this, totalMillis)
            }
        }
    }

    private fun setupTaskDropdown() {
        val pendientes = TaskStorage.getTasks(this).filter { !it.isDone }.map { it.title }
        val opciones = if (pendientes.isEmpty()) listOf("Sesion libre") else pendientes + "Sesion libre"
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, opciones)
        actvTask.setAdapter(adapter)
        if (actvTask.text.isNullOrEmpty()) {
            actvTask.setText(opciones.first(), false)
        }
    }

    private fun startTimer() {
        timer?.cancel()
        isRunning = true
        isPaused = false
        actualizarEstadoVisual()

        timer = object : android.os.CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateTimerText()
                updateProgressRing()
            }

            override fun onFinish() {
                remainingMillis = 0
                isRunning = false
                isPaused = false
                updateTimerText()
                updateProgressRing()
                actualizarEstadoVisual()
                onPomodoroFinished()
            }
        }.start()

        guardarEstadoActual()

        // Programamos el mismo final con AlarmManager para que la notificacion
        // y el guardado de la sesion pasen aunque el usuario cierre la app o
        // el sistema mate el proceso antes de que este CountDownTimer llegue
        // a onFinish().
        val tareaNombre = actvTask.text?.toString() ?: ""
        PomodoroAlarmScheduler.schedule(
            this,
            System.currentTimeMillis() + remainingMillis,
            totalMillis,
            tareaNombre
        )
    }

    private fun pauseTimer() {
        timer?.cancel()
        isRunning = false
        isPaused = true
        actualizarEstadoVisual()
        guardarEstadoActual()
        PomodoroAlarmScheduler.cancel(this)
    }

    private fun resetTimer() {
        timer?.cancel()
        isRunning = false
        isPaused = false
        remainingMillis = totalMillis
        updateTimerText()
        updateProgressRing()
        actualizarEstadoVisual()
        guardarEstadoActual()
        PomodoroAlarmScheduler.cancel(this)
    }

    private fun actualizarEstadoVisual() {
        when {
            isRunning -> {
                btnStart.text = "Pausar"
                btnStart.icon = androidx.core.content.ContextCompat.getDrawable(this, android.R.drawable.ic_media_pause)
                tvSessionStatus.text = "En curso"
                tvSessionStatus.background.setTint(androidx.core.content.ContextCompat.getColor(this, R.color.primary))
            }
            isPaused -> {
                btnStart.text = "Reanudar"
                btnStart.icon = androidx.core.content.ContextCompat.getDrawable(this, android.R.drawable.ic_media_play)
                tvSessionStatus.text = "En pausa"
                tvSessionStatus.background.setTint(androidx.core.content.ContextCompat.getColor(this, R.color.priority_medium))
            }
            else -> {
                btnStart.text = "Iniciar sesion"
                btnStart.icon = androidx.core.content.ContextCompat.getDrawable(this, android.R.drawable.ic_media_play)
                tvSessionStatus.text = "Listo para empezar"
                tvSessionStatus.background.setTint(androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary))
            }
        }
    }

    private fun updateTimerText() {
        val totalSegundos = remainingMillis / 1000
        val horas = totalSegundos / 3600
        val minutos = (totalSegundos % 3600) / 60
        val segundos = totalSegundos % 60

        tvTimer.text = if (horas > 0) {
            String.format("%d:%02d:%02d", horas, minutos, segundos)
        } else {
            String.format("%02d:%02d", minutos, segundos)
        }
    }

    private fun updateProgressRing() {
        if (totalMillis <= 0) return
        val porcentajeRestante = (remainingMillis.toFloat() / totalMillis.toFloat())
        progressTimer.progress = porcentajeRestante
    }

    private fun showEditTimeDialog() {
        val totalMinutosActuales = (totalMillis / 1000 / 60).toInt()
        val horasActuales = totalMinutosActuales / 60
        val minutosActuales = totalMinutosActuales % 60

        val view = layoutInflater.inflate(R.layout.dialog_edit_time, null)
        val pickerHours = view.findViewById<android.widget.NumberPicker>(R.id.pickerHours)
        val pickerMinutes = view.findViewById<android.widget.NumberPicker>(R.id.pickerMinutes)

        pickerHours.minValue = 0
        pickerHours.maxValue = 5
        pickerHours.value = horasActuales

        pickerMinutes.minValue = 0
        pickerMinutes.maxValue = 59
        pickerMinutes.value = minutosActuales

        android.app.AlertDialog.Builder(this)
            .setTitle("Duracion de la sesion")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val horas = pickerHours.value
                val minutos = pickerMinutes.value
                val totalMinutos = horas * 60 + minutos

                if (totalMinutos > 0) {
                    totalMillis = totalMinutos * 60 * 1000L
                    remainingMillis = totalMillis
                    updateTimerText()
                    updateProgressRing()
                    guardarEstadoActual()
                } else {
                    android.widget.Toast.makeText(this, "La sesión debe durar al menos 1 minuto", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun onPomodoroFinished() {
        // Cancelamos la alarma programada: ya terminamos de forma normal con
        // la app abierta, asi que no queremos que la alarma vuelva a saltar
        // (y a duplicar la sesion guardada) unos instantes despues.
        PomodoroAlarmScheduler.cancel(this)
        playSound()
        vibrate()
        showNotification()
        saveCompletedSession()
        PomodoroState.clear(this)
        mostrarUltimasSesiones()
    }

    /** Guarda la sesion completada. Ya NO se guarda un texto de fecha fijo:
     * la fecha se calcula siempre al mostrarla, usando el timestamp real. */
    private fun saveCompletedSession() {
        val minutosCompletados = (totalMillis / 1000 / 60).toInt()
        val tareaNombre = actvTask.text.toString().ifEmpty { "Sesion libre" }
        val calendar = Calendar.getInstance()

        PomodoroStorage.addSession(
            this,
            PomodoroSession(
                taskName = tareaNombre,
                minutes = minutosCompletados,
                dateLabel = "",
                dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            )
        )
        StreakStorage.markActiveToday(this)
    }

    private var sessionAdapter: SessionAdapter? = null

    private fun mostrarUltimasSesiones() {
        val recycler = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.containerRecentSessionsPomodoro)
        val tvNoSessions = findViewById<TextView>(R.id.tvNoSessionsPomodoro)

        val sesiones = PomodoroStorage.getSessions(this).take(3)

        if (sesiones.isEmpty()) {
            tvNoSessions.visibility = View.VISIBLE
            recycler.visibility = View.GONE
            return
        }
        tvNoSessions.visibility = View.GONE
        recycler.visibility = View.VISIBLE

        val adapter = sessionAdapter
        if (adapter == null) {
            recycler.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
            sessionAdapter = SessionAdapter(sesiones)
            recycler.adapter = sessionAdapter
        } else {
            adapter.updateData(sesiones)
        }
    }

    private fun playSound() {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, notification)
            ringtone.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrate() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(500)
        }
    }

    private fun showNotification() {
        val builder = NotificationCompat.Builder(this, PomodoroNotifications.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("FocusUp")
            .setContentText("Tu sesion Pomodoro ha terminado!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val manager = androidx.core.app.NotificationManagerCompat.from(this)
        if (Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(PomodoroNotifications.NOTIFICATION_ID, builder.build())
        }
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
