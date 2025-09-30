package com.cibercostura.app.models

data class Trabajador(
    val id: String = "",
    val nombre: String = "",
    val dni: String = "",
    val telefono: String = "",
    val modalidad: String = "", // "JORNAL" o "DESTAJO"
    val tarifaHora: Double = 0.0,
    val activo: Boolean = true,
    val fechaRegistro: String = ""
)