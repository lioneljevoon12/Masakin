package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.DetectedLabel
import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.ScannedIngredient

/**
 * Menerjemahkan label bahasa Inggris dari pengenal gambar ke bahan di master.
 * Label umum seperti "Food" atau "Vegetable" sengaja tidak dipetakan karena tidak spesifik.
 */
object LabelMapper {
    const val DEFAULT_MIN_CONFIDENCE = 0.5f

    private val LABEL_TO_INGREDIENT: Map<String, String> = mapOf(
        "egg" to "telur", "eggs" to "telur", "chicken egg" to "telur",
        "tomato" to "tomat", "plum tomato" to "tomat", "cherry tomato" to "tomat",
        "carrot" to "wortel", "baby carrot" to "wortel",
        "potato" to "kentang", "russet burbank potato" to "kentang",
        "onion" to "bawang bombay", "red onion" to "bawang merah", "shallot" to "bawang merah",
        "garlic" to "bawang putih",
        "cabbage" to "kol", "napa cabbage" to "kol", "savoy cabbage" to "kol",
        "corn" to "jagung manis", "sweet corn" to "jagung manis", "maize" to "jagung manis",
        "banana" to "pisang", "banana family" to "pisang", "cooking plantain" to "pisang",
        "cucumber" to "timun",
        "eggplant" to "terong", "aubergine" to "terong",
        "chili pepper" to "cabai merah", "chili" to "cabai merah", "bird's eye chili" to "cabai rawit",
        "mushroom" to "jamur tiram", "oyster mushroom" to "jamur tiram",
        "spinach" to "bayam",
        "green bean" to "buncis", "string bean" to "buncis", "bean" to "buncis",
        "cassava" to "singkong", "tapioca" to "singkong",
        "chicken" to "ayam", "chicken meat" to "ayam", "poultry" to "ayam",
        "beef" to "daging sapi", "steak" to "daging sapi",
        "shrimp" to "udang", "prawn" to "udang",
        "tofu" to "tahu", "tempeh" to "tempe",
        "ginger" to "jahe", "turmeric" to "kunyit", "lemongrass" to "serai",
        "rice" to "beras", "white rice" to "beras",
        "noodle" to "mie telur", "instant noodle" to "mie instan",
        "bread" to "roti tawar",
        "cheese" to "keju", "milk" to "susu cair", "butter" to "mentega", "honey" to "madu",
        "peanut" to "kacang tanah",
        "coconut" to "kelapa parut",
        "spring onion" to "daun bawang", "scallion" to "daun bawang", "green onion" to "daun bawang",
        "celery" to "seledri", "basil" to "kemangi",
        "bean sprout" to "tauge", "mung bean" to "kacang hijau",
        "chayote" to "labu siam", "tamarind" to "asam jawa",
        "garlic bulb" to "bawang putih",
    )

    /** Label yang dikenali oleh tabel pemetaan (huruf kecil), untuk diuji dan didokumentasikan. */
    val knownLabels: Set<String> get() = LABEL_TO_INGREDIENT.keys

    /** Nama bahan tujuan semua label, untuk memeriksa konsistensi dengan master. */
    val targetNames: Set<String> get() = LABEL_TO_INGREDIENT.values.toSet()

    /**
     * Mengembalikan bahan unik (diambil dari label dengan keyakinan tertinggi) yang ada di [master],
     * diurutkan dari keyakinan tertinggi. Label di bawah [minConfidence] diabaikan.
     */
    fun map(
        labels: List<DetectedLabel>,
        master: List<Ingredient>,
        minConfidence: Float = DEFAULT_MIN_CONFIDENCE,
    ): List<ScannedIngredient> {
        val byName = master.associateBy { it.name }
        return labels
            .filter { it.confidence >= minConfidence }
            .sortedByDescending { it.confidence }
            .mapNotNull { label ->
                val name = LABEL_TO_INGREDIENT[label.text.trim().lowercase()] ?: return@mapNotNull null
                byName[name]?.let { ScannedIngredient(it, label.text, label.confidence) }
            }
            .distinctBy { it.ingredient.id }
    }
}
