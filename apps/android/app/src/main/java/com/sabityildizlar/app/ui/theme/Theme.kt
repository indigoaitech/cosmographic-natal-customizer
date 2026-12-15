package com.sabityildizlar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SpaceBg = Color(0xFF070B18)
val SpaceBgAlt = Color(0xFF0D1430)
val NeonViolet = Color(0xFFC4B5FD) // lilac, less phosphor purple
val NeonCyan = Color(0xFF38BDF8) // sky
val NeonMint = Color(0xFF6EE7B7)
val CosmoGold = Color(0xFFFCD34D) // brighter amber-gold
val CosmoIndigo = Color(0xFF4338CA)
val CosmoCoral = Color(0xFFFB7185)
val CardSurface = Color(0xFF121A33)
val CardStroke = Color(0x55FCD34D)
val TextPrimary = Color(0xFFF4F7FF)
val TextMuted = Color(0xFFB4C0DC)
val WarningAmber = Color(0xFFFBBF24)

private val ColorScheme = darkColorScheme(
    primary = NeonViolet,
    secondary = NeonCyan,
    tertiary = NeonMint,
    background = SpaceBg,
    surface = CardSurface,
    onPrimary = Color(0xFF0B1020),
    onSecondary = Color(0xFF0B1020),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = CardStroke
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = NeonCyan
    )
)

val SpaceBrush = Brush.verticalGradient(listOf(SpaceBg, SpaceBgAlt, Color(0xFF10182F)))

@Composable
fun SabitYildizlarTheme(content: @Composable () -> Unit) {
    // Karanlık uzay teması sabit; sistem açık olsa da uygulama karanlık kalır.
    @Suppress("UNUSED_VARIABLE")
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = AppTypography,
        content = content
    )
}
