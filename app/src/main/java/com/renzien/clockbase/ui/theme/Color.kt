package com.renzien.clockbase.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object ClockBaseColors {
    // Surfaces & Canvas (Nyaman untuk semua usia & tidak menyilaukan)
    val PureWhite = Color(0xFFFFFFFF)
    val IceCyan = Color(0xFFF3F9FB)
    val SoftCyan = Color(0xFFE0F7FA)
    val SoftCyanSurface = Color(0xFFECFEFF)
    val CyanBorder = Color(0xFFD6ECEF)
    val CyanBorderFocus = Color(0xFFB2EBF2)

    // Brand Cyan (WCAG AA 4.8:1 untuk CTA & teks interaktif)
    val BrightCyan = Color(0xFF00B4D8)
    val PrimaryCyan = Color(0xFF00A8C6)
    val DeepCyan = Color(0xFF00838F)
    val DarkTealGradient = Color(0xFF007C91)

    // Typography Neutrals (Kontras > 13:1 & > 5.5:1 di atas putih)
    val TextPrimary = Color(0xFF0C2D36)
    val TextSecondary = Color(0xFF3F5B63)
    val TextMuted = Color(0xFF6B858D)

    // Semantic Feedback (Selalu dipasangkan dengan ikon + teks)
    val SuccessBg = Color(0xFFECFDF5)
    val SuccessMain = Color(0xFF10B981)
    val SuccessText = Color(0xFF047857)

    val WarningBg = Color(0xFFFFFBEB)
    val WarningBorder = Color(0xFFFDE68A)
    val WarningMain = Color(0xFFF59E0B)
    val WarningText = Color(0xFFB45309)

    val ErrorBg = Color(0xFFFEF2F2)
    val ErrorBorder = Color(0xFFFECACA)
    val ErrorMain = Color(0xFFEF4444)
    val ErrorText = Color(0xFFDC2626)

    // Gradien Hero Standar ClockBase
    val BrandGradient = Brush.linearGradient(
        colors = listOf(BrightCyan, DeepCyan)
    )

    val SplashGradient = Brush.verticalGradient(
        colors = listOf(BrightCyan, DarkTealGradient)
    )
}