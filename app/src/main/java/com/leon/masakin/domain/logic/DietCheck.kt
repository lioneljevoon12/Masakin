package com.leon.masakin.domain.logic

/** Penentuan resep vegetarian dari daftar nama bahannya. */
object DietCheck {
    /** Bahan asal hewan selain telur dan susu. Terasi, saus tiram, dan kaldu bubuk dihitung karena berbahan seafood atau daging. */
    private val ANIMAL_BASED = setOf(
        "ayam", "daging sapi", "ikan lele", "ikan nila", "ikan tongkol", "ikan teri", "udang",
        "terasi", "saus tiram", "kaldu bubuk",
    )

    fun isVegetarian(ingredientNames: List<String>): Boolean = ingredientNames.none { it in ANIMAL_BASED }
}
