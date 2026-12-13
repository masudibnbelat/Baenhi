package com.example.baenhi.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Named text styles for custom (non-Material) text usages.
 *
 * Screens should prefer `MaterialTheme.typography.*`. When a bespoke composable needs its own
 * size/weight combination it takes it from here instead of hard-coding `fontSize = 13.sp`.
 */
object AppTextStyles {
    @Composable
    fun screenTitle() = TextStyle(
        fontSize = AppTextSize.screenTitle,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp
    )

    @Composable
    fun sectionLabel() = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 24.sp
    )

    @Composable
    fun cardHeader() = TextStyle(
        fontSize = AppTextSize.cardHeader,
        fontWeight = FontWeight.Bold,
        lineHeight = 16.sp
    )

    @Composable
    fun cardTitle() = TextStyle(
        fontSize = AppTextSize.cardTitle,
        fontWeight = FontWeight.Bold,
        lineHeight = 21.sp
    )

    @Composable
    fun cardBody() = TextStyle(
        fontSize = AppTextSize.cardBody,
        lineHeight = 19.sp
    )

    @Composable
    fun caption() = TextStyle(
        fontSize = AppTextSize.caption,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp
    )

    @Composable
    fun heroTitle() = TextStyle(
        fontSize = AppTextSize.heroTitle,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp
    )
}
