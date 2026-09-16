package com.example.presentation.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.presentation.common.RealisticSunriseIcon
import com.example.presentation.common.RealisticSunsetIcon
import com.example.presentation.common.RealisticSunMoonBadge
import com.example.data.datastore.LocalUserSettings
import com.example.domain.calendar.BangladeshHolidays
import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.domain.prayer.PrayerTimesCalculator
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import com.example.widget.CalendarAppWidgetProvider
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

data class CardModalData(
    val header: String,
    val title: String,
    val body: String,
    val extraTag: String = "",
    val fullDetails: List<Pair<String, String>> = emptyList(),
    val primaryActionText: String? = null,
    val onPrimaryAction: (() -> Unit)? = null
)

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
    onModalStateChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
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
    val horoscopes = remember(todayDate) {
        BangladeshSunTithiCalculator.calculateHoroscopes(todayDate)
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
    var showAboutDialog by remember { mutableStateOf(false) }
    var selectedModalCard by remember { mutableStateOf<CardModalData?>(null) }

    LaunchedEffect(selectedModalCard) {
        onModalStateChanged(selectedModalCard != null)
    }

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
                            color = colors.greenPillBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "$division বিভাগ (${distList.size}টি জেলা)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.green,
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
                                        color = if (isSelected) colors.green else colors.textPrimary
                                    )
                                    Text(
                                        text = district.nameEn,
                                        fontSize = 11.sp,
                                        color = colors.textSecondary.copy(alpha = 0.7f)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = colors.green,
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
            icon = {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, colors.green.copy(alpha = 0.3f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_app_logo_vector),
                            contentDescription = "App Logo",
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "বাংলা ক্যালেন্ডার",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("সংস্করণ: v১.৯ (v1.9)")
                    Text("নির্ভুল ও পূর্ণাঙ্গ বাংলা পঞ্জিকা, বঙ্গাব্দ, হিজরি সন, সরকারি ছুটির তালিকা, তিথি, নক্ষত্র এবং সূর্যোদয়-সূর্যাস্তের সময়সূচি।")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ডেভেলপার ইমেইল: masudibnbelat@gmail.com",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.green
                    )
                    Text(
                        text = "১০০% অফলাইন, ব্যক্তিগত ও আধুনিক সুবিধাসম্পন্ন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                ) {
                    Text("ঠিক আছে")
                }
            }
        )
    }

    // Bengali & English Date Strings
    val banglaDayDisplay = if (isBn) unified.bangla.day.toString().toBnDigits() else unified.bangla.day.toString()
    val banglaMonthDisplay = if (isBn) unified.bangla.monthNameBn else unified.bangla.monthNameEn
    val banglaYearDisplay = if (isBn) unified.bangla.year.toString().toBnDigits() else unified.bangla.year.toString()
    val seasonDisplay = if (isBn) "${unified.bangla.seasonBn}কাল" else "${unified.bangla.seasonEn} Season"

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
    val gregorianFullBn = "$gDayBn $gMonthBn $gYearBn, $gWeekdayBn"

    // English representations for right column
    val englishWeekday = todayDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    val englishDateStr = "%02d %s %d".format(
        todayDate.dayOfMonth,
        todayDate.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
        todayDate.year
    )
    val gregorianDisplay = if (isBn) gregorianFullBn else "$englishDateStr, $englishWeekday"

    // Hijri in Bengali/English format
    val hijriDayBn = unified.hijri.day.toString().toBnDigits()
    val hijriMonthBn = unified.hijri.monthNameBn
    val hijriYearBn = unified.hijri.year.toString().toBnDigits()
    val hijriDisplay = if (isBn) "$hijriDayBn $hijriMonthBn $hijriYearBn হিজরি" else "${unified.hijri.day} ${unified.hijri.monthNameEn} ${unified.hijri.year} AH"

    val currentDistrict = BangladeshSunTithiCalculator.DISTRICTS.find { it.nameBn == districtName }
    val districtDisplay = if (isBn) districtName else (currentDistrict?.nameEn ?: districtName)

    val themeGradient = Brush.verticalGradient(
        colors = colors.headerGradientColors
    )

    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(themeGradient)
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .testTag("home_screen_container")
        ) {
        // TOP APP BAR ROW: Location on Top-Left + Title on Right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Location Pill: [📍 সিরাজগঞ্জ / Sirajganj] on the Top Left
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = if (isBn) "জেলা" else "District",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = districtDisplay,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            // Season name on Right without background (clean, aesthetic)
            Text(
                text = seasonDisplay,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.testTag("home_top_season")
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // HERO BANGLA & GREGORIAN / HIJRI DATE SECTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Line 1: Bangla Date (e.g. ২৩ ভাদ্র / 23 Bhadra) - Larger bold display
            Text(
                text = "$banglaDayDisplay $banglaMonthDisplay",
                fontSize = 36.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 0.5.sp,
                softWrap = true
            )

            // Line 2: Bangla Year (e.g. ১৪৩৩ বঙ্গাব্দ / 1433 BS) - SAME large font size as Bangla Date
            Text(
                text = if (isBn) "$banglaYearDisplay বঙ্গাব্দ" else "$banglaYearDisplay BS",
                fontSize = 36.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                softWrap = true
            )

            // Line 3: English Date & Year (e.g. ০৭ সেপ্টেম্বর ২০২৬, সোমবার)
            Text(
                text = gregorianDisplay,
                fontSize = 17.5.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.92f),
                letterSpacing = 0.2.sp,
                softWrap = true
            )

            // Line 4: Hijri Date & Year (e.g. ২৫ রবিউল আউয়াল ১৪৪৮ হিজরি)
            Text(
                text = hijriDisplay,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (colors.isDark) Color(0xFF67E8F9) else Color(0xFFDCFCE7),
                softWrap = true
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Sunrise, Sunset & Day Duration: 3 Clean Lines with clear, modern typography and larger fonts
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Line 1: Sunrise
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RealisticSunriseIcon(size = 22.dp)
                            Text(
                                text = if (isBn) "সূর্যোদয়" else "Sunrise",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = if (isBn) sunTimes.sunriseTime else sunTimes.sunriseEn,
                            fontSize = 17.sp,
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RealisticSunsetIcon(size = 22.dp)
                            Text(
                                text = if (isBn) "সূর্যাস্ত" else "Sunset",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = if (isBn) sunTimes.sunsetTime else sunTimes.sunsetEn,
                            fontSize = 17.sp,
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⏱️", fontSize = 18.sp)
                            Text(
                                text = if (isBn) "দিবাভাগ" else "Day Length",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        Text(
                            text = if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFED7AA) // Warm soft peach accent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // THE CURVED WHITE BOTTOM SHEET (Smoothly scrolls up with header)
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = colors.cardBg,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.5f)),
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

                // 3 BIG CIRCULAR ACTION BUTTONS ROW (বয়স গণনা | আজ | বিবিধ) - Clean icons, no extra outer shape, larger size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. বয়স গণনা (Age Calculator)
                    CircleActionButton(
                        label = if (isBn) "বয়স গণনা" else "Age Calc",
                        testTag = "btn_circle_age_calculator",
                        onClick = { onNavigateToAgeCalculator() },
                        icon = Icons.Filled.Calculate,
                        contentDescription = if (isBn) "বয়স গণনা" else "Age Calculator",
                        iconSize = 42.dp
                    )

                    // 2. আজ (Today)
                    CircleActionButton(
                        label = if (isBn) "আজ" else "Today",
                        testTag = "btn_circle_today",
                        onClick = { onNavigateToDateDetail(todayDate) },
                        icon = Icons.Filled.Today,
                        contentDescription = if (isBn) "আজ" else "Today",
                        iconSize = 42.dp
                    )

                    // 3. বিবিধ (Misc / Features)
                    CircleActionButton(
                        label = if (isBn) "বিবিধ" else "Misc",
                        testTag = "btn_circle_misc",
                        onClick = { onNavigateToMisc() },
                        icon = Icons.Filled.Widgets,
                        contentDescription = if (isBn) "বিবিধ" else "Misc",
                        iconSize = 42.dp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // PAIRED CARDS SECTION (জোড়া জোড়া করে কার্ড নিচে নিচে সাজানো)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_cards_grid"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val prayerCalc = remember(todayDate, districtName) {
                        PrayerTimesCalculator.calculate(districtName, java.time.LocalDateTime.now())
                    }

                    // Row 1: নামাজের সময়সূচি + তিথি
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val prayerHeader = if (isBn) "নামাজের সময়সূচি" else "Prayer Times"
                        val prayerTitle = if (isBn) {
                            if (prayerCalc.isFardWaktActive) "${prayerCalc.currentWaktNameBn} ওয়াক্ত" else prayerCalc.currentWaktNameBn
                        } else {
                            if (prayerCalc.isFardWaktActive) "${prayerCalc.currentWaktNameEn} Waqt" else prayerCalc.currentWaktNameEn
                        }
                        val prayerBody = if (isBn) {
                            "পরবর্তী: ${prayerCalc.nextWaktNameBn}\nমাগরিব/ইফতার: ${prayerCalc.iftarTimeBn}\nসেহরি শেষ: ${prayerCalc.sehriTimeBn}"
                        } else {
                            "Next: ${prayerCalc.nextWaktNameEn}\nIftar: ${prayerCalc.iftarTimeEn}\nSehri End: ${prayerCalc.sehriTimeEn}"
                        }
                        val prayerFullDetails = listOf(
                            (if (isBn) "বর্তমান ওয়াক্ত" else "Current Waqt") to "${prayerCalc.currentWaktNameBn} (${prayerCalc.currentWaktNameEn})",
                            (if (isBn) "পরবর্তী ওয়াক্ত" else "Next Waqt") to "${prayerCalc.nextWaktNameBn} (${prayerCalc.nextWaktNameEn})",
                            (if (isBn) "সেহরি শেষ সময়" else "Sehri End") to prayerCalc.sehriTimeBn,
                            (if (isBn) "সূর্যোদয়" else "Sunrise") to prayerCalc.sunriseTimeBn,
                            (if (isBn) "সূর্যাস্ত ও ইফতার" else "Iftar & Maghrib") to prayerCalc.iftarTimeBn,
                            (if (isBn) "তাহাজ্জুদ সময়" else "Tahajjud Time") to prayerCalc.tahajjudTimeBn,
                            (if (isBn) "চাশত ও ইশরাক" else "Chasht / Ishraq") to prayerCalc.chashtTimeBn,
                            (if (isBn) "নির্বাচিত জেলা" else "District") to districtDisplay
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = prayerHeader,
                            title = prayerTitle,
                            body = prayerBody,
                            extraTag = "🕌",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = prayerHeader,
                                    title = prayerTitle,
                                    body = if (isBn) "আজকের নামাজের সঠিক সময়সূচি, বর্তমান ও পরবর্তী ওয়াক্ত এবং সেহরি-ইফতারের পূর্ণ বিবরণ।" else "Authentic prayer times, current and upcoming waqt with Sehri and Iftar schedules.",
                                    extraTag = "🕌",
                                    fullDetails = prayerFullDetails,
                                    primaryActionText = if (isBn) "পূর্ণাঙ্গ সময়সূচি" else "Full Prayer Schedule",
                                    onPrimaryAction = { onNavigateToCalendar(2) }
                                )
                            }
                        )

                        val tithiHeader = if (isBn) "তিথি" else "Tithi"
                        val tithiTitle = if (isBn) tithiInfo.nameBn else tithiInfo.nameEn
                        val tithiBody = if (isBn) tithiInfo.detailsBn else "${tithiInfo.nameEn} (${tithiInfo.pakshaBn})"
                        val tithiFullDetails = listOf(
                            (if (isBn) "বর্তমান তিথি" else "Current Tithi") to tithiInfo.nameBn,
                            (if (isBn) "পক্ষ" else "Paksha") to tithiInfo.pakshaBn,
                            (if (isBn) "পরবর্তী তিথি" else "Next Tithi") to tithiInfo.nextTithiBn,
                            (if (isBn) "চন্দ্রকলা" else "Moon Phase") to "${tithiInfo.moonPhaseIcon} (${tithiInfo.pakshaBn})"
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = tithiHeader,
                            title = tithiTitle,
                            body = tithiBody,
                            extraTag = tithiInfo.moonPhaseIcon,
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = tithiHeader,
                                    title = tithiTitle,
                                    body = tithiInfo.detailsBn,
                                    extraTag = tithiInfo.moonPhaseIcon,
                                    fullDetails = tithiFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )
                    }

                    // Row 2: নক্ষত্র + যোগ
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val nakshatraHeader = if (isBn) "নক্ষত্র" else "Nakshatra"
                        val nakshatraTitle = if (isBn) nakshatraInfo.nameBn else nakshatraInfo.nameEn
                        val nakshatraBody = if (isBn) nakshatraInfo.detailsBn else "${nakshatraInfo.nameEn} Nakshatra"
                        val nakshatraFullDetails = listOf(
                            (if (isBn) "নক্ষত্র" else "Nakshatra") to nakshatraInfo.nameBn,
                            (if (isBn) "ভোগকাল ও বিস্তারিত" else "Duration & Info") to nakshatraInfo.detailsBn
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = nakshatraHeader,
                            title = nakshatraTitle,
                            body = nakshatraBody,
                            extraTag = "✨",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = nakshatraHeader,
                                    title = nakshatraTitle,
                                    body = nakshatraInfo.detailsBn,
                                    extraTag = "✨",
                                    fullDetails = nakshatraFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )

                        val jogHeader = if (isBn) "যোগ" else "Yoga"
                        val jogTitle = if (isBn) jogInfo.nameBn else jogInfo.nameEn
                        val jogBody = if (isBn) jogInfo.detailsBn else "${jogInfo.nameEn} Yoga"
                        val jogFullDetails = listOf(
                            (if (isBn) "যোগের নাম" else "Yoga Name") to jogInfo.nameBn,
                            (if (isBn) "যোগের প্রভাব ও সময়" else "Effects & Duration") to jogInfo.detailsBn
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = jogHeader,
                            title = jogTitle,
                            body = jogBody,
                            extraTag = "🪐",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = jogHeader,
                                    title = jogTitle,
                                    body = jogInfo.detailsBn,
                                    extraTag = "🪐",
                                    fullDetails = jogFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )
                    }

                    // Row 3: করণ + ছুটি ও দিবস
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val koronHeader = if (isBn) "করণ" else "Karana"
                        val koronTitle = if (isBn) koronInfo.nameBn else koronInfo.nameEn
                        val koronBody = if (isBn) koronInfo.detailsBn else "${koronInfo.nameEn} Karana"
                        val koronFullDetails = listOf(
                            (if (isBn) "করণের নাম" else "Karana Name") to koronInfo.nameBn,
                            (if (isBn) "করণের বৈশিষ্ট্য ও সময়" else "Characteristics & Time") to koronInfo.detailsBn
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = koronHeader,
                            title = koronTitle,
                            body = koronBody,
                            extraTag = "⚡",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = koronHeader,
                                    title = koronTitle,
                                    body = koronInfo.detailsBn,
                                    extraTag = "⚡",
                                    fullDetails = koronFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )

                        val holidayHeader = if (isBn) "ছুটি ও দিবস" else "Holidays"
                        val holidayTitle = if (isBn) {
                            todayHoliday?.nameBn ?: "ছুটি নেই"
                        } else {
                            todayHoliday?.nameEn ?: "No Holiday"
                        }
                        val holidayBody = if (isBn) {
                            if (todayHoliday != null) {
                                todayHoliday.nameBn
                            } else {
                                val next = upcomingHolidays.firstOrNull()
                                if (next != null) "আসন্ন: ${next.second.nameBn}" else "কোনো ছুটি নেই"
                            }
                        } else {
                            if (todayHoliday != null) {
                                todayHoliday.nameEn
                            } else {
                                val next = upcomingHolidays.firstOrNull()
                                if (next != null) "Upcoming: ${next.second.nameEn}" else "No holidays"
                            }
                        }
                        val holidayFullDetails = buildList<Pair<String, String>> {
                            add((if (isBn) "আজকের ছুটির অবস্থা" else "Today's Status") to holidayTitle)
                            if (todayHoliday != null) {
                                add((if (isBn) "ছুটির বিবরণ" else "Holiday") to todayHoliday.nameBn)
                            }
                            if (upcomingHolidays.isNotEmpty()) {
                                add(
                                    (if (isBn) "আসন্ন সরকারি ছুটিসমূহ" else "Upcoming Holidays") to
                                        upcomingHolidays.joinToString("\n") { (d, h) ->
                                            val bDay = d.dayOfMonth.toString().toBnDigits()
                                            val bMonth = bengaliMonths.getOrElse(d.monthValue - 1) { "" }
                                            val bWk = bengaliWeekdays.getOrElse(d.dayOfWeek.value - 1) { "" }
                                            "• ${h.nameBn} - $bDay $bMonth ($bWk)"
                                        }
                                )
                            }
                        }
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = holidayHeader,
                            title = holidayTitle,
                            body = holidayBody,
                            extraTag = "🇧🇩",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = holidayHeader,
                                    title = holidayTitle,
                                    body = holidayBody,
                                    extraTag = "🇧🇩",
                                    fullDetails = holidayFullDetails,
                                    primaryActionText = if (isBn) "ছুটির ক্যালেন্ডার" else "Holiday Calendar",
                                    onPrimaryAction = { onNavigateToCalendar(0) }
                                )
                            }
                        )
                    }

                    // Row 4: রাশিফল + সূর্য ও চন্দ্র
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val firstRashi = horoscopes.firstOrNull()
                        val rashiSummary = if (isBn) {
                            if (firstRashi != null) {
                                "${firstRashi.signBn} রাশি: ${firstRashi.predictionBn}"
                            } else {
                                "১২ রাশির দৈনিক শুভ সংখ্যা, শুভ রঙ ও ভাগ্যফল।"
                            }
                        } else {
                            "Daily 12 Zodiac horoscopes, lucky numbers & predictions."
                        }
                        val rashiFullDetails = horoscopes.map { h ->
                            "${h.signBn} (${h.symbol})" to "${h.predictionBn}\nশুভ সংখ্যা: ${h.luckyNumberBn} | শুভ রং: ${h.luckyColor}"
                        }
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = if (isBn) "রাশিফল" else "Horoscope",
                            title = if (isBn) "১২ রাশিফল" else "12 Horoscopes",
                            body = rashiSummary,
                            extraTag = "🔮",
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = if (isBn) "১২ রাশিফল" else "Horoscopes",
                                    title = if (isBn) "দৈনিক ১২ রাশির ভাগ্যফল" else "Daily 12 Zodiac Horoscopes",
                                    body = if (isBn) "আজকের দিনে সকল রাশির শুভ সংখ্যা, শুভ রঙ ও দৈনিক পূর্বাভাস।" else "Today's lucky numbers, colors and daily forecasts.",
                                    extraTag = "🔮",
                                    fullDetails = rashiFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )

                        val sunMoonTitle = if (isBn) "দিবাভাগ: ${sunTimes.dayDurationBn}" else "Day Length: ${sunTimes.dayDurationEn}"
                        val sunMoonBody = if (isBn) {
                            "সূর্যোদয়: ${sunTimes.sunriseTime}\nসূর্যাস্ত: ${sunTimes.sunsetTime}\nজেলা: $districtDisplay"
                        } else {
                            "Sunrise: ${sunTimes.sunriseEn}\nSunset: ${sunTimes.sunsetEn}\nDistrict: $districtDisplay"
                        }
                        val sunMoonFullDetails = listOf(
                            (if (isBn) "সূর্যোদয়" else "Sunrise") to sunTimes.sunriseTime,
                            (if (isBn) "সূর্যাস্ত" else "Sunset") to sunTimes.sunsetTime,
                            (if (isBn) "দিবাভাগ (দিনের মোট দৈর্ঘ্য)" else "Day Length") to sunTimes.dayDurationBn,
                            (if (isBn) "নির্বাচিত জেলা" else "Selected District") to districtDisplay
                        )
                        GridDetailCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = if (isBn) "সূর্য ও চন্দ্র" else "Sun & Moon",
                            title = sunMoonTitle,
                            body = sunMoonBody,
                            customIcon = { RealisticSunMoonBadge(size = 32.dp) },
                            onClick = {
                                selectedModalCard = CardModalData(
                                    header = if (isBn) "সূর্য ও চন্দ্র" else "Sun & Moon",
                                    title = sunMoonTitle,
                                    body = sunMoonBody,
                                    extraTag = "🌞 🌕",
                                    fullDetails = sunMoonFullDetails,
                                    primaryActionText = if (isBn) "আজকের দিনপঞ্জি" else "View Date Detail",
                                    onPrimaryAction = { onNavigateToDateDetail(todayDate) }
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    // Animated 100% Full-Screen Zoom Modal with smooth edge-to-edge layout
    // Directly rendered in full screen Box without any Dialog constraints, letterboxing, or margins
    if (selectedModalCard != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.screenBg)
                .zIndex(999f)
        ) {
            CardDetailZoomModal(
                data = selectedModalCard!!,
                onDismiss = { selectedModalCard = null }
            )
        }
    }
}
}

/**
 * Renders the circular green action button with elevated drop shadow and bold label below.
 * Displays the main icon directly without any extra shapes or corner brackets, with a prominent size.
 */
@Composable
private fun CircleActionButton(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 42.dp
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val iconBg = if (isDark) colors.green.copy(alpha = 0.18f) else colors.greenPillBg
    val iconBorder = if (isDark) colors.green.copy(alpha = 0.38f) else colors.green.copy(alpha = 0.25f)
    val iconTint = colors.green

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            color = iconBg,
            shadowElevation = 0.dp,
            modifier = Modifier.size(76.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            softWrap = true,
            modifier = Modifier.widthIn(max = 84.dp)
        )
    }
}

/**
 * Renders the compact paired card for the 2-column grid layout on HomeScreen.
 */
@Composable
private fun GridDetailCard(
    header: String,
    title: String,
    body: String,
    extraTag: String = "",
    customIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (colors.isDark) Color(0xFF242724) else Color(0xFFF2F7F4)
        ),
        border = BorderStroke(
            1.dp,
            if (colors.isDark) Color(0xFF383E38) else Color(0xFFD6E4DB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.green.copy(alpha = if (colors.isDark) 0.25f else 0.12f)
                ) {
                    Text(
                        text = header,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (customIcon != null) {
                    customIcon()
                } else if (extraTag.isNotEmpty()) {
                    Text(
                        text = extraTag,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Text(
                text = body,
                fontSize = 13.sp,
                color = colors.textSecondary,
                lineHeight = 18.5.sp
            )
        }
    }
}

/**
 * Zoom modal popup that smoothly scales in when any card is clicked,
 * displaying full information without any cut-off and an 'X' close button.
 */
@Composable
private fun CardDetailZoomModal(
    data: CardModalData,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()

    // Support device back button to close full screen modal
    androidx.activity.compose.BackHandler(enabled = true) {
        onDismiss()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_screen_card_modal"),
        color = colors.screenBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Full-screen Top App Bar (no top-left/right icons, clean centered header)
            Surface(
                color = colors.headerBg,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (colors.isDark) Color(0xFF421D1D) else Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = data.header,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (colors.isDark) Color(0xFFFF8A80) else Color(0xFFD32F2F),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Scrollable Content Area taking full screen
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = data.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    lineHeight = 26.sp
                )

                HorizontalDivider(color = colors.divider, thickness = 1.dp)

                // Show details cleanly once without repeating duplicate texts
                if (data.fullDetails.isNotEmpty()) {
                    Text(
                        text = "বিস্তারিত বিবরণ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green
                    )

                    data.fullDetails.forEach { (label, value) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = value,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.sp,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                } else if (data.body.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = data.body,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Bottom Action Bar with a single clean Close Button (Red background)
            Surface(
                color = colors.headerBg,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White
                        )
                    ) {
                        Text("বন্ধ করুন", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                lineHeight = 22.sp,
                softWrap = true
            )

            Text(
                text = body,
                fontSize = 13.sp,
                color = colors.textSecondary,
                lineHeight = 19.sp,
                softWrap = true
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

