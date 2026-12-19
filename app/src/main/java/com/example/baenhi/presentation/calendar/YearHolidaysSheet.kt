package com.example.baenhi.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.R
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.Holiday
import com.example.baenhi.domain.calendar.HolidayType
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.ui.theme.rememberAppColors
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearHolidaysSheet(
    year: Int,
    holidays: List<Pair<LocalDate, Holiday>>,
    useBengali: Boolean,
    onDismiss: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val colors = rememberAppColors()
    var selectedFilter by remember { mutableStateOf<HolidayType?>(null) }
    var onlyPublicHolidays by remember { mutableStateOf(false) }

    val filteredList = holidays.filter { (_, holiday) ->
        val matchesType = selectedFilter == null || holiday.type == selectedFilter
        val matchesPublic = !onlyPublicHolidays || holiday.isPublicHoliday
        matchesType && matchesPublic
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("sheet_year_holidays")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${NumberUtils.formatNumber(year, useBengali)} সালের ছুটির তালিকা",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "মোট ${NumberUtils.formatNumber(filteredList.size, useBengali)} টি ছুটি ও দিবস",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null && !onlyPublicHolidays,
                    onClick = {
                        selectedFilter = null
                        onlyPublicHolidays = false
                    },
                    label = { Text("সকল (${NumberUtils.formatNumber(holidays.size, useBengali)})") }
                )

                FilterChip(
                    selected = onlyPublicHolidays,
                    onClick = {
                        onlyPublicHolidays = !onlyPublicHolidays
                        selectedFilter = null
                    },
                    label = { Text("সরকারি ছুটি") }
                )

                FilterChip(
                    selected = selectedFilter == HolidayType.RELIGIOUS,
                    onClick = {
                        selectedFilter = if (selectedFilter == HolidayType.RELIGIOUS) null else HolidayType.RELIGIOUS
                        onlyPublicHolidays = false
                    },
                    label = { Text("ধর্মীয় উৎসব") }
                )

                FilterChip(
                    selected = selectedFilter == HolidayType.NATIONAL,
                    onClick = {
                        selectedFilter = if (selectedFilter == HolidayType.NATIONAL) null else HolidayType.NATIONAL
                        onlyPublicHolidays = false
                    },
                    label = { Text("জাতীয়") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Holidays List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList) { (date, holiday) ->
                    val banglaDate = BanglaCalendarEngine.fromLocalDate(date)
                    val dayOfWeek = date.dayOfWeek.getDisplayName(
                        TextStyle.FULL,
                        if (useBengali) Locale("bn", "BD") else Locale.ENGLISH
                    )

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (holiday.isPublicHoliday) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectDate(date)
                                onDismiss()
                            }
                            .testTag("holiday_item_${date}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Date Badge
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (holiday.isPublicHoliday) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            colors.primary
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .widthIn(min = 44.dp)
                            ) {
                                Text(
                                    text = NumberUtils.formatNumber(date.dayOfMonth, useBengali),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    // White on the public-holiday red badge;
                                    // theme onPrimary on the accent badge.
                                    color = if (holiday.isPublicHoliday) Palette.OnPrimary else colors.onPrimary
                                )
                                Text(
                                    text = date.month.getDisplayName(
                                        TextStyle.SHORT,
                                        if (useBengali) Locale("bn", "BD") else Locale.ENGLISH
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = (if (holiday.isPublicHoliday) Palette.OnPrimary else colors.onPrimary)
                                        .copy(alpha = 0.9f)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Holiday Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (useBengali) holiday.nameBn else holiday.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val bDay = NumberUtils.formatNumber(banglaDate.day, useBengali)
                                val bYear = NumberUtils.formatNumber(banglaDate.year, useBengali)
                                Text(
                                    text = "$dayOfWeek • $bDay ${banglaDate.monthNameBn} $bYear বঙ্গাব্দ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (holiday.isPublicHoliday) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = "ছুটি",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
