package com.leon.masakin.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.leon.masakin.R

object Routes {
    const val RECIPES = "recipes"
    const val PANTRY = "pantry"
    const val SHOPPING = "shopping"
    const val PLANNER = "planner"
    const val SCAN = "scan"

    const val DETAIL_ARG = "recipeId"
    const val DETAIL = "detail/{$DETAIL_ARG}"

    const val COOK = "cook/{$DETAIL_ARG}"

    fun detail(recipeId: Long) = "detail/$recipeId"

    fun cook(recipeId: Long) = "cook/$recipeId"
}

/** Tab pada bottom navigation. */
enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Recipes(Routes.RECIPES, R.string.nav_recipes, Icons.AutoMirrored.Filled.MenuBook),
    Pantry(Routes.PANTRY, R.string.nav_pantry, Icons.Filled.Kitchen),
    Shopping(Routes.SHOPPING, R.string.nav_shopping, Icons.Filled.ShoppingCart),
}
