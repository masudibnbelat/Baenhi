package com.example.baenhi.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ==========================================
// Raw palette tokens (single source of truth).
// The default accent is red (light red in light mode, dark red in
// dark mode); other accent colours are derived from their seeds in
// ThemeAccents.kt. Never hard-code a color in a screen/component;
// use AppThemeColors tokens instead so the chosen colour applies.
// ==========================================
object Palette {
    // Red ramp (Red600 is the logo red)
    val Red50 = Color(0xFFFFECEE)
    val Red100 = Color(0xFFFFD9DB)
    val Red300 = Color(0xFFF0767A)
    val Red400 = Color(0xFFE5484D)
    val Red500 = Color(0xFFD92B3A)
    val Red600 = Color(0xFFCC2623)
    val Red700 = Color(0xFFA31616)
    val Red800 = Color(0xFF8F1410)
    val Red900 = Color(0xFF4A0D10)

    // Warm neutrals (light surfaces / text)
    val Neutral0 = Color(0xFFFFFFFF)
    val Neutral50 = Color(0xFFFFF8F8)
    val Neutral100 = Color(0xFFF7ECEC)
    val Neutral200 = Color(0xFFEAD3D5)
    val Neutral400 = Color(0xFFA68A8E)
    val Neutral500 = Color(0xFF7A5C60)
    val Neutral600 = Color(0xFF5C4448)
    val Neutral800 = Color(0xFF2A1518)
    val Neutral900 = Color(0xFF1F1113)

    // Neutral dark surfaces (dark mode background is #181819; red stays a
    // thin accent on top of it instead of tinting every surface)
    val DarkSurface0 = Color(0xFF181819)
    val DarkSurface100 = Color(0xFF1C1C1D)
    val DarkSurface200 = Color(0xFF202021)
    val DarkSurface300 = Color(0xFF262627)
    val DarkSurface400 = Color(0xFF333334)

    // Error / Friday / destructive (still red family)
    val ErrorRed = Color(0xFFCC2623)
    val ErrorContainer = Color(0xFFFFE0E3)
    val ErrorOnContainer = Color(0xFF7A0C14)
    val ErrorDark = Color(0xFFFF7A82)
    val ErrorDarkContainer = Color(0xFF421014)
    val ErrorDarkOnContainer = Color(0xFFFFB3B8)

    // Accents: deeper red for text on light, lighter red for highlights,
    // pale reds for content placed on red gradients.
    val RedAccent = Color(0xFFC40010)
    val LightRedAccent = Color(0xFFE5484D)
    val PaleRed = Color(0xFFFFD9DB)
    val PaleRedLight = Color(0xFFFFE5E7)
    val PaleRedMist = Color(0xFFFFD9DB)
    val PaleRedMuted = Color(0xFFFFC9CD)

    // Semantic tokens used across screens (never hard-code these in UI code)
    val OnPrimary = Color(0xFFFFFFFF)
    val LogoTileBg = Color(0xFFFFF1F1)
    val DarkRedTint = Color(0xFF2A0D10)
    val DarkRedTintMid = Color(0xFF2D1416)
    val DarkRedTintStrong = Color(0xFF331417)
    val DeepRedButton = Color(0xFF6E0B0B)
    val RedTextDeep = Color(0xFF991B1B)
    val RedTextPale = Color(0xFFFECACA)
    val RedTextPale2 = Color(0xFFFEE2E2)
    val RedHighlight = Color(0xFFFF5964)
    val RedHighlightSoft = Color(0xFFFF8A91)
    val NeutralTrackDark = Color(0xFF333333)
    val DarkChip = Color(0xFF2C2C2C)
    val DarkCardAlt = Color(0xFF1E1E1E)
    val LightChip = Color(0xFFF3D9DB)
    val GradientLightStart = Color(0xFF9E1B30)
    val GradientDarkStart = Color(0xFF5E1F24)
    val GradientDarkMid = Color(0xFF8F2A30)
    val GradientDarkEnd = Color(0xFFC2434A)
    // Upcoming-holiday green (thin, dark) — the one non-red accent, by request
    val GreenDark = Color(0xFF14663A)
    val GreenBright = Color(0xFF2FA866)
    val GreenTintLight = Color(0xFFE1F2E7)
    val GreenTintDark = Color(0xFF12291C)
    // Home hero: light but dense red background
    val HeroRedDarkTop = Color(0xFF4A1E22)
    val HeroRedDarkBottom = Color(0xFF331619)
    val HeroRedLightTop = Color(0xFFFFE3E5)
    val HeroRedLightBottom = Color(0xFFFFC9CD)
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
    /** Brand red accent (light red in light mode, brighter red in dark mode). */
    val primary: Color,
    val primaryPillBg: Color,
    val todayBg: Color,
    val numeralColor: Color,
    val fridayColor: Color,
    val overflowDayColor: Color,
    val bottomBarBg: Color,
    val headerGradientColors: List<Color> = listOf(primary, primary),
    /** White at low alpha for content placed on the gradient hero. */
    val onHeaderPrimary: Color = Palette.OnPrimary,
    val onHeaderSecondary: Color = Palette.PaleRedMuted,
    /**
     * Home hero background: deep at the top, lightening towards the wavy
     * bottom edge. Every theme family defines its own list here (from its
     * palette tokens) so screens never hard-code hero colours; adding a
     * new family later only means supplying these three values.
     */
    val heroGradientColors: List<Color> = headerGradientColors,
    /** Primary text/icons placed on [heroGradientColors]. */
    val onHeroPrimary: Color = onHeaderPrimary,
    /** Secondary text placed on [heroGradientColors]. */
    val onHeroSecondary: Color = onHeaderSecondary,
    /** Text/icons placed on a filled [primary] surface (buttons, chips). */
    val onPrimary: Color = Palette.OnPrimary,
    /** Pale accent tint for chips/pills on card surfaces. */
    val accentPale: Color = primaryPillBg,
    /** Deep accent shade for text/accents needing extra contrast. */
    val accentDeep: Color = primary
)

/** Thin light-red gradient (light mode): soft reds, used as a slim accent. */
val BrandGradientLight = listOf(Palette.GradientLightStart, Palette.Red400, Palette.Red300)

/** Thin dark-red gradient (dark mode): muted reds on the #181819 background. */
val BrandGradientDark = listOf(Palette.GradientDarkStart, Palette.GradientDarkMid, Palette.GradientDarkEnd)

/** Semantic colors that are true for both modes (pills placed on gradients etc.). */
object AccentColors {
    val paleRed = Palette.PaleRed
    val paleRedLight = Palette.PaleRedLight
    val paleRedMuted = Palette.PaleRedMuted
    val redAccent = Palette.RedAccent
    val onGradient = Palette.OnPrimary
    val onGradientMuted = Palette.PaleRedLight
    val onGradientFaint = Palette.PaleRed
}

/**
 * Whether a stored theme value means dark mode.
 *
 * Current values are just `"light"` / `"dark"` (plus `"system"` until the
 * user picks one in Settings). Values saved by older versions that had many
 * colour families (`"violet:dark"`, `"black"`, `"white"`, …) still resolve
 * by their light/dark part only, so an update never flips the user's mode.
 */
fun isDarkThemeMode(themeMode: String, systemDark: Boolean): Boolean {
    val key = themeMode.substringBefore(':')
    val mode = themeMode.substringAfter(':', "")
    return when {
        mode == "dark" -> true
        mode == "light" -> false
        mode == "system" -> systemDark
        key == "dark" || key == "black" -> true
        key == "light" || key == "white" -> false
        else -> systemDark
    }
}

/**
 * The one theme resolution: [themeMode] decides light/dark, [themeAccent]
 * decides the colour applied on top of that mode. Old stored values that
 * encoded the colour in the mode string ("violet:dark") still resolve.
 */
fun resolveAppColors(
    themeMode: String,
    systemDark: Boolean,
    themeAccent: String? = null
): AppThemeColors {
    val accentId = if (themeAccent != null && ThemeAccents.any { it.id == themeAccent }) themeAccent
        else accentIdFromThemeMode(themeMode)
    return appColorsForAccent(
        themeAccentById(accentId),
        isDarkThemeMode(themeMode, systemDark)
    )
}

val LocalAppColors = compositionLocalOf { LightRedAppColors }

@Composable
fun rememberAppColors(): AppThemeColors = LocalAppColors.current
