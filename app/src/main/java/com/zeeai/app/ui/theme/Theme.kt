package com.zeeai.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zeeai.app.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

data class ZeePalette(
    val background: Color,
    val cardSurface: Color,
    val aiBubbleSurface: Color,
    val userBubbleSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val iconTint: Color,
    val pillBackground: Color,
    val selectedFill: Color,
    val shadowDark: Color,
    val shadowLight: Color,
    val divider: Color
)

private val LightZeePalette = ZeePalette(
    background = Color(0xFFF3F4F6),
    cardSurface = Color(0xFFFFFFFF),
    aiBubbleSurface = Color(0xFFE9ECEF),   // Slight grey tint to distinguish AI from User
    userBubbleSurface = Color(0xFFFFFFFF), // Pure white floating card
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF6B7280),
    iconTint = Color(0xFF6E7177),
    pillBackground = Color(0xFFE5E7EB),
    selectedFill = Color(0xFF4B5563),
    shadowDark = Color(0x22000000),
    shadowLight = Color(0xCCFFFFFF),
    divider = Color(0xFFE2E4E8)
)

private val DarkZeePalette = ZeePalette(
    background = Color(0xFF141414),
    cardSurface = Color(0xFF1F1F1F),
    aiBubbleSurface = Color(0xFF2B2B2B),
    userBubbleSurface = Color(0xFF1C1C1C),
    textPrimary = Color(0xFFF3F4F6),
    textSecondary = Color(0xFFA1A1AA),
    iconTint = Color(0xFFA1A1AA),
    pillBackground = Color(0xFF333333),
    selectedFill = Color(0xFFD4D4D8),
    shadowDark = Color(0x66000000),
    shadowLight = Color(0x14FFFFFF),
    divider = Color(0xFF2E2E2E)
)

val LocalZeePalette = staticCompositionLocalOf { LightZeePalette }

private val ZeeTypography = Typography(
    bodyLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    titleMedium = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    labelLarge = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    labelSmall = TextStyle(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun ZeeTheme(
    themeMode: Int, // 0 = Terang, 1 = Sistem, 2 = Gelap
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        0 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val palette = if (isDark) DarkZeePalette else LightZeePalette

    CompositionLocalProvider(LocalZeePalette provides palette) {
        MaterialTheme(
            colorScheme = if (isDark) {
                darkColorScheme(
                    background = palette.background,
                    surface = palette.cardSurface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary
                )
            } else {
                lightColorScheme(
                    background = palette.background,
                    surface = palette.cardSurface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary
                )
            },
            typography = ZeeTypography,
            content = content
        )
    }
}
