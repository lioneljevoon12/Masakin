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

    /**
     * Rencana belanja untuk beberapa resep sekaligus (porsi asli tiap resep). Kuncinya id resep;
     * resep yang semua bahannya sudah ada tetap muncul dengan daftar kosong agar barisnya lama bisa dibersihkan.
     */
    fun planEntries(recipes: List<Recipe>, pantryIds: Set<Long>): Map<Long, List<ShoppingEntry>> =
        recipes.associate { it.id to missingEntries(it, it.servings, pantryIds) }
}
