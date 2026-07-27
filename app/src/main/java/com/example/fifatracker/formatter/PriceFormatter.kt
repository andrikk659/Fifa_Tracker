package com.example.fifatracker.formatter

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {
    fun format(price: Long): String {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(price)
    }

    fun percentChange(current: Long, previous: Long?): Double? {
        if (previous == null || previous == 0L) return null
        return ((current - previous).toDouble() / previous.toDouble()) * 100.0
    }
}