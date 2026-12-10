package com.leon.masakin.data.repository

import com.leon.masakin.domain.model.Ingredient
import kotlinx.coroutines.flow.Flow

/** Isi kulkas pengguna dan master bahan untuk autocomplete. */
interface PantryRepository {
    /** Bahan yang ada di kulkas. */
    fun observePantry(): Flow<List<Ingredient>>

    /** Seluruh master bahan. */
    fun observeAllIngredients(): Flow<List<Ingredient>>

    suspend fun add(ingredientId: Long)

    /** Menambah bahan baru (kategori Lainnya) ke master bila belum ada, lalu memasukkannya ke kulkas. */
    suspend fun addNew(name: String)

    suspend fun remove(ingredientId: Long)

    suspend fun clear()
}
