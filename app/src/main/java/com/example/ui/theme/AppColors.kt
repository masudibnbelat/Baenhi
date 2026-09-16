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

// 1. Light Mode - Modern, Clean & Beautiful Emerald & Slate
val LightAppColors = AppThemeColors(
    isDark = false,
    screenBg = Color(0xFFF8FAFC),        // Slate 50: clean, glare-free modern canvas
    cardBg = Color(0xFFFFFFFF),          // Pure crisp white cards
    headerBg = Color(0xFFF0FDF4),        // Soft pastel mint header
    textPrimary = Color(0xFF0F172A),     // Slate 900: high-contrast deep charcoal
    textSecondary = Color(0xFF64748B),   // Slate 500: elegant neutral
    border = Color(0xFFE2E8F0),          // Slate 200: subtle hairline border
    divider = Color(0xFFF1F5F9),         // Slate 100: gentle separation
    green = Color(0xFF059669),           // Modern Emerald 600: vibrant, natural, simple
    greenPillBg = Color(0xFFECFDF5),     // Emerald 50: gentle pastel pill
    todayPeachBg = Color(0xFFD1FAE5),    // Emerald 100: highlighted day badge
    bnNumeralColor = Color(0xFF047857),  // Emerald 700: sharp legible numerals
    fridayColor = Color(0xFFDC2626),     // Crimson Red 600: matches calendar top banner
    overflowDayColor = Color(0xFF94A3B8),// Slate 400: muted other-month days
    bottomBarBg = Color(0xFFFFFFFF),     // Pure white bottom bar
    headerGradientColors = listOf(Color(0xFF059669), Color(0xFF047857), Color(0xFF065F46))
)

// 2. Dark Mode - Modern Midnight Slate & Luminous Mint
val DarkAppColors = AppThemeColors(
    isDark = true,
    screenBg = Color(0xFF0B111A),        // Midnight obsidian AMOLED
    cardBg = Color(0xFF141C28),          // Deep slate card with rich contrast
    headerBg = Color(0xFF182232),        // Deep slate header
    textPrimary = Color(0xFFF8FAFC),     // Off-white primary text
    textSecondary = Color(0xFF94A3B8),   // Muted slate gray
    border = Color(0xFF222F3E),          // Clean dark border
    divider = Color(0xFF1B2636),         // Subtle dark divider
    green = Color(0xFF34D399),           // Luminous Mint 400: clear, beautiful & pops on dark
    greenPillBg = Color(0xFF064E3B).copy(alpha = 0.5f), // Glowing emerald pill
    todayPeachBg = Color(0xFF065F46).copy(alpha = 0.6f),// Highlighted day
    bnNumeralColor = Color(0xFF6EE7B7),  // Bright mint numeral
    fridayColor = Color(0xFFF87171),     // Soft coral red
    overflowDayColor = Color(0xFF475569),// Dark slate 600
    bottomBarBg = Color(0xFF0E1622),     // Seamless dark bottom bar
    headerGradientColors = listOf(Color(0xFF064E3B), Color(0xFF065F46), Color(0xFF047857))
)

fun getAppThemeColors(themeMode: String): AppThemeColors {
    return when (themeMode) {
        "dark", "deep_green", "dark_blue" -> DarkAppColors
        else -> LightAppColors
    }
}

val LocalAppColors = compositionLocalOf { LightAppColors }

@Composable
fun rememberAppColors(): AppThemeColors = LocalAppColors.current
