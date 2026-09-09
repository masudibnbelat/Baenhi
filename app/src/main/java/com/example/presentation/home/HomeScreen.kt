package com.example.presentation.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.calendar.BangladeshHolidays
import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import com.example.widget.CalendarAppWidgetProvider
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCalendar: (defaultTab: Int) -> Unit,
    onNavigateToCalculator: (scientific: Boolean) -> Unit,
    onNavigateToCaltape: () -> Unit,
    onNavigateToAgeCalculator: () -> Unit,
    onNavigateToSettings: (section: String) -> Unit,
    onNavigateToDateDetail: (LocalDate) -> Unit = {},
    onNavigateToMisc: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val unified = uiState.unifiedDate
    val todayDate = uiState.today
    val context = LocalContext.current

    val districtName = uiState.settings.district
    val sunTimes = remember(todayDate, districtName) {
        BangladeshSunTithiCalculator.calculateSunTimes(todayDate, districtName)
    }
    val tithiInfo = remember(todayDate) {
        BangladeshSunTithiCalculator.calculateTithi(todayDate)
    }
    val nakshatraInfo = remember(todayDate) {
        BangladeshSunTithiCalculator.calculateNakshatra(todayDate)
    }
    val jogInfo = remember(todayDate) {
        BangladeshSunTithiCalculator.calculateJog(todayDate)
    }
    val koronInfo = remember(todayDate) {
        BangladeshSunTithiCalculator.calculateKoron(todayDate)
    }
    val todayHoliday = remember(todayDate, unified) {
        BangladeshHolidays.getHolidaysForDate(todayDate, unified.bangla, unified.hijri).firstOrNull()
    }
    val allYearHolidays = remember(todayDate.year, uiState.settings.hijriAdjustment) {
        BangladeshHolidays.getAllHolidaysForYear(todayDate.year, uiState.settings.hijriAdjustment)
    }
    val upcomingHolidays = remember(todayDate, allYearHolidays) {
        allYearHolidays.filter { !it.first.isBefore(todayDate) }.take(3)
    }

    var showDistrictDialog by remember { mutableStateOf(false) }
    var showMenuDropdown by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    // District Selector Dialog
    if (showDistrictDialog) {
        AlertDialog(
            onDismissRequest = { showDistrictDialog = false },
            title = {
                Text(
                    text = "জেলা নির্বাচন করুন (৬৪ জেলা)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val groupedDistricts = remember {
                    BangladeshSunTithiCalculator.DISTRICTS.groupBy { it.divisionBn }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    groupedDistricts.forEach { (division, distList) ->
                        // Division Header Pill
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF2E7D32).copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "$division বিভাগ (${distList.size}টি জেলা)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        // Compact District rows
                        distList.forEach { district ->
                            val isSelected = district.nameBn == districtName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.setDistrict(district.nameBn)
                                        showDistrictDialog = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = district.nameBn,
                                        fontSize = 13.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = district.nameEn,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDistrictDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    text = "বাংলা ক্যালেন্ডার",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("সংস্করণ: ১.০.০")
                    Text("নির্ভুল ও পূর্ণাঙ্গ বাংলা পঞ্জিকা, বঙ্গাব্দ, হিজরি সন, সরকারি ছুটির তালিকা, তিথি, নক্ষত্র এবং সূর্যোদয়-সূর্যাস্তের সময়সূচি।")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "১০০% অফলাইন, ব্যক্তিগত ও আধুনিক সুবিধাসম্পন্ন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("ঠিক আছে")
                }
            }
        )
    }

    // Bengali Date Strings
    val banglaDayStr = unified.bangla.day.toString().toBnDigits()
    val banglaMonthStr = unified.bangla.monthNameBn
    val banglaYearStr = unified.bangla.year.toString().toBnDigits()

    // Gregorian in Bengali format: e.g. "০৭ সেপ্টেম্বর ২০২৬,সোমবার"
    val bengaliMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    val bengaliWeekdays = listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )
    val gDayBn = "%02d".format(todayDate.dayOfMonth).toBnDigits()
    val gMonthBn = bengaliMonths[todayDate.monthValue - 1]
    val gYearBn = todayDate.year.toString().toBnDigits()
    val gWeekdayBn = bengaliWeekdays[todayDate.dayOfWeek.value - 1]
    val gregorianFullBn = "$gDayBn $gMonthBn $gYearBn,$gWeekdayBn"

    // Hijri in Bengali format: e.g. "২৫ রবিউল আউয়াল ১৪৪৮"
    val hijriDayBn = unified.hijri.day.toString().toBnDigits()
    val hijriMonthBn = unified.hijri.monthNameBn
    val hijriYearBn = unified.hijri.year.toString().toBnDigits()
    val hijriFullBn = "$hijriDayBn $hijriMonthBn $hijriYearBn"

    // English representations for right column
    val englishWeekday = todayDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    val englishDateStr = "%02d %s %d".format(
        todayDate.dayOfMonth,
        todayDate.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
        todayDate.year
    )

    val themeGradient = Brush.verticalGradient(
        colors = colors.headerGradientColors
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(themeGradient)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .testTag("home_screen_container")
    ) {
        // TOP APP BAR ROW: Location on Top-Left + Title & Menu on Right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Location Pill: [📍 সিরাজগঞ্জ] on the Top Left
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.15f),
                border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.6f)),
                modifier = Modifier
                    .testTag("btn_select_district")
                    .clickable { showDistrictDialog = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "জেলা",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = districtName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            // Title + 3-Dots Menu on Right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "বাংলা ক্যালেন্ডার",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // 3-dots circle button
                Box {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { showMenuDropdown = true }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "মেনু",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMenuDropdown,
                        onDismissRequest = { showMenuDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("আজকের বিস্তারিত বিবরণ") },
                            leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                            onClick = {
                                showMenuDropdown = false
                                onNavigateToDateDetail(todayDate)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("হোম স্ক্রিন উইজেট") },
                            leadingIcon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                            onClick = {
                                showMenuDropdown = false
                                CalendarAppWidgetProvider.requestPinWidget(context)
                                Toast.makeText(context, "উইজেট রিকোয়েস্ট পাঠানো হয়েছে", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("জেলা পরিবর্তন ($districtName)") },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                            onClick = {
                                showMenuDropdown = false
                                showDistrictDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("থিম ও সেটিংস") },
                            leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                            onClick = {
                                showMenuDropdown = false
                                onNavigateToSettings("")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("অ্যাপ সম্পর্কে") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            onClick = {
                                showMenuDropdown = false
                                showAboutDialog = true
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // HERO BANGLA & GREGORIAN / HIJRI DATE SECTION (Clean line-by-line modern hierarchy)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Line 1: Hero Bangla Date in one prominent line (e.g. ২৩ ভাদ্র ১৪৩৩)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$banglaDayStr $banglaMonthStr $banglaYearStr",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )

                // Season Pill Badge (e.g. শরৎকাল)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f))
                ) {
                    Text(
                        text = "${unified.bangla.seasonBn}কাল",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Line 2: Gregorian in Bengali (English date removed)
            Text(
                text = gregorianFullBn,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            // Line 3: Hijri Date
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "হিজরি:",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.75f)
                )
                Text(
                    text = "$hijriFullBn হিজরি",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF99F6E4) // Soft mint green for distinct accent
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Sunrise, Sunset & Day Duration: 3 Clean Lines
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Line 1: Sunrise
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🌅", fontSize = 14.sp)
                            Text(
                                text = "সূর্যোদয়",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                        Text(
                            text = sunTimes.sunriseTime,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Line 2: Sunset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🌇", fontSize = 14.sp)
                            Text(
                                text = "সূর্যাস্ত",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                        Text(
                            text = sunTimes.sunsetTime,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Line 3: Day Duration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("⏱️", fontSize = 14.sp)
                            Text(
                                text = "দিবাভাগ",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                        Text(
                            text = sunTimes.dayDurationBn,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFED7AA) // Warm soft peach accent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // THE CURVED WHITE BOTTOM SHEET (Smoothly scrolls up with header)
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = colors.cardBg,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 24.dp)
            ) {
                // Modern drag handle pill
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 6.dp)
                        .clickable { onNavigateToDateDetail(todayDate) }
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(4.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (colors.isDark) Color(0xFF555C55)
                                else Color(0xFFCAD7CF)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 BIG CIRCULAR ACTION BUTTONS ROW (বয়স গণনা | আজ | বিবিধ)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. বয়স গণনা (Age Calculator)
                    CircleActionButton(
                        label = "বয়স গণনা",
                        testTag = "btn_circle_age_calculator",
                        onClick = { onNavigateToAgeCalculator() },
                        icon = {
                            FramedActionIcon(
                                icon = Icons.Filled.Calculate,
                                contentDescription = "বয়স গণনা"
                            )
                        }
                    )

                    // 2. আজ
                    CircleActionButton(
                        label = "আজ",
                        testTag = "btn_circle_today",
                        onClick = { onNavigateToDateDetail(todayDate) },
                        icon = {
                            FramedActionIcon(
                                icon = Icons.Filled.PushPin,
                                contentDescription = "আজ"
                            )
                        }
                    )

                    // 3. বিবিধ
                    CircleActionButton(
                        label = "বিবিধ",
                        testTag = "btn_circle_misc",
                        onClick = { onNavigateToMisc() },
                        icon = {
                            FramedActionIcon(
                                icon = Icons.Filled.Explore,
                                contentDescription = "বিবিধ"
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // HORIZONTAL CARDS SECTION (তিথি, নক্ষত্র, ছুটি ও দিবস, সূর্য-চন্দ্র)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_cards_row")
                ) {
                    // Card 1: তিথি (Tithi)
                    item {
                        DetailHorizontalCard(
                            header = "তিথি",
                            title = tithiInfo.nameBn,
                            body = tithiInfo.detailsBn,
                            extraTag = tithiInfo.moonPhaseIcon,
                            onClick = { onNavigateToDateDetail(todayDate) }
                        )
                    }

                    // Card 2: নক্ষত্র (Nakshatra)
                    item {
                        DetailHorizontalCard(
                            header = "নক্ষত্র",
                            title = nakshatraInfo.nameBn,
                            body = nakshatraInfo.detailsBn,
                            extraTag = "✨",
                            onClick = { onNavigateToDateDetail(todayDate) }
                        )
                    }

                    // Card 3: যোগ (Yoga)
                    item {
                        DetailHorizontalCard(
                            header = "যোগ",
                            title = jogInfo.nameBn,
                            body = jogInfo.detailsBn,
                            extraTag = "🪐",
                            onClick = { onNavigateToDateDetail(todayDate) }
                        )
                    }

                    // Card 4: করণ (Karana)
                    item {
                        DetailHorizontalCard(
                            header = "করণ",
                            title = koronInfo.nameBn,
                            body = koronInfo.detailsBn,
                            extraTag = "⚡",
                            onClick = { onNavigateToDateDetail(todayDate) }
                        )
                    }

                    // Card 5: ছুটি ও দিবস (Holidays & Observances)
                    item {
                        val holidayTitle = todayHoliday?.nameBn ?: "আজ সরকারি ছুটি নেই"
                        val holidayBody = if (todayHoliday != null) {
                            val typeLabel = if (todayHoliday.isPublicHoliday) "সরকারি সাধারণ ছুটি" else "ঐচ্ছিক / বিশেষ দিবস"
                            "${todayHoliday.nameBn} ($typeLabel)"
                        } else {
                            val next = upcomingHolidays.firstOrNull()
                            if (next != null) {
                                "আসন্ন ছুটি: ${next.second.nameBn} (${NumberUtils.formatNumber(next.first.dayOfMonth, true)} ${bengaliMonths[next.first.monthValue - 1]})"
                            } else {
                                "এই মাসে আর কোনো নির্ধারিত সরকারি ছুটি নেই।"
                            }
                        }

                        DetailHorizontalCard(
                            header = "ছুটি ও দিবস",
                            title = holidayTitle,
                            body = holidayBody,
                            extraTag = "🇧🇩",
                            onClick = { onNavigateToCalendar(0) }
                        )
                    }

                    // Card 4: সূর্য ও চন্দ্র (Sun & Moon Times)
                    item {
                        DetailHorizontalCard(
                            header = "সূর্য ও চন্দ্র",
                            title = "দিবাভাগ: ${sunTimes.dayDurationBn}",
                            body = "সূর্যোদয়: ${sunTimes.sunriseTime} | সূর্যাস্ত: ${sunTimes.sunsetTime} ($districtName জেলা অনুযায়ী সময়সূচি)। চন্দ্রকলা: ${tithiInfo.pakshaBn}।",
                            extraTag = "☀️",
                            onClick = { onNavigateToDateDetail(todayDate) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bottom Quick Action Bar to view full date details
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (colors.isDark) Color(0xFF262626) else Color(0xFFF1F8F3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigateToDateDetail(todayDate) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.green,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "আজকের সম্পূর্ণ দিনপঞ্জি ও নোটস",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (colors.isDark) colors.textPrimary else Color(0xFF1B5E20)
                                )
                                Text(
                                    text = "ইভেন্ট, স্মরণীয় দিন ও বিস্তারিত দেখতে ট্যাপ করুন",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colors.green
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders the circular green action button with elevated drop shadow and bold label below.
 */
@Composable
private fun CircleActionButton(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            color = colors.green,
            shadowElevation = 4.dp,
            border = BorderStroke(2.dp, Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.35f)),
            modifier = Modifier.size(68.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                icon()
            }
        }

        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (colors.isDark) colors.textPrimary else Color(0xFF1B5E20)
        )
    }
}

/**
 * Draws the white icon with 4 corner focus brackets around it as shown in image.png.
 */
@Composable
private fun FramedActionIcon(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 26.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(46.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 1.6.dp.toPx()
            val bracketLen = 8.dp.toPx()
            val inset = 3.dp.toPx()
            val color = Color.White.copy(alpha = 0.85f)

            // Top-left
            drawLine(color, Offset(inset, inset + bracketLen), Offset(inset, inset), stroke)
            drawLine(color, Offset(inset, inset), Offset(inset + bracketLen, inset), stroke)

            // Top-right
            drawLine(color, Offset(size.width - inset - bracketLen, inset), Offset(size.width - inset, inset), stroke)
            drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset, inset + bracketLen), stroke)

            // Bottom-left
            drawLine(color, Offset(inset, size.height - inset - bracketLen), Offset(inset, size.height - inset), stroke)
            drawLine(color, Offset(inset, size.height - inset), Offset(inset + bracketLen, size.height - inset), stroke)

            // Bottom-right
            drawLine(color, Offset(size.width - inset - bracketLen, size.height - inset), Offset(size.width - inset, size.height - inset), stroke)
            drawLine(color, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - bracketLen), stroke)
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Renders the clean rounded horizontal card (তিথি, নক্ষত্র, etc.) as shown in image.png.
 */
@Composable
private fun DetailHorizontalCard(
    header: String,
    title: String,
    body: String,
    extraTag: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (colors.isDark) Color(0xFF242724) else Color(0xFFF2F7F4)
        ),
        border = BorderStroke(
            1.dp,
            if (colors.isDark) Color(0xFF383E38) else Color(0xFFD6E4DB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .width(295.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Pill Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.green.copy(alpha = if (colors.isDark) 0.25f else 0.12f)
                ) {
                    Text(
                        text = header,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                if (extraTag.isNotEmpty()) {
                    Text(
                        text = extraTag,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontSize = 17.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1
            )

            Text(
                text = body,
                fontSize = 13.sp,
                color = colors.textSecondary,
                lineHeight = 18.5.sp,
                maxLines = 3
            )
        }
    }
}

/**
 * Isolated live ticking clock pill that only recomposes itself every second,
 * preventing any lag or recomposition of the main HomeScreen.
 */
@Composable
fun LiveClockPill(modifier: Modifier = Modifier) {
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(1000)
        }
    }
    val timeStr = "%02d:%02d:%02d".format(
        if (currentTime.hour % 12 == 0) 12 else currentTime.hour % 12,
        currentTime.minute,
        currentTime.second
    )
    val timeBn = NumberUtils.toBengaliDigits(timeStr)
    val amPmBn = if (currentTime.hour >= 12) "অপরাহ্ন" else "পূর্বাহ্ন"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "লাইভ সময়",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$timeBn $amPmBn",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

