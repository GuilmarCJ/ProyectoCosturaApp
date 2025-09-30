package com.cibercostura.app.admin

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.cibercostura.app.databinding.ActivityDashboardBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupUI()
        cargarDatosDashboard()
    }

    private fun setupUI() {
        binding.btnGestionTrabajadores.setOnClickListener {
            startActivity(Intent(this, GestionTrabajadoresActivity::class.java))
        }

        binding.btnGestionOperaciones.setOnClickListener {
            startActivity(Intent(this, GestionOperacionesActivity::class.java))
        }

        binding.btnControlJornales.setOnClickListener {
            startActivity(Intent(this, ControlJornalesActivity::class.java))
        }

        binding.btnReportesPagos.setOnClickListener {
            startActivity(Intent(this, ReportesPagosActivity::class.java))
        }

        binding.btnConfiguracion.setOnClickListener {
            startActivity(Intent(this, ConfiguracionActivity::class.java))
        }
    }

    private fun cargarDatosDashboard() {
        // Cargar cantidad de trabajadores activos
        db.collection("trabajadores")
            .whereEqualTo("activo", true)
            .get()
            .addOnSuccessListener { result ->
                binding.tvTrabajadoresActivos.text = result.size().toString()
            }
            .addOnFailureListener { e ->
                binding.tvTrabajadoresActivos.text = "0"
            }

        // Cargar operaciones activas
        db.collection("operaciones")
            .whereEqualTo("activa", true)
            .get()
            .addOnSuccessListener { result ->
                binding.tvOperacionesActivas.text = result.size().toString()
            }
            .addOnFailureListener { e ->
                binding.tvOperacionesActivas.text = "0"
            }

        // Cargar producción del día
        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        cargarProduccionDelDia(fechaHoy)

        // Cargar jornales del día
        cargarJornalesDelDia(fechaHoy)
    }

    private fun cargarProduccionDelDia(fecha: String) {
        db.collection("produccion")
            .whereEqualTo("fecha", fecha)
            .get()
            .addOnSuccessListener { result ->
                var totalProduccion = 0
                var totalIngresos = 0.0

                for (document in result) {
                    val cantidad = document.getLong("cantidad")?.toInt() ?: 0
                    val total = document.getDouble("total") ?: 0.0
                    totalProduccion += cantidad
                    totalIngresos += total
                }

                binding.tvProduccionTotal.text = totalProduccion.toString()
                binding.tvIngresosDia.text = "S/ %.2f".format(totalIngresos)
            }
            .addOnFailureListener { e ->
                binding.tvProduccionTotal.text = "0"
                binding.tvIngresosDia.text = "S/ 0.00"
            }
    }

    private fun cargarJornalesDelDia(fecha: String) {
        db.collection("jornales")
            .whereEqualTo("fecha", fecha)
            .get()
            .addOnSuccessListener { result ->
                var totalJornales = 0.0
                for (document in result) {
                    totalJornales += document.getDouble("total") ?: 0.0
                }
                // Sumar jornales a los ingresos del día
                val ingresosActuales = binding.tvIngresosDia.text.toString()
                    .replace("S/", "").trim().toDoubleOrNull() ?: 0.0
                binding.tvIngresosDia.text = "S/ %.2f".format(ingresosActuales + totalJornales)
            }
            .addOnFailureListener { e ->
                // Error silencioso para jornales
            }
    }
}