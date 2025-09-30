package com.cibercostura.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.cibercostura.app.admin.DashboardActivity
import com.cibercostura.app.trabajador.RegistroProduccionActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar Firebase
        FirebaseApp.initializeApp(this)
        db = FirebaseFirestore.getInstance()

        // Probar conexión con Firestore
        probarConexionFirebase()

        // Configurar botones
        val btnAdmin = findViewById<Button>(R.id.btnAdmin)
        val btnTrabajador = findViewById<Button>(R.id.btnTrabajador)

        btnAdmin.setOnClickListener {
            // CORRECCIÓN: Usar la clase directamente con importación
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
        }

        btnTrabajador.setOnClickListener {
            // CORRECCIÓN: Usar la clase directamente con importación
            val intent = Intent(this, RegistroProduccionActivity::class.java)
            startActivity(intent)
        }
    }

    private fun probarConexionFirebase() {
        val testData = hashMapOf(
            "mensaje" to "Hola Firebase!",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("test")
            .add(testData)
            .addOnSuccessListener { docRef ->
                Log.d("FIREBASE", "Documento agregado con ID: ${docRef.id}")
            }
            .addOnFailureListener { e ->
                Log.e("FIREBASE", "Error al escribir documento", e)
            }
    }
}