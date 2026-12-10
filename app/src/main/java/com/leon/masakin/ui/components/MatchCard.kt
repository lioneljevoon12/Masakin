package com.leon.masakin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.leon.masakin.R
import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.MatchResult
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.ui.theme.MasakinTheme

/** Kartu hasil pencocokan resep di tab Kulkas. */
@Composable
fun MatchCard(
    result: MatchResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryThumb(result.recipe.category)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    result.recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (result.isReady) {
                    ReadyLabel()
                } else {
                    Text(
                        stringResource(
                            R.string.match_missing_format,
                            result.missingCount,
                            result.missingIngredients.joinToString { it.name },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            MatchBadge(result.percentLabel)
        }
    }
}

@Composable
fun MatchBadge(percent: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Text(
            stringResource(R.string.match_percent_format, percent),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun ReadyLabel() {
    Text(
        stringResource(R.string.match_ready),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Preview(showBackground = true)
@Composable
private fun MatchCardPreview() {
    val recipe = Recipe(
        1, "Nasi Goreng Sederhana", "", "Nasi & Mie", 2, 15, false, emptyList(), emptyList(),
    )
    val missing = listOf(Ingredient(1, "telur", "Susu & Telur", false), Ingredient(2, "cabai merah", "Bumbu", false))
    MasakinTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MatchCard(MatchResult(recipe, 0.75, emptyList(), missing), onClick = {})
            MatchCard(MatchResult(recipe, 1.0, emptyList(), emptyList()), onClick = {})
        }
    }
}
