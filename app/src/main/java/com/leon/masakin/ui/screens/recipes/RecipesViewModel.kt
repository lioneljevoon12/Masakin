package com.leon.masakin.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.logic.RecipeFilter
import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipesUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val favoritesOnly: Boolean = false,
    val recipes: List<Recipe> = emptyList(),
)

class RecipesViewModel(private val repository: RecipeRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val favoritesOnly = MutableStateFlow(false)

    val uiState: StateFlow<RecipesUiState> = combine(
        repository.observeRecipes(),
        query,
        selectedCategory,
        favoritesOnly,
    ) { all, q, category, favorites ->
        RecipesUiState(
            isLoading = false,
            query = q,
            categories = RecipeFilter.categories(all),
            selectedCategory = category,
            favoritesOnly = favorites,
            recipes = RecipeFilter.filter(all, q, category, favorites),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    fun onQueryChange(value: String) = query.update { value }

    fun onCategorySelected(category: String?) = selectedCategory.update { category }

    fun onFavoritesOnlyChange(value: Boolean) = favoritesOnly.update { value }

    fun onToggleFavorite(recipe: Recipe) {
        viewModelScope.launch { repository.setFavorite(recipe.id, !recipe.isFavorite) }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { RecipesViewModel(container.recipeRepository) }
        }
    }
}
