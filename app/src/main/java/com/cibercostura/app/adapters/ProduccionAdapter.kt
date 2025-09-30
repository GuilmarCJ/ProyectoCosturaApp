package com.cibercostura.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cibercostura.app.R
import com.cibercostura.app.models.Produccion
import java.text.SimpleDateFormat
import java.util.Locale

class ProduccionAdapter(
    private var producciones: List<Produccion> = emptyList()
) : RecyclerView.Adapter<ProduccionAdapter.ProduccionViewHolder>() {

    class ProduccionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOperacion: TextView = itemView.findViewById(R.id.tvOperacion)
        val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
        val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProduccionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produccion, parent, false)
        return ProduccionViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProduccionViewHolder, position: Int) {
        val produccion = producciones[position]

        // Usar operacionId si operacionNombre no está disponible
        val nombreOperacion = produccion.operacionNombre ?: "Operación ${produccion.operacionId}"
        holder.tvOperacion.text = nombreOperacion
        holder.tvCantidad.text = "${produccion.cantidad} unidades"
        holder.tvTotal.text = "S/ ${String.format("%.2f", produccion.total)}"

        // Formatear fecha
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = inputFormat.parse(produccion.fecha)
            holder.tvFecha.text = outputFormat.format(date ?: produccion.fecha)
        } catch (e: Exception) {
            holder.tvFecha.text = produccion.fecha
        }
    }

    override fun getItemCount(): Int = producciones.size

    fun updateList(nuevaLista: List<Produccion>) {
        producciones = nuevaLista
        notifyDataSetChanged()
    }
}