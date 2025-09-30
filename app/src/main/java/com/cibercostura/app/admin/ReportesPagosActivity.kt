package com.cibercostura.app.admin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.cibercostura.app.databinding.ActivityReportesPagosBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportesPagosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportesPagosBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportesPagosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupUI()
        cargarReportesSemanal()
    }

    private fun setupUI() {
        binding.btnGenerarReporteSemanal.setOnClickListener {
            cargarReportesSemanal()
        }

        binding.btnGenerarReporteMensual.setOnClickListener {
            cargarReportesMensual()
        }

        binding.btnExportarExcel.setOnClickListener {
            exportarAExcel()
        }
    }

    private fun cargarReportesSemanal() {
        val calendar = Calendar.getInstance()
        val fechaFin = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val fechaInicio = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        binding.tvPeriodo.text = "Semana: $fechaInicio a $fechaFin"
        cargarDatosReporte(fechaInicio, fechaFin)
    }

    private fun cargarReportesMensual() {
        val calendar = Calendar.getInstance()
        val fechaFin = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        calendar.add(Calendar.MONTH, -1)
        val fechaInicio = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        binding.tvPeriodo.text = "Mes: $fechaInicio a $fechaFin"
        cargarDatosReporte(fechaInicio, fechaFin)
    }

    private fun cargarDatosReporte(fechaInicio: String, fechaFin: String) {
        // Cargar producción del período
        db.collection("produccion")
            .whereGreaterThanOrEqualTo("fecha", fechaInicio)
            .whereLessThanOrEqualTo("fecha", fechaFin)
            .get()
            .addOnSuccessListener { result ->
                var totalProduccion = 0.0
                var totalUnidades = 0

                for (document in result) {
                    totalProduccion += document.getDouble("total") ?: 0.0
                    totalUnidades += document.getLong("cantidad")?.toInt() ?: 0
                }

                binding.tvTotalProduccion.text = "S/ %.2f".format(totalProduccion)
                binding.tvTotalUnidades.text = totalUnidades.toString()

                // Cargar jornales del período
                cargarJornalesPeriodo(fechaInicio, fechaFin, totalProduccion)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar producción", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarJornalesPeriodo(fechaInicio: String, fechaFin: String, totalProduccion: Double) {
        db.collection("jornales")
            .whereGreaterThanOrEqualTo("fecha", fechaInicio)
            .whereLessThanOrEqualTo("fecha", fechaFin)
            .get()
            .addOnSuccessListener { result ->
                var totalJornales = 0.0

                for (document in result) {
                    totalJornales += document.getDouble("total") ?: 0.0
                }

                binding.tvTotalJornales.text = "S/ %.2f".format(totalJornales)
                val gastoTotal = totalProduccion + totalJornales
                binding.tvGastoTotal.text = "S/ %.2f".format(gastoTotal)
            }
            .addOnFailureListener { e ->
                binding.tvTotalJornales.text = "S/ 0.00"
                binding.tvGastoTotal.text = "S/ %.2f".format(totalProduccion)
            }
    }

    private fun exportarAExcel() {
        Toast.makeText(this, "Funcionalidad de exportación en desarrollo", Toast.LENGTH_SHORT).show()
    }
}