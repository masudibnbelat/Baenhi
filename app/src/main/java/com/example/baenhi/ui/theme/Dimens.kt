package com.example.baenhi.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit

/**
 * Single source of truth for spacing, corner radius, elevation and responsive sizing.
 *
 * Instead of scattering `16.dp` / `18.dp` / `24.dp` literals through the UI, every screen and
 * component pulls values from [AppDimens]. Screen paddings additionally adapt to the device
 * (small phone, regular phone, tablet via [rememberResponsiveDimens]).
 */
data class AppDimens(
    /** Horizontal screen gutter; responds to viewport width. */
    val screenGutter: Dp,
    /** Vertical rhythm used between major sections. */
    val sectionGap: Dp,
    /** Gap between cards / grid items. */
    val cardGap: Dp,
    /** Padding inside a standard card. */
    val cardPadding: Dp,
    /** Padding for compact cards (home grid). */
    val cardPaddingCompact: Dp,
    /** Minimum touch target (Material accessibility). */
    val touchTarget: Dp,
    /** Body content cap so text stays readable on tablets. */
    val contentMaxWidth: Dp,
    /** Home stat row icon size. */
    val iconLarge: Dp,
    val iconMedium: Dp,
    val iconSmall: Dp,
    /** Hero artwork size relative to viewport. */
    val heroArtwork: Dp
)

/**
 * Responsive size buckets following Material 3 window size classes:
 * compact (<600dp) = phone, medium (600–840dp) = small tablet / foldable, expanded (>840dp) = tablet.
 */
enum class WindowWidthSizeClass { COMPACT, MEDIUM, EXPANDED }

val PhoneDimens = AppDimens(
    screenGutter = 16.dp,
    sectionGap = 18.dp,
    cardGap = 12.dp,
    cardPadding = 16.dp,
    cardPaddingCompact = 14.dp,
    touchTarget = 48.dp,
    contentMaxWidth = 640.dp,
    iconLarge = 24.dp,
    iconMedium = 20.dp,
    iconSmall = 16.dp,
    heroArtwork = 134.dp
)

@Composable
@ReadOnlyComposable
fun currentWindowWidthSizeClass(): WindowWidthSizeClass {
    val width = LocalConfiguration.current.screenWidthDp
    return when {
        width < 600 -> WindowWidthSizeClass.COMPACT
        width < 840 -> WindowWidthSizeClass.MEDIUM
        else -> WindowWidthSizeClass.EXPANDED
    }
}

/**
 * Percent-of-screen sizing helpers.
 *
 * Sizes, margins and paddings across the app are expressed as a percentage
 * of the device's width/height (clamped to sane dp ranges), so the layout
 * scales smoothly on small phones, large phones, foldables and tablets
 * instead of being tuned for one screen.
 */
@Composable
@ReadOnlyComposable
fun percentWidth(fraction: Float): Dp =
    (LocalConfiguration.current.screenWidthDp * fraction).dp

@Composable
@ReadOnlyComposable
fun percentHeight(fraction: Float): Dp =
    (LocalConfiguration.current.screenHeightDp * fraction).dp

/**
 * Design tokens derived from the viewport size in percent:
 * gutter 4.5% of width, card padding 4.5%, card gap 3%, section gap 5%,
 * each clamped so text never gets cramped on tiny screens or lost on tablets.
 */
@Composable
fun rememberAppDimens(): AppDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp.toFloat()
    fun pct(fraction: Float, min: Float, max: Float): Dp =
        (width * fraction).coerceIn(min, max).dp
    return PhoneDimens.copy(
        screenGutter = pct(0.045f, 14f, 32f),
        sectionGap = pct(0.05f, 16f, 26f),
        cardGap = pct(0.03f, 10f, 16f),
        cardPadding = pct(0.045f, 14f, 24f),
        cardPaddingCompact = pct(0.04f, 12f, 18f),
        contentMaxWidth = when (currentWindowWidthSizeClass()) {
            WindowWidthSizeClass.COMPACT -> 640.dp
            WindowWidthSizeClass.MEDIUM -> pct(0.92f, 600f, 720f)
            WindowWidthSizeClass.EXPANDED -> pct(0.86f, 720f, 960f)
        },
        iconLarge = pct(0.065f, 22f, 26f),
        heroArtwork = pct(0.36f, 120f, 196f)
    )
}

/** Corner tokens shared by cards, pills, sheets and dialogs. */
object AppShape {
    val card = RoundedCornerShape(16.dp)
    val cardLarge = RoundedCornerShape(18.dp)
    val dialog = RoundedCornerShape(18.dp)
    val pill = RoundedCornerShape(50)
    val medium = RoundedCornerShape(14.dp)
    val small = RoundedCornerShape(10.dp)
}

/** Typography sizes used by bespoke composables (keeps fontSize literals in one place). */
object AppTextSize {
    val screenTitle: TextUnit = 26.sp
    val heroTitle: TextUnit = 30.sp
    val cardHeader: TextUnit = 12.sp
    val cardTitle: TextUnit = 16.sp
    val cardBody: TextUnit = 13.sp
    val caption: TextUnit = 12.sp
}
