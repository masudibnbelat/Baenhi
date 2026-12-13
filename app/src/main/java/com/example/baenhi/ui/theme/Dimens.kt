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

/** Returns the design tokens scaled for the current viewport. */
@Composable
fun rememberAppDimens(): AppDimens {
    return when (currentWindowWidthSizeClass()) {
        WindowWidthSizeClass.COMPACT -> PhoneDimens
        WindowWidthSizeClass.MEDIUM -> PhoneDimens.copy(
            screenGutter = 24.dp,
            sectionGap = 22.dp,
            cardGap = 14.dp,
            cardPadding = 20.dp,
            contentMaxWidth = 720.dp,
            heroArtwork = 168.dp
        )
        WindowWidthSizeClass.EXPANDED -> PhoneDimens.copy(
            screenGutter = 32.dp,
            sectionGap = 26.dp,
            cardGap = 16.dp,
            cardPadding = 24.dp,
            cardPaddingCompact = 18.dp,
            contentMaxWidth = 960.dp,
            iconLarge = 26.dp,
            heroArtwork = 196.dp
        )
    }
}

/** Corner tokens shared by cards, pills, sheets and dialogs. */
object AppShape {
    val card = RoundedCornerShape(24.dp)
    val cardLarge = RoundedCornerShape(28.dp)
    val dialog = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(50)
    val medium = RoundedCornerShape(16.dp)
    val small = RoundedCornerShape(12.dp)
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
