package com.cibercostura.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cibercostura.app.R
import com.cibercostura.app.models.Jornal

class JornalesAdapter(
    private var jornales: List<Jornal> = emptyList()
) : RecyclerView.Adapter<JornalesAdapter.JornalViewHolder>() {

    class JornalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTrabajador: TextView = itemView.findViewById(R.id.tvTrabajador)
        val tvHoras: TextView = itemView.findViewById(R.id.tvHoras)
        val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
        val tvHoraEntrada: TextView = itemView.findViewById(R.id.tvHoraEntrada)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JornalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_jornal, parent, false)
        return JornalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JornalViewHolder, position: Int) {
        val jornal = jornales[position]

        // Usar trabajadorId si trabajadorNombre no está disponible
        val nombreTrabajador = jornal.trabajadorNombre ?: "Trabajador ${jornal.trabajadorId}"
        holder.tvTrabajador.text = nombreTrabajador
        holder.tvHoras.text = "${jornal.horasTrabajadas} horas"
        holder.tvTotal.text = "S/ ${String.format("%.2f", jornal.total)}"
        holder.tvHoraEntrada.text = "Entrada: ${jornal.horaEntrada}"
    }

    override fun getItemCount(): Int = jornales.size

    fun updateList(nuevaLista: List<Jornal>) {
        jornales = nuevaLista
        notifyDataSetChanged()
    }
}