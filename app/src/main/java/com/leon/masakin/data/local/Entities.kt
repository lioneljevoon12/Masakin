package com.leon.masakin.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val category: String,
    val servings: Int,
    val cookTimeMinutes: Int,
    @ColumnInfo(defaultValue = "0") val isFavorite: Boolean = false,
    /** Kosong berarti atribut belum disinkronkan dari seed (setelah migrasi dari versi 1). */
    @ColumnInfo(defaultValue = "''") val region: String = "",
    @ColumnInfo(defaultValue = "'Mudah'") val difficulty: String = "Mudah",
    @ColumnInfo(defaultValue = "0") val spiciness: Int = 0,
    @ColumnInfo(defaultValue = "'Makan Utama'") val mealTime: String = "Makan Utama",
    @ColumnInfo(defaultValue = "'Goreng'") val technique: String = "Goreng",
    @ColumnInfo(defaultValue = "0") val isVegetarian: Boolean = false,
)

@Entity(
    tableName = "ingredients",
    indices = [Index(value = ["name"], unique = true)],
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Selalu lowercase + trim. */
    val name: String,
    val category: String,
    val isStaple: Boolean = false,
)

@Entity(
    tableName = "recipe_ingredients",
    primaryKeys = ["recipeId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("ingredientId")],
)
data class RecipeIngredientEntity(
    val recipeId: Long,
    val ingredientId: Long,
    /** null berarti "secukupnya". */
    val amount: Double?,
    val unit: String?,
    @ColumnInfo(defaultValue = "") val note: String = "",
    @ColumnInfo(defaultValue = "1") val scalable: Boolean = true,
)

@Entity(
    tableName = "recipe_steps",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class RecipeStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val stepOrder: Int,
    val instruction: String,
    val timerSeconds: Int?,
)

@Entity(
    tableName = "pantry_items",
    foreignKeys = [
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PantryItemEntity(
    @PrimaryKey val ingredientId: Long,
    val addedAt: Long,
)

@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("ingredientId")],
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ingredientId: Long,
    /** Resep asal; null bila ditambahkan tanpa resep. */
    val recipeId: Long?,
    val amount: Double?,
    val unit: String?,
    @ColumnInfo(defaultValue = "0") val checked: Boolean = false,
)

/** Baris belanja beserta data master bahannya. */
data class ShoppingItemWithIngredient(
    @Embedded val item: ShoppingItemEntity,
    @Relation(parentColumn = "ingredientId", entityColumn = "id")
    val ingredient: IngredientEntity,
)

/** Baris bahan resep beserta data master bahannya. */
data class RecipeIngredientWithIngredient(
    @Embedded val link: RecipeIngredientEntity,
    @Relation(parentColumn = "ingredientId", entityColumn = "id")
    val ingredient: IngredientEntity,
)

/** Satu resep lengkap dengan bahan dan langkahnya. */
data class RecipeWithDetails(
    @Embedded val recipe: RecipeEntity,
    @Relation(entity = RecipeIngredientEntity::class, parentColumn = "id", entityColumn = "recipeId")
    val ingredients: List<RecipeIngredientWithIngredient>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val steps: List<RecipeStepEntity>,
)
