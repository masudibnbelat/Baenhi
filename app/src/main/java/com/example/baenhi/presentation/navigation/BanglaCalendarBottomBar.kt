package com.example.baenhi.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.baenhi.R
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.presentation.common.AppMotion
import com.example.baenhi.presentation.common.pressScale
import com.example.baenhi.ui.theme.rememberAppColors

enum class BottomTabType {
    SETTINGS,   // সেটিংস (Index 0)
    MISC,       // টুলস (Index 1)
    HOME,       // হোম (Index 2 - Center)
    PRAYER,     // নামাজ (Index 3)
    BANGLA      // বাংলা (Index 4)
}

/**
 * Bottom-anchored Material 3 bottom navigation.
 *
 * - The background fills the full width and extends to the very bottom
 *   edge of the screen, including the navigation-bar / gesture area
 *   (the inset padding lives inside the surface, so the icons sit above
 *   the gesture bar while the colour fills behind it). Only the top
 *   corners are rounded.
 * - On tablets / foldables the background still fills the width, but the
 *   tab row itself is width-capped and centred so the tabs do not stretch
 *   absurdly far apart. On short screens (landscape phones) the bar is a
 *   little shorter so it does not eat the content.
 * - The prayer tab icon is always the mosque logo, whatever religion is
 *   selected at the top of the prayer screen — the selector only changes
 *   that screen, never the navbar.
 * - The selected tab gets an animated pill indicator and its icon pops
 *   with a spring — all colours from theme tokens. Real tab semantics
 *   (role + selected + label) for accessibility services, and the user's
 *   haptic-feedback preference is honoured.
 */
@Composable
fun BanglaCalendarBottomBar(
    currentTab: BottomTabType,
    onTabSelected: (BottomTabType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val haptic = LocalHapticFeedback.current
    // Short screens (landscape phones) get a slightly shorter bar.
    val barHeight = if (LocalConfiguration.current.screenHeightDp < 480) 56.dp else 68.dp

    Surface(
        color = colors.bottomBarBg,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Inside the surface: the background fills the gesture /
                // navigation-bar area, the tabs stay above it.
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTabType.entries.forEach { tab ->
                    val isSelected = currentTab == tab
                    val label = when (tab) {
                        BottomTabType.SETTINGS -> if (isBn) "সেটিংস" else "Settings"
                        BottomTabType.MISC -> if (isBn) "টুলস" else "Tools"
                        BottomTabType.HOME -> if (isBn) "হোম" else "Home"
                        // Fixed label: the navbar never follows the
                        // religion selector on the prayer screen.
                        BottomTabType.PRAYER -> if (isBn) "নামাজ" else "Prayer"
                        BottomTabType.BANGLA -> if (isBn) "ক্যালেন্ডার" else "Calendar"
                    }

                    val tint by animateColorAsState(
                        targetValue = if (isSelected) colors.primary else colors.textSecondary,
                        label = "tabTint"
                    )
                    val indicator by animateColorAsState(
                        targetValue = if (isSelected) colors.primaryPillBg else Color.Transparent,
                        label = "tabIndicator"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = AppMotion.bounce(),
                        label = "tabIconScale"
                    )
                    val interaction = remember(tab) { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("nav_item_${tab.name.lowercase()}")
                            .semantics {
                                selected = isSelected
                                contentDescription = label
                            }
                            .clip(RoundedCornerShape(14.dp))
                            // Whole tab area (icon + label) gets the bg,
                            // not just the icon (2026-12-18).
                            .background(indicator)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (!isSelected && userSettings.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onTabSelected(tab)
                            }
                            .pressScale(interaction, pressedScale = 0.94f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                            ) {
                                TabIcon(tab, isSelected, tint)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: BottomTabType, isSelected: Boolean, tint: Color) {
    when (tab) {
        BottomTabType.HOME -> Icon(
            imageVector = if (isSelected) Icons.Filled.Home else Icons.Outlined.Home,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(28.dp)
        )
        BottomTabType.SETTINGS -> Icon(
            imageVector = if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(27.dp)
        )
        BottomTabType.MISC -> Icon(
            imageVector = if (isSelected) Icons.Filled.Build else Icons.Outlined.Build,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
        // Always the mosque logo, regardless of the religion selected
        // on the prayer screen.
        BottomTabType.PRAYER -> Icon(
            painter = painterResource(id = R.drawable.ic_mosque),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(27.dp)
        )
        BottomTabType.BANGLA -> Icon(
            painter = painterResource(id = R.drawable.ic_calendar),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}
