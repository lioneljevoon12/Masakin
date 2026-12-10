package com.leon.masakin.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Terracotta40,
    onPrimary = OnTerracotta40,
    primaryContainer = TerracottaContainer40,
    onPrimaryContainer = OnTerracottaContainer40,
    secondary = Clay40,
    secondaryContainer = ClayContainer40,
    onSecondaryContainer = OnClayContainer40,
    tertiary = Mustard40,
    tertiaryContainer = MustardContainer40,
    background = Cream40,
    onBackground = OnCream40,
    surface = Cream40,
    onSurface = OnCream40,
    surfaceVariant = CreamVariant40,
    onSurfaceVariant = OnCreamVariant40,
    outline = Outline40,
)

private val DarkColors = darkColorScheme(
    primary = Terracotta80,
    onPrimary = OnTerracotta80,
    primaryContainer = TerracottaContainer80,
    onPrimaryContainer = OnTerracottaContainer80,
    secondary = Clay80,
    secondaryContainer = ClayContainer80,
    onSecondaryContainer = OnClayContainer80,
    tertiary = Mustard80,
    tertiaryContainer = MustardContainer80,
    background = Cocoa80,
    onBackground = OnCocoa80,
    surface = Cocoa80,
    onSurface = OnCocoa80,
    surfaceVariant = CocoaVariant80,
    onSurfaceVariant = OnCocoaVariant80,
    outline = Outline80,
)

@Composable
fun MasakinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
