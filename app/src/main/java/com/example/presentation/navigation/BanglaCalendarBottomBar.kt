package com.example.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Home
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.calendar.BanglaCalendarEngine
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.ui.theme.rememberAppColors
import java.time.LocalDate

enum class BottomTabType {
    HOME,       // এক নজরে
    BANGLA,     // বাংলা
    PRAYER,     // নামাজের সময়সূচি (Prayer Times)
    MISC,       // বিবিধ
    SETTINGS    // বৈশিষ্ট্যাবলী
}

@Composable
fun BanglaCalendarBottomBar(
    currentTab: BottomTabType,
    onTabSelected: (BottomTabType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val today = remember { LocalDate.now() }
    val banglaDayStr = remember(today) {
        BanglaCalendarEngine.fromLocalDate(today).day.toString().toBnDigits()
    }
    val gregorianDayStr = remember(today) {
        "%02d".format(today.dayOfMonth)
    }

    Surface(
        color = colors.bottomBarBg,
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top subtle hairline border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(colors.divider)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. এক নজরে (Home)
                BottomNavItemCell(
                    label = "এক নজরে",
                    isSelected = currentTab == BottomTabType.HOME,
                    onClick = { onTabSelected(BottomTabType.HOME) },
                    testTag = "nav_item_home",
                    activeColor = colors.green,
                    inactiveColor = colors.textSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = { isSelected ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "এক নজরে",
                                tint = if (isSelected) colors.green else colors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )

                // 2. বাংলা (Unified Bangla Calendar)
                BottomNavItemCell(
                    label = "বাংলা",
                    isSelected = currentTab == BottomTabType.BANGLA,
                    onClick = { onTabSelected(BottomTabType.BANGLA) },
                    testTag = "nav_item_bangla",
                    activeColor = colors.green,
                    inactiveColor = colors.textSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = { isSelected ->
                        CalendarDateIcon(
                            number = banglaDayStr,
                            isSelected = isSelected,
                            isBangla = true,
                            activeColor = colors.green,
                            pillBg = colors.greenPillBg,
                            inactiveColor = colors.textSecondary
                        )
                    }
                )

                // 3. নামাজের সময় (Live Prayer Times)
                BottomNavItemCell(
                    label = "নামাজ",
                    isSelected = currentTab == BottomTabType.PRAYER,
                    onClick = { onTabSelected(BottomTabType.PRAYER) },
                    testTag = "nav_item_prayer",
                    activeColor = colors.green,
                    inactiveColor = colors.textSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = { isSelected ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Text(
                                text = "🕌",
                                fontSize = if (isSelected) 19.sp else 17.sp
                            )
                        }
                    }
                )

                // 4. বিবিধ
                BottomNavItemCell(
                    label = "বিবিধ",
                    isSelected = currentTab == BottomTabType.MISC,
                    onClick = { onTabSelected(BottomTabType.MISC) },
                    testTag = "nav_item_misc",
                    activeColor = colors.green,
                    inactiveColor = colors.textSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = { isSelected ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = "বিবিধ",
                                tint = if (isSelected) colors.green else colors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )

                // 5. সেটিংস (Settings)
                BottomNavItemCell(
                    label = "সেটিংস",
                    isSelected = currentTab == BottomTabType.SETTINGS,
                    onClick = { onTabSelected(BottomTabType.SETTINGS) },
                    testTag = "nav_item_settings",
                    activeColor = colors.green,
                    inactiveColor = colors.textSecondary,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    icon = { isSelected ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "সেটিংস",
                                tint = if (isSelected) colors.green else colors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItemCell(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    activeColor: Color,
    inactiveColor: Color,
    icon: @Composable (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = rememberAppColors()

    // Full smooth animated background for active navigation tab
    val animatedBgColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (colors.isDark) Color(0xFF2E7D32).copy(alpha = 0.32f)
            else Color(0xFF2E7D32).copy(alpha = 0.16f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 200),
        label = "nav_active_bg"
    )

    // Jelly bounce spring scale animation when selected
    val jellyScale by animateFloatAsState(
        targetValue = if (isSelected) 1.14f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "jelly_scale"
    )

    Box(
        modifier = modifier
            .testTag(testTag)
            .padding(horizontal = 3.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(animatedBgColor)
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            // Icon with bouncy jelly scale effect
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = jellyScale
                    scaleY = jellyScale
                },
                contentAlignment = Alignment.Center
            ) {
                icon(isSelected)
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Label
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) activeColor else inactiveColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalendarDateIcon(
    number: String,
    isSelected: Boolean,
    isBangla: Boolean,
    activeColor: Color,
    pillBg: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(26.dp)
    ) {
        if (isSelected) {
            // Solid green calendar badge with white text
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(25.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(activeColor)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color.White.copy(alpha = 0.55f))
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = number,
                        fontSize = if (isBangla) 11.sp else 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 12.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            // Outlined gray calendar badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(25.dp)
                    .border(1.5.dp, inactiveColor, RoundedCornerShape(5.dp))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(inactiveColor, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = number,
                        fontSize = if (isBangla) 10.5.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = inactiveColor,
                        lineHeight = 12.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
