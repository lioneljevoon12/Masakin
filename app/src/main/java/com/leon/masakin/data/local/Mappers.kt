package com.leon.masakin.data.local

import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.Regions
import com.leon.masakin.domain.model.RecipeIngredient
import com.leon.masakin.domain.model.ShoppingItem
import com.leon.masakin.domain.model.Step

fun IngredientEntity.toDomain() = Ingredient(id = id, name = name, category = category, isStaple = isStaple)

fun RecipeIngredientWithIngredient.toDomain() = RecipeIngredient(
    ingredient = ingredient.toDomain(),
    amount = link.amount,
    unit = link.unit,
    note = link.note,
    scalable = link.scalable,
)

fun ShoppingItemWithIngredient.toDomain() = ShoppingItem(
    id = item.id,
    ingredient = ingredient.toDomain(),
    recipeId = item.recipeId,
    amount = item.amount,
    unit = item.unit,
    checked = item.checked,
)

fun RecipeWithDetails.toDomain() = Recipe(
    id = recipe.id,
    name = recipe.name,
    description = recipe.description,
    category = recipe.category,
    servings = recipe.servings,
    cookTimeMinutes = recipe.cookTimeMinutes,
    isFavorite = recipe.isFavorite,
    region = recipe.region.ifEmpty { Regions.NUSANTARA },
    difficulty = recipe.difficulty,
    spiciness = recipe.spiciness,
    mealTime = recipe.mealTime,
    technique = recipe.technique,
    isVegetarian = recipe.isVegetarian,
    ingredients = ingredients.map { it.toDomain() }.sortedBy { it.ingredient.isStaple },
    steps = steps.sortedBy { it.stepOrder }.map { Step(it.stepOrder, it.instruction, it.timerSeconds) },
)
