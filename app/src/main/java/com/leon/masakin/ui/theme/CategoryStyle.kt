package com.leon.masakin.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import com.leon.masakin.R

/** Warna gradien dan emoji untuk satu kategori resep. Pengganti foto agar aplikasi tetap offline dan ringan. */
data class CategoryStyle(
    val start: Color,
    val end: Color,
    val emoji: String,
) {
    val brush: Brush get() = Brush.linearGradient(listOf(start, end))
}

@StringRes
private fun emojiFor(category: String): Int = when (category) {
    "Nasi & Mie" -> R.string.emoji_rice_noodle
    "Lauk" -> R.string.emoji_side_dish
    "Sayur & Sup" -> R.string.emoji_veg_soup
    "Camilan" -> R.string.emoji_snack
    else -> R.string.emoji_default
}

@Composable
fun categoryStyle(category: String): CategoryStyle {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val (start, end) = when (category) {
        "Nasi & Mie" -> if (dark) 0xFF6B4416 to 0xFF4A2D0E else 0xFFFFD9A8 to 0xFFFFB56B
        "Lauk" -> if (dark) 0xFF7A3524 to 0xFF55231A else 0xFFFFC9B5 to 0xFFF28B6B
        "Sayur & Sup" -> if (dark) 0xFF2F5A2B to 0xFF1F3F1E else 0xFFCDEBC0 to 0xFF8CCB7E
        "Camilan" -> if (dark) 0xFF6E5A12 to 0xFF4A3C0B else 0xFFFFEFA3 to 0xFFF5CB5C
        else -> if (dark) 0xFF3A312E to 0xFF2F2724 else 0xFFEEE5E0 to 0xFFE0D3CC
    }
    return CategoryStyle(Color(start), Color(end), stringResource(emojiFor(category)))
}
