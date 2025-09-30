package com.cibercostura.app.admin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.cibercostura.app.adapters.TrabajadoresAdapter
import com.cibercostura.app.databinding.ActivityGestionTrabajadoresBinding
import com.cibercostura.app.models.Trabajador
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GestionTrabajadoresActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGestionTrabajadoresBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TrabajadoresAdapter
    private val trabajadoresList = mutableListOf<Trabajador>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGestionTrabajadoresBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        setupRecyclerView()
        setupSpinners()
        setupButtons()
        cargarTrabajadores()
    }

    private fun setupRecyclerView() {
        adapter = TrabajadoresAdapter(trabajadoresList) { trabajador ->
            // Mostrar detalles del trabajador
            Toast.makeText(this, "Seleccionado: ${trabajador.nombre}", Toast.LENGTH_SHORT).show()
        }

        binding.rvTrabajadores.apply {
            layoutManager = LinearLayoutManager(this@GestionTrabajadoresActivity)
            adapter = this@GestionTrabajadoresActivity.adapter
        }
    }

    private fun setupSpinners() {
        val modalidades = arrayOf("JORNAL", "DESTAJO")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, modalidades)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerModalidad.adapter = adapterSpinner
    }

    private fun setupButtons() {
        binding.btnRegistrarTrabajador.setOnClickListener {
            registrarTrabajador()
        }

        binding.btnListarTrabajadores.setOnClickListener {
            cargarTrabajadores()
        }
    }

    private fun registrarTrabajador() {
        val nombre = binding.etNombre.text.toString().trim()
        val dni = binding.etDni.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val modalidad = binding.spinnerModalidad.selectedItem.toString()
        val tarifaHora = binding.etTarifaHora.text.toString().toDoubleOrNull() ?: 0.0

        if (nombre.isEmpty() || dni.isEmpty()) {
            Toast.makeText(this, "Complete nombre y DNI", Toast.LENGTH_SHORT).show()
            return
        }

        if (modalidad == "JORNAL" && tarifaHora <= 0) {
            Toast.makeText(this, "Ingrese tarifa por hora para jornal", Toast.LENGTH_SHORT).show()
            return
        }

        val trabajador = Trabajador(
            nombre = nombre,
            dni = dni,
            telefono = telefono,
            modalidad = modalidad,
            tarifaHora = tarifaHora,
            fechaRegistro = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )

        db.collection("trabajadores")
            .add(trabajador)
            .addOnSuccessListener {
                Toast.makeText(this, "Trabajador registrado exitosamente", Toast.LENGTH_SHORT).show()
                limpiarFormulario()
                cargarTrabajadores()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarTrabajadores() {
        db.collection("trabajadores")
            .get()
            .addOnSuccessListener { result ->
                trabajadoresList.clear()
                for (document in result) {
                    val trabajador = document.toObject(Trabajador::class.java)
                    trabajadoresList.add(trabajador)
                }
                adapter.updateList(trabajadoresList)
                Toast.makeText(this, "${trabajadoresList.size} trabajadores cargados", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al cargar trabajadores", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limpiarFormulario() {
        binding.etNombre.text?.clear()
        binding.etDni.text?.clear()
        binding.etTelefono.text?.clear()
        binding.etTarifaHora.text?.clear()
        binding.spinnerModalidad.setSelection(0)
    }
}