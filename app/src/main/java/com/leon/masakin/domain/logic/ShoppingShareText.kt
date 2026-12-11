package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.ShoppingList

/** Teks polos daftar belanja untuk dibagikan lewat aplikasi lain. Hanya yang belum dibeli. */
object ShoppingShareText {
    fun build(list: ShoppingList, header: String): String = buildString {
        append(header)
        list.toBuy.forEach { group ->
            append("\n\n").append(group.category)
            group.lines.forEach { line ->
                append("\n- ").append(QuantityFormatter.format(line.quantity)).append(' ').append(line.ingredient.name)
            }
        }
    }
}
