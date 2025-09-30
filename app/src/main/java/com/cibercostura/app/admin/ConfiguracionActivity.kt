package com.cibercostura.app.admin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.cibercostura.app.databinding.ActivityConfiguracionBinding
import com.cibercostura.app.services.FirebaseService
import com.cibercostura.app.utils.DateUtils
import com.google.firebase.firestore.FirebaseFirestore

class ConfiguracionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConfiguracionBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfiguracionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseService.db
        setupUI()
        cargarConfiguracion()
    }

    private fun setupUI() {
        binding.btnGuardarConfig.setOnClickListener {
            guardarConfiguracion()
        }

        binding.btnLimpiarDatos.setOnClickListener {
            limpiarDatosPrueba()
        }

        binding.btnGenerarDatosPrueba.setOnClickListener {
            generarDatosPrueba()
        }
    }

    private fun cargarConfiguracion() {
        db.collection(FirebaseService.Collections.CONFIGURACION)
            .document("horarios")
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    binding.etHorarioInicio.setText(document.getString("horarioInicio") ?: "08:00")
                    binding.etHorarioFin.setText(document.getString("horarioFin") ?: "17:00")
                    binding.etDiasLaborales.setText(document.getString("diasLaborales") ?: "Lunes a Sábado")
                } else {
                    // Valores por defecto
                    binding.etHorarioInicio.setText("08:00")
                    binding.etHorarioFin.setText("17:00")
                    binding.etDiasLaborales.setText("Lunes a Sábado")
                }
            }
            .addOnFailureListener {
                // Valores por defecto en caso de error
                binding.etHorarioInicio.setText("08:00")
                binding.etHorarioFin.setText("17:00")
                binding.etDiasLaborales.setText("Lunes a Sábado")
            }
    }

    private fun guardarConfiguracion() {
        val horarioInicio = binding.etHorarioInicio.text.toString().trim()
        val horarioFin = binding.etHorarioFin.text.toString().trim()
        val diasLaborales = binding.etDiasLaborales.text.toString().trim()

        if (horarioInicio.isEmpty() || horarioFin.isEmpty() || diasLaborales.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val config = hashMapOf(
            "horarioInicio" to horarioInicio,
            "horarioFin" to horarioFin,
            "diasLaborales" to diasLaborales,
            "ultimaActualizacion" to DateUtils.getCurrentDate(),
            "timestamp" to System.currentTimeMillis()
        )

        db.collection(FirebaseService.Collections.CONFIGURACION)
            .document("horarios")
            .set(config)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Configuración guardada exitosamente", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun limpiarDatosPrueba() {
        // Esta función es para desarrollo - limpiar datos de prueba
        // En producción, esto debería estar deshabilitado o protegido
        Toast.makeText(this, "⚠️ Función de limpieza en desarrollo", Toast.LENGTH_SHORT).show()
    }

    private fun generarDatosPrueba() {
        generarOperacionesEjemplo()
        generarTrabajadoresEjemplo()
        Toast.makeText(this, "📊 Datos de prueba generados", Toast.LENGTH_LONG).show()
    }

    private fun generarOperacionesEjemplo() {
        val operaciones = listOf(
            hashMapOf(
                "nombre" to "Unir mangas",
                "pagoUnidad" to 0.10,
                "activa" to true,
                "fechaCreacion" to DateUtils.getCurrentDate()
            ),
            hashMapOf(
                "nombre" to "Hacer basta",
                "pagoUnidad" to 0.15,
                "activa" to true,
                "fechaCreacion" to DateUtils.getCurrentDate()
            ),
            hashMapOf(
                "nombre" to "Pegar cuello",
                "pagoUnidad" to 0.20,
                "activa" to true,
                "fechaCreacion" to DateUtils.getCurrentDate()
            ),
            hashMapOf(
                "nombre" to "Coser costados",
                "pagoUnidad" to 0.12,
                "activa" to true,
                "fechaCreacion" to DateUtils.getCurrentDate()
            )
        )

        operaciones.forEach { operacion ->
            db.collection(FirebaseService.Collections.OPERACIONES)
                .add(operacion)
        }
    }

    private fun generarTrabajadoresEjemplo() {
        val trabajadores = listOf(
            hashMapOf(
                "nombre" to "María González",
                "dni" to "76543210",
                "telefono" to "987654321",
                "modalidad" to "DESTAJO",
                "tarifaHora" to 0.0,
                "activo" to true,
                "fechaRegistro" to DateUtils.getCurrentDate()
            ),
            hashMapOf(
                "nombre" to "Carlos Rodríguez",
                "dni" to "87654321",
                "telefono" to "987654322",
                "modalidad" to "JORNAL",
                "tarifaHora" to 12.50,
                "activo" to true,
                "fechaRegistro" to DateUtils.getCurrentDate()
            ),
            hashMapOf(
                "nombre" to "Ana Martínez",
                "dni" to "98765432",
                "telefono" to "987654323",
                "modalidad" to "DESTAJO",
                "tarifaHora" to 0.0,
                "activo" to true,
                "fechaRegistro" to DateUtils.getCurrentDate()
            )
        )

        trabajadores.forEach { trabajador ->
            db.collection(FirebaseService.Collections.TRABAJADORES)
                .add(trabajador)
        }
    }
}