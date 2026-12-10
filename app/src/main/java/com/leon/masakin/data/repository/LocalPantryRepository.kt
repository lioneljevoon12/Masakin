package com.leon.masakin.data.repository

import androidx.room.withTransaction
import com.leon.masakin.data.local.IngredientEntity
import com.leon.masakin.data.local.MasakinDatabase
import com.leon.masakin.data.local.PantryItemEntity
import com.leon.masakin.data.local.toDomain
import com.leon.masakin.domain.logic.IngredientSearch
import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.IngredientCategories
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalPantryRepository(
    private val db: MasakinDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : PantryRepository {
    private val pantryDao = db.pantryDao()
    private val ingredientDao = db.ingredientDao()

    override fun observePantry(): Flow<List<Ingredient>> =
        pantryDao.observeIngredients().map { list -> list.map { it.toDomain() } }.flowOn(io)

    override fun observeAllIngredients(): Flow<List<Ingredient>> =
        ingredientDao.observeAll().map { list -> list.map { it.toDomain() } }.flowOn(io)

    override suspend fun add(ingredientId: Long) = withContext(io) {
        pantryDao.insert(PantryItemEntity(ingredientId, System.currentTimeMillis()))
    }

    override suspend fun addNew(name: String) = withContext(io) {
        val normalized = IngredientSearch.normalize(name)
        if (normalized.isEmpty()) return@withContext
        db.withTransaction {
            val existing = ingredientDao.findByName(normalized)
            val id = existing?.id ?: ingredientDao.insert(
                IngredientEntity(name = normalized, category = IngredientCategories.OTHER, isStaple = false),
            )
            pantryDao.insert(PantryItemEntity(id, System.currentTimeMillis()))
        }
    }

    override suspend fun remove(ingredientId: Long) = withContext(io) {
        pantryDao.remove(ingredientId)
    }

    override suspend fun clear() = withContext(io) {
        pantryDao.clear()
    }
}
