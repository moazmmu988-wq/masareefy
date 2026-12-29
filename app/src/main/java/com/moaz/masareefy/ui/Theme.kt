package com.moaz.masareefy.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.moaz.masareefy.R

object AppColors {
    val Background = Color(0xFF0B0B0F)
    val Surface = Color(0xFF15151C)
    val SurfaceHigh = Color(0xFF1D1D26)
    val Gold = Color(0xFFE8B65A)
    val Text = Color(0xFFF3F3F7)
    val Muted = Color(0xFF9A9AA8)
    val Outline = Color(0xFF262632)
    val Danger = Color(0xFFE07070)
    val OnGold = Color(0xFF1A1408)
}

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 42.sp),
    headlineMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 26.sp),
    titleLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 17.sp),
    bodyLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = Tajawal, fontWeight = FontWeight.Medium, fontSize = 15.sp)
)

@Composable
fun MasareefyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AppColors.Gold,
            onPrimary = AppColors.OnGold,
            secondary = AppColors.Gold,
            onSecondary = AppColors.OnGold,
            background = AppColors.Background,
            onBackground = AppColors.Text,
            surface = AppColors.Surface,
            onSurface = AppColors.Text,
            surfaceVariant = AppColors.SurfaceHigh,
            onSurfaceVariant = AppColors.Muted,
            outline = AppColors.Outline,
            error = AppColors.Danger
        ),
        typography = AppTypography,
        content = content
    )
}
