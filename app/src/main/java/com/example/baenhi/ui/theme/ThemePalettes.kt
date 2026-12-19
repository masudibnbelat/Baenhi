package com.example.baenhi.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The default (red) accent's two palettes. Other accents derive theirs
 * from their seed in ThemeAccents.kt.
 *
 * Light mode is **light red**: pale red-tinted surfaces, white cards and the
 * logo red as a thin accent. Dark mode sits on a neutral **#181819**
 * background with dark-red accents kept thin (lines, pills, slim gradients)
 * instead of tinting every surface.
 */

/** Light mode — light red. */
val LightRedAppColors = AppThemeColors(
    isDark = false,
    screenBg = Palette.Neutral50,       // pale red-tinted canvas
    cardBg = Palette.Neutral0,           // white cards
    headerBg = Color(0xFFFFF1F1),        // soft light-red header
    textPrimary = Palette.Neutral900,    // warm near-black
    textSecondary = Palette.Neutral600,  // stronger contrast
    border = Color(0xFFE3B8BC),          // visible thin red hairline
    divider = Color(0xFFF0D7D9),
    primary = Palette.Red600,            // logo red
    primaryPillBg = Color(0xFFFFF0F1),
    todayBg = Color(0xFFFFE3E5),
    numeralColor = Palette.Red700,
    fridayColor = Palette.Red600,
    overflowDayColor = Color(0xFFB98A8E),
    bottomBarBg = Palette.Neutral0,
    headerGradientColors = BrandGradientLight,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Palette.PaleRedLight,
    // Hero: deep red at the top lightening to soft red at the wave.
    heroGradientColors = listOf(Palette.Red700, Palette.Red500, Palette.Red400, Palette.Red300),
    onHeroPrimary = Palette.OnPrimary,
    onHeroSecondary = Palette.PaleRedLight,
    onPrimary = Palette.OnPrimary,
    accentPale = Palette.PaleRedLight,
    accentDeep = Palette.Red700
)

/** Dark mode — #181819 background, thin dark-red accents. */
val DarkRedAppColors = AppThemeColors(
    isDark = true,
    screenBg = Palette.DarkSurface0,     // #181819
    cardBg = Palette.DarkSurface200,     // #202021 card
    headerBg = Palette.DarkSurface300,   // #262627
    textPrimary = Color(0xFFF5F5F5),
    textSecondary = Color(0xFFD2D2D5),
    border = Color(0xFF4A4A4D),
    divider = Palette.DarkSurface300,
    primary = Palette.Red400,            // thin red accent, legible on #181819
    primaryPillBg = Color(0xFF40262A),
    todayBg = Color(0xFF4A2A2E),
    numeralColor = Palette.Red300,
    fridayColor = Palette.Red400,
    overflowDayColor = Color(0xFF9A9A9D),
    bottomBarBg = Palette.DarkSurface100,
    headerGradientColors = BrandGradientDark,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Color(0xFFF3C2C4),
    // Hero: near-black red at the top lightening to muted red at the wave.
    heroGradientColors = listOf(
        Palette.Red900,
        Palette.HeroRedDarkTop,
        Palette.GradientDarkMid,
        Palette.GradientDarkEnd
    ),
    onHeroPrimary = Palette.OnPrimary,
    onHeroSecondary = Palette.PaleRedMuted,
    onPrimary = Palette.OnPrimary,
    accentPale = Color(0xFF40262A),
    accentDeep = Palette.Red300
)
