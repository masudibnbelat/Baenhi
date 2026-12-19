package com.example.baenhi.presentation.calendar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.Holiday
import com.example.baenhi.domain.calendar.HolidayType
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.AppFilterChips
import com.example.baenhi.presentation.common.visibleClock
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

enum class HolidayFilterMode {
    ALL,
    UPCOMING,
    PAST,
    GOVT_ONLY
}

@OptIn(ExperimentalFoundationApi::class)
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
    // Grouped by month for sticky month headers.
    val groupedHolidays = remember(displayedHolidays) {
        displayedHolidays.groupBy { it.first.monthValue }.toSortedMap()
    }
    val showBanners = searchQuery.isBlank() && filterMode == HolidayFilterMode.ALL &&
            (nextHoliday != null || lastPastHoliday != null)

    val months = if (isBn) listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    ) else listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val weekdays = if (isBn) listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    ) else listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    fun typeLabel(type: HolidayType) = when (type) {
        HolidayType.NATIONAL -> if (isBn) "জাতীয় দিবস" else "National day"
        HolidayType.RELIGIOUS -> if (isBn) "ধর্মীয় উৎসব" else "Religious festival"
        HolidayType.OBSERVANCE -> if (isBn) "বিশেষ পালনীয়" else "Observance"
    }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "সরকারি ছুটি" else "Public Holidays",
        subtitle = if (isBn) "${NumberUtils.toBengaliDigits(selectedYear)} সালের ছুটি" else "Holidays of $selectedYear",
        style = AppDialogStyle.FullScreenPage,
        leadingBack = true,
        scrollable = false,
        testTag = "full_screen_holidays_dialog"
    ) {
        // Search + year chips + filter chips as ONE block with tight 8dp
        // gaps — AppDialogPage already adds cardGap between its children,
        // so separate children + explicit spacers stacked into big blanks.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // ---- Search (proper height so Bangla placeholder is not clipped) ----
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    if (isBn) "ছুটির নাম দিয়ে খুঁজুন..." else "Search holidays...",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.textSecondary
                )
            },
            textStyle = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, color = colors.textPrimary),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.divider,
                focusedContainerColor = colors.cardBg,
                unfocusedContainerColor = colors.cardBg
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        )

        // ---- Year chips (single scrollable row) ----
        val currentYear = today.year
        val years = remember(currentYear) { (currentYear - 5)..(currentYear + 100) }
        LazyRow(
            state = rememberLazyListState(
                initialFirstVisibleItemIndex = (selectedYear - years.first - 1).coerceAtLeast(0)
            ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(years.toList()) { yr ->
                val isYrSelected = selectedYear == yr
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isYrSelected) colors.primary else colors.cardBg,
                    border = if (isYrSelected) null else BorderStroke(1.dp, colors.border),
                    modifier = Modifier.clickable { selectedYear = yr }
                ) {
                    Text(
                        text = if (isBn) NumberUtils.toBengaliDigits(yr) else yr.toString(),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = if (isYrSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isYrSelected) colors.onPrimary else colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // ---- Filter chips (single scrollable row) ----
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
        } // end search/chips block

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(top = 0.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ---- Compact next / last holiday banners ----
            if (showBanners) {
                item(key = "banners") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (nextHoliday != null) {
                            val daysRemaining = ChronoUnit.DAYS.between(today, nextHoliday.first)
                            val daysText = when {
                                daysRemaining == 0L -> if (isBn) "আজকের ছুটি!" else "Holiday today!"
                                isBn -> "আর ${num(daysRemaining.toInt())} দিন বাকি"
                                else -> "${daysRemaining.toInt()} days left"
                            }
                            val green = if (isDark) Palette.GreenBright else Palette.GreenDark
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Palette.GreenTintDark else Palette.GreenTintLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = green, modifier = Modifier.size(36.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.EventAvailable, contentDescription = null,
                                                tint = Palette.OnPrimary, modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) "পরবর্তী ছুটি: ${holidayName(nextHoliday.second)}"
                                                   else "Next holiday: ${holidayName(nextHoliday.second)}",
                                            fontSize = 14.5.sp, lineHeight = 20.sp,
                                            fontWeight = FontWeight.Bold, color = green
                                        )
                                        Text(
                                            text = "${num(nextHoliday.first.dayOfMonth)} ${months[nextHoliday.first.monthValue - 1]}, " +
                                                    "${weekdays[nextHoliday.first.dayOfWeek.value - 1]} ($daysText)",
                                            fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.textSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                // Index in the grouped list:
                                                // banners item + month headers + items before target.
                                                var idx = 1
                                                var found = -1
                                                for ((_, group) in groupedHolidays) {
                                                    idx++ // month header
                                                    val pos = group.indexOfFirst { it.first == nextHoliday.first }
                                                    if (pos >= 0) { found = idx + pos; break }
                                                    idx += group.size
                                                }
                                                if (found >= 0) listState.animateScrollToItem(found)
                                            }
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowDownward,
                                            contentDescription = "Jump to next holiday",
                                            tint = green, modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (lastPastHoliday != null) {
                            val daysPassed = ChronoUnit.DAYS.between(lastPastHoliday.first, today)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Palette.DarkRedTintStrong else Palette.ErrorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = Palette.ErrorRed, modifier = Modifier.size(36.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.History, contentDescription = null,
                                                tint = Palette.OnPrimary, modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) "সর্বশেষ ছুটি: ${holidayName(lastPastHoliday.second)}"
                                                   else "Last holiday: ${holidayName(lastPastHoliday.second)}",
                                            fontSize = 14.5.sp, lineHeight = 20.sp,
                                            fontWeight = FontWeight.Bold, color = Palette.ErrorRed
                                        )
                                        Text(
                                            text = "${num(lastPastHoliday.first.dayOfMonth)} ${months[lastPastHoliday.first.monthValue - 1]} " +
                                                    if (isBn) "(${num(daysPassed.toInt())} দিন আগে শেষ)"
                                                    else "(${daysPassed.toInt()} days ago)",
                                            fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (displayedHolidays.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = if (isBn) "কোনো ছুটি পাওয়া যায়নি" else "No holidays found",
                        fontSize = 14.sp, color = colors.textSecondary,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // ---- Holidays grouped by month ----
            groupedHolidays.forEach { (month, group) ->
                stickyHeader(key = "month_$month") {
                    Surface(color = colors.screenBg, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(width = 4.dp, height = 18.dp)
                                    .background(colors.primary, RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${months[month - 1]} ${if (isBn) NumberUtils.toBengaliDigits(selectedYear) else selectedYear}",
                                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "${num(group.size)}টি" else "${group.size}",
                                fontSize = 12.sp, color = colors.textSecondary
                            )
                        }
                    }
                }

                items(group, key = { "${it.first}_${it.second.nameEn}" }) { (date, holiday) ->
                    val isPast = date.isBefore(today)
                    val isToday = date == today
                    val daysRemaining = ChronoUnit.DAYS.between(today, date)
                    val accent = when {
                        isToday -> colors.primary
                        isPast -> Palette.ErrorRed
                        isDark -> Palette.GreenBright
                        else -> Palette.GreenDark
                    }
                    val titleColor = if (isPast) colors.textSecondary else colors.textPrimary

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.cardBg,
                        border = BorderStroke(
                            if (isToday) 1.5.dp else 1.dp,
                            if (isToday) colors.primary else colors.border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Date badge (left)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = if (isDark) 0.25f else 0.12f),
                                modifier = Modifier.width(58.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = num(date.dayOfMonth),
                                        fontSize = 20.sp, lineHeight = 24.sp,
                                        fontWeight = FontWeight.Bold, color = accent
                                    )
                                    Text(
                                        text = months[date.monthValue - 1],
                                        fontSize = 11.sp, lineHeight = 15.sp,
                                        fontWeight = FontWeight.Medium, color = accent,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            // Title + meta
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = holidayName(holiday),
                                    fontSize = 16.sp, lineHeight = 22.sp,
                                    fontWeight = FontWeight.Bold, color = titleColor,
                                    textDecoration = if (isPast) TextDecoration.LineThrough else null
                                )
                                if (isBn && holiday.nameEn.isNotBlank()) {
                                    Text(
                                        text = holiday.nameEn,
                                        fontSize = 12.5.sp, lineHeight = 17.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Category chip (small)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isPast) colors.accentPale.copy(alpha = 0.6f) else colors.accentPale
                                    ) {
                                        Text(
                                            text = typeLabel(holiday.type),
                                            fontSize = 11.sp, lineHeight = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPast) colors.textSecondary else colors.accentDeep,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    // Status pill
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = accent.copy(alpha = if (isDark) 0.25f else 0.12f)
                                    ) {
                                        Text(
                                            text = when {
                                                isToday -> if (isBn) "🎉 আজকের ছুটি!" else "🎉 Today!"
                                                isPast -> if (isBn) "হয়ে গেছে" else "Passed"
                                                isBn -> "আর ${num(daysRemaining.toInt())} দিন"
                                                else -> "${daysRemaining.toInt()} days left"
                                            },
                                            fontSize = 11.sp, lineHeight = 15.sp,
                                            fontWeight = FontWeight.Bold, color = accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = "${weekdays[date.dayOfWeek.value - 1]} • " +
                                            if (holiday.isPublicHoliday) (if (isBn) "সরকারি ছুটি" else "Public holiday")
                                            else (if (isBn) "ঐচ্ছিক ছুটি" else "Optional holiday"),
                                    fontSize = 12.5.sp, lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium, color = colors.textSecondary
                                )
                            }

                            // Copy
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
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
