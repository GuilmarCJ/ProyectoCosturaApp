package com.cibercostura.app.trabajador

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.cibercostura.app.adapters.ProduccionAdapter
import com.cibercostura.app.databinding.ActivityHistorialProduccionBinding
import com.cibercostura.app.models.Produccion
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HistorialProduccionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistorialProduccionBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ProduccionAdapter
    private val produccionesList = mutableListOf<Produccion>()
    private var trabajadorId: String = "TRABAJADOR_001" // En app real, del login

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistorialProduccionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        cargarHistorial()
    }

    private fun setupRecyclerView() {
        adapter = ProduccionAdapter(produccionesList)
        binding.rvProduccion.apply {
            layoutManager = LinearLayoutManager(this@HistorialProduccionActivity)
            adapter = this@HistorialProduccionActivity.adapter
        }
    }

    private fun cargarHistorial() {
        // Cargar últimos 30 días
        val calendar = Calendar.getInstance()
        val fechaFin = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val fechaInicio = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        db.collection("produccion")
            .whereEqualTo("trabajadorId", trabajadorId)
            .whereGreaterThanOrEqualTo("fecha", fechaInicio)
            .whereLessThanOrEqualTo("fecha", fechaFin)
            .get()
            .addOnSuccessListener { result ->
                produccionesList.clear()
                var totalGanado = 0.0
                var totalUnidades = 0

                for (document in result) {
                    val produccion = document.toObject(Produccion::class.java)
                    produccionesList.add(produccion)
                    totalGanado += produccion.total
                    totalUnidades += produccion.cantidad
                }

                // Ordenar por fecha (más reciente primero)
                produccionesList.sortByDescending { it.fecha }

                adapter.updateList(produccionesList)
                binding.tvTotalGanado.text = "S/ %.2f".format(totalGanado)
                binding.tvTotalUnidades.text = totalUnidades.toString()

                Toast.makeText(this, "${produccionesList.size} registros cargados", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar historial", Toast.LENGTH_SHORT).show()
            }
    }
}