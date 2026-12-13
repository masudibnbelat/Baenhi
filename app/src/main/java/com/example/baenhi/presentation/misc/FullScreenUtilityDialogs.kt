package com.example.baenhi.presentation.misc

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import com.example.baenhi.ui.theme.Palette

// =========================================================================
// 1. তারিখ পার্থক্য পূর্ণাঙ্গ ক্যালকুলেটর (Full Screen Date Difference Dialog)
// =========================================================================

@Composable
fun FullScreenDateDiffDialog(
    onDismiss: () -> Unit,
    isBn: Boolean = true
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val today = remember { LocalDate.now() }
    var startDate by remember { mutableStateOf(today.minusMonths(6)) }
    var endDate by remember { mutableStateOf(today) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    // Text inputs for direct date typing
    var startDayText by remember { mutableStateOf(startDate.dayOfMonth.toString()) }
    var startMonthText by remember { mutableStateOf(startDate.monthValue.toString()) }
    var startYearText by remember { mutableStateOf(startDate.year.toString()) }

    var endDayText by remember { mutableStateOf(endDate.dayOfMonth.toString()) }
    var endMonthText by remember { mutableStateOf(endDate.monthValue.toString()) }
    var endYearText by remember { mutableStateOf(endDate.year.toString()) }

    // Sync input values when dates change via preset
    fun updateInputsFromDates() {
        startDayText = startDate.dayOfMonth.toString()
        startMonthText = startDate.monthValue.toString()
        startYearText = startDate.year.toString()
        endDayText = endDate.dayOfMonth.toString()
        endMonthText = endDate.monthValue.toString()
        endYearText = endDate.year.toString()
    }

    // Calculations
    val earlierDate = if (startDate.isBefore(endDate)) startDate else endDate
    val laterDate = if (startDate.isBefore(endDate)) endDate else startDate

    val period = remember(earlierDate, laterDate) { Period.between(earlierDate, laterDate) }
    val totalDays = remember(earlierDate, laterDate) { ChronoUnit.DAYS.between(earlierDate, laterDate) }
    val totalWeeks = totalDays / 7
    val extraDays = totalDays % 7
    val totalHours = totalDays * 24
    val totalMinutes = totalHours * 60
    val totalSeconds = totalMinutes * 60

    // Calculate business days (excluding Fridays)
    val businessDays = remember(earlierDate, laterDate) {
        var days = 0
        var cur = earlierDate
        while (cur.isBefore(laterDate)) {
            if (cur.dayOfWeek != java.time.DayOfWeek.FRIDAY) {
                days++
            }
            cur = cur.plusDays(1)
        }
        days
    }

    val startBangla = remember(earlierDate) { BanglaCalendarEngine.fromLocalDate(earlierDate) }
    val endBangla = remember(laterDate) { BanglaCalendarEngine.fromLocalDate(laterDate) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = colors.headerBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isBn) "তারিখ পার্থক্য ক্যালকুলেটর" else "Date Difference Calculator",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green
                        )
                        Text(
                            text = if (isBn) "যেকোনো দুটি তারিখের মধ্যকার নিখুঁত ব্যবধান, দিন, সপ্তাহ ও কর্মদিবসের হিসাব"
                            else "Accurate duration, breakdown, weeks and business days between dates",
                            fontSize = 12.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                // Scrollable content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Date Inputs Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (isBn) "১. শুরুর তারিখ (From Date)" else "1. From Date",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DateNumberField(
                                        value = startDayText,
                                        onValueChange = {
                                            startDayText = it
                                            try {
                                                startDate = LocalDate.of(startYearText.toInt(), startMonthText.toInt(), it.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "দিন" else "Day",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DateNumberField(
                                        value = startMonthText,
                                        onValueChange = {
                                            startMonthText = it
                                            try {
                                                startDate = LocalDate.of(startYearText.toInt(), it.toInt(), startDayText.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "মাস" else "Month",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DateNumberField(
                                        value = startYearText,
                                        onValueChange = {
                                            startYearText = it
                                            try {
                                                startDate = LocalDate.of(it.toInt(), startMonthText.toInt(), startDayText.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "বছর" else "Year",
                                        modifier = Modifier.weight(1.4f)
                                    )
                                }
                                Text(
                                    text = "বাংলা: ${startBangla.day} ${startBangla.monthNameBn} ${startBangla.year} বঙ্গাব্দ",
                                    fontSize = 11.5.sp,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = if (isBn) "২. সমাপ্তি তারিখ (To Date)" else "2. To Date",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DateNumberField(
                                        value = endDayText,
                                        onValueChange = {
                                            endDayText = it
                                            try {
                                                endDate = LocalDate.of(endYearText.toInt(), endMonthText.toInt(), it.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "দিন" else "Day",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DateNumberField(
                                        value = endMonthText,
                                        onValueChange = {
                                            endMonthText = it
                                            try {
                                                endDate = LocalDate.of(endYearText.toInt(), it.toInt(), endDayText.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "মাস" else "Month",
                                        modifier = Modifier.weight(1f)
                                    )
                                    DateNumberField(
                                        value = endYearText,
                                        onValueChange = {
                                            endYearText = it
                                            try {
                                                endDate = LocalDate.of(it.toInt(), endMonthText.toInt(), endDayText.toInt())
                                            } catch (_: Exception) {}
                                        },
                                        label = if (isBn) "বছর" else "Year",
                                        modifier = Modifier.weight(1.4f)
                                    )
                                }
                                Text(
                                    text = "বাংলা: ${endBangla.day} ${endBangla.monthNameBn} ${endBangla.year} বঙ্গাব্দ",
                                    fontSize = 11.5.sp,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quick presets
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    QuickDiffChip(label = "+৩০ দিন") {
                                        endDate = startDate.plusDays(30)
                                        updateInputsFromDates()
                                    }
                                    QuickDiffChip(label = "+৯০ দিন") {
                                        endDate = startDate.plusDays(90)
                                        updateInputsFromDates()
                                    }
                                    QuickDiffChip(label = "+১ বছর") {
                                        endDate = startDate.plusYears(1)
                                        updateInputsFromDates()
                                    }
                                    QuickDiffChip(label = "আজকে") {
                                        endDate = today
                                        updateInputsFromDates()
                                    }
                                }
                            }
                        }
                    }

                    // 2. Primary Difference Result Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.5.dp, colors.green.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (isBn) "📊 বিস্তারিত ব্যবধান ফলাফল" else "Difference Breakdown",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // Highlight Primary Difference: X years, Y months, Z days
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.greenPillBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${NumberUtils.formatNumber(period.years, isBn)} বছর, ${NumberUtils.formatNumber(period.months, isBn)} মাস, ${NumberUtils.formatNumber(period.days, isBn)} দিন",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.green,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "অথবা সর্বমোট ${NumberUtils.formatNumber(totalDays, isBn)} দিন",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Detailed Metric Rows
                                MetricRow(
                                    label = if (isBn) "মোট দিন সংখ্যা:" else "Total Days:",
                                    value = "${NumberUtils.formatNumber(totalDays, isBn)} দিন"
                                )
                                MetricRow(
                                    label = if (isBn) "মোট সপ্তাহ:" else "Total Weeks:",
                                    value = "${NumberUtils.formatNumber(totalWeeks, isBn)} সপ্তাহ ${NumberUtils.formatNumber(extraDays, isBn)} দিন"
                                )
                                MetricRow(
                                    label = if (isBn) "কার্যদিবস (শুক্রবার ব্যতীত):" else "Working Days (Excl. Fri):",
                                    value = "${NumberUtils.formatNumber(businessDays, isBn)} দিন"
                                )
                                MetricRow(
                                    label = if (isBn) "মোট ঘণ্টা:" else "Total Hours:",
                                    value = "${NumberUtils.formatNumber(totalHours, isBn)} ঘণ্টা"
                                )
                                MetricRow(
                                    label = if (isBn) "মোট মিনিট:" else "Total Minutes:",
                                    value = "${NumberUtils.formatNumber(totalMinutes, isBn)} মিনিট"
                                )
                            }
                        }
                    }
                }

                // Close Button
                Surface(
                    color = colors.cardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.CoralRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isBn) "বন্ধ করুন" else "Close",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. যাকাত পূর্ণাঙ্গ ক্যালকুলেটর (Full Screen Zakat Calculator Dialog)
// =========================================================================

@Composable
fun FullScreenZakatCalculatorDialog(
    onDismiss: () -> Unit,
    isBn: Boolean = true
) {
    val colors = rememberAppColors()

    var cashInput by remember { mutableStateOf("") }
    var goldInput by remember { mutableStateOf("") }
    var silverInput by remember { mutableStateOf("") }
    var businessInput by remember { mutableStateOf("") }
    var otherInput by remember { mutableStateOf("") }
    var debtInput by remember { mutableStateOf("") }

    val cash = cashInput.toDoubleOrNull() ?: 0.0
    val gold = goldInput.toDoubleOrNull() ?: 0.0
    val silver = silverInput.toDoubleOrNull() ?: 0.0
    val business = businessInput.toDoubleOrNull() ?: 0.0
    val other = otherInput.toDoubleOrNull() ?: 0.0
    val debts = debtInput.toDoubleOrNull() ?: 0.0

    val grossWealth = cash + gold + silver + business + other
    val netWealth = (grossWealth - debts).coerceAtLeast(0.0)

    // Silver Nisab benchmark: 52.5 tola silver (~612.36g) approx BDT ~65,000 - 75,000
    val nisabThreshold = 70000.0
    val isNisabReached = netWealth >= nisabThreshold
    val zakatPayable = if (isNisabReached) netWealth * 0.025 else 0.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = colors.headerBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isBn) "যাকাত ক্যালকুলেটর" else "Zakat Calculator",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green
                        )
                        Text(
                            text = if (isBn) "ইসলামি শরীয়ত মোতাবেক নিসাব ও ২.৫% প্রদেয় যাকাত হিসাব"
                            else "Islamic Nisab assessment and 2.5% Zakat calculation",
                            fontSize = 12.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                // Scrollable content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Result Overview Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.5.dp, colors.green.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (isBn) "💰 প্রদেয় যাকাতের পরিমাণ (২.৫%):" else "Payable Zakat (2.5%):",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "৳ ${NumberUtils.formatNumber(zakatPayable.toLong(), isBn)}",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isNisabReached) colors.greenPillBg else Palette.SunPeach.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (isNisabReached) "✓ সম্পদ নিসাব পরিমাণ অতিক্রম করেছে (যাকাত ফরজ)"
                                        else "সম্পদ রৌপ্য নিসাব (প্রায় ৳৭০,০০০) অতিক্রম না করায় যাকাত ওয়াজিব নয়",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isNisabReached) colors.green else Palette.SunPeach,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Wealth input breakdown
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "সম্পদ ও সঞ্চয়ের বিবরণ (টাকায়):",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )

                                ZakatInputField(
                                    label = "১. নগদ টাকা ও ব্যাংক ব্যালেন্স",
                                    value = cashInput,
                                    onValueChange = { cashInput = it }
                                )
                                ZakatInputField(
                                    label = "২. সোনা ও সোনার অলঙ্কারের বর্তমান বাজারমূল্য",
                                    value = goldInput,
                                    onValueChange = { goldInput = it }
                                )
                                ZakatInputField(
                                    label = "৩. রূপা ও রূপার সামগ্রীর বাজারমূল্য",
                                    value = silverInput,
                                    onValueChange = { silverInput = it }
                                )
                                ZakatInputField(
                                    label = "৪. ব্যবসায়ের পণ্য, স্টক ও নগদ চলতি মূলধন",
                                    value = businessInput,
                                    onValueChange = { businessInput = it }
                                )
                                ZakatInputField(
                                    label = "৫. অন্যান্য যাকাতযোগ্য সঞ্চয় / বন্ড / শেয়ার",
                                    value = otherInput,
                                    onValueChange = { otherInput = it }
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(color = colors.divider, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(4.dp))

                                ZakatInputField(
                                    label = "৬. তাৎক্ষণিক পরিশোধযোগ্য ঋণ ও দেনা (বাদ যাবে)",
                                    value = debtInput,
                                    onValueChange = { debtInput = it }
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("মোট নিট যাকাতযোগ্য সম্পদ:", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text("৳ ${NumberUtils.formatNumber(netWealth.toLong(), isBn)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.green)
                                }
                            }
                        }
                    }

                    // Quran & Rules
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "📖 যাকাত সম্পর্কিত জরুরি জ্ঞাতব্য:",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "• নিসাবের মানদণ্ড: ৭.৫ তোলা সোনা অথবা ৫২.৫ তোলা রূপা বা তার সমমূল্যের সম্পদ এক চান্দ্র বছর পূর্ণ হলে ২.৫% (৪০ ভাগের ১ ভাগ) যাকাত দেওয়া ফরজ।",
                                    fontSize = 12.5.sp,
                                    color = colors.textPrimary,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "• সূরা আত-তাওবাহ (আয়াত ৬০): যাকাতের ৮টি খাত—ফকির, মিসকিন, যাকাত কর্মকর্তা, নওমুসলিম, দাসমুক্তি, ঋণগ্রস্ত, আল্লাহর পথ এবং মুসাফির।",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // Close Button
                Surface(
                    color = colors.cardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.CoralRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isBn) "বন্ধ করুন" else "Close",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZakatInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = rememberAppColors()
    Column {
        Text(text = label, fontSize = 12.sp, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("০", fontSize = 13.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedBorderColor = colors.green,
                unfocusedBorderColor = colors.border
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}


@Composable
private fun DateNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 4) onValueChange(it) },
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedBorderColor = colors.green,
            unfocusedBorderColor = colors.border
        ),
        modifier = modifier
    )
}

@Composable
private fun RowScope.QuickDiffChip(label: String, onClick: () -> Unit) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = colors.green,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 5.dp)
        )
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    val colors = rememberAppColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = colors.textSecondary)
        Text(text = value, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
    }
}


// =========================================================================
// 2. দিন গণনা ও বার্ষিক অগ্রগতি ফুল-স্ক্রিন মডেল (Full Screen Day Counter)
// =========================================================================

data class FestivalCountdown(
    val titleBn: String,
    val targetDate: LocalDate,
    val categoryBn: String
)

@Composable
fun FullScreenDayCountDialog(
    onDismiss: () -> Unit,
    isBn: Boolean = true
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val today = remember { LocalDate.now() }
    val isLeapYear = today.isLeapYear
    val totalYearDays = if (isLeapYear) 366 else 365
    val daysPassed = today.dayOfYear
    val daysRemaining = totalYearDays - daysPassed
    val yearPercent = (daysPassed.toFloat() / totalYearDays.toFloat()) * 100f

    // Current Bangla Date & Season
    val banglaDate = remember(today) { BanglaCalendarEngine.fromLocalDate(today) }
    val banglaMonthDays = BanglaCalendarEngine.getMonthDays(banglaDate.year)
    val totalBanglaYearDays = banglaMonthDays.sum()

    // Days elapsed in current Bangla year
    var bDaysPassed = 0
    for (m in 0 until (banglaDate.month - 1)) {
        bDaysPassed += banglaMonthDays[m]
    }
    bDaysPassed += banglaDate.day
    val bDaysRemaining = totalBanglaYearDays - bDaysPassed
    val bYearPercent = (bDaysPassed.toFloat() / totalBanglaYearDays.toFloat()) * 100f

    // Days left in current season (each season is ~2 months)
    val seasonMonthIndex = (banglaDate.month - 1) % 2
    val daysLeftInSeason = if (seasonMonthIndex == 0) {
        (banglaMonthDays[banglaDate.month - 1] - banglaDate.day) + banglaMonthDays[banglaDate.month]
    } else {
        banglaMonthDays[banglaDate.month - 1] - banglaDate.day
    }

    // Upcoming National & Religious Festivals (Approx/Exact dates for current/next cycle)
    val upcomingEvents = remember(today) {
        val y = today.year
        listOf(
            FestivalCountdown("আন্তর্জাতিক মাতৃভাষা দিবস", LocalDate.of(if (today.isAfter(LocalDate.of(y, 2, 21))) y + 1 else y, 2, 21), "জাতীয় দিবস"),
            FestivalCountdown("পবিত্র শবে কদর", LocalDate.of(if (today.isAfter(LocalDate.of(y, 3, 17))) y + 1 else y, 3, 17), "ধর্মীয় উৎসব"),
            FestivalCountdown("পবিত্র ঈদুল ফিতর", LocalDate.of(if (today.isAfter(LocalDate.of(y, 3, 20))) y + 1 else y, 3, 20), "ধর্মীয় উৎসব"),
            FestivalCountdown("স্বাধীনতা ও জাতীয় দিবস", LocalDate.of(if (today.isAfter(LocalDate.of(y, 3, 26))) y + 1 else y, 3, 26), "জাতীয় দিবস"),
            FestivalCountdown("পহেলা বৈশাখ (বাংলা নববর্ষ)", LocalDate.of(if (today.isAfter(LocalDate.of(y, 4, 14))) y + 1 else y, 4, 14), "ঐতিহ্য ও সংস্কৃতি"),
            FestivalCountdown("পবিত্র ঈদুল আজহা (কোরবানি)", LocalDate.of(if (today.isAfter(LocalDate.of(y, 5, 27))) y + 1 else y, 5, 27), "ধর্মীয় উৎসব"),
            FestivalCountdown("পবিত্র আশুরা (১০ মহররম)", LocalDate.of(if (today.isAfter(LocalDate.of(y, 6, 26))) y + 1 else y, 6, 26), "ধর্মীয় দিবস"),
            FestivalCountdown("শ্রীকৃষ্ণের জন্মাষ্টমী", LocalDate.of(if (today.isAfter(LocalDate.of(y, 9, 4))) y + 1 else y, 9, 4), "ধর্মীয় উৎসব"),
            FestivalCountdown("শারদীয় দুর্গাপূজা (বিজয়া দশমী)", LocalDate.of(if (today.isAfter(LocalDate.of(y, 10, 20))) y + 1 else y, 10, 20), "ধর্মীয় উৎসব"),
            FestivalCountdown("মহান বিজয় দিবস", LocalDate.of(if (today.isAfter(LocalDate.of(y, 12, 16))) y + 1 else y, 12, 16), "জাতীয় দিবস")
        ).sortedBy { ChronoUnit.DAYS.between(today, it.targetDate) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = colors.headerBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isBn) "চলতি বছর ও দিন গণনা" else "Year Day Counter & Timeline",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green
                        )
                        Text(
                            text = if (isBn) "বছরের অগ্রগতি, ঋতু পরিবর্তন এবং আসন্ন প্রধান উৎসবসমূহের কাউন্টডাউন"
                            else "Year progress, season tracking, and festival countdowns",
                            fontSize = 12.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Gregorian Year Progress
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📅 ইংরেজি সন ${NumberUtils.formatNumber(today.year, isBn)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${"%.1f".format(yearPercent)}% সম্পন্ন",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.green
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { yearPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = colors.green,
                                    trackColor = colors.screenBg
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("অতিক্রান্ত দিন", fontSize = 12.sp, color = colors.textSecondary)
                                        Text(
                                            "${NumberUtils.formatNumber(daysPassed, isBn)} দিন",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("বছর শেষ হতে বাকি", fontSize = 12.sp, color = colors.textSecondary)
                                        Text(
                                            "${NumberUtils.formatNumber(daysRemaining, isBn)} দিন",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.green
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Bangla Year & Season Progress
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🌾 বাংলা সন ${NumberUtils.formatNumber(banglaDate.year, isBn)} বঙ্গাব্দ",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${"%.1f".format(bYearPercent)}% সম্পন্ন",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Palette.SunPeach
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { bYearPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Palette.SunPeach,
                                    trackColor = colors.screenBg
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.greenPillBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("বর্তমান ঋতু:", fontSize = 12.sp, color = colors.textSecondary)
                                            Text(
                                                "${banglaDate.seasonBn} কাল",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.green
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("ঋতু সমাপ্ত হতে বাকি:", fontSize = 12.sp, color = colors.textSecondary)
                                            Text(
                                                "প্রায় ${NumberUtils.formatNumber(daysLeftInSeason, isBn)} দিন",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Upcoming Major Events Countdown
                    item {
                        Text(
                            text = if (isBn) "⏳ আসন্ন প্রধান উৎসব ও দিবসের কাউন্টডাউন:" else "Upcoming Festival Countdowns:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }

                    items(upcomingEvents.size) { index ->
                        val ev = upcomingEvents[index]
                        val diff = ChronoUnit.DAYS.between(today, ev.targetDate)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ev.titleBn,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${ev.categoryBn} • ${ev.targetDate.dayOfMonth} ${CalendarConversionEngine.GREGORIAN_MONTHS_BN[ev.targetDate.monthValue - 1]} ${ev.targetDate.year}",
                                        fontSize = 11.5.sp,
                                        color = colors.textSecondary
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (diff <= 7) Palette.CoralRed.copy(alpha = 0.15f) else colors.greenPillBg
                                ) {
                                    Text(
                                        text = if (diff == 0L) "আজকে!" else "আর ${NumberUtils.formatNumber(diff, isBn)} দিন",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (diff <= 7) Palette.CoralRed else colors.green,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Close Button
                Surface(
                    color = colors.cardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.CoralRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isBn) "বন্ধ করুন" else "Close",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}


// =========================================================================
// 3. ক্বিবলা কম্পাস ও ডিজিটাল দিক নির্ণয় ফুল-স্ক্রিন মডেল (Full Screen Compass)
// =========================================================================

@Composable
fun FullScreenCompassDialog(
    onDismiss: () -> Unit,
    isBn: Boolean = true
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark
    val context = LocalContext.current

    // Sensor State
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val orientationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION)

        val targetSensor = rotationVectorSensor ?: orientationSensor
        if (targetSensor == null) {
            hasCompassSensor = false
        }

        val listener = object : SensorEventListener {
            val rotationMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)
                    val degrees = (Math.toDegrees(orientationAngles[0].toDouble()) + 360) % 360
                    azimuth = degrees.toFloat()
                } else if (event.sensor.type == Sensor.TYPE_ORIENTATION) {
                    azimuth = event.values[0]
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (targetSensor != null) {
            sensorManager.registerListener(listener, targetSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    // Smooth animated rotation
    val animatedAzimuth by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = tween(150),
        label = "CompassRotation"
    )

    // Qibla direction from Bangladesh is ~278° (Kaaba)
    val qiblaAngle = 278f
    val diffToQibla = abs((azimuth - qiblaAngle + 540) % 360 - 180)
    val isAlignedWithQibla = diffToQibla <= 5f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = colors.headerBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (isBn) "ক্বিবলা ও ডিজিটাল দিক নির্ণয়" else "Qibla & Compass Direction",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.green
                        )
                        Text(
                            text = if (isBn) "বাংলাদেশ থেকে পবিত্র কাবা শরীফের সঠিক দিক ও ডিজিটাল কম্পাস"
                            else "Live compass and accurate Qibla direction towards Holy Kaaba",
                            fontSize = 12.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Compass Dial Display
                    item {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(240.dp)
                                .clip(CircleShape)
                                .background(colors.cardBg)
                                .border(BorderStroke(3.dp, if (isAlignedWithQibla) colors.green else colors.border), CircleShape)
                        ) {
                            // Rotating Compass Card
                            Canvas(modifier = Modifier.fillMaxSize().rotate(animatedAzimuth)) {
                                val center = Offset(size.width / 2, size.height / 2)
                                val radius = size.width / 2 - 20.dp.toPx()

                                // Cardinal ticks
                                for (i in 0 until 360 step 15) {
                                    val angleRad = Math.toRadians((i - 90).toDouble())
                                    val isMajor = i % 90 == 0
                                    val tickLen = if (isMajor) 14.dp.toPx() else 6.dp.toPx()
                                    val startX = center.x + (radius - tickLen) * kotlin.math.cos(angleRad).toFloat()
                                    val startY = center.y + (radius - tickLen) * kotlin.math.sin(angleRad).toFloat()
                                    val endX = center.x + radius * kotlin.math.cos(angleRad).toFloat()
                                    val endY = center.y + radius * kotlin.math.sin(angleRad).toFloat()

                                    drawLine(
                                        color = if (isMajor) (if (i == 0) Palette.CoralRed else colors.textPrimary) else colors.divider,
                                        start = Offset(startX, startY),
                                        end = Offset(endX, endY),
                                        strokeWidth = if (isMajor) 2.5f else 1.2f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Fixed Center Needle & Qibla Direction Indicator
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Navigation,
                                    contentDescription = null,
                                    tint = if (isAlignedWithQibla) colors.green else Palette.CoralRed,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${NumberUtils.formatNumber(azimuth.toInt(), isBn)}°",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    // 2. Qibla Alignment Status Badge
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAlignedWithQibla) colors.greenPillBg else colors.cardBg,
                            border = BorderStroke(1.dp, if (isAlignedWithQibla) colors.green else colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isAlignedWithQibla) "🕋" else "🧭",
                                    fontSize = 26.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isAlignedWithQibla) "আলহামদুলিল্লাহ! আপনি সঠিক ক্বিবলামুখী আছেন"
                                        else "ক্বিবলার দিক: পশ্চিম-দক্ষিণ-পশ্চিম (প্রায় ২৭৮°)",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAlignedWithQibla) colors.green else colors.textPrimary
                                    )
                                    Text(
                                        text = if (isAlignedWithQibla) "ফোনের মুখ যেদিকে আছে সেদিকে সালাত আদায় করতে পারেন।"
                                        else "ডিভাইসটি সোজা সমান্তরালে ধরে ক্বিবলার তীরচিহ্নের সাথে মেলান।",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 3. Division-wise Qibla Angle Reference Table
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "📍 বিভাগভিত্তিক ক্বিবলার নিখুঁত কোণ (Degree):",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                val divisions = listOf(
                                    "ঢাকা" to "২৭৭.৮° (পশ্চিম-দক্ষিণ)",
                                    "চট্টগ্রাম" to "২৭৫.২° (পশ্চিম-দক্ষিণ)",
                                    "সিলেট" to "২৭৯.৫° (পশ্চিম-দক্ষিণ)",
                                    "রাজশাহী" to "২৭৯.১° (পশ্চিম-দক্ষিণ)",
                                    "খুলনা" to "২৭৬.৮° (পশ্চিম-দক্ষিণ)",
                                    "বরিশাল" to "২৭৫.৮° (পশ্চিম-দক্ষিণ)",
                                    "রংপুর" to "২৮০.২° (পশ্চিম-দক্ষিণ)",
                                    "ময়মনসিংহ" to "২৭৮.৪° (পশ্চিম-দক্ষিণ)"
                                )

                                divisions.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pair[0].first, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                            Text(pair[0].second, fontSize = 11.5.sp, color = colors.textSecondary)
                                        }
                                        if (pair.size > 1) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(pair[1].first, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                                Text(pair[1].second, fontSize = 11.5.sp, color = colors.textSecondary)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = colors.divider, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "🕋 পবিত্র মক্কা মুকাররমা: ২১.৪২২৫° উত্তর, ৩৯.৮২৬২° পূর্ব | দূরত্ব: প্রায় ৫,১৪০ কিমি",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                // Close Button
                Surface(
                    color = colors.cardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.CoralRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = if (isBn) "বন্ধ করুন" else "Close",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
