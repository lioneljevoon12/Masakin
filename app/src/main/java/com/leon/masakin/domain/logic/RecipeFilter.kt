package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Recipe

/** Pencarian nama (case-insensitive), filter kategori, dan filter favorit. */
object RecipeFilter {
    fun categories(recipes: List<Recipe>): List<String> =
        recipes.map { it.category }.distinct().sorted()

    fun filter(
        recipes: List<Recipe>,
        query: String,
        category: String?,
        favoritesOnly: Boolean,
    ): List<Recipe> {
        val needle = query.trim()
        return recipes.filter { recipe ->
            (needle.isEmpty() || recipe.name.contains(needle, ignoreCase = true)) &&
                (category == null || recipe.category == category) &&
                (!favoritesOnly || recipe.isFavorite)
        }
    }
}
