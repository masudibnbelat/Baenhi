package com.example.baenhi.presentation.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.ui.theme.ThemeAccent
import com.example.baenhi.ui.theme.ThemeAccents
import com.example.baenhi.ui.theme.glossyColors
import com.example.baenhi.ui.theme.isDarkThemeMode
import com.example.baenhi.ui.theme.rememberAppColors

/**
 * Appearance picker: one লাইট/ডার্ক toggle button, and below it the colour
 * buttons. The chosen colour applies on top of both modes (and recolours
 * the launcher icon — see applyLauncherIcon). Colour changes cross-fade
 * smoothly because BaenhiTheme animates every palette token.
 */
@Composable
fun AppearancePicker(
    themeMode: String,
    themeAccent: String,
    isBn: Boolean,
    modifier: Modifier = Modifier,
    onThemeChange: (String) -> Unit,
    onAccentChange: (String) -> Unit
) {
    val colors = rememberAppColors()
    val darkSelected = isDarkThemeMode(themeMode, isSystemInDarkTheme())
    Column(modifier = modifier.fillMaxWidth()) {
        // --- One toggle: light mode / dark mode ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(colors.headerBg)
                .border(1.dp, colors.border, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeOption(
                icon = Icons.Filled.LightMode,
                label = if (isBn) "লাইট মোড" else "Light mode",
                selected = !darkSelected,
                testTag = "theme_mode_light",
                modifier = Modifier.weight(1f),
                onClick = { onThemeChange("light") }
            )
            ModeOption(
                icon = Icons.Filled.DarkMode,
                label = if (isBn) "ডার্ক মোড" else "Dark mode",
                selected = darkSelected,
                testTag = "theme_mode_dark",
                modifier = Modifier.weight(1f),
                onClick = { onThemeChange("dark") }
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isBn) "থিমের রঙ" else "Theme colour",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.padding(start = 4.dp)
        )
        Text(
            text = if (isBn) "রঙ বাছলে লাইট ও ডার্ক — দুই মোডেই সেই রঙ হবে, অ্যাপের আইকনও বদলে যাবে"
            else "The colour applies to both light and dark mode, and recolours the app icon",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 10.dp)
        )

        // --- Colour buttons: glossy swatches, 4 across on phones ---
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = when {
                maxWidth >= 720.dp -> 8
                maxWidth >= 520.dp -> 6
                else -> 4
            }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ThemeAccents.chunked(columns).forEach { rowAccents ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowAccents.forEach { accent ->
                            AccentSwatch(
                                accent = accent,
                                isBn = isBn,
                                selected = accent.id == themeAccent,
                                modifier = Modifier.weight(1f),
                                onClick = { onAccentChange(accent.id) }
                            )
                        }
                        // Keep the last row's swatches the same size.
                        repeat(columns - rowAccents.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeOption(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    // Selected half is a glossy gradient of the current accent colour.
    val background = if (selected) {
        Modifier.background(
            Brush.linearGradient(
                colors = listOf(colors.heroGradientColors[1], colors.heroGradientColors[2])
            )
        )
    } else {
        Modifier.background(Color.Transparent)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .then(background)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.onHeroPrimary else colors.textSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.size(7.dp))
        Text(
            text = label,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.onHeroPrimary else colors.textSecondary
        )
    }
}

@Composable
private fun AccentSwatch(
    accent: ThemeAccent,
    isBn: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.10f else 1f,
        animationSpec = tween(220),
        label = "accentSwatchScale"
    )
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("theme_accent_${accent.id}")
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .then(
                    if (selected) Modifier.border(2.5.dp, accent.seed, CircleShape)
                    else Modifier.border(1.dp, colors.border, CircleShape)
                )
                .padding(if (selected) 3.5.dp else 0.dp)
                .clip(CircleShape)
                .background(
                    // Smooth glossy ball: highlight top-left, deep shade bottom-right.
                    Brush.linearGradient(colors = accent.glossyColors())
                ),
            contentAlignment = Alignment.Center
        ) {
            // White sheen across the top of the ball.
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 5.dp)
                    .size(width = 30.dp, height = 13.dp)
                    .graphicsLayer { rotationZ = -18f }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.38f))
            )
            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, accent.seed),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-1).dp, y = (-1).dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = accent.seed,
                        modifier = Modifier
                            .padding(2.5.dp)
                            .size(13.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = if (isBn) accent.nameBn else accent.nameEn,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.textPrimary else colors.textSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
