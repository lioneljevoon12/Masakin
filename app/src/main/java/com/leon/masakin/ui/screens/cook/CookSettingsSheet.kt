package com.leon.masakin.ui.screens.cook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.leon.masakin.R
import com.leon.masakin.domain.model.CookSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookSettingsSheet(
    settings: CookSettings,
    waveAvailable: Boolean,
    onChange: ((CookSettings) -> CookSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.cook_settings_title), style = MaterialTheme.typography.titleLarge)
            SettingRow(
                title = stringResource(R.string.cook_settings_vibrate),
                hint = stringResource(R.string.cook_settings_vibrate_hint),
                checked = settings.vibrate,
                onCheckedChange = { value -> onChange { it.copy(vibrate = value) } },
            )
            SettingRow(
                title = stringResource(R.string.cook_settings_sound),
                hint = stringResource(R.string.cook_settings_sound_hint),
                checked = settings.sound,
                onCheckedChange = { value -> onChange { it.copy(sound = value) } },
            )
            SettingRow(
                title = stringResource(R.string.cook_settings_volume),
                hint = stringResource(R.string.cook_settings_volume_hint),
                checked = settings.volumeKeys,
                onCheckedChange = { value -> onChange { it.copy(volumeKeys = value) } },
            )
            SettingRow(
                title = stringResource(R.string.cook_settings_wave),
                hint = stringResource(
                    if (waveAvailable) R.string.cook_settings_wave_hint else R.string.cook_settings_wave_unavailable,
                ),
                checked = settings.wave && waveAvailable,
                enabled = waveAvailable,
                onCheckedChange = { value -> onChange { it.copy(wave = value) } },
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}
