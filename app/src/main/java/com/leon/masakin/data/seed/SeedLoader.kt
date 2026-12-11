package com.leon.masakin.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.leon.masakin.data.local.IngredientEntity
import com.leon.masakin.data.local.MasakinDatabase
import com.leon.masakin.data.local.RecipeEntity
import com.leon.masakin.data.local.RecipeIngredientEntity
import com.leon.masakin.data.local.RecipeStepEntity
import com.leon.masakin.domain.logic.DietCheck

/** Memuat assets/recipes_seed.json ke database sekali saja, yaitu saat tabel resep masih kosong. */
class SeedLoader(
    private val context: Context,
    private val db: MasakinDatabase,
) {
    suspend fun seedIfEmpty() {
        val recipeDao = db.recipeDao()
        val empty = recipeDao.count() == 0
        if (!empty && recipeDao.countUnsynced() == 0) return
        val text = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        val seed = SeedParser.parse(text)
        db.withTransaction {
            // Cek ulang di dalam transaksi agar aman bila dipanggil bersamaan.
            if (recipeDao.count() == 0) {
                insert(seed)
            } else if (recipeDao.countUnsynced() > 0) {
                syncAttributes(seed)
            }
        }
    }

    /** Mengisi atribut resep yang sudah ada (setelah migrasi) berdasarkan nama resep di seed. */
    private suspend fun syncAttributes(seed: SeedFile) {
        seed.recipes.forEach { recipe ->
            db.recipeDao().updateAttributes(
                name = recipe.name,
                region = recipe.region,
                difficulty = recipe.difficulty,
                spiciness = recipe.spiciness,
                mealTime = recipe.mealTime,
                technique = recipe.technique,
                isVegetarian = DietCheck.isVegetarian(recipe.ingredients.map { it.name }),
            )
        }
    }

    private suspend fun insert(seed: SeedFile) {
        val ingredientDao = db.ingredientDao()
        val recipeDao = db.recipeDao()
        val idByName = HashMap<String, Long>()
        seed.ingredients.forEach { ing ->
            idByName[ing.name] = ingredientDao.insert(
                IngredientEntity(name = ing.name, category = ing.category, isStaple = ing.isStaple),
            )
        }
        seed.recipes.forEach { recipe ->
            val recipeId = recipeDao.insertRecipe(
                RecipeEntity(
                    name = recipe.name,
                    description = recipe.description,
                    category = recipe.category,
                    servings = recipe.servings,
                    cookTimeMinutes = recipe.cookTimeMinutes,
                    region = recipe.region,
                    difficulty = recipe.difficulty,
                    spiciness = recipe.spiciness,
                    mealTime = recipe.mealTime,
                    technique = recipe.technique,
                    isVegetarian = DietCheck.isVegetarian(recipe.ingredients.map { it.name }),
                ),
            )
            recipeDao.insertRecipeIngredients(
                recipe.ingredients.map { item ->
                    RecipeIngredientEntity(
                        recipeId = recipeId,
                        ingredientId = idByName.getValue(item.name),
                        amount = item.amount,
                        unit = item.unit,
                        note = item.note,
                        scalable = item.scalable,
                    )
                },
            )
            recipeDao.insertSteps(
                recipe.steps.mapIndexed { index, step ->
                    RecipeStepEntity(
                        recipeId = recipeId,
                        stepOrder = index + 1,
                        instruction = step.text,
                        timerSeconds = step.timerSeconds,
                    )
                },
            )
        }
    }

    private companion object {
        const val ASSET_NAME = "recipes_seed.json"
    }
}
