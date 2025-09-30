package com.cibercostura.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cibercostura.app.R
import com.cibercostura.app.models.Trabajador

class TrabajadoresAdapter(
    private var trabajadores: List<Trabajador> = emptyList(),
    private val onItemClick: (Trabajador) -> Unit = {}
) : RecyclerView.Adapter<TrabajadoresAdapter.TrabajadorViewHolder>() {

    class TrabajadorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvDni: TextView = itemView.findViewById(R.id.tvDni)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val tvModalidad: TextView = itemView.findViewById(R.id.tvModalidad)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrabajadorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_trabajador, parent, false)
        return TrabajadorViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrabajadorViewHolder, position: Int) {
        val trabajador = trabajadores[position]

        holder.tvNombre.text = trabajador.nombre
        holder.tvDni.text = "DNI: ${trabajador.dni}"
        holder.tvTelefono.text = trabajador.telefono
        holder.tvModalidad.text = trabajador.modalidad

        // Configurar estado
        if (trabajador.activo) {
            holder.tvEstado.text = "ACTIVO"
            holder.tvEstado.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.primary)
            )
        } else {
            holder.tvEstado.text = "INACTIVO"
            holder.tvEstado.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.gray)
            )
        }

        // Configurar color de modalidad
        val modalidadColor = if (trabajador.modalidad == "JORNAL") {
            ContextCompat.getColor(holder.itemView.context, R.color.secondary)
        } else {
            ContextCompat.getColor(holder.itemView.context, R.color.primary)
        }
        holder.tvModalidad.setBackgroundColor(modalidadColor)

        holder.itemView.setOnClickListener {
            onItemClick(trabajador)
        }
    }

    override fun getItemCount(): Int = trabajadores.size

    fun updateList(nuevaLista: List<Trabajador>) {
        trabajadores = nuevaLista
        notifyDataSetChanged()
    }
}