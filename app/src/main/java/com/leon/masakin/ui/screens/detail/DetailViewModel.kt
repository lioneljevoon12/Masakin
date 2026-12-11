package com.leon.masakin.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.data.repository.ShoppingRepository
import com.leon.masakin.domain.logic.IngredientDisplay
import com.leon.masakin.domain.logic.PortionScaler
import com.leon.masakin.domain.logic.RecipeMatcher
import com.leon.masakin.domain.logic.SubstitutionSuggester
import com.leon.masakin.domain.logic.ShoppingPlanner
import com.leon.masakin.domain.model.Recipe
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class IngredientStatus { InPantry, Missing, Staple }

/** Satu baris bahan yang sudah siap tampil. */
data class IngredientLine(
    val name: String,
    val quantity: String,
    val note: String,
    val status: IngredientStatus,
    /** Saran pengganti bila bahan ini kurang; kosong bila tidak ada saran. */
    val substitutes: List<String> = emptyList(),
    /** Bagian dari [substitutes] yang sudah ada di kulkas. */
    val substitutesInPantry: List<String> = emptyList(),
)

data class DetailUiState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val servings: Int = PortionScaler.MIN_SERVINGS,
    val useMetric: Boolean = false,
    val ingredientLines: List<IngredientLine> = emptyList(),
    /** Penanda ada/kurang hanya berguna bila kulkas berisi. */
    val showPantryStatus: Boolean = false,
)

/** Kejadian sekali tampil (snackbar), bukan bagian dari state layar. */
sealed interface DetailEvent {
    data class AddedToShopping(val count: Int) : DetailEvent
    data object NothingMissing : DetailEvent
}

class DetailViewModel(
    private val recipeId: Long,
    private val repository: RecipeRepository,
    private val pantryRepository: PantryRepository,
    private val shoppingRepository: ShoppingRepository,
) : ViewModel() {
    private val eventChannel = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = eventChannel.receiveAsFlow()

    /** null = belum diubah pengguna, pakai porsi asli resep. */
    private val chosenServings = MutableStateFlow<Int?>(null)
    private val useMetric = MutableStateFlow(false)

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeRecipe(recipeId),
        pantryRepository.observePantry(),
        chosenServings,
        useMetric,
    ) { recipe, pantry, chosen, metric ->
        if (recipe == null) {
            DetailUiState(isLoading = false)
        } else {
            val servings = PortionScaler.clampServings(chosen ?: recipe.servings)
            val match = RecipeMatcher.match(recipe, pantry.map { it.id }.toSet())
            val matchedIds = match.matchedIngredients.map { it.id }.toSet()
            val pantryNames = pantry.map { it.name }.toSet()
            DetailUiState(
                isLoading = false,
                recipe = recipe,
                servings = servings,
                useMetric = metric,
                showPantryStatus = pantry.isNotEmpty(),
                ingredientLines = recipe.ingredients.map { item ->
                    val status = when {
                        item.ingredient.isStaple -> IngredientStatus.Staple
                        item.ingredient.id in matchedIds -> IngredientStatus.InPantry
                        else -> IngredientStatus.Missing
                    }
                    // Saran pengganti hanya berguna bila kulkas berisi (kalau kosong, semua bahan "kurang").
                    val substitution = if (status == IngredientStatus.Missing && pantry.isNotEmpty()) {
                        SubstitutionSuggester.suggest(item.ingredient.name, pantryNames)
                    } else {
                        null
                    }
                    IngredientLine(
                        name = item.ingredient.name,
                        quantity = IngredientDisplay.quantityText(item, recipe.servings, servings, metric),
                        note = item.note,
                        status = status,
                        substitutes = substitution?.options.orEmpty(),
                        substitutesInPantry = substitution?.inPantry.orEmpty(),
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

    /** Menambah bahan yang kurang (sesuai porsi terpilih) ke belanja; menekan lagi menggantikan, bukan menumpuk. */
    fun onAddMissingToShopping() {
        val recipe = uiState.value.recipe ?: return
        val servings = uiState.value.servings
        viewModelScope.launch {
            val pantryIds = pantryRepository.observePantry().first().map { it.id }.toSet()
            val entries = ShoppingPlanner.missingEntries(recipe, servings, pantryIds)
            if (entries.isEmpty()) {
                eventChannel.send(DetailEvent.NothingMissing)
            } else {
                shoppingRepository.replaceForRecipe(recipe.id, entries)
                eventChannel.send(DetailEvent.AddedToShopping(entries.size))
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, recipeId: Long) = viewModelFactory {
            initializer {
                DetailViewModel(
                    recipeId,
                    container.recipeRepository,
                    container.pantryRepository,
                    container.shoppingRepository,
                )
            }
        }
    }
}
