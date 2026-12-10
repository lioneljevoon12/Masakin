package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Ingredient

/** Autocomplete bahan pada input kulkas. */
object IngredientSearch {
    const val MAX_SUGGESTIONS = 6

    /** Nama bahan disimpan lowercase, tanpa spasi di tepi, spasi ganda dirapatkan. */
    fun normalize(name: String): String = name.trim().replace(Regex("\\s+"), " ").lowercase()

    /** Bahan yang mengandung [query] (case-insensitive), tidak termasuk yang sudah di kulkas. Awalan didahulukan. */
    fun suggestions(
        master: List<Ingredient>,
        query: String,
        excludeIds: Set<Long>,
        limit: Int = MAX_SUGGESTIONS,
    ): List<Ingredient> {
        val needle = normalize(query)
        if (needle.isEmpty()) return emptyList()
        return master
            .filter { it.id !in excludeIds && it.name.contains(needle) }
            .sortedWith(compareByDescending<Ingredient> { it.name.startsWith(needle) }.thenBy { it.name })
            .take(limit)
    }

    /** Boleh menawarkan "Tambah sebagai bahan baru": teks tidak kosong dan belum ada di master. */
    fun canCreate(master: List<Ingredient>, query: String): Boolean {
        val needle = normalize(query)
        return needle.isNotEmpty() && master.none { it.name == needle }
    }
}
