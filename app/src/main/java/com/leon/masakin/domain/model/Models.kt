package com.leon.masakin.domain.model

/** Kategori bahan yang dikenal. Disimpan sebagai teks di database. */
object IngredientCategories {
    const val VEGETABLE = "Sayuran"
    const val PROTEIN = "Protein"
    const val SPICE = "Bumbu"
    const val CARB = "Karbohidrat"
    const val DAIRY_EGG = "Susu & Telur"
    const val OTHER = "Lainnya"

    /** Urutan tampil (mis. pada daftar belanja). */
    val ALL = listOf(VEGETABLE, PROTEIN, SPICE, CARB, DAIRY_EGG, OTHER)
}

/** Satuan takaran yang dikenal aplikasi. */
object Units {
    const val G = "g"
    const val KG = "kg"
    const val ML = "ml"
    const val L = "l"
    const val SDM = "sdm"
    const val SDT = "sdt"
    const val CUP = "cup"
    const val SIUNG = "siung"
    const val BUTIR = "butir"
    const val BUAH = "buah"
    const val LEMBAR = "lembar"
    const val BATANG = "batang"
    const val RUAS = "ruas"
    const val IKAT = "ikat"
    const val BUNGKUS = "bungkus"
    const val POTONG = "potong"

    val KNOWN = setOf(G, KG, ML, L, SDM, SDT, CUP, SIUNG, BUTIR, BUAH, LEMBAR, BATANG, RUAS, IKAT, BUNGKUS, POTONG)
}

data class Ingredient(
    val id: Long,
    val name: String,
    val category: String,
    val isStaple: Boolean,
)

data class RecipeIngredient(
    val ingredient: Ingredient,
    /** null berarti "secukupnya". */
    val amount: Double?,
    val unit: String?,
    val note: String,
    val scalable: Boolean,
)

data class Step(
    val order: Int,
    val instruction: String,
    val timerSeconds: Int?,
)

data class Recipe(
    val id: Long,
    val name: String,
    val description: String,
    val category: String,
    val servings: Int,
    val cookTimeMinutes: Int,
    val isFavorite: Boolean,
    val ingredients: List<RecipeIngredient>,
    val steps: List<Step>,
)

/** Hasil pencocokan satu resep dengan isi kulkas. Bahan staple tidak dihitung. */
data class MatchResult(
    val recipe: Recipe,
    /** 0.0..1.0 */
    val matchPercent: Double,
    val matchedIngredients: List<Ingredient>,
    val missingIngredients: List<Ingredient>,
) {
    val missingCount: Int get() = missingIngredients.size

    /** Semua bahan non-staple sudah ada ("Siap masak"). */
    val isReady: Boolean get() = missingIngredients.isEmpty()

    /** Persentase bulat untuk ditampilkan. */
    val percentLabel: Int get() = Math.round(matchPercent * 100).toInt()
}
