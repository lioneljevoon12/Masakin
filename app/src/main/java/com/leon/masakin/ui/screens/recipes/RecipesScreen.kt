package com.leon.masakin.ui.screens.recipes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.util.appContainer

/** Sementara (M1): hanya menampilkan daftar nama resep untuk memastikan seed terbaca. */
@Composable
fun RecipesScreen() {
    val viewModel: RecipesViewModel = viewModel(factory = RecipesViewModel.factory(LocalContext.current.appContainer))
    val state by viewModel.uiState.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        item {
            Text(
                stringResource(R.string.recipe_count_format, state.recipes.size),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(state.recipes, key = { it.id }) { recipe ->
            Text(recipe.name, modifier = Modifier.padding(vertical = 6.dp))
        }
    }
}
