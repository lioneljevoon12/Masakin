package com.leon.masakin.data.repository

import com.leon.masakin.domain.model.ShoppingEntry
import com.leon.masakin.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

/** Daftar belanja. Baris disimpan mentah per resep; penggabungan dilakukan di domain. */
interface ShoppingRepository {
    fun observeItems(): Flow<List<ShoppingItem>>

    /** Mengganti seluruh baris milik [recipeId] dengan [entries], jadi menekan tombol dua kali tidak menumpuk. */
    suspend fun replaceForRecipe(recipeId: Long, entries: List<ShoppingEntry>)

    /**
     * Menerapkan rencana belanja beberapa resep dalam satu transaksi: baris tiap resep di [plan] diganti,
     * dan baris resep di [removedRecipeIds] dihapus.
     */
    suspend fun applyPlan(plan: Map<Long, List<ShoppingEntry>>, removedRecipeIds: Set<Long>)

    suspend fun setChecked(itemIds: List<Long>, checked: Boolean)

    suspend fun remove(itemIds: List<Long>)

    suspend fun clearChecked()

    suspend fun clearAll()
}
