package com.leon.masakin.ui.screens.cook

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.leon.masakin.AppContainer
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.data.repository.SettingsRepository
import com.leon.masakin.domain.logic.TimerLogic
import com.leon.masakin.domain.model.CookSettings
import com.leon.masakin.domain.model.CookTimer
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.TimerStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Timer yang sudah siap tampil. */
data class TimerUi(
    val id: Int,
    val label: String,
    val status: TimerStatus,
    val remainingText: String,
)

data class TimerBanner(val id: Int, val label: String)

data class CookUiState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val stepIndex: Int = 0,
    val timers: List<TimerUi> = emptyList(),
    val banners: List<TimerBanner> = emptyList(),
    val canAddTimer: Boolean = true,
)

/** State layar masak (langkah dan semua timer) hidup di sini agar tahan rotasi. */
class CookViewModel(
    recipeId: Long,
    repository: RecipeRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    private val stepIndex = MutableStateFlow(0)
    private val timers = MutableStateFlow<List<CookTimer>>(emptyList())
    private val now = MutableStateFlow(clock())
    private val dismissedBanners = MutableStateFlow<Set<Int>>(emptySet())
    private var nextTimerId = 1

    private val _alerts = MutableSharedFlow<String>(extraBufferCapacity = 8)

    /** Satu emisi (label) tiap timer selesai; UI memicu getar + bunyi. */
    val alerts: SharedFlow<String> = _alerts

    val settings: StateFlow<CookSettings> = settingsRepository.cookSettings

    fun onSettingsChange(transform: (CookSettings) -> CookSettings) = settingsRepository.updateCookSettings(transform)

    val uiState: StateFlow<CookUiState> = combine(
        repository.observeRecipe(recipeId),
        stepIndex,
        timers,
        now,
        dismissedBanners,
    ) { recipe, step, timerList, nowMs, dismissed ->
        CookUiState(
            isLoading = false,
            recipe = recipe,
            stepIndex = step,
            timers = timerList.map {
                TimerUi(
                    id = it.id,
                    label = it.label,
                    status = it.status,
                    remainingText = TimerLogic.formatDuration(TimerLogic.remainingSeconds(it, nowMs)),
                )
            },
            banners = timerList
                .filter { it.status == TimerStatus.Finished && it.id !in dismissed }
                .map { TimerBanner(it.id, it.label) },
            canAddTimer = TimerLogic.canAdd(timerList),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CookUiState())

    init {
        viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                tick()
            }
        }
    }

    private fun tick() {
        val t = clock()
        now.value = t
        val before = timers.value
        val after = before.map { TimerLogic.tick(it, t) }
        if (after == before) return
        timers.value = after
        before.zip(after).forEach { (old, new) ->
            if (old.status != TimerStatus.Finished && new.status == TimerStatus.Finished) {
                _alerts.tryEmit(new.label)
            }
        }
    }

    fun onStepChanged(index: Int) = stepIndex.update { index }

    /** Timer untuk label yang sama yang masih aktif diabaikan; yang sudah selesai diganti. */
    fun onStartTimer(label: String, totalSeconds: Int) {
        val current = timers.value
        if (current.any { it.label == label && it.status != TimerStatus.Finished }) return
        val remaining = current.filterNot { it.label == label }
        if (!TimerLogic.canAdd(remaining)) return
        val timer = TimerLogic.start(nextTimerId++, label, totalSeconds, clock())
        timers.value = remaining + timer
    }

    fun onPauseTimer(id: Int) = updateTimer(id) { TimerLogic.pause(it, clock()) }

    fun onResumeTimer(id: Int) = updateTimer(id) { TimerLogic.resume(it, clock()) }

    fun onResetTimer(id: Int) {
        dismissedBanners.update { it - id }
        updateTimer(id) { TimerLogic.reset(it) }
    }

    fun onRemoveTimer(id: Int) {
        timers.update { list -> list.filterNot { it.id == id } }
    }

    fun onDismissBanner(id: Int) = dismissedBanners.update { it + id }

    private fun updateTimer(id: Int, transform: (CookTimer) -> CookTimer) {
        timers.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    companion object {
        private const val TICK_MILLIS = 250L

        fun factory(container: AppContainer, recipeId: Long) = viewModelFactory {
            initializer { CookViewModel(recipeId, container.recipeRepository, container.settingsRepository) }
        }
    }
}
