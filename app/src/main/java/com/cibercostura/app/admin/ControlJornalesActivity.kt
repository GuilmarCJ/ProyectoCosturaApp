package com.cibercostura.app.admin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.cibercostura.app.adapters.JornalesAdapter
import com.cibercostura.app.databinding.ActivityControlJornalesBinding
import com.cibercostura.app.models.Jornal
import com.cibercostura.app.models.Trabajador
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ControlJornalesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControlJornalesBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: JornalesAdapter
    private val jornalesList = mutableListOf<Jornal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityControlJornalesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        setupUI()
        cargarJornalesDelDia()
    }

    private fun setupRecyclerView() {
        adapter = JornalesAdapter(jornalesList)
        binding.rvJornales.apply {
            layoutManager = LinearLayoutManager(this@ControlJornalesActivity)
            adapter = this@ControlJornalesActivity.adapter
        }
    }

    private fun setupUI() {
        binding.btnRegistrarJornal.setOnClickListener {
            registrarJornal()
        }
    }

    private fun registrarJornal() {
        val trabajadorId = binding.etTrabajadorId.text.toString().trim()
        val horasTrabajadas = binding.etHorasTrabajadas.text.toString().toDoubleOrNull() ?: 0.0
        val tarifaHora = binding.etTarifaHoraJornal.text.toString().toDoubleOrNull() ?: 0.0

        if (trabajadorId.isEmpty()) {
            Toast.makeText(this, "Ingrese ID del trabajador", Toast.LENGTH_SHORT).show()
            return
        }

        if (horasTrabajadas <= 0) {
            Toast.makeText(this, "Ingrese horas trabajadas válidas", Toast.LENGTH_SHORT).show()
            return
        }

        if (tarifaHora <= 0) {
            Toast.makeText(this, "Ingrese tarifa por hora válida", Toast.LENGTH_SHORT).show()
            return
        }

        // Verificar si el trabajador existe
        db.collection("trabajadores")
            .document(trabajadorId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val trabajador = document.toObject(Trabajador::class.java)
                    val nombreTrabajador = trabajador?.nombre ?: "Desconocido"

                    // CORRECCIÓN: Manejo seguro de nulos
                    val tarifaTrabajador = trabajador?.tarifaHora ?: 0.0
                    val tarifaFinal = if (tarifaTrabajador > 0) tarifaTrabajador else tarifaHora

                    registrarJornalEnFirestore(trabajadorId, nombreTrabajador, horasTrabajadas, tarifaFinal)
                } else {
                    Toast.makeText(this, "Trabajador no encontrado", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al verificar trabajador", Toast.LENGTH_SHORT).show()
            }
    }

    private fun registrarJornalEnFirestore(trabajadorId: String, trabajadorNombre: String, horasTrabajadas: Double, tarifaHora: Double) {
        val jornal = Jornal(
            trabajadorId = trabajadorId,
            trabajadorNombre = trabajadorNombre,
            fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            horaEntrada = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            horasTrabajadas = horasTrabajadas,
            tarifaHora = tarifaHora,
            total = horasTrabajadas * tarifaHora
        )

        db.collection("jornales")
            .add(jornal)
            .addOnSuccessListener {
                Toast.makeText(this, "Jornal registrado: S/ ${jornal.total}", Toast.LENGTH_SHORT).show()
                limpiarFormulario()
                cargarJornalesDelDia()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarJornalesDelDia() {
        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        db.collection("jornales")
            .whereEqualTo("fecha", fechaHoy)
            .get()
            .addOnSuccessListener { result ->
                jornalesList.clear()
                for (document in result) {
                    val jornal = document.toObject(Jornal::class.java)
                    jornalesList.add(jornal)
                }
                adapter.updateList(jornalesList)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar jornales", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limpiarFormulario() {
        binding.etTrabajadorId.text?.clear()
        binding.etHorasTrabajadas.text?.clear()
        binding.etTarifaHoraJornal.text?.clear()
    }
}