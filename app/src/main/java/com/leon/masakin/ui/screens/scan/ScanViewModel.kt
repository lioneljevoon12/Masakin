package com.leon.masakin.ui.screens.scan

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.ml.LabelRecognizer
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.domain.logic.LabelMapper
import com.leon.masakin.domain.logic.toggledId
import com.leon.masakin.domain.model.DetectedLabel
import com.leon.masakin.domain.model.ScannedIngredient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScanPhase { Capturing, Analyzing, Result, Failed }

data class ScanUiState(
    val phase: ScanPhase = ScanPhase.Capturing,
    /** Bahan yang dikenali dari foto; bisa dicentang sebelum ditambahkan. */
    val found: List<ScannedIngredient> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    /** Label mentah dari model, ditampilkan agar jelas apa yang "dilihat" aplikasi. */
    val rawLabels: List<DetectedLabel> = emptyList(),
)

/** Eksperimental: foto -> label ML Kit -> bahan di master -> dikonfirmasi pengguna -> kulkas. Foto tidak disimpan. */
class ScanViewModel(
    private val recognizer: LabelRecognizer,
    private val pantryRepository: PantryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState

    private val doneChannel = Channel<Unit>(Channel.BUFFERED)

    /** Satu emisi setelah bahan ditambahkan ke kulkas. */
    val added: Flow<Unit> = doneChannel.receiveAsFlow()

    fun onPhoto(bitmap: Bitmap) {
        _uiState.value = ScanUiState(phase = ScanPhase.Analyzing)
        viewModelScope.launch {
            try {
                val labels = recognizer.recognize(bitmap)
                val master = pantryRepository.observeAllIngredients().first()
                val found = LabelMapper.map(labels, master)
                _uiState.value = ScanUiState(
                    phase = ScanPhase.Result,
                    found = found,
                    selectedIds = found.map { it.ingredient.id }.toSet(),
                    rawLabels = labels.sortedByDescending { it.confidence }.take(MAX_RAW_LABELS),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ScanUiState(phase = ScanPhase.Failed)
            }
        }
    }

    fun onToggle(ingredientId: Long) = _uiState.update { it.copy(selectedIds = it.selectedIds.toggledId(ingredientId)) }

    fun onRetake() {
        _uiState.value = ScanUiState()
    }

    fun onAddSelected() {
        val ids = _uiState.value.selectedIds
        viewModelScope.launch {
            ids.forEach { pantryRepository.add(it) }
            doneChannel.send(Unit)
        }
    }

    companion object {
        private const val MAX_RAW_LABELS = 6

        fun factory(container: AppContainer) = viewModelFactory {
            initializer { ScanViewModel(container.labelRecognizer, container.pantryRepository) }
        }
    }
}
