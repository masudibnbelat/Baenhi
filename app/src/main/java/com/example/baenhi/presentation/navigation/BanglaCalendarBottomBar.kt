package com.example.baenhi.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * Floating Material 3 bottom navigation (v2.5 redesign).
 *
 * - A rounded pill that floats above the content with a soft shadow,
 *   capped in width and centred on tablets.
 * - The selected tab gets an animated pill indicator; its icon pops with a
 *   spring and the label turns bold — all colours from theme tokens.
 * - Real tab semantics (role + selected) for accessibility services.
 * - Honors the user's haptic-feedback preference.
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = colors.bottomBarBg,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 6.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(0.5.dp, colors.divider),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .testTag("bottom_nav_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTabType.entries.forEach { tab ->
                    val isSelected = currentTab == tab
                    val label = when (tab) {
                        BottomTabType.SETTINGS -> if (isBn) "সেটিংস" else "Settings"
                        BottomTabType.MISC -> if (isBn) "টুলস" else "Tools"
                        BottomTabType.HOME -> if (isBn) "হোম" else "Home"
                        BottomTabType.PRAYER -> when (userSettings.selectedReligion.lowercase()) {
                            "hinduism" -> if (isBn) "পূজা" else "Puja"
                            "buddhism" -> if (isBn) "উপাসনা" else "Worship"
                            "christianity", "judaism" -> if (isBn) "প্রার্থনা" else "Prayer"
                            else -> if (isBn) "নামাজ" else "Prayer"
                        }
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
                            .semantics { selected = isSelected }
                            .clip(RoundedCornerShape(14.dp))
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
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = indicator,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                                .height(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                                ) {
                                    TabIcon(tab, isSelected, tint, userSettings.selectedReligion)
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: BottomTabType, isSelected: Boolean, tint: Color, religion: String) {
    when (tab) {
        BottomTabType.HOME -> Icon(
            imageVector = if (isSelected) Icons.Filled.Home else Icons.Outlined.Home,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        BottomTabType.SETTINGS -> Icon(
            imageVector = if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        BottomTabType.MISC -> Icon(
            imageVector = if (isSelected) Icons.Filled.Build else Icons.Outlined.Build,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        BottomTabType.PRAYER -> when (religion.lowercase()) {
            "hinduism" -> Text("🕉️", fontSize = 17.sp)
            "buddhism" -> Text("☸️", fontSize = 17.sp)
            "christianity" -> Text("✝️", fontSize = 17.sp)
            "judaism" -> Text("✡️", fontSize = 17.sp)
            else -> Icon(
                painter = painterResource(id = R.drawable.ic_mosque),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
        BottomTabType.BANGLA -> Icon(
            painter = painterResource(id = R.drawable.ic_calendar),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
