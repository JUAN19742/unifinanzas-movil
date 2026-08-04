package com.unifinanzas.mobile.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

fun BigDecimal.toCurrencyString(): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(this)

fun goalTypeLabel(goalType: String): String = when (goalType) {
    "ACADEMIC" -> "Académica"
    "PERSONAL" -> "Personal"
    "WORK" -> "Laboral"
    "FINANCIAL" -> "Financiera"
    "SOCIAL" -> "Social"
    else -> goalType
}
