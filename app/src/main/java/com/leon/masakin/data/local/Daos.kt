package com.leon.masakin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<RecipeWithDetails>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :id")
    fun observeById(id: Long): Flow<RecipeWithDetails?>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun count(): Int

    @Query("UPDATE recipes SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    /** Resep yang atributnya belum diisi dari seed (hasil migrasi dari versi 1). */
    @Query("SELECT COUNT(*) FROM recipes WHERE region = ''")
    suspend fun countUnsynced(): Int

    @Query(
        "UPDATE recipes SET region = :region, difficulty = :difficulty, spiciness = :spiciness, " +
            "mealTime = :mealTime, technique = :technique, isVegetarian = :isVegetarian WHERE name = :name",
    )
    suspend fun updateAttributes(
        name: String,
        region: String,
        difficulty: String,
        spiciness: Int,
        mealTime: String,
        technique: String,
        isVegetarian: Boolean,
    )

    @Insert
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert
    suspend fun insertRecipeIngredients(items: List<RecipeIngredientEntity>)

    @Insert
    suspend fun insertSteps(steps: List<RecipeStepEntity>)
}

@Dao
interface IngredientDao {
    @Query("SELECT * FROM ingredients ORDER BY name")
    fun observeAll(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): IngredientEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ingredient: IngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(ingredients: List<IngredientEntity>): List<Long>
}

@Dao
interface PantryDao {
    /** Bahan di kulkas, yang terbaru ditambahkan di depan. */
    @Query(
        "SELECT i.* FROM ingredients i INNER JOIN pantry_items p ON p.ingredientId = i.id " +
            "ORDER BY p.addedAt DESC, i.name",
    )
    fun observeIngredients(): Flow<List<IngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PantryItemEntity)

    @Query("DELETE FROM pantry_items WHERE ingredientId = :ingredientId")
    suspend fun remove(ingredientId: Long)

    @Query("DELETE FROM pantry_items")
    suspend fun clear()
}

@Dao
interface ShoppingDao {
    @Transaction
    @Query("SELECT * FROM shopping_items ORDER BY id")
    fun observeAll(): Flow<List<ShoppingItemWithIngredient>>

    @Insert
    suspend fun insertAll(items: List<ShoppingItemEntity>)

    @Query("DELETE FROM shopping_items WHERE recipeId = :recipeId")
    suspend fun deleteByRecipe(recipeId: Long)

    @Query("UPDATE shopping_items SET checked = :checked WHERE id IN (:ids)")
    suspend fun setChecked(ids: List<Long>, checked: Boolean)

    @Query("DELETE FROM shopping_items WHERE id IN (:ids)")
    suspend fun delete(ids: List<Long>)

    @Query("DELETE FROM shopping_items WHERE checked = 1")
    suspend fun deleteChecked()

    @Query("DELETE FROM shopping_items")
    suspend fun clear()
}
