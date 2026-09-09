package com.example.presentation.prayer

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
import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.domain.calendar.CalendarConversionEngine
import com.example.domain.prayer.PrayerTimeItem
import com.example.domain.prayer.PrayerTimesCalculator
import com.example.presentation.home.HomeViewModel
import com.example.ui.theme.rememberAppColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime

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
    val colors = rememberAppColors()
    val context = LocalContext.current

    // Live continuous ticker that updates every second
    var liveDateTime by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            liveDateTime = LocalDateTime.now()
            delay(1000L)
        }
    }

    val todayDate = liveDateTime.toLocalDate()
    val prayerResult = remember(districtName, liveDateTime.second, liveDateTime.minute, liveDateTime.hour) {
        PrayerTimesCalculator.calculate(districtName, liveDateTime)
    }

    // Unified Date for header
    val unified = remember(todayDate, uiState.settings.hijriAdjustment) {
        CalendarConversionEngine.getUnifiedDate(todayDate, uiState.settings.hijriAdjustment)
    }

    val hijriStr = "${unified.dayOfWeekBn}, ${unified.hijri.day.toString().toBnDigits()} ${unified.hijri.monthNameBn}"
    val dateStr = "${"%02d".format(todayDate.dayOfMonth).toBnDigits()} ${unified.gregorian.monthNameBn}, ${unified.bangla.day.toString().toBnDigits()} ${unified.bangla.monthNameBn}"

    var showDistrictDialog by remember { mutableStateOf(false) }

    // District Selector Dialog
    if (showDistrictDialog) {
        AlertDialog(
            onDismissRequest = { showDistrictDialog = false },
            title = {
                Text(
                    text = "জেলা নির্বাচন করুন (৬৪ জেলা)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF10B981)
                )
            },
            text = {
                val groupedDistricts = remember {
                    BangladeshSunTithiCalculator.DISTRICTS.groupBy { it.divisionBn }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    groupedDistricts.forEach { (division, distList) ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$division বিভাগ",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        items(distList) { district ->
                            val isSelected = district.nameBn == districtName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        homeViewModel.setDistrict(district.nameBn)
                                        showDistrictDialog = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = district.nameBn,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDistrictDialog = false }) {
                    Text("বাতিল", color = Color(0xFF10B981))
                }
            }
        )
    }

    // Top atmospheric gradient background matching the user reference screenshot
    val nightGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF042F2E), // Deep dark teal/cyan
            Color(0xFF0F3E3C),
            Color(0xFF134E4A),
            Color(0xFF111827), // Deep midnight base
            Color(0xFF0B1215)
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(nightGradient)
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
                    // Location Button on Top Left (Replaced old date)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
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
                                tint = Color(0xFF2DD4BF),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$districtName জেলা",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "জেলা পরিবর্তন",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Live badge indicator (No notification bell)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Text(
                                text = "লাইভ সময়",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }

            // 2. LIVE GAUGE ARC & CURRENT WAKT REMAINING
            // Semicircular Half-Circle Round gauge with Sun/Moon indicator icon replacing dot
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progress = prayerResult.remainingProgress.coerceIn(0f, 1f)

                    // Sun or Moon icon replacing the previous plain dot
                    // Sun during daylight prayers (Dhuhr, Asr), Moon during Fajr, Maghrib, Isha, Tahajjud
                    val isDaylight = prayerResult.currentWaktNameBn in listOf("যুহর", "আসর", "চাশত")
                    val isNightOrFajr = !isDaylight

                    // Half-Circle Semicircle Arc
                    Canvas(
                        modifier = Modifier
                            .size(260.dp, 160.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        val strokeWidth = 14.dp.toPx()
                        val arcWidth = size.width - strokeWidth
                        val arcHeight = (size.height * 2) - (strokeWidth * 2)
                        val arcSize = Size(arcWidth, arcHeight)
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                        // Track arc: True half circle (180 to 360 deg)
                        drawArc(
                            color = Color.White.copy(alpha = 0.12f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Active sweep arc: Half circle progress
                        drawArc(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF10B981),
                                    Color(0xFF2DD4BF),
                                    Color(0xFF38BDF8),
                                    Color(0xFFFDE047)
                                )
                            ),
                            startAngle = 180f,
                            sweepAngle = 180f * progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Sun / Moon icon at top center or corner replacing white dot
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isDaylight) "☀️" else "🌙",
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    // Centered Text inside the Half-Circle Arc
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 46.dp)
                    ) {
                        Text(
                            text = prayerResult.currentWaktNameBn,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "ওয়াক্ত শেষ হতে বাকি",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        // Big live continuous countdown
                        Text(
                            text = prayerResult.remainingTimeFormatted,
                            fontSize = 33.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // 3. SEHRI END & IFTAR TIME RIGHT UNDER TIMING (Removed location & sunrise/sunset from here)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Sehri End Time Card (Live updating)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF1E293B).copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🥣", fontSize = 22.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "সেহরির শেষ সময়",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = prayerResult.sehriTimeBn,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5EEAD4)
                                )
                            }
                        }
                    }

                    // Iftar Time Card (Live updating)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF1E293B).copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🌙", fontSize = 22.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "ইফতারের সময়",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = prayerResult.iftarTimeBn,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDE047)
                                )
                            }
                        }
                    }
                }
            }

            // 4. TAHAJJUD & CHASHAT (ISHRAQ) PRAYER TIMES
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF1E293B).copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tahajjud
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🌌", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "তাহাজ্জুদ সময়",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = prayerResult.tahajjudTimeBn,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF93C5FD)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )

                        // Chasht (Ishraq & Chasht)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        ) {
                            Text("☀️", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "চাশত / ইশরাক",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = prayerResult.chashtTimeBn,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }
                    }
                }
            }

            // 5. SALATER NISIDDHO SHOMOY (FORBIDDEN PRAYER TIMES WITH THIN RED BACKGROUND)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF7F1D1D).copy(alpha = 0.22f), // Thin red bg
                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("⚠️", fontSize = 14.sp)
                            Text(
                                text = "সালাতের নিষিদ্ধ সময়সমূহ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFCA5A5)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            prayerResult.forbiddenTimes.forEach { forbidden ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = forbidden.titleBn,
                                        fontSize = 11.sp,
                                        color = Color(0xFFFECACA),
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = forbidden.timeRangeBn,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF87171)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. MAIN 5 WAQT TIME LIST
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1E293B).copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        prayerResult.prayerList.forEachIndexed { index, item ->
                            val isCurrent = item.isCurrent
                            val rowBg = if (isCurrent) Color(0xFF14532D).copy(alpha = 0.45f) else Color.Transparent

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
                                        text = item.nameBn,
                                        fontSize = 16.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) Color(0xFF6EE7B7) else Color.White
                                    )
                                }

                                // Right: Time Range + Sun/Moon/Check indicator
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isCurrent) {
                                        Text(
                                            text = if (item.nameBn in listOf("যুহর", "আসর")) "☀️" else "🌙",
                                            fontSize = 14.sp
                                        )
                                    }

                                    Text(
                                        text = "${item.startTimeStr} – ${item.endTimeStr}",
                                        fontSize = 15.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.85f),
                                        letterSpacing = 0.5.sp
                                    )

                                    // Round Check/Radio indicator
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent) Color(0xFF10B981) else Color.Transparent,
                                        border = BorderStroke(1.5.dp, if (isCurrent) Color(0xFF10B981) else Color.White.copy(alpha = 0.35f)),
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
                                    color = Color.White.copy(alpha = 0.08f),
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
