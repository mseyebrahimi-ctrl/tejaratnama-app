package com.tejaratnama.app.util

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {
    fun formatPrice(value: Double, currency: String): String {
        val locale = Locale.US
        val nf = NumberFormat.getNumberInstance(locale)
        if (currency == "TRY" || currency == "Toman") {
            nf.minimumFractionDigits = 0
            nf.maximumFractionDigits = if (currency == "TRY") 2 else 0
        }
        return nf.format(value) + " " + currency
    }

    fun priceDifferencePercent(iranPrice: Double, turkeyPriceTry: Double, rate: Double): Double {
        val turkeyInToman = turkeyPriceTry * rate
        if (turkeyInToman == 0.0) return 0.0
        return ((iranPrice - turkeyInToman) / turkeyInToman) * 100.0
    }

    fun formatPercent(value: Double, lang: String): String {
        val separator = if (lang == "fa") '.' else ','
        val number = String.format(Locale.US, "%.1f", value).replace('.', separator)
        return "$number%"
    }
}
