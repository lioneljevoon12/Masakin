package com.leon.masakin.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.Step
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.ui.components.ServingStepper
import com.leon.masakin.util.appContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    recipeId: Long,
    onBack: () -> Unit,
    onStartCooking: (Long) -> Unit,
    onOpenShopping: () -> Unit,
) {
    val viewModel: DetailViewModel = viewModel(
        key = "detail-$recipeId",
        factory = DetailViewModel.factory(LocalContext.current.appContainer, recipeId),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val addedFormat = stringResource(R.string.shopping_added_format)
    val nothingMissing = stringResource(R.string.shopping_nothing_missing)
    val viewLabel = stringResource(R.string.shopping_view)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                is DetailEvent.AddedToShopping -> {
                    val result = snackbarHostState.showSnackbar(
                        message = addedFormat.format(event.count),
                        actionLabel = viewLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) onOpenShopping()
                }
                DetailEvent.NothingMissing -> snackbarHostState.showSnackbar(nothingMissing)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
        bottomBar = {
            val canCook = state.recipe?.steps?.isNotEmpty() == true
            if (canCook) {
                Surface(tonalElevation = 3.dp) {
                    Button(
                        onClick = { onStartCooking(recipeId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                            .height(56.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(
                            stringResource(R.string.cook_start),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val recipe = state.recipe
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            recipe == null -> EmptyState(
                emoji = stringResource(R.string.emoji_default),
                title = stringResource(R.string.recipe_not_found),
                message = "",
                modifier = Modifier.padding(innerPadding),
            )
            else -> DetailContent(
                recipe = recipe,
                state = state,
                onServingsChange = viewModel::onServingsChange,
                onMetricChange = viewModel::onMetricChange,
                onToggleFavorite = viewModel::onToggleFavorite,
                onAddMissing = viewModel::onAddMissingToShopping,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun DetailContent(
    recipe: Recipe,
    state: DetailUiState,
    onServingsChange: (Int) -> Unit,
    onMetricChange: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onAddMissing: () -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Header(recipe, onToggleFavorite) }
        item { PortionControls(state, onServingsChange, onMetricChange) }
        item { SectionTitle(stringResource(R.string.ingredients_title)) }
        itemsIndexed(state.ingredientLines) { index, line ->
            if (index > 0) HorizontalDivider()
            IngredientRow(line, showStatus = state.showPantryStatus)
        }
        item {
            OutlinedButton(onClick = onAddMissing, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                Text(stringResource(R.string.shopping_add_missing), modifier = Modifier.padding(start = 8.dp))
            }
        }
        item { SectionTitle(stringResource(R.string.steps_title)) }
        items(recipe.steps) { step -> StepRow(step) }
    }
}

@Composable
private fun Header(recipe: Recipe, onToggleFavorite: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                recipe.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (recipe.isFavorite) R.string.remove_favorite else R.string.add_favorite,
                    ),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            recipe.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.cook_time_format, recipe.cookTimeMinutes) + "  •  " + recipe.category,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun PortionControls(
    state: DetailUiState,
    onServingsChange: (Int) -> Unit,
    onMetricChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.servings_label),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            ServingStepper(servings = state.servings, onChange = onServingsChange)
        }
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !state.useMetric,
                onClick = { onMetricChange(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) { Text(stringResource(R.string.unit_original)) }
            SegmentedButton(
                selected = state.useMetric,
                onClick = { onMetricChange(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) { Text(stringResource(R.string.unit_metric)) }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun IngredientRow(line: IngredientLine, showStatus: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            line.quantity,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(0.38f),
        )
        Column(modifier = Modifier.weight(0.62f)) {
            Text(line.name, style = MaterialTheme.typography.bodyLarge)
            if (line.note.isNotEmpty()) {
                Text(
                    line.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Bahan dasar selalu diberi penanda halus; ada/kurang hanya saat kulkas berisi.
            if (showStatus || line.status == IngredientStatus.Staple) StatusMarker(line.status)
        }
    }
}

/** Penanda ada di kulkas / kurang; bahan dasar diberi penanda halus. */
@Composable
private fun StatusMarker(status: IngredientStatus) {
    val (icon, label, color) = when (status) {
        IngredientStatus.InPantry -> Triple(
            Icons.Filled.CheckCircle,
            stringResource(R.string.ingredient_in_pantry),
            MaterialTheme.colorScheme.tertiary,
        )
        IngredientStatus.Missing -> Triple(
            Icons.Filled.ErrorOutline,
            stringResource(R.string.ingredient_missing),
            MaterialTheme.colorScheme.error,
        )
        IngredientStatus.Staple -> Triple(
            Icons.Filled.Home,
            stringResource(R.string.ingredient_staple),
            MaterialTheme.colorScheme.outline,
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun StepRow(step: Step) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    step.order.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Text(step.instruction, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}
