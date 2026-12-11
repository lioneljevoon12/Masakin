package com.leon.masakin.ui.screens.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.data.repository.ShoppingRepository
import com.leon.masakin.domain.logic.ShoppingPlanner
import com.leon.masakin.domain.logic.toggledId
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

data class PlannerUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val recipes: List<Recipe> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
)

/** Memilih beberapa resep sekaligus; bahan kurangnya digabung di daftar belanja. */
class PlannerViewModel(
    recipeRepository: RecipeRepository,
    private val pantryRepository: PantryRepository,
    private val shoppingRepository: ShoppingRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")

    /** null sampai resep yang sudah ada di belanja selesai dibaca; setelah itu diubah pengguna. */
    private val selected = MutableStateFlow<Set<Long>?>(null)
    private var initiallyPlanned: Set<Long> = emptySet()
    private val doneChannel = Channel<Unit>(Channel.BUFFERED)

    /** Satu emisi setelah rencana tersimpan; UI kembali ke layar Belanja. */
    val saved: Flow<Unit> = doneChannel.receiveAsFlow()

    private val allRecipes = recipeRepository.observeRecipes()

    val uiState: StateFlow<PlannerUiState> = combine(allRecipes, selected, query) { recipes, chosen, q ->
        val needle = q.trim()
        PlannerUiState(
            isLoading = chosen == null,
            query = q,
            recipes = recipes.filter { needle.isEmpty() || it.name.contains(needle, ignoreCase = true) },
            selectedIds = chosen.orEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannerUiState())

    init {
        viewModelScope.launch {
            initiallyPlanned = shoppingRepository.observeItems().first().mapNotNull { it.recipeId }.toSet()
            selected.value = initiallyPlanned
        }
    }

    fun onQueryChange(value: String) = query.update { value }

    fun onToggle(recipeId: Long) = selected.update { it?.toggledId(recipeId) }

    fun onSave() {
        val chosen = selected.value ?: return
        viewModelScope.launch {
            val recipes = allRecipes.first().filter { it.id in chosen }
            val pantryIds = pantryRepository.observePantry().first().map { it.id }.toSet()
            shoppingRepository.applyPlan(
                plan = ShoppingPlanner.planEntries(recipes, pantryIds),
                removedRecipeIds = initiallyPlanned - chosen,
            )
            doneChannel.send(Unit)
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                PlannerViewModel(
                    container.recipeRepository,
                    container.pantryRepository,
                    container.shoppingRepository,
                )
            }
        }
    }
}
