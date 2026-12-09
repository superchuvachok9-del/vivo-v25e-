package com.example.vital

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal object VitalColors {
    val background = Color(0xFFF3F1E9)
    val navigation = Color(0xFFFFFEFA)
    val surface = Color(0xFFFFFEFA)
    val surfaceElevated = Color(0xFFE9E8DE)
    val surfaceSoft = Color(0xFFE5E8DF)
    val border = Color(0xFFE2E0D6)

    val textPrimary = Color(0xFF1D302B)
    val textSecondary = Color(0xFF66736C)
    val textMuted = Color(0xFF89928B)

    val mint = Color(0xFF315F4D)
    val accent = Color(0xFF315F4D)
    val turquoise = Color(0xFF547C70)
    val violet = Color(0xFF6D7E9B)
    val blue = Color(0xFF5579A8)
    val lime = Color(0xFFD8E68B)
    val terracotta = Color(0xFFC47B61)

    val warning = Color(0xFFAE7540)
    val critical = Color(0xFFB65F5C)
    val success = Color(0xFF477C61)
}

private val VitalTypography = Typography(
    displayLarge = TextStyle(fontSize = 36.sp, lineHeight = 41.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1.35).sp),
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.9).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.45).sp),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.25.sp)
)

@Composable
fun VitalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = VitalColors.mint,
            onPrimary = Color.White,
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
