package com.example.baenhi.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Accent colours ("থিমের রঙ").
 *
 * The accent is independent of light/dark mode: the user picks লাইট/ডার্ক
 * with one toggle and a colour below it, and that colour is applied on top
 * of whichever mode is active. Each accent is just a seed (hue + saturation
 * + a glossy seed colour for the picker swatch and the launcher icon); the
 * full light and dark palettes are derived from the seed in
 * [appColorsForAccent], so adding a colour later is one entry here plus one
 * launcher-icon alias.
 */
data class ThemeAccent(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    /** Seed hue in degrees (0..360). */
    val hue: Float,
    /** Seed saturation (0..1); near 0 for grey/black. */
    val saturation: Float,
    /** Glossy seed colour: picker swatch centre + launcher-icon circle. */
    val seed: Color
)

val ThemeAccents: List<ThemeAccent> = listOf(
    ThemeAccent("red", "লাল", "Red", 2f, 0.70f, Color(0xFFCC2623)),
    ThemeAccent("maroon", "মেরুন", "Maroon", 350f, 0.63f, Color(0xFF7F1D2D)),
    ThemeAccent("pink", "গোলাপি", "Pink", 330f, 0.81f, Color(0xFFEC4899)),
    ThemeAccent("magenta", "ম্যাজেন্টা", "Magenta", 295f, 0.72f, Color(0xFFC026D3)),
    ThemeAccent("purple", "বেগুনি", "Purple", 262f, 0.83f, Color(0xFF7C3AED)),
    ThemeAccent("indigo", "ইন্ডিগো", "Indigo", 243f, 0.75f, Color(0xFF4F46E5)),
    ThemeAccent("blue", "নীল", "Blue", 221f, 0.83f, Color(0xFF2563EB)),
    ThemeAccent("sky", "আকাশি", "Sky", 201f, 0.96f, Color(0xFF0284C7)),
    ThemeAccent("teal", "টিল", "Teal", 175f, 0.84f, Color(0xFF0D9488)),
    ThemeAccent("emerald", "পান্না", "Emerald", 160f, 0.84f, Color(0xFF059669)),
    ThemeAccent("lime", "লাইম", "Lime", 84f, 0.85f, Color(0xFF65A30D)),
    ThemeAccent("gold", "সোনালি", "Gold", 36f, 0.92f, Color(0xFFD97706)),
    ThemeAccent("orange", "কমলা", "Orange", 21f, 0.90f, Color(0xFFEA580C)),
    ThemeAccent("coffee", "কফি", "Coffee", 26f, 0.83f, Color(0xFF92400E)),
    ThemeAccent("slate", "স্লেট", "Slate", 215f, 0.25f, Color(0xFF475569)),
    ThemeAccent("black", "কালো", "Black", 240f, 0.06f, Color(0xFF27272A))
)

fun themeAccentById(id: String?): ThemeAccent =
    ThemeAccents.firstOrNull { it.id == id } ?: ThemeAccents.first()

/**
 * Accent encoded in an old stored theme value. Very old versions stored
 * `"violet:dark"`-style values; current ones store mode and accent
 * separately, and `"light"`/`"dark"`/`"system"` mean the default red.
 */
fun accentIdFromThemeMode(themeMode: String): String {
    val key = themeMode.substringBefore(':')
    return ThemeAccents.firstOrNull { it.id == key }?.id ?: "red"
}

/** Glossy swatch gradient for the picker: highlight -> seed -> deep shade. */
fun ThemeAccent.glossyColors(): List<Color> = listOf(
    Color.hsl(hue, saturation.coerceAtMost(0.95f), 0.78f),
    seed,
    Color.hsl(hue, saturation, 0.26f)
)

/**
 * Full palette for [accent] in light or dark mode, derived from the seed.
 *
 * Light mode: pale tinted canvas, white-ish cards, saturated accent.
 * Dark mode: backgrounds stay dark, tinted with the accent hue, and the
 * accent itself is brightened so text/icons on it stay readable.
 * Friday keeps its semantic red in both modes (calendar convention).
 */
fun appColorsForAccent(accent: ThemeAccent, dark: Boolean): AppThemeColors {
    if (accent.id == "red") return if (dark) DarkRedAppColors else LightRedAppColors
    val h = accent.hue
    val s = accent.saturation
    // Yellow/lime/gold hues need a darker primary for white text on buttons.
    val lightPrimaryL = when (accent.id) {
        "lime", "gold" -> 0.36f
        "sky", "teal", "emerald", "orange", "pink" -> 0.42f
        else -> 0.46f
    }
    return if (!dark) {
        val primary = Color.hsl(h, s, lightPrimaryL)
        AppThemeColors(
            isDark = false,
            screenBg = Color.hsl(h, s * 0.55f, 0.97f),
            cardBg = Color.hsl(h, s * 0.35f, 0.995f),
            headerBg = Color.hsl(h, s * 0.60f, 0.94f),
            textPrimary = Color.hsl(h, (s * 0.35f).coerceAtMost(0.30f), 0.10f),
            textSecondary = Color.hsl(h, (s * 0.30f).coerceAtMost(0.28f), 0.34f),
            border = Color.hsl(h, s * 0.55f, 0.80f),
            divider = Color.hsl(h, s * 0.50f, 0.90f),
            primary = primary,
            primaryPillBg = Color.hsl(h, s * 0.70f, 0.93f),
            todayBg = Color.hsl(h, s * 0.75f, 0.89f),
            numeralColor = Color.hsl(h, s, 0.36f),
            fridayColor = Palette.Red600,
            overflowDayColor = Color.hsl(h, s * 0.35f, 0.64f),
            bottomBarBg = Color.hsl(h, s * 0.35f, 0.995f),
            headerGradientColors = listOf(
                Color.hsl(h, s, 0.34f),
                primary,
                Color.hsl(h, s, 0.60f)
            ),
            onHeaderPrimary = Color.White,
            onHeaderSecondary = Color.hsl(h, s * 0.70f, 0.90f),
            heroGradientColors = listOf(
                Color.hsl(h, s, 0.30f),
                Color.hsl(h, s, lightPrimaryL),
                Color.hsl(h, s, 0.56f),
                Color.hsl(h, s * 0.90f, 0.68f)
            ),
            onHeroPrimary = Color.White,
            onHeroSecondary = Color.hsl(h, s * 0.70f, 0.92f),
            onPrimary = Color.White,
            accentPale = Color.hsl(h, s * 0.70f, 0.90f),
            accentDeep = Color.hsl(h, s, 0.30f)
        )
    } else {
        val primary = Color.hsl(h, (s * 0.95f).coerceAtLeast(0.12f), 0.68f)
        AppThemeColors(
            isDark = true,
            screenBg = Color.hsl(h, s * 0.38f, 0.07f),
            cardBg = Color.hsl(h, s * 0.32f, 0.11f),
            headerBg = Color.hsl(h, s * 0.30f, 0.14f),
            textPrimary = Color.hsl(h, s * 0.25f, 0.96f),
            textSecondary = Color.hsl(h, s * 0.22f, 0.82f),
            border = Color.hsl(h, s * 0.30f, 0.28f),
            divider = Color.hsl(h, s * 0.28f, 0.16f),
            primary = primary,
            primaryPillBg = Color.hsl(h, s * 0.55f, 0.20f),
            todayBg = Color.hsl(h, s * 0.55f, 0.24f),
            numeralColor = Color.hsl(h, (s * 0.90f).coerceAtLeast(0.12f), 0.76f),
            fridayColor = Palette.Red400,
            overflowDayColor = Color.hsl(h, s * 0.20f, 0.62f),
            bottomBarBg = Color.hsl(h, s * 0.35f, 0.09f),
            headerGradientColors = listOf(
                Color.hsl(h, s * 0.70f, 0.20f),
                Color.hsl(h, s * 0.80f, 0.34f),
                Color.hsl(h, s * 0.85f, 0.48f)
            ),
            onHeaderPrimary = Color.White,
            onHeaderSecondary = Color.hsl(h, s * 0.60f, 0.86f),
            heroGradientColors = listOf(
                Color.hsl(h, s * 0.65f, 0.13f),
                Color.hsl(h, s * 0.75f, 0.22f),
                Color.hsl(h, s * 0.82f, 0.34f),
                Color.hsl(h, s * 0.88f, 0.46f)
            ),
            onHeroPrimary = Color.White,
            onHeroSecondary = Color.hsl(h, s * 0.60f, 0.88f),
            // Bright dark-mode primary needs dark text on filled buttons.
            onPrimary = Color.hsl(h, s * 0.60f, 0.10f),
            accentPale = Color.hsl(h, s * 0.55f, 0.24f),
            accentDeep = Color.hsl(h, s * 0.80f, 0.30f)
        )
    }
}
