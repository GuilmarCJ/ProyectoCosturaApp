package com.cibercostura.app.trabajador

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.cibercostura.app.adapters.OperacionesAdapter
import com.cibercostura.app.databinding.ActivityRegistroProduccionBinding
import com.cibercostura.app.models.Operacion
import com.cibercostura.app.models.Produccion
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistroProduccionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroProduccionBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var operacionesAdapter: OperacionesAdapter
    private val operacionesList = mutableListOf<Operacion>()
    private var operacionSeleccionada: Operacion? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroProduccionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupUI()
        cargarOperaciones()
    }

    private fun setupUI() {
        // Configurar RecyclerView
        operacionesAdapter = OperacionesAdapter(operacionesList) { operacion ->
            operacionSeleccionada = operacion
            binding.etOperacionSeleccionada.setText("${operacion.nombre} - S/ ${operacion.pagoUnidad}")
            binding.etPagoUnidad.setText(operacion.pagoUnidad.toString())
            Toast.makeText(this, "Seleccionada: ${operacion.nombre}", Toast.LENGTH_SHORT).show()
        }

        binding.rvOperaciones.apply {
            layoutManager = LinearLayoutManager(this@RegistroProduccionActivity)
            adapter = operacionesAdapter
        }

        binding.btnRegistrarProduccion.setOnClickListener {
            registrarProduccion()
        }

        binding.btnVerHistorial.setOnClickListener {
            startActivity(Intent(this, HistorialProduccionActivity::class.java))
        }
    }

    private fun cargarOperaciones() {
        db.collection("operaciones")
            .whereEqualTo("activa", true)
            .get()
            .addOnSuccessListener { result ->
                operacionesList.clear()
                for (document in result) {
                    val operacion = document.toObject(Operacion::class.java)
                    val operacionConId = operacion.copy(id = document.id)
                    operacionesList.add(operacionConId)
                }
                operacionesAdapter.updateList(operacionesList)
                if (operacionesList.isEmpty()) {
                    Toast.makeText(this, "No hay operaciones disponibles. Ve a modo Administrador para crearlas.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "${operacionesList.size} operaciones cargadas", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar operaciones: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun registrarProduccion() {
        val trabajadorId = binding.etTrabajadorId.text.toString().trim()
        val cantidad = binding.etCantidad.text.toString().toIntOrNull() ?: 0

        if (trabajadorId.isEmpty()) {
            Toast.makeText(this, "Ingresa tu ID de trabajador", Toast.LENGTH_SHORT).show()
            return
        }

        if (operacionSeleccionada == null) {
            Toast.makeText(this, "Selecciona una operación", Toast.LENGTH_SHORT).show()
            return
        }

        if (cantidad <= 0) {
            Toast.makeText(this, "Ingresa cantidad válida", Toast.LENGTH_SHORT).show()
            return
        }

        val operacion = operacionSeleccionada!!
        val total = cantidad * operacion.pagoUnidad

        val produccion = Produccion(
            trabajadorId = trabajadorId,
            trabajadorNombre = "Trabajador $trabajadorId", // En app real, buscar nombre
            operacionId = operacion.id,
            operacionNombre = operacion.nombre,
            cantidad = cantidad,
            pagoUnidad = operacion.pagoUnidad,
            fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            total = total
        )

        db.collection("produccion")
            .add(produccion)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Producción registrada: $cantidad ${operacion.nombre} = S/ $total", Toast.LENGTH_LONG).show()
                limpiarFormulario()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limpiarFormulario() {
        binding.etCantidad.text?.clear()
        operacionSeleccionada = null
        binding.etOperacionSeleccionada.text?.clear()
        binding.etPagoUnidad.text?.clear()
    }
}