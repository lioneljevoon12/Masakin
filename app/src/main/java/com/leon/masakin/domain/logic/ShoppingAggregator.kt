package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.ShoppingGroup
import com.leon.masakin.domain.model.ShoppingItem
import com.leon.masakin.domain.model.ShoppingLine
import com.leon.masakin.domain.model.ShoppingList
import com.leon.masakin.domain.model.Units

/**
 * Menggabungkan baris belanja mentah (satu per resep) menjadi daftar yang rapi.
 *
 * Baris digabung bila bahannya sama, status centangnya sama, dan satuannya sekeluarga:
 * massa (g, kg), volume (ml, l, sdm, sdt, cup), atau satuan hitung yang identik.
 * Satuan yang tidak bisa dijumlahkan tetap menjadi baris terpisah.
 */
object ShoppingAggregator {
    private const val ML_PER_SDM = 15.0
    private const val ML_PER_SDT = 5.0
    private const val ML_PER_CUP = 240.0

    private enum class Family { Mass, Volume, Count, ToTaste }

    private data class Bucket(val ingredientId: Long, val family: Family, val countUnit: String?, val checked: Boolean)

    fun aggregate(items: List<ShoppingItem>): ShoppingList {
        val lines = items
            .groupBy { Bucket(it.ingredient.id, familyOf(it), countUnitOf(it), it.checked) }
            .values
            .map(::mergeBucket)

        val toBuy = lines.filter { !it.checked }
            .groupBy { it.ingredient.category }
            .map { (category, group) -> ShoppingGroup(category, group.sortedBy { it.ingredient.name }) }
            .sortedBy { categoryRank(it.category) }
        val bought = lines.filter { it.checked }.sortedBy { it.ingredient.name }
        return ShoppingList(toBuy = toBuy, bought = bought)
    }

    private fun categoryRank(category: String): Int =
        IngredientCategories.ALL.indexOf(category).let { if (it < 0) IngredientCategories.ALL.size else it }

    private fun familyOf(item: ShoppingItem): Family = when {
        item.amount == null -> Family.ToTaste
        item.unit == Units.G || item.unit == Units.KG -> Family.Mass
        item.unit in VOLUME_UNITS -> Family.Volume
        else -> Family.Count
    }

    /** Satuan hitung hanya digabung bila identik, jadi satuannya ikut menjadi kunci. */
    private fun countUnitOf(item: ShoppingItem): String? =
        if (familyOf(item) == Family.Count) item.unit else null

    private fun mergeBucket(rows: List<ShoppingItem>): ShoppingLine {
        val first = rows.first()
        return ShoppingLine(
            ingredient = first.ingredient,
            quantity = mergedQuantity(rows),
            checked = first.checked,
            itemIds = rows.map { it.id },
        )
    }

    private fun mergedQuantity(rows: List<ShoppingItem>): Quantity {
        val first = rows.first()
        return when (familyOf(first)) {
            Family.ToTaste -> Quantity(null, null)
            Family.Count -> Quantity(rows.sumOf { it.amount ?: 0.0 }, first.unit)
            Family.Mass -> sumIn(rows, Units.G) { unit, amount -> if (unit == Units.KG) amount * 1000 else amount }
            Family.Volume -> sumIn(rows, Units.ML, ::toMilliliters)
        }
    }

    /** Satuan sama dijumlahkan apa adanya; campuran dikonversi ke satuan dasar [baseUnit]. */
    private fun sumIn(rows: List<ShoppingItem>, baseUnit: String, toBase: (String?, Double) -> Double): Quantity {
        val sameUnit = rows.map { it.unit }.distinct().singleOrNull()
        return if (sameUnit != null) {
            Quantity(rows.sumOf { it.amount ?: 0.0 }, sameUnit)
        } else {
            Quantity(rows.sumOf { toBase(it.unit, it.amount ?: 0.0) }, baseUnit)
        }
    }

    private fun toMilliliters(unit: String?, amount: Double): Double = amount * when (unit) {
        Units.L -> 1000.0
        Units.SDM -> ML_PER_SDM
        Units.SDT -> ML_PER_SDT
        Units.CUP -> ML_PER_CUP
        else -> 1.0
    }

    private val VOLUME_UNITS = setOf(Units.ML, Units.L, Units.SDM, Units.SDT, Units.CUP)
}
