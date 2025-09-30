package com.cibercostura.app.models

data class Produccion(
    val id: String = "",
    val trabajadorId: String = "",
    val trabajadorNombre: String = "",
    val operacionId: String = "",
    val operacionNombre: String = "",
    val cantidad: Int = 0,
    val pagoUnidad: Double = 0.0,
    val fecha: String = "",
    val total: Double = 0.0
) {
    fun calcularTotal(): Double {
        return cantidad * pagoUnidad
    }
}