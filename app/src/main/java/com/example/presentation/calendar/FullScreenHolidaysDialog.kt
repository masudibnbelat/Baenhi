package com.example.presentation.calendar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.calendar.BangladeshHolidays
import com.example.domain.calendar.Holiday
import com.example.domain.calendar.HolidayType
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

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

    val today = remember { LocalDate.now() }

    val allHolidays = remember(selectedYear) {
        BangladeshHolidays.getAllHolidaysForYear(selectedYear)
    }

    // Previous holiday and Next holiday based on current date
    val pastHolidays = remember(allHolidays, today) {
        allHolidays.filter { it.first.isBefore(today) }
    }
    val upcomingHolidays = remember(allHolidays, today) {
        allHolidays.filter { !it.first.isBefore(today) }
    }
    val nextHoliday = upcomingHolidays.firstOrNull()
    val lastPastHoliday = pastHolidays.lastOrNull()

    // Filtered list
    val displayedHolidays = remember(allHolidays, filterMode, searchQuery) {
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

    val bengaliMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    val bengaliWeekdays = listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("full_screen_holidays_dialog"),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top App Bar
                Surface(
                    color = colors.headerBg,
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "ছুটি ও দিবস ক্যালেন্ডার",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${NumberUtils.formatNumber(selectedYear, true)} সালের সরকারি ও ধর্মীয় ছুটি",
                                    fontSize = 12.5.sp,
                                    color = colors.textSecondary
                                )
                            }

                            // Year Selector Chips (2025, 2026, 2027)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(2025, 2026, 2027).forEach { yr ->
                                    val isYrSelected = selectedYear == yr
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isYrSelected) colors.green else colors.cardBg,
                                        modifier = Modifier.clickable { selectedYear = yr }
                                    ) {
                                        Text(
                                            text = NumberUtils.formatNumber(yr, true),
                                            fontSize = 12.sp,
                                            fontWeight = if (isYrSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isYrSelected) Color.White else colors.textPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ছুটির নাম দিয়ে খুঁজুন...", fontSize = 13.5.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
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
                                focusedBorderColor = colors.green,
                                unfocusedBorderColor = colors.divider,
                                focusedContainerColor = colors.cardBg,
                                unfocusedContainerColor = colors.cardBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 10.dp)
                        )
                    }
                }

                // Filter Buttons Row (Upcoming Green vs Past Red) - Horizontally scrollable so chips never break
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterMode == HolidayFilterMode.ALL,
                        onClick = { filterMode = HolidayFilterMode.ALL },
                        label = { Text("সকল (${allHolidays.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.green,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = filterMode == HolidayFilterMode.UPCOMING,
                        onClick = { filterMode = HolidayFilterMode.UPCOMING },
                        label = { Text("আসন্ন (${upcomingHolidays.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF059669),
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = filterMode == HolidayFilterMode.PAST,
                        onClick = { filterMode = HolidayFilterMode.PAST },
                        label = { Text("অতিক্রান্ত (${pastHolidays.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFDC2626),
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = filterMode == HolidayFilterMode.GOVT_ONLY,
                        onClick = { filterMode = HolidayFilterMode.GOVT_ONLY },
                        label = { Text("সরকারি", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.green,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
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
                                        "আজকের ছুটি!"
                                    } else {
                                        "আর ${NumberUtils.formatNumber(daysRemaining.toInt(), true)} দিন বাকি"
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isDark) Color(0xFF06331C) else Color(0xFFECFDF5),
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
                                                        .background(Color(0xFF059669)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.EventAvailable,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "পরবর্তী ছুটি: ${nextHoliday.second.nameBn}",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF059669)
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
                                                    tint = Color(0xFF059669)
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
                                        color = if (isDark) Color(0xFF331417) else Color(0xFFFEF2F2),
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
                                                    .background(Color(0xFFDC2626)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.History,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "সর্বশেষ ছুটি: ${lastPastHoliday.second.nameBn}",
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFDC2626)
                                                )
                                                val mName = bengaliMonths[lastPastHoliday.first.monthValue - 1]
                                                val dNum = NumberUtils.formatNumber(lastPastHoliday.first.dayOfMonth, true)
                                                Text(
                                                    text = "$dNum $mName (${NumberUtils.formatNumber(daysPassed.toInt(), true)} দিন আগে শেষ)",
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
                        val cardBg = if (isPast) {
                            if (isDark) Color(0xFF2D1416) else Color(0xFFFEF2F2)
                        } else {
                            if (isDark) Color(0xFF0F2B1C) else Color(0xFFECFDF5)
                        }

                        val accentColor = if (isPast) Color(0xFFDC2626) else Color(0xFF059669)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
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
                                                isCurrentDay -> "🎉 আজকের ছুটি!"
                                                isPast -> "ছুটি শেষ (অতিক্রান্ত)"
                                                else -> "আসন্ন (আর ${NumberUtils.formatNumber(daysRemaining.toInt(), true)} দিন)"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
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
                                            text = holiday.nameBn,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            lineHeight = 22.sp,
                                            softWrap = true
                                        )
                                        if (holiday.nameEn.isNotBlank()) {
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
                                        modifier = Modifier.padding(start = 4.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = NumberUtils.formatNumber(date.dayOfMonth, true),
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
                                        text = "$wDay • ${if (holiday.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক ছুটি"}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textSecondary,
                                        softWrap = true
                                    )
                                    Text(
                                        text = when (holiday.type) {
                                            HolidayType.NATIONAL -> "জাতীয় দিবস"
                                            HolidayType.RELIGIOUS -> "ধর্মীয় উৎসব"
                                            HolidayType.OBSERVANCE -> "বিশেষ পালনীয়"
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

                // Bottom Action Bar with Red Close Button
                Surface(
                    color = colors.cardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626) // Red color requested by user
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "বন্ধ করুন",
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
