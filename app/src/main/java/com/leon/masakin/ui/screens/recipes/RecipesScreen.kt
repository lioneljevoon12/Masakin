package com.leon.masakin.ui.screens.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.ui.components.PillTextField
import com.leon.masakin.ui.components.RecipeCard
import com.leon.masakin.util.appContainer

@Composable
fun RecipesScreen(onRecipeClick: (Long) -> Unit) {
    val viewModel: RecipesViewModel = viewModel(factory = RecipesViewModel.factory(LocalContext.current.appContainer))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilter by rememberSaveable { mutableStateOf(false) }
    val criteria = state.criteria

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text(stringResource(R.string.recipes_greeting), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.recipes_greeting_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillTextField(
                value = criteria.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.search_recipes_hint),
                modifier = Modifier.weight(1f),
                trailingIcon = if (criteria.query.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search))
                        }
                    }
                } else {
                    null
                },
            )
            FilterButton(activeCount = criteria.advancedCount, onClick = { showFilter = true })
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                AssistChip(
                    onClick = { viewModel.pickRandomRecipeId()?.let(onRecipeClick) },
                    label = { Text(stringResource(R.string.recipes_random)) },
                    leadingIcon = { Icon(Icons.Filled.Casino, contentDescription = null) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            item {
                FilterChip(
                    selected = criteria.favoritesOnly,
                    onClick = { viewModel.onFavoritesOnlyChange(!criteria.favoritesOnly) },
                    label = { Text(stringResource(R.string.filter_favorites)) },
                    leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            item {
                FilterChip(
                    selected = criteria.category == null,
                    onClick = { viewModel.onCategorySelected(null) },
                    label = { Text(stringResource(R.string.category_all)) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            items(state.categories) { category ->
                FilterChip(
                    selected = criteria.category == category,
                    onClick = { viewModel.onCategorySelected(category) },
                    label = { Text(category) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
        }
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.recipes.isEmpty() -> EmptyState(
                emoji = stringResource(R.string.emoji_default),
                title = stringResource(
                    if (criteria.favoritesOnly) R.string.favorites_empty_title else R.string.recipes_empty_title,
                ),
                message = stringResource(
                    if (criteria.favoritesOnly) R.string.favorites_empty_message else R.string.recipes_empty_message,
                ),
            )
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.recipes, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        onToggleFavorite = { viewModel.onToggleFavorite(recipe) },
                        matchPercent = state.matchPercents[recipe.id],
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    if (showFilter) {
        RecipeFilterSheet(
            criteria = criteria,
            availableRegions = state.availableRegions,
            resultCount = state.recipes.size,
            actions = RecipeFilterActions(
                onToggleRegion = viewModel::onToggleRegion,
                onToggleDifficulty = viewModel::onToggleDifficulty,
                onToggleMealTime = viewModel::onToggleMealTime,
                onToggleTechnique = viewModel::onToggleTechnique,
                onMaxSpicinessChange = viewModel::onMaxSpicinessChange,
                onVegetarianOnlyChange = viewModel::onVegetarianOnlyChange,
                onReset = viewModel::onClearAdvanced,
            ),
            onDismiss = { showFilter = false },
        )
    }
}

/** Tombol pembuka lembar filter; lencana menunjukkan jumlah filter lanjutan yang aktif. */
@Composable
private fun FilterButton(activeCount: Int, onClick: () -> Unit) {
    val label = if (activeCount > 0) {
        stringResource(R.string.filter_button_active_format, activeCount)
    } else {
        stringResource(R.string.filter_button)
    }
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        BadgedBox(badge = { if (activeCount > 0) Badge { Text(activeCount.toString()) } }) {
            Icon(Icons.Filled.Tune, contentDescription = label)
        }
    }
}

