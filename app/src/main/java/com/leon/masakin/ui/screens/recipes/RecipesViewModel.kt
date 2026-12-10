package com.leon.masakin.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.logic.RecipeFilter
import com.leon.masakin.domain.logic.RecipeMatcher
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
    /** id resep -> persentase cocok; kosong bila kulkas kosong. */
    val matchPercents: Map<Long, Int> = emptyMap(),
)

class RecipesViewModel(
    private val repository: RecipeRepository,
    pantryRepository: PantryRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)
    private val favoritesOnly = MutableStateFlow(false)

    val uiState: StateFlow<RecipesUiState> = combine(
        repository.observeRecipes(),
        pantryRepository.observePantry(),
        query,
        selectedCategory,
        favoritesOnly,
    ) { all, pantry, q, category, favorites ->
        val pantryIds = pantry.map { it.id }.toSet()
        RecipesUiState(
            isLoading = false,
            query = q,
            categories = RecipeFilter.categories(all),
            selectedCategory = category,
            favoritesOnly = favorites,
            recipes = RecipeFilter.filter(all, q, category, favorites),
            matchPercents = if (pantryIds.isEmpty()) {
                emptyMap()
            } else {
                all.associate { it.id to RecipeMatcher.match(it, pantryIds).percentLabel }
            },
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
            initializer { RecipesViewModel(container.recipeRepository, container.pantryRepository) }
        }
    }
}
