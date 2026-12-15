package com.example.baenhi.presentation.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.Palette
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * English Calendar Screen (Matches Image 3)
 * Pure, clean English calendar view with vertical month cards.
 */
@Composable
fun EnglishCalendarScreen(
    viewModel: CalendarViewModel,
    onNavigateToDateDetail: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val coroutineScope = rememberCoroutineScope()

    val currentYear = uiState.displayedGregorianYear
    val currentMonth = uiState.displayedGregorianMonth
    val months = remember(currentYear) { (1..12).map { YearMonth.of(currentYear, it) } }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentMonth - 1).coerceAtLeast(0))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .testTag("english_calendar_screen")
    ) {
        // Header: "September 2026" + Refresh icon (Image 3)
        val currentMonthName = YearMonth.of(currentYear, currentMonth).month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$currentMonthName $currentYear",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = colors.primaryPillBg,
                modifier = Modifier.clickable {
                    viewModel.goToToday()
                    val today = LocalDate.now()
                    coroutineScope.launch {
                        listState.animateScrollToItem((today.monthValue - 1).coerceAtLeast(0))
                    }
                }
            ) {
                Text(
                    text = "আজ",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // List of Month Cards (Image 3)
        LazyColumn(
            state = listState,
            // weight(1f), not fillMaxSize(): fillMaxSize sized the list to the
            // whole column, clipping the last item below the header height.
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(months, key = { it.toString() }) { ym ->
                EnglishMonthCard(
                    yearMonth = ym,
                    selectedDate = uiState.selectedDate,
                    datesWithEvents = uiState.datesWithEvents,
                    onSelectDate = { date ->
                        viewModel.selectDate(date)
                        onNavigateToDateDetail(date)
                    }
                )
            }
        }
    }
}

/**
 * Single Month Card for English Calendar (Matches Image 3)
 */
@Composable
private fun EnglishMonthCard(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    datesWithEvents: Set<String>,
    onSelectDate: (LocalDate) -> Unit
) {
    val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    val today = LocalDate.now()
    val colors = rememberAppColors()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Month Header: "2026" (left) | "September" (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = yearMonth.year.toString(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = monthName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekdays: S  S  M  T  W  T  F (Saturday to Friday)
            val weekLabels = listOf("S", "S", "M", "T", "W", "T", "F")
            Row(modifier = Modifier.fillMaxWidth()) {
                weekLabels.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (index == 6) colors.fridayColor else colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Build grid cells starting from Saturday
            val firstDay = yearMonth.atDay(1).dayOfWeek
            // Saturday is 0, Sunday is 1, Monday is 2, Tuesday is 3, Wednesday is 4, Thursday is 5, Friday is 6
            val offset = (firstDay.value + 1) % 7
            val totalDays = yearMonth.lengthOfMonth()

            val cellList = mutableListOf<Int?>()
            for (i in 0 until offset) cellList.add(null)
            for (d in 1..totalDays) cellList.add(d)

            val rows = cellList.chunked(7)
            rows.forEach { rowDays ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (i in 0 until 7) {
                        val dayNum = rowDays.getOrNull(i)
                        if (dayNum == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val date = yearMonth.atDay(dayNum)
                            val isToday = date == today
                            val isSelected = date == selectedDate
                            val isFriday = i == 6
                            val hasEvent = datesWithEvents.contains(date.toString())

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clickable { onSelectDate(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isToday) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.primary,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = dayNum.toString(),
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Palette.OnPrimary
                                            )
                                        }
                                    }
                                } else {
                                    if (isSelected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.primaryPillBg.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.4f)),
                                            modifier = Modifier.size(34.dp)
                                        ) {}
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = if (isFriday) colors.fridayColor else colors.textPrimary
                                        )
                                        if (hasEvent) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(3.5.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.primary)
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
