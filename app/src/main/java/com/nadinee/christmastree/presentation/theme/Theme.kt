package com.nadinee.christmastree.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ChristmasColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DarkForest,
    primaryContainer = ColorContainerGold,
    onPrimaryContainer = ColorOnContainerGold,
    secondary = DeepEvergreen,
    onSecondary = WarmCream,
    tertiary = MutedBurgundy,
    onTertiary = WarmCream,
    background = DarkForest,
    onBackground = WarmCream,
    surface = DarkForest,
    onSurface = WarmCream,
    surfaceVariant = DeepEvergreen,
    onSurfaceVariant = OnSurfaceMuted,
    outline = OutlineEvergreen,
    error = MutedBurgundy,
    onError = SnowWhite
)

private val ColorContainerGold get() = androidx.compose.ui.graphics.Color(0xFF3F2E00)
private val ColorOnContainerGold get() = androidx.compose.ui.graphics.Color(0xFFFFDF9D)

@Composable
fun ChristmasStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChristmasColorScheme,
        typography = ChristmasTypography,
        content = content
    )
}
