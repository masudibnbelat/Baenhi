package com.example.presentation.prayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.prayer.*
import com.example.ui.theme.rememberAppColors
import kotlin.math.cos
import kotlin.math.sin

// =========================================================================
// SHARED VISUAL COMPONENTS (EXACT SAME STRUCTURE AS ISLAMIC PRAYER VIEW)
// =========================================================================

/**
 * Semicircle countdown gauge arc with dynamic celestial icon and live timer.
 * Exact visual structure matching the Islamic prayer arc.
 */
@Composable
fun InterfaithHeroCountdownArc(
    countdown: InterfaithCountdown,
    primaryColor: Color,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(185.dp),
        contentAlignment = Alignment.Center
    ) {
        val progress = countdown.remainingProgress.coerceIn(0f, 1f)

        // Arc geometry constants
        val arcRadiusDp = 112.dp
        val centerXDp = 130.dp
        val centerYDp = 130.dp

        // Celestial real-time Sun/Moon positioning
        val celProgress = countdown.celestialProgress.coerceIn(0f, 1f)
        val angleDeg = 180.0 + 180.0 * celProgress
        val angleRad = Math.toRadians(angleDeg)

        val iconXDp = centerXDp + (arcRadiusDp.value * cos(angleRad)).dp - 17.dp
        val iconYDp = centerYDp + (arcRadiusDp.value * sin(angleRad)).dp - 17.dp

        // Half-Circle Semicircle Arc
        Canvas(
            modifier = Modifier
                .size(260.dp, 160.dp)
                .align(Alignment.TopCenter)
        ) {
            val strokeWidth = 14.dp.toPx()
            val arcRadiusPx = arcRadiusDp.toPx()
            val centerXPx = size.width / 2
            val centerYPx = 130.dp.toPx()

            val arcSize = Size(arcRadiusPx * 2, arcRadiusPx * 2)
            val arcTopLeft = Offset(centerXPx - arcRadiusPx, centerYPx - arcRadiusPx)

            // Track arc: True half circle (180 to 360 deg)
            drawArc(
                color = if (colors.isDark) Color.White.copy(alpha = 0.12f) else primaryColor.copy(alpha = 0.15f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active sweep arc
            drawArc(
                brush = Brush.horizontalGradient(colors = gradientColors),
                startAngle = 180f,
                sweepAngle = 180f * progress,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Sun / Moon / Celestial icon moving dynamically along the arc
        val celestialIcon = when {
            countdown.isDaylight -> {
                if (celProgress in 0.25f..0.75f) "🌞" else "☀️"
            }
            else -> "🌕"
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = iconXDp - 113.dp, y = iconYDp + 2.dp)
                .size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = celestialIcon,
                fontSize = 30.sp
            )
        }

        // Centered Text inside the Half-Circle Arc (Strictly stays inside circle using double-line when needed)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .padding(top = 42.dp)
                .padding(horizontal = 24.dp)
        ) {
            val periodName = countdown.currentPeriodNameBn
            if (periodName.contains("(") && periodName.contains(")")) {
                val part1 = periodName.substringBefore("(").trim()
                val part2 = "(" + periodName.substringAfter("(").trim()
                Text(
                    text = part1,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = part2,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            } else if (periodName.length > 16 && periodName.contains(" ")) {
                val words = periodName.split(" ")
                val mid = (words.size + 1) / 2
                val line1 = words.take(mid).joinToString(" ")
                val line2 = words.drop(mid).joinToString(" ")
                Text(
                    text = line1,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = line2,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            } else {
                Text(
                    text = periodName,
                    fontSize = if (periodName.length > 10) 21.sp else 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Text(
                text = countdown.statusLabelBn,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                maxLines = 1
            )
            // Big live continuous countdown
            Text(
                text = countdown.remainingTimeFormatted,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primaryColor,
                letterSpacing = 1.sp
            )
        }
    }
}

/**
 * Twin highlight cards under the arc (exact counterpart to Sehri End & Iftar cards).
 */
@Composable
fun InterfaithTwinHighlightCards(
    card1Icon: String,
    card1Title: String,
    card1Time: String,
    card1Color: Color,
    card2Icon: String,
    card2Title: String,
    card2Time: String,
    card2Color: Color,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card 1
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, if (colors.isDark) card1Color.copy(alpha = 0.35f) else colors.divider),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(card1Icon, fontSize = 20.sp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = card1Title,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = card1Time,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = card1Color,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Card 2
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, if (colors.isDark) card2Color.copy(alpha = 0.35f) else colors.divider),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(card2Icon, fontSize = 20.sp)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = card2Title,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = card2Time,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = card2Color,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Standardized Single-Card Timetable (exact replica of Islamic 5-Waqt Card).
 * Features individual rows, active highlighting, Bengali natural periods, and circular check indicator.
 */
@Composable
fun InterfaithTimetableCard(
    scheduleItems: List<InterfaithScheduleItem>,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    var expandedItemId by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            scheduleItems.forEachIndexed { index, item ->
                val isCurrent = item.isCurrent
                val isExpanded = expandedItemId == item.id
                val rowBg = if (isCurrent) {
                    primaryColor.copy(alpha = if (colors.isDark) 0.22f else 0.10f)
                } else {
                    Color.Transparent
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable {
                            expandedItemId = if (isExpanded) null else item.id
                        }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Full width - Icon + Title on left, Round Check/Radio indicator on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = item.iconEmoji, fontSize = 20.sp)
                            Text(
                                text = item.titleBn,
                                fontSize = 15.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isCurrent) primaryColor else colors.textPrimary,
                                maxLines = 1
                            )
                        }

                        // Round Check/Radio indicator
                        Surface(
                            shape = CircleShape,
                            color = if (isCurrent) primaryColor else Color.Transparent,
                            border = BorderStroke(1.5.dp, if (isCurrent) primaryColor else colors.divider),
                            modifier = Modifier.size(19.dp)
                        ) {
                            if (isCurrent) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Row 2: Full width - Time Range + Active Status (single clean row, line never breaks!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 30.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "সময়:",
                                fontSize = 12.5.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = item.timeRangeBn,
                                fontSize = 13.5.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) primaryColor else colors.textPrimary,
                                letterSpacing = 0.2.sp,
                                maxLines = 1
                            )
                        }

                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = primaryColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "চলমান",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Expandable Details (Smooth dropdown explanation)
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 30.dp, top = 4.dp, bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.subtitleBn,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryColor
                            )
                            Text(
                                text = item.descriptionBn,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                if (index < scheduleItems.size - 1) {
                    HorizontalDivider(
                        color = colors.divider,
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

// =========================================================================
// 1. HINDU PUJA & WORSHIP TIMETABLE VIEW
// =========================================================================
@Composable
fun HinduPujaTimesView(
    schedule: HinduScheduleResult,
    districtNameBn: String,
    onOpenDistrictDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val saffronColor = Color(0xFFEA580C)
    val saffronGradient = if (colors.isDark) {
        listOf(Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFFBBF24))
    } else {
        listOf(Color(0xFFC2410C), Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFD97706))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Spiritual Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (colors.isDark) Color(0xFF7C2D12).copy(alpha = 0.35f) else Color(0xFFFFF7ED),
            border = BorderStroke(1.2.dp, saffronColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("hindu_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Line 1: Header Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🪔", fontSize = 18.sp)
                    Text(
                        text = "সনাতন ধর্ম ও দৈনিক পূজার লগ্ন",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = saffronColor
                    )
                }

                // Line 2: Tithi & Paksha Badge (on its own line so it never wraps awkwardly!)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = saffronColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "তিথি: ${schedule.tithiNameBn} (${schedule.pakshaBn})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = saffronColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = schedule.currentPujaStatusBn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    softWrap = true
                )

                Text(
                    text = schedule.currentPujaSubtitleBn,
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp,
                    softWrap = true
                )
            }
        }

        // 2. LIVE GAUGE ARC & COUNTDOWN (Exact replica of Islamic arc)
        InterfaithHeroCountdownArc(
            countdown = schedule.countdown,
            primaryColor = saffronColor,
            gradientColors = saffronGradient
        )

        // 3. TWIN HIGHLIGHT CARDS (Like Sehri & Iftar)
        val brahmaItem = schedule.scheduleItems.find { it.id == "brahma_muhurta" }
        val sandhyaItem = schedule.scheduleItems.find { it.id == "sandhya_aarti" }
        InterfaithTwinHighlightCards(
            card1Icon = "🧘‍♂️",
            card1Title = "ব্রাহ্মমুহূর্ত",
            card1Time = brahmaItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "ভোর ০৪:৩০",
            card1Color = if (colors.isDark) Color(0xFFFDBA74) else Color(0xFFC2410C),
            card2Icon = "🔔",
            card2Title = "সন্ধ্যা আরতি",
            card2Time = sandhyaItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সন্ধ্যা ০৫:৪৫",
            card2Color = if (colors.isDark) Color(0xFFFDE047) else Color(0xFFD97706)
        )

        // 4. MAIN PUJA TIMETABLE (Unified single-card like 5-waqt list)
        InterfaithTimetableCard(
            scheduleItems = schedule.scheduleItems,
            primaryColor = saffronColor
        )

        // 5. AUXILIARY CARD (Shubh Muhurat & Ashubh Rahu Kaal)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("⭐", fontSize = 16.sp)
                    Text(
                        text = "নক্ষত্র ও শুভ-অশুভ সময়",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = "নক্ষত্র: ${schedule.nakshatraBn} • শুভ সময়: ${schedule.shubhMuhuratBn}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )

                Text(
                    text = "অশুভ সময় (বর্জনীয়): ${schedule.ashubhTimeBn}",
                    fontSize = 12.sp,
                    color = Color(0xFFEF4444)
                )
            }
        }
    }
}

// =========================================================================
// 2. BUDDHIST TIMETABLE VIEW
// =========================================================================
@Composable
fun BuddhistTimetableView(
    schedule: BuddhistScheduleResult,
    districtNameBn: String,
    onOpenDistrictDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val amberColor = Color(0xFFD97706)
    val amberGradient = if (colors.isDark) {
        listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFFFDE68A))
    } else {
        listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFEAB308))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Spiritual Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (colors.isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB),
            border = BorderStroke(1.2.dp, amberColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("buddhist_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Line 1: Header Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("☸️", fontSize = 18.sp)
                    Text(
                        text = "বৌদ্ধ ধর্ম ও বন্দনার সময়সূচী",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = amberColor
                    )
                }

                // Line 2: Uposatha status badge on its own line
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = amberColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (schedule.isUposathaToday) "আজ উপোসথ ব্রত" else "নিত্য বন্দনা",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = amberColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = schedule.currentChantingSessionBn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    softWrap = true
                )

                Text(
                    text = schedule.uposathaSubtitleBn,
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp,
                    softWrap = true
                )
            }
        }

        // 2. LIVE GAUGE ARC & COUNTDOWN
        InterfaithHeroCountdownArc(
            countdown = schedule.countdown,
            primaryColor = amberColor,
            gradientColors = amberGradient
        )

        // 3. TWIN HIGHLIGHT CARDS
        val morningItem = schedule.scheduleItems.find { it.id == "morning_vandana" }
        val eveningItem = schedule.scheduleItems.find { it.id == "evening_chanting" }
        InterfaithTwinHighlightCards(
            card1Icon = "☸️",
            card1Title = "প্রাতঃ বন্দনা",
            card1Time = morningItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সকাল ০৫:৩০",
            card1Color = if (colors.isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
            card2Icon = "🕯️",
            card2Title = "সায়ং বন্দনা",
            card2Time = eveningItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সন্ধ্যা ০৬:১৫",
            card2Color = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        )

        // 4. MAIN BUDDHIST TIMETABLE
        InterfaithTimetableCard(
            scheduleItems = schedule.scheduleItems,
            primaryColor = amberColor
        )

        // 5. AUXILIARY CARD (Precept advice & thoughts)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🕊️", fontSize = 16.sp)
                    Text(
                        text = "শীল ও আত্মকল্যাণ ভাবনা",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = schedule.preceptAdviceBn,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

// =========================================================================
// 3. CHRISTIAN PRAYER TIMES VIEW
// =========================================================================
@Composable
fun ChristianPrayerTimesView(
    schedule: ChristianScheduleResult,
    districtNameBn: String,
    onOpenDistrictDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val blueColor = Color(0xFF2563EB)
    val blueGradient = if (colors.isDark) {
        listOf(Color(0xFF2563EB), Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFF93C5FD))
    } else {
        listOf(Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF3B82F6), Color(0xFF0284C7))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Spiritual Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (colors.isDark) Color(0xFF1E3A8A).copy(alpha = 0.35f) else Color(0xFFEFF6FF),
            border = BorderStroke(1.2.dp, blueColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("christian_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Line 1: Header Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✝️", fontSize = 18.sp)
                    Text(
                        text = "খ্রিস্টধর্ম ও আরাধনার সময়সূচী",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = blueColor
                    )
                }

                // Line 2: Liturgical Season badge on its own line
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = blueColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = schedule.liturgicalSeasonBn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = blueColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = schedule.currentOfficeTitleBn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    softWrap = true
                )

                Text(
                    text = schedule.sundayMassTimingBn,
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp,
                    softWrap = true
                )
            }
        }

        // 2. LIVE GAUGE ARC & COUNTDOWN
        InterfaithHeroCountdownArc(
            countdown = schedule.countdown,
            primaryColor = blueColor,
            gradientColors = blueGradient
        )

        // 3. TWIN HIGHLIGHT CARDS
        val laudsItem = schedule.scheduleItems.find { it.id == "morning_lauds" }
        val vespersItem = schedule.scheduleItems.find { it.id == "evening_vespers" }
        InterfaithTwinHighlightCards(
            card1Icon = "☀️",
            card1Title = "প্রাতঃকালীন প্রার্থনা",
            card1Time = laudsItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সকাল ০৬:০০",
            card1Color = if (colors.isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8),
            card2Icon = "🕯️",
            card2Title = "সায়াহ্নিক উপাসনা",
            card2Time = vespersItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সন্ধ্যা ০৬:০০",
            card2Color = if (colors.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
        )

        // 4. MAIN CHRISTIAN TIMETABLE
        InterfaithTimetableCard(
            scheduleItems = schedule.scheduleItems,
            primaryColor = blueColor
        )

        // 5. AUXILIARY CARD (Scripture thought)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("📖", fontSize = 16.sp)
                    Text(
                        text = "দৈনিক বাইবেল পাঠ ও চিন্তা",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = schedule.scriptureThoughtBn,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

// =========================================================================
// 4. JEWISH PRAYER TIMES VIEW
// =========================================================================
@Composable
fun JewishPrayerTimesView(
    schedule: JewishScheduleResult,
    districtNameBn: String,
    onOpenDistrictDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val indigoColor = Color(0xFF4F46E5)
    val indigoGradient = if (colors.isDark) {
        listOf(Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFF818CF8), Color(0xFFA5B4FC))
    } else {
        listOf(Color(0xFF3730A3), Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFF4338CA))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Spiritual Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (colors.isDark) Color(0xFF312E81).copy(alpha = 0.35f) else Color(0xFFEEF2FF),
            border = BorderStroke(1.2.dp, indigoColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("jewish_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Line 1: Header Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✡️", fontSize = 18.sp)
                    Text(
                        text = "ইহুদি ধর্ম ও তেফিলা সময়সূচী",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = indigoColor
                    )
                }

                // Line 2: Shabbat / Tefillah badge on its own line
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = indigoColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (schedule.isShabbatToday) "শাব্বাত শালোম" else "নিত্য তেফিলা",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = indigoColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = schedule.currentTefillahBn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    softWrap = true
                )

                Text(
                    text = "মোমবাতি প্রজ্বলন: ${schedule.shabbatCandleLightingBn}",
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp,
                    softWrap = true
                )
            }
        }

        // 2. LIVE GAUGE ARC & COUNTDOWN
        InterfaithHeroCountdownArc(
            countdown = schedule.countdown,
            primaryColor = indigoColor,
            gradientColors = indigoGradient
        )

        // 3. TWIN HIGHLIGHT CARDS
        val shacharitItem = schedule.scheduleItems.find { it.id == "shacharit" }
        val maarivItem = schedule.scheduleItems.find { it.id == "maariv" }
        InterfaithTwinHighlightCards(
            card1Icon = "✡️",
            card1Title = "শাখারিত (সকাল)",
            card1Time = shacharitItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সকাল ০৬:০০",
            card1Color = if (colors.isDark) Color(0xFFA5B4FC) else Color(0xFF3730A3),
            card2Icon = "🕯️",
            card2Title = "মারিভ (রাত)",
            card2Time = maarivItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "সন্ধ্যা ০৬:৩০",
            card2Color = if (colors.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
        )

        // 4. MAIN JEWISH TIMETABLE
        InterfaithTimetableCard(
            scheduleItems = schedule.scheduleItems,
            primaryColor = indigoColor
        )

        // 5. AUXILIARY CARD (Torah reflection)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("📜", fontSize = 16.sp)
                    Text(
                        text = "তোরাহ পাঠ ও আশিস বাক্য",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = schedule.torahPortionBn,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

// =========================================================================
// 5. OTHER / UNIVERSAL SPIRITUAL & MINDFULNESS VIEW
// =========================================================================
@Composable
fun OtherSpiritualView(
    districtNameBn: String,
    liveDateTime: java.time.LocalDateTime,
    onOpenDistrictDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val tealColor = Color(0xFF0D9488)
    val tealGradient = if (colors.isDark) {
        listOf(Color(0xFF0D9488), Color(0xFF14B8A6), Color(0xFF2DD4BF), Color(0xFF5EEAD4))
    } else {
        listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6), Color(0xFF059669))
    }

    val todayDate = liveDateTime.toLocalDate()
    val schedule = remember(districtNameBn, todayDate, liveDateTime.second, liveDateTime.minute, liveDateTime.hour) {
        InterfaithPrayerScheduleCalculator.calculateOtherSchedule(todayDate, districtNameBn, liveDateTime)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Spiritual Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (colors.isDark) Color(0xFF134E4A).copy(alpha = 0.35f) else Color(0xFFF0FDFA),
            border = BorderStroke(1.2.dp, tealColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("other_spiritual_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🕊️", fontSize = 18.sp)
                        Text(
                            text = schedule.titleBn,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tealColor
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tealColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "মননশীলতা ও শান্তি",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tealColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = schedule.subtitleBn,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    softWrap = true
                )
            }
        }

        // 2. LIVE GAUGE ARC & COUNTDOWN
        InterfaithHeroCountdownArc(
            countdown = schedule.countdown,
            primaryColor = tealColor,
            gradientColors = tealGradient
        )

        // 3. TWIN HIGHLIGHT CARDS
        val morningItem = schedule.scheduleItems.find { it.id == "morning_mindfulness" }
        val eveningItem = schedule.scheduleItems.find { it.id == "evening_nature" }
        InterfaithTwinHighlightCards(
            card1Icon = "🧘",
            card1Title = "প্রভাতী ধ্যান",
            card1Time = morningItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "ভোর ০৫:৩০",
            card1Color = if (colors.isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E),
            card2Icon = "🌅",
            card2Title = "সায়াহ্ন প্রশান্তি",
            card2Time = eveningItem?.timeRangeBn?.split("-")?.firstOrNull()?.trim() ?: "বিকাল ০৫:১৫",
            card2Color = if (colors.isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
        )

        // 4. MAIN TIMETABLE
        InterfaithTimetableCard(
            scheduleItems = schedule.scheduleItems,
            primaryColor = tealColor
        )

        // 5. AUXILIARY CARD (Daily peace thought)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardBg,
            border = BorderStroke(1.dp, colors.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🌱", fontSize = 16.sp)
                    Text(
                        text = "আত্মশুদ্ধি ও অন্তরের প্রশান্তি",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = schedule.dailyThoughtBn,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}
