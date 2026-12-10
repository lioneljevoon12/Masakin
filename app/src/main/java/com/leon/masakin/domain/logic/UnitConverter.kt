package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.Units

/** Konversi ke metrik untuk toggle "Satuan asli / Metrik". */
object UnitConverter {
    private const val ML_PER_SDM = 15.0
    private const val ML_PER_SDT = 5.0
    private const val ML_PER_CUP = 240.0

    /** Perkiraan gram per sdm. Bahan di luar tabel tetap dalam ml. */
    private val GRAMS_PER_SDM = mapOf(
        "gula pasir" to 12.0,
        "tepung terigu" to 8.0,
        "tepung maizena" to 8.0,
        "garam" to 18.0,
        "minyak goreng" to 14.0,
        "kecap manis" to 18.0,
        "madu" to 21.0,
        "mentega" to 14.0,
        "susu cair" to 15.0,
        "santan" to 15.0,
        "air" to 15.0,
        "saus tomat" to 16.0,
    )

    fun toMetric(quantity: Quantity, ingredientName: String): Quantity {
        val amount = quantity.amount ?: return quantity
        val ml = when (quantity.unit) {
            Units.SDM -> ML_PER_SDM
            Units.SDT -> ML_PER_SDT
            Units.CUP -> ML_PER_CUP
            else -> return quantity // satuan hitung, massa, dan volume metrik tidak diubah
        }
        val gramsPerSdm = GRAMS_PER_SDM[ingredientName.trim().lowercase()]
        // Hanya sendok yang dikonversi ke gram; cup tetap ke ml.
        if (gramsPerSdm != null && quantity.unit != Units.CUP) {
            return Quantity(amount * ml / ML_PER_SDM * gramsPerSdm, Units.G)
        }
        return Quantity(amount * ml, Units.ML)
    }
}
