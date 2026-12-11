package com.leon.masakin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leon.masakin.R
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.ui.theme.MasakinTheme
import com.leon.masakin.ui.theme.categoryStyle

/** Kartu resep vertikal untuk grid: area gradien kategori di atas, judul dan waktu masak di bawah. */
@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    /** Persentase cocok dengan isi kulkas; null bila kulkas kosong. */
    matchPercent: Int? = null,
) {
    val style = categoryStyle(recipe.category)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(116.dp).background(style.brush)) {
            Text(style.emoji, fontSize = 52.sp, modifier = Modifier.align(Alignment.Center))
            FavoriteButton(
                isFavorite = recipe.isFavorite,
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
            // 0% tidak ditampilkan agar daftar tidak ramai (sama seperti tab Kulkas).
            if (matchPercent != null && matchPercent > 0) {
                MatchBadge(matchPercent, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
            }
        }
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                recipe.name,
                style = MaterialTheme.typography.titleMedium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.recipe_meta_format, recipe.region, recipe.difficulty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    stringResource(R.string.cook_time_format, recipe.cookTimeMinutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp).weight(1f),
                )
                if (recipe.spiciness > 0) Text(chilies(recipe.spiciness), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Tombol hati bulat di atas gambar. */
@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(36.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeCardPreview() {
    MasakinTheme {
        RecipeCard(
            recipe = Recipe(
                id = 1, name = "Nasi Goreng Sederhana", description = "", category = "Nasi & Mie",
                servings = 2, cookTimeMinutes = 15, isFavorite = true,
                ingredients = emptyList(), steps = emptyList(),
            ),
            onClick = {},
            onToggleFavorite = {},
            modifier = Modifier.padding(16.dp).fillMaxWidth(0.5f),
            matchPercent = 80,
        )
    }
}
