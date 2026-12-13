package com.example.baenhi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

private fun onColorFor(background: Color): Color =
    if (background.luminance() > 0.55f) Color(0xFF0B1F1A) else Color.White

/**
 * Derives the FULL Material 3 color scheme from the resolved app palette, so
 * every M3 widget (menus, text fields, switches, snackbars, ripples, …)
 * follows the chosen theme family instead of falling back to baseline purple
 * for the roles that were previously left unset.
 */
private fun materialSchemeFrom(c: AppThemeColors) = if (c.isDark) darkColorScheme(
    primary = c.green,
    onPrimary = onColorFor(c.green),
    primaryContainer = c.greenPillBg,
    onPrimaryContainer = c.textPrimary,
    inversePrimary = c.green,
    secondary = c.bnNumeralColor,
    onSecondary = onColorFor(c.bnNumeralColor),
    secondaryContainer = c.todayPeachBg,
    onSecondaryContainer = c.textPrimary,
    tertiary = c.fridayColor,
    onTertiary = onColorFor(c.fridayColor),
    tertiaryContainer = c.fridayColor.copy(alpha = 0.22f),
    onTertiaryContainer = c.textPrimary,
    background = c.screenBg,
    onBackground = c.textPrimary,
    surface = c.cardBg,
    onSurface = c.textPrimary,
    surfaceVariant = c.headerBg,
    onSurfaceVariant = c.textSecondary,
    surfaceTint = c.green,
    inverseSurface = c.textPrimary,
    inverseOnSurface = c.screenBg,
    error = c.fridayColor,
    onError = onColorFor(c.fridayColor),
    errorContainer = c.fridayColor.copy(alpha = 0.22f),
    onErrorContainer = c.textPrimary,
    outline = c.border,
    outlineVariant = c.divider,
    scrim = Color.Black,
    surfaceBright = c.headerBg,
    surfaceDim = c.screenBg,
    surfaceContainerLowest = c.screenBg,
    surfaceContainerLow = c.cardBg,
    surfaceContainer = c.cardBg,
    surfaceContainerHigh = c.headerBg,
    surfaceContainerHighest = c.headerBg
) else lightColorScheme(
    primary = c.green,
    onPrimary = onColorFor(c.green),
    primaryContainer = c.greenPillBg,
    onPrimaryContainer = c.textPrimary,
    inversePrimary = c.green,
    secondary = c.bnNumeralColor,
    onSecondary = onColorFor(c.bnNumeralColor),
    secondaryContainer = c.todayPeachBg,
    onSecondaryContainer = c.textPrimary,
    tertiary = c.fridayColor,
    onTertiary = onColorFor(c.fridayColor),
    tertiaryContainer = c.fridayColor.copy(alpha = 0.14f),
    onTertiaryContainer = c.textPrimary,
    background = c.screenBg,
    onBackground = c.textPrimary,
    surface = c.cardBg,
    onSurface = c.textPrimary,
    surfaceVariant = c.headerBg,
    onSurfaceVariant = c.textSecondary,
    surfaceTint = c.green,
    inverseSurface = c.textPrimary,
    inverseOnSurface = c.screenBg,
    error = c.fridayColor,
    onError = onColorFor(c.fridayColor),
    errorContainer = c.fridayColor.copy(alpha = 0.12f),
    onErrorContainer = c.textPrimary,
    outline = c.border,
    outlineVariant = c.divider,
    scrim = Color.Black,
    surfaceBright = c.cardBg,
    surfaceDim = c.screenBg,
    surfaceContainerLowest = c.cardBg,
    surfaceContainerLow = c.cardBg,
    surfaceContainer = c.headerBg,
    surfaceContainerHigh = c.headerBg,
    surfaceContainerHighest = c.headerBg
)

/** Material 3 shape scale matching [AppShape]. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Smoothly cross-fades every palette token when the theme changes. */
@Composable
private fun animatedAppColors(target: AppThemeColors): AppThemeColors {
    @Composable
    fun anim(color: Color): Color {
        val value by animateColorAsState(color, tween(420), label = "themeColor")
        return value
    }
    val gradient = target.headerGradientColors.map { anim(it) }
    return target.copy(
        screenBg = anim(target.screenBg),
        cardBg = anim(target.cardBg),
        headerBg = anim(target.headerBg),
        textPrimary = anim(target.textPrimary),
        textSecondary = anim(target.textSecondary),
        border = anim(target.border),
        divider = anim(target.divider),
        green = anim(target.green),
        greenPillBg = anim(target.greenPillBg),
        todayPeachBg = anim(target.todayPeachBg),
        bnNumeralColor = anim(target.bnNumeralColor),
        fridayColor = anim(target.fridayColor),
        overflowDayColor = anim(target.overflowDayColor),
        bottomBarBg = anim(target.bottomBarBg),
        headerGradientColors = gradient,
        onHeaderPrimary = anim(target.onHeaderPrimary),
        onHeaderSecondary = anim(target.onHeaderSecondary)
    )
}

@Composable
fun BaenhiTheme(
    themeMode: String = "system",
    fontChoice: String = "default",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val resolved = resolveAppColors(themeMode, isSystemDark)
    // Single source of truth: the resolved palette decides dark/light.
    // (The old hand-rolled check treated "green:system" as light even when the
    // system was dark, so status-bar icons vanished on the default theme.)
    val isDark = resolved.isDark
    val appColors = animatedAppColors(resolved)

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> materialSchemeFrom(appColors)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = getAppTypography(fontChoice),
            shapes = AppShapes,
            content = content
        )
    }
}
