package com.leon.masakin.data.seed

import kotlinx.serialization.Serializable

/** Model JSON untuk assets/recipes_seed.json. */
@Serializable
data class SeedFile(
    val ingredients: List<SeedIngredient>,
    val recipes: List<SeedRecipe>,
)

@Serializable
data class SeedIngredient(
    val name: String,
    val category: String,
    val isStaple: Boolean = false,
)

@Serializable
data class SeedRecipe(
    val name: String,
    val category: String,
    val description: String = "",
    val servings: Int,
    val cookTimeMinutes: Int,
    val region: String,
    val difficulty: String,
    val spiciness: Int,
    val mealTime: String,
    val technique: String,
    val ingredients: List<SeedRecipeIngredient>,
    val steps: List<SeedStep>,
)

@Serializable
data class SeedRecipeIngredient(
    val name: String,
    val amount: Double? = null,
    val unit: String? = null,
    val note: String = "",
    val scalable: Boolean = true,
)

@Serializable
data class SeedStep(
    val text: String,
    val timerSeconds: Int? = null,
)
