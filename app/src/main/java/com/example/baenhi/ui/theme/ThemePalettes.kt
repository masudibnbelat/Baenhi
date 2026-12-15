package com.example.baenhi.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Baenhi's only two palettes.
 *
 * Light mode is **light red**: pale red-tinted surfaces, white cards and the
 * logo red as a thin accent. Dark mode sits on a neutral **#181819**
 * background with dark-red accents kept thin (lines, pills, slim gradients)
 * instead of tinting every surface. No other colour families exist.
 */

/** Light mode — light red. */
val LightRedAppColors = AppThemeColors(
    isDark = false,
    screenBg = Palette.Neutral50,       // pale red-tinted canvas
    cardBg = Palette.Neutral0,           // white cards
    headerBg = Color(0xFFFFF1F1),        // soft light-red header
    textPrimary = Palette.Neutral900,    // warm near-black
    textSecondary = Palette.Neutral500,  // muted warm grey
    border = Color(0xFFF6E3E4),          // pale red hairline
    divider = Color(0xFFFAEEEE),
    primary = Palette.Red600,            // logo red
    primaryPillBg = Color(0xFFFFF0F1),
    todayBg = Color(0xFFFFE3E5),
    numeralColor = Palette.Red700,
    fridayColor = Palette.Red600,
    overflowDayColor = Color(0xFFD8B7BA),
    bottomBarBg = Palette.Neutral0,
    headerGradientColors = BrandGradientLight,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Palette.PaleRedLight
)

/** Dark mode — #181819 background, thin dark-red accents. */
val DarkRedAppColors = AppThemeColors(
    isDark = true,
    screenBg = Palette.DarkSurface0,     // #181819
    cardBg = Palette.DarkSurface200,     // #202021 card
    headerBg = Palette.DarkSurface300,   // #262627
    textPrimary = Color(0xFFF5F5F5),
    textSecondary = Color(0xFFA8A8AA),
    border = Color(0xFF2E2E2F),
    divider = Palette.DarkSurface300,
    primary = Palette.Red400,            // thin red accent, legible on #181819
    primaryPillBg = Color(0xFF332022),
    todayBg = Color(0xFF3D2326),
    numeralColor = Palette.Red300,
    fridayColor = Palette.Red400,
    overflowDayColor = Color(0xFF6B6B6D),
    bottomBarBg = Palette.DarkSurface100,
    headerGradientColors = BrandGradientDark,
    onHeaderPrimary = Color.White,
    onHeaderSecondary = Color(0xFFF3C2C4)
)
