package com.leon.masakin.domain.logic

/** Saran pengganti bahan yang masuk akal untuk masakan rumahan. Semua nama adalah bahan di master. */
object SubstitutionSuggester {
    private val SUBSTITUTES: Map<String, List<String>> = mapOf(
        "bawang bombay" to listOf("bawang merah"),
        "bawang merah" to listOf("bawang bombay"),
        "cabai rawit" to listOf("cabai merah"),
        "cabai merah" to listOf("cabai rawit"),
        "kecap manis" to listOf("gula merah"),
        "gula pasir" to listOf("gula merah", "madu"),
        "gula merah" to listOf("gula pasir"),
        "santan" to listOf("susu cair"),
        "daun bawang" to listOf("seledri"),
        "seledri" to listOf("daun bawang"),
        "kangkung" to listOf("bayam", "sawi hijau"),
        "bayam" to listOf("kangkung", "sawi hijau"),
        "sawi hijau" to listOf("bayam", "kangkung"),
        "kol" to listOf("sawi hijau"),
        "buncis" to listOf("kacang panjang"),
        "kacang panjang" to listOf("buncis"),
        "tempe" to listOf("tahu"),
        "tahu" to listOf("tempe"),
        "kentang" to listOf("singkong"),
        "singkong" to listOf("kentang"),
        "ikan lele" to listOf("ikan nila"),
        "ikan nila" to listOf("ikan lele"),
        "mentega" to listOf("minyak goreng"),
        "mie telur" to listOf("mie instan"),
        "mie instan" to listOf("mie telur"),
    )

    /** Seluruh pasangan bahan dan penggantinya, dipakai untuk memeriksa konsistensi dengan master. */
    val all: Map<String, List<String>> get() = SUBSTITUTES

    data class Suggestion(
        /** Semua pengganti yang disarankan. */
        val options: List<String>,
        /** Pengganti yang sudah ada di kulkas, mendahului sisanya. */
        val inPantry: List<String>,
    )

    /** null bila tidak ada saran untuk bahan [ingredientName]. */
    fun suggest(ingredientName: String, pantryNames: Set<String>): Suggestion? {
        val options = SUBSTITUTES[ingredientName] ?: return null
        return Suggestion(options = options, inPantry = options.filter { it in pantryNames })
    }
}
