package com.leon.masakin.ui.screens.pantry

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.ui.components.MatchCard
import com.leon.masakin.ui.components.PillTextField
import com.leon.masakin.util.appContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryScreen(onRecipeClick: (Long) -> Unit, onScan: () -> Unit) {
    val viewModel: PantryViewModel = viewModel(factory = PantryViewModel.factory(LocalContext.current.appContainer))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.pantry_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onScan) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = stringResource(R.string.pantry_scan))
                }
                if (state.pantry.isNotEmpty()) {
                    TextButton(onClick = viewModel::onClear) { Text(stringResource(R.string.pantry_clear)) }
                }
            }
        }
        item {
            PillTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.pantry_input_hint),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.onSubmit() }),
            )
        }
        if (state.suggestions.isNotEmpty() || state.canCreate) {
            item {
                OutlinedSuggestionList(
                    suggestions = state.suggestions.map { it.name },
                    onPick = { index -> viewModel.onAdd(state.suggestions[index]) },
                    createLabel = if (state.canCreate) {
                        stringResource(R.string.pantry_add_new_format, state.newName)
                    } else {
                        null
                    },
                    onCreate = viewModel::onCreate,
                )
            }
        }
        if (state.pantry.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    state.pantry.forEach { ingredient ->
                        val removeLabel = stringResource(R.string.pantry_remove_format, ingredient.name)
                        InputChip(
                            selected = false,
                            onClick = { viewModel.onRemove(ingredient) },
                            label = { Text(ingredient.name) },
                            trailingIcon = { Icon(Icons.Filled.Close, contentDescription = removeLabel) },
                        )
                    }
                }
            }
            item {
                Text(
                    stringResource(R.string.pantry_cookable_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            item {
                MissingFilterRow(selected = state.maxMissing, onChange = viewModel::onMaxMissingChange)
            }
            if (state.matches.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.pantry_no_match),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.matches, key = { it.recipe.id }) { result ->
                    MatchCard(
                        result = result,
                        onClick = { onRecipeClick(result.recipe.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        } else if (state.suggestions.isEmpty() && !state.canCreate) {
            item {
                EmptyState(
                    emoji = stringResource(R.string.emoji_fridge),
                    title = stringResource(R.string.pantry_empty_title),
                    message = stringResource(R.string.pantry_empty_message),
                    modifier = Modifier.padding(top = 48.dp),
                )
            }
        }
    }
}

/** Chip penyaring hasil: semua, siap masak, atau paling banyak 1 atau 2 bahan kurang. */
@Composable
private fun MissingFilterRow(selected: Int?, onChange: (Int?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onChange(null) },
                label = { Text(stringResource(R.string.pantry_filter_all)) },
                shape = MaterialTheme.shapes.extraLarge,
            )
        }
        item {
            FilterChip(
                selected = selected == 0,
                onClick = { onChange(0) },
                label = { Text(stringResource(R.string.pantry_filter_ready)) },
                shape = MaterialTheme.shapes.extraLarge,
            )
        }
        items(listOf(1, 2)) { limit ->
            FilterChip(
                selected = selected == limit,
                onClick = { onChange(limit) },
                label = { Text(stringResource(R.string.pantry_filter_missing_format, limit)) },
                shape = MaterialTheme.shapes.extraLarge,
            )
        }
    }
}

/** Daftar saran autocomplete di bawah kolom input, plus tawaran bahan baru. */
@Composable
private fun OutlinedSuggestionList(
    suggestions: List<String>,
    onPick: (Int) -> Unit,
    createLabel: String?,
    onCreate: () -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column {
            suggestions.forEachIndexed { index, name ->
                ListItem(
                    headlineContent = { Text(name) },
                    leadingContent = { Icon(Icons.Filled.Add, contentDescription = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onPick(index) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            if (createLabel != null) {
                ListItem(
                    headlineContent = { Text(createLabel) },
                    leadingContent = { Icon(Icons.Filled.Add, contentDescription = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable(onClick = onCreate),
                )
            }
        }
    }
}
