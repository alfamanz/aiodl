package com.salz.aiodl.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NeonCyan = Color(0xFF22D3EE)
val NeonPink = Color(0xFFFF2D95)
val NeonViolet = Color(0xFFA855F7)
val NightBg = Color(0xFF07070F)
val CardBg = Color(0xFF121222)
val TextMuted = Color(0xFF9C9CBC)

private val AiodlColors = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF001318),
    secondary = NeonPink,
    onSecondary = Color.White,
    tertiary = NeonViolet,
    onTertiary = Color.White,
    background = NightBg,
    onBackground = Color(0xFFF5F5FF),
    surface = CardBg,
    onSurface = Color(0xFFF5F5FF),
    surfaceVariant = Color(0xFF1B1B32),
    onSurfaceVariant = Color(0xFFC5C5E0),
    outline = Color(0xFF3B3B5E),
    error = Color(0xFFFF6B81)
)

private val AiodlTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp)
)

@Composable
fun AiodlTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AiodlColors,
        typography = AiodlTypography,
        content = content
    )
}
