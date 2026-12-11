package com.leon.masakin.ui.screens.recipes

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
        PillTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = stringResource(R.string.search_recipes_hint),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            trailingIcon = if (state.query.isNotEmpty()) {
                {
                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            } else {
                null
            },
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = state.favoritesOnly,
                    onClick = { viewModel.onFavoritesOnlyChange(!state.favoritesOnly) },
                    label = { Text(stringResource(R.string.filter_favorites)) },
                    leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            item {
                FilterChip(
                    selected = state.selectedCategory == null,
                    onClick = { viewModel.onCategorySelected(null) },
                    label = { Text(stringResource(R.string.category_all)) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            items(state.categories) { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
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
                    if (state.favoritesOnly) R.string.favorites_empty_title else R.string.recipes_empty_title,
                ),
                message = stringResource(
                    if (state.favoritesOnly) R.string.favorites_empty_message else R.string.recipes_empty_message,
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
}
