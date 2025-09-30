package com.cibercostura.app.services

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object FirebaseService {
    val db: FirebaseFirestore = Firebase.firestore

    // Constantes de colecciones
    object Collections {
        const val TRABAJADORES = "trabajadores"
        const val OPERACIONES = "operaciones"
        const val PRODUCCION = "produccion"
        const val JORNALES = "jornales"
        const val CONFIGURACION = "configuracion"
        const val TEST = "test"
    }

    // Funciones de utilidad
    fun generateId(): String {
        return System.currentTimeMillis().toString()
    }

    fun getCurrentDate(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    }

    fun getCurrentTime(): String {
        return java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
    }
}