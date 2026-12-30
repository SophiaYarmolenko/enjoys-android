package com.enjoys.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EnjoysColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = White,
    secondary = Dark,
    onSecondary = White,
    background = Bg,
    onBackground = Dark,
    surface = White,
    onSurface = Dark,
    surfaceVariant = CardBg,
    outline = Border,
)

@Composable
fun EnjoysTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EnjoysColorScheme,
        typography = EnjoysTypography,
        content = content
    )
}
