package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.ShoppingEntry

/** Menentukan bahan resep yang perlu dibeli. */
object ShoppingPlanner {
    /**
     * Bahan yang belum ada di kulkas, dengan jumlah sesuai [servings] yang dipilih.
     * Bahan dasar (garam, air, dll.) tidak ikut karena dianggap selalu tersedia.
     */
    fun missingEntries(recipe: Recipe, servings: Int, pantryIds: Set<Long>): List<ShoppingEntry> =
        recipe.ingredients
            .filter { !it.ingredient.isStaple && it.ingredient.id !in pantryIds }
            .map { ShoppingEntry(it.ingredient.id, PortionScaler.scale(it, recipe.servings, servings)) }
}
