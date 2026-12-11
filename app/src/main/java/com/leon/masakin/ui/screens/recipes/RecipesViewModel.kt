package com.leon.masakin.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.logic.RecipeCriteria
import com.leon.masakin.domain.logic.RecipeFilter
import com.leon.masakin.domain.logic.RecipeMatcher
import com.leon.masakin.domain.logic.RecipePicker
import com.leon.masakin.domain.logic.toggled
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.Regions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecipesUiState(
    val isLoading: Boolean = true,
    val criteria: RecipeCriteria = RecipeCriteria(),
    val categories: List<String> = emptyList(),
    /** Daerah yang benar-benar dipakai resep, urut sesuai [Regions.ALL]. */
    val availableRegions: List<String> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    /** id resep -> persentase cocok; kosong bila kulkas kosong. */
    val matchPercents: Map<Long, Int> = emptyMap(),
    val pantryIds: Set<Long> = emptySet(),
)

class RecipesViewModel(
    private val repository: RecipeRepository,
    pantryRepository: PantryRepository,
) : ViewModel() {
    private val criteria = MutableStateFlow(RecipeCriteria())

    val uiState: StateFlow<RecipesUiState> = combine(
        repository.observeRecipes(),
        pantryRepository.observePantry(),
        criteria,
    ) { all, pantry, current ->
        val pantryIds = pantry.map { it.id }.toSet()
        val usedRegions = all.map { it.region }.toSet()
        RecipesUiState(
            isLoading = false,
            criteria = current,
            categories = RecipeFilter.categories(all),
            availableRegions = Regions.ALL.filter { it in usedRegions },
            recipes = RecipeFilter.filter(all, current),
            pantryIds = pantryIds,
            matchPercents = if (pantryIds.isEmpty()) {
                emptyMap()
            } else {
                all.associate { it.id to RecipeMatcher.match(it, pantryIds).percentLabel }
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    fun onQueryChange(value: String) = criteria.update { it.copy(query = value) }

    fun onCategorySelected(category: String?) = criteria.update { it.copy(category = category) }

    fun onFavoritesOnlyChange(value: Boolean) = criteria.update { it.copy(favoritesOnly = value) }

    fun onToggleRegion(value: String) = criteria.update { it.copy(regions = it.regions.toggled(value)) }

    fun onToggleDifficulty(value: String) = criteria.update { it.copy(difficulties = it.difficulties.toggled(value)) }

    fun onToggleMealTime(value: String) = criteria.update { it.copy(mealTimes = it.mealTimes.toggled(value)) }

    fun onToggleTechnique(value: String) = criteria.update { it.copy(techniques = it.techniques.toggled(value)) }

    fun onMaxSpicinessChange(value: Int?) = criteria.update { it.copy(maxSpiciness = value) }

    fun onVegetarianOnlyChange(value: Boolean) = criteria.update { it.copy(vegetarianOnly = value) }

    fun onClearAdvanced() = criteria.update { it.clearAdvanced() }

    /** Id resep pilihan "Masak apa hari ini?" dari hasil filter yang sedang tampil; null bila daftar kosong. */
    fun pickRandomRecipeId(): Long? {
        val state = uiState.value
        return RecipePicker.pick(state.recipes, state.pantryIds)?.id
    }

    fun onToggleFavorite(recipe: Recipe) {
        viewModelScope.launch { repository.setFavorite(recipe.id, !recipe.isFavorite) }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { RecipesViewModel(container.recipeRepository, container.pantryRepository) }
        }
    }
}
