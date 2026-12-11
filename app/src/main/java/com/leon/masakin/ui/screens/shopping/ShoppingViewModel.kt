package com.leon.masakin.ui.screens.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.ShoppingRepository
import com.leon.masakin.domain.logic.ShoppingAggregator
import com.leon.masakin.domain.model.ShoppingLine
import com.leon.masakin.domain.model.ShoppingList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(
    val isLoading: Boolean = true,
    val list: ShoppingList = ShoppingList(),
)

class ShoppingViewModel(private val repository: ShoppingRepository) : ViewModel() {
    val uiState: StateFlow<ShoppingUiState> = repository.observeItems()
        .map { ShoppingUiState(isLoading = false, list = ShoppingAggregator.aggregate(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    /** Mencentang baris gabungan berarti mencentang semua baris mentah di bawahnya. */
    fun onToggle(line: ShoppingLine) {
        viewModelScope.launch { repository.setChecked(line.itemIds, !line.checked) }
    }

    fun onDelete(line: ShoppingLine) {
        viewModelScope.launch { repository.remove(line.itemIds) }
    }

    fun onClearBought() {
        viewModelScope.launch { repository.clearChecked() }
    }

    fun onClearAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { ShoppingViewModel(container.shoppingRepository) }
        }
    }
}
