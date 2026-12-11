package com.leon.masakin.ui.screens.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.domain.logic.IngredientSearch
import com.leon.masakin.domain.logic.RecipeMatcher
import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.MatchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PantryUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val suggestions: List<Ingredient> = emptyList(),
    /** Tawarkan "Tambah '<teks>' sebagai bahan baru". */
    val canCreate: Boolean = false,
    val newName: String = "",
    val pantry: List<Ingredient> = emptyList(),
    val matches: List<MatchResult> = emptyList(),
    /** Batas jumlah bahan kurang pada daftar resep; null berarti semua. */
    val maxMissing: Int? = null,
)

class PantryViewModel(
    private val pantryRepository: PantryRepository,
    recipeRepository: RecipeRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val maxMissing = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<PantryUiState> = combine(
        pantryRepository.observePantry(),
        pantryRepository.observeAllIngredients(),
        recipeRepository.observeRecipes(),
        query,
        maxMissing,
    ) { pantry, master, recipes, q, limit ->
        val ids = pantry.map { it.id }.toSet()
        val suggestions = IngredientSearch.suggestions(master, q, ids)
        PantryUiState(
            isLoading = false,
            query = q,
            suggestions = suggestions,
            canCreate = suggestions.isEmpty() && IngredientSearch.canCreate(master, q),
            newName = IngredientSearch.normalize(q),
            pantry = pantry,
            matches = RecipeMatcher.filterByMissing(RecipeMatcher.rank(recipes, ids), limit),
            maxMissing = limit,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PantryUiState())

    fun onQueryChange(value: String) = query.update { value }

    fun onMaxMissingChange(value: Int?) = maxMissing.update { value }

    fun onAdd(ingredient: Ingredient) {
        query.update { "" }
        viewModelScope.launch { pantryRepository.add(ingredient.id) }
    }

    fun onCreate() {
        val name = uiState.value.newName
        if (name.isEmpty()) return
        query.update { "" }
        viewModelScope.launch { pantryRepository.addNew(name) }
    }

    /**
     * Tombol selesai pada keyboard: hanya memilih saran pertama. Bahan baru tidak dibuat dari sini
     * supaya salah ketik tidak mengotori master bahan; pengguna harus mengetuk tawarannya.
     */
    fun onSubmit() {
        uiState.value.suggestions.firstOrNull()?.let(::onAdd)
    }

    fun onRemove(ingredient: Ingredient) {
        viewModelScope.launch { pantryRepository.remove(ingredient.id) }
    }

    fun onClear() {
        viewModelScope.launch { pantryRepository.clear() }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { PantryViewModel(container.pantryRepository, container.recipeRepository) }
        }
    }
}
