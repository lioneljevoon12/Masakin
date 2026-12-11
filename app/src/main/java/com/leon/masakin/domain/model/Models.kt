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

/** Daerah asal masakan. "Nusantara" dipakai untuk masakan umum yang dikenal di mana-mana. */
object Regions {
    const val NUSANTARA = "Nusantara"
    const val JAWA = "Jawa"
    const val SUNDA = "Sunda"
    const val BETAWI = "Betawi"
    const val SUMATRA = "Sumatra"
    const val SULAWESI = "Sulawesi"
    const val BALI = "Bali"
    const val KALIMANTAN = "Kalimantan"

    val ALL = listOf(NUSANTARA, JAWA, SUNDA, BETAWI, SUMATRA, SULAWESI, BALI, KALIMANTAN)
}

object Difficulties {
    const val EASY = "Mudah"
    const val MEDIUM = "Sedang"
    const val HARD = "Sulit"

    val ALL = listOf(EASY, MEDIUM, HARD)
}

object MealTimes {
    const val BREAKFAST = "Sarapan"
    const val MAIN = "Makan Utama"
    const val SNACK = "Camilan"

    val ALL = listOf(BREAKFAST, MAIN, SNACK)
}

object Techniques {
    const val FRY = "Goreng"
    const val SAUTE = "Tumis"
    const val BOIL = "Rebus"
    const val STEAM = "Kukus"
    const val PAN_BAKE = "Panggang"

    val ALL = listOf(FRY, SAUTE, BOIL, STEAM, PAN_BAKE)
}

/** Tingkat pedas 0 (tidak pedas) sampai 3 (sangat pedas). */
object Spiciness {
    const val NONE = 0
    const val MAX = 3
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
    val region: String = Regions.NUSANTARA,
    val difficulty: String = Difficulties.EASY,
    /** 0..[Spiciness.MAX] */
    val spiciness: Int = Spiciness.NONE,
    val mealTime: String = MealTimes.MAIN,
    val technique: String = Techniques.FRY,
    /** Tanpa daging, unggas, ikan, dan seafood. Telur dan susu masih termasuk. */
    val isVegetarian: Boolean = false,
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
