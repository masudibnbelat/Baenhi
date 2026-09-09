package com.example.presentation.calendar

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.calendar.BanglaCalendarEngine
import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.CalendarConversionEngine
import com.example.domain.calendar.HijriCalendarEngine
import com.example.domain.calendar.UnifiedDate
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import java.time.LocalDate
import java.time.YearMonth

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
    val useBengali = uiState.settings.bengaliNumerals

    var specialDaysFilterOnly by remember { mutableStateOf(false) }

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
            // Header (Image 2 style)
            item {
                val monthNameBn = BanglaCalendarEngine.MONTHS_BN[(uiState.displayedBanglaMonth - 1).coerceIn(0, 11)]
                val yearBn = NumberUtils.formatNumber(uiState.displayedBanglaYear, true)
                val gMonthStart = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 2) % 12)].take(3).uppercase()
                val gMonthEnd = CalendarConversionEngine.GREGORIAN_MONTHS_EN[((uiState.displayedBanglaMonth + 3) % 12)].take(3).uppercase()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$monthNameBn $yearBn",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green
                        )
                        Text(
                            text = "$gMonthStart-$gMonthEnd (${uiState.displayedGregorianYear})",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (colors.isDark) Color(0xFF81C784) else Color(0xFF4CAF50)
                        )
                    }

                    // 3 Calendar Toggle Buttons: English (EN), Bangla (বাং), Hijri (হিজ)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 1. English Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showEnglish) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showEnglish) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    // Keep at least one active, or toggle
                                    if (showEnglish && !showBangla && !showHijri) {
                                        // cannot turn off the last remaining
                                    } else {
                                        showEnglish = !showEnglish
                                    }
                                }
                                .testTag("toggle_english_calendar")
                        ) {
                            Text(
                                text = "EN",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showEnglish) Color.White else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }

                        // 2. Bangla Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showBangla) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showBangla) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    if (showBangla && !showEnglish && !showHijri) {
                                        // cannot turn off the last remaining
                                    } else {
                                        showBangla = !showBangla
                                    }
                                }
                                .testTag("toggle_bangla_calendar")
                        ) {
                            Text(
                                text = "বাং",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showBangla) Color.White else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }

                        // 3. Hijri Calendar Toggle
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showHijri) colors.green else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (showHijri) colors.green else colors.border),
                            modifier = Modifier
                                .clickable {
                                    if (showHijri && !showEnglish && !showBangla) {
                                        // cannot turn off the last remaining
                                    } else {
                                        showHijri = !showHijri
                                    }
                                }
                                .testTag("toggle_hijri_calendar")
                        ) {
                            Text(
                                text = "হিজ",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showHijri) Color.White else colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Filter Chips & Month Navigation (Image 2 style)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "সম্পূর্ণ মাস"
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (!specialDaysFilterOnly) colors.green else Color.Transparent,
                        border = if (specialDaysFilterOnly) BorderStroke(1.2.dp, colors.green) else null,
                        modifier = Modifier.clickable { specialDaysFilterOnly = false }
                    ) {
                        Text(
                            text = "সম্পূর্ণ মাস",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (!specialDaysFilterOnly) Color.White else colors.green,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }

                    // "বিশেষ দিন সমূহ"
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (specialDaysFilterOnly) colors.green else Color.Transparent,
                        border = if (!specialDaysFilterOnly) BorderStroke(1.2.dp, colors.green) else null,
                        modifier = Modifier.clickable { specialDaysFilterOnly = true }
                    ) {
                        Text(
                            text = "বিশেষ দিন সমূহ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (specialDaysFilterOnly) Color.White else colors.green,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Month Prev / Next buttons
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.previousMonth() },
                            modifier = Modifier.size(34.dp).testTag("btn_prev_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "পূর্বের মাস", tint = colors.green)
                        }
                        IconButton(
                            onClick = { viewModel.nextMonth() },
                            modifier = Modifier.size(34.dp).testTag("btn_next_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "পরের মাস", tint = colors.green)
                        }
                    }
                }
            }

            if (!specialDaysFilterOnly) {
                // Table Grid Card (Image 2 style)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bangla_calendar_table_card"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Column Headers: শুক্র, শনি, রবি, সোম, মঙ্গল, বুধ, বৃহঃ
                            val headerDays = listOf(
                                "শুক্র" to colors.fridayColor,
                                "শনি" to colors.bnNumeralColor,
                                "রবি" to colors.bnNumeralColor,
                                "সোম" to colors.bnNumeralColor,
                                "মঙ্গল" to colors.bnNumeralColor,
                                "বুধ" to colors.bnNumeralColor,
                                "বৃহঃ" to colors.bnNumeralColor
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

                                        val numeralColor = when {
                                            !isCurrentMonth -> colors.overflowDayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.bnNumeralColor
                                        }

                                        val engDateColor = when {
                                            !isCurrentMonth -> colors.overflowDayColor
                                            isFriday -> colors.fridayColor
                                            else -> colors.textSecondary
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .background(cellBg)
                                                .border(BorderStroke(0.5.dp, colors.divider))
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
                                                    color = Color(0xFF10B981),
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
                                                    color = Color(0xFF10B981),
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
                                                    color = Color(0xFF10B981),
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
                                                    color = Color(0xFF10B981),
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
                                                                .background(Color(0xFFFF9800))
                                                        )
                                                        Spacer(modifier = Modifier.width(1.dp))
                                                    } else if (cell.isAmavasya) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .clip(CircleShape)
                                                                .background(if (colors.isDark) Color.White else Color.Black)
                                                        )
                                                        Spacer(modifier = Modifier.width(1.dp))
                                                    } else if (cell.isEkadashi) {
                                                        Text(
                                                            text = "☽",
                                                            fontSize = 8.sp,
                                                            color = Color(0xFFFF9800),
                                                            modifier = Modifier.padding(end = 1.dp)
                                                        )
                                                    }

                                                    // Label
                                                    if (cell.bottomLabel != null) {
                                                        Text(
                                                            text = cell.bottomLabel,
                                                            fontSize = 7.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (cell.isHoliday) colors.fridayColor else Color(0xFFE65100),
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

                // Selected Date Summary Card
                item {
                    val unified = uiState.selectedUnifiedDate
                    val bDay = NumberUtils.formatNumber(unified.bangla.day, true)
                    val bYear = NumberUtils.formatNumber(unified.bangla.year, true)
                    val gDay = "%02d".format(unified.gregorian.day)
                    val gYear = unified.gregorian.year.toString()
                    val hDay = NumberUtils.formatNumber(unified.hijri.day, true)

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDateDetail(uiState.selectedDate) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        val primaryHeading = when {
                            showBangla -> "${unified.dayOfWeekBn}, $bDay ${unified.bangla.monthNameBn} $bYear"
                            showEnglish -> "${unified.dayOfWeekBn}, $gDay ${unified.gregorian.monthNameBn} $gYear"
                            else -> "${unified.dayOfWeekBn}, $hDay ${unified.hijri.monthNameBn} ${NumberUtils.formatNumber(unified.hijri.year, true)}"
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = primaryHeading,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                TextButton(onClick = { onNavigateToDateDetail(uiState.selectedDate) }) {
                                    Text("বিস্তারিত >", color = colors.green, fontWeight = FontWeight.Bold)
                                }
                            }

                            val subLines = mutableListOf<String>()
                            if (showBangla && primaryHeading.contains(unified.bangla.monthNameBn).not()) {
                                subLines.add("বাংলা: $bDay ${unified.bangla.monthNameBn} $bYear")
                            }
                            if (showEnglish && primaryHeading.contains(unified.gregorian.monthNameBn).not()) {
                                subLines.add("ইংরেজি: $gDay ${unified.gregorian.monthNameBn} $gYear")
                            }
                            if (showHijri && primaryHeading.contains(unified.hijri.monthNameBn).not()) {
                                subLines.add("হিজরি: $hDay ${unified.hijri.monthNameBn} ${NumberUtils.formatNumber(unified.hijri.year, true)}")
                            }
                            if (subLines.isNotEmpty()) {
                                Text(
                                    text = subLines.joinToString(" | "),
                                    fontSize = 13.5.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                // "বিশেষ দিন সমূহ" list view for the month
                items(specialDays) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.selectDate(item.date)
                                onNavigateToDateDetail(item.date)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (item.isPublicHoliday) colors.fridayColor.copy(alpha = 0.15f) else colors.greenPillBg,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = NumberUtils.formatNumber(item.unified.bangla.day, true),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isPublicHoliday) colors.fridayColor else colors.green
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.holidayName ?: item.tithi,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isPublicHoliday) colors.fridayColor else colors.textPrimary
                                )
                                Text(
                                    text = "${item.unified.dayOfWeekBn}, ${item.unified.gregorian.day} ${item.unified.gregorian.monthNameBn} | ${item.tithi}",
                                    fontSize = 12.5.sp,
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
