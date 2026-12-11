package com.leon.masakin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        RecipeStepEntity::class,
        PantryItemEntity::class,
        ShoppingItemEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class MasakinDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun pantryDao(): PantryDao
    abstract fun shoppingDao(): ShoppingDao

    companion object {
        private const val NAME = "masakin.db"

        /**
         * Menambah atribut resep. Nilai region dibiarkan kosong sebagai penanda; [SeedLoader] mengisinya
         * dari seed pada peluncuran berikutnya tanpa menghapus favorit, kulkas, atau belanja pengguna.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recipes ADD COLUMN region TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE recipes ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'Mudah'")
                db.execSQL("ALTER TABLE recipes ADD COLUMN spiciness INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE recipes ADD COLUMN mealTime TEXT NOT NULL DEFAULT 'Makan Utama'")
                db.execSQL("ALTER TABLE recipes ADD COLUMN technique TEXT NOT NULL DEFAULT 'Goreng'")
                db.execSQL("ALTER TABLE recipes ADD COLUMN isVegetarian INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun create(context: Context): MasakinDatabase =
            Room.databaseBuilder(context.applicationContext, MasakinDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
