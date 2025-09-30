package com.cibercostura.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cibercostura.app.R
import com.cibercostura.app.models.Operacion

class OperacionesAdapter(
    private var operaciones: List<Operacion> = emptyList(),
    private val onItemClick: (Operacion) -> Unit = {}
) : RecyclerView.Adapter<OperacionesAdapter.OperacionViewHolder>() {

    class OperacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvPagoUnidad: TextView = itemView.findViewById(R.id.tvPagoUnidad)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OperacionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_operacion, parent, false)
        return OperacionViewHolder(view)
    }

    override fun onBindViewHolder(holder: OperacionViewHolder, position: Int) {
        val operacion = operaciones[position]

        holder.tvNombre.text = operacion.nombre
        holder.tvPagoUnidad.text = "S/ ${operacion.pagoUnidad} por unidad"

        if (operacion.activa) {
            holder.tvEstado.text = "ACTIVA"
            holder.tvEstado.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.primary)
            )
        } else {
            holder.tvEstado.text = "INACTIVA"
            holder.tvEstado.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.gray)
            )
        }

        holder.itemView.setOnClickListener {
            onItemClick(operacion)
        }
    }

    override fun getItemCount(): Int = operaciones.size

    fun updateList(nuevaLista: List<Operacion>) {
        operaciones = nuevaLista
        notifyDataSetChanged()
    }
}