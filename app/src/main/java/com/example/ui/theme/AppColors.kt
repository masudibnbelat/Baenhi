package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppThemeColors(
    val isDark: Boolean,
    val screenBg: Color,
    val cardBg: Color,
    val headerBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val divider: Color,
    val green: Color,
    val greenPillBg: Color,
    val todayPeachBg: Color,
    val bnNumeralColor: Color,
    val fridayColor: Color,
    val overflowDayColor: Color,
    val bottomBarBg: Color,
    val headerGradientColors: List<Color> = listOf(green, green)
)

// 1. Classic Green (Default Light)
val LightAppColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFF4F6F4),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFF9FBF9),
    textPrimary = Color(0xFF1B2E1C),
    textSecondary = Color(0xFF617263),
    border = Color(0xFFD4DFD5),
    divider = Color(0xFFE2ECE3),
    green = Color(0xFF2E7D32),
    greenPillBg = Color(0xFFDCEFD8),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFF1B5E20),
    fridayColor = Color(0xFFD32F2F),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFF4F6F4),
    headerGradientColors = listOf(Color(0xFF1E6B24), Color(0xFF2E7D32), Color(0xFF388E3C), Color(0xFF43A047))
)

// 2. Midnight Dark (Default Dark)
val DarkAppColors = AppThemeColors(
    isDark = true,
    screenBg = Color(0xFF111411),
    cardBg = Color(0xFF19201A),
    headerBg = Color(0xFF1F2820),
    textPrimary = Color(0xFFEEEEEE),
    textSecondary = Color(0xFFA5B2A6),
    border = Color(0xFF2D3B2E),
    divider = Color(0xFF243025),
    green = Color(0xFF4CAF50),
    greenPillBg = Color(0xFF1B5E20),
    todayPeachBg = Color(0xFF4E342E),
    bnNumeralColor = Color(0xFF81C784),
    fridayColor = Color(0xFFEF5350),
    overflowDayColor = Color(0xFF616161),
    bottomBarBg = Color(0xFF111411),
    headerGradientColors = listOf(Color(0xFF121813), Color(0xFF18231A), Color(0xFF1D2C1F), Color(0xFF233525))
)

// 3. Royal Indigo / Blue Theme
val RoyalBlueLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFF3F5FC),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFF8F9FE),
    textPrimary = Color(0xFF1A237E),
    textSecondary = Color(0xFF5C6BC0),
    border = Color(0xFFD0D7F5),
    divider = Color(0xFFE3E7FA),
    green = Color(0xFF1976D2),
    greenPillBg = Color(0xFFE1F0FF),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFF0D47A1),
    fridayColor = Color(0xFFD32F2F),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFF3F5FC),
    headerGradientColors = listOf(Color(0xFF0D47A1), Color(0xFF1565C0), Color(0xFF1976D2), Color(0xFF1E88E5))
)

// 4. Emerald Teal / Forest Theme
val TealLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFF0F7F6),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFF5FAF9),
    textPrimary = Color(0xFF004D40),
    textSecondary = Color(0xFF00796B),
    border = Color(0xFFB2DFDB),
    divider = Color(0xFFE0F2F1),
    green = Color(0xFF00897B),
    greenPillBg = Color(0xFFE0F2F1),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFF004D40),
    fridayColor = Color(0xFFD32F2F),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFF0F7F6),
    headerGradientColors = listOf(Color(0xFF004D40), Color(0xFF00695C), Color(0xFF00796B), Color(0xFF00897B))
)

// 5. Deep Purple / Amethyst Theme
val PurpleLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFF7F2FA),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFFAF7FC),
    textPrimary = Color(0xFF311B92),
    textSecondary = Color(0xFF5E35B1),
    border = Color(0xFFE1D5EC),
    divider = Color(0xFFEDE7F6),
    green = Color(0xFF673AB7),
    greenPillBg = Color(0xFFEDE7F6),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFF4A148C),
    fridayColor = Color(0xFFD32F2F),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFF7F2FA),
    headerGradientColors = listOf(Color(0xFF4A148C), Color(0xFF5E35B1), Color(0xFF673AB7), Color(0xFF7E57C2))
)

// 6. AMOLED Pure Black Theme
val AmoledDarkColors = AppThemeColors(
    isDark = true,
    screenBg = Color(0xFF000000),
    cardBg = Color(0xFF0D0D0D),
    headerBg = Color(0xFF141414),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9E9E9E),
    border = Color(0xFF262626),
    divider = Color(0xFF1F1F1F),
    green = Color(0xFF26A69A),
    greenPillBg = Color(0xFF004D40),
    todayPeachBg = Color(0xFF4E342E),
    bnNumeralColor = Color(0xFF80CBC4),
    fridayColor = Color(0xFFFF5252),
    overflowDayColor = Color(0xFF424242),
    bottomBarBg = Color(0xFF000000),
    headerGradientColors = listOf(Color(0xFF000000), Color(0xFF08120C), Color(0xFF0E1A11), Color(0xFF142417))
)

// 7. Crimson Red Theme
val CrimsonRedLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFFFF5F5),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFFFF0F0),
    textPrimary = Color(0xFF881337),
    textSecondary = Color(0xFF9F1239),
    border = Color(0xFFFECDD3),
    divider = Color(0xFFFFE4E6),
    green = Color(0xFFE11D48),
    greenPillBg = Color(0xFFFFE4E6),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFFBE123C),
    fridayColor = Color(0xFF991B1B),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFFFF5F5),
    headerGradientColors = listOf(Color(0xFF9F1239), Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFF43F5E))
)

// 8. Sunset Amber Theme
val SunsetAmberLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFFFFBEB),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFFEF3C7),
    textPrimary = Color(0xFF78350F),
    textSecondary = Color(0xFF92400E),
    border = Color(0xFFFDE68A),
    divider = Color(0xFFFEF3C7),
    green = Color(0xFFD97706),
    greenPillBg = Color(0xFFFEF3C7),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFFB45309),
    fridayColor = Color(0xFFDC2626),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFFFFBEB),
    headerGradientColors = listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B))
)

// 9. Rose Pink Theme
val RosePinkLightColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFFDF2F8),
    cardBg = Color(0xFFFFFFFF),
    headerBg = Color(0xFFFCE7F3),
    textPrimary = Color(0xFF831843),
    textSecondary = Color(0xFF9D174D),
    border = Color(0xFFFBCFE8),
    divider = Color(0xFFFCE7F3),
    green = Color(0xFFDB2777),
    greenPillBg = Color(0xFFFCE7F3),
    todayPeachBg = Color(0xFFFFE0B2),
    bnNumeralColor = Color(0xFFBE185D),
    fridayColor = Color(0xFFBE123C),
    overflowDayColor = Color(0xFFB0BEC5),
    bottomBarBg = Color(0xFFFDF2F8),
    headerGradientColors = listOf(Color(0xFF9D174D), Color(0xFFBE185D), Color(0xFFDB2777), Color(0xFFEC4899))
)

fun getAppThemeColors(themeMode: String): AppThemeColors {
    return when (themeMode) {
        "dark" -> DarkAppColors
        "light" -> LightAppColors
        "blue" -> RoyalBlueLightColors
        "teal" -> TealLightColors
        "purple" -> PurpleLightColors
        "amoled" -> AmoledDarkColors
        "crimson" -> CrimsonRedLightColors
        "amber" -> SunsetAmberLightColors
        "pink" -> RosePinkLightColors
        else -> LightAppColors
    }
}

val LocalAppColors = compositionLocalOf { LightAppColors }

@Composable
fun rememberAppColors(): AppThemeColors = LocalAppColors.current
