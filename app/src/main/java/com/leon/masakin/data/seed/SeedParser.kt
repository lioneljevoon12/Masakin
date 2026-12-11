package com.leon.masakin.data.seed

import com.leon.masakin.domain.model.Difficulties
import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.MealTimes
import com.leon.masakin.domain.model.Regions
import com.leon.masakin.domain.model.Spiciness
import com.leon.masakin.domain.model.Techniques
import com.leon.masakin.domain.model.Units
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Dilempar bila file seed rusak atau tidak konsisten. Pesannya menyebut lokasi masalah. */
class SeedException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

/** Parsing + validasi seed tanpa dependensi Android, sehingga bisa diuji unit test. */
object SeedParser {
    private val json = Json { ignoreUnknownKeys = false }

    fun parse(text: String): SeedFile {
        val seed = try {
            json.decodeFromString<SeedFile>(text)
        } catch (e: SerializationException) {
            throw SeedException("Format recipes_seed.json tidak valid: ${e.message}", e)
        }
        validate(seed)
        return seed
    }

    fun validate(seed: SeedFile) {
        val names = HashSet<String>()
        seed.ingredients.forEach { ing ->
            if (ing.name != ing.name.trim().lowercase()) {
                fail("Bahan '${ing.name}' harus huruf kecil tanpa spasi di tepi")
            }
            if (!names.add(ing.name)) fail("Bahan '${ing.name}' terdaftar ganda di master ingredients")
            if (ing.category !in IngredientCategories.ALL) {
                fail("Bahan '${ing.name}' memakai kategori tidak dikenal: '${ing.category}'")
            }
        }
        val recipeNames = HashSet<String>()
        seed.recipes.forEach { recipe ->
            if (!recipeNames.add(recipe.name)) fail("Resep '${recipe.name}' terdaftar ganda")
            if (recipe.servings < 1) fail("Resep '${recipe.name}': porsi harus minimal 1")
            if (recipe.region !in Regions.ALL) fail("Resep '${recipe.name}': daerah '${recipe.region}' tidak dikenal")
            if (recipe.difficulty !in Difficulties.ALL) {
                fail("Resep '${recipe.name}': kesulitan '${recipe.difficulty}' tidak dikenal")
            }
            if (recipe.spiciness !in Spiciness.NONE..Spiciness.MAX) {
                fail("Resep '${recipe.name}': tingkat pedas harus 0..${Spiciness.MAX}")
            }
            if (recipe.mealTime !in MealTimes.ALL) {
                fail("Resep '${recipe.name}': waktu makan '${recipe.mealTime}' tidak dikenal")
            }
            if (recipe.technique !in Techniques.ALL) {
                fail("Resep '${recipe.name}': teknik '${recipe.technique}' tidak dikenal")
            }
            if (recipe.steps.isEmpty()) fail("Resep '${recipe.name}' tidak punya langkah")
            if (recipe.ingredients.isEmpty()) fail("Resep '${recipe.name}' tidak punya bahan")
            val used = HashSet<String>()
            recipe.ingredients.forEach { item ->
                if (item.name !in names) {
                    fail("Resep '${recipe.name}': bahan '${item.name}' tidak ada di master ingredients")
                }
                if (!used.add(item.name)) fail("Resep '${recipe.name}': bahan '${item.name}' muncul dua kali")
                if (item.unit != null && item.unit !in Units.KNOWN) {
                    fail("Resep '${recipe.name}': satuan '${item.unit}' pada '${item.name}' tidak dikenal")
                }
                if (item.amount != null) {
                    if (item.amount <= 0) fail("Resep '${recipe.name}': jumlah '${item.name}' harus positif")
                    if (item.unit == null) fail("Resep '${recipe.name}': '${item.name}' punya jumlah tanpa satuan")
                }
            }
        }
    }

    private fun fail(message: String): Nothing = throw SeedException(message)
}
