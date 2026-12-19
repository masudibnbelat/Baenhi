package com.example.baenhi.presentation.age

import androidx.compose.material.icons.automirrored.filled.ArrowBack

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import com.example.baenhi.presentation.common.BottomSheetDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Staggered fade + rise entrance for each section. */
@Composable
private fun Entrance(index: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 90L)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "entrance"
    )
    Box(
        Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 36f
        }
    ) { content() }
}

/** Number that counts up smoothly whenever the value changes. */
@Composable
private fun AnimatedNumber(value: Long, useBengali: Boolean): String {
    val animated by animateIntAsState(
        targetValue = value.coerceIn(0, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "countUp"
    )
    return NumberUtils.formatNumber(animated.toLong(), useBengali)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorScreen(
    viewModel: AgeCalculatorViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = rememberAppColors()
    val isBn = uiState.settings.appLanguage != "en"
    val useBengali = isBn && uiState.settings.bengaliNumerals

    var showDobPicker by remember { mutableStateOf(false) }
    var showZodiacDetail by remember { mutableStateOf(false) }
    var showTargetDatePicker by remember { mutableStateOf(false) }

    if (showDobPicker) {
        BaenhiDatePicker(
            initial = uiState.dob,
            isBn = isBn,
            useBengali = useBengali,
            title = if (isBn) "জন্ম তারিখ বাছুন" else "Select date of birth",
            onDismiss = { showDobPicker = false },
            onConfirm = { viewModel.setDob(it); showDobPicker = false }
        )
    }

    if (showTargetDatePicker) {
        BaenhiDatePicker(
            initial = uiState.targetDate,
            isBn = isBn,
            useBengali = useBengali,
            title = if (isBn) "তারিখ বাছুন" else "Select date",
            onDismiss = { showTargetDatePicker = false },
            onConfirm = { viewModel.setTargetDate(it); showTargetDatePicker = false }
        )
    }

    if (showZodiacDetail) {
        uiState.result?.let { r ->
            ZodiacDetailSheet(
                nameEn = r.zodiac.nameEn,
                nameBn = r.zodiac.nameBn,
                symbol = r.zodiac.symbol,
                isBn = isBn,
                useBengali = useBengali,
                onDismiss = { showZodiacDetail = false }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBn) "ফিরে যান" else "Back"
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                if (uiState.settings.logoVariant == "black") R.drawable.ic_app_logo_black
                                else R.drawable.ic_app_logo
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isBn) "বয়স ক্যালকুলেটর" else "Age Calculator",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, softWrap = false
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("age_calc_scroll_view"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Date inputs
            item {
                Entrance(0) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DateInputRow(
                                label = if (isBn) "জন্ম তারিখ" else "Date of Birth",
                                date = uiState.dob,
                                isBn = isBn,
                                useBengali = useBengali,
                                icon = Icons.Default.Cake,
                                testTag = "btn_pick_dob",
                                onClick = { showDobPicker = true }
                            )
                            DateInputRow(
                                label = if (isBn) "যে তারিখে বয়স" else "Age as of Date",
                                date = uiState.targetDate,
                                isBn = isBn,
                                useBengali = useBengali,
                                icon = Icons.Default.Event,
                                testTag = "btn_pick_target_date",
                                onClick = { showTargetDatePicker = true }
                            )
                        }
                    }
                }
            }

            uiState.result?.let { result ->
                // Hero: current age
                item {
                    Entrance(1) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.linearGradient(colors.heroGradientColors)
                                )
                                .testTag("card_primary_age")
                        ) {
                            Text(
                                "🎂",
                                fontSize = 110.sp,
                                color = colors.onHeroPrimary.copy(alpha = 0.10f),
                                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = 24.dp)
                            )
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    if (isBn) "বর্তমান বয়স" else "Current Age",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onHeroSecondary
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        AnimatedNumber(result.years.toLong(), useBengali),
                                        fontSize = 64.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.onHeroPrimary,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isBn) "বছর" else "years",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onHeroPrimary.copy(alpha = 0.9f),
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HeroChip(
                                        AnimatedNumber(result.months.toLong(), useBengali),
                                        if (isBn) "মাস" else "Months",
                                        Modifier.weight(1f)
                                    )
                                    HeroChip(
                                        AnimatedNumber(result.days.toLong(), useBengali),
                                        if (isBn) "দিন" else "Days",
                                        Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    if (isBn) "জন্মবার: ${result.birthDayOfWeekBn}" else "Born on ${result.birthDayOfWeekEn}",
                                    fontSize = 13.sp,
                                    color = colors.onHeroSecondary
                                )
                            }
                        }
                    }
                }

                // Next birthday + zodiac side by side
                item {
                    Entrance(2) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Next birthday
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.cardBg,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.weight(1f).testTag("card_next_birthday")
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("🎉", fontSize = 24.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        if (isBn) "পরের জন্মদিন" else "Next Birthday",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textSecondary,
                                        maxLines = 1, softWrap = false
                                    )
                                    Text(
                                        AnimatedNumber(result.nextBirthday.daysRemaining.toLong(), useBengali) +
                                            if (isBn) " দিন বাকি" else " days left",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.primary,
                                        maxLines = 1, softWrap = false
                                    )
                                    Text(
                                        if (isBn) "${result.nextBirthday.date} (${result.nextBirthday.dayOfWeekBn})"
                                        else "${result.nextBirthday.date} (${result.nextBirthday.dayOfWeekEn})",
                                        fontSize = 12.sp,
                                        color = colors.textSecondary,
                                        softWrap = true
                                    )
                                }
                            }
                            // Zodiac
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colors.cardBg,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier.weight(1f).clickable { showZodiacDetail = true }.testTag("card_zodiac")
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(result.zodiac.symbol, fontSize = 24.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        if (isBn) "রাশি" else "Zodiac Sign",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textSecondary,
                                        maxLines = 1, softWrap = false
                                    )
                                    Text(
                                        if (isBn) result.zodiac.nameBn else result.zodiac.nameEn,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.primary,
                                        maxLines = 1, softWrap = false
                                    )
                                    Text(
                                        if (isBn) result.zodiac.nameEn else result.zodiac.nameBn,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        if (isBn) "বিস্তারিত দেখুন ›" else "View details ›",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Detailed statistics grid
                item {
                    Entrance(3) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth().testTag("card_age_stats")
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    if (isBn) "বিস্তারিত পরিসংখ্যান" else "Detailed Statistics",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(12.dp))
                                val stats = listOf(
                                    (if (isBn) "মোট মাস" else "Total Months") to result.totalMonths,
                                    (if (isBn) "মোট সপ্তাহ" else "Total Weeks") to result.totalWeeks,
                                    (if (isBn) "মোট দিন" else "Total Days") to result.totalDays,
                                    (if (isBn) "মোট ঘণ্টা" else "Total Hours") to result.totalHours,
                                    (if (isBn) "মোট মিনিট" else "Total Minutes") to result.totalMinutes,
                                    (if (isBn) "মোট সেকেন্ড" else "Total Seconds") to result.totalSeconds
                                )
                                stats.chunked(2).forEach { pair ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { (title, value) ->
                                            StatTile(title, value, useBengali, Modifier.weight(1f))
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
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

@Composable
private fun DateInputRow(
    label: String,
    date: LocalDate,
    isBn: Boolean,
    useBengali: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val unified = CalendarConversionEngine.getUnifiedDate(date)
    val day = NumberUtils.formatNumber(date.dayOfMonth, useBengali)
    val year = if (useBengali) NumberUtils.toBengaliDigits(date.year) else date.year.toString()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.testTag(testTag)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = colors.primaryPillBg, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                Text(
                    if (isBn) "$day ${unified.gregorian.monthNameBn} $year"
                    else "$day ${unified.gregorian.monthNameEn} $year",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1, softWrap = false
                )
                Text(
                    if (isBn) "$date (${unified.dayOfWeekBn})" else "$date (${unified.dayOfWeekEn})",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
            Icon(Icons.Default.EditCalendar, contentDescription = null, tint = colors.primary)
        }
    }
}

@Composable
private fun HeroChip(value: String, unit: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.onHeroPrimary.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = colors.onHeroPrimary, maxLines = 1)
            Text(unit, fontSize = 12.sp, color = colors.onHeroSecondary)
        }
    }
}

@Composable
private fun StatTile(title: String, value: Long, useBengali: Boolean, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary, maxLines = 1, softWrap = false)
            Spacer(Modifier.height(4.dp))
            Text(
                AnimatedNumber(value, useBengali),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                maxLines = 1, softWrap = false
            )
        }
    }
}

private enum class PickerMode { DAYS, MONTHS, YEARS }

/**
 * Modern animated date picker (2026-12-18): tap the month name for the
 * month list, tap the year for the year list, pick directly — no more
 * swiping month by month to reach a birth year.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaenhiDatePicker(
    initial: LocalDate,
    isBn: Boolean,
    useBengali: Boolean,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val colors = rememberAppColors()
    var selected by remember { mutableStateOf(initial) }
    var visibleMonth by remember { mutableStateOf(initial.withDayOfMonth(1)) }
    var mode by remember { mutableStateOf(PickerMode.DAYS) }
    var slideDirection by remember { mutableIntStateOf(1) }

    val monthsBn = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
    val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val months = if (isBn) monthsBn else monthsEn
    fun num(value: Int) = NumberUtils.formatNumber(value, useBengali)

    BottomSheetDialog(onDismissRequest = onDismiss) {
        // System back from the month/year sub-lists returns to the day
        // grid first; only back from the day grid closes the picker.
        // Registered after BottomSheetDialog's own handler, so it wins
        // while enabled.
        androidx.activity.compose.BackHandler(enabled = mode != PickerMode.DAYS) {
            mode = PickerMode.DAYS
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
            // Header: title + big selected date
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.primary)
            Spacer(Modifier.height(4.dp))
            AnimatedContent(
                targetState = selected,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "selectedDate"
            ) { date ->
                Text(
                    "${num(date.dayOfMonth)} ${months[date.monthValue - 1]} ${num(date.year)}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    maxLines = 1, softWrap = false
                )
            }
            Spacer(Modifier.height(12.dp))

            // Month / year selector row
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (mode == PickerMode.MONTHS) colors.primary else colors.primaryPillBg,
                    modifier = Modifier.clickable {
                        mode = if (mode == PickerMode.MONTHS) PickerMode.DAYS else PickerMode.MONTHS
                    }
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            months[visibleMonth.monthValue - 1],
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mode == PickerMode.MONTHS) colors.onPrimary else colors.primary,
                            maxLines = 1, softWrap = false
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = if (mode == PickerMode.MONTHS) colors.onPrimary else colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (mode == PickerMode.YEARS) colors.primary else colors.primaryPillBg,
                    modifier = Modifier.clickable {
                        mode = if (mode == PickerMode.YEARS) PickerMode.DAYS else PickerMode.YEARS
                    }
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            num(visibleMonth.year),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mode == PickerMode.YEARS) colors.onPrimary else colors.primary,
                            maxLines = 1, softWrap = false
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = if (mode == PickerMode.YEARS) colors.onPrimary else colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (mode == PickerMode.DAYS) {
                    IconButton(onClick = {
                        slideDirection = -1
                        visibleMonth = visibleMonth.minusMonths(1)
                    }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = colors.textPrimary)
                    }
                    IconButton(onClick = {
                        slideDirection = 1
                        visibleMonth = visibleMonth.plusMonths(1)
                    }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colors.textPrimary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                label = "pickerMode"
            ) { currentMode ->
                when (currentMode) {
                    PickerMode.MONTHS -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(months.indices.toList()) { index ->
                                val isSel = visibleMonth.monthValue == index + 1
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) colors.primary else colors.cardBg,
                                    border = BorderStroke(1.dp, if (isSel) colors.primary else colors.border),
                                    modifier = Modifier.clickable {
                                        visibleMonth = visibleMonth.withMonth(index + 1)
                                        mode = PickerMode.DAYS
                                    }
                                ) {
                                    Text(
                                        months[index],
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) colors.onPrimary else colors.textPrimary,
                                        maxLines = 1, softWrap = false,
                                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 4.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    PickerMode.YEARS -> {
                        val currentYear = LocalDate.now().year
                        val years = (1900..currentYear + 100).toList()
                        val gridState = rememberLazyGridState(
                            initialFirstVisibleItemIndex = (visibleMonth.year - 1900 - 8).coerceAtLeast(0)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            state = gridState,
                            modifier = Modifier.fillMaxWidth().height(300.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(years) { year ->
                                val isSel = visibleMonth.year == year
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) colors.primary else colors.cardBg,
                                    border = BorderStroke(1.dp, if (isSel) colors.primary else colors.border),
                                    modifier = Modifier.clickable {
                                        visibleMonth = visibleMonth.withYear(year)
                                        mode = PickerMode.MONTHS
                                    }
                                ) {
                                    Text(
                                        num(year),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) colors.onPrimary else colors.textPrimary,
                                        maxLines = 1, softWrap = false,
                                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 2.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    PickerMode.DAYS -> {
                        Column {
                            val weekdays = if (isBn)
                                listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
                            else
                                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                            Row(Modifier.fillMaxWidth()) {
                                weekdays.forEach { day ->
                                    Text(
                                        day,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            AnimatedContent(
                                targetState = visibleMonth,
                                transitionSpec = {
                                    (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 3 * slideDirection } + fadeIn(tween(280))) togetherWith
                                        (slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 3 * slideDirection } + fadeOut(tween(280)))
                                },
                                label = "monthSlide"
                            ) { month ->
                                val firstDay = month.withDayOfMonth(1)
                                // Sunday = 0 offset
                                val offset = firstDay.dayOfWeek.value % 7
                                val daysInMonth = month.lengthOfMonth()
                                val cells = offset + daysInMonth
                                val rows = (cells + 6) / 7
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (row in 0 until rows) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            for (col in 0 until 7) {
                                                val dayNumber = row * 7 + col - offset + 1
                                                if (dayNumber in 1..daysInMonth) {
                                                    val date = month.withDayOfMonth(dayNumber)
                                                    val isSel = date == selected
                                                    val isToday = date == LocalDate.now()
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (isSel) colors.primary else Color.Transparent,
                                                        border = if (isToday && !isSel)
                                                            BorderStroke(1.5.dp, colors.primary) else null,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1f)
                                                            .clickable { selected = date }
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                num(dayNumber),
                                                                fontSize = 15.sp,
                                                                fontWeight = if (isSel || isToday) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSel) colors.onPrimary else colors.textPrimary
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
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

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    val today = LocalDate.now()
                    selected = today
                    visibleMonth = today.withDayOfMonth(1)
                    mode = PickerMode.DAYS
                }) {
                    Text(if (isBn) "আজ" else "Today", fontWeight = FontWeight.Bold, color = colors.primary)
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
                Button(
                    onClick = { onConfirm(selected) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text(if (isBn) "ঠিক আছে" else "OK", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ---------------------------------------------------------------------
// Zodiac details (2026-12-18): element, ruler, traits, lucky things.
// ---------------------------------------------------------------------
private data class ZodiacDetail(
    val datesBn: String, val datesEn: String,
    val elementBn: String, val elementEn: String,
    val rulerBn: String, val rulerEn: String,
    val traitsBn: String, val traitsEn: String,
    val strengthsBn: String, val strengthsEn: String,
    val weaknessesBn: String, val weaknessesEn: String,
    val luckyNumber: String,
    val luckyColorBn: String, val luckyColorEn: String,
    val luckyDayBn: String, val luckyDayEn: String,
    val compatibleBn: String, val compatibleEn: String
)

private val ZODIAC_DETAILS = mapOf(
    "Aries" to ZodiacDetail("২১ মার্চ – ১৯ এপ্রিল", "Mar 21 – Apr 19", "অগ্নি 🔥", "Fire 🔥", "মঙ্গল", "Mars",
        "সাহসী, উদ্যমী ও নেতৃত্বপ্রিয়। নতুন কাজ শুরু করতে ভালোবাসেন, চ্যালেঞ্জে পিছপা হন না।",
        "Bold, energetic and a natural leader. Loves starting new things and never backs down from a challenge.",
        "আত্মবিশ্বাস, সাহস, দ্রুত সিদ্ধান্ত", "Confidence, courage, quick decisions",
        "অধৈর্য, রাগী, তাড়াহুড়া", "Impatience, temper, haste",
        "৯", "লাল", "Red", "মঙ্গলবার", "Tuesday", "সিংহ, ধনু, মিথুন", "Leo, Sagittarius, Gemini"),
    "Taurus" to ZodiacDetail("২০ এপ্রিল – ২০ মে", "Apr 20 – May 20", "পৃথিবী 🌍", "Earth 🌍", "শুক্র", "Venus",
        "ধৈর্যশীল, নির্ভরযোগ্য ও পরিশ্রমী। আরাম ও স্থিতিশীলতা পছন্দ করেন, একবার মনস্থির করলে শেষ পর্যন্ত যান।",
        "Patient, reliable and hardworking. Loves comfort and stability, and finishes whatever they start.",
        "ধৈর্য, বিশ্বস্ততা, অধ্যবসায়", "Patience, loyalty, persistence",
        "একগুঁয়ে, পরিবর্তনে অনীহা", "Stubbornness, resistance to change",
        "৬", "সবুজ, গোলাপি", "Green, Pink", "শুক্রবার", "Friday", "কন্যা, মকর, কর্কট", "Virgo, Capricorn, Cancer"),
    "Gemini" to ZodiacDetail("২১ মে – ২০ জুন", "May 21 – Jun 20", "বায়ু 💨", "Air 💨", "বুধ", "Mercury",
        "বুদ্ধিমান, কৌতূহলী ও মিশুক। কথা বলতে ও নতুন কিছু শিখতে ভালোবাসেন, মন দ্রুত বদলায়।",
        "Smart, curious and sociable. Loves talking and learning new things, with a quick-changing mind.",
        "যোগাযোগ দক্ষতা, মানিয়ে নেওয়া, বুদ্ধি", "Communication, adaptability, wit",
        "অস্থির মন, সিদ্ধান্তহীনতা", "Restlessness, indecision",
        "৫", "হলুদ", "Yellow", "বুধবার", "Wednesday", "তুলা, কুম্ভ, মেষ", "Libra, Aquarius, Aries"),
    "Cancer" to ZodiacDetail("২১ জুন – ২২ জুলাই", "Jun 21 – Jul 22", "জল 💧", "Water 💧", "চন্দ্র", "Moon",
        "আবেগপ্রবণ, যত্নশীল ও পরিবারপ্রিয়। প্রিয়জনদের রক্ষা করতে সবসময় প্রস্তুত, অন্তর্দৃষ্টি শক্তিশালী।",
        "Emotional, caring and family-loving. Always ready to protect loved ones, with strong intuition.",
        "মমতা, অন্তর্দৃষ্টি, বিশ্বস্ততা", "Compassion, intuition, loyalty",
        "অতিরিক্ত আবেগ, মেজাজ বদল", "Over-sensitivity, moodiness",
        "২", "সাদা, রুপালি", "White, Silver", "সোমবার", "Monday", "বৃশ্চিক, মীন, বৃষ", "Scorpio, Pisces, Taurus"),
    "Leo" to ZodiacDetail("২৩ জুলাই – ২২ আগস্ট", "Jul 23 – Aug 22", "অগ্নি 🔥", "Fire 🔥", "সূর্য", "Sun",
        "আত্মবিশ্বাসী, উদার ও আকর্ষণীয়। সবার মনোযোগ পেতে ভালোবাসেন, জন্মগত নেতা।",
        "Confident, generous and charismatic. Loves being the centre of attention, a born leader.",
        "নেতৃত্ব, উদারতা, সৃজনশীলতা", "Leadership, generosity, creativity",
        "অহংকার, প্রশংসা-প্রিয়তা", "Pride, love of praise",
        "১", "সোনালি, কমলা", "Gold, Orange", "রবিবার", "Sunday", "মেষ, ধনু, তুলা", "Aries, Sagittarius, Libra"),
    "Virgo" to ZodiacDetail("২৩ আগস্ট – ২২ সেপ্টেম্বর", "Aug 23 – Sep 22", "পৃথিবী 🌍", "Earth 🌍", "বুধ", "Mercury",
        "নিখুঁতবাদী, বিশ্লেষণী ও পরিশ্রমী। ছোট ছোট বিষয়ে নজর দেন, সবকিছু গোছানো পছন্দ করেন।",
        "Perfectionist, analytical and hardworking. Notices small details and loves everything organised.",
        "নিখুঁত কাজ, বুদ্ধি, শৃঙ্খলা", "Precision, intellect, discipline",
        "অতিরিক্ত সমালোচনা, দুশ্চিন্তা", "Over-criticism, worry",
        "৫", "সবুজ, বাদামি", "Green, Brown", "বুধবার", "Wednesday", "বৃষ, মকর, কর্কট", "Taurus, Capricorn, Cancer"),
    "Libra" to ZodiacDetail("২৩ সেপ্টেম্বর – ২২ অক্টোবর", "Sep 23 – Oct 22", "বায়ু 💨", "Air 💨", "শুক্র", "Venus",
        "ভারসাম্যপ্রিয়, ন্যায়পরায়ণ ও রুচিশীল। সৌন্দর্য ও শান্তি ভালোবাসেন, সবার সাথে মিলেমিশে চলেন।",
        "Balanced, fair and refined. Loves beauty and peace, and gets along with everyone.",
        "ন্যায়বোধ, রুচি, কূটনীতি", "Fairness, taste, diplomacy",
        "সিদ্ধান্তহীনতা, সংঘাত এড়ানো", "Indecision, avoiding conflict",
        "৬", "গোলাপি, নীল", "Pink, Blue", "শুক্রবার", "Friday", "মিথুন, কুম্ভ, সিংহ", "Gemini, Aquarius, Leo"),
    "Scorpio" to ZodiacDetail("২৩ অক্টোবর – ২১ নভেম্বর", "Oct 23 – Nov 21", "জল 💧", "Water 💧", "মঙ্গল ও প্লুটো", "Mars & Pluto",
        "রহস্যময়, দৃঢ়প্রতিজ্ঞ ও আবেগী। লক্ষ্যে পৌঁছাতে সব বাধা পেরিয়ে যান, সহজে হার মানেন না।",
        "Mysterious, determined and passionate. Pushes through every obstacle and rarely gives up.",
        "দৃঢ়তা, সাহস, মনোযোগ", "Determination, courage, focus",
        "ঈর্ষা, গোপনীয়তা, জেদ", "Jealousy, secrecy, stubbornness",
        "৯", "গাঢ় লাল, কালো", "Dark Red, Black", "মঙ্গলবার", "Tuesday", "কর্কট, মীন, মকর", "Cancer, Pisces, Capricorn"),
    "Sagittarius" to ZodiacDetail("২২ নভেম্বর – ২১ ডিসেম্বর", "Nov 22 – Dec 21", "অগ্নি 🔥", "Fire 🔥", "বৃহস্পতি", "Jupiter",
        "স্বাধীনচেতা, আশাবাদী ও ভ্রমণপ্রিয়। সত্য কথা সরাসরি বলেন, নতুন অভিজ্ঞতার খোঁজে থাকেন সবসময়।",
        "Free-spirited, optimistic and travel-loving. Speaks the truth directly and always seeks new experiences.",
        "আশাবাদ, সততা, রসবোধ", "Optimism, honesty, humour",
        "অধৈর্য, মুখের ওপর কথা", "Impatience, bluntness",
        "৩", "বেগুনি, নীল", "Purple, Blue", "বৃহস্পতিবার", "Thursday", "মেষ, সিংহ, তুলা", "Aries, Leo, Libra"),
    "Capricorn" to ZodiacDetail("২২ ডিসেম্বর – ১৯ জানুয়ারি", "Dec 22 – Jan 19", "পৃথিবী 🌍", "Earth 🌍", "শনি", "Saturn",
        "শৃঙ্খলাপরায়ণ, উচ্চাকাঙ্ক্ষী ও বাস্তববাদী। ধীরে ধীরে কিন্তু নিশ্চিতভাবে সাফল্যের দিকে এগিয়ে যান।",
        "Disciplined, ambitious and practical. Moves slowly but surely towards success.",
        "শৃঙ্খলা, ধৈর্য, দায়িত্ববোধ", "Discipline, patience, responsibility",
        "কঠোরতা, অতিরিক্ত কাজের চাপ", "Rigidity, workaholism",
        "৮", "কালো, বাদামি", "Black, Brown", "শনিবার", "Saturday", "বৃষ, কন্যা, বৃশ্চিক", "Taurus, Virgo, Scorpio"),
    "Aquarius" to ZodiacDetail("২০ জানুয়ারি – ১৮ ফেব্রুয়ারি", "Jan 20 – Feb 18", "বায়ু 💨", "Air 💨", "শনি ও ইউরেনাস", "Saturn & Uranus",
        "উদ্ভাবনী, মানবতাবাদী ও স্বতন্ত্র। নিজের মতো করে ভাবেন, সমাজের জন্য কিছু করতে চান।",
        "Innovative, humanitarian and original. Thinks independently and wants to help society.",
        "সৃজনশীলতা, মানবতা, স্বাধীনতা", "Creativity, humanity, independence",
        "আবেগ লুকানো, জেদ", "Hiding emotions, stubbornness",
        "৪", "আকাশি নীল", "Sky Blue", "শনিবার", "Saturday", "মিথুন, তুলা, মেষ", "Gemini, Libra, Aries"),
    "Pisces" to ZodiacDetail("১৯ ফেব্রুয়ারি – ২০ মার্চ", "Feb 19 – Mar 20", "জল 💧", "Water 💧", "বৃহস্পতি ও নেপচুন", "Jupiter & Neptune",
        "কল্পনাপ্রবণ, সহানুভূতিশীল ও শিল্পমনস্ক। অন্যের কষ্ট সহজে বোঝেন, স্বপ্ন দেখতে ভালোবাসেন।",
        "Imaginative, compassionate and artistic. Feels others' pain easily and loves to dream.",
        "সহানুভূতি, কল্পনা, শিল্পবোধ", "Compassion, imagination, artistry",
        "বাস্তবতা এড়ানো, অতিরিক্ত আবেগ", "Escapism, over-sensitivity",
        "৩", "সমুদ্র সবুজ, বেগুনি", "Sea Green, Purple", "বৃহস্পতিবার", "Thursday", "কর্কট, বৃশ্চিক, বৃষ", "Cancer, Scorpio, Taurus")
)

@Composable
private fun ZodiacDetailSheet(
    nameEn: String,
    nameBn: String,
    symbol: String,
    isBn: Boolean,
    useBengali: Boolean,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val detail = ZODIAC_DETAILS[nameEn] ?: return
    fun num(value: String) = if (useBengali) NumberUtils.toBengaliDigits(value) else value

    BottomSheetDialog(onDismissRequest = onDismiss, heightFraction = 1f) {
        LazyColumn(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
        ) {
            item {
                // Full-screen sheet: UI back at the top, not only the
                // Close button at the bottom of the scroll.
                Row(Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("btn_zodiac_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBn) "ফিরে যান" else "Back",
                            tint = colors.primary
                        )
                    }
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(symbol, fontSize = 64.sp)
                    Text(
                        if (isBn) "$nameBn রাশি" else "$nameEn",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary
                    )
                    Text(
                        if (isBn) nameEn else nameBn,
                        fontSize = 15.sp,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                        Text(
                            if (isBn) detail.datesBn else detail.datesEn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZodiacInfoTile(if (isBn) "তত্ত্ব" else "Element", if (isBn) detail.elementBn else detail.elementEn, Modifier.weight(1f))
                    ZodiacInfoTile(if (isBn) "অধিপতি গ্রহ" else "Ruling Planet", if (isBn) detail.rulerBn else detail.rulerEn, Modifier.weight(1f))
                }
            }
            item {
                ZodiacSection(if (isBn) "স্বভাব ও বৈশিষ্ট্য" else "Personality", if (isBn) detail.traitsBn else detail.traitsEn)
            }
            item {
                ZodiacSection("✅ " + if (isBn) "শক্তির দিক" else "Strengths", if (isBn) detail.strengthsBn else detail.strengthsEn)
            }
            item {
                ZodiacSection("⚠️ " + if (isBn) "দুর্বল দিক" else "Weaknesses", if (isBn) detail.weaknessesBn else detail.weaknessesEn)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZodiacInfoTile(if (isBn) "ভাগ্য সংখ্যা" else "Lucky Number", num(detail.luckyNumber), Modifier.weight(1f))
                    ZodiacInfoTile(if (isBn) "ভাগ্য রং" else "Lucky Colour", if (isBn) detail.luckyColorBn else detail.luckyColorEn, Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZodiacInfoTile(if (isBn) "ভাগ্য বার" else "Lucky Day", if (isBn) detail.luckyDayBn else detail.luckyDayEn, Modifier.weight(1f))
                    ZodiacInfoTile(if (isBn) "মানানসই রাশি" else "Compatible", if (isBn) detail.compatibleBn else detail.compatibleEn, Modifier.weight(1f))
                }
            }
            item {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (isBn) "বন্ধ করুন" else "Close", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun ZodiacInfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary, softWrap = true)
        }
    }
}

@Composable
private fun ZodiacSection(title: String, body: String) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primary)
            Spacer(Modifier.height(6.dp))
            Text(body, fontSize = 14.5.sp, lineHeight = 22.sp, color = colors.textPrimary, softWrap = true)
        }
    }
}
