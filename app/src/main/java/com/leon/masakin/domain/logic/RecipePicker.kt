package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Recipe
import kotlin.random.Random

/** Memilih satu resep untuk fitur "Masak apa hari ini?". */
object RecipePicker {
    /**
     * Bila kulkas berisi, pilih acak dari resep yang paling lengkap bahannya (yang siap masak bila ada,
     * kalau tidak yang persentasenya tertinggi). Bila kulkas kosong, pilih acak dari semua [recipes].
     * Resep dengan 0% kecocokan hanya dipilih bila tidak ada yang lain. Mengembalikan null untuk daftar kosong.
     */
    fun pick(recipes: List<Recipe>, pantryIds: Set<Long>, random: Random = Random.Default): Recipe? {
        if (recipes.isEmpty()) return null
        if (pantryIds.isEmpty()) return recipes.random(random)
        val matches = recipes.map { RecipeMatcher.match(it, pantryIds) }
        val best = matches.maxOf { it.matchPercent }
        val pool = if (best > 0.0) matches.filter { it.matchPercent == best } else matches
        return pool.random(random).recipe
    }
}
