package com.tejaratnama.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Card,
    secondary = Turquoise,
    tertiary = Purple,
    background = Bg,
    surface = Card,
    onSurface = NavyDark,
    error = Red
)

@Composable
fun TejaratNamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography, content = content)
}
