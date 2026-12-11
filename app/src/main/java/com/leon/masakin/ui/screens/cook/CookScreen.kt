package com.leon.masakin.ui.screens.cook

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leon.masakin.R
import com.leon.masakin.domain.logic.TimerLogic
import com.leon.masakin.domain.model.Step
import com.leon.masakin.domain.model.TimerStatus
import com.leon.masakin.ui.components.EmptyState
import com.leon.masakin.util.CookFeedback
import com.leon.masakin.util.appContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookScreen(recipeId: Long, onExit: () -> Unit) {
    val context = LocalContext.current
    val viewModel: CookViewModel = viewModel(
        key = "cook-$recipeId",
        factory = CookViewModel.factory(context.appContainer, recipeId),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentSettings by rememberUpdatedState(settings)
    var showSettings by rememberSaveable { mutableStateOf(false) }

    KeepScreenOn()
    LaunchedEffect(viewModel) {
        viewModel.alerts.collect {
            CookFeedback.timerFinished(context, vibrate = currentSettings.vibrate, sound = currentSettings.sound)
        }
    }

    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    // "Di tengah jalan": sudah pindah langkah atau ada timer.
    val inProgress = state.stepIndex > 0 || state.timers.isNotEmpty()
    val requestExit = { if (inProgress) showExitDialog = true else onExit() }
    BackHandler(onBack = requestExit)

    val recipe = state.recipe
    when {
        state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        recipe == null || recipe.steps.isEmpty() -> EmptyState(
            emoji = stringResource(R.string.emoji_default),
            title = stringResource(if (recipe == null) R.string.recipe_not_found else R.string.cook_no_steps),
            message = "",
        )
        else -> {
            val steps = recipe.steps
            val pagerState = rememberPagerState(initialPage = state.stepIndex.coerceIn(0, steps.lastIndex)) { steps.size }
            LaunchedEffect(pagerState) {
                var first = true
                snapshotFlow { pagerState.currentPage }.collect {
                    viewModel.onStepChanged(it)
                    // Getar pendek tiap pindah langkah, kecuali saat layar baru dibuka.
                    if (!first && currentSettings.vibrate) CookFeedback.stepChanged(context)
                    first = false
                }
            }
            val scope = rememberCoroutineScope()
            val goToStep: (Int) -> Unit = { delta ->
                val target = pagerState.currentPage + delta
                if (target in 0 until pagerState.pageCount) scope.launch { pagerState.animateScrollToPage(target) }
            }
            val volumeKeys = context.appContainer.volumeKeys
            DisposableEffect(settings.volumeKeys, volumeKeys) {
                if (settings.volumeKeys) volumeKeys.handler = { forward -> goToStep(if (forward) 1 else -1) }
                onDispose { volumeKeys.handler = null }
            }
            ProximityWaveEffect(enabled = settings.wave) { goToStep(1) }
            val page = pagerState.currentPage
            val isLast = page == steps.lastIndex

            Scaffold(
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(recipe.name, style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        stringResource(R.string.cook_step_progress, page + 1, steps.size),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = requestExit) {
                                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cook_close))
                                }
                            },
                            actions = {
                                IconButton(onClick = { showSettings = true }) {
                                    Icon(
                                        Icons.Filled.Tune,
                                        contentDescription = stringResource(R.string.cook_settings_title),
                                    )
                                }
                            },
                        )
                        LinearProgressIndicator(
                            progress = { (page + 1f) / steps.size },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                bottomBar = {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        if (state.timers.isNotEmpty()) {
                            TimerPanel(
                                timers = state.timers,
                                onPause = viewModel::onPauseTimer,
                                onResume = viewModel::onResumeTimer,
                                onReset = viewModel::onResetTimer,
                                onRemove = viewModel::onRemoveTimer,
                            )
                        }
                        StepNavigation(
                            pagerState = pagerState,
                            isLast = isLast,
                            onPrevious = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                            onNext = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
                            onFinish = onExit,
                        )
                    }
                },
            ) { innerPadding ->
                Column(Modifier.fillMaxSize().padding(innerPadding)) {
                    state.banners.forEach { banner ->
                        FinishedBanner(banner.label, onDismiss = { viewModel.onDismissBanner(banner.id) })
                    }
                    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
                        StepPage(
                            step = steps[index],
                            timers = state.timers,
                            canAddTimer = state.canAddTimer,
                            onStartTimer = viewModel::onStartTimer,
                        )
                    }
                }
            }

            if (showSettings) {
                CookSettingsSheet(
                    settings = settings,
                    waveAvailable = remember { hasProximitySensor(context) },
                    onChange = viewModel::onSettingsChange,
                    onDismiss = { showSettings = false },
                )
            }

            if (showExitDialog) {
                AlertDialog(
                    onDismissRequest = { showExitDialog = false },
                    title = { Text(stringResource(R.string.cook_exit_title)) },
                    text = { Text(stringResource(R.string.cook_exit_message)) },
                    confirmButton = {
                        TextButton(onClick = { showExitDialog = false; onExit() }) {
                            Text(stringResource(R.string.cook_exit_confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showExitDialog = false }) {
                            Text(stringResource(R.string.cook_exit_cancel))
                        }
                    },
                )
            }
        }
    }
}

/** Layar tetap menyala selama layar masak tampil. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun StepPage(
    step: Step,
    timers: List<TimerUi>,
    canAddTimer: Boolean,
    onStartTimer: (label: String, seconds: Int) -> Unit,
) {
    val label = stringResource(R.string.timer_label_format, step.order, TimerLogic.shortTitle(step.instruction))
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            step.instruction,
            style = MaterialTheme.typography.headlineMedium,
            lineHeight = MaterialTheme.typography.headlineMedium.lineHeight * 1.15f,
        )
        step.timerSeconds?.let { seconds ->
            val alreadyRunning = timers.any { it.label == label && it.status != TimerStatus.Finished }
            FilledTonalButton(
                onClick = { onStartTimer(label, seconds) },
                enabled = canAddTimer && !alreadyRunning,
                shape = CircleShape,
            ) {
                Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.timer_start_format, TimerLogic.formatDuration(seconds)))
            }
            if (!canAddTimer && !alreadyRunning) {
                Text(
                    stringResource(R.string.timer_limit_reached),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun StepNavigation(
    pagerState: PagerState,
    isLast: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = pagerState.currentPage > 0,
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(56.dp),
            ) { Text(stringResource(R.string.cook_previous), style = MaterialTheme.typography.titleMedium) }
            Button(
                onClick = if (isLast) onFinish else onNext,
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(56.dp),
            ) {
                Text(
                    stringResource(if (isLast) R.string.cook_done else R.string.cook_next),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun FinishedBanner(label: String, onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.timer_finished_banner, label),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.timer_dismiss))
            }
        }
    }
}
