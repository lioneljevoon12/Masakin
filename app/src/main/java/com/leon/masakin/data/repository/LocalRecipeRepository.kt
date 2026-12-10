package com.leon.masakin.data.repository

import com.leon.masakin.data.local.RecipeDao
import com.leon.masakin.data.local.toDomain
import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalRecipeRepository(
    private val dao: RecipeDao,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : RecipeRepository {

    override fun observeRecipes(): Flow<List<Recipe>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }.flowOn(io)

    override fun observeRecipe(id: Long): Flow<Recipe?> =
        dao.observeById(id).map { it?.toDomain() }.flowOn(io)

    override suspend fun setFavorite(id: Long, favorite: Boolean) = withContext(io) {
        dao.setFavorite(id, favorite)
    }
}
