package com.example.baenhi.presentation.home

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
import androidx.compose.foundation.border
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
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.baenhi.R
import com.example.baenhi.presentation.common.AppCard
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.presentation.common.DialogDetailRow
import com.example.baenhi.presentation.common.EmptyState
import com.example.baenhi.presentation.common.HeroMetric
import com.example.baenhi.presentation.common.entrance
import com.example.baenhi.presentation.common.QuickAction
import com.example.baenhi.presentation.common.SectionHeader
import com.example.baenhi.presentation.common.StatCard
import com.example.baenhi.presentation.common.RealisticSunriseIcon
import com.example.baenhi.presentation.common.RealisticSunsetIcon
import com.example.baenhi.presentation.common.RealisticSunMoonBadge
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.ui.theme.AccentColors
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.widget.CalendarAppWidgetProvider
import com.example.baenhi.ui.theme.Palette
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
    onNavigateToAgeCalculator: () -> Unit,
    onNavigateToSettings: (section: String) -> Unit,
    onNavigateToDateDetail: (LocalDate) -> Unit = {},
    onNavigateToPrayer: () -> Unit = {},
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
    val todayHoliday = unified.holidays.firstOrNull()
    val adjustment = uiState.settings.hijriAdjustment
    val upcomingHolidays by produceState<List<Pair<LocalDate, com.example.baenhi.domain.calendar.Holiday>>>(emptyList(), todayDate, adjustment) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            BangladeshHolidays.upcoming(todayDate, adjustment)
        }
    }
    val now by com.example.baenhi.presentation.common.visibleClock()
    LaunchedEffect(now.toLocalDate()) { viewModel.refreshToday() }
    // Internet prayer-time auto-sync (once per district/day).
    LaunchedEffect(districtName, todayDate) {
        com.example.baenhi.domain.prayer.OnlinePrayerTimesRepository.sync(districtName, todayDate)
    }

    var showDistrictDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showPanjika by remember { mutableStateOf(false) }
    var panjikaListKind by remember { mutableStateOf<com.example.baenhi.presentation.panjika.PanjikaListKind?>(null) }
    var selectedModalCard by remember { mutableStateOf<CardModalData?>(null) }

    DisposableEffect(selectedModalCard != null) {
        onModalStateChanged(selectedModalCard != null)
        onDispose { onModalStateChanged(false) }
    }

    // District Selector Dialog
    if (showDistrictDialog) {
        com.example.baenhi.presentation.common.DistrictPicker(districtName, isBn, { showDistrictDialog = false }, viewModel::setDistrict)
    }

    // About modal uses the shared dialog shell
    if (showPanjika) {
        com.example.baenhi.presentation.panjika.PanjikaDetailDialog(
            districtName = uiState.settings.district,
            onDismiss = { showPanjika = false }
        )
    }
    panjikaListKind?.let { kind ->
        com.example.baenhi.presentation.panjika.PanjikaListsDialog(
            kind = kind,
            isBn = isBn,
            hijriAdjustment = uiState.settings.hijriAdjustment,
            onDismiss = { panjikaListKind = null }
        )
    }
    if (showNotifications) {
        NotificationCenterDialog(
            isBn = isBn,
            district = uiState.settings.district,
            hijriAdjustment = uiState.settings.hijriAdjustment,
            onDismiss = { showNotifications = false }
        )
    }
    AppDialog(
        visible = showAboutDialog,
        onDismissRequest = { showAboutDialog = false },
        title = if (isBn) "বাংলা ক্যালেন্ডার" else "Baenhi Calendar",
        subtitle = "Baenhi v${com.example.baenhi.BuildConfig.VERSION_NAME}",
        badge = if (isBn) "অ্যাপ সম্পর্কে" else "About",
        style = AppDialogStyle.Alert
    ) {
        Text(
            if (isBn) "নির্ভুল ও পূর্ণাঙ্গ বাংলা পঞ্জিকা, বঙ্গাব্দ, হিজরি সন, সরকারি ছুটির তালিকা, তিথি, নক্ষত্র এবং সূর্যোদয়-সূর্যাস্তের সময়সূচি।"
            else "Complete Bangla panjika with Bangabda, Hijri, public holidays, tithi, nakshatra and sunrise/sunset times.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )
        Text(
            if (isBn) "ডেভেলপার: masudibnbelat@gmail.com" else "Developer: masudibnbelat@gmail.com",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.primary
        )
        Text(
            if (isBn) "কিছু ধর্মগ্রন্থ ও অডিওর জন্য ইন্টারনেট প্রয়োজন।" else "Some scriptures and audio need internet.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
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

    val scrollState = rememberScrollState()
    var homeShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { homeShown = true }
    val homeProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (homeShown) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(450),
        label = "homeEntrance"
    )
    Box(modifier = modifier.fillMaxSize().background(colors.screenBg)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .graphicsLayer {
                    alpha = homeProgress
                    translationY = (1f - homeProgress) * 36f
                }
                .testTag("home_screen_container")
        ) {
            androidx.compose.foundation.layout.Box(
                Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter
            ) {
                Column(Modifier.widthIn(max = rememberAppDimens().contentMaxWidth).fillMaxWidth()) {
            // Header: logo tile + title/date, district pill on the right.
            // (The old share button beside the location is gone.)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = rememberAppDimens().screenGutter, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.settings.logoVariant == "black") androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(44.dp).clickable { showAboutDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(if (uiState.settings.logoVariant == "black") R.drawable.ic_app_logo_black else R.drawable.ic_app_logo),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).clickable { showAboutDialog = true }) {
                    Text(
                        if (isBn) "বাংলা ক্যালেন্ডার" else "Baenhi",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    Text(
                        gregorianDisplay,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                }
                val badgeCount = remember(uiState.settings.hijriAdjustment) {
                    val today = java.time.LocalDate.now()
                    com.example.baenhi.domain.calendar.UpcomingEvents
                        .build(today, uiState.settings.hijriAdjustment, daysAhead = 0).count { it.date == today }
                }
                NotificationBell(badgeCount = badgeCount) { showNotifications = true }
            }
            // Hero: flat card, thin red gradient line on top, season pill,
            // big Bangla date, then sunrise/sunset/day-length metrics.
            Box(
                Modifier.entrance(0).padding(horizontal = rememberAppDimens().screenGutter).fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            if (colors.isDark)
                                listOf(Palette.HeroRedDarkTop, Palette.HeroRedDarkBottom)
                            else
                                listOf(Palette.HeroRedLightTop, Palette.HeroRedLightBottom)
                        )
                    )
                    .border(1.dp, colors.primary.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .clickable { onNavigateToDateDetail(todayDate) }
            ) {
                Box(
                    Modifier.fillMaxWidth().height(3.dp)
                        .background(Brush.horizontalGradient(colors.headerGradientColors))
                )
                // Big sun by day, big moon by night (2026-12-18), based on
                // the district's actual sunrise/sunset, top-end of hero.
                val isDaytime = run {
                    fun toMinutes(t: String): Int {
                        val parts = t.trim().split(" ")
                        val hm = parts[0].split(":")
                        var h = hm[0].toIntOrNull() ?: 6
                        val m = hm.getOrNull(1)?.toIntOrNull() ?: 0
                        if (parts.getOrNull(1) == "PM" && h != 12) h += 12
                        if (parts.getOrNull(1) == "AM" && h == 12) h = 0
                        return h * 60 + m
                    }
                    val nowMinutes = now.hour * 60 + now.minute
                    nowMinutes in toMinutes(sunTimes.sunriseEn) until toMinutes(sunTimes.sunsetEn)
                }
                val floatTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "sunMoonFloat")
                val floatOffset by floatTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 10f,
                    animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                        animation = androidx.compose.animation.core.tween(2200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                        repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                    ),
                    label = "floatOffset"
                )
                Text(
                    text = if (isDaytime) "🌞" else "🌙",
                    fontSize = 130.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 10.dp)
                        .graphicsLayer {
                            translationY = floatOffset
                            alpha = 0.45f
                        }
                )
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                        Text(
                            seasonDisplay,
                            Modifier.testTag("home_top_season").padding(horizontal = 10.dp, vertical = 4.dp),
                            color = colors.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "$banglaDayDisplay $banglaMonthDisplay",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        if (isBn) "$banglaYearDisplay বঙ্গাব্দ" else "$banglaYearDisplay BS",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (isBn) "$gDayBn $gMonthBn $gYearBn" else englishDateStr,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    // Weekday alone on its own line, very big (2026-12-18)
                    Text(
                        if (isBn) gWeekdayBn else englishWeekday,
                        color = colors.primary,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(hijriDisplay, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = colors.divider)
                    // Two per row so fonts fit properly (2026-12-18).
                    Row(Modifier.fillMaxWidth()) {
                        HeroMetric(if (isBn) "সূর্যোদয়" else "Sunrise", if (isBn) sunTimes.sunriseTime else sunTimes.sunriseEn) { RealisticSunriseIcon(size = 20.dp) }
                        HeroMetric(if (isBn) "সূর্যাস্ত" else "Sunset", if (isBn) sunTimes.sunsetTime else sunTimes.sunsetEn) { RealisticSunsetIcon(size = 20.dp) }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth()) {
                        HeroMetric(if (isBn) "দিবাভাগ" else "Day length", if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = colors.primary)
                        }
                        HeroMetric(if (isBn) "রাত্রিভাগ" else "Night length", if (isBn) sunTimes.nightDurationBn else sunTimes.nightDurationEn) {
                            Icon(Icons.Outlined.NightsStay, null, Modifier.size(18.dp), tint = colors.primary)
                        }
                    }
                }
            }
            Row(Modifier.entrance(1).fillMaxWidth().padding(horizontal = rememberAppDimens().screenGutter - 4.dp, vertical = 16.dp)) {
                QuickAction(if (isBn) "বয়স গণনা" else "Age", Icons.Outlined.Cake, testTag = "btn_circle_age_calculator", onClick = onNavigateToAgeCalculator)
                QuickAction(if (isBn) "আজ" else "Today", Icons.Outlined.Today, testTag = "btn_circle_today", onClick = { onNavigateToDateDetail(todayDate) })
                QuickAction(if (isBn) "নামাজ" else "Prayer", Icons.Outlined.Schedule, testTag = "btn_quick_prayer", onClick = onNavigateToPrayer)
                QuickAction(if (isBn) "বিবিধ" else "More", Icons.Outlined.Widgets, testTag = "btn_circle_misc", onClick = onNavigateToMisc)
            }
            if (uiState.todayEvents.isNotEmpty()) {
                AppCard(
                    onClick = { onNavigateToDateDetail(todayDate) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = rememberAppDimens().screenGutter),
                    containerColor = colors.primaryPillBg,
                    bordered = false
                ) {
                    val count = uiState.todayEvents.size.toString()
                    Text(
                        if (isBn) "আজকের ইভেন্ট · ${count.toBnDigits()}" else "Today’s events · $count",
                        color = colors.primary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold
                    )
                    uiState.todayEvents.take(3).forEach { event ->
                        Text(
                            "${event.timeString}  ${event.title}".trim(),
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2
                        )
                    }
                }
            }
            HomePanjikaSections(
                isBn = isBn,
                district = uiState.settings.district,
                hijriAdjustment = uiState.settings.hijriAdjustment,
                onOpenPanjika = { showPanjika = true },
                onOpenList = { kind -> panjikaListKind = kind }
            )
            SectionHeader(
                title = if (isBn) "এক নজরে" else "At a glance",
                modifier = Modifier.entrance(2).padding(horizontal = rememberAppDimens().screenGutter)
            ) {
                TextButton(onClick = { onNavigateToCalendar(2) }) { Text(if (isBn) "ইংরেজি পঞ্জিকা" else "Gregorian") }
            }
            Box(Modifier.entrance(3).padding(bottom = 22.dp)) {
                Column {
                // PAIRED CARDS SECTION (জোড়া জোড়া করে কার্ড নিচে নিচে সাজানো)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = rememberAppDimens().screenGutter)
                        .testTag("home_cards_grid"),
                    verticalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
                ) {
                    val prayerCalc = remember(now, districtName) {
                        PrayerTimesCalculator.calculate(districtName, now)
                    }

                    // Row 1: নামাজের সময়সূচি + তিথি
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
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
                        StatCard(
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
                                    onPrimaryAction = onNavigateToPrayer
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
                        StatCard(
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
                        horizontalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
                    ) {
                        val nakshatraHeader = if (isBn) "নক্ষত্র" else "Nakshatra"
                        val nakshatraTitle = if (isBn) nakshatraInfo.nameBn else nakshatraInfo.nameEn
                        val nakshatraBody = if (isBn) nakshatraInfo.detailsBn else "${nakshatraInfo.nameEn} Nakshatra"
                        val nakshatraFullDetails = listOf(
                            (if (isBn) "নক্ষত্র" else "Nakshatra") to nakshatraInfo.nameBn,
                            (if (isBn) "ভোগকাল ও বিস্তারিত" else "Duration & Info") to nakshatraInfo.detailsBn
                        )
                        StatCard(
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
                        StatCard(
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
                        horizontalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
                    ) {
                        val koronHeader = if (isBn) "করণ" else "Karana"
                        val koronTitle = if (isBn) koronInfo.nameBn else koronInfo.nameEn
                        val koronBody = if (isBn) koronInfo.detailsBn else "${koronInfo.nameEn} Karana"
                        val koronFullDetails = listOf(
                            (if (isBn) "করণের নাম" else "Karana Name") to koronInfo.nameBn,
                            (if (isBn) "করণের বৈশিষ্ট্য ও সময়" else "Characteristics & Time") to koronInfo.detailsBn
                        )
                        StatCard(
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
                        StatCard(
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
                        horizontalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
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
                        StatCard(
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
                            (if (isBn) "সূর্যোদয়" else "Sunrise") to if (isBn) sunTimes.sunriseTime else sunTimes.sunriseEn,
                            (if (isBn) "সূর্যাস্ত" else "Sunset") to if (isBn) sunTimes.sunsetTime else sunTimes.sunsetEn,
                            (if (isBn) "দিবাভাগ (দিনের মোট দৈর্ঘ্য)" else "Day Length") to if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn,
                            (if (isBn) "রাত্রিভাগ (রাতের মোট দৈর্ঘ্য)" else "Night Length") to if (isBn) sunTimes.nightDurationBn else sunTimes.nightDurationEn,
                            (if (isBn) "নির্বাচিত জেলা" else "Selected District") to districtDisplay
                        )
                        StatCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            header = if (isBn) "সূর্য ও চন্দ্র" else "Sun & Moon",
                            title = sunMoonTitle,
                            body = sunMoonBody,
                            artwork = { RealisticSunMoonBadge(size = 32.dp) },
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
 * Card detail modal built on the shared [AppDialog] shell so every modal in the app
 * has identical headers, spacing and action buttons.
 */
@Composable
private fun CardDetailZoomModal(
    data: CardModalData,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val isBn = LocalUserSettings.current.appLanguage != "en"
    androidx.activity.compose.BackHandler(enabled = true) { onDismiss() }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = data.header,
        subtitle = data.title,
        badge = data.extraTag.ifBlank { null },
        // Bottom sheet sized to its data — rises from below,
        // no empty space (2026-12-18).
        style = AppDialogStyle.Centered,
        leadingBack = true,
        testTag = "full_screen_card_modal"
        // No bottom buttons (2026-12-18): X, back, outside tap and
        // drag-down already close this modal.
    ) {
        Text(
            text = data.title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        HorizontalDivider(color = colors.divider)
        if (data.fullDetails.isNotEmpty()) {
            Text(
                text = if (isBn) "বিস্তারিত বিবরণ" else "Details",
                style = MaterialTheme.typography.titleSmall,
                color = colors.primary
            )
            data.fullDetails.forEach { (label, value) -> DialogDetailRow(label, value) }
        } else if (data.body.isNotBlank()) {
            AppCard(bordered = true) {
                Text(
                    text = data.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary
                )
            }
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
        color = AccentColors.onGradient.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, AccentColors.onGradient.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "লাইভ সময়",
                tint = AccentColors.onGradient,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$timeBn $amPmBn",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = AccentColors.onGradient
            )
        }
    }
}

