package com.leon.masakin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        RecipeStepEntity::class,
        PantryItemEntity::class,
        ShoppingItemEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MasakinDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun pantryDao(): PantryDao
    abstract fun shoppingDao(): ShoppingDao

    companion object {
        private const val NAME = "masakin.db"

        fun create(context: Context): MasakinDatabase =
            Room.databaseBuilder(context.applicationContext, MasakinDatabase::class.java, NAME).build()
    }
}
