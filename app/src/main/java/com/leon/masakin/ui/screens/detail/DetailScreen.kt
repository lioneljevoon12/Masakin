package com.leon.masakin.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.Step
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.ui.components.FavoriteButton
import com.leon.masakin.ui.components.InfoChip
import com.leon.masakin.ui.components.ServingStepper
import com.leon.masakin.ui.components.chilies
import com.leon.masakin.ui.components.spicinessLabelRes
import com.leon.masakin.ui.theme.categoryStyle
import com.leon.masakin.util.appContainer

private val ScreenPadding = 20.dp
private val HeroHeight = 280.dp
private val SheetCurve = 28.dp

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
        // Hero menggambar sampai ke balik status bar, jadi inset diurus manual.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val canCook = state.recipe?.steps?.isNotEmpty() == true
            if (canCook) CookBar(onClick = { onStartCooking(recipeId) })
        },
    ) { innerPadding ->
        val recipe = state.recipe
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
                BackButton(onBack, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(12.dp))
            }
            recipe == null -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                EmptyState(
                    emoji = stringResource(R.string.emoji_default),
                    title = stringResource(R.string.recipe_not_found),
                    message = "",
                )
                BackButton(onBack, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(12.dp))
            }
            else -> DetailContent(
                recipe = recipe,
                state = state,
                onBack = onBack,
                onServingsChange = viewModel::onServingsChange,
                onMetricChange = viewModel::onMetricChange,
                onToggleFavorite = viewModel::onToggleFavorite,
                onAddMissing = viewModel::onAddMissingToShopping,
                bottomPadding = innerPadding.calculateBottomPadding(),
            )
        }
    }
}

@Composable
private fun CookBar(onClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 12.dp)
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

@Composable
private fun DetailContent(
    recipe: Recipe,
    state: DetailUiState,
    onBack: () -> Unit,
    onServingsChange: (Int) -> Unit,
    onMetricChange: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onAddMissing: () -> Unit,
    bottomPadding: Dp,
) {
    val horizontal = Modifier.padding(horizontal = ScreenPadding)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Hero(recipe, onBack, onToggleFavorite) }
        item { Header(recipe, horizontal) }
        item { PortionControls(state, onServingsChange, onMetricChange, horizontal) }
        item { SectionTitle(stringResource(R.string.ingredients_title), horizontal) }
        item { IngredientCard(state, horizontal) }
        item {
            FilledTonalButton(
                onClick = onAddMissing,
                modifier = horizontal.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                Text(stringResource(R.string.shopping_add_missing), modifier = Modifier.padding(start = 8.dp))
            }
        }
        item { SectionTitle(stringResource(R.string.steps_title), horizontal) }
        item {
            Column(horizontal, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                recipe.steps.forEach { StepRow(it) }
            }
        }
    }
}

/** Area atas berwarna kategori dengan tombol kembali dan favorit, ditutup lengkung putih. */
@Composable
private fun Hero(recipe: Recipe, onBack: () -> Unit, onToggleFavorite: () -> Unit) {
    val style = categoryStyle(recipe.category)
    Box(modifier = Modifier.fillMaxWidth().height(HeroHeight).background(style.brush)) {
        Text(
            style.emoji,
            fontSize = 112.sp,
            modifier = Modifier.align(Alignment.Center).padding(bottom = SheetCurve),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onBack)
            FavoriteButton(
                isFavorite = recipe.isFavorite,
                onClick = onToggleFavorite,
                modifier = Modifier.size(40.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(SheetCurve)
                .background(
                    MaterialTheme.colorScheme.background,
                    RoundedCornerShape(topStart = SheetCurve, topEnd = SheetCurve),
                ),
        )
    }
}

@Composable
private fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onBack,
        modifier = modifier.size(40.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(recipe: Recipe, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(recipe.name, style = MaterialTheme.typography.headlineMedium)
        Text(
            recipe.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp),
        ) {
            InfoChip(stringResource(R.string.cook_time_format, recipe.cookTimeMinutes), icon = Icons.Filled.Schedule)
            InfoChip(stringResource(R.string.servings_format, recipe.servings))
            InfoChip(recipe.region)
            InfoChip(recipe.difficulty)
            InfoChip(
                if (recipe.spiciness > 0) {
                    chilies(recipe.spiciness) + " " + stringResource(spicinessLabelRes(recipe.spiciness))
                } else {
                    stringResource(spicinessLabelRes(recipe.spiciness))
                },
            )
            InfoChip(recipe.technique)
            InfoChip(recipe.mealTime)
            if (recipe.isVegetarian) InfoChip(stringResource(R.string.vegetarian_label))
        }
    }
}

@Composable
private fun PortionControls(
    state: DetailUiState,
    onServingsChange: (Int) -> Unit,
    onMetricChange: (Boolean) -> Unit,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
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
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = modifier.padding(top = 8.dp))
}

@Composable
private fun IngredientCard(state: DetailUiState, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            state.ingredientLines.forEachIndexed { index, line ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                IngredientRow(line, showStatus = state.showPantryStatus)
            }
        }
    }
}

@Composable
private fun IngredientRow(line: IngredientLine, showStatus: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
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
            SubstituteHint(line)
        }
    }
}

/** Saran pengganti untuk bahan yang kurang; yang sudah ada di kulkas didahulukan dan diberi warna tegas. */
@Composable
private fun SubstituteHint(line: IngredientLine) {
    if (line.substitutes.isEmpty()) return
    val fromPantry = line.substitutesInPantry
    Text(
        text = if (fromPantry.isNotEmpty()) {
            stringResource(R.string.ingredient_substitute_pantry, fromPantry.joinToString(" / "))
        } else {
            stringResource(R.string.ingredient_substitute, line.substitutes.joinToString(" / "))
        },
        style = MaterialTheme.typography.bodySmall,
        color = if (fromPantry.isNotEmpty()) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp),
    )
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
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(30.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(step.order.toString(), style = MaterialTheme.typography.labelLarge)
            }
        }
        Text(
            step.instruction,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(top = 3.dp),
        )
    }
}
