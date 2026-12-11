package com.leon.masakin.domain.model

/** Satu baris mentah daftar belanja, seperti yang tersimpan per resep. */
data class ShoppingItem(
    val id: Long,
    val ingredient: Ingredient,
    /** Resep asal; null bila tidak berasal dari resep. */
    val recipeId: Long?,
    val amount: Double?,
    val unit: String?,
    val checked: Boolean,
)

/** Bahan yang akan ditambahkan ke belanja (belum punya id baris). */
data class ShoppingEntry(
    val ingredientId: Long,
    val quantity: Quantity,
)

/** Baris tampil hasil penggabungan beberapa baris mentah. */
data class ShoppingLine(
    val ingredient: Ingredient,
    val quantity: Quantity,
    val checked: Boolean,
    /** Id baris mentah di database yang membentuk baris ini. */
    val itemIds: List<Long>,
)

/** Baris belanja yang belum dibeli untuk satu kategori bahan. */
data class ShoppingGroup(
    val category: String,
    val lines: List<ShoppingLine>,
)

/** Daftar belanja siap tampil: yang masih dibeli (per kategori) dan yang sudah dibeli. */
data class ShoppingList(
    val toBuy: List<ShoppingGroup> = emptyList(),
    val bought: List<ShoppingLine> = emptyList(),
) {
    val isEmpty: Boolean get() = toBuy.isEmpty() && bought.isEmpty()
}
