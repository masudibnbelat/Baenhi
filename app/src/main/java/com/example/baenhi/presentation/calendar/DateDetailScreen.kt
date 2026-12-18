package com.example.baenhi.presentation.calendar

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.presentation.common.ConfirmDialog
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDetailScreen(
    initialDate: LocalDate = LocalDate.now(),
    viewModel: CalendarViewModel? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDate by remember { mutableStateOf(initialDate) }
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    val context = LocalContext.current

    LaunchedEffect(selectedDate) {
        viewModel?.selectDate(selectedDate)
    }

    val calendarUiState by viewModel?.uiState?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(CalendarUiState()) }
    val events = calendarUiState.selectedDateEvents

    var showAddEventDialog by remember { mutableStateOf(false) }
    var eventToEdit by remember { mutableStateOf<EventEntity?>(null) }
    var eventToDelete by remember { mutableStateOf<EventEntity?>(null) }

    if (showAddEventDialog || eventToEdit != null) {
        EventDialog(
            initialEvent = eventToEdit,
            onDismiss = {
                showAddEventDialog = false
                eventToEdit = null
            },
            onSave = { title, description, time, reminder ->
                if (eventToEdit != null) {
                    viewModel?.updateEvent(eventToEdit!!.copy(title = title, description = description, timeString = time, reminderMinutesBefore = reminder))
                } else {
                    viewModel?.addEvent(title, description, time, reminder)
                }
                showAddEventDialog = false
                eventToEdit = null
            }
        )
    }

    ConfirmDialog(
        visible = eventToDelete != null,
        title = stringResource(R.string.delete_event),
        message = stringResource(R.string.confirm_delete),
        confirmText = stringResource(R.string.delete),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            eventToDelete?.let { viewModel?.deleteEvent(it) }
            eventToDelete = null
        },
        onDismiss = { eventToDelete = null },
        confirmTestTag = "btn_confirm_delete_date_event"
    )

    val unified = remember(selectedDate, calendarUiState.settings.hijriAdjustment) {
        CalendarConversionEngine.getUnifiedDate(selectedDate, calendarUiState.settings.hijriAdjustment)
    }
    val sunTimes = remember(selectedDate, calendarUiState.settings.district) {
        BangladeshSunTithiCalculator.calculateSunTimes(selectedDate, calendarUiState.settings.district)
    }
    val tithi = remember(selectedDate) {
        BangladeshSunTithiCalculator.calculateTithi(selectedDate)
    }
    val panjika = remember(selectedDate, calendarUiState.settings.district) {
        BangladeshSunTithiCalculator.calculateDailyPanjika(selectedDate, calendarUiState.settings.district)
    }
    val horoscopes = remember(selectedDate) {
        BangladeshSunTithiCalculator.calculateHoroscopes(selectedDate)
    }
    var expandedRashiIndex by remember { mutableStateOf<Int?>(null) }
    val dayWindows = remember(selectedDate, calendarUiState.settings.district) {
        PanjikaData.dayWindows(selectedDate, calendarUiState.settings.district)
    }
    val moonTimes = remember(selectedDate, calendarUiState.settings.district) {
        PanjikaData.moonTimes(selectedDate, calendarUiState.settings.district)
    }
    val upcomingFromDate = remember(selectedDate, calendarUiState.settings.hijriAdjustment) {
        UpcomingEvents.build(selectedDate, calendarUiState.settings.hijriAdjustment, daysAhead = 90).take(3)
    }

    val prevDate = remember(selectedDate) { selectedDate.minusDays(1) }
    val nextDate = remember(selectedDate) { selectedDate.plusDays(1) }

    val prevMonthBn = CalendarConversionEngine.GREGORIAN_MONTHS_BN[prevDate.monthValue - 1]
    val nextMonthBn = CalendarConversionEngine.GREGORIAN_MONTHS_BN[nextDate.monthValue - 1]

    val prevDayBn = NumberUtils.toBengaliDigits(prevDate.dayOfMonth)
    val nextDayBn = NumberUtils.toBengaliDigits(nextDate.dayOfMonth)

    val gDayBn = NumberUtils.toBengaliDigits(String.format("%02d", unified.gregorian.day))
    val gYearBn = NumberUtils.toBengaliDigits(unified.gregorian.year)

    val bDayBn = NumberUtils.toBengaliDigits(unified.bangla.day)
    val bYearBn = NumberUtils.toBengaliDigits(unified.bangla.year)

    val hDayBn = NumberUtils.toBengaliDigits(unified.hijri.day)
    val hYearBn = NumberUtils.toBengaliDigits(unified.hijri.year)

    val isToday = selectedDate == LocalDate.now()

    val colors = rememberAppColors()
    // Dynamic theme accent color
    val primaryColor = colors.primary

    val datePickerDialog = remember(selectedDate) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "$bDayBn ${unified.bangla.monthNameBn} $bYearBn",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("btn_date_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = primaryColor
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { selectedDate = LocalDate.now() },
                        modifier = Modifier.testTag("btn_date_detail_refresh_today")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.today),
                            tint = primaryColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            // Bottom Sticky Navigation Bar matching screenshot
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous Date Button: < ৫ সেপ্টেম্বর
                    OutlinedButton(
                        onClick = { selectedDate = prevDate },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("btn_date_detail_prev"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryColor
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(primaryColor)
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "$prevDayBn $prevMonthBn",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 15.sp),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    // Next Date Button: ৭ সেপ্টেম্বর >
                    OutlinedButton(
                        onClick = { selectedDate = nextDate },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("btn_date_detail_next"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryColor
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(primaryColor)
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "$nextDayBn $nextMonthBn",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 15.sp),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Calendar Picker Button
                    OutlinedIconButton(
                        onClick = { datePickerDialog.show() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("btn_date_detail_pick_calendar"),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(primaryColor)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "তারিখ নির্বাচন করুন",
                            tint = primaryColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Holiday first: big highlighted banner, impossible to miss.
            if (unified.holidays.isNotEmpty()) {
                unified.holidays.forEach { h ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = primaryColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Celebration,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isBn) h.nameBn else h.nameEn.ifBlank { h.nameBn },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = androidx.compose.ui.graphics.Color.White
                                )
                                Text(
                                    text = if (isBn) {
                                        if (h.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক/ধর্মীয় দিবস"
                                    } else {
                                        if (h.isPublicHoliday) "Public holiday" else "Optional/religious day"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // Card 1: তারিখ (Gregorian Date Card matching screenshot)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_date_detail_gregorian")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isToday) (if (isBn) "আজ" else "Today") else (if (isBn) "তারিখ" else "Date"),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isBn) "$gDayBn ${unified.gregorian.monthNameBn} $gYearBn" else "${unified.gregorian.day} ${unified.gregorian.monthNameEn} ${unified.gregorian.year}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isBn) unified.dayOfWeekBn else unified.dayOfWeekEn,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val dayOfYear = selectedDate.dayOfYear
                        val daysLeftInYear = selectedDate.lengthOfYear() - dayOfYear
                        HighlightPill(
                            if (isBn) "বছরের ${NumberUtils.toBengaliDigits(dayOfYear)}তম দিন"
                            else "Day $dayOfYear of the year",
                            modifier = Modifier.weight(1f)
                        )
                        // Deliberate two lines so it never breaks mid-line.
                        HighlightPill(
                            if (isBn) "বছর শেষ হতে\nবাকি ${NumberUtils.toBengaliDigits(daysLeftInYear)} দিন"
                            else "$daysLeftInYear days left\nin the year",
                            modifier = Modifier.weight(1f)
                        )
                    }

                }
            }

            // Card 2: হিজরী তারিখ (Hijri Date Card matching screenshot)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_date_detail_hijri")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBn) "হিজরী তারিখ" else "Hijri Date",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isBn) "$hDayBn ${unified.hijri.monthNameBn} $hYearBn" else "${unified.hijri.day} ${unified.hijri.monthNameEn} ${unified.hijri.year}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isBn) "বিঃ দ্রঃ হিজরী পঞ্জিকা চাঁদ দেখার উপর নির্ভরশীল। এই গণনা আগাম আনুমানিক ধারনা দেয় মাত্র। বাস্তব তারিখের সাথে ১ থেকে ২ দিনের তফাত হতে পারে।" else "Note: The Hijri calendar depends on moon sighting. This is an advance estimate and may differ from the actual date by 1–2 days.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Card 3: বাংলা তারিখ + সূর্য-চন্দ্রের বড় টাইল (আলাদা আলাদা, বড় ফন্ট)
            DetailSectionCard(
                title = "",
                testTag = "card_date_detail_bangla"
            ) {
                // Season huge (2026-12-18): no Bangla date line here,
                // it already sits in the top bar.
                val seasonIcon = when (unified.bangla.seasonBn) {
                    "গ্রীষ্ম" -> "☀️"
                    "বর্ষা" -> "🌧️"
                    "শরৎ" -> "🍂"
                    "হেমন্ত" -> "🌾"
                    "শীত" -> "❄️"
                    else -> "🌸"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(seasonIcon, fontSize = 44.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isBn) "${unified.bangla.seasonBn}কাল" else unified.bangla.seasonEn,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryColor
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Tithi + sun times: two big lines in their own surface.
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = primaryColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tithi.moonPhaseIcon, fontSize = 34.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${tithi.nameBn} (${tithi.pakshaBn})",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = if (isBn)
                                "🌅 ${sunTimes.sunriseTime}\n🌇 ${sunTimes.sunsetTime}"
                            else
                                "🌅 ${sunTimes.sunriseEn}\n🌇 ${sunTimes.sunsetEn}",
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigInfoTile("☀️", if (isBn) "দিবাভাগ" else "Day length",
                        if (isBn) sunTimes.dayDurationBn else sunTimes.dayDurationEn, Modifier.weight(1f))
                    BigInfoTile("🌙", if (isBn) "রাত্রিভাগ" else "Night length",
                        if (isBn) sunTimes.nightDurationBn else sunTimes.nightDurationEn, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigInfoTile("🌔", if (isBn) "চন্দ্রোদয় (আনুমানিক)" else "Moonrise (approx.)",
                        moonTimes.first, Modifier.weight(1f))
                    BigInfoTile("🌖", if (isBn) "চন্দ্রাস্ত (আনুমানিক)" else "Moonset (approx.)",
                        moonTimes.second, Modifier.weight(1f))
                }
            }

            // Card 4: তিথি, নক্ষত্র, যোগ, করণ — প্রতিটা আলাদা বড় কার্ডে
            DetailSectionCard(
                title = if (isBn) "বৈদিক পঞ্জিকা বিবরণ" else "Vedic Panjika Details",
                testTag = "card_date_detail_vedic"
            ) {
                PanjikaItemCard(tithi.moonPhaseIcon, if (isBn) "তিথি" else "Tithi",
                    "${tithi.nameBn} (${tithi.pakshaBn})", panjika.tithi.detailsBn)
                Spacer(modifier = Modifier.height(12.dp))
                PanjikaItemCard("⭐", if (isBn) "নক্ষত্র" else "Nakshatra",
                    panjika.nakshatra.nameBn, panjika.nakshatra.detailsBn)
                Spacer(modifier = Modifier.height(12.dp))
                PanjikaItemCard("🪐", if (isBn) "যোগ" else "Yoga",
                    panjika.jog.nameBn, panjika.jog.detailsBn)
                Spacer(modifier = Modifier.height(12.dp))
                PanjikaItemCard("✨", if (isBn) "করণ" else "Karana",
                    panjika.koron.nameBn, panjika.koron.detailsBn)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigInfoTile("🌙", if (isBn) "চন্দ্র রাশি" else "Moon sign",
                        panjika.moonSignBn, Modifier.weight(1f))
                    BigInfoTile("☀️", if (isBn) "সূর্য রাশি" else "Sun sign",
                        panjika.sunSignBn, Modifier.weight(1f))
                }
            }

            // Card 5: শুভ ও অশুভ সময় — বড় হাইলাইট কার্ড
            DetailSectionCard(
                title = if (isBn) "শুভ ও অশুভ সময়" else "Auspicious & Inauspicious Times",
                testTag = "card_date_detail_muhurta"
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = primaryColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        Text(
                            "✨",
                            fontSize = 110.sp,
                            color = primaryColor.copy(alpha = 0.10f),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isBn) "✨ শুভ মুহূর্ত" else "✨ Auspicious time",
                                fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = primaryColor
                            )
                            Text(panjika.shubhTimeBn, fontSize = 20.sp, lineHeight = 30.sp,
                                fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            Text(
                                text = if (isBn) "অমৃত যোগ: ${dayWindows.amritaYoga}" else "Amrita Yoga: ${dayWindows.amritaYoga}",
                                fontSize = 18.sp, color = colors.textSecondary
                            )
                            Text(
                                text = if (isBn) "মাহেন্দ্র যোগ: ${dayWindows.mahendraYoga}" else "Mahendra Yoga: ${dayWindows.mahendraYoga}",
                                fontSize = 18.sp, color = colors.textSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        Text(
                            "⚠️",
                            fontSize = 110.sp,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isBn) "⚠️ অশুভ সময়" else "⚠️ Inauspicious time",
                                fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(panjika.ashubhTimeBn, fontSize = 20.sp, lineHeight = 30.sp,
                                fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            Text(
                                text = if (isBn) "বারবেলা: ${dayWindows.barBela}" else "Bar Bela: ${dayWindows.barBela}",
                                fontSize = 18.sp, color = colors.textSecondary
                            )
                            Text(
                                text = if (isBn) "কালবেলা: ${dayWindows.kalBela}" else "Kal Bela: ${dayWindows.kalBela}",
                                fontSize = 18.sp, color = colors.textSecondary
                            )
                            Text(
                                text = if (isBn) "কালরাত্রি: ${dayWindows.kalRatri}" else "Kal Ratri: ${dayWindows.kalRatri}",
                                fontSize = 18.sp, color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Card 6: সামনের বিশেষ দিন — পূর্ণিমা/অমাবস্যা/একাদশী ও আসন্ন দিবস
            DetailSectionCard(
                title = if (isBn) "সামনে যা আসছে" else "Coming Up",
                testTag = "card_date_detail_upcoming"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val purnimaDays = PanjikaData.daysUntilNextTithi(selectedDate, "পূর্ণিমা")
                    val amavasyaDays = PanjikaData.daysUntilNextTithi(selectedDate, "অমাবস্যা")
                    val ekadashiDays = PanjikaData.daysUntilNextTithi(selectedDate, "একাদশী")
                    BigInfoTile("🌕", if (isBn) "পূর্ণিমা" else "Purnima",
                        if (isBn) "${NumberUtils.toBengaliDigits(purnimaDays)} দিন পর" else "in $purnimaDays days",
                        Modifier.weight(1f))
                    BigInfoTile("🌑", if (isBn) "অমাবস্যা" else "Amavasya",
                        if (isBn) "${NumberUtils.toBengaliDigits(amavasyaDays)} দিন পর" else "in $amavasyaDays days",
                        Modifier.weight(1f))
                    BigInfoTile("🪷", if (isBn) "একাদশী" else "Ekadashi",
                        if (isBn) "${NumberUtils.toBengaliDigits(ekadashiDays)} দিন পর" else "in $ekadashiDays days",
                        Modifier.weight(1f))
                }
                if (upcomingFromDate.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    upcomingFromDate.forEach { event ->
                        val daysLeft = (event.date.toEpochDay() - selectedDate.toEpochDay()).toInt()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBn) event.titleBn else event.titleEn,
                                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (isBn)
                                            "${NumberUtils.toBengaliDigits(event.date.dayOfMonth)} ${CalendarConversionEngine.GREGORIAN_MONTHS_BN[event.date.monthValue - 1]} ${NumberUtils.toBengaliDigits(event.date.year)}"
                                        else "${event.date.dayOfMonth} ${event.date.month} ${event.date.year}",
                                        fontSize = 15.sp, color = colors.textSecondary
                                    )
                                }
                                HighlightPill(
                                    when {
                                        daysLeft == 0 -> if (isBn) "আজ" else "Today"
                                        daysLeft == 1 -> if (isBn) "আগামীকাল" else "Tomorrow"
                                        isBn -> "${NumberUtils.toBengaliDigits(daysLeft)} দিন পর"
                                        else -> "in $daysLeft days"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Card 4: এই দিনের ইভেন্ট ও নোট (Events & Notes Card)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_date_detail_events")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(shape = CircleShape, color = primaryColor.copy(alpha = 0.14f)) {
                                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Event,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isBn) "এই দিনের ইভেন্ট ও নোট" else "Events & Notes",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryColor,
                                maxLines = 1, softWrap = false
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        // Round red + button, fixed size (was stretching).
                        Surface(
                            shape = CircleShape,
                            color = primaryColor,
                            modifier = Modifier.size(44.dp)
                                .clickable { showAddEventDialog = true }
                                .testTag("btn_date_detail_add_event")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = if (isBn) "যোগ করুন" else "Add",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (events.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🗓️", fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isBn) "এই তারিখে কোনো ইভেন্ট বা নোট নেই।" else "No events or notes on this date.",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { showAddEventDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(46.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (isBn) "নতুন ইভেন্ট বা স্মারক লিখুন" else "Add event or reminder",
                                        fontWeight = FontWeight.Bold, fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            events.forEach { event ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 0.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = event.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (event.timeString.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "⏰ ${event.timeString}" + if (event.reminderMinutesBefore >= 0) "  🔔" else "",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = primaryColor,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            if (event.description.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = event.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { eventToEdit = event },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { eventToDelete = event },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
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

            // Card 5: দৈনিক রাশিফল (১২ রাশির ফলাফল)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_date_detail_horoscope")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) "✨ আজকের রাশিফল (১২ রাশি)" else "✨ Today's Horoscope (12 signs)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) "তারিখ ভিত্তিক বৈদিক জ্যোতিষ গণনা ও শুভ সংখ্যা" else "Date-based Vedic astrology & lucky numbers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    horoscopes.forEachIndexed { index, rashi ->
                        val isExpanded = expandedRashiIndex == index
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isExpanded) {
                                primaryColor.copy(alpha = 0.10f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                            },
                            onClick = {
                                expandedRashiIndex = if (isExpanded) null else index
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = rashi.symbol, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${rashi.signBn} রাশি",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "(${rashi.elementBn})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "শুভ: ${rashi.luckyNumberBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                                            tint = primaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = rashi.predictionBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 20.sp
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "শুভ রং: ${rashi.luckyColor}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = primaryColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "শুভ সংখ্যা: ${rashi.luckyNumberBn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = primaryColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/** Big separated section card for the date-detail page (2026-12-18 redesign). */
@Composable
private fun DetailSectionCard(
    title: String,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp, horizontal = 18.dp)
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            content()
        }
    }
}

/** Highlight pill used for season / days-left / day-of-year chips. */
@Composable
private fun HighlightPill(text: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.primary.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

/** Big icon + label + value tile, two or three per row. */
@Composable
private fun BigInfoTile(icon: String, label: String, value: String, modifier: Modifier = Modifier) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier
    ) {
        Box {
            Text(
                icon,
                fontSize = 72.sp,
                color = colors.primary.copy(alpha = 0.10f),
                modifier = Modifier.align(Alignment.BottomEnd)
            )
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(icon, fontSize = 30.sp, textAlign = TextAlign.Center)
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary, textAlign = TextAlign.Center,
                    maxLines = 1, softWrap = false)
                Text(
                    value,
                    fontSize = if (value.length > 9) 16.sp else 20.sp,
                    maxLines = 1, softWrap = false,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary,
                    lineHeight = 27.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** One panjika item (tithi/nakshatra/yoga/karana) as its own big highlighted
 *  card: icon chip, big name, and a huge faint watermark icon behind. */
@Composable
private fun PanjikaItemCard(icon: String, label: String, name: String, details: String) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            // Huge faint watermark icon in the background corner.
            Text(
                icon,
                fontSize = 96.sp,
                color = colors.primary.copy(alpha = 0.10f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 0.dp)
            )
            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primary.copy(alpha = 0.12f),
                        modifier = Modifier.size(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(icon, fontSize = 32.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        name,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        lineHeight = 32.sp,
                        modifier = Modifier.weight(1f)
                    )
                    // Tag pill at top-right (2026-12-18).
                    Surface(
                        shape = CircleShape,
                        color = colors.primary.copy(alpha = 0.14f),
                        modifier = Modifier.align(Alignment.Top)
                    ) {
                        Text(
                            label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    details,
                    fontSize = 17.sp,
                    lineHeight = 26.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}
