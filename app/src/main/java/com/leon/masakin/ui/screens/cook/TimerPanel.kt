package com.leon.masakin.ui.screens.cook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.leon.masakin.R
import com.leon.masakin.domain.model.TimerStatus
import com.leon.masakin.ui.theme.MasakinTheme

/** Panel semua timer aktif beserta sisa waktu dan kontrolnya. */
@Composable
fun TimerPanel(
    timers: List<TimerUi>,
    onPause: (Int) -> Unit,
    onResume: (Int) -> Unit,
    onReset: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(stringResource(R.string.timers_title), style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp).padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(timers, key = { it.id }) { timer ->
                    TimerRow(timer, onPause, onResume, onReset, onRemove)
                }
            }
        }
    }
}

@Composable
private fun TimerRow(
    timer: TimerUi,
    onPause: (Int) -> Unit,
    onResume: (Int) -> Unit,
    onReset: (Int) -> Unit,
    onRemove: (Int) -> Unit,
) {
    val finished = timer.status == TimerStatus.Finished
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                timer.label,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (finished) stringResource(R.string.timer_finished_status) else timer.remainingText,
                style = MaterialTheme.typography.headlineSmall,
                color = if (finished) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        when (timer.status) {
            TimerStatus.Running -> IconButton(onClick = { onPause(timer.id) }) {
                Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.timer_pause))
            }
            TimerStatus.Paused -> IconButton(onClick = { onResume(timer.id) }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.timer_resume))
            }
            TimerStatus.Finished -> Unit
        }
        IconButton(onClick = { onReset(timer.id) }) {
            Icon(Icons.Filled.Replay, contentDescription = stringResource(R.string.timer_reset))
        }
        IconButton(onClick = { onRemove(timer.id) }) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.timer_remove))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TimerPanelPreview() {
    MasakinTheme {
        TimerPanel(
            timers = listOf(
                TimerUi(1, "Langkah 2: Tumis bumbu", TimerStatus.Running, "1:42"),
                TimerUi(2, "Langkah 4: Rebus mie", TimerStatus.Paused, "3:00"),
                TimerUi(3, "Langkah 5: Goreng", TimerStatus.Finished, "0:00"),
            ),
            onPause = {}, onResume = {}, onReset = {}, onRemove = {},
        )
    }
}
