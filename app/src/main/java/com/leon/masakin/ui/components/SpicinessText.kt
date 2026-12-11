package com.leon.masakin.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.leon.masakin.R
import com.leon.masakin.domain.model.Spiciness

@StringRes
fun spicinessLabelRes(level: Int): Int = when (level.coerceIn(Spiciness.NONE, Spiciness.MAX)) {
    0 -> R.string.spiciness_0
    1 -> R.string.spiciness_1
    2 -> R.string.spiciness_2
    else -> R.string.spiciness_3
}

/** Deretan cabai sesuai tingkat pedas; kosong bila tidak pedas. */
@Composable
fun chilies(level: Int): String = stringResource(R.string.emoji_chili).repeat(level.coerceIn(Spiciness.NONE, Spiciness.MAX))
