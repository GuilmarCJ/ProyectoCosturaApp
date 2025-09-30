package com.cibercostura.app.models


data class Operacion(
    val id: String = "",
    val nombre: String = "",
    val pagoUnidad: Double = 0.0,
    val activa: Boolean = true,
    val fechaCreacion: String = ""
)