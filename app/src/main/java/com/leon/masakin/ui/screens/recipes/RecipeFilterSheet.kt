package com.leon.masakin.ui.screens.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.leon.masakin.R
import com.leon.masakin.domain.logic.RecipeCriteria
import com.leon.masakin.domain.model.Difficulties
import com.leon.masakin.domain.model.MealTimes
import com.leon.masakin.domain.model.Spiciness
import com.leon.masakin.domain.model.Techniques
import com.leon.masakin.ui.components.spicinessLabelRes

/** Aksi yang diterima lembar filter; semuanya diteruskan ke ViewModel. */
data class RecipeFilterActions(
    val onToggleRegion: (String) -> Unit,
    val onToggleDifficulty: (String) -> Unit,
    val onToggleMealTime: (String) -> Unit,
    val onToggleTechnique: (String) -> Unit,
    val onMaxSpicinessChange: (Int?) -> Unit,
    val onVegetarianOnlyChange: (Boolean) -> Unit,
    val onReset: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeFilterSheet(
    criteria: RecipeCriteria,
    availableRegions: List<String>,
    resultCount: Int,
    actions: RecipeFilterActions,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.filter_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = actions.onReset, enabled = criteria.advancedCount > 0) {
                    Text(stringResource(R.string.filter_reset))
                }
            }

            ChipGroup(stringResource(R.string.filter_region)) {
                availableRegions.forEach { region ->
                    FilterChip(
                        selected = region in criteria.regions,
                        onClick = { actions.onToggleRegion(region) },
                        label = { Text(region) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
            ChipGroup(stringResource(R.string.filter_difficulty)) {
                Difficulties.ALL.forEach { value ->
                    FilterChip(
                        selected = value in criteria.difficulties,
                        onClick = { actions.onToggleDifficulty(value) },
                        label = { Text(value) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
            ChipGroup(stringResource(R.string.filter_meal_time)) {
                MealTimes.ALL.forEach { value ->
                    FilterChip(
                        selected = value in criteria.mealTimes,
                        onClick = { actions.onToggleMealTime(value) },
                        label = { Text(value) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
            ChipGroup(stringResource(R.string.filter_technique)) {
                Techniques.ALL.forEach { value ->
                    FilterChip(
                        selected = value in criteria.techniques,
                        onClick = { actions.onToggleTechnique(value) },
                        label = { Text(value) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
            ChipGroup(stringResource(R.string.filter_spiciness)) {
                FilterChip(
                    selected = criteria.maxSpiciness == null,
                    onClick = { actions.onMaxSpicinessChange(null) },
                    label = { Text(stringResource(R.string.filter_spiciness_any)) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
                (Spiciness.NONE until Spiciness.MAX).forEach { level ->
                    FilterChip(
                        selected = criteria.maxSpiciness == level,
                        onClick = { actions.onMaxSpicinessChange(level) },
                        label = { Text(stringResource(spicinessLabelRes(level))) },
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.filter_vegetarian), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.filter_vegetarian_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = criteria.vegetarianOnly, onCheckedChange = actions.onVegetarianOnlyChange)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            ) {
                Text(stringResource(R.string.filter_show_format, resultCount))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) { content() }
    }
}
