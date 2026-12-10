package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.RecipeIngredient

fun item(
    name: String,
    amount: Double?,
    unit: String?,
    scalable: Boolean = true,
    staple: Boolean = false,
    id: Long = name.hashCode().toLong(),
) = RecipeIngredient(
    ingredient = Ingredient(id, name, IngredientCategories.OTHER, staple),
    amount = amount,
    unit = unit,
    note = "",
    scalable = scalable,
)

fun recipe(
    name: String,
    category: String = "Lauk",
    favorite: Boolean = false,
    minutes: Int = 30,
    ingredients: List<RecipeIngredient> = emptyList(),
    id: Long = name.hashCode().toLong(),
) = Recipe(
    id = id,
    name = name,
    description = "",
    category = category,
    servings = 4,
    cookTimeMinutes = minutes,
    isFavorite = favorite,
    ingredients = ingredients,
    steps = emptyList(),
)
