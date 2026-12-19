package com.example.baenhi.presentation.calendar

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
import androidx.compose.animation.togetherWith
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
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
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
    hijriAdjustment: Int = 0,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val colors = rememberAppColors()

    // 0: বাংলা, 1: ইংরেজি, 2: হিজরি
    var selectedCalendar by remember { mutableIntStateOf(0) }

    val initialBangla = remember(initialDate) { BanglaCalendarEngine.fromLocalDate(initialDate) }
    val initialHijri = remember(initialDate, hijriAdjustment) {
        HijriCalendarEngine.fromLocalDate(initialDate, hijriAdjustment)
    }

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
                    HijriCalendarEngine.toLocalDate(hijriYear, monthIdx, 1, hijriAdjustment)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            }
        }
        onDateSelected(targetDate)
        onDismiss()
    }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "তারিখ নির্বাচন করুন" else "Select Date",
        subtitle = if (isBn) "যেকোনো দিনে লাফ দিন" else "Jump to any day",
        style = AppDialogStyle.Centered,
        scrollable = true,
        testTag = "dialog_universal_date_picker"
    ) {
        // আজ button inside the modal (moved from calendar page).
        androidx.compose.material3.Button(
            onClick = {
                onDateSelected(LocalDate.now())
                onDismiss()
            },
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(
                text = if (isBn) "📆 আজকের তারিখে যান" else "📆 Go to today",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(12.dp))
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
                    color = if (isSelected) colors.primary else Color.Transparent,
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
                        color = if (isSelected) colors.onPrimary else colors.textSecondary,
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
                    color = colors.primaryPillBg,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clickable {
                            when (selectedCalendar) {
                                0 -> banglaYear--
                                1 -> englishYear--
                                else -> hijriYear--
                            }
                        }
                ) {
                    // >=48dp touch target for the previous-year arrow.
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পূর্ববর্তী বছর",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Current Year Display (Clickable to pick any year)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryPillBg,
                    border = BorderStroke(1.2.dp, colors.primary),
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
                            color = colors.primary
                        )
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "বছর বাছুন",
                            tint = colors.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Next Year Button
                Surface(
                    shape = CircleShape,
                    color = colors.primaryPillBg,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clickable {
                            when (selectedCalendar) {
                                0 -> banglaYear++
                                1 -> englishYear++
                                else -> hijriYear++
                            }
                        }
                ) {
                    // >=48dp touch target for the next-year arrow.
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "পরবর্তী বছর",
                            tint = colors.primary,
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

            androidx.compose.animation.AnimatedContent(
                targetState = selectedCalendar,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(280)) +
                        androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(280)) { it / 4 }) togetherWith
                        (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(280)) +
                            androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(280)) { -it / 4 })
                },
                label = "calendarSwitch"
            ) { calendar ->
            val animatedMonths = when (calendar) {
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
                            val monthName = animatedMonths.getOrElse(monthIdx - 1) { "" }
                            val isCurMonth = selectedMonth == monthIdx

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurMonth) colors.primary else colors.cardBg,
                                border = BorderStroke(1.dp, if (isCurMonth) colors.primary else colors.border),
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
                                    color = if (isCurMonth) colors.onPrimary else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp)
                                )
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

        BottomSheetDialog(onDismissRequest = { showYearGridDialog = false }, heightFraction = 1f) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Nested full-screen picker: UI back returns to the
                    // parent date dialog (system back does the same via
                    // BottomSheetDialog); without this there was no
                    // on-screen way out.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showYearGridDialog = false },
                            modifier = Modifier.size(48.dp).testTag("btn_year_grid_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBn) "ফিরে যান" else "Back",
                                tint = colors.primary
                            )
                        }
                        Text(
                            text = if (isBn) "বছর নির্বাচন করুন" else "Select Year",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.size(48.dp))
                    }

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
                                color = if (isSelected) colors.primary else colors.cardBg,
                                border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.border),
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
                                    color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                }
            }
        }
    }
}
