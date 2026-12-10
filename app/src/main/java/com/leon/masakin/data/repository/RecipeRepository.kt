package com.leon.masakin.data.repository

import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

/**
 * Sumber data resep. ViewModel hanya bergantung pada interface ini, sehingga
 * sumber remote dapat ditambahkan nanti tanpa mengubah UI.
 */
interface RecipeRepository {
    fun observeRecipes(): Flow<List<Recipe>>
    fun observeRecipe(id: Long): Flow<Recipe?>
    suspend fun setFavorite(id: Long, favorite: Boolean)
}
