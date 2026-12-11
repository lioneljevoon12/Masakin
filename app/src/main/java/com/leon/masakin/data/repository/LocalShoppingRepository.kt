package com.leon.masakin.data.repository

import androidx.room.withTransaction
import com.leon.masakin.data.local.MasakinDatabase
import com.leon.masakin.data.local.ShoppingItemEntity
import com.leon.masakin.data.local.toDomain
import com.leon.masakin.domain.model.ShoppingEntry
import com.leon.masakin.domain.model.ShoppingItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalShoppingRepository(
    private val db: MasakinDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ShoppingRepository {
    private val dao = db.shoppingDao()

    override fun observeItems(): Flow<List<ShoppingItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }.flowOn(io)

    override suspend fun replaceForRecipe(recipeId: Long, entries: List<ShoppingEntry>) = withContext(io) {
        db.withTransaction {
            dao.deleteByRecipe(recipeId)
            dao.insertAll(
                entries.map {
                    ShoppingItemEntity(
                        ingredientId = it.ingredientId,
                        recipeId = recipeId,
                        amount = it.quantity.amount,
                        unit = it.quantity.unit,
                    )
                },
            )
        }
    }

    override suspend fun applyPlan(plan: Map<Long, List<ShoppingEntry>>, removedRecipeIds: Set<Long>) =
        withContext(io) {
            db.withTransaction {
                removedRecipeIds.forEach { dao.deleteByRecipe(it) }
                plan.forEach { (recipeId, entries) ->
                    dao.deleteByRecipe(recipeId)
                    dao.insertAll(
                        entries.map {
                            ShoppingItemEntity(
                                ingredientId = it.ingredientId,
                                recipeId = recipeId,
                                amount = it.quantity.amount,
                                unit = it.quantity.unit,
                            )
                        },
                    )
                }
            }
        }

    override suspend fun setChecked(itemIds: List<Long>, checked: Boolean) = withContext(io) {
        dao.setChecked(itemIds, checked)
    }

    override suspend fun remove(itemIds: List<Long>) = withContext(io) {
        dao.delete(itemIds)
    }

    override suspend fun clearChecked() = withContext(io) {
        dao.deleteChecked()
    }

    override suspend fun clearAll() = withContext(io) {
        dao.clear()
    }
}
