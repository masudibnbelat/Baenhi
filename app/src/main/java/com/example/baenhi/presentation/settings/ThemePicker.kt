package com.example.baenhi.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.ThemeFamily
import com.example.baenhi.ui.theme.rememberAppColors

/** One selectable theme option: label plus a small color swatch. */
data class ThemeOption(
    val key: String,
    val labelBn: String,
    val labelEn: String,
    val swatch: List<Color>
)

/** All theme families offered in Settings, in display order. */
val themeOptions = listOf(
    ThemeOption("red", "লাল", "Red", listOf(Color(0xFFE60012), Color(0xFF111114))),
    ThemeOption("green", "সবুজ", "Green", listOf(Color(0xFF006B60), Color(0xFF14B8A6))),
    ThemeOption("violet", "ভায়োলেট", "Violet", listOf(Color(0xFF6D28D9), Color(0xFFC4B5FD))),
    ThemeOption("black", "কালো", "Black", listOf(Color(0xFF000000), Color(0xFF4ADE80))),
    ThemeOption("white", "সাদা", "White", listOf(Color(0xFFFFFFFF), Color(0xFF059669))),
    ThemeOption("blue", "নীল", "Blue", listOf(Color(0xFF1D4ED8), Color(0xFFBFDBFE))),
    ThemeOption("amber", "অ্যাম্বার", "Amber", listOf(Color(0xFFB45309), Color(0xFFFDE68A)))
)

/**
 * The single theme picker used by Settings.
 *
 * Row 1: color family swatches (green / violet / black / white / red / blue / amber).
 * Row 2: light / dark / system preference for the selected family, stored as `"family:mode"`.
 */
@Composable
fun ThemePicker(
    themeMode: String,
    isBn: Boolean,
    modifier: Modifier = Modifier,
    onThemeChange: (String) -> Unit
) {
    val colors = rememberAppColors()
    val family = themeMode.substringBefore(':').let { if (ThemeFamily.fromKey(it) == null) "red" else it }
    val mode = themeMode.substringAfter(':', "").ifEmpty { "light" }.let { if (it == "system") "light" else it }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            themeOptions.forEach { option ->
                val selected = family == option.key
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) colors.green else colors.border),
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("theme_swatch_${option.key}")
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(option.swatch)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (option.key == "white") Color(0xFF059669) else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = if (isBn) option.labelBn else option.labelEn,
                        style = AppTextStyles.caption(),
                        color = if (selected) colors.green else colors.textSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (colors.isDark) colors.cardBg else colors.divider)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Only Light / Dark — the "System" option was removed on request.
            listOf("light", "dark").forEach { option ->
                val selected = mode == option
                val label = when (option) {
                    "light" -> if (isBn) "হালকা" else "Light"
                    else -> if (isBn) "গাঢ়" else "Dark"
                }
                Surface(
                    onClick = { onThemeChange("$family:$option") },
                    modifier = Modifier.weight(1f).testTag("theme_mode_$option"),
                    shape = AppShape.pill,
                    color = if (selected) colors.green else Color.Transparent
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.onHeaderPrimary else colors.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
