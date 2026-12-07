package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TernakKUColorScheme = lightColorScheme(
    primary = WarmOrange,
    onPrimary = Color.White,
    primaryContainer = WarmOrangeLight,
    onPrimaryContainer = WarmOrange,
    secondary = FarmGreen,
    onSecondary = Color.White,
    secondaryContainer = FarmGreenSoft,
    onSecondaryContainer = FarmGreenDark,
    background = SoftBackground,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    onSurfaceVariant = TextMuted,
    error = DangerRed,
    errorContainer = DangerRedSoft,
    onErrorContainer = DangerRed
)

@Composable
fun TernakKUTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TernakKUColorScheme,
        typography = Typography,
        content = content
    )
}