package com.leon.masakin.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.leon.masakin.R
import com.leon.masakin.domain.logic.PortionScaler
import com.leon.masakin.ui.theme.MasakinTheme

/** Stepper porsi dengan batas [PortionScaler.MIN_SERVINGS]..[PortionScaler.MAX_SERVINGS]. */
@Composable
fun ServingStepper(
    servings: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(
            onClick = { onChange(servings - 1) },
            enabled = servings > PortionScaler.MIN_SERVINGS,
        ) {
            Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease_servings))
        }
        Text(
            text = servings.toString(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 48.dp),
        )
        FilledTonalIconButton(
            onClick = { onChange(servings + 1) },
            enabled = servings < PortionScaler.MAX_SERVINGS,
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increase_servings))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ServingStepperPreview() {
    MasakinTheme { ServingStepper(servings = 4, onChange = {}) }
}
