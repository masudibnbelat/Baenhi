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
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.presentation.common.AppCard
import com.example.baenhi.presentation.common.AppPill
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogDetailRow
import com.example.baenhi.presentation.common.EmptyState
import com.example.baenhi.presentation.common.HeroMetric
import com.example.baenhi.presentation.common.entrance
import com.example.baenhi.presentation.common.SectionHeader
import com.example.baenhi.presentation.common.StatCard
import com.example.baenhi.presentation.common.RealisticSunriseIcon
import com.example.baenhi.presentation.common.RealisticSunsetIcon
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.widget.CalendarAppWidgetProvider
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

/**
 * Non-clickable twin of [StatCard] for cards whose visible content is
 * already complete (নামাজের সময়সূচি, তিথি, নক্ষত্র, যোগ, করণ,
 * ছুটি ও দিবস): no modal/page, no
 * ripple/press-scale and no chevron/expand affordance, exactly like the
 * সূর্য ও চন্দ্র card. Layout, pill, artwork/watermark and typography match
 * StatCard; cards stack in a single full-width column, and title/body
 * wrap fully so nothing clips on narrow screens or at large font scales.
 */
@Composable
private fun InfoStatCard(
    header: String,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    extraTag: String? = null
) {
    val colors = rememberAppColors()
    AppCard(
        modifier = modifier,
        onClick = null,
        contentPadding = rememberAppDimens().cardPaddingCompact
    ) {
        Box(Modifier.fillMaxWidth()) {
            // Emoji only as a big faint background watermark, clipped
            // at the bottom-right — no small side duplicate, so the
            // text keeps the full card width.
            if (!extraTag.isNullOrEmpty()) {
                Text(
                    text = extraTag,
                    fontSize = 150.sp,
                    // Colour emoji ignore text-colour alpha, so fade
                    // the whole layer instead or it stays invisible/
                    // full-strength depending on the glyph.
                    modifier = Modifier
                        .matchParentSize()
                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                        .offset(x = 18.dp, y = 22.dp)
                        .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppPill(header)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = title,
                    style = AppTextStyles.cardTitle(),
                    color = colors.textPrimary,
                    softWrap = true
                )
                Text(
                    text = body,
                    // Wider line spacing for the full-width single-column
                    // cards, where detail lines run long.
                    style = AppTextStyles.cardBody().copy(lineHeight = 22.sp),
                    color = colors.textSecondary,
                    softWrap = true
                )
            }
        }
    }
}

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
    var panjikaInitialTab by remember { mutableStateOf<com.example.baenhi.presentation.panjika.TithiEclipseTab?>(null) }
    var selectedModalCard by remember { mutableStateOf<CardModalData?>(null) }

    // System-back safety net for every modal opened from Home.
    // Registered before all of them below, so dispatcher LIFO order
    // gives each dialog's own (animated) close first — including
    // nested pages like wedding month/category inside the panjika
    // page — and this only fires if a dialog handler is absent.
    // It closes exactly one, topmost-first (reverse composition
    // order), flipping that state false/null so reopening works;
    // with nothing open it is disabled and back leaves Home as usual.
    BackHandler(
        enabled = selectedModalCard != null || showAboutDialog || showNotifications ||
            panjikaListKind != null || showPanjika || showDistrictDialog
    ) {
        when {
            selectedModalCard != null -> selectedModalCard = null
            showAboutDialog -> showAboutDialog = false
            showNotifications -> showNotifications = false
            panjikaListKind != null -> {
                panjikaListKind = null
                panjikaInitialTab = null
            }
            showPanjika -> showPanjika = false
            showDistrictDialog -> showDistrictDialog = false
        }
    }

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
            // Reset both on dismiss: no stale kind/tab on reopen.
            onDismiss = {
                panjikaListKind = null
                panjikaInitialTab = null
            },
            initialTab = panjikaInitialTab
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
    // The hero gradient runs edge-to-edge behind the status bar, so
    // while it is at the top the status icons must be light; once the
    // user scrolls past it they return to the theme's normal polarity.
    val heroAtTop = scrollState.value < 320
    val homeView = LocalView.current
    if (!homeView.isInEditMode) {
        SideEffect {
            val window = (homeView.context as? android.app.Activity)?.window
            if (window != null) {
                androidx.core.view.WindowCompat.getInsetsController(window, homeView)
                    .isAppearanceLightStatusBars = if (heroAtTop) false else !colors.isDark
            }
        }
        DisposableEffect(colors.isDark) {
            onDispose {
                val window = (homeView.context as? android.app.Activity)?.window
                if (window != null) {
                    androidx.core.view.WindowCompat.getInsetsController(window, homeView)
                        .isAppearanceLightStatusBars = !colors.isDark
                }
            }
        }
    }
    Box(modifier = modifier.fillMaxSize().background(colors.screenBg)) {
        Column(
            Modifier
                .fillMaxSize()
                // No statusBarsPadding here: the gradient hero section
                // below starts at the very top of the screen (behind
                // the status bar) and applies the inset itself, so no
                // white/screenBg strip sits above it.
                .verticalScroll(scrollState)
                .graphicsLayer {
                    alpha = homeProgress
                    translationY = (1f - homeProgress) * 36f
                }
                .testTag("home_screen_container")
        ) {
            // Hero section: ONE full-width gradient from the very top of
            // the screen (behind the status bar and the header row) down
            // through the hero content to the big layered wave. The
            // background is full-bleed; the content column inside keeps
            // the tablet width cap and applies the status-bar inset.
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(colors.heroGradientColors)),
                contentAlignment = Alignment.TopCenter
            ) {
                // Full width so the wave spans the whole gradient even
                // on tablets; header/hero content cap themselves below.
                Column(
                    Modifier.fillMaxWidth()
                        .statusBarsPadding()
                ) {
            // Header on the gradient: logo tile + title/date in on-hero
            // colours, bell in a translucent circle.
            // (The old share button beside the location is gone.)
            Row(
                Modifier.align(Alignment.CenterHorizontally)
                    .widthIn(max = rememberAppDimens().contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = rememberAppDimens().screenGutter, vertical = 10.dp),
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
                        color = colors.onHeroPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    Text(
                        gregorianDisplay,
                        color = colors.onHeroSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                }
                val badgeCount = remember(uiState.settings.hijriAdjustment) {
                    val today = java.time.LocalDate.now()
                    com.example.baenhi.domain.calendar.UpcomingEvents
                        .build(today, uiState.settings.hijriAdjustment, daysAhead = 0).count { it.date == today }
                }
                NotificationBell(badgeCount = badgeCount, onHero = true) { showNotifications = true }
            }
            // Hero content on the section gradient above (deep at the
            // top, lightening downwards, all colours from theme
            // variables), ending in a big three-layer wave, with the
            // season pill, big Bangla date and sunrise/sunset/day-length
            // metrics on top of it. Content width is capped/centred by
            // the parent column on tablets; the wave height adapts to
            // the available width.
            BoxWithConstraints(
                Modifier.entrance(0).fillMaxWidth()
                    .clickable { onNavigateToDateDetail(todayDate) }
            ) {
                val heroDimens = rememberAppDimens()
                // Big, pronounced waves by request (আরও বেশি ঢেউ, বড়):
                // much taller than the old 44–72dp single swell.
                val waveHeight = when {
                    maxWidth < 360.dp -> 78.dp
                    maxWidth > 600.dp -> 118.dp
                    else -> 96.dp
                }
                // Three layered waves along the bottom edge, each with
                // two crests and smooth S-curve beziers, phase-shifted
                // against each other: two translucent on-hero layers
                // above a screen-background front wave, so the gradient
                // melts into the page below in deep rolling swells.
                Canvas(
                    Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(waveHeight)
                ) {
                    val w = size.width
                    val h = size.height
                    // One smooth wave through crest/trough points
                    // (x, y as fractions of width/height); horizontal
                    // control points at each segment midpoint keep the
                    // joins tangent-smooth with no kinks.
                    fun wavePath(points: List<Pair<Float, Float>>): Path = Path().apply {
                        moveTo(points.first().first * w, points.first().second * h)
                        for (i in 1 until points.size) {
                            val (x1, y1) = points[i - 1]
                            val (x2, y2) = points[i]
                            val midX = (x1 + x2) / 2f * w
                            cubicTo(midX, y1 * h, midX, y2 * h, x2 * w, y2 * h)
                        }
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    // Back swell: highest crests, faintest.
                    drawPath(
                        wavePath(
                            listOf(
                                0f to 0.52f, 0.20f to 0.10f, 0.42f to 0.58f,
                                0.64f to 0.16f, 0.84f to 0.54f, 1f to 0.34f
                            )
                        ),
                        color = colors.onHeroPrimary.copy(alpha = 0.14f)
                    )
                    // Middle swell: phase-shifted, a little stronger.
                    drawPath(
                        wavePath(
                            listOf(
                                0f to 0.70f, 0.24f to 0.34f, 0.48f to 0.78f,
                                0.72f to 0.40f, 0.90f to 0.72f, 1f to 0.56f
                            )
                        ),
                        color = colors.onHeroPrimary.copy(alpha = 0.24f)
                    )
                    // Front wave in the page background colour.
                    drawPath(
                        wavePath(
                            listOf(
                                0f to 0.88f, 0.26f to 0.54f, 0.52f to 0.94f,
                                0.76f to 0.60f, 0.92f to 0.86f, 1f to 0.74f
                            )
                        ),
                        color = colors.screenBg
                    )
                }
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
                    fontSize = if (maxWidth < 360.dp) 96.sp else 130.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = heroDimens.screenGutter)
                        .graphicsLayer {
                            translationY = floatOffset
                            alpha = 0.45f
                        }
                )
                Column(
                    Modifier.align(Alignment.TopCenter)
                        .widthIn(max = heroDimens.contentMaxWidth)
                        .fillMaxWidth().padding(
                        start = heroDimens.screenGutter,
                        end = heroDimens.screenGutter,
                        top = 14.dp,
                        // Keep the metrics clear of the front wave's
                        // crests (they peak at ~46% of the wave height)
                        // without leaving a tall empty gradient band.
                        bottom = waveHeight * 0.82f + 12.dp
                    )
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.onHeroPrimary.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, colors.onHeroPrimary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            seasonDisplay,
                            Modifier.testTag("home_top_season").padding(horizontal = 10.dp, vertical = 4.dp),
                            color = colors.onHeroPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            softWrap = true
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "$banglaDayDisplay $banglaMonthDisplay",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onHeroPrimary,
                        softWrap = true
                    )
                    Text(
                        if (isBn) "$banglaYearDisplay বঙ্গাব্দ" else "$banglaYearDisplay BS",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onHeroSecondary,
                        softWrap = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (isBn) "$gDayBn $gMonthBn $gYearBn" else englishDateStr,
                        color = colors.onHeroPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        softWrap = true
                    )
                    // Weekday alone on its own line, very big (2026-12-18)
                    Text(
                        if (isBn) gWeekdayBn else englishWeekday,
                        color = colors.onHeroPrimary,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        softWrap = true
                    )
                    Text(
                        hijriDisplay,
                        color = colors.onHeroSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        softWrap = true
                    )
                    HorizontalDivider(
                        Modifier.padding(vertical = 14.dp),
                        color = colors.onHeroPrimary.copy(alpha = 0.35f)
                    )
                    // Two per row so fonts fit properly (2026-12-18).
                    Row(Modifier.fillMaxWidth()) {
                        HeroMetric(
                            if (isBn) "সূর্যোদয়" else "Sunrise",
                            if (isBn) sunTimes.sunriseTime else sunTimes.sunriseEn,
                            labelColor = colors.onHeroSecondary,
                            valueColor = colors.onHeroPrimary
                        ) { RealisticSunriseIcon(size = 20.dp) }
                        HeroMetric(
                            if (isBn) "সূর্যাস্ত" else "Sunset",
                            if (isBn) sunTimes.sunsetTime else sunTimes.sunsetEn,
                            labelColor = colors.onHeroSecondary,
                            valueColor = colors.onHeroPrimary
                        ) { RealisticSunsetIcon(size = 20.dp) }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth()) {
                        HeroMetric(
                            if (isBn) "দিবাভাগ" else "Day length",
                            if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn,
                            labelColor = colors.onHeroSecondary,
                            valueColor = colors.onHeroPrimary
                        ) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = colors.onHeroPrimary)
                        }
                        HeroMetric(
                            if (isBn) "রাত্রিভাগ" else "Night length",
                            if (isBn) sunTimes.nightDurationBn else sunTimes.nightDurationEn,
                            labelColor = colors.onHeroSecondary,
                            valueColor = colors.onHeroPrimary
                        ) {
                            Icon(Icons.Outlined.NightsStay, null, Modifier.size(18.dp), tint = colors.onHeroPrimary)
                        }
                    }
                }
            }
                } // capped content column inside the gradient
            } // full-width gradient hero section
            // Everything below the wave: normal page background, same
            // tablet width cap as before.
            Box(
                Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter
            ) {
                Column(Modifier.widthIn(max = rememberAppDimens().contentMaxWidth).fillMaxWidth()) {
            // Quick-action row (বয়স গণনা / আজ / নামাজ / বিবিধ) removed
            // by request; those destinations live in the bottom bar/tools.
            Spacer(Modifier.height(8.dp))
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
                onOpenList = { kind ->
                    panjikaInitialTab = null
                    panjikaListKind = kind
                },
                onOpenTithiTab = { tab ->
                    panjikaInitialTab = tab
                    panjikaListKind =
                        com.example.baenhi.presentation.panjika.PanjikaListKind.TITHI_DAYS
                }
            )
            SectionHeader(
                title = if (isBn) "এক নজরে" else "At a glance",
                modifier = Modifier.entrance(2).padding(horizontal = rememberAppDimens().screenGutter)
            ) {
                TextButton(onClick = { onNavigateToCalendar(2) }) { Text(if (isBn) "ইংরেজি পঞ্জিকা" else "Gregorian") }
            }
            Box(Modifier.entrance(3).padding(bottom = 22.dp)) {
                Column {
                // SINGLE-COLUMN CARDS (এক কলামে পুরো প্রস্থের কার্ড নিচে নিচে;
                // tablet width is capped by the parent content column)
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

                    // নামাজের সময়সূচি, তারপর তিথি (এক কলাম)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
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
                        // No modal/page by request — the card itself is
                        // enough (full schedule lives in the navbar
                        // prayer tab).
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = prayerHeader,
                            title = prayerTitle,
                            body = prayerBody,
                            extraTag = "🕌"
                        )

                        val tithiHeader = if (isBn) "তিথি" else "Tithi"
                        val tithiTitle = if (isBn) tithiInfo.nameBn else tithiInfo.nameEn
                        val tithiBody = if (isBn) tithiInfo.detailsBn else "${tithiInfo.nameEn} (${tithiInfo.pakshaBn})"
                        // No modal/page by request — the card itself is
                        // enough; body carries detailsBn with the
                        // start/end date, weekday and time.
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = tithiHeader,
                            title = tithiTitle,
                            body = tithiBody,
                            extraTag = tithiInfo.moonPhaseIcon
                        )
                    }

                    // নক্ষত্র, তারপর যোগ (এক কলাম)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
                    ) {
                        val nakshatraHeader = if (isBn) "নক্ষত্র" else "Nakshatra"
                        val nakshatraTitle = if (isBn) nakshatraInfo.nameBn else nakshatraInfo.nameEn
                        val nakshatraBody = if (isBn) nakshatraInfo.detailsBn else "${nakshatraInfo.nameEn} Nakshatra"
                        // No modal by request — the card itself is enough.
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = nakshatraHeader,
                            title = nakshatraTitle,
                            body = nakshatraBody,
                            extraTag = "✨"
                        )

                        val jogHeader = if (isBn) "যোগ" else "Yoga"
                        val jogTitle = if (isBn) jogInfo.nameBn else jogInfo.nameEn
                        val jogBody = if (isBn) jogInfo.detailsBn else "${jogInfo.nameEn} Yoga"
                        // No modal by request — the card itself is enough.
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = jogHeader,
                            title = jogTitle,
                            body = jogBody,
                            extraTag = "🪐"
                        )
                    }

                    // করণ, তারপর ছুটি ও দিবস (এক কলাম)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
                    ) {
                        val koronHeader = if (isBn) "করণ" else "Karana"
                        val koronTitle = if (isBn) koronInfo.nameBn else koronInfo.nameEn
                        val koronBody = if (isBn) koronInfo.detailsBn else "${koronInfo.nameEn} Karana"
                        // No modal by request — the card itself is enough.
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = koronHeader,
                            title = koronTitle,
                            body = koronBody,
                            extraTag = "⚡"
                        )

                        val holidayHeader = if (isBn) "ছুটি ও দিবস" else "Holidays"
                        val holidayTitle = if (isBn) {
                            todayHoliday?.nameBn ?: "ছুটি নেই"
                        } else {
                            todayHoliday?.nameEn ?: "No Holiday"
                        }
                        // Holiday date lines: Bangla date + weekday,
                        // English/Gregorian date + weekday, and days
                        // left — for today's holiday and the upcoming
                        // one alike (name alone was not enough).
                        fun holidayDateLines(date: LocalDate): String {
                            val bangla = com.example.baenhi.domain.calendar.BanglaCalendarEngine.fromLocalDate(date)
                            val weekdayBn = bengaliWeekdays[date.dayOfWeek.value - 1]
                            val weekdayEn = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                            val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(todayDate, date)
                            return if (isBn) {
                                val banglaLine = "${bangla.day.toString().toBnDigits()} ${bangla.monthNameBn} " +
                                    "${bangla.year.toString().toBnDigits()} বঙ্গাব্দ, $weekdayBn"
                                val englishLine = "${date.dayOfMonth.toString().toBnDigits()} " +
                                    "${bengaliMonths[date.monthValue - 1]} ${date.year.toString().toBnDigits()}, $weekdayBn"
                                val leftLine = when {
                                    daysLeft <= 0L -> "আজই"
                                    daysLeft == 1L -> "আগামীকাল (আর ১ দিন পর)"
                                    else -> "আর ${daysLeft.toString().toBnDigits()} দিন পর"
                                }
                                "$banglaLine\n$englishLine\n$leftLine"
                            } else {
                                val banglaLine = "${bangla.day} ${bangla.monthNameEn} ${bangla.year} BS, $weekdayEn"
                                val englishLine = "${date.dayOfMonth} " +
                                    "${date.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${date.year}, $weekdayEn"
                                val leftLine = when {
                                    daysLeft <= 0L -> "Today"
                                    daysLeft == 1L -> "Tomorrow (in 1 day)"
                                    else -> "In $daysLeft days"
                                }
                                "$banglaLine\n$englishLine\n$leftLine"
                            }
                        }
                        val holidayBody = if (todayHoliday != null) {
                            val next = upcomingHolidays.firstOrNull { it.first.isAfter(todayDate) }
                            val todayLine = if (isBn) {
                                "আজ: ${todayHoliday.nameBn}\n${holidayDateLines(todayDate)}"
                            } else {
                                "Today: ${todayHoliday.nameEn}\n${holidayDateLines(todayDate)}"
                            }
                            if (next != null) {
                                val nextName = if (isBn) next.second.nameBn else next.second.nameEn
                                val nextLabel = if (isBn) "আসন্ন" else "Upcoming"
                                "$todayLine\n$nextLabel: $nextName\n${holidayDateLines(next.first)}"
                            } else todayLine
                        } else {
                            val next = upcomingHolidays.firstOrNull()
                            if (next != null) {
                                val nextName = if (isBn) next.second.nameBn else next.second.nameEn
                                val nextLabel = if (isBn) "আসন্ন" else "Upcoming"
                                "$nextLabel: $nextName\n${holidayDateLines(next.first)}"
                            } else if (isBn) "কোনো ছুটি নেই" else "No holidays"
                        }
                        // No modal by request — the card itself is enough.
                        InfoStatCard(
                            modifier = Modifier.fillMaxWidth(),
                            header = holidayHeader,
                            title = holidayTitle,
                            body = holidayBody,
                            extraTag = "🇧🇩"
                        )
                    }

                    // রাশিফল, তারপর সূর্য ও চন্দ্র (এক কলাম)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(rememberAppDimens().cardGap)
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
                            modifier = Modifier.fillMaxWidth(),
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
                                    fullDetails = rashiFullDetails
                                )
                            }
                        )

                        // সূর্য ও চন্দ্র: no modal/page by request — the card
                        // itself carries everything (sunrise, sunset, day
                        // and night length, moon phase, district), so it
                        // is deliberately non-clickable. Built on AppCard
                        // with onClick = null (StatCard is always
                        // clickable) and no chevron/expand affordance.
                        // Full-width single-column card; body text wraps
                        // and the card height adapts, so the extra lines
                        // never clip on narrow screens or at large fonts.
                        val sunMoonTitle = if (isBn) "দিবাভাগ: ${sunTimes.dayDurationBn}" else "Day Length: ${sunTimes.dayDurationEn}"
                        val sunMoonBody = if (isBn) {
                            "সূর্যোদয়: ${sunTimes.sunriseTime}\n" +
                                "সূর্যাস্ত: ${sunTimes.sunsetTime}\n" +
                                "রাত্রিভাগ: ${sunTimes.nightDurationBn}\n" +
                                "চন্দ্রকলা: ${tithiInfo.moonPhaseIcon} ${tithiInfo.nameBn} (${tithiInfo.pakshaBn})\n" +
                                "জেলা: $districtDisplay"
                        } else {
                            "Sunrise: ${sunTimes.sunriseEn}\n" +
                                "Sunset: ${sunTimes.sunsetEn}\n" +
                                "Night Length: ${sunTimes.nightDurationEn}\n" +
                                "Moon Phase: ${tithiInfo.moonPhaseIcon} ${tithiInfo.nameEn}\n" +
                                "District: $districtDisplay"
                        }
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = null,
                            contentPadding = rememberAppDimens().cardPaddingCompact
                        ) {
                            Box(Modifier.fillMaxWidth()) {
                                // Sun + moon only as a big faint background
                                // watermark, clipped at the bottom-right —
                                // no small top-right badge, so the text
                                // keeps the full card width. Colour emoji
                                // ignore text-colour alpha, so fade the
                                // whole layer instead.
                                Text(
                                    text = "☀️",
                                    fontSize = 150.sp,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                                        .offset(x = 86.dp, y = 22.dp)
                                        .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                                )
                                Text(
                                    text = "🌕",
                                    fontSize = 150.sp,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                                        .offset(x = 18.dp, y = 22.dp)
                                        .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AppPill(if (isBn) "সূর্য ও চন্দ্র" else "Sun & Moon")
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = sunMoonTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        softWrap = true
                                    )
                                    Text(
                                        text = sunMoonBody,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                        color = colors.textSecondary,
                                        softWrap = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
                }
            }
        }
    }

    // Card detail: only the রাশিফল card opens one now (full page);
    // every other এক নজরে card is non-clickable. No blank backdrop box.
    selectedModalCard?.let { card ->
        CardDetailZoomModal(
            data = card,
            onDismiss = { selectedModalCard = null }
        )
    }
}
}

/**
 * Card detail on the shared [AppDialog] shell.
 *
 * Small data (a few detail rows) rises from the bottom as a sheet sized
 * to its content; large data (১২ রাশিফল, currently its only caller)
 * opens as a full page. Page mode shows a back button only — no X — and
 * back returns home. The name appears once (hero row), never repeated in
 * the header, body and a "name" row as before.
 */
@Composable
private fun CardDetailZoomModal(
    data: CardModalData,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val isBn = LocalUserSettings.current.appLanguage != "en"
    val isPage = data.fullDetails.size > 4

    // Back fallback registered before AppDialog (rashifal full page):
    // the dialog's own animated close wins; this only fires if that
    // handler is absent, and still flips selectedModalCard to null in
    // the parent so the card can be reopened.
    BackHandler { onDismiss() }
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = data.header,
        subtitle = data.title,
        badge = data.extraTag.ifBlank { null },
        style = if (isPage) AppDialogStyle.FullScreenPage else AppDialogStyle.Centered,
        leadingBack = true,
        // Full page: back button only, no cross/X. Sheet keeps its X.
        showCloseButton = !isPage,
        testTag = "full_screen_card_modal"
        // No footer buttons (বন্ধ করুন / আজকের দিনপঞ্জি removed by
        // request) — back arrow / system back only.
    ) {
        // Width-capped and centred on tablets; full width on phones.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero row: icon in a circle + header chip. The title already
            // sits in the dialog header subtitle, so it is not repeated.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryPillBg,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = data.extraTag.ifBlank { "📌" },
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.primaryPillBg
                ) {
                    Text(
                        text = data.header,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        color = colors.primary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        softWrap = true
                    )
                }
            }
            HorizontalDivider(color = colors.divider)
            if (data.fullDetails.isNotEmpty()) {
                Text(
                    text = if (isBn) "বিস্তারিত বিবরণ" else "Details",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                    softWrap = true
                )
                data.fullDetails.forEach { (label, value) -> DialogDetailRow(label, value) }
            } else if (data.body.isNotBlank()) {
                AppCard(bordered = true) {
                    Text(
                        text = data.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                        softWrap = true
                    )
                }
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
    val colors = rememberAppColors()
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
        color = colors.onHeroPrimary.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, colors.onHeroPrimary.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "লাইভ সময়",
                tint = colors.onHeroPrimary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$timeBn $amPmBn",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onHeroPrimary
            )
        }
    }
}

