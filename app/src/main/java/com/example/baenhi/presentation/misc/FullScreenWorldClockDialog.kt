package com.example.baenhi.presentation.misc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.ui.theme.rememberAppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.cos
import kotlin.math.sin
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.presentation.common.ModalIconButton

data class WorldCityClock(
    val id: String,
    val cityNameBn: String,
    val cityNameEn: String,
    val countryBn: String,
    val countryEn: String,
    val flagEmoji: String,
    val zoneId: ZoneId,
    val isDefaultPinned: Boolean = false
)

val AVAILABLE_WORLD_CITIES = listOf(
    WorldCityClock("dhaka", "ঢাকা", "Dhaka", "বাংলাদেশ", "Bangladesh", "🇧🇩", ZoneId.of("Asia/Dhaka"), true),
    WorldCityClock("makkah", "পবিত্র মক্কা মুকাররমা", "Makkah", "সৌদি আরব", "Saudi Arabia", "🇸🇦", ZoneId.of("Asia/Riyadh"), true),
    WorldCityClock("madinah", "পবিত্র মদিনা মুনাওয়ারা", "Madinah", "সৌদি আরব", "Saudi Arabia", "🇸🇦", ZoneId.of("Asia/Riyadh"), true),
    WorldCityClock("dubai", "দুবাই", "Dubai", "সংযুক্ত আরব আমিরাত", "UAE", "🇦🇪", ZoneId.of("Asia/Dubai"), true),
    WorldCityClock("london", "লন্ডন", "London", "যুক্তরাজ্য", "United Kingdom", "🇬🇧", ZoneId.of("Europe/London"), true),
    WorldCityClock("new_york", "নিউ ইয়র্ক", "New York", "যুক্তরাষ্ট্র", "USA", "🇺🇸", ZoneId.of("America/New_York"), true),
    WorldCityClock("tokyo", "টোকিও", "Tokyo", "জাপান", "Japan", "🇯🇵", ZoneId.of("Asia/Tokyo"), true),
    WorldCityClock("sydney", "সিডনি", "Sydney", "অস্ট্রেলিয়া", "Australia", "🇦🇺", ZoneId.of("Australia/Sydney"), true),
    WorldCityClock("toronto", "টরন্টো", "Toronto", "কানাডা", "Canada", "🇨🇦", ZoneId.of("America/Toronto"), false),
    WorldCityClock("kuala_lumpur", "কুয়ালালামপুর", "Kuala Lumpur", "মালয়েশিয়া", "Malaysia", "🇲🇾", ZoneId.of("Asia/Kuala_Lumpur"), false),
    WorldCityClock("singapore", "সিঙ্গাপুর", "Singapore", "সিঙ্গাপুর", "Singapore", "🇸🇬", ZoneId.of("Asia/Singapore"), false),
    WorldCityClock("istanbul", "ইস্তাম্বুল", "Istanbul", "তুরস্ক", "Turkey", "🇹🇷", ZoneId.of("Europe/Istanbul"), false),
    WorldCityClock("cairo", "কায়রো", "Cairo", "মিশর", "Egypt", "🇪🇬", ZoneId.of("Africa/Cairo"), false),
    WorldCityClock("paris", "প্যারিস", "Paris", "ফ্রান্স", "France", "🇫🇷", ZoneId.of("Europe/Paris"), false),
    WorldCityClock("berlin", "বার্লিন", "Berlin", "জার্মানি", "Germany", "🇩🇪", ZoneId.of("Europe/Berlin"), false),
    WorldCityClock("los_angeles", "লস অ্যাঞ্জেলেস", "Los Angeles", "যুক্তরাষ্ট্র", "USA", "🇺🇸", ZoneId.of("America/Los_Angeles"), false),
    WorldCityClock("chicago", "শিকাগো", "Chicago", "যুক্তরাষ্ট্র", "USA", "🇺🇸", ZoneId.of("America/Chicago"), false),
    WorldCityClock("doha", "দোহা", "Doha", "কাতার", "Qatar", "🇶🇦", ZoneId.of("Asia/Qatar"), false),
    WorldCityClock("kuwait", "কুয়েত সিটি", "Kuwait City", "কুয়েত", "Kuwait", "🇰🇼", ZoneId.of("Asia/Kuwait"), false),
    WorldCityClock("muscat", "মাস্কাট", "Muscat", "ওমান", "Oman", "🇴🇲", ZoneId.of("Asia/Muscat"), false),
    WorldCityClock("rome", "রোম", "Rome", "ইতালি", "Italy", "🇮🇹", ZoneId.of("Europe/Rome"), false),
    WorldCityClock("seoul", "সিউল", "Seoul", "দক্ষিণ কোরিয়া", "South Korea", "🇰🇷", ZoneId.of("Asia/Seoul"), false),
    WorldCityClock("bangkok", "ব্যাংকক", "Bangkok", "থাইল্যান্ড", "Thailand", "🇹🇭", ZoneId.of("Asia/Bangkok"), false),
    WorldCityClock("delhi", "নয়াদিল্লি", "New Delhi", "ভারত", "India", "🇮🇳", ZoneId.of("Asia/Kolkata"), false)
)

/**
 * Full-screen Live World Clock Dialog with 12-hour AM/PM format, ticking seconds,
 * customizable city list, analog and digital faces, and relative time offsets.
 */
@Composable
fun FullScreenWorldClockDialog(
    onDismiss: () -> Unit,
    isBn: Boolean = true
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    // Live clock ticker: smooth real-time sweep (2026-12-18)
    var currentInstant by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            currentInstant = Instant.now()
            delay(50L)
        }
    }

    // List of active pinned city IDs (user can add/remove)
    var pinnedCityIds by remember {
        mutableStateOf(
            AVAILABLE_WORLD_CITIES.filter { it.isDefaultPinned }.map { it.id }.toSet()
        )
    }

    var showAddCitySheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val activeCities = remember(pinnedCityIds) {
        AVAILABLE_WORLD_CITIES
            .filter { pinnedCityIds.contains(it.id) }
            .distinctBy { it.id }
    }

    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
        heightFraction = 1f
    ) {
        // BottomSheetDialog's own BackHandler handles system back; the
        // add-city AppDialog below is composed after this sheet, so its
        // handler registers later and back closes it first (LIFO).
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("full_screen_world_clock_dialog"),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                ModalHeader(
                    showClose = false,
                    title = if (isBn) "লাইভ বিশ্ব ঘড়ি ও সময় মণ্ডল" else "Live World Clock & Time Zones",
                    subtitle = if (isBn) "১২ ঘণ্টার ফরম্যাট • সেকেন্ডে সেকেন্ডে লাইভ পরিবর্তন" else "12-Hour Format • Real-time live seconds",
                    onDismiss = onDismiss,
                    headerActions = {
                        ModalIconButton(
                            icon = Icons.Default.Add,
                            contentDescription = if (isBn) "ঘড়ি যোগ করুন" else "Add Clock",
                            onClick = { searchQuery = ""; showAddCitySheet = true }
                        )
                    }
                )

                // Cities Clock List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = com.example.baenhi.ui.theme.percentWidth(0.045f).coerceIn(14.dp, 32.dp)),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    // Google-Clock style hero: big analog clock (Dhaka time)
                    item(key = "big_analog_clock") {
                        BigAnalogClockSection(currentInstant = currentInstant, isBn = isBn)
                    }

                    items(activeCities, key = { it.id }) { city ->
                        LiveCityClockCard(
                            city = city,
                            currentInstant = currentInstant,
                            dhakaZone = ZoneId.of("Asia/Dhaka"),
                            isBn = isBn,
                            onRemove = {
                                if (pinnedCityIds.size > 1) {
                                    pinnedCityIds = pinnedCityIds - city.id
                                }
                            }
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = { searchQuery = ""; showAddCitySheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, tint = colors.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "+ আরো নতুন বিশ্ব ঘড়ি যোগ করুন" else "+ Add More World Clocks", color = colors.primary)
                        }
                    }
                }
            }
        }
    }

    // Add / Toggle Clock Bottom Sheet Dialog
    if (showAddCitySheet) {
        AppDialog(
            visible = true,
            // Reset search so reopening the sheet shows all cities again.
            onDismissRequest = { showAddCitySheet = false; searchQuery = "" },
            title = if (isBn) "ঘড়ি নির্বাচন করুন" else "Select Clocks",
            subtitle = if (isBn) "বিশ্ব ঘড়িতে দেখানোর শহর বেছে নিন" else "Choose cities shown on the world clock",
            style = AppDialogStyle.Centered,
            // The city list scrolls itself; the dialog must not add a second vertical scroll
            // (nested scrollables crash Compose with an infinite-height measurement error).
            scrollable = false
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isBn) "শহর বা দেশ খুঁজুন..." else "Search city or country...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                val filteredAvailable = remember(searchQuery) {
                    if (searchQuery.isBlank()) AVAILABLE_WORLD_CITIES else {
                        AVAILABLE_WORLD_CITIES.filter {
                            it.cityNameBn.contains(searchQuery, ignoreCase = true) ||
                                    it.cityNameEn.contains(searchQuery, ignoreCase = true) ||
                                    it.countryBn.contains(searchQuery, ignoreCase = true) ||
                                    it.countryEn.contains(searchQuery, ignoreCase = true)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredAvailable) { city ->
                        val isSelected = pinnedCityIds.contains(city.id)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.cardBg,
                            border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pinnedCityIds = if (isSelected) {
                                        if (pinnedCityIds.size > 1) pinnedCityIds - city.id else pinnedCityIds
                                    } else {
                                        pinnedCityIds + city.id
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(city.flagEmoji, fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) city.cityNameBn else city.cityNameEn,
                                            fontSize = 14.5.sp,
                                            lineHeight = 19.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isBn) city.countryBn else city.countryEn,
                                            fontSize = 14.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }

                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        pinnedCityIds = if (checked) {
                                            pinnedCityIds + city.id
                                        } else {
                                            if (pinnedCityIds.size > 1) pinnedCityIds - city.id else pinnedCityIds
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Live City Clock Card with Analog Watch Face, 12-Hour AM/PM Time,
 * ticking seconds, and relative offset to Bangladesh.
 */
@Composable
private fun LiveCityClockCard(
    city: WorldCityClock,
    currentInstant: Instant,
    dhakaZone: ZoneId,
    isBn: Boolean,
    onRemove: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val zonedDateTime = remember(currentInstant, city.zoneId) {
        ZonedDateTime.ofInstant(currentInstant, city.zoneId)
    }
    val dhakaDateTime = remember(currentInstant, dhakaZone) {
        ZonedDateTime.ofInstant(currentInstant, dhakaZone)
    }

    val hour24 = zonedDateTime.hour
    val minute = zonedDateTime.minute

    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val amPm = if (hour24 < 12) "AM" else "PM"
    val timeFormatted = "%02d:%02d:%02d %s".format(hour12, minute, zonedDateTime.second, amPm).toBnDigits()

    val isDaylight = hour24 in 6..17
    val dayNightIcon = if (isDaylight) "☀️" else "🌙"

    // Time difference relative to Dhaka
    val offsetDiffSeconds = zonedDateTime.offset.totalSeconds - dhakaDateTime.offset.totalSeconds
    val diffHours = offsetDiffSeconds / 3600
    val diffMins = (kotlin.math.abs(offsetDiffSeconds) % 3600) / 60

    val diffTextBn = when {
        offsetDiffSeconds == 0 -> if (isBn) "একই সময়" else "Same time"
        offsetDiffSeconds > 0 -> {
            val hStr = if (diffHours > 0) "${diffHours.toString().toBnDigits()} ঘণ্টা " else ""
            val mStr = if (diffMins > 0) "${diffMins.toString().toBnDigits()} মিনিট " else ""
            "${hStr}${mStr}এগিয়ে"
        }
        else -> {
            val hStr = if (kotlin.math.abs(diffHours) > 0) "${kotlin.math.abs(diffHours).toString().toBnDigits()} ঘণ্টা " else ""
            val mStr = if (diffMins > 0) "${diffMins.toString().toBnDigits()} মিনিট " else ""
            "${hStr}${mStr}পিছিয়ে"
        }
    }

    val diffTextEn = when {
        offsetDiffSeconds == 0 -> "Same time"
        offsetDiffSeconds > 0 -> "+${diffHours}h ahead"
        else -> "${diffHours}h behind"
    }

    val gmtOffsetStr = zonedDateTime.offset.id.replace("Z", "+00:00")

    val dateStr = zonedDateTime
        .format(DateTimeFormatter.ofPattern("d MMMM", Locale("bn", "BD")))
        .let { if (isBn) it.toBnDigits() else it }
    val gmtText = if (isBn) gmtOffsetStr.toBnDigits() else gmtOffsetStr

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Google-Clock style: city info left (wraps, never clips),
        // big digital time in a fixed-width right column, pill on its
        // own row below so nothing can overlap.
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(city.flagEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) city.cityNameBn else city.cityNameEn,
                                fontSize = 18.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = (if (isBn) city.countryBn else city.countryEn) +
                                " • GMT " + gmtText + " • " + dateStr,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.widthIn(min = 104.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(dayNightIcon, fontSize = 13.sp)
                        Text(
                            text = timeFormatted,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End,
                            color = colors.primary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.primary.copy(alpha = if (offsetDiffSeconds == 0) 0.15f else 0.12f),
                    modifier = Modifier
                ) {
                    Text(
                        text = if (isBn) "ঢাকার চেয়ে $diffTextBn" else diffTextEn,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Google-Clock style hero: big analog clock showing Dhaka time,
 * with timezone + date label below it.
 */
@Composable
private fun BigAnalogClockSection(currentInstant: Instant, isBn: Boolean) {
    val colors = rememberAppColors()
    val dhaka = remember(currentInstant) {
        ZonedDateTime.ofInstant(currentInstant, ZoneId.of("Asia/Dhaka"))
    }
    val second = dhaka.second + dhaka.nano / 1_000_000_000f
    val dateLabel = remember(dhaka.toLocalDate(), isBn) {
        val locale = if (isBn) Locale("bn", "BD") else Locale.ENGLISH
        val formatted = dhaka.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
        if (isBn) "বাংলাদেশ সময় | ${formatted.toBnDigits()}"
        else "Bangladesh Time | $formatted"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val clockSize = if (maxWidth * 0.62f > 300.dp) 300.dp else maxWidth * 0.62f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(clockSize)) {
                BigAnalogClockFace(
                    hour = dhaka.hour,
                    minute = dhaka.minute,
                    second = second,
                    modifier = Modifier.fillMaxSize()
                )
                val numeralStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
                Text(
                    text = if (isBn) "১২" else "12",
                    style = numeralStyle,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = clockSize * 0.055f)
                )
                Text(
                    text = if (isBn) "৩" else "3",
                    style = numeralStyle,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = clockSize * 0.07f)
                )
                Text(
                    text = if (isBn) "৬" else "6",
                    style = numeralStyle,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = clockSize * 0.055f)
                )
                Text(
                    text = if (isBn) "৯" else "9",
                    style = numeralStyle,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = clockSize * 0.07f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = dateLabel,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Big live analog clock face: minute/hour ticks, hour & minute hands,
 * smooth sweeping accent second hand with a short tail.
 */
@Composable
private fun BigAnalogClockFace(
    hour: Int,
    minute: Int,
    second: Float,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val dialBg = colors.headerBg
    val hourHandColor = colors.textPrimary
    val secondHandColor = colors.primary

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Draw Clock Dial Circle
        drawCircle(
            color = dialBg,
            radius = radius,
            center = center
        )
        drawCircle(
            color = colors.divider,
            radius = radius - 0.75.dp.toPx(),
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
        )

        // Minute ticks (small) + hour ticks (longer, stronger)
        for (i in 0 until 60) {
            val isHourTick = i % 5 == 0
            val angle = Math.toRadians((i * 6.0) - 90.0)
            val startDist = radius * if (isHourTick) 0.86f else 0.92f
            val endDist = radius * 0.96f
            val startX = (center.x + startDist * cos(angle)).toFloat()
            val startY = (center.y + startDist * sin(angle)).toFloat()
            val endX = (center.x + endDist * cos(angle)).toFloat()
            val endY = (center.y + endDist * sin(angle)).toFloat()

            drawLine(
                color = colors.textSecondary.copy(alpha = if (isHourTick) 0.75f else 0.35f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = if (isHourTick) 2.5.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour Hand
        val hourAngle = Math.toRadians(((hour % 12 + minute / 60f) * 30.0) - 90.0)
        val hourLength = radius * 0.50f
        val hourEnd = Offset(
            (center.x + hourLength * cos(hourAngle)).toFloat(),
            (center.y + hourLength * sin(hourAngle)).toFloat()
        )
        drawLine(
            color = hourHandColor,
            start = center,
            end = hourEnd,
            strokeWidth = 7.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute Hand
        val minuteAngle = Math.toRadians(((minute + second / 60f) * 6.0) - 90.0)
        val minuteLength = radius * 0.74f
        val minuteEnd = Offset(
            (center.x + minuteLength * cos(minuteAngle)).toFloat(),
            (center.y + minuteLength * sin(minuteAngle)).toFloat()
        )
        drawLine(
            color = hourHandColor,
            start = center,
            end = minuteEnd,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Second Hand (smooth sweep, theme accent, with short tail)
        val secondAngle = Math.toRadians((second * 6.0) - 90.0)
        val secondLength = radius * 0.84f
        val tailLength = radius * 0.18f
        val secondEnd = Offset(
            (center.x + secondLength * cos(secondAngle)).toFloat(),
            (center.y + secondLength * sin(secondAngle)).toFloat()
        )
        val secondTail = Offset(
            (center.x - tailLength * cos(secondAngle)).toFloat(),
            (center.y - tailLength * sin(secondAngle)).toFloat()
        )
        drawLine(
            color = secondHandColor,
            start = secondTail,
            end = secondEnd,
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Center Pin
        drawCircle(
            color = secondHandColor,
            radius = 6.dp.toPx(),
            center = center
        )
        drawCircle(
            color = dialBg,
            radius = 2.5.dp.toPx(),
            center = center
        )
    }
}
