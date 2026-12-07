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
 val background=Color(0xFF0D1210); val navigation=Color(0xFF111915)
 val surface=Color(0xFF151D18); val surfaceElevated=Color(0xFF1B2620); val surfaceSoft=Color(0xFF202D25)
 val border=Color(0xFF29372F); val textPrimary=Color(0xFFF2F4EF); val textSecondary=Color(0xFFA7B2AA)
 val textMuted=Color(0xFF7D8981); val mint=Color(0xFF9BD8B0); val accent=Color(0xFFC5EF83)
 val warning=Color(0xFFE8B96A); val critical=Color(0xFFE27D79)
}
private val VitalTypography=Typography(
 displayLarge=TextStyle(fontSize=34.sp,lineHeight=39.sp,fontWeight=FontWeight.Bold,letterSpacing=(-1.1).sp),
 headlineLarge=TextStyle(fontSize=29.sp,lineHeight=34.sp,fontWeight=FontWeight.Bold,letterSpacing=(-0.7).sp),
 headlineMedium=TextStyle(fontSize=23.sp,lineHeight=28.sp,fontWeight=FontWeight.Bold),
 titleLarge=TextStyle(fontSize=18.sp,lineHeight=24.sp,fontWeight=FontWeight.SemiBold),
 titleMedium=TextStyle(fontSize=16.sp,lineHeight=21.sp,fontWeight=FontWeight.SemiBold),
 bodyLarge=TextStyle(fontSize=16.sp,lineHeight=23.sp), bodyMedium=TextStyle(fontSize=14.sp,lineHeight=20.sp),
 bodySmall=TextStyle(fontSize=12.sp,lineHeight=17.sp), labelLarge=TextStyle(fontSize=13.sp,lineHeight=18.sp,fontWeight=FontWeight.SemiBold),
 labelMedium=TextStyle(fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Medium)
)
@Composable fun VitalTheme(content:@Composable ()->Unit){
 MaterialTheme(colorScheme=darkColorScheme(primary=VitalColors.accent,onPrimary=VitalColors.background,secondary=VitalColors.mint,background=VitalColors.background,surface=VitalColors.surface,onBackground=VitalColors.textPrimary,onSurface=VitalColors.textPrimary,error=VitalColors.critical),typography=VitalTypography,content=content)
}