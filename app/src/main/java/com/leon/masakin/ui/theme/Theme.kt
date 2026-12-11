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
    background = Surface40,
    onBackground = OnCream40,
    surface = Surface40,
    onSurface = OnCream40,
    surfaceVariant = SurfaceVariant40,
    onSurfaceVariant = OnCreamVariant40,
    surfaceContainerLowest = SurfaceLowest40,
    surfaceContainerLow = SurfaceLow40,
    surfaceContainer = SurfaceContainer40,
    surfaceContainerHigh = SurfaceHigh40,
    surfaceContainerHighest = SurfaceHighest40,
    outline = Outline40,
    outlineVariant = OutlineVariant40,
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
    background = Surface80,
    onBackground = OnCocoa80,
    surface = Surface80,
    onSurface = OnCocoa80,
    surfaceVariant = SurfaceVariant80,
    onSurfaceVariant = OnCocoaVariant80,
    surfaceContainerLowest = SurfaceLowest80,
    surfaceContainerLow = SurfaceLow80,
    surfaceContainer = SurfaceContainer80,
    surfaceContainerHigh = SurfaceHigh80,
    surfaceContainerHighest = SurfaceHighest80,
    outline = Outline80,
    outlineVariant = OutlineVariant80,
)

@Composable
fun MasakinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar identitas warna terakota konsisten; ubah ke true untuk mengikuti wallpaper (Android 12+).
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                // Mode terang selalu berlatar putih, warna aksen tetap mengikuti wallpaper.
                dynamicLightColorScheme(context).copy(background = Surface40, surface = Surface40)
            }
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MasakinTypography,
        shapes = MasakinShapes,
        content = content,
    )
}
