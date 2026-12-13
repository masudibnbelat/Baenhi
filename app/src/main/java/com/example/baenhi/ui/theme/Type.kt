package com.example.baenhi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Full Material 3 type scale in the user's chosen family.
 * (Before v2.5 only five styles were set, so headline/label/bodySmall text
 * silently fell back to the default family and ignored the font setting.)
 * Bengali glyphs need a little extra line height, hence the generous values.
 */
fun getAppTypography(fontChoice: String = "default"): Typography {
    val family = when (fontChoice) {
        "serif" -> FontFamily.Serif
        "sans" -> FontFamily.SansSerif
        "monospace" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        else -> FontFamily.Default
    }

    fun style(weight: FontWeight, size: Int, lineHeight: Int, spacing: Double = 0.0) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = spacing.sp
    )

    return Typography(
        displayLarge = style(FontWeight.Bold, 52, 60),
        displayMedium = style(FontWeight.Bold, 44, 52),
        displaySmall = style(FontWeight.Bold, 36, 44),
        headlineLarge = style(FontWeight.Bold, 32, 40),
        headlineMedium = style(FontWeight.Bold, 28, 36),
        headlineSmall = style(FontWeight.Bold, 24, 32),
        titleLarge = style(FontWeight.Bold, 22, 30),
        titleMedium = style(FontWeight.SemiBold, 16, 24, 0.15),
        titleSmall = style(FontWeight.SemiBold, 14, 20, 0.1),
        bodyLarge = style(FontWeight.Normal, 16, 26, 0.4),
        bodyMedium = style(FontWeight.Normal, 14, 22, 0.25),
        bodySmall = style(FontWeight.Normal, 12, 18, 0.4),
        labelLarge = style(FontWeight.SemiBold, 14, 20, 0.1),
        labelMedium = style(FontWeight.SemiBold, 12, 16, 0.5),
        labelSmall = style(FontWeight.SemiBold, 11, 16, 0.5)
    )
}

val Typography = getAppTypography("default")
