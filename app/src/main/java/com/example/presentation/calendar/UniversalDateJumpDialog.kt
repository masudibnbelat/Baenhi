package com.example.presentation.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.calendar.BanglaCalendarEngine
import com.example.domain.calendar.HijriCalendarEngine
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import java.time.LocalDate

/**
 * Simplified 3-Option Date Picker Dialog:
 * - Option 1: বাংলা (Bangla)
 * - Option 2: ইংরেজি (English)
 * - Option 3: হিজরি (Hijri)
 * Select Year -> Select Month -> Directly shows in calendar!
 */
@Composable
fun UniversalDateJumpDialog(
    initialDate: LocalDate,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val colors = rememberAppColors()

    // 0: বাংলা, 1: ইংরেজি, 2: হিজরি
    var selectedCalendar by remember { mutableIntStateOf(0) }

    val initialBangla = remember(initialDate) { BanglaCalendarEngine.fromLocalDate(initialDate) }
    val initialHijri = remember(initialDate) { HijriCalendarEngine.fromLocalDate(initialDate, 0) }

    var banglaYear by remember { mutableIntStateOf(initialBangla.year) }
    var englishYear by remember { mutableIntStateOf(initialDate.year) }
    var hijriYear by remember { mutableIntStateOf(initialHijri.year) }

    var selectedMonth by remember { mutableIntStateOf(initialBangla.month) }
    var showYearGridDialog by remember { mutableStateOf(false) }

    fun applyAndShow(monthIdx: Int) {
        val targetDate = when (selectedCalendar) {
            0 -> {
                try {
                    BanglaCalendarEngine.toLocalDate(banglaYear, monthIdx, 1)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            }
            1 -> {
                try {
                    LocalDate.of(englishYear, monthIdx, 1)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            }
            else -> {
                try {
                    HijriCalendarEngine.toLocalDate(hijriYear, monthIdx, 1, 0)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            }
        }
        onDateSelected(targetDate)
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardBg,
            border = BorderStroke(1.2.dp, colors.border),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
                .testTag("dialog_universal_date_picker")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top Title & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBn) "তারিখ নির্বাচন করুন" else "Select Date",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = colors.textSecondary
                        )
                    }
                }

                // 2. The 3 Options: বাংলা | ইংরেজি | হিজরি
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.screenBg)
                        .border(BorderStroke(1.dp, colors.border), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val calendarTabs = listOf("বাংলা", "ইংরেজি", "হিজরি")
                    calendarTabs.forEachIndexed { index, title ->
                        val isSelected = selectedCalendar == index
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) colors.green else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedCalendar = index
                                    selectedMonth = when (index) {
                                        0 -> initialBangla.month
                                        1 -> initialDate.monthValue
                                        else -> initialHijri.month
                                    }
                                }
                        ) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                // 3. Select Year: "বছর নির্বাচন"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBn) "বছর নির্বাচন" else "Select Year",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous Year Button
                        Surface(
                            shape = CircleShape,
                            color = colors.greenPillBg,
                            border = BorderStroke(1.dp, colors.green.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clickable {
                                    when (selectedCalendar) {
                                        0 -> banglaYear--
                                        1 -> englishYear--
                                        else -> hijriYear--
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "পূর্ববর্তী বছর",
                                    tint = colors.green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Current Year Display (Clickable to pick any year)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.greenPillBg,
                            border = BorderStroke(1.2.dp, colors.green),
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .clickable { showYearGridDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val curYear = when (selectedCalendar) {
                                    0 -> banglaYear
                                    1 -> englishYear
                                    else -> hijriYear
                                }
                                Text(
                                    text = NumberUtils.formatNumber(curYear, isBn),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "বছর বাছুন",
                                    tint = colors.green,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        // Next Year Button
                        Surface(
                            shape = CircleShape,
                            color = colors.greenPillBg,
                            border = BorderStroke(1.dp, colors.green.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clickable {
                                    when (selectedCalendar) {
                                        0 -> banglaYear++
                                        1 -> englishYear++
                                        else -> hijriYear++
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "পরবর্তী বছর",
                                    tint = colors.green,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Select Month: "মাস নির্বাচন"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBn) "মাস নির্বাচন করুন (ক্লিক করলে সরাসরি ক্যালেন্ডারে যাবে)" else "Select Month (Directly jumps to calendar)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )

                    val monthsList = when (selectedCalendar) {
                        0 -> BanglaCalendarEngine.MONTHS_BN
                        1 -> listOf(
                            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল",
                            "মে", "জুন", "জুলাই", "আগস্ট",
                            "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
                        )
                        else -> HijriCalendarEngine.MONTHS_BN
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (row in 0 until 4) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (col in 0 until 3) {
                                    val monthIdx = row * 3 + col + 1
                                    val monthName = monthsList.getOrElse(monthIdx - 1) { "" }
                                    val isCurMonth = selectedMonth == monthIdx

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCurMonth) colors.green else colors.screenBg,
                                        border = BorderStroke(1.dp, if (isCurMonth) colors.green else colors.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedMonth = monthIdx
                                                applyAndShow(monthIdx)
                                            }
                                    ) {
                                        Text(
                                            text = monthName,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (isCurMonth) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCurMonth) Color.White else colors.textPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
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

    // Quick Year Selector Dialog (When user clicks the year pill)
    if (showYearGridDialog) {
        val curYear = when (selectedCalendar) {
            0 -> banglaYear
            1 -> englishYear
            else -> hijriYear
        }
        val yearList = remember(curYear) {
            ((curYear - 60)..(curYear + 60)).toList()
        }
        val initialScrollIndex = remember(yearList, curYear) {
            yearList.indexOf(curYear).coerceAtLeast(0)
        }
        val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = (initialScrollIndex - 6).coerceAtLeast(0))

        Dialog(onDismissRequest = { showYearGridDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(380.dp)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isBn) "বছর নির্বাচন করুন" else "Select Year",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        state = gridState,
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(yearList) { yearItem ->
                            val isSelected = yearItem == curYear
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) colors.green else colors.screenBg,
                                border = BorderStroke(1.dp, if (isSelected) colors.green else colors.border),
                                modifier = Modifier.clickable {
                                    when (selectedCalendar) {
                                        0 -> banglaYear = yearItem
                                        1 -> englishYear = yearItem
                                        else -> hijriYear = yearItem
                                    }
                                    showYearGridDialog = false
                                }
                            ) {
                                Text(
                                    text = NumberUtils.formatNumber(yearItem, isBn),
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    TextButton(onClick = { showYearGridDialog = false }) {
                        Text(if (isBn) "বাতিল" else "Cancel", color = colors.green)
                    }
                }
            }
        }
    }
}
