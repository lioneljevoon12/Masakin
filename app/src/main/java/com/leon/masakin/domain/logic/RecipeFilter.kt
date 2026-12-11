package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Recipe

/**
 * Semua pilihan filter di tab Resep. Himpunan kosong berarti "tidak dibatasi" untuk atribut itu.
 * Beberapa nilai dalam satu atribut bersifat "atau"; antar atribut bersifat "dan".
 */
data class RecipeCriteria(
    val query: String = "",
    val category: String? = null,
    val favoritesOnly: Boolean = false,
    val regions: Set<String> = emptySet(),
    val difficulties: Set<String> = emptySet(),
    val mealTimes: Set<String> = emptySet(),
    val techniques: Set<String> = emptySet(),
    /** Batas atas tingkat pedas; null berarti semua tingkat. */
    val maxSpiciness: Int? = null,
    val vegetarianOnly: Boolean = false,
) {
    /** Jumlah filter lanjutan yang aktif (yang diatur lewat lembar filter, bukan chip kategori). */
    val advancedCount: Int
        get() = listOf(
            regions.isNotEmpty(),
            difficulties.isNotEmpty(),
            mealTimes.isNotEmpty(),
            techniques.isNotEmpty(),
            maxSpiciness != null,
            vegetarianOnly,
        ).count { it }

    /** Mengosongkan filter lanjutan tetapi mempertahankan pencarian, kategori, dan favorit. */
    fun clearAdvanced(): RecipeCriteria = copy(
        regions = emptySet(),
        difficulties = emptySet(),
        mealTimes = emptySet(),
        techniques = emptySet(),
        maxSpiciness = null,
        vegetarianOnly = false,
    )
}

/** Menambah [value] ke himpunan bila belum ada, menghapusnya bila sudah ada. */
fun Set<String>.toggled(value: String): Set<String> = if (value in this) this - value else this + value

/** Versi untuk himpunan id. */
fun Set<Long>.toggledId(value: Long): Set<Long> = if (value in this) this - value else this + value

/** Pencarian nama (case-insensitive), filter kategori, favorit, dan atribut resep. */
object RecipeFilter {
    fun categories(recipes: List<Recipe>): List<String> =
        recipes.map { it.category }.distinct().sorted()

    fun filter(
        recipes: List<Recipe>,
        query: String,
        category: String?,
        favoritesOnly: Boolean,
    ): List<Recipe> = filter(recipes, RecipeCriteria(query = query, category = category, favoritesOnly = favoritesOnly))

    fun filter(recipes: List<Recipe>, criteria: RecipeCriteria): List<Recipe> {
        val needle = criteria.query.trim()
        return recipes.filter { recipe ->
            (needle.isEmpty() || recipe.name.contains(needle, ignoreCase = true)) &&
                (criteria.category == null || recipe.category == criteria.category) &&
                (!criteria.favoritesOnly || recipe.isFavorite) &&
                (criteria.regions.isEmpty() || recipe.region in criteria.regions) &&
                (criteria.difficulties.isEmpty() || recipe.difficulty in criteria.difficulties) &&
                (criteria.mealTimes.isEmpty() || recipe.mealTime in criteria.mealTimes) &&
                (criteria.techniques.isEmpty() || recipe.technique in criteria.techniques) &&
                (criteria.maxSpiciness == null || recipe.spiciness <= criteria.maxSpiciness) &&
                (!criteria.vegetarianOnly || recipe.isVegetarian)
        }
    }
}
