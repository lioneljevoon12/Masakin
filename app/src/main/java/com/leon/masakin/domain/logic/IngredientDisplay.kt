package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.RecipeIngredient

/** Menyusun skala -> konversi -> format menjadi teks takaran siap tampil. */
object IngredientDisplay {
    fun quantityText(
        item: RecipeIngredient,
        originalServings: Int,
        targetServings: Int,
        metric: Boolean,
    ): String {
        val scaled = PortionScaler.scale(item, originalServings, targetServings)
        val quantity = if (metric) UnitConverter.toMetric(scaled, item.ingredient.name) else scaled
        return QuantityFormatter.format(quantity)
    }
}
