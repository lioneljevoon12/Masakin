package com.leon.masakin.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leon.masakin.R
import com.leon.masakin.ui.theme.MasakinTheme

@StringRes
private fun emojiFor(category: String): Int = when (category) {
    "Nasi & Mie" -> R.string.emoji_rice_noodle
    "Lauk" -> R.string.emoji_side_dish
    "Sayur & Sup" -> R.string.emoji_veg_soup
    "Camilan" -> R.string.emoji_snack
    else -> R.string.emoji_default
}

@Composable
private fun colorFor(category: String): Color = when (category) {
    "Nasi & Mie" -> MaterialTheme.colorScheme.primaryContainer
    "Lauk" -> MaterialTheme.colorScheme.secondaryContainer
    "Sayur & Sup" -> MaterialTheme.colorScheme.tertiaryContainer
    "Camilan" -> MaterialTheme.colorScheme.tertiaryContainer
    else -> MaterialTheme.colorScheme.surfaceVariant
}

/** Thumbnail tanpa gambar: blok warna + emoji kategori. */
@Composable
fun CategoryThumb(category: String, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(colorFor(category)),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(emojiFor(category)), fontSize = (size.value * 0.5f).sp)
    }
}

@Preview
@Composable
private fun CategoryThumbPreview() {
    MasakinTheme { CategoryThumb("Lauk") }
}
