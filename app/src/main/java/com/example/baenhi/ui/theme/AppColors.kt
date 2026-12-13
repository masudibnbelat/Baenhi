package com.example.baenhi.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ==========================================
// Raw palette tokens (single source of truth).
// Never hard-code a color in a screen/component; add a token here instead.
// ==========================================
object Palette {
    // Emerald / teal brand ramp
    val Emerald50 = Color(0xFFD9F2EA)
    val Emerald100 = Color(0xFFD1FAE5)
    val Emerald300 = Color(0xFF6EE7B7)
    val Emerald400 = Color(0xFF76DFCB)
    val Emerald500 = Color(0xFF14B8A6)
    val Emerald600 = Color(0xFF006B60)
    val Emerald700 = Color(0xFF00645B)
    val Emerald900 = Color(0xFF064E3B)

    // Slate neutrals
    val Slate0 = Color(0xFFFFFFFF)
    val Slate50 = Color(0xFFF4F7F6)
    val Slate100 = Color(0xFFF1F5F9)
    val Slate200 = Color(0xFFDCE6E3)
    val Slate400 = Color(0xFF9DB7BD)
    val Slate500 = Color(0xFF51666A)
    val Slate600 = Color(0xFF475569)
    val Slate800 = Color(0xFF1E293B)
    val Slate900 = Color(0xFF132E30)

    // Midnight (dark surfaces)
    val Midnight0 = Color(0xFF0A161B)
    val Midnight100 = Color(0xFF102126)
    val Midnight200 = Color(0xFF13252B)
    val Midnight300 = Color(0xFF183138)
    val Midnight400 = Color(0xFF293F46)

    // Coral / crimson (Fridays, destructive, error)
    val CoralRed = Color(0xFFDC2626)
    val CoralRedContainer = Color(0xFFFEE2E2)
    val CoralRedOnContainer = Color(0xFF7F1D1D)
    val CoralRedDark = Color(0xFFF87171)
    val CoralRedDarkContainer = Color(0xFF421D1D)
    val CoralRedDarkOnContainer = Color(0xFFFF8A80)
    val DeepRed = Color(0xFFD32F2F)

    // Semantic accents
    val SkySea = Color(0xFF0D9488)
    val SunPeach = Color(0xFFFBBF24)
    val WarmGold = Color(0xFFFFDA95)
    val CreamMint = Color(0xFFC3F2E7)
    val MintMist = Color(0xFFD5EEE9)
    val MintMuted = Color(0xFFC3E3DE)
}

@Immutable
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
    val headerGradientColors: List<Color> = listOf(green, green),
    /** White at low alpha for content placed on the gradient hero. */
    val onHeaderPrimary: Color = Color.White,
    val onHeaderSecondary: Color = Palette.MintMuted
)

/** Brand gradient used by hero headers (light theme). */
val BrandGradientLight = listOf(Color(0xFF103D49), Color(0xFF12665F), Color(0xFF087568))

/** Brand gradient used by hero headers (dark theme). */
val BrandGradientDark = listOf(Color(0xFF0C2E38), Color(0xFF0F4E4B), Color(0xFF0A5B52))

// 1. Light Mode - Modern, Clean & Beautiful Emerald & Slate
val LightAppColors = AppThemeColors(
    isDark = false,
    screenBg = Palette.Slate50,          // clean, glare-free modern canvas
    cardBg = Palette.Slate0,             // crisp white cards
    headerBg = Color(0xFFF0FDF4),        // soft pastel mint header
    textPrimary = Palette.Slate900,      // high-contrast deep charcoal
    textSecondary = Palette.Slate500,    // elegant neutral
    border = Palette.Slate200,           // subtle hairline border
    divider = Palette.Slate100,          // gentle separation
    green = Palette.Emerald600,          // vibrant brand emerald
    greenPillBg = Palette.Emerald50,     // gentle pastel pill
    todayPeachBg = Palette.Emerald100,   // highlighted day badge
    bnNumeralColor = Palette.Emerald700, // sharp legible numerals
    fridayColor = Palette.CoralRed,      // matches calendar banner
    overflowDayColor = Palette.Slate400, // muted other-month days
    bottomBarBg = Palette.Slate0,        // pure white bottom bar
    headerGradientColors = BrandGradientLight,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Palette.CreamMint
)

// 2. Dark Mode - Modern Midnight Slate & Luminous Mint
val DarkAppColors = AppThemeColors(
    isDark = true,
    screenBg = Palette.Midnight0,        // Midnight obsidian
    cardBg = Palette.Midnight200,        // Deep slate card with rich contrast
    headerBg = Palette.Midnight300,      // Deep slate header
    textPrimary = Palette.Slate50,       // Off-white primary text
    textSecondary = Palette.Slate400,    // Muted slate gray
    border = Palette.Midnight400,        // Clean dark border
    divider = Color(0xFF1B2636),         // Subtle dark divider
    green = Palette.Emerald400,          // Luminous mint that pops on dark
    greenPillBg = Palette.Emerald900.copy(alpha = 0.5f), // Glowing emerald pill
    todayPeachBg = Color(0xFF0B514F).copy(alpha = 0.6f),// Highlighted day
    bnNumeralColor = Palette.Emerald300, // Bright mint numeral
    fridayColor = Palette.CoralRedDark,  // Soft coral red
    overflowDayColor = Palette.Slate600, // Dark slate
    bottomBarBg = Palette.Midnight100,   // Seamless dark bottom bar
    headerGradientColors = BrandGradientDark,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Palette.MintMist
)

/** Semantic colors that are true for both themes (pills placed on gradients etc.). */
object AccentColors {
    val gold = Palette.WarmGold
    val mint = Palette.CreamMint
    val mintMuted = Palette.MintMuted
    val sea = Palette.SkySea
    val onGradient = Color.White
    val onGradientMuted = Color(0xFFD5EEE9)
    val onGradientFaint = Color(0xFFC3E3DE)
}

fun getAppThemeColors(themeMode: String): AppThemeColors {
    return when (themeMode) {
        "dark", "deep_green", "dark_blue" -> DarkAppColors
        else -> LightAppColors
    }
}

/** Resolves any theme key (family or legacy mode) into concrete tokens. */
fun resolveAppColors(themeMode: String, systemDark: Boolean): AppThemeColors {
    val key = themeMode.substringBefore(':')
    val forcedDark = themeMode.substringAfter(':', "").takeIf { it.isNotEmpty() }
    val dark = when (forcedDark) {
        null, "system" -> systemDark
        "dark" -> true
        else -> false
    }
    return when (key) {
        "system", "" -> if (dark) DarkAppColors else LightAppColors
        "light", "light_green" -> LightAppColors
        "dark", "deep_green", "dark_blue" -> DarkAppColors
        else -> appColorsFor(key, dark)
    }
}

/** Themes whose base surfaces are already dark regardless of the system setting. */
fun isForceDarkTheme(themeMode: String): Boolean =
    themeMode.substringBefore(':') in setOf("dark", "deep_green", "dark_blue", "black")

/** Themes that are always light. */
fun isForceLightTheme(themeMode: String): Boolean =
    themeMode.substringBefore(':') in setOf("light", "light_green", "light_blue", "white") ||
        themeMode.substringAfter(':', "") == "light"

val LocalAppColors = compositionLocalOf { LightAppColors }

@Composable
fun rememberAppColors(): AppThemeColors = LocalAppColors.current
