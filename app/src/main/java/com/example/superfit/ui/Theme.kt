package com.example.superfit.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val Mint = Color(0xFF86EFAC)
val Green = Color(0xFF4ADE80)
val TextPrimary = Color(0xFFF2F6F3)
val Muted = Color(0xFFA3ADA6)
val Track = Color(0xFF303A34)
val Panel = Color(0xFF1B211D)
val Sheet = Color(0xFF141815)
val Dark = Color(0xFF121212)
val Black = Color(0xFF0A0A0A)
val ProteinColor = Mint
val FatColor = Color(0xFFF2C879)
val CarbColor = Color(0xFF91C5F5)

@Composable
fun SuperFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint, onPrimary = Color(0xFF092C16), secondary = Green,
        onSecondary = Color(0xFF092C16),
        background = Dark, surface = Panel, surfaceVariant = Track,
        onBackground = TextPrimary, onSurface = TextPrimary,
        onSurfaceVariant = Muted, outline = Color(0xFF65736A),
        surfaceContainerLowest = Black, surfaceContainerLow = Sheet,
        surfaceContainer = Panel, surfaceContainerHigh = Color(0xFF232B25),
        surfaceContainerHighest = Track,
        surfaceTint = Mint, error = Color(0xFFFFB4AB)
    )) {
        // Box с градиентом сам не задаёт цвет текста. Явно передаём светлый
        // цвет всем обычным Text и Icon, чтобы они не стали чёрными на тёмном фоне.
        CompositionLocalProvider(LocalContentColor provides TextPrimary) {
            content()
        }
    }
}
