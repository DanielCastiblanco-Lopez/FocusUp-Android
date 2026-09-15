package com.example.focusup

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.focusup.data.PomodoroSession

/**
 * Antes, PomodoroActivity.mostrarUltimasSesiones() y
 * StatisticsActivity.mostrarUltimasSesiones() eran funciones identicas
 * (mismo CardView, mismo LinearLayout, mismos colores) que armaban las
 * tarjetas de sesion a mano en Kotlin, una por una, cada vez que se
 * refrescaba la lista. Este adapter reemplaza esas dos copias por un unico
 * RecyclerView reutilizable.
 */
class SessionAdapter(
    private var sessions: List<PomodoroSession>
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    inner class SessionViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val tvSessionName: TextView = itemView.findViewById(R.id.tvSessionName)
        val tvSessionDate: TextView = itemView.findViewById(R.id.tvSessionDate)
        val tvSessionMinutes: TextView = itemView.findViewById(R.id.tvSessionMinutes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return SessionViewHolder(view)
    }

    override fun getItemCount(): Int = sessions.size

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val sesion = sessions[position]
        holder.tvSessionName.text = sesion.taskName
        holder.tvSessionDate.text = DateUtils.formatSessionDate(sesion.timestamp)
        holder.tvSessionMinutes.text = "${sesion.minutes} min"
    }

    fun updateData(newSessions: List<PomodoroSession>) {
        sessions = newSessions
        notifyDataSetChanged()
    }
}
