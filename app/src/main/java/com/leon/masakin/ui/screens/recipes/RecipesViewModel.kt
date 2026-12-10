package com.leon.masakin.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RecipesUiState(val recipes: List<Recipe> = emptyList())

class RecipesViewModel(repository: RecipeRepository) : ViewModel() {
    val uiState: StateFlow<RecipesUiState> = repository.observeRecipes()
        .map { RecipesUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { RecipesViewModel(container.recipeRepository) }
        }
    }
}
