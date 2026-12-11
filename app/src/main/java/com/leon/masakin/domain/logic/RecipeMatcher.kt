package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.MatchResult
import com.leon.masakin.domain.model.Recipe

/** Mencocokkan resep dengan isi kulkas. */
object RecipeMatcher {
    fun match(recipe: Recipe, pantryIds: Set<Long>): MatchResult {
        val needed = recipe.ingredients.map { it.ingredient }.filter { !it.isStaple }
        val (matched, missing) = needed.partition { it.id in pantryIds }
        val percent = if (needed.isEmpty()) 1.0 else matched.size.toDouble() / needed.size
        return MatchResult(recipe, percent, matched, missing)
    }

    /**
     * Hasil untuk layar Kulkas: resep 0% disembunyikan, diurutkan dari persentase tertinggi,
     * lalu bahan kurang paling sedikit, lalu waktu masak tercepat (terakhir nama, agar stabil).
     */
    fun rank(recipes: List<Recipe>, pantryIds: Set<Long>): List<MatchResult> =
        recipes.map { match(it, pantryIds) }
            .filter { it.matchPercent > 0.0 }
            .sortedWith(
                compareByDescending<MatchResult> { it.matchPercent }
                    .thenBy { it.missingCount }
                    .thenBy { it.recipe.cookTimeMinutes }
                    .thenBy { it.recipe.name },
            )

    /** Menyaring hasil [rank] berdasarkan jumlah bahan kurang; null berarti tanpa batas. */
    fun filterByMissing(matches: List<MatchResult>, maxMissing: Int?): List<MatchResult> =
        if (maxMissing == null) matches else matches.filter { it.missingCount <= maxMissing }
}
