package com.example.baenhi.presentation.prayer

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.prayer.InterfaithPrayerScheduleCalculator
import com.example.baenhi.domain.prayer.MuslimFastingHelper
import com.example.baenhi.domain.prayer.PrayerTimeItem
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.domain.prayer.Religion
import com.example.baenhi.presentation.home.HomeViewModel
import com.example.baenhi.presentation.misc.IslamicDuasDialog
import com.example.baenhi.presentation.misc.IslamicSectionTab
import com.example.baenhi.ui.theme.rememberAppColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin
import com.example.baenhi.ui.theme.Palette

/**
 * Live Prayer Times Screen (Matches user's reference screenshot)
 * Features:
 * - Live dynamic real-time countdown clock (HH:MM:SS) updating continuously every second
 * - Current Waqt progress arc gauge (tahajjud / isha / fajr / etc)
 * - Location pill, sunrise and sunset times
 * - Waqt timing cards with active indicator dot
 * - Sehri & Iftar quick action cards
 * - 64-District selector dialog
 */
@Composable
fun PrayerTimesScreen(
    homeViewModel: HomeViewModel,
    onNavigateToDateDetail: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val districtName = uiState.settings.district
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val colors = rememberAppColors()
    val context = LocalContext.current

    // Calculation boundaries are whole minutes. Only the countdown needs seconds.
    val liveDateTime by com.example.baenhi.presentation.common.visibleClock()
    val todayDate = liveDateTime.toLocalDate()
    val prayerResult = remember(districtName, liveDateTime) {
        PrayerTimesCalculator.calculate(districtName, liveDateTime)
    }

    // Unified Date for header
    val unified = remember(todayDate, uiState.settings.hijriAdjustment) {
        CalendarConversionEngine.getUnifiedDate(todayDate, uiState.settings.hijriAdjustment)
    }

    val hijriStr = if (isBn) {
        "${unified.dayOfWeekBn}, ${unified.hijri.day.toString().toBnDigits()} ${unified.hijri.monthNameBn}"
    } else {
        "${unified.dayOfWeekEn}, ${unified.hijri.day} ${unified.hijri.monthNameEn}"
    }
    val dateStr = if (isBn) {
        "${"%02d".format(todayDate.dayOfMonth).toBnDigits()} ${unified.gregorian.monthNameBn}, ${unified.bangla.day.toString().toBnDigits()} ${unified.bangla.monthNameBn}"
    } else {
        "${todayDate.dayOfMonth} ${unified.gregorian.monthNameEn}, ${unified.bangla.day} ${unified.bangla.monthNameEn}"
    }

    var showDistrictDialog by remember { mutableStateOf(false) }
    var showIslamicDialog by remember { mutableStateOf(false) }
    var showFastingDialog by remember { mutableStateOf(false) }
    var selectedIslamicTab by remember { mutableStateOf(IslamicSectionTab.NIYATS) }

    // District Selector Dialog (shared searchable component)
    if (showDistrictDialog) {
        com.example.baenhi.presentation.common.DistrictPicker(
            selected = districtName,
            bn = isBn,
            onDismiss = { showDistrictDialog = false },
            onSelect = { homeViewModel.setDistrict(it) }
        )
    }

    // Atmospheric gradient background adapting to Light & Dark green themes
    val screenGradient = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF042F2E), // Deep dark teal/cyan
                Color(0xFF07241F),
                Color(0xFF0A1F13),
                colors.screenBg
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                colors.greenPillBg,
                colors.headerBg,
                colors.screenBg
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(screenGradient)
            .statusBarsPadding()
            .testTag("prayer_times_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. TOP HEADER: Location on Left (replacing date) & No Notification Icon on Right
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Location Button on Top Left
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (colors.isDark) colors.greenPillBg else colors.cardBg,
                        border = BorderStroke(1.dp, if (colors.isDark) colors.green.copy(alpha = 0.35f) else colors.divider),
                        modifier = Modifier.clickable { showDistrictDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isBn) "$districtName জেলা" else "${prayerResult.districtNameEn} District",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "জেলা পরিবর্তন",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Religion Selector Dropdown / Menu (replaces static "লাইভ সময়" badge)
                    var showReligionMenu by remember { mutableStateOf(false) }
                    val currentReligion = Religion.fromId(uiState.settings.selectedReligion)

                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(currentReligion.primaryColorHex).copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                            border = BorderStroke(1.2.dp, Color(currentReligion.primaryColorHex).copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clickable { showReligionMenu = true }
                                .testTag("top_religion_picker_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(currentReligion.iconEmoji, fontSize = 14.sp)
                                Text(
                                    text = if (isBn) currentReligion.titleBn else currentReligion.titleEn,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(currentReligion.primaryColorHex)
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "ধর্ম পরিবর্তন",
                                    tint = Color(currentReligion.primaryColorHex),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showReligionMenu,
                            onDismissRequest = { showReligionMenu = false },
                            modifier = Modifier.background(colors.cardBg)
                        ) {
                            Religion.entries.forEach { religion ->
                                val isSelected = uiState.settings.selectedReligion.equals(religion.id, ignoreCase = true)
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(religion.iconEmoji, fontSize = 17.sp)
                                            Text(
                                                text = if (isBn) religion.titleBn else religion.titleEn,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color(religion.primaryColorHex) else colors.textPrimary
                                            )
                                        }
                                    },
                                    trailingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(religion.primaryColorHex),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        homeViewModel.setSelectedReligion(religion.id)
                                        showReligionMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2. CONDITIONAL RELIGION SCREENS
            if (uiState.settings.selectedReligion.equals("hinduism", ignoreCase = true)) {
                item {
                    val tick by com.example.baenhi.presentation.common.visibleClock(seconds = true)
                    val hinduSchedule = remember(districtName, tick) {
                        InterfaithPrayerScheduleCalculator.calculateHinduSchedule(tick.toLocalDate(), districtName, tick)
                    }
                    HinduPujaTimesView(
                        schedule = hinduSchedule,
                        districtNameBn = districtName,
                        onOpenDistrictDialog = { showDistrictDialog = true }
                    )
                }
            } else if (uiState.settings.selectedReligion.equals("buddhism", ignoreCase = true)) {
                item {
                    val tick by com.example.baenhi.presentation.common.visibleClock(seconds = true)
                    val buddhistSchedule = remember(districtName, tick) {
                        InterfaithPrayerScheduleCalculator.calculateBuddhistSchedule(tick.toLocalDate(), districtName, tick)
                    }
                    BuddhistTimetableView(
                        schedule = buddhistSchedule,
                        districtNameBn = districtName,
                        onOpenDistrictDialog = { showDistrictDialog = true }
                    )
                }
            } else if (uiState.settings.selectedReligion.equals("christianity", ignoreCase = true)) {
                item {
                    val tick by com.example.baenhi.presentation.common.visibleClock(seconds = true)
                    val christianSchedule = remember(districtName, tick) {
                        InterfaithPrayerScheduleCalculator.calculateChristianSchedule(tick.toLocalDate(), districtName, tick)
                    }
                    ChristianPrayerTimesView(
                        schedule = christianSchedule,
                        districtNameBn = districtName,
                        onOpenDistrictDialog = { showDistrictDialog = true }
                    )
                }
            } else if (uiState.settings.selectedReligion.equals("judaism", ignoreCase = true)) {
                item {
                    val tick by com.example.baenhi.presentation.common.visibleClock(seconds = true)
                    val jewishSchedule = remember(districtName, tick) {
                        InterfaithPrayerScheduleCalculator.calculateJewishSchedule(tick.toLocalDate(), districtName, tick)
                    }
                    JewishPrayerTimesView(
                        schedule = jewishSchedule,
                        districtNameBn = districtName,
                        onOpenDistrictDialog = { showDistrictDialog = true }
                    )
                }
            } else {
                // ISLAM VIEW (Default)
                // 1. LIVE GAUGE ARC & CURRENT WAKT REMAINING
                // Semicircular Half-Circle Round gauge with realistic Sun/Moon position based on real time
                item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progress = prayerResult.remainingProgress.coerceIn(0f, 1f)

                    // Arc geometry constants
                    val arcRadiusDp = 112.dp
                    val centerXDp = 130.dp
                    val centerYDp = 130.dp

                    // Celestial real-time Sun/Moon positioning
                    val celProgress = prayerResult.celestialProgress.coerceIn(0f, 1f)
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
                            color = if (colors.isDark) Color.White.copy(alpha = 0.12f) else colors.green.copy(alpha = 0.15f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Active sweep arc: Half circle prayer remaining progress
                        drawArc(
                            brush = if (colors.isDark) {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Palette.Emerald500,
                                        Palette.Emerald400,
                                        Color(0xFF38BDF8),
                                        Palette.SunPeach
                                    )
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        colors.green,
                                        Palette.Emerald500,
                                        Palette.Emerald500,
                                        Palette.SunPeach
                                    )
                                )
                            },
                            startAngle = 180f,
                            sweepAngle = 180f * progress,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Sun / Moon icon placed dynamically along the arc without any background or border, enlarged as requested
                    val celestialIcon = when {
                        prayerResult.isDaylight -> {
                            if (celProgress in 0.25f..0.75f) "🌞" else "☀️"
                        }
                        else -> {
                            "🌕" // Beautiful complete full moon without dark new moon blob
                        }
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
                        val waktName = if (isBn) prayerResult.currentWaktNameBn else prayerResult.currentWaktNameEn
                        if (waktName.contains("(") && waktName.contains(")")) {
                            val part1 = waktName.substringBefore("(").trim()
                            val part2 = "(" + waktName.substringAfter("(").trim()
                            Text(
                                text = part1,
                                fontSize = 21.sp,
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
                                color = if (part2.contains("নিষিদ্ধ") || part2.contains("Forbidden")) Palette.CoralRed else colors.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false
                            )
                        } else if (waktName.length > 16 && waktName.contains(" ")) {
                            val words = waktName.split(" ")
                            val mid = (words.size + 1) / 2
                            val line1 = words.take(mid).joinToString(" ")
                            val line2 = words.drop(mid).joinToString(" ")
                            Text(
                                text = line1,
                                fontSize = 19.sp,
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
                                text = waktName,
                                fontSize = if (waktName.length > 10) 21.sp else 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = if (isBn) prayerResult.waktStatusLabelBn else prayerResult.waktStatusLabelEn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                        WaktCountdown(prayerResult.countdownEnd, isBn)
                    }
                }
            }

            // 3. SEHRI END & IFTAR TIME RIGHT UNDER TIMING
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Sehri End Time Card (Live updating)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, if (colors.isDark) Palette.Emerald400.copy(alpha = 0.35f) else colors.divider),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🥣", fontSize = 20.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isBn) "সেহরির শেষ সময়" else "Sehri Ends",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isBn) prayerResult.sehriTimeBn else prayerResult.sehriTimeEn,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (colors.isDark) Palette.Emerald300 else Palette.Emerald600,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Iftar Time Card (Live updating)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, if (colors.isDark) Palette.SunPeach.copy(alpha = 0.35f) else colors.divider),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🌕", fontSize = 20.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isBn) "ইফতারের সময়" else "Iftar Time",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isBn) prayerResult.iftarTimeBn else prayerResult.iftarTimeEn,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (colors.isDark) Palette.SunPeach else Palette.SunPeach,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 3. MAIN 5 WAQT TIME LIST
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        prayerResult.prayerList.forEachIndexed { index, item ->
                            val isCurrent = item.isCurrent
                            val rowBg = if (isCurrent) {
                                colors.greenPillBg
                            } else {
                                Color.Transparent
                            }

                            val waktName = if (isBn) item.nameBn else when (item.nameBn) {
                                "ফজর" -> "Fajr"
                                "যুহর" -> "Dhuhr"
                                "আসর" -> "Asr"
                                "মাগরিব" -> "Maghrib"
                                "ইশা" -> "Isha"
                                else -> item.nameBn
                            }

                            val timeRange = if (isBn) {
                                "${item.startTimeStr} – ${item.endTimeStr}"
                            } else {
                                val s = item.startTimeStr.map { if (it in '০'..'৯') '0' + (it - '০') else it }.joinToString("")
                                val e = item.endTimeStr.map { if (it in '০'..'৯') '0' + (it - '০') else it }.joinToString("")
                                "$s – $e"
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(rowBg)
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left: Icon + Waqt Name
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(text = item.icon, fontSize = 18.sp)
                                    Text(
                                        text = waktName,
                                        fontSize = 16.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) colors.green else colors.textPrimary
                                    )
                                }

                                // Right: Time Range + Sun/Moon/Check indicator
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isCurrent) {
                                        Text(
                                            text = when (item.nameBn) {
                                                "যুহর" -> "🌞"
                                                "আসর" -> "☀️"
                                                "মাগরিব" -> "🌕"
                                                "ফজর" -> "🌑"
                                                "ইশা" -> "🌕"
                                                else -> if (prayerResult.isDaylight) "☀️" else "🌑"
                                            },
                                            fontSize = 15.sp
                                        )
                                    }

                                    Text(
                                        text = timeRange,
                                        fontSize = 15.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) colors.green else colors.textSecondary,
                                        letterSpacing = 0.5.sp
                                    )

                                    // Round Check/Radio indicator
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent) colors.green else Color.Transparent,
                                        border = BorderStroke(1.5.dp, if (isCurrent) colors.green else colors.divider),
                                        modifier = Modifier.size(18.dp)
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
                            }

                            if (index < prayerResult.prayerList.size - 1) {
                                HorizontalDivider(
                                    color = colors.divider,
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. TAHAJJUD & CHASHT (ISHRAQ) PRAYER TIMES - SINGLE COLUMN TITLE-TIME-DETAIL STRUCTURE
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tahajjud Prayer Card: Title -> Time -> Details
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, if (colors.isDark) Palette.SkySea.copy(alpha = 0.35f) else Palette.Emerald50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // 1. Title
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("🌌", fontSize = 16.sp)
                                Text(
                                    text = if (isBn) "তাহাজ্জুদ সালাতের সময়" else "Tahajjud Prayer Time",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            // 2. Time
                            Text(
                                text = if (isBn) prayerResult.tahajjudTimeBn else prayerResult.tahajjudTimeEn,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (colors.isDark) Palette.Emerald300 else Palette.SkySea
                            )
                            // 3. Details below
                            Text(
                                text = if (isBn) "রাতের শেষ তৃতীয়াংশে ফজর উদয়ের পূর্ব পর্যন্ত এই নফল সালাত আদায় করা সর্বোত্তম ও পরম ফজিলতপূর্ণ।" else "Best performed during the last third of the night before Fajr.",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Chasht / Ishraq Prayer Card: Title -> Time -> Details
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, if (colors.isDark) Palette.SunPeach.copy(alpha = 0.35f) else Palette.WarmGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // 1. Title
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("☀️", fontSize = 16.sp)
                                Text(
                                    text = if (isBn) "চাশত ও ইশরাক সালাতের সময়" else "Chasht & Ishraq Prayer Time",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            // 2. Time
                            Text(
                                text = if (isBn) prayerResult.chashtTimeBn else prayerResult.chashtTimeEn,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (colors.isDark) Palette.WarmGold else Palette.SunPeach
                            )
                            // 3. Details below
                            Text(
                                text = if (isBn) "সূর্যোদয়ের ১৫-২০ মিনিট পর (ইশরাক) থেকে শুরু করে ঠিক দ্বিপ্রহরের পূর্ব (চাশত) পর্যন্ত আদায় করা যায়।" else "Performed 15-20 min after sunrise until before zenith midday.",
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // 5. FASTING (ROJA) STATUS & GUIDE CARD
            item {
                val fastingStatus = remember(todayDate, unified) {
                    MuslimFastingHelper.getTodayStatus(todayDate, unified)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (fastingStatus.isFastingForbidden) {
                        if (colors.isDark) Palette.CoralRedOnContainer.copy(alpha = 0.35f) else Palette.CoralRedContainer
                    } else if (fastingStatus.isFastingRecommended) {
                        if (colors.isDark) Color(0xFF064E3B).copy(alpha = 0.40f) else Palette.Emerald50
                    } else {
                        colors.cardBg
                    },
                    border = BorderStroke(
                        1.2.dp,
                        if (fastingStatus.isFastingForbidden) Palette.CoralRed
                        else if (fastingStatus.isFastingRecommended) Palette.Emerald500
                        else colors.divider
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fasting_guide_card")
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
                                Text(
                                    if (fastingStatus.isFastingForbidden) "⚠️" else if (fastingStatus.isFastingRecommended) "✨" else "🌙",
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = if (isBn) "রোজার দিন ও নির্দেশিকা" else "Muslim Fasting Guide",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fastingStatus.isFastingForbidden) Palette.CoralRed
                                    else if (fastingStatus.isFastingRecommended) Palette.Emerald500
                                    else colors.green
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = (if (fastingStatus.isFastingForbidden) Palette.CoralRed
                                else if (fastingStatus.isFastingRecommended) Palette.Emerald500
                                else colors.green).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = when (fastingStatus.category) {
                                        MuslimFastingHelper.FastingCategory.FARD -> "ফরজ রোজা"
                                        MuslimFastingHelper.FastingCategory.SUNNAH -> "সুন্নত রোজা"
                                        MuslimFastingHelper.FastingCategory.MUSTAHAB -> "নফল/মুস্তাহাব"
                                        MuslimFastingHelper.FastingCategory.FORBIDDEN -> "রোজা নিষিদ্ধ"
                                        else -> "নফল জায়েয"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fastingStatus.isFastingForbidden) Palette.CoralRed
                                    else if (fastingStatus.isFastingRecommended) Palette.Emerald500
                                    else colors.green,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = fastingStatus.titleBn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            softWrap = true
                        )

                        Text(
                            text = fastingStatus.descriptionBn,
                            fontSize = 12.5.sp,
                            color = colors.textSecondary,
                            lineHeight = 17.sp,
                            softWrap = true
                        )

                        Button(
                            onClick = { showFastingDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.green),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_fasting_details_btn")
                        ) {
                            Text(
                                text = "কবে ও কেন রোজা রাখবেন (নিয়ম, হাদিস ও ফজিলত)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // 6. SALATER NISIDDHO SHOMOY (FORBIDDEN PRAYER TIMES - SINGLE COLUMN TITLE-TIME-DETAIL STRUCTURE)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (colors.isDark) Palette.CoralRedOnContainer.copy(alpha = 0.22f) else Palette.CoralRedContainer,
                    border = BorderStroke(1.2.dp, if (colors.isDark) Palette.CoralRed.copy(alpha = 0.45f) else Palette.CoralRedContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⚠️", fontSize = 18.sp)
                            Column {
                                Text(
                                    text = if (isBn) "সালাতের নিষিদ্ধ সময়সমূহ" else "Forbidden Prayer Times",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (colors.isDark) Palette.CoralRedDark else Palette.CoralRed
                                )
                                Text(
                                    text = if (isBn) "এই ৩টি সময়ে যেকোনো সালাত আদায় করা কঠোরভাবে নিষেধ" else "Prohibited to perform prayer at these 3 specific times",
                                    fontSize = 12.sp,
                                    color = if (colors.isDark) Color(0xFFFECACA).copy(alpha = 0.8f) else Color(0xFFB71C1C).copy(alpha = 0.8f)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = if (colors.isDark) Palette.CoralRed.copy(alpha = 0.25f) else Palette.CoralRedContainer,
                            thickness = 1.dp
                        )

                        // Single column layout per forbidden item:
                        // 1. Title
                        // 2. Time
                        // 3. Details below
                        prayerResult.forbiddenTimes.forEachIndexed { idx, forbidden ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (colors.isDark) Color(0xFF991B1B).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        width = 0.8.dp,
                                        color = if (colors.isDark) Palette.CoralRed.copy(alpha = 0.25f) else Palette.CoralRedContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // 1. Title
                                Text(
                                    text = if (isBn) forbidden.titleBn else forbidden.titleEn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (colors.isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B)
                                )

                                // 2. Time
                                Text(
                                    text = if (isBn) forbidden.timeRangeBn else forbidden.timeRangeEn,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (colors.isDark) Palette.CoralRedDark else Palette.CoralRed,
                                    letterSpacing = 0.5.sp
                                )

                                // 3. Details below
                                if (forbidden.subtitleBn.isNotEmpty() || forbidden.subtitleEn.isNotEmpty()) {
                                    Text(
                                        text = if (isBn) forbidden.subtitleBn else forbidden.subtitleEn,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        color = if (colors.isDark) Color(0xFFFECACA).copy(alpha = 0.85f) else Palette.CoralRedOnContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. QUICK ACCESS TO NIYATS & DUAS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedIslamicTab = IslamicSectionTab.NIYATS
                                showIslamicDialog = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isBn) "সকল নামাজের নিয়ত" else "Prayer Intentions",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isBn) "নিয়ত ও নিয়ম দেখুন" else "Niyats & Rules",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedIslamicTab = IslamicSectionTab.DUAS
                                showIslamicDialog = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isBn) "দোয়া ভাণ্ডার ও আমল" else "Islamic Duas",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isBn) "জরুরী দোয়া সমূহ" else "Essential Duas",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showIslamicDialog) {
        IslamicDuasDialog(
            initialTab = selectedIslamicTab,
            onDismissRequest = { showIslamicDialog = false }
        )
    }

    if (showFastingDialog) {
        MuslimFastingDialog(
            todayDate = todayDate,
            unifiedDate = unified,
            prayerResult = prayerResult,
            onDismissRequest = { showFastingDialog = false }
        )
    }
}

@Composable
private fun WaktCountdown(end: LocalDateTime, bn: Boolean) {
    val tick by com.example.baenhi.presentation.common.visibleClock(seconds = true)
    val seconds = java.time.temporal.ChronoUnit.SECONDS.between(tick.withNano(0), end).coerceAtLeast(0L)
    val text = "%02d:%02d:%02d".format(java.util.Locale.ROOT, seconds / 3600, seconds / 60 % 60, seconds % 60)
    Text(if (bn) text.toBnDigits() else text, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
        color = rememberAppColors().green, letterSpacing = 1.sp)
}
