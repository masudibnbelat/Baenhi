package com.example.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.datastore.LocalUserSettings
import com.example.domain.calendar.BanglaCalendarEngine
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.ui.theme.rememberAppColors
import java.time.LocalDate

enum class BottomTabType {
    SETTINGS,   // সেটিংস (Index 0)
    MISC,       // টুলস (Index 1)
    HOME,       // হোম (Index 2 - Center)
    PRAYER,     // নামাজ (Index 3)
    BANGLA      // বাংলা (Index 4)
}

/**
 * Ultra-modern, premium floating capsule navigation bar with fluid spring physics,
 * sliding active pill, dynamic glow, and tactile haptic feedback.
 */
@Composable
fun BanglaCalendarBottomBar(
    currentTab: BottomTabType,
    onTabSelected: (BottomTabType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val haptic = LocalHapticFeedback.current

    val today = remember { LocalDate.now() }
    val banglaDayStr = remember(today) {
        val bDay = BanglaCalendarEngine.fromLocalDate(today).day
        if (isBn) bDay.toString().toBnDigits() else bDay.toString()
    }

    val tabs = remember {
        listOf(
            BottomTabType.SETTINGS,
            BottomTabType.MISC,
            BottomTabType.HOME,
            BottomTabType.PRAYER,
            BottomTabType.BANGLA
        )
    }

    val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("bottom_nav_bar"),
        contentAlignment = Alignment.Center
    ) {
        // Floating Docked Capsule Surface - theme-aware (dark mode & light mode)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = if (isDark) Color(0xFF151E2B) else Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isDark) Color(0xFF263345) else Color(0xFFE2E8F0)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val totalWidth = maxWidth
                val tabWidth = totalWidth / tabs.size

                // Sliding indicator position animation
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = 380f
                    ),
                    label = "IndicatorOffset"
                )

                // Background sliding active aura / pill (solid green active design)
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.green)
                    )
                }

                // Nav Items Row
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = currentTab == tab
                        val label = when (tab) {
                            BottomTabType.SETTINGS -> if (isBn) "সেটিংস" else "Settings"
                            BottomTabType.MISC -> if (isBn) "টুলস" else "Tools"
                            BottomTabType.HOME -> if (isBn) "হোম" else "Home"
                            BottomTabType.PRAYER -> when (userSettings.selectedReligion.lowercase()) {
                                "hinduism" -> if (isBn) "পূজা" else "Puja"
                                "buddhism" -> if (isBn) "উপাসনা" else "Worship"
                                "christianity" -> if (isBn) "প্রার্থনা" else "Prayer"
                                "judaism" -> if (isBn) "প্রার্থনা" else "Prayer"
                                else -> if (isBn) "নামাজ" else "Prayer"
                            }
                            BottomTabType.BANGLA -> if (isBn) "বাংলা" else "Bangla"
                        }

                        ModernNavItem(
                            tab = tab,
                            label = label,
                            isSelected = isSelected,
                            banglaDayStr = banglaDayStr,
                            activeColor = Color.White,
                            inactiveColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTabSelected(tab)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modern animated navigation item with spring scale and clean icon.
 */
@Composable
private fun ModernNavItem(
    tab: BottomTabType,
    label: String,
    isSelected: Boolean,
    banglaDayStr: String,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val userSettings = LocalUserSettings.current

    // Spring bouncy scale when selected
    val scaleAnim by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = 380f
        ),
        label = "ItemScale"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "LabelColor"
    )

    Box(
        modifier = modifier
            .testTag("nav_item_${tab.name.lowercase()}")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ) {
            // Icon container with spring physics - single icon, no extra bg or borders
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scaleAnim
                        scaleY = scaleAnim
                    },
                contentAlignment = Alignment.Center
            ) {
                when (tab) {
                    BottomTabType.HOME -> {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = label,
                            tint = if (isSelected) activeColor else inactiveColor,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    BottomTabType.SETTINGS -> {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = label,
                            tint = if (isSelected) activeColor else inactiveColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    BottomTabType.MISC -> {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.Build else Icons.Outlined.Build,
                            contentDescription = label,
                            tint = if (isSelected) activeColor else inactiveColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    BottomTabType.PRAYER -> {
                        when (userSettings.selectedReligion.lowercase()) {
                            "hinduism" -> Text("🕉️", fontSize = 19.sp)
                            "buddhism" -> Text("☸️", fontSize = 19.sp)
                            "christianity" -> Text("✝️", fontSize = 19.sp)
                            "judaism" -> Text("✡️", fontSize = 19.sp)
                            else -> {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_mosque),
                                    contentDescription = label,
                                    tint = if (isSelected) activeColor else inactiveColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    BottomTabType.BANGLA -> {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = label,
                            tint = if (isSelected) activeColor else inactiveColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Label text with animated weight and color
            Text(
                text = label,
                fontSize = if (isSelected) 11.5.sp else 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1
            )
        }
    }
}
