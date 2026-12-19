package com.example.baenhi.presentation.calendar

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.calendar.HolidayType
import com.example.baenhi.domain.calendar.UnifiedDate
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Bangla Calendar Screen (Matches Image 2)
 * Unified view showing Bangla, English, and Hijri dates together with no extra tabs.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BanglaCalendarScreen(
    viewModel: CalendarViewModel,
    onNavigateToDateDetail: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val useBengali = if (isBn) uiState.settings.bengaliNumerals else false

    var showDatePickerDialog by remember { mutableStateOf(false) }

    // Toggle states for 3 calendars (All active by default)
    var showEnglish by remember { mutableStateOf(true) }
    var showBangla by remember { mutableStateOf(true) }
    var showHijri by remember { mutableStateOf(true) }

    val calendarGrid = remember(
        uiState.displayedBanglaYear,
        uiState.displayedBanglaMonth,
        uiState.settings.hijriAdjustment
    ) {
        buildBanglaGrid(
            bYear = uiState.displayedBanglaYear,
            bMonth = uiState.displayedBanglaMonth,
            hijriAdjustment = uiState.settings.hijriAdjustment
        )
    }

    // Year & Month Picker Dialog
    if (uiState.showYearPicker) {
        YearMonthPickerDialog(
            calendarMode = 0,
            currentYear = uiState.displayedBanglaYear,
            currentMonth = uiState.displayedBanglaMonth,
            useBengali = useBengali,
            onDismiss = { viewModel.setShowYearPicker(false) },
            onSelectYearMonth = { y, m ->
                viewModel.setBanglaYearMonth(y, m)
            }
        )
    }

    // All Holidays of the Year Bottom Sheet
    if (uiState.showYearHolidays) {
        YearHolidaysSheet(
            year = uiState.displayedGregorianYear,
            holidays = uiState.yearHolidaysList,
            useBengali = useBengali,
            onDismiss = { viewModel.setShowYearHolidays(false) },
            onSelectDate = { date -> viewModel.selectDate(date) }
        )
    }

    // Universal Date Picker & Jump Dialog (Any Year, Month, Day in Past or Future)
    if (showDatePickerDialog) {
        UniversalDateJumpDialog(
            initialDate = uiState.selectedDate,
            isBn = isBn,
            hijriAdjustment = uiState.settings.hijriAdjustment,
            onDismiss = { showDatePickerDialog = false },
            onDateSelected = { pickedDate ->
                viewModel.selectDate(pickedDate)
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .statusBarsPadding()
    ) {
        // Colour emoji ignore text-colour alpha: fade the layer.
        Text(
            text = "📆",
            fontSize = 280.sp,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 60.dp, y = 60.dp)
                .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .testTag("bangla_calendar_scroll"),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Header: big Bangla month title, Gregorian + Hijri subtitle,
            // month arrows on the right; below it a segmented calendar
            // toggle, a Today pill and the date-jump button.
            item {
                val monthNameBn = if (isBn) {
                    BanglaCalendarEngine.MONTHS_BN[(uiState.displayedBanglaMonth - 1).coerceIn(0, 11)]
                } else {
                    BanglaCalendarEngine.MONTHS_EN[(uiState.displayedBanglaMonth - 1).coerceIn(0, 11)]
                }
                val yearBn = NumberUtils.formatNumber(uiState.displayedBanglaYear, isBn)
                val gMonthStart = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 2) % 12)].take(3).uppercase()
                val gMonthEnd = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 3) % 12)].take(3).uppercase()

                val displayedDateForHijri = remember(uiState.displayedBanglaYear, uiState.displayedBanglaMonth) {
                    BanglaCalendarEngine.toLocalDate(uiState.displayedBanglaYear, uiState.displayedBanglaMonth, 1)
                }
                val hijriUnified = remember(displayedDateForHijri, uiState.settings.hijriAdjustment) {
                    CalendarConversionEngine.getUnifiedDate(displayedDateForHijri, uiState.settings.hijriAdjustment)
                }
                val hijriMonthYear = "${hijriUnified.hijri.monthNameBn} ${NumberUtils.formatNumber(hijriUnified.hijri.year, isBn)}"
                val banglaMonthYear = "$monthNameBn $yearBn"
                val gregorianMonthYear = "$gMonthStart-$gMonthEnd ${uiState.displayedGregorianYear}"

                Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = banglaMonthYear,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$gregorianMonthYear  •  $hijriMonthYear",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2
                            )
                        }
                        CalendarNavButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            description = if (isBn) "পূর্বের মাস" else "Previous Month",
                            testTag = "btn_prev_month",
                            onClick = { viewModel.previousMonth() }
                        )
                        Spacer(Modifier.width(8.dp))
                        CalendarNavButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            description = if (isBn) "পরের মাস" else "Next Month",
                            testTag = "btn_next_month",
                            onClick = { viewModel.nextMonth() }
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Four equal buttons: বাংলা / হিজরি / ইংরেজি / আজ.
                    // The আজ button merges the old Today pill + calendar
                    // picker into one icon with today's date inside it:
                    // tap = go to today, long-press = pick any date.
                    // All four jelly-bounce on press.
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarTogglePill(
                            label = if (isBn) "বাংলা" else "Bangla", selected = showBangla,
                            testTag = "toggle_bangla_calendar",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!(showBangla && !showEnglish && !showHijri)) showBangla = !showBangla
                        }
                        CalendarTogglePill(
                            label = if (isBn) "হিজরি" else "Hijri", selected = showHijri,
                            testTag = "toggle_hijri_calendar",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!(showHijri && !showEnglish && !showBangla)) showHijri = !showHijri
                        }
                        CalendarTogglePill(
                            label = if (isBn) "ইংরেজি" else "English", selected = showEnglish,
                            testTag = "toggle_english_calendar",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (!(showEnglish && !showBangla && !showHijri)) showEnglish = !showEnglish
                        }
                        TodayCalendarButton(
                            isBn = isBn,
                            modifier = Modifier.weight(1f),
                            onToday = { viewModel.goToToday() },
                            onPickDate = { showDatePickerDialog = true }
                        )
                    }
                }
            }

                // Month grid card. Dragging sideways follows the finger with
                // resistance, then the month slides in the same direction.
                item {
                    val dragScope = rememberCoroutineScope()
                    val dragOffset = remember { Animatable(0f) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bangla_calendar_table_card")
                            .graphicsLayer { translationX = dragOffset.value * 0.4f }
                            .pointerInput(uiState.displayedBanglaMonth, uiState.displayedBanglaYear) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        val dragged = dragOffset.value
                                        if (dragged > 70f) {
                                            viewModel.previousMonth()
                                        } else if (dragged < -70f) {
                                            viewModel.nextMonth()
                                        }
                                        dragScope.launch {
                                            dragOffset.animateTo(0f, tween(220))
                                        }
                                    },
                                    onDragCancel = {
                                        dragScope.launch {
                                            dragOffset.animateTo(0f, tween(220))
                                        }
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        dragScope.launch {
                                            dragOffset.snapTo(
                                                (dragOffset.value + dragAmount).coerceIn(-180f, 180f)
                                            )
                                        }
                                    }
                                )
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                      Box(Modifier.fillMaxWidth()) {
                        // App logo watermark behind the calendar grid.
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                id = com.example.baenhi.R.drawable.ic_app_logo
                            ),
                            contentDescription = null,
                            alpha = 0.14f,
                            modifier = Modifier
                                .size(300.dp)
                                .align(Alignment.Center)
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Column Headers: শুক্র, শনি, রবি, সোম, মঙ্গল, বুধ, বৃহঃ
                            val headerDays = if (isBn) listOf(
                                "শুক্র" to colors.fridayColor,
                                "শনি" to colors.textSecondary,
                                "রবি" to colors.textSecondary,
                                "সোম" to colors.textSecondary,
                                "মঙ্গল" to colors.textSecondary,
                                "বুধ" to colors.textSecondary,
                                "বৃহঃ" to colors.textSecondary
                            ) else listOf(
                                "Fri" to colors.fridayColor,
                                "Sat" to colors.textSecondary,
                                "Sun" to colors.textSecondary,
                                "Mon" to colors.textSecondary,
                                "Tue" to colors.textSecondary,
                                "Wed" to colors.textSecondary,
                                "Thu" to colors.textSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {
                                headerDays.forEach { (label, col) ->
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = col,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            HorizontalDivider(color = colors.divider, thickness = 1.dp)

                            AnimatedContent(
                                targetState = (uiState.displayedBanglaYear * 12 + uiState.displayedBanglaMonth) to calendarGrid,
                                transitionSpec = {
                                    val forward = targetState.first > initialState.first
                                    val enterOffset: (Int) -> Int = { width -> if (forward) width else -width }
                                    val exitOffset: (Int) -> Int = { width -> if (forward) -width else width }
                                    (slideInHorizontally(
                                        animationSpec = tween(380, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                                        initialOffsetX = enterOffset
                                    ) + fadeIn(tween(280)) +
                                        androidx.compose.animation.scaleIn(tween(380), initialScale = 0.96f))
                                        .togetherWith(
                                            slideOutHorizontally(
                                                animationSpec = tween(380, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                                                targetOffsetX = exitOffset
                                            ) + fadeOut(tween(220)) +
                                                androidx.compose.animation.scaleOut(tween(380), targetScale = 0.96f)
                                        )
                                },
                                label = "CalendarMonthGridSlide"
                            ) { (_, grid) ->
                                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp)) {
                                    grid.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        // Minimum height only: cells grow with
                                        // large font scales instead of clipping.
                                        .heightIn(min = 76.dp)
                                    ) {
                                    week.forEachIndexed { cIndex, cell ->
                                        val isFriday = cIndex == 0
                                        val isToday = cell.date == LocalDate.now()
                                        val isSelected = cell.date == uiState.selectedDate
                                        val isCurrentMonth = cell.isCurrentMonth

                                        val cellBg = when {
                                            isToday -> colors.todayBg
                                            isSelected -> colors.primaryPillBg.copy(alpha = 0.55f)
                                            else -> Color.Transparent
                                        }

                                        val numeralColor = when {
                                            isToday -> colors.primary
                                            !isCurrentMonth -> colors.overflowDayColor
                                            // Public holidays read red at a glance,
                                            // like Fridays.
                                            cell.isPublicHoliday -> colors.fridayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.textPrimary
                                        }

                                        val engDateColor = when {
                                            isToday -> colors.primary
                                            !isCurrentMonth -> colors.overflowDayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.textSecondary
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(cellBg)
                                                .then(
                                                    when {
                                                        isToday -> Modifier.border(
                                                            1.dp, colors.primary.copy(alpha = 0.55f),
                                                            RoundedCornerShape(9.dp)
                                                        )
                                                        isSelected -> Modifier.border(
                                                            1.dp, colors.primary.copy(alpha = 0.35f),
                                                            RoundedCornerShape(9.dp)
                                                        )
                                                        else -> Modifier
                                                    }
                                                )
                                                .clickable {
                                                    viewModel.selectDate(cell.date)
                                                    onNavigateToDateDetail(cell.date)
                                                }
                                                .padding(2.dp)
                                        ) {
                                            // Top English date (Shown if showEnglish is active, or centered if only English is active)
                                            val gDayText = if (cell.gregorianMonthLabel != null) {
                                                "${cell.gregorianMonthLabel} %02d".format(cell.unifiedDate.gregorian.day)
                                            } else {
                                                "%02d".format(cell.unifiedDate.gregorian.day)
                                            }

                                            // Center Large Bengali Day
                                            val bDayStr = NumberUtils.formatNumber(cell.unifiedDate.bangla.day, isBn)

                                            // Hijri Day string
                                            val hDayStr = NumberUtils.formatNumber(cell.unifiedDate.hijri.day, isBn)

                                            // Date item: Bangla + Hijri small on ONE
                                            // line, English big below, occasion label
                                            // under that (reserved line, never clipped).
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                val onlyOne = listOf(showBangla, showEnglish, showHijri).count { it } == 1
                                                if (onlyOne) {
                                                    Text(
                                                        text = when {
                                                            showBangla -> bDayStr
                                                            showEnglish -> gDayText
                                                            else -> hDayStr
                                                        },
                                                        fontSize = 21.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = numeralColor,
                                                        maxLines = 1
                                                    )
                                                } else {
                                                    Row(
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        if (showBangla) {
                                                            Text(
                                                                text = bDayStr,
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = colors.textSecondary,
                                                                maxLines = 1
                                                            )
                                                        }
                                                        if (showBangla && showHijri) {
                                                            Text(
                                                                text = " • ",
                                                                fontSize = 9.sp,
                                                                color = colors.textSecondary,
                                                                maxLines = 1
                                                            )
                                                        }
                                                        if (showHijri) {
                                                            Text(
                                                                text = hDayStr,
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = colors.primary.copy(alpha = 0.9f),
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                    if (showEnglish) {
                                                        Text(
                                                            text = gDayText,
                                                            fontSize = 17.sp,
                                                            lineHeight = 20.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = numeralColor,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                                // Occasion line: always reserved so
                                                // text is never cut or overlapped.
                                                // Moon + occasion icons sit beside
                                                // the label; the date number above
                                                // always stays visible. Overflow
                                                // (other-month) cells get no markers.
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 18.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isCurrentMonth) {
                                                        val moonIcon = when {
                                                            cell.isPurnima -> "🌕"
                                                            cell.isAmavasya -> "🌑"
                                                            cell.isEkadashi -> "🌙"
                                                            else -> null
                                                        }
                                                        val occasionIcon = when {
                                                            cell.holidayType == null -> null
                                                            cell.isPublicHoliday ||
                                                                cell.holidayType == HolidayType.NATIONAL -> "★"
                                                            cell.holidayType == HolidayType.RELIGIOUS -> "✨"
                                                            else -> "●"
                                                        }
                                                        val occasionColor = when {
                                                            cell.isPublicHoliday -> colors.fridayColor
                                                            cell.holidayType == HolidayType.OBSERVANCE ->
                                                                colors.textSecondary
                                                            cell.holidayType != null -> colors.primary
                                                            else -> colors.textSecondary
                                                        }
                                                        if (moonIcon != null || occasionIcon != null ||
                                                            cell.bottomLabel != null
                                                        ) {
                                                            Row(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 1.dp),
                                                                horizontalArrangement = Arrangement.Center,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                if (moonIcon != null) {
                                                                    Text(
                                                                        text = moonIcon,
                                                                        fontSize = 10.sp,
                                                                        lineHeight = 12.sp,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                }
                                                                if (occasionIcon != null) {
                                                                    Text(
                                                                        text = occasionIcon,
                                                                        fontSize = 9.sp,
                                                                        lineHeight = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = occasionColor,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                }
                                                                if (cell.bottomLabel != null) {
                                                                    Text(
                                                                        text = if (isBn) cell.bottomLabel else when (cell.bottomLabel) {
                                                                            "ছুটি" -> "Holiday"
                                                                            "দিবস" -> "Day"
                                                                            "পূর্ণিমা" -> "Purnima"
                                                                            "অমাবস্যা" -> "Amavasya"
                                                                            "একাদশী" -> "Ekadashi"
                                                                            else -> cell.bottomLabel
                                                                        },
                                                                        fontSize = 8.sp,
                                                                        lineHeight = 10.sp,
                                                                        textAlign = TextAlign.Center,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = occasionColor,
                                                                        maxLines = 1,
                                                                        softWrap = false,
                                                                        // Flexible width: icons keep
                                                                        // their size, long names
                                                                        // marquee instead of clipping
                                                                        // on narrow screens.
                                                                        modifier = Modifier
                                                                            .weight(1f, fill = false)
                                                                            .padding(horizontal = 1.dp)
                                                                            .basicMarquee(
                                                                                iterations = Int.MAX_VALUE,
                                                                                initialDelayMillis = 1500
                                                                            )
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
                        }
                        }
                      }
                    }
                }
            }

        // Legend for the occasion markers in the grid above. Column count
        // follows the available width (narrow phone / landscape / tablet),
        // and every entry may wrap to two lines at large font scales.
        item {
            val legendItems = listOf(
                "🌕" to if (isBn) "পূর্ণিমা" else "Purnima",
                "🌑" to if (isBn) "অমাবস্যা" else "Amavasya",
                "🌙" to if (isBn) "একাদশী" else "Ekadashi",
                "★" to if (isBn) "সরকারি ছুটি/দিবস" else "Public holiday/day",
                "✨" to if (isBn) "ধর্মীয় দিবস" else "Religious day",
                "●" to if (isBn) "দিবস" else "Observance"
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                val columns = when {
                    maxWidth >= 600.dp -> 6
                    maxWidth >= 420.dp -> 3
                    else -> 2
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    legendItems.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { (icon, label) ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = icon,
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        lineHeight = 13.sp,
                                        color = colors.textSecondary,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            // Keep the last row's columns aligned with the rest.
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Insight Card
        item {
                val selUnified = remember(uiState.selectedDate, uiState.settings.hijriAdjustment) {
                    CalendarConversionEngine.getUnifiedDate(uiState.selectedDate, uiState.settings.hijriAdjustment)
                }
                val sunTimes = remember(uiState.selectedDate, uiState.settings.district) {
                    BangladeshSunTithiCalculator.calculateSunTimes(uiState.selectedDate, uiState.settings.district)
                }
                val tithiInfo = remember(uiState.selectedDate) {
                    BangladeshSunTithiCalculator.calculateTithi(uiState.selectedDate)
                }
                val holiday = selUnified.holidays.firstOrNull()

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 14.dp)
                        .clickable { onNavigateToDateDetail(uiState.selectedDate) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (holiday != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.primary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isBn) "★ ${holiday.nameBn} — ${if (holiday.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক/ধর্মীয় দিবস"}" else "★ ${holiday.nameEn.ifBlank { holiday.nameBn }} — ${if (holiday.isPublicHoliday) "Public holiday" else "Optional/religious day"}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.primaryPillBg,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = NumberUtils.formatNumber(selUnified.bangla.day, isBn),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isBn) "${NumberUtils.formatNumber(selUnified.bangla.day, true)} ${selUnified.bangla.monthNameBn} ${NumberUtils.formatNumber(selUnified.bangla.year, true)} বঙ্গাব্দ" else "${selUnified.bangla.day} ${selUnified.bangla.monthNameEn} ${selUnified.bangla.year} BS",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (isBn) "${selUnified.dayOfWeekBn}, ${NumberUtils.formatNumber(selUnified.gregorian.day, true)} ${selUnified.gregorian.monthNameBn} ${NumberUtils.formatNumber(selUnified.gregorian.year, true)} খ্রিঃ | ${NumberUtils.formatNumber(selUnified.hijri.day, true)} ${selUnified.hijri.monthNameBn} ${NumberUtils.formatNumber(selUnified.hijri.year, true)} হিজরি" else "${selUnified.dayOfWeekEn}, ${selUnified.gregorian.day} ${selUnified.gregorian.monthNameEn} ${selUnified.gregorian.year} | ${selUnified.hijri.day} ${selUnified.hijri.monthNameEn} ${selUnified.hijri.year} Hijri",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "বিস্তারিত দেখুন",
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Two big modern lines (2026-12-18): sun times as
                        // two tiles, then the tithi as one wide bar.
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InsightTile(
                                icon = "🌅",
                                label = if (isBn) "সূর্যোদয়" else "Sunrise",
                                value = if (isBn) sunTimes.sunriseTime else sunTimes.sunriseEn,
                                modifier = Modifier.weight(1f)
                            )
                            InsightTile(
                                icon = "🌇",
                                label = if (isBn) "সূর্যাস্ত" else "Sunset",
                                value = if (isBn) sunTimes.sunsetTime else sunTimes.sunsetEn,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.primary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Box {
                                // Moon emoji only as a big faint background
                                // watermark, clipped at the bottom-right —
                                // no side icon squeezing the tithi name.
                                Text(
                                    tithiInfo.moonPhaseIcon,
                                    fontSize = 150.sp,
                                    // Layer alpha: colour emoji ignore
                                    // text-colour alpha.
                                    modifier = Modifier
                                        .matchParentSize()
                                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                                        .offset(x = 18.dp, y = 22.dp)
                                        .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                                )
                                // Stacked layout (no side-by-side columns):
                                // the tithi name gets the full width and
                                // wraps, start/end details sit below it,
                                // and day length is its own row — nothing
                                // can overlap on narrow screens or at
                                // large font scales.
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            if (isBn) "তিথি ও পক্ষ" else "Tithi & paksha",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textSecondary
                                        )
                                        Text(
                                            "${tithiInfo.nameBn} (${tithiInfo.pakshaBn})",
                                            fontSize = 20.sp,
                                            lineHeight = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.primary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    val tithiDetails = if (isBn) {
                                        tithiInfo.detailsBn
                                    } else {
                                        tithiInfo.detailsEn.ifBlank { tithiInfo.detailsBn }
                                    }
                                    if (tithiDetails.isNotBlank()) {
                                        Text(
                                            text = tithiDetails,
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp,
                                            color = colors.textSecondary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            if (isBn) "☀️ দিবাভাগ" else "☀️ Day length",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn,
                                            fontSize = 16.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(1f)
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

/** Big sun-time tile in the selected-date insight card. */
@Composable
private fun InsightTile(icon: String, label: String, value: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.clip(RoundedCornerShape(16.dp))
    ) {
        Box {
            // Small tile watermark; layer alpha because colour
            // emoji ignore text-colour alpha.
            Text(
                icon,
                fontSize = 80.sp,
                modifier = Modifier.align(Alignment.BottomEnd)
                    .offset(x = 10.dp, y = 12.dp)
                    .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
            )
            Column(
                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(icon, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }
                Text(
                    value,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

private data class BanglaGridCell(
    val date: LocalDate,
    val unifiedDate: UnifiedDate,
    val isCurrentMonth: Boolean,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean,
    val bottomLabel: String?,
    val isHoliday: Boolean,
    val gregorianMonthLabel: String?,
    val holidayType: HolidayType? = null,
    val isPublicHoliday: Boolean = false
)

private fun buildBanglaGrid(
    bYear: Int,
    bMonth: Int,
    hijriAdjustment: Int
): List<BanglaGridCell> {
    val list = mutableListOf<BanglaGridCell>()

    val daysInMonth = BanglaCalendarEngine.getMonthDays(bYear)[bMonth - 1]
    val firstDate = BanglaCalendarEngine.toLocalDate(bYear, bMonth, 1)

    // First day of week: Friday = 0, Saturday = 1, Sunday = 2, Monday = 3, Tuesday = 4, Wednesday = 5, Thursday = 6
    val firstDow = (firstDate.dayOfWeek.value + 2) % 7

    // Overflow from previous month
    val prevBMonth = if (bMonth == 1) 12 else bMonth - 1
    val prevBYear = if (bMonth == 1) bYear - 1 else bYear
    val prevDaysCount = BanglaCalendarEngine.getMonthDays(prevBYear)[prevBMonth - 1]

    for (i in (firstDow - 1) downTo 0) {
        val prevDay = prevDaysCount - i
        val prevDate = BanglaCalendarEngine.toLocalDate(prevBYear, prevBMonth, prevDay)
        val unified = CalendarConversionEngine.getUnifiedDate(prevDate, hijriAdjustment)
        list.add(
            BanglaGridCell(
                date = prevDate,
                unifiedDate = unified,
                isCurrentMonth = false,
                isPurnima = false,
                isAmavasya = false,
                isEkadashi = false,
                bottomLabel = null,
                isHoliday = false,
                gregorianMonthLabel = null
            )
        )
    }

    // Current month days
    for (day in 1..daysInMonth) {
        val date = BanglaCalendarEngine.toLocalDate(bYear, bMonth, day)
        val unified = CalendarConversionEngine.getUnifiedDate(date, hijriAdjustment)
        val tithi = BangladeshSunTithiCalculator.calculateTithi(date)
        val holiday = unified.holidays.firstOrNull()

        val isPurnima = tithi.nameBn.contains("পূর্ণিমা")
        val isAmavasya = tithi.nameBn.contains("অমাবস্যা")
        val isEkadashi = tithi.nameBn.contains("একাদশী")

        val tithiLabel = when {
            isPurnima -> "পূর্ণিমা"
            isAmavasya -> "অমাবস্যা"
            isEkadashi -> "একাদশী"
            else -> null
        }
        // Holiday + tithi on the same day: keep both in the label (the
        // icons beside it also show both), neither one is lost. The
        // occasion icon itself is drawn by the cell, not baked in here.
        val bottomLabel = when {
            holiday != null && tithiLabel != null -> "${holiday.nameBn} · $tithiLabel"
            holiday != null -> holiday.nameBn
            else -> tithiLabel
        }

        val gMonthLabel = if (unified.gregorian.day == 1) {
            CalendarConversionEngine.GREGORIAN_MONTHS_EN[unified.gregorian.month - 1].take(3).uppercase()
        } else null

        list.add(
            BanglaGridCell(
                date = date,
                unifiedDate = unified,
                isCurrentMonth = true,
                isPurnima = isPurnima,
                isAmavasya = isAmavasya,
                isEkadashi = isEkadashi,
                bottomLabel = bottomLabel,
                isHoliday = holiday?.isPublicHoliday ?: false,
                gregorianMonthLabel = gMonthLabel,
                holidayType = holiday?.type,
                isPublicHoliday = holiday?.isPublicHoliday ?: false
            )
        )
    }

    // Overflow to next month to fill out the grid
    val remaining = (7 - (list.size % 7)) % 7
    val nextBMonth = if (bMonth == 12) 1 else bMonth + 1
    val nextBYear = if (bMonth == 12) bYear + 1 else bYear

    for (nextDay in 1..remaining) {
        val nextDate = BanglaCalendarEngine.toLocalDate(nextBYear, nextBMonth, nextDay)
        val unified = CalendarConversionEngine.getUnifiedDate(nextDate, hijriAdjustment)
        list.add(
            BanglaGridCell(
                date = nextDate,
                unifiedDate = unified,
                isCurrentMonth = false,
                isPurnima = false,
                isAmavasya = false,
                isEkadashi = false,
                bottomLabel = null,
                isHoliday = false,
                gregorianMonthLabel = null
            )
        )
    }

    return list
}


/** Round month-navigation / date-jump button used in the calendar header. */
@Composable
private fun CalendarNavButton(
    icon: ImageVector,
    description: String,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    Surface(
        shape = CircleShape,
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            // >=48dp touch target for the month back/forward arrows.
            .size(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = colors.primary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/** One segment of the বাংলা / হিজরি / ইংরেজি toggle; colour animates on change. */
@Composable
private fun CalendarTogglePill(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primary.copy(alpha = 0.82f) else colors.headerBg,
        animationSpec = tween(220),
        label = "toggleBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.textSecondary,
        animationSpec = tween(220),
        label = "toggleFg"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.32f, stiffness = Spring.StiffnessMediumLow),
        label = "jellyScale"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = if (pressed) 0.92f else scale
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

/**
 * Merged Today + date-picker button (2026-12-18): one calendar icon with
 * today's date number inside it. Tap goes to today, long-press opens the
 * date-jump picker. Jelly-bounces on press like the toggle pills.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TodayCalendarButton(
    isBn: Boolean,
    modifier: Modifier = Modifier,
    onToday: () -> Unit,
    onPickDate: () -> Unit
) {
    val colors = rememberAppColors()
    val today = LocalDate.now()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.32f, stiffness = Spring.StiffnessMediumLow),
        label = "jellyScaleToday"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryPillBg,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f)),
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = if (pressed) 0.92f else scale
            }
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                // Tap opens the date picker; "আজ" lives inside that
                // modal now (2026-12-18).
                onClick = onPickDate,
                onLongClick = onToday
            )
            .testTag("btn_calendar_today")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Calendar icon with today's date inside.
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = colors.cardBg,
                border = BorderStroke(1.5.dp, colors.primary),
                modifier = Modifier.size(27.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .background(colors.primary)
                    )
                    Text(
                        text = NumberUtils.formatNumber(today.dayOfMonth, isBn),
                        fontSize = 12.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
