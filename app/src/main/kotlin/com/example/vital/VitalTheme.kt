package com.example.vital

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal object VitalColors {
    val background = Color(0xFF0B1014)
    val navigation = Color(0xFF10171C)
    val surface = Color(0xFF151E24)
    val surfaceElevated = Color(0xFF1D2930)
    val surfaceSoft = Color(0xFF202E34)
    val border = Color(0xFF293940)

    val textPrimary = Color(0xFFF1F6F5)
    val textSecondary = Color(0xFFAAB9BA)
    val textMuted = Color(0xFF75878B)

    val mint = Color(0xFF8DE3B1)
    val accent = Color(0xFF8DE3B1)
    val turquoise = Color(0xFF55D6D0)
    val violet = Color(0xFFA995FF)
    val blue = Color(0xFF83B8FF)

    val warning = Color(0xFFE7BE72)
    val critical = Color(0xFFF08083)
    val success = Color(0xFF8DE3B1)
}

private val VitalTypography = Typography(
    displayLarge = TextStyle(fontSize = 35.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.25).sp),
    headlineLarge = TextStyle(fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.35.sp)
)

@Composable
fun VitalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = VitalColors.mint,
            onPrimary = VitalColors.background,
            secondary = VitalColors.turquoise,
            tertiary = VitalColors.violet,
            background = VitalColors.background,
            surface = VitalColors.surface,
            onBackground = VitalColors.textPrimary,
            onSurface = VitalColors.textPrimary,
            error = VitalColors.critical
        ),
        typography = VitalTypography,
        content = content
    )
}