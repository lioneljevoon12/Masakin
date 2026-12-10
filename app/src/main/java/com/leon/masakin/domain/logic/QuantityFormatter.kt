package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.Units
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Format tampilan takaran (bahasa Indonesia). Semua pembulatan half-up:
 * setengah dibulatkan ke atas, dan desimal memakai koma tanpa nol di belakang.
 */
object QuantityFormatter {
    const val TO_TASTE = "secukupnya"

    private val HALF_UNITS = setOf(
        Units.SIUNG, Units.BUAH, Units.LEMBAR, Units.BATANG,
        Units.RUAS, Units.IKAT, Units.BUNGKUS, Units.POTONG,
    )

    fun format(quantity: Quantity): String {
        val amount = quantity.amount ?: return TO_TASTE
        return when (val unit = quantity.unit) {
            null -> decimal(roundHalfUp(amount, 1), 1)
            Units.G -> formatMetric(amount, Units.G, Units.KG)
            Units.KG -> formatMetric(amount * 1000, Units.G, Units.KG)
            Units.ML -> formatMetric(amount, Units.ML, Units.L)
            Units.L -> formatMetric(amount * 1000, Units.ML, Units.L)
            Units.SDM, Units.SDT, Units.CUP -> formatSpoon(amount, unit)
            Units.BUTIR -> "${maxOf(1.0, roundHalfUp(amount, 0)).toInt()} ${Units.BUTIR}"
            in HALF_UNITS -> "${fraction(maxOf(0.5, roundHalfUp(amount * 2, 0) / 2))} $unit"
            else -> "${decimal(amount, 2)} $unit"
        }
    }

    /** g/ml: <10 satu desimal, 10..<50 bulat, >=50 kelipatan 5; >=1000 jadi kg/l. */
    private fun formatMetric(base: Double, baseUnit: String, bigUnit: String): String {
        val rounded = when {
            base < 10 -> maxOf(0.1, roundHalfUp(base, 1))
            base < 50 -> roundHalfUp(base, 0)
            else -> roundHalfUp(base / 5, 0) * 5
        }
        return if (rounded >= 1000) {
            "${decimal(rounded / 1000, 2)} $bigUnit"
        } else {
            "${decimal(rounded, 1)} $baseUnit"
        }
    }

    /** sdm/sdt/cup: kelipatan 1/4 terdekat, minimal 1/4; sdt >= 3 menjadi sdm. */
    private fun formatSpoon(amount: Double, unit: String): String {
        val quarter = roundQuarter(amount)
        if (unit == Units.SDT && quarter >= 3.0) {
            return "${fraction(roundQuarter(amount / 3))} ${Units.SDM}"
        }
        return "${fraction(quarter)} $unit"
    }

    private fun roundQuarter(value: Double): Double = maxOf(0.25, roundHalfUp(value * 4, 0) / 4)

    /** Menampilkan kelipatan 1/4 dengan simbol pecahan, mis. 1,5 -> "1½". */
    private fun fraction(value: Double): String {
        val whole = value.toInt()
        val symbol = when (((value - whole) * 4).toInt()) {
            1 -> "¼"
            2 -> "½"
            3 -> "¾"
            else -> ""
        }
        return if (whole == 0 && symbol.isNotEmpty()) symbol else "$whole$symbol"
    }

    private fun roundHalfUp(value: Double, scale: Int): Double =
        BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).toDouble()

    private fun decimal(value: Double, maxScale: Int): String =
        BigDecimal.valueOf(value).setScale(maxScale, RoundingMode.HALF_UP)
            .stripTrailingZeros().toPlainString().replace('.', ',')
}
