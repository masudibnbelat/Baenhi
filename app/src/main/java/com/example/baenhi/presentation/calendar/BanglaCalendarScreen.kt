package com.example.baenhi.presentation.calendar

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.domain.calendar.UnifiedDate
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.YearMonth
import com.example.baenhi.ui.theme.Palette

/**
 * Bangla Calendar Screen (Matches Image 2)
 * Unified view showing Bangla, English, and Hijri dates together with no extra tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    var showFullScreenHolidays by remember { mutableStateOf(false) }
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

    val specialDays = remember(
        uiState.displayedBanglaYear,
        uiState.displayedBanglaMonth,
        uiState.settings.hijriAdjustment
    ) {
        val daysInMonth = BanglaCalendarEngine.getMonthDays(uiState.displayedBanglaYear)[uiState.displayedBanglaMonth - 1]
        (1..daysInMonth).mapNotNull { bDay ->
            val date = BanglaCalendarEngine.toLocalDate(uiState.displayedBanglaYear, uiState.displayedBanglaMonth, bDay)
            val unified = CalendarConversionEngine.getUnifiedDate(date, uiState.settings.hijriAdjustment)
            val tithi = BangladeshSunTithiCalculator.calculateTithi(date)
            val holiday = unified.holidays.firstOrNull()

            if (holiday != null || tithi.nameBn.contains("একাদশী") || tithi.nameBn.contains("পূর্ণিমা") || tithi.nameBn.contains("অমাবস্যা")) {
                SpecialDayRow(
                    date = date,
                    unified = unified,
                    tithi = tithi.nameBn,
                    holidayName = holiday?.nameBn,
                    isPublicHoliday = holiday?.isPublicHoliday ?: false
                )
            } else null
        }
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

    // Full-Screen Special Days Modal (Holidays & Observances)
    if (showFullScreenHolidays) {
        FullScreenHolidaysDialog(
            initialYear = uiState.displayedGregorianYear,
            onDismiss = { showFullScreenHolidays = false }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("bangla_calendar_scroll"),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Header: বাংলা মাস বছর | ইংরেজি মাস বছর | আরবি মাস বছর (One line, dynamic font size) + [EN] [বাং] [হিজ]
            item {
                val monthNameBn = if (isBn) {
                    BanglaCalendarEngine.MONTHS_BN[(uiState.displayedBanglaMonth - 1).coerceIn(0, 11)]
                } else {
                    BanglaCalendarEngine.MONTHS_EN[(uiState.displayedBanglaMonth - 1).coerceIn(0, 11)]
                }
                val yearBn = NumberUtils.formatNumber(uiState.displayedBanglaYear, isBn)
                val gMonthStart = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 2) % 12)].take(3).uppercase()
                val gMonthEnd = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 3) % 12)].take(3).uppercase()

                // Calculate Hijri Month & Year for the displayed month
                val displayedDateForHijri = remember(uiState.displayedBanglaYear, uiState.displayedBanglaMonth) {
                    BanglaCalendarEngine.toLocalDate(uiState.displayedBanglaYear, uiState.displayedBanglaMonth, 1)
                }
                val hijriUnified = remember(displayedDateForHijri, uiState.settings.hijriAdjustment) {
                    CalendarConversionEngine.getUnifiedDate(displayedDateForHijri, uiState.settings.hijriAdjustment)
                }
                val hijriMonthYear = "${hijriUnified.hijri.monthNameBn} ${NumberUtils.formatNumber(hijriUnified.hijri.year, isBn)}"
                val banglaMonthYear = "$monthNameBn $yearBn"
                val gregorianMonthYear = "$gMonthStart-$gMonthEnd ${uiState.displayedGregorianYear}"

                // Top Header Row: বাংলা মাস বছর | ইংরেজি মাস তারিখ | হিজরি মাস বছর (full width without buttons)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$banglaMonthYear | $gregorianMonthYear | $hijriMonthYear",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Action Buttons: বাংলা, হিজরি, ইংরেজি buttons on left, Date Picker [ 📅 ] and Month Navigation [ ← ] [ → ] on right
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 3 Calendar Toggle Buttons: বাংলা, হিজরি, ইংরেজি
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 1. Bangla Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showBangla) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showBangla) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    if (!(showBangla && !showEnglish && !showHijri)) {
                                        showBangla = !showBangla
                                    }
                                }
                                .testTag("toggle_bangla_calendar")
                        ) {
                            Text(
                                text = "বাংলা",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showBangla) colors.onHeaderPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        // 2. Hijri Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showHijri) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showHijri) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    if (!(showHijri && !showEnglish && !showBangla)) {
                                        showHijri = !showHijri
                                    }
                                }
                                .testTag("toggle_hijri_calendar")
                        ) {
                            Text(
                                text = "হিজরি",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showHijri) colors.onHeaderPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        // 3. English Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showEnglish) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showEnglish) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    if (!(showEnglish && !showBangla && !showHijri)) {
                                        showEnglish = !showEnglish
                                    }
                                }
                                .testTag("toggle_english_calendar")
                        ) {
                            Text(
                                text = "ইংরেজি",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showEnglish) colors.onHeaderPrimary else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Right controls: Calendar Icon Button [ 📅 ] + Month Navigation Arrows [ ← ] [ → ]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Modern Date Picker Button (supports jumping 100, 200, 300 years back or forward)
                        Surface(
                            shape = CircleShape,
                            color = colors.greenPillBg,
                            border = BorderStroke(1.dp, colors.green.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clickable { showDatePickerDialog = true }
                                .testTag("btn_calendar_date_picker")
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = if (isBn) "তারিখ বাছুন (১০০-৩০০ বছর অতীত/ভবিষ্যত)" else "Pick Date",
                                    tint = colors.green,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Previous Month Arrow [ ← ]
                        Surface(
                            shape = CircleShape,
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .clickable { viewModel.previousMonth() }
                                .testTag("btn_prev_month")
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isBn) "পূর্বের মাস" else "Previous Month",
                                    tint = colors.green,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Next Month Arrow [ → ]
                        Surface(
                            shape = CircleShape,
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .clickable { viewModel.nextMonth() }
                                .testTag("btn_next_month")
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = if (isBn) "পরের মাস" else "Next Month",
                                    tint = colors.green,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
                // Table Grid Card
                item {
                    var accumulatedDrag by remember { mutableFloatStateOf(0f) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bangla_calendar_table_card")
                            .pointerInput(uiState.displayedBanglaMonth, uiState.displayedBanglaYear) {
                                detectHorizontalDragGestures(
                                    onDragStart = { accumulatedDrag = 0f },
                                    onDragEnd = {
                                        if (accumulatedDrag > 35f) {
                                            viewModel.previousMonth()
                                        } else if (accumulatedDrag < -35f) {
                                            viewModel.nextMonth()
                                        }
                                        accumulatedDrag = 0f
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        accumulatedDrag += dragAmount
                                    }
                                )
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Column Headers: শুক্র, শনি, রবি, সোম, মঙ্গল, বুধ, বৃহঃ
                            val headerDays = if (isBn) listOf(
                                "শুক্র" to colors.fridayColor,
                                "শনি" to colors.bnNumeralColor,
                                "রবি" to colors.bnNumeralColor,
                                "সোম" to colors.bnNumeralColor,
                                "মঙ্গল" to colors.bnNumeralColor,
                                "বুধ" to colors.bnNumeralColor,
                                "বৃহঃ" to colors.bnNumeralColor
                            ) else listOf(
                                "Fri" to colors.fridayColor,
                                "Sat" to colors.bnNumeralColor,
                                "Sun" to colors.bnNumeralColor,
                                "Mon" to colors.bnNumeralColor,
                                "Tue" to colors.bnNumeralColor,
                                "Wed" to colors.bnNumeralColor,
                                "Thu" to colors.bnNumeralColor
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.headerBg)
                                    .padding(vertical = 10.dp)
                            ) {
                                headerDays.forEach { (label, col) ->
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = col,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            HorizontalDivider(color = colors.divider, thickness = 1.dp)

                            AnimatedContent(
                                targetState = (uiState.displayedBanglaYear * 12 + uiState.displayedBanglaMonth),
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        (slideInHorizontally(animationSpec = tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { width -> width } + fadeIn(tween(260)))
                                            .togetherWith(slideOutHorizontally(animationSpec = tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { width -> -width } + fadeOut(tween(200)))
                                    } else {
                                        (slideInHorizontally(animationSpec = tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { width -> -width } + fadeIn(tween(260)))
                                            .togetherWith(slideOutHorizontally(animationSpec = tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { width -> width } + fadeOut(tween(200)))
                                    }
                                },
                                label = "CalendarMonthGridSlide"
                            ) { _ ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    calendarGrid.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                    ) {
                                    week.forEachIndexed { cIndex, cell ->
                                        val isFriday = cIndex == 0
                                        val isToday = cell.date == LocalDate.now()
                                        val isCurrentMonth = cell.isCurrentMonth

                                        val cellBg = when {
                                            isToday -> colors.todayPeachBg
                                            else -> colors.cardBg
                                        }

                                        val cellBorder = when {
                                            isToday -> BorderStroke(1.5.dp, colors.green)
                                            else -> BorderStroke(0.5.dp, colors.divider)
                                        }

                                        val numeralColor = when {
                                            isToday -> colors.green
                                            !isCurrentMonth -> colors.overflowDayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.bnNumeralColor
                                        }

                                        val engDateColor = when {
                                            isToday -> colors.green
                                            !isCurrentMonth -> colors.overflowDayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.textSecondary
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .background(cellBg)
                                                .border(cellBorder)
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
                                            val bDayStr = NumberUtils.formatNumber(cell.unifiedDate.bangla.day, true)

                                            // Hijri Day string
                                            val hDayStr = NumberUtils.formatNumber(cell.unifiedDate.hijri.day, true)

                                            // Render according to active combination:
                                            if (showBangla && !showEnglish && !showHijri) {
                                                // ONLY Bangla
                                                Text(
                                                    text = bDayStr,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else if (showEnglish && !showBangla && !showHijri) {
                                                // ONLY English
                                                Text(
                                                    text = gDayText,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isFriday && isCurrentMonth) colors.fridayColor else numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else if (showHijri && !showEnglish && !showBangla) {
                                                // ONLY Hijri
                                                Text(
                                                    text = hDayStr,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.Emerald500,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else if (showBangla && showEnglish && !showHijri) {
                                                // Bangla + English
                                                Text(
                                                    text = gDayText,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = if (isFriday && isCurrentMonth) FontWeight.Bold else FontWeight.Normal,
                                                    color = engDateColor,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(end = 2.dp)
                                                )
                                                Text(
                                                    text = bDayStr,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else if (showBangla && showHijri && !showEnglish) {
                                                // Bangla + Hijri
                                                Text(
                                                    text = hDayStr,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.Emerald500,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(end = 2.dp)
                                                )
                                                Text(
                                                    text = bDayStr,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else if (showEnglish && showHijri && !showBangla) {
                                                // English + Hijri
                                                Text(
                                                    text = hDayStr,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.Emerald500,
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(start = 2.dp)
                                                )
                                                Text(
                                                    text = gDayText,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isFriday && isCurrentMonth) colors.fridayColor else numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            } else {
                                                // All 3 (Bangla + English + Hijri)
                                                Text(
                                                    text = hDayStr,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Palette.Emerald500,
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(start = 1.dp)
                                                )
                                                Text(
                                                    text = gDayText,
                                                    fontSize = 10.sp,
                                                    fontWeight = if (isFriday && isCurrentMonth) FontWeight.Bold else FontWeight.Normal,
                                                    color = engDateColor,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(end = 1.dp)
                                                )
                                                Text(
                                                    text = bDayStr,
                                                    fontSize = 18.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = numeralColor,
                                                    modifier = Modifier.align(Alignment.Center)
                                                )
                                            }

                                            // Bottom indicators (Tithi / Moon Phase / Event / Holiday)
                                            if (isCurrentMonth) {
                                                Row(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .padding(bottom = 1.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Moon icon (Purnima, Amavasya, Ekadashi)
                                                    if (cell.isPurnima) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(Palette.SunPeach)
                                                        )
                                                        Spacer(modifier = Modifier.width(1.dp))
                                                    } else if (cell.isAmavasya) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(colors.onHeaderPrimary)
                                                        )
                                                        Spacer(modifier = Modifier.width(1.dp))
                                                    } else if (cell.isEkadashi) {
                                                        Text(
                                                            text = "☽",
                                                            fontSize = 8.sp,
                                                            color = Palette.SunPeach,
                                                            modifier = Modifier.padding(end = 1.dp)
                                                        )
                                                    }

                                                    // Label
                                                    if (cell.bottomLabel != null) {
                                                        Text(
                                                            text = cell.bottomLabel,
                                                            fontSize = 7.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (cell.isHoliday) colors.fridayColor else Palette.SunPeach,
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(horizontal = 1.dp)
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                    border = BorderStroke(1.dp, colors.green.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 14.dp)
                        .clickable { onNavigateToDateDetail(uiState.selectedDate) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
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
                                    color = colors.greenPillBg,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = NumberUtils.formatNumber(selUnified.bangla.day, isBn),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.green
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${selUnified.bangla.day} ${selUnified.bangla.monthNameBn} ${selUnified.bangla.year} বঙ্গাব্দ",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${selUnified.dayOfWeekBn}, ${selUnified.gregorian.day} ${selUnified.gregorian.monthNameBn} ${selUnified.gregorian.year} খ্রিঃ | ${selUnified.hijri.day} ${selUnified.hijri.monthNameBn} ${selUnified.hijri.year} হিজরি",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "বিস্তারিত দেখুন",
                                tint = colors.green,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (holiday != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (holiday.isPublicHoliday) colors.fridayColor.copy(alpha = 0.12f) else colors.greenPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "★ ${holiday.nameBn} (${if (holiday.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক/ধর্মীয় দিবস"})",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (holiday.isPublicHoliday) colors.fridayColor else colors.green,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("সূর্যোদয় ও সূর্যাস্ত", fontSize = 11.5.sp, color = colors.textSecondary)
                                Text(
                                    "ভোর ${sunTimes.sunriseTime} - সন্ধ্যা ${sunTimes.sunsetTime}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("তিথি ও পক্ষ", fontSize = 11.5.sp, color = colors.textSecondary)
                                Text(
                                    "${tithiInfo.nameBn} (${tithiInfo.pakshaBn})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.green
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class SpecialDayRow(
    val date: LocalDate,
    val unified: UnifiedDate,
    val tithi: String,
    val holidayName: String?,
    val isPublicHoliday: Boolean
)

private data class BanglaGridCell(
    val date: LocalDate,
    val unifiedDate: UnifiedDate,
    val isCurrentMonth: Boolean,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean,
    val bottomLabel: String?,
    val isHoliday: Boolean,
    val gregorianMonthLabel: String?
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

        val bottomLabel = when {
            holiday != null -> holiday.nameBn.take(6)
            isPurnima -> "পূর্ণিমা"
            isAmavasya -> "অমাবস্যা"
            isEkadashi -> "একাদশী"
            else -> null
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
                gregorianMonthLabel = gMonthLabel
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
