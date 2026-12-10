package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.RecipeIngredient

/** Skala porsi: factor = porsiTarget / porsiAsli, hanya untuk bahan scalable dengan jumlah. */
object PortionScaler {
    const val MIN_SERVINGS = 1
    const val MAX_SERVINGS = 20

    fun clampServings(value: Int): Int = value.coerceIn(MIN_SERVINGS, MAX_SERVINGS)

    fun scale(item: RecipeIngredient, originalServings: Int, targetServings: Int): Quantity {
        val amount = item.amount
        if (!item.scalable || amount == null) return Quantity(amount, item.unit)
        // Kali dulu baru bagi supaya hasil seperti 4,5 tidak meleset akibat pembulatan desimal.
        return Quantity(amount * targetServings / originalServings.coerceAtLeast(1), item.unit)
    }
}
