package com.tejaratnama.app.util

object LandedCost {
    data class Inputs(
        val turkeyPriceTry: Double,
        val rate: Double,
        val shippingTry: Double = 0.0,
        val customsTry: Double = 0.0,
        val otherTry: Double = 0.0
    )

    data class Result(
        val turkeyInToman: Double,
        val shippingInToman: Double,
        val customsInToman: Double,
        val otherInToman: Double,
        val totalInToman: Double
    )

    fun calculate(inputs: Inputs): Result {
        val tr = inputs.turkeyPriceTry * inputs.rate
        val sh = inputs.shippingTry * inputs.rate
        val cu = inputs.customsTry * inputs.rate
        val ot = inputs.otherTry * inputs.rate
        return Result(
            turkeyInToman = tr,
            shippingInToman = sh,
            customsInToman = cu,
            otherInToman = ot,
            totalInToman = tr + sh + cu + ot
        )
    }

    fun isValidRate(rate: Double): Boolean = rate > 0.0

    fun formatUnknown(value: Double?): String {
        return if (value == null || value <= 0.0) "محاسبه‌نشده" else PriceFormatter.formatPrice(value, "Toman")
    }
}

object PriceAlertValidator {
    fun isValid(floor: String, ceiling: String): Boolean {
        val fBlank = floor.isBlank()
        val cBlank = ceiling.isBlank()
        if (fBlank && cBlank) return false
        val f = if (fBlank) null else floor.toDoubleOrNull()
        val c = if (cBlank) null else ceiling.toDoubleOrNull()
        if (!fBlank && f == null) return false
        if (!cBlank && c == null) return false
        if (f != null && f < 0) return false
        if (c != null && c < 0) return false
        if (f != null && c != null && f > c) return false
        return true
    }
}
