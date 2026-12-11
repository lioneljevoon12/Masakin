package com.leon.masakin.ui.screens.shopping

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.domain.logic.QuantityFormatter
import com.leon.masakin.domain.logic.ShoppingShareText
import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.ShoppingGroup
import com.leon.masakin.domain.model.ShoppingLine
import com.leon.masakin.domain.model.ShoppingList
import com.leon.masakin.domain.model.Units
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.ui.theme.MasakinTheme
import com.leon.masakin.util.appContainer

@Composable
fun ShoppingScreen(onOpenPlanner: () -> Unit) {
    val context = LocalContext.current
    val viewModel: ShoppingViewModel = viewModel(factory = ShoppingViewModel.factory(context.appContainer))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmClearAll by rememberSaveable { mutableStateOf(false) }

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val shareHeader = stringResource(R.string.shopping_share_header)
    val shareChooser = stringResource(R.string.shopping_share_chooser)

    ShoppingContent(
        list = state.list,
        onToggle = viewModel::onToggle,
        onDelete = viewModel::onDelete,
        onClearBought = viewModel::onClearBought,
        onClearAll = { confirmClearAll = true },
        onOpenPlanner = onOpenPlanner,
        onShare = {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, ShoppingShareText.build(state.list, shareHeader))
            }
            context.startActivity(Intent.createChooser(send, shareChooser))
        },
    )

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text(stringResource(R.string.shopping_clear_all_title)) },
            text = { Text(stringResource(R.string.shopping_clear_all_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearAll = false
                    viewModel.onClearAll()
                }) { Text(stringResource(R.string.shopping_clear_all_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) {
                    Text(stringResource(R.string.shopping_clear_all_cancel))
                }
            },
        )
    }
}

@Composable
private fun ShoppingContent(
    list: ShoppingList,
    onToggle: (ShoppingLine) -> Unit,
    onDelete: (ShoppingLine) -> Unit,
    onClearBought: () -> Unit,
    onClearAll: () -> Unit,
    onOpenPlanner: () -> Unit,
    onShare: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.shopping_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onOpenPlanner) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Text(stringResource(R.string.planner_open), modifier = Modifier.padding(start = 8.dp))
            }
            if (list.toBuy.isNotEmpty()) {
                TextButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text(stringResource(R.string.shopping_share), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        if (list.isEmpty) {
            EmptyState(
                emoji = stringResource(R.string.emoji_shopping),
                title = stringResource(R.string.shopping_empty_title),
                message = stringResource(R.string.shopping_empty_message),
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        ) {
            list.toBuy.forEach { group ->
                item(key = "header-${group.category}") { SectionHeader(group.category) }
                items(group.lines, key = { "buy-${it.itemIds.first()}" }) { line ->
                    ShoppingRow(line, onToggle, onDelete, Modifier.animateItem())
                }
            }
            if (list.bought.isNotEmpty()) {
                item(key = "header-bought") { SectionHeader(stringResource(R.string.shopping_bought_title)) }
                items(list.bought, key = { "bought-${it.itemIds.first()}" }) { line ->
                    ShoppingRow(line, onToggle, onDelete, Modifier.animateItem())
                }
            }
            item(key = "actions") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (list.bought.isNotEmpty()) {
                        OutlinedButton(onClick = onClearBought, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.shopping_clear_bought))
                        }
                    }
                    TextButton(onClick = onClearAll, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.shopping_clear_all))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun ShoppingRow(
    line: ShoppingLine,
    onToggle: (ShoppingLine) -> Unit,
    onDelete: (ShoppingLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = line.ingredient.name
    Surface(
        modifier = modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = line.checked, role = Role.Checkbox, onValueChange = { onToggle(line) }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = line.checked, onCheckedChange = null, modifier = Modifier.padding(12.dp))
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (line.checked) TextDecoration.LineThrough else null,
                    color = if (line.checked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    QuantityFormatter.format(line.quantity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { onDelete(line) }) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.shopping_delete_format, name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShoppingContentPreview() {
    fun line(id: Long, name: String, category: String, quantity: Quantity, checked: Boolean = false) =
        ShoppingLine(Ingredient(id, name, category, false), quantity, checked, listOf(id))

    MasakinTheme {
        ShoppingContent(
            list = ShoppingList(
                toBuy = listOf(
                    ShoppingGroup(
                        IngredientCategories.VEGETABLE,
                        listOf(line(1, "wortel", IngredientCategories.VEGETABLE, Quantity(2.0, Units.BUAH))),
                    ),
                    ShoppingGroup(
                        IngredientCategories.PROTEIN,
                        listOf(line(2, "ayam", IngredientCategories.PROTEIN, Quantity(1500.0, Units.G))),
                    ),
                ),
                bought = listOf(line(3, "bawang putih", IngredientCategories.SPICE, Quantity(3.0, Units.SIUNG), true)),
            ),
            onToggle = {},
            onDelete = {},
            onClearBought = {},
            onClearAll = {},
            onOpenPlanner = {},
            onShare = {},
        )
    }
}
