package com.cibercostura.app.models

data class Jornal(
    val id: String = "",
    val trabajadorId: String = "",
    val trabajadorNombre: String = "",
    val fecha: String = "",
    val horaEntrada: String = "",
    val horaSalida: String = "",
    val horasTrabajadas: Double = 0.0,
    val tarifaHora: Double = 0.0,
    val total: Double = 0.0
) {
    fun calcularTotal(): Double {
        return horasTrabajadas * tarifaHora
    }
}