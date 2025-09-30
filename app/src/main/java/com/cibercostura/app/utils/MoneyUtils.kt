package com.cibercostura.app.utils

import java.text.NumberFormat
import java.util.Locale

object MoneyUtils {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    init {
        currencyFormat.currency = java.util.Currency.getInstance("PEN")
    }

    fun formatToSoles(amount: Double): String {
        return currencyFormat.format(amount)
    }

    fun formatToSoles(amount: String): String {
        return try {
            currencyFormat.format(amount.toDouble())
        } catch (e: Exception) {
            "S/ 0.00"
        }
    }

    fun calculateProductionTotal(cantidad: Int, pagoUnidad: Double): Double {
        return cantidad * pagoUnidad
    }

    fun calculateJornalTotal(horas: Double, tarifaHora: Double): Double {
        return horas * tarifaHora
    }
}