package com.leon.masakin.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.logic.IngredientDisplay
import com.leon.masakin.domain.logic.PortionScaler
import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Satu baris bahan yang sudah siap tampil. */
data class IngredientLine(
    val name: String,
    val quantity: String,
    val note: String,
    val isStaple: Boolean,
)

data class DetailUiState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val servings: Int = PortionScaler.MIN_SERVINGS,
    val useMetric: Boolean = false,
    val ingredientLines: List<IngredientLine> = emptyList(),
)

class DetailViewModel(
    private val recipeId: Long,
    private val repository: RecipeRepository,
) : ViewModel() {
    /** null = belum diubah pengguna, pakai porsi asli resep. */
    private val chosenServings = MutableStateFlow<Int?>(null)
    private val useMetric = MutableStateFlow(false)

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeRecipe(recipeId),
        chosenServings,
        useMetric,
    ) { recipe, chosen, metric ->
        if (recipe == null) {
            DetailUiState(isLoading = false)
        } else {
            val servings = PortionScaler.clampServings(chosen ?: recipe.servings)
            DetailUiState(
                isLoading = false,
                recipe = recipe,
                servings = servings,
                useMetric = metric,
                ingredientLines = recipe.ingredients.map { item ->
                    IngredientLine(
                        name = item.ingredient.name,
                        quantity = IngredientDisplay.quantityText(item, recipe.servings, servings, metric),
                        note = item.note,
                        isStaple = item.ingredient.isStaple,
                    )
                },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    fun onServingsChange(value: Int) = chosenServings.update { PortionScaler.clampServings(value) }

    fun onMetricChange(metric: Boolean) = useMetric.update { metric }

    fun onToggleFavorite() {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch { repository.setFavorite(recipe.id, !recipe.isFavorite) }
    }

    companion object {
        fun factory(container: AppContainer, recipeId: Long) = viewModelFactory {
            initializer { DetailViewModel(recipeId, container.recipeRepository) }
        }
    }
}
