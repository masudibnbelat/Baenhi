package com.example.baenhi.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.baenhi.ui.theme.AppThemeColors
import com.example.baenhi.ui.theme.DarkRedAppColors
import com.example.baenhi.ui.theme.LightRedAppColors
import com.example.baenhi.ui.theme.isDarkThemeMode
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.Palette

/**
 * Appearance picker: Baenhi has exactly two looks — light red in light mode
 * and dark red in dark mode. Each option is a small live preview of its
 * palette, so what you tap is what the whole app becomes.
 */
@Composable
fun AppearancePicker(
    themeMode: String,
    isBn: Boolean,
    modifier: Modifier = Modifier,
    onThemeChange: (String) -> Unit
) {
    val darkSelected = isDarkThemeMode(themeMode, isSystemInDarkTheme())
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppearanceOption(
            palette = LightRedAppColors,
            icon = Icons.Filled.LightMode,
            label = if (isBn) "হালকা লাল" else "Light red",
            subLabel = if (isBn) "লাইট মোড" else "Light mode",
            selected = !darkSelected,
            testTag = "theme_mode_light",
            modifier = Modifier.weight(1f),
            onClick = { onThemeChange("light") }
        )
        AppearanceOption(
            palette = DarkRedAppColors,
            icon = Icons.Filled.DarkMode,
            label = if (isBn) "গাঢ় লাল" else "Dark red",
            subLabel = if (isBn) "ডার্ক মোড" else "Dark mode",
            selected = darkSelected,
            testTag = "theme_mode_dark",
            modifier = Modifier.weight(1f),
            onClick = { onThemeChange("dark") }
        )
    }
}

@Composable
private fun AppearanceOption(
    palette: AppThemeColors,
    icon: ImageVector,
    label: String,
    subLabel: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.border
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mini preview built from that mode's real palette tokens.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.screenBg)
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.horizontalGradient(palette.headerGradientColors))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                        )
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.textPrimary.copy(alpha = 0.75f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(72.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.primaryPillBg)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.primary else colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                if (selected) {
                    Surface(shape = CircleShape, color = colors.primary) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Palette.OnPrimary,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
