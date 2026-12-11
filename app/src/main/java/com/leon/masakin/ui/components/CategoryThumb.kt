package com.leon.masakin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leon.masakin.ui.theme.MasakinTheme
import com.leon.masakin.ui.theme.categoryStyle

/** Thumbnail tanpa gambar: gradien warna kategori + emoji. */
@Composable
fun CategoryThumb(category: String, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val style = categoryStyle(category)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(20.dp))
            .background(style.brush),
        contentAlignment = Alignment.Center,
    ) {
        Text(style.emoji, fontSize = (size.value * 0.5f).sp)
    }
}

@Preview
@Composable
private fun CategoryThumbPreview() {
    MasakinTheme { CategoryThumb("Lauk") }
}
