package com.example.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Named color themes available in Settings.
 *
 * A theme key encodes both the accent family and the light/dark preference:
 *  - `"system"`  follow the device, default emerald accent
 *  - `"green"`   emerald accent, follows light/dark mode
 *  - `"violet"`  violet accent
 *  - `"black"`   pure-black (AMOLED) surfaces
 *  - `"white"`   very bright, high-contrast white surfaces
 *  - `"red"`     crimson accent
 *  - `"blue"`    ocean blue accent
 *  - `"amber"`   warm amber accent
 *  - `"light"` / `"dark"` legacy keys (emerald, forced mode)
 */
enum class ThemeFamily(val key: String) {
    GREEN("green"),
    VIOLET("violet"),
    BLACK("black"),
    WHITE("white"),
    RED("red"),
    BLUE("blue"),
    AMBER("amber");

    companion object {
        fun fromKey(key: String): ThemeFamily? = entries.firstOrNull { it.key == key }
    }
}

/** Accent + surface tokens for one theme family in one brightness. */
data class PaletteSpec(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val screenBg: Color,
    val cardBg: Color,
    val headerBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val divider: Color,
    val pillBg: Color,
    val todayBg: Color,
    val numeral: Color,
    val bottomBarBg: Color,
    val gradient: List<Color>
)

/** Builds the full [AppThemeColors] for a theme key + resolved dark flag. */
fun appColorsFor(key: String, isDark: Boolean): AppThemeColors {
    val family = ThemeFamily.fromKey(key) ?: ThemeFamily.GREEN
    return when (family) {
        ThemeFamily.GREEN -> if (isDark) DarkAppColors else LightAppColors
        ThemeFamily.BLACK -> amoledAppColors()
        ThemeFamily.WHITE -> whiteAppColors(isDark)
        ThemeFamily.VIOLET -> violetAppColors(isDark)
        ThemeFamily.RED -> redAppColors(isDark)
        ThemeFamily.BLUE -> blueAppColors(isDark)
        ThemeFamily.AMBER -> amberAppColors(isDark)
    }
}

/** Midnight black: true black surfaces for OLED screens, mint-teal accent for contrast. */
fun amoledAppColors(): AppThemeColors {
    val black = Color(0xFF000000)
    val surface = Color(0xFF0A0A0A)
    val accent = Color(0xFF4ADE80)
    return AppThemeColors(
        isDark = true,
        screenBg = black,
        cardBg = surface,
        headerBg = Color(0xFF111111),
        textPrimary = Color(0xFFF5F5F5),
        textSecondary = Color(0xFFA1A1AA),
        border = Color(0xFF262626),
        divider = Color(0xFF171717),
        green = accent,
        greenPillBg = Color(0xFF14532D).copy(alpha = 0.55f),
        todayPeachBg = Color(0xFF134E4A).copy(alpha = 0.6f),
        bnNumeralColor = Color(0xFF86EFAC),
        fridayColor = Color(0xFFF87171),
        overflowDayColor = Color(0xFF52525B),
        bottomBarBg = black,
        headerGradientColors = listOf(Color(0xFF0B0B0B), Color(0xFF101D18), Color(0xFF0E2A22)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFBBF7D0)
    )
}

/** Crisp white: bright neutral surfaces with a cool emerald accent. */
fun whiteAppColors(isDark: Boolean): AppThemeColors {
    if (isDark) return LightAppColors // white theme is intentionally light-only
    return AppThemeColors(
        isDark = false,
        screenBg = Color(0xFFFFFFFF),
        cardBg = Color(0xFFF9FAFB),
        headerBg = Color(0xFFF0FDF4),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF64748B),
        border = Color(0xFFE2E8F0),
        divider = Color(0xFFF1F5F9),
        green = Color(0xFF059669),
        greenPillBg = Color(0xFFDCFCE7),
        todayPeachBg = Color(0xFFD1FAE5),
        bnNumeralColor = Color(0xFF047857),
        fridayColor = Color(0xFFDC2626),
        overflowDayColor = Color(0xFF94A3B8),
        bottomBarBg = Color(0xFFFFFFFF),
        headerGradientColors = listOf(Color(0xFF065F46), Color(0xFF0F766E), Color(0xFF0D9488)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFD1FAE5)
    )
}

/** Violet: soft lavender light surfaces / deep indigo dark surfaces. */
fun violetAppColors(isDark: Boolean): AppThemeColors = if (isDark) {
    AppThemeColors(
        isDark = true,
        screenBg = Color(0xFF120E1F),
        cardBg = Color(0xFF1D1730),
        headerBg = Color(0xFF241B3D),
        textPrimary = Color(0xFFF5F3FF),
        textSecondary = Color(0xFFB9AEDB),
        border = Color(0xFF34294F),
        divider = Color(0xFF241C39),
        green = Color(0xFFC4B5FD),
        greenPillBg = Color(0xFF4C1D95).copy(alpha = 0.5f),
        todayPeachBg = Color(0xFF5B21B6).copy(alpha = 0.45f),
        bnNumeralColor = Color(0xFFDDD6FE),
        fridayColor = Color(0xFFF87171),
        overflowDayColor = Color(0xFF6B6191),
        bottomBarBg = Color(0xFF1A1428),
        headerGradientColors = listOf(Color(0xFF2E1065), Color(0xFF4C1D95), Color(0xFF6D28D9)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFE9D5FF)
    )
} else {
    AppThemeColors(
        isDark = false,
        screenBg = Color(0xFFF8F5FF),
        cardBg = Color(0xFFFFFFFF),
        headerBg = Color(0xFFF1EBFF),
        textPrimary = Color(0xFF241C3B),
        textSecondary = Color(0xFF6B5D8F),
        border = Color(0xFFE7DEFB),
        divider = Color(0xFFF3EEFE),
        green = Color(0xFF7C3AED),
        greenPillBg = Color(0xFFEDE4FF),
        todayPeachBg = Color(0xFFE5D8FF),
        bnNumeralColor = Color(0xFF6D28D9),
        fridayColor = Color(0xFFDC2626),
        overflowDayColor = Color(0xFFB4A7D6),
        bottomBarBg = Color(0xFFFFFFFF),
        headerGradientColors = listOf(Color(0xFF4C1D95), Color(0xFF6D28D9), Color(0xFF8B5CF6)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFEDE9FE)
    )
}

/** Crimson red: warm rose surfaces with a strong red accent. */
fun redAppColors(isDark: Boolean): AppThemeColors = if (isDark) {
    AppThemeColors(
        isDark = true,
        screenBg = Color(0xFF170B0D),
        cardBg = Color(0xFF241012),
        headerBg = Color(0xFF2E1418),
        textPrimary = Color(0xFFFFF5F5),
        textSecondary = Color(0xFFD9A8AC),
        border = Color(0xFF43202A),
        divider = Color(0xFF301519),
        green = Color(0xFFFCA5A5),
        greenPillBg = Color(0xFF7F1D1D).copy(alpha = 0.55f),
        todayPeachBg = Color(0xFF991B1B).copy(alpha = 0.45f),
        bnNumeralColor = Color(0xFFFECACA),
        fridayColor = Color(0xFFFCA5A5),
        overflowDayColor = Color(0xFF8A5A62),
        bottomBarBg = Color(0xFF1E0D10),
        headerGradientColors = listOf(Color(0xFF7F1D1D), Color(0xFF991B1B), Color(0xFFB91C1C)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFFECACA)
    )
} else {
    AppThemeColors(
        isDark = false,
        screenBg = Color(0xFFFFF7F7),
        cardBg = Color(0xFFFFFFFF),
        headerBg = Color(0xFFFFECEC),
        textPrimary = Color(0xFF3B1214),
        textSecondary = Color(0xFF8A5A60),
        border = Color(0xFFF6DADA),
        divider = Color(0xFFFCEBEB),
        green = Color(0xFFDC2626),
        greenPillBg = Color(0xFFFEE2E2),
        todayPeachBg = Color(0xFFFFE4E4),
        bnNumeralColor = Color(0xFFB91C1C),
        fridayColor = Color(0xFF991B1B),
        overflowDayColor = Color(0xFFD8ADA8),
        bottomBarBg = Color(0xFFFFFFFF),
        headerGradientColors = listOf(Color(0xFF7F1D1D), Color(0xFF991B1B), Color(0xFFDC2626)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFFEE2E2)
    )
}

/** Ocean blue: indigo-blue accents with cool slate surfaces. */
fun blueAppColors(isDark: Boolean): AppThemeColors = if (isDark) {
    AppThemeColors(
        isDark = true,
        screenBg = Color(0xFF0A1220),
        cardBg = Color(0xFF121D30),
        headerBg = Color(0xFF16243B),
        textPrimary = Color(0xFFF0F6FF),
        textSecondary = Color(0xFF9DB4D4),
        border = Color(0xFF22334E),
        divider = Color(0xFF16243A),
        green = Color(0xFF93C5FD),
        greenPillBg = Color(0xFF1E3A8A).copy(alpha = 0.5f),
        todayPeachBg = Color(0xFF1D4ED8).copy(alpha = 0.45f),
        bnNumeralColor = Color(0xFFBFDBFE),
        fridayColor = Color(0xFFF87171),
        overflowDayColor = Color(0xFF5A7397),
        bottomBarBg = Color(0xFF0D1728),
        headerGradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF2563EB)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFDBEAFE)
    )
} else {
    AppThemeColors(
        isDark = false,
        screenBg = Color(0xFFF5F8FE),
        cardBg = Color(0xFFFFFFFF),
        headerBg = Color(0xFFEBF2FF),
        textPrimary = Color(0xFF14243E),
        textSecondary = Color(0xFF5A7291),
        border = Color(0xFFDCE7F8),
        divider = Color(0xFFEDF3FC),
        green = Color(0xFF1D4ED8),
        greenPillBg = Color(0xFFE0ECFF),
        todayPeachBg = Color(0xFFDBEAFE),
        bnNumeralColor = Color(0xFF1E40AF),
        fridayColor = Color(0xFFDC2626),
        overflowDayColor = Color(0xFFA8BCD8),
        bottomBarBg = Color(0xFFFFFFFF),
        headerGradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF3B82F6)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFDBEAFE)
    )
}

/** Warm amber: golden accent with cream/brown surfaces. */
fun amberAppColors(isDark: Boolean): AppThemeColors = if (isDark) {
    AppThemeColors(
        isDark = true,
        screenBg = Color(0xFF171208),
        cardBg = Color(0xFF231A0C),
        headerBg = Color(0xFF2C2110),
        textPrimary = Color(0xFFFFF8EC),
        textSecondary = Color(0xFFD8C39C),
        border = Color(0xFF41321A),
        divider = Color(0xFF2D2311),
        green = Color(0xFFFCD34D),
        greenPillBg = Color(0xFF78350F).copy(alpha = 0.55f),
        todayPeachBg = Color(0xFF92400E).copy(alpha = 0.45f),
        bnNumeralColor = Color(0xFFFDE68A),
        fridayColor = Color(0xFFF87171),
        overflowDayColor = Color(0xFF8A744E),
        bottomBarBg = Color(0xFF1D1609),
        headerGradientColors = listOf(Color(0xFF78350F), Color(0xFF92400E), Color(0xFFB45309)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFFEF3C7)
    )
} else {
    AppThemeColors(
        isDark = false,
        screenBg = Color(0xFFFFFBF2),
        cardBg = Color(0xFFFFFFFF),
        headerBg = Color(0xFFFFF6E0),
        textPrimary = Color(0xFF3B2E14),
        textSecondary = Color(0xFF8A744E),
        border = Color(0xFFF2E5C9),
        divider = Color(0xFFFAF2E0),
        green = Color(0xFFB45309),
        greenPillBg = Color(0xFFFEF0C7),
        todayPeachBg = Color(0xFFFDE8B7),
        bnNumeralColor = Color(0xFF92400E),
        fridayColor = Color(0xFFDC2626),
        overflowDayColor = Color(0xFFC9B48D),
        bottomBarBg = Color(0xFFFFFFFF),
        headerGradientColors = listOf(Color(0xFF78350F), Color(0xFF92400E), Color(0xFFB45309)),
        onHeaderPrimary = Color.White,
        onHeaderSecondary = Color(0xFFFEF3C7)
    )
}
