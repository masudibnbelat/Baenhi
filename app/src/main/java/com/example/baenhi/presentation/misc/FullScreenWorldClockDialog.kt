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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.ui.theme.Palette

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

    // Live clock ticker state: updates every 1 second
    var currentInstant by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            currentInstant = Instant.now()
            delay(1000L)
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
        AVAILABLE_WORLD_CITIES.filter { pinnedCityIds.contains(it.id) }
    }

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
                .testTag("full_screen_world_clock_dialog"),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.green
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = if (isBn) "লাইভ বিশ্ব ঘড়ি ও সময় মণ্ডল" else "Live World Clock & Time Zones",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isBn) "১২ ঘণ্টার ফরম্যাট • সেকেন্ডে সেকেন্ডে লাইভ পরিবর্তন" else "12-Hour Format • Real-time live seconds",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        // Add Clock Button
                        IconButton(
                            onClick = { showAddCitySheet = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.green.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Clock",
                                tint = colors.green
                            )
                        }
                    }
                }

                // Reference Dhaka Banner
                val dhakaTime = remember(currentInstant) {
                    ZonedDateTime.ofInstant(currentInstant, ZoneId.of("Asia/Dhaka"))
                }
                val dhakaH = dhakaTime.hour
                val dhaka12H = if (dhakaH % 12 == 0) 12 else dhakaH % 12
                val dhakaAmPm = if (dhakaH < 12) "AM" else "PM"
                val dhakaTimeFormatted = "%02d:%02d:%02d %s".format(dhaka12H, dhakaTime.minute, dhakaTime.second, dhakaAmPm).toBnDigits()
                val dhakaDateFormatted = dhakaTime.format(DateTimeFormatter.ofPattern("dd MMMM yyyy, EEEE", Locale("bn", "BD")))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF06331C) else Palette.Emerald50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🇧🇩", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBn) "বাংলাদেশ স্ট্যান্ডার্ড টাইম (রেফারেন্স)" else "Bangladesh Standard Time",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = dhakaDateFormatted,
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.green
                        ) {
                            Text(
                                text = dhakaTimeFormatted,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Cities Clock List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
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
                            onClick = { showAddCitySheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, tint = colors.green)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "+ আরো নতুন বিশ্ব ঘড়ি যোগ করুন" else "+ Add More World Clocks", color = colors.green)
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
            onDismissRequest = { showAddCitySheet = false },
            title = if (isBn) "ঘড়ি নির্বাচন করুন" else "Select Clocks",
            subtitle = if (isBn) "বিশ্ব ঘড়িতে দেখানোর শহর বেছে নিন" else "Choose cities shown on the world clock",
            style = AppDialogStyle.Centered,
            // The city list scrolls itself; the dialog must not add a second vertical scroll
            // (nested scrollables crash Compose with an infinite-height measurement error).
            scrollable = false,
            footer = {
                DialogActions(
                    closeText = if (isBn) "সম্পন্ন" else "Done",
                    onClose = { showAddCitySheet = false }
                )
            }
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
                    modifier = Modifier.fillMaxWidth(),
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
                            color = if (isSelected) colors.green.copy(alpha = 0.12f) else colors.cardBg,
                            border = BorderStroke(1.dp, if (isSelected) colors.green else colors.divider),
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
                                    Column {
                                        Text(
                                            text = if (isBn) city.cityNameBn else city.cityNameEn,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = if (isBn) city.countryBn else city.countryEn,
                                            fontSize = 12.sp,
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
    val second = zonedDateTime.second

    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    val amPm = if (hour24 < 12) "AM" else "PM"
    val timeFormatted = "%02d:%02d:%02d %s".format(hour12, minute, second, amPm).toBnDigits()

    val isDaylight = hour24 in 6..17
    val dayNightIcon = if (isDaylight) "☀️" else "🌙"

    // Time difference relative to Dhaka
    val offsetDiffSeconds = zonedDateTime.offset.totalSeconds - dhakaDateTime.offset.totalSeconds
    val diffHours = offsetDiffSeconds / 3600
    val diffMins = (kotlin.math.abs(offsetDiffSeconds) % 3600) / 60

    val diffTextBn = when {
        offsetDiffSeconds == 0 -> "একই সময়"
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

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Analog Watch Face
            MiniAnalogClockFace(
                hour = hour12,
                minute = minute,
                second = second,
                accentColor = colors.green,
                isDark = isDark,
                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Middle: City Name, Country & Timezone Offset
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(city.flagEmoji, fontSize = 17.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) city.cityNameBn else city.cityNameEn,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isBn) city.countryBn else city.countryEn,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Text(" • ", fontSize = 11.sp, color = colors.textSecondary)
                    Text(
                        text = "GMT $gmtOffsetStr",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (offsetDiffSeconds == 0) colors.green.copy(alpha = 0.15f) else Palette.SkySea.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isBn) "ঢাকার চেয়ে $diffTextBn" else diffTextEn,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (offsetDiffSeconds == 0) colors.green else Palette.SkySea,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Right: Digital 12-Hour Time & Day/Night Indicator
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dayNightIcon, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeFormatted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.green
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val dateStr = zonedDateTime.format(DateTimeFormatter.ofPattern("d MMM", Locale("bn", "BD")))
                Text(
                    text = dateStr,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

/**
 * Miniature Live Analog Clock Face with hour, minute, and live sweeping second hand.
 */
@Composable
private fun MiniAnalogClockFace(
    hour: Int,
    minute: Int,
    second: Int,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val dialBg = if (isDark) Color(0xFF1E293B) else Palette.Slate100
    val hourHandColor = if (isDark) Color.White else Color(0xFF1E293B)
    val secondHandColor = Palette.CoralRed

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Draw Clock Dial Circle
        drawCircle(
            color = dialBg,
            radius = radius,
            center = center
        )

        // Hour Ticks
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30.0) - 90.0)
            val startDist = radius * 0.78f
            val endDist = radius * 0.90f
            val startX = (center.x + startDist * cos(angle)).toFloat()
            val startY = (center.y + startDist * sin(angle)).toFloat()
            val endX = (center.x + endDist * cos(angle)).toFloat()
            val endY = (center.y + endDist * sin(angle)).toFloat()

            drawLine(
                color = accentColor.copy(alpha = 0.6f),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour Hand
        val hourAngle = Math.toRadians(((hour % 12 + minute / 60f) * 30.0) - 90.0)
        val hourLength = radius * 0.48f
        val hourEnd = Offset(
            (center.x + hourLength * cos(hourAngle)).toFloat(),
            (center.y + hourLength * sin(hourAngle)).toFloat()
        )
        drawLine(
            color = hourHandColor,
            start = center,
            end = hourEnd,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute Hand
        val minuteAngle = Math.toRadians(((minute + second / 60f) * 6.0) - 90.0)
        val minuteLength = radius * 0.68f
        val minuteEnd = Offset(
            (center.x + minuteLength * cos(minuteAngle)).toFloat(),
            (center.y + minuteLength * sin(minuteAngle)).toFloat()
        )
        drawLine(
            color = accentColor,
            start = center,
            end = minuteEnd,
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Second Hand (Sweeping Red)
        val secondAngle = Math.toRadians((second * 6.0) - 90.0)
        val secondLength = radius * 0.82f
        val secondEnd = Offset(
            (center.x + secondLength * cos(secondAngle)).toFloat(),
            (center.y + secondLength * sin(secondAngle)).toFloat()
        )
        drawLine(
            color = secondHandColor,
            start = center,
            end = secondEnd,
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Center Pin
        drawCircle(
            color = secondHandColor,
            radius = 2.5.dp.toPx(),
            center = center
        )
    }
}
