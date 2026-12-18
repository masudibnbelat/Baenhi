package com.example.baenhi.presentation.calendar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.Holiday
import com.example.baenhi.domain.calendar.HolidayType
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.AppFilterChips
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.presentation.common.visibleClock
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch
import com.example.baenhi.ui.theme.Palette

enum class HolidayFilterMode {
    ALL,
    UPCOMING, // Green
    PAST,     // Red
    GOVT_ONLY
}

@Composable
fun FullScreenHolidaysDialog(
    initialYear: Int = LocalDate.now().year,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = rememberAppColors()
    val isDark = colors.isDark
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedYear by remember { mutableIntStateOf(initialYear) }
    var filterMode by remember { mutableStateOf(HolidayFilterMode.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val now by visibleClock()
    val today = now.toLocalDate()

    val adjustment = com.example.baenhi.data.datastore.LocalUserSettings.current.hijriAdjustment
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    fun num(n: Int) = NumberUtils.formatNumber(n, isBn)
    fun holidayName(h: Holiday) = if (isBn) h.nameBn else h.nameEn.ifBlank { h.nameBn }
    val allHolidays by produceState<List<Pair<LocalDate, Holiday>>>(emptyList(), selectedYear, adjustment) {
        val year = selectedYear
        value = emptyList()
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            BangladeshHolidays.getAllHolidaysForYear(year, adjustment)
        }
    }

    val pastHolidays = remember(allHolidays, today) { allHolidays.filter { it.first.isBefore(today) } }
    val upcomingHolidays = remember(allHolidays, today) { allHolidays.filter { !it.first.isBefore(today) } }
    val nextHoliday = upcomingHolidays.firstOrNull()
    val lastPastHoliday = pastHolidays.lastOrNull()

    val displayedHolidays = remember(allHolidays, filterMode, searchQuery, today) {
        allHolidays.filter { (date, holiday) ->
            val matchesFilter = when (filterMode) {
                HolidayFilterMode.ALL -> true
                HolidayFilterMode.UPCOMING -> !date.isBefore(today)
                HolidayFilterMode.PAST -> date.isBefore(today)
                HolidayFilterMode.GOVT_ONLY -> holiday.isPublicHoliday
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                holiday.nameBn.contains(searchQuery, ignoreCase = true) ||
                        holiday.nameEn.contains(searchQuery, ignoreCase = true)
            }
            matchesFilter && matchesSearch
        }
    }

    val bengaliMonths = if (isBn) listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    ) else listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val bengaliWeekdays = if (isBn) listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    ) else listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "সরকারি ছুটি" else "Public Holidays",
        subtitle = if (isBn) "${num(selectedYear)} সালের ছুটি" else "Holidays of ${num(selectedYear)}",
        style = AppDialogStyle.FullScreenPage,
        leadingBack = true,
        scrollable = false,
        testTag = "full_screen_holidays_dialog",
        footer = {
            DialogActions(closeText = if (isBn) "বন্ধ করুন" else "Close", onClose = onDismiss)
        }
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (isBn) "ছুটির নাম দিয়ে খুঁজুন..." else "Search holidays...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.divider,
                    focusedContainerColor = colors.cardBg,
                    unfocusedContainerColor = colors.cardBg
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )
            // Years auto-generated: 5 years back to 100 years ahead,
            // always relative to the current year (2026-12-18).
            val currentYear = today.year
            val years = remember(currentYear) { (currentYear - 5)..(currentYear + 100) }
            LazyRow(
                state = rememberLazyListState(
                    initialFirstVisibleItemIndex = (selectedYear - years.first - 1).coerceAtLeast(0)
                ),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(years.toList()) { yr ->
                    val isYrSelected = selectedYear == yr
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isYrSelected) colors.primary else colors.cardBg,
                        modifier = Modifier.clickable { selectedYear = yr }
                    ) {
                        Text(
                            text = num(yr),
                            fontSize = 12.sp,
                            fontWeight = if (isYrSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isYrSelected) colors.onHeaderPrimary else colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
        AppFilterChips(
            options = listOf(
                HolidayFilterMode.ALL to if (isBn) "সকল (${num(allHolidays.size)})" else "All (${allHolidays.size})",
                HolidayFilterMode.UPCOMING to if (isBn) "আসন্ন (${num(upcomingHolidays.size)})" else "Upcoming (${upcomingHolidays.size})",
                HolidayFilterMode.PAST to if (isBn) "অতিক্রান্ত (${num(pastHolidays.size)})" else "Past (${pastHolidays.size})",
                HolidayFilterMode.GOVT_ONLY to if (isBn) "সরকারি ছুটি" else "Govt only"
            ),
            selected = filterMode,
            onSelect = { filterMode = it }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Smart Status Cards: Next Holiday & Last Holiday
            if (searchQuery.isBlank() && filterMode == HolidayFilterMode.ALL) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Next Upcoming Holiday Banner (GREEN)
                        if (nextHoliday != null) {
                            val daysRemaining = ChronoUnit.DAYS.between(today, nextHoliday.first)
                            val daysText = if (daysRemaining == 0L) {
                                if (isBn) "আজকের ছুটি!" else "Holiday today!"
                            } else {
                                if (isBn) "আর ${num(daysRemaining.toInt())} দিন বাকি" else "${daysRemaining.toInt()} days left"
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Palette.GreenTintDark else Palette.GreenTintLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(if (isDark) Palette.GreenBright else Palette.GreenDark),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EventAvailable,
                                                contentDescription = null,
                                                tint = Palette.OnPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = if (isBn) "পরবর্তী ছুটি: ${holidayName(nextHoliday.second)}" else "Next holiday: ${holidayName(nextHoliday.second)}",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Palette.GreenBright else Palette.GreenDark
                                            )
                                            val mName = bengaliMonths[nextHoliday.first.monthValue - 1]
                                            val dNum = NumberUtils.formatNumber(nextHoliday.first.dayOfMonth, true)
                                            val wDay = bengaliWeekdays[nextHoliday.first.dayOfWeek.value - 1]
                                            Text(
                                                text = "$dNum $mName, $wDay ($daysText)",
                                                fontSize = 12.5.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }

                                    // Quick Scroll to Next Button
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                val targetIdx = displayedHolidays.indexOfFirst { it.first == nextHoliday.first }
                                                if (targetIdx >= 0) {
                                                    listState.animateScrollToItem(targetIdx + 1)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = "Jump to Next Holiday",
                                            tint = if (isDark) Palette.GreenBright else Palette.GreenDark
                                        )
                                    }
                                }
                            }
                        }

                        // Last Past Holiday Banner (RED)
                        if (lastPastHoliday != null) {
                            val daysPassed = ChronoUnit.DAYS.between(lastPastHoliday.first, today)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Palette.DarkRedTintStrong else Palette.ErrorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Palette.ErrorRed),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = Palette.OnPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) "সর্বশেষ ছুটি: ${holidayName(lastPastHoliday.second)}" else "Last holiday: ${holidayName(lastPastHoliday.second)}",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Palette.ErrorRed
                                        )
                                        val mName = bengaliMonths[lastPastHoliday.first.monthValue - 1]
                                        val dNum = NumberUtils.formatNumber(lastPastHoliday.first.dayOfMonth, true)
                                        Text(
                                            text = if (isBn) "$dNum $mName (${num(daysPassed.toInt())} দিন আগে শেষ)" else "$dNum $mName (${daysPassed.toInt()} days ago)",
                                            fontSize = 12.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // List of Holidays
            itemsIndexed(displayedHolidays) { _, (date, holiday) ->
                val isPast = date.isBefore(today)
                val isCurrentDay = date == today
                val daysRemaining = ChronoUnit.DAYS.between(today, date)

                // Strict User Requirement:
                // "jegulo suti gece segulo red color hobe baki gula green color bg"
                val cardBg = colors.cardBg

                val accentColor = if (isPast) Palette.ErrorRed else if (isDark) Palette.GreenBright else Palette.GreenDark

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, if (isCurrentDay) colors.primary else colors.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Status Badge (Upcoming GREEN vs Past RED)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accentColor
                            ) {
                                Text(
                                    text = when {
                                        isCurrentDay -> if (isBn) "🎉 আজকের ছুটি!" else "🎉 Today!"
                                        isPast -> when (holiday.type) {
                                            HolidayType.NATIONAL -> if (isBn) "জাতীয় দিবস" else "National day"
                                            HolidayType.RELIGIOUS -> if (isBn) "ধর্মীয় উৎসব" else "Religious festival"
                                            HolidayType.OBSERVANCE -> if (isBn) "বিশেষ পালনীয়" else "Observance"
                                        }
                                        else -> if (isBn) "আসন্ন (আর ${num(daysRemaining.toInt())} দিন)" else "Upcoming (${daysRemaining.toInt()} days)"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.OnPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            // Copy Info Button
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText(
                                        "Holiday Info",
                                        "${holiday.nameBn} - ${date.dayOfMonth}/${date.monthValue}/${date.year} (${if (holiday.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক ছুটি"})"
                                    )
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "${holiday.nameBn} কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                Text(
                                    text = holidayName(holiday),
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    lineHeight = 22.sp,
                                    softWrap = true
                                )
                                if (isBn && holiday.nameEn.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = holiday.nameEn,
                                        fontSize = 12.5.sp,
                                        color = colors.textSecondary,
                                        lineHeight = 17.sp,
                                        softWrap = true
                                    )
                                }
                            }

                            // Big Date Display Box
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accentColor.copy(alpha = if (isDark) 0.25f else 0.12f),
                                modifier = Modifier.padding(start = 4.dp).width(com.example.baenhi.ui.theme.percentWidth(0.17f).coerceIn(56.dp, 76.dp))
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = num(date.dayOfMonth),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                    Text(
                                        text = bengaliMonths[date.monthValue - 1],
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val wDay = bengaliWeekdays[date.dayOfWeek.value - 1]
                            Text(
                                text = "$wDay • ${if (holiday.isPublicHoliday) (if (isBn) "সরকারি ছুটি" else "Public holiday") else (if (isBn) "ঐচ্ছিক ছুটি" else "Optional holiday")}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                softWrap = true
                            )
                            // Type label moved into the top badge for past
                            // holidays (2026-12-18), so it is not repeated here.
                            if (!isPast) {
                                Text(
                                    text = when (holiday.type) {
                                        HolidayType.NATIONAL -> if (isBn) "জাতীয় দিবস" else "National day"
                                        HolidayType.RELIGIOUS -> if (isBn) "ধর্মীয় উৎসব" else "Religious festival"
                                        HolidayType.OBSERVANCE -> if (isBn) "বিশেষ পালনীয়" else "Observance"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentColor,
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
