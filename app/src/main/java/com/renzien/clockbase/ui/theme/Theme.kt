package com.renzien.clockbase.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ClockBaseLightColorScheme = lightColorScheme(
    primary = ClockBaseColors.DeepCyan,
    onPrimary = ClockBaseColors.PureWhite,
    primaryContainer = ClockBaseColors.SoftCyan,
    onPrimaryContainer = ClockBaseColors.DeepCyan,
    secondary = ClockBaseColors.PrimaryCyan,
    onSecondary = ClockBaseColors.PureWhite,
    background = ClockBaseColors.IceCyan,
    onBackground = ClockBaseColors.TextPrimary,
    surface = ClockBaseColors.PureWhite,
    onSurface = ClockBaseColors.TextPrimary,
    surfaceVariant = ClockBaseColors.SoftCyanSurface,
    onSurfaceVariant = ClockBaseColors.TextSecondary,
    outline = ClockBaseColors.CyanBorder,
    error = ClockBaseColors.ErrorMain,
    onError = ClockBaseColors.PureWhite
)

@Composable
fun ClockBaseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ClockBaseLightColorScheme,
        typography = ClockBaseTypography,
        content = content
    )
}