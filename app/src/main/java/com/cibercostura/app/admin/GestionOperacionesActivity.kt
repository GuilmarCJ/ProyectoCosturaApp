package com.cibercostura.app.admin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.cibercostura.app.adapters.OperacionesAdapter
import com.cibercostura.app.databinding.ActivityGestionOperacionesBinding
import com.cibercostura.app.models.Operacion
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GestionOperacionesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGestionOperacionesBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: OperacionesAdapter
    private val operacionesList = mutableListOf<Operacion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGestionOperacionesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        setupButtons()
        cargarOperaciones()
    }

    private fun setupRecyclerView() {
        adapter = OperacionesAdapter(operacionesList) { operacion ->
            // Mostrar detalles de la operación
            Toast.makeText(this, "${operacion.nombre} - S/ ${operacion.pagoUnidad}", Toast.LENGTH_SHORT).show()
        }

        binding.rvOperaciones.apply {
            layoutManager = LinearLayoutManager(this@GestionOperacionesActivity)
            adapter = this@GestionOperacionesActivity.adapter
        }
    }

    private fun setupButtons() {
        binding.btnRegistrarOperacion.setOnClickListener {
            registrarOperacion()
        }
    }

    private fun registrarOperacion() {
        val nombre = binding.etNombreOperacion.text.toString().trim()
        val pagoUnidad = binding.etPagoUnidad.text.toString().toDoubleOrNull() ?: 0.0

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingrese nombre de la operación", Toast.LENGTH_SHORT).show()
            return
        }

        if (pagoUnidad <= 0) {
            Toast.makeText(this, "Ingrese pago por unidad válido", Toast.LENGTH_SHORT).show()
            return
        }

        val operacion = Operacion(
            nombre = nombre,
            pagoUnidad = pagoUnidad,
            fechaCreacion = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )

        db.collection("operaciones")
            .add(operacion)
            .addOnSuccessListener {
                Toast.makeText(this, "Operación registrada exitosamente", Toast.LENGTH_SHORT).show()
                limpiarFormulario()
                cargarOperaciones()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarOperaciones() {
        db.collection("operaciones")
            .get()
            .addOnSuccessListener { result ->
                operacionesList.clear()
                for (document in result) {
                    val operacion = document.toObject(Operacion::class.java)
                    operacionesList.add(operacion)
                }
                adapter.updateList(operacionesList)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar operaciones", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limpiarFormulario() {
        binding.etNombreOperacion.text?.clear()
        binding.etPagoUnidad.text?.clear()
    }
}