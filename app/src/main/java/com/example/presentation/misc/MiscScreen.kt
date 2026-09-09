package com.example.presentation.misc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.calendar.BangladeshHolidays
import com.example.ui.theme.rememberAppColors
import com.example.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiscScreen(
    onNavigateToHijriCalendar: () -> Unit,
    onNavigateToAgeCalculator: () -> Unit,
    onNavigateToCaltape: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToSettings: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()

    var showHolidaysDialog by remember { mutableStateOf(false) }
    var showTideDialog by remember { mutableStateOf(false) }
    var showEclipseDialog by remember { mutableStateOf(false) }
    var showIftarDialog by remember { mutableStateOf(false) }
    var showDateDiffDialog by remember { mutableStateOf(false) }
    var showDayCountDialog by remember { mutableStateOf(false) }
    var showWorldClockDialog by remember { mutableStateOf(false) }
    var showCompassDialog by remember { mutableStateOf(false) }

    val greenColor = colors.green
    val dividerColor = colors.divider
    val screenBg = colors.screenBg

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Screen Header: বিবিধ
            Text(
                text = "বিবিধ",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier
                    .padding(bottom = 18.dp)
                    .testTag("misc_title")
            )

            // Section 1: তথ্য
            Text(
                text = "তথ্য",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // 4 Circular Green Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = "সরকারি ছুটি\n২০২৬",
                    icon = Icons.Filled.FormatListBulleted,
                    testTag = "btn_info_holidays",
                    onClick = { showHolidaysDialog = true }
                )
                MiscRoundButton(
                    title = "জোয়ার ভাটা",
                    icon = Icons.Filled.Waves,
                    testTag = "btn_info_tide",
                    onClick = { showTideDialog = true }
                )
                MiscRoundButton(
                    title = "গ্রহণ বিবরণ",
                    icon = Icons.Filled.BrightnessMedium,
                    testTag = "btn_info_eclipse",
                    onClick = { showEclipseDialog = true }
                )
                MiscRoundButton(
                    title = "ইফতারের\nসময়সূচি",
                    icon = Icons.Filled.NightsStay,
                    testTag = "btn_info_iftar",
                    onClick = { showIftarDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Section 2: বিবিধ উপযোগিতা
            Text(
                text = "বিবিধ উপযোগিতা",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // Row 1 of Utilities (4 items)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = "বয়স গণনা",
                    icon = Icons.Filled.Person,
                    testTag = "btn_util_age",
                    onClick = onNavigateToAgeCalculator
                )
                MiscRoundButton(
                    title = "তারিখ পার্থক্য",
                    icon = Icons.Filled.DateRange,
                    testTag = "btn_util_date_diff",
                    onClick = { showDateDiffDialog = true }
                )
                MiscRoundButton(
                    title = "দিন গণনা",
                    icon = Icons.Filled.CalendarMonth,
                    testTag = "btn_util_day_count",
                    onClick = { showDayCountDialog = true }
                )
                MiscRoundButton(
                    title = "সময় মণ্ডল",
                    icon = Icons.Filled.Public,
                    testTag = "btn_util_world_clock",
                    onClick = { showWorldClockDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 2 of Utilities (1 item on left)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = "দিক নির্ণয়",
                    icon = Icons.Filled.Explore,
                    testTag = "btn_util_compass",
                    onClick = { showCompassDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // --- Dialogs for Features ---

    // 1. সরকারি ছুটি ২০২৬ ডায়ালগ
    if (showHolidaysDialog) {
        val holidaysList = remember {
            BangladeshHolidays.getAllHolidaysForYear(2026).filter { it.second.isPublicHoliday }
        }
        val bengaliMonths = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val bengaliWeekdays = listOf(
            "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি"
        )

        AlertDialog(
            onDismissRequest = { showHolidaysDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text(
                    text = "সরকারি ছুটি ২০২৬",
                    fontWeight = FontWeight.Bold,
                    color = greenColor
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    holidaysList.forEach { (date, holiday) ->
                        val dayBn = NumberUtils.formatNumber(date.dayOfMonth, true)
                        val monthBn = bengaliMonths[date.monthValue - 1]
                        val dayOfWeekBn = bengaliWeekdays[date.dayOfWeek.value - 1]

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (colors.isDark) Color(0xFF262626) else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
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
                                        text = holiday.nameBn,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (holiday.isPublicHoliday) colors.fridayColor else greenColor
                                    )
                                    Text(
                                        text = "$dayBn $monthBn ২০২৬ ($dayOfWeekBn)",
                                        fontSize = 13.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                Surface(
                                    color = if (holiday.isPublicHoliday) {
                                        if (colors.isDark) Color(0xFF421C1C) else Color(0xFFFFEBEE)
                                    } else {
                                        if (colors.isDark) Color(0xFF1B3D22) else Color(0xFFE8F5E9)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (holiday.isPublicHoliday) "সরকারি" else "ঐচ্ছিক",
                                        color = if (holiday.isPublicHoliday) colors.fridayColor else greenColor,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHolidaysDialog = false }) {
                    Text("ঠিক আছে", color = greenColor, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 2. জোয়ার ভাটা ডায়ালগ
    if (showTideDialog) {
        AlertDialog(
            onDismissRequest = { showTideDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text("জোয়ার ভাটা সময়সূচি", fontWeight = FontWeight.Bold, color = greenColor)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("চট্টগ্রাম বন্দর ও কর্ণফুলী নদী (আজ):", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = colors.textPrimary)
                    Text("• প্রথম জোয়ার: ০৪:১২ ভোর (উচ্চতা ৩.৮৫ মিটার)", color = colors.textSecondary)
                    Text("• প্রথম ভাটা: ১০:৪৮ সকাল (উচ্চতা ০.৫২ মিটার)", color = colors.textSecondary)
                    Text("• দ্বিতীয় জোয়ার: ১৬:৩৫ বিকেল (উচ্চতা ৩.৯২ মিটার)", color = colors.textSecondary)
                    Text("• দ্বিতীয় ভাটা: ২৩:১৫ রাত (উচ্চতা ০.৪৮ মিটার)", color = colors.textSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("কক্সবাজার উপকূল:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = colors.textPrimary)
                    Text("• জোয়ার: ০৫:০৫ সকাল ও ১৭:৪০ সন্ধ্যা", color = colors.textSecondary)
                    Text("• ভাটা: ১১:৩০ দুপুর ও ২৩:৫৫ রাত", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showTideDialog = false }) {
                    Text("বন্ধ করুন", color = greenColor)
                }
            }
        )
    }

    // 3. গ্রহণ বিবরণ ডায়ালগ
    if (showEclipseDialog) {
        AlertDialog(
            onDismissRequest = { showEclipseDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text("গ্রহণ বিবরণ ২০২৬", fontWeight = FontWeight.Bold, color = greenColor)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("১. বলয়গ্রাস সূর্যগ্রহণ:", fontWeight = FontWeight.Bold, color = Color(0xFFFF7043))
                    Text("১৭ ফেব্রুয়ারি ২০২৬ — এন্টার্কটিকা ও ভারত মহাসাগরের কিছু অঞ্চলে দৃশ্যমান।", color = colors.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("২. পূর্ণগ্রাস চন্দ্রগ্রহণ:", fontWeight = FontWeight.Bold, color = Color(0xFF42A5F5))
                    Text("৩ মার্চ ২০২৬ — বাংলাদেশ ও এশিয়া মহাদেশ থেকে পূর্ণ দৃশ্যমান। গ্রহণ শুরু সন্ধ্যা ০৫:২৫, সমাপ্তি রাত ০৯:০২।", color = colors.textSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("৩. পূর্ণগ্রাস সূর্যগ্রহণ:", fontWeight = FontWeight.Bold, color = Color(0xFFFF7043))
                    Text("১২ আগস্ট ২০২৬ — ইউরোপ ও আটলান্টিক অঞ্চলে দৃশ্যমান।", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showEclipseDialog = false }) {
                    Text("বন্ধ করুন", color = greenColor)
                }
            }
        )
    }

    // 4. ইফতারের সময়সূচি ডায়ালগ
    if (showIftarDialog) {
        AlertDialog(
            onDismissRequest = { showIftarDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text("সেহরি ও ইফতারের সময়সূচি", fontWeight = FontWeight.Bold, color = greenColor)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("পবিত্র মাহে রমজান ১৪৪৭/২০২৬ (ঢাকা ও পার্শ্ববর্তী এলাকা):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.textPrimary)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (colors.isDark) Color(0xFF1B3D22) else Color(0xFFE8F5E9)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("আজকের সময়সূচি:", fontWeight = FontWeight.Bold, color = greenColor)
                            Text("• সেহরির শেষ সময়: ভোর ০৪:১৮", color = colors.textPrimary)
                            Text("• ফজরের আজান: ভোর ০৪:২৪", color = colors.textPrimary)
                            Text("• ইফতারের সময়: সন্ধ্যা ০৬:২১", color = colors.textPrimary)
                        }
                    }
                    Text("* অন্যান্য জেলার জন্য ঢাকার সময় থেকে ১ থেকে ৯ মিনিট যোগ বা বিয়োগ হবে।", fontSize = 12.sp, color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showIftarDialog = false }) {
                    Text("বন্ধ করুন", color = greenColor)
                }
            }
        )
    }

    // 5. তারিখ পার্থক্য ডায়ালগ
    if (showDateDiffDialog) {
        var startDay by remember { mutableStateOf("01") }
        var startMonth by remember { mutableStateOf("01") }
        var startYear by remember { mutableStateOf("2026") }
        var endDay by remember { mutableStateOf("07") }
        var endMonth by remember { mutableStateOf("09") }
        var endYear by remember { mutableStateOf("2026") }
        var diffResult by remember { mutableStateOf("") }

        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedBorderColor = greenColor,
            unfocusedBorderColor = colors.border,
            focusedLabelColor = greenColor,
            unfocusedLabelColor = colors.textSecondary
        )

        AlertDialog(
            onDismissRequest = { showDateDiffDialog = false },
            containerColor = colors.cardBg,
            title = { Text("তারিখ পার্থক্য গণনা", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("প্রথম তারিখ (দিন-মাস-বছর):", fontSize = 13.sp, color = colors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = startDay, onValueChange = { startDay = it }, modifier = Modifier.weight(1f), label = { Text("দিন") }, colors = textFieldColors)
                        OutlinedTextField(value = startMonth, onValueChange = { startMonth = it }, modifier = Modifier.weight(1f), label = { Text("মাস") }, colors = textFieldColors)
                        OutlinedTextField(value = startYear, onValueChange = { startYear = it }, modifier = Modifier.weight(1.5f), label = { Text("বছর") }, colors = textFieldColors)
                    }
                    Text("দ্বিতীয় তারিখ (দিন-মাস-বছর):", fontSize = 13.sp, color = colors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = endDay, onValueChange = { endDay = it }, modifier = Modifier.weight(1f), label = { Text("দিন") }, colors = textFieldColors)
                        OutlinedTextField(value = endMonth, onValueChange = { endMonth = it }, modifier = Modifier.weight(1f), label = { Text("মাস") }, colors = textFieldColors)
                        OutlinedTextField(value = endYear, onValueChange = { endYear = it }, modifier = Modifier.weight(1.5f), label = { Text("বছর") }, colors = textFieldColors)
                    }
                    Button(
                        onClick = {
                            try {
                                val d1 = LocalDate.of(startYear.toInt(), startMonth.toInt(), startDay.toInt())
                                val d2 = LocalDate.of(endYear.toInt(), endMonth.toInt(), endDay.toInt())
                                val days = ChronoUnit.DAYS.between(d1, d2)
                                diffResult = "পার্থক্য: ${NumberUtils.toBengaliDigits(kotlin.math.abs(days).toString())} দিন"
                            } catch (e: Exception) {
                                diffResult = "তারিখ সঠিক নয়"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = greenColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("গণনা করুন", color = Color.White)
                    }
                    if (diffResult.isNotEmpty()) {
                        Text(diffResult, fontWeight = FontWeight.Bold, color = greenColor, fontSize = 16.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDateDiffDialog = false }) { Text("বন্ধ করুন", color = greenColor) }
            }
        )
    }

    // 6. দিন গণনা ডায়ালগ
    if (showDayCountDialog) {
        val today = LocalDate.now()
        val endOfYear = LocalDate.of(today.year, 12, 31)
        val daysLeft = ChronoUnit.DAYS.between(today, endOfYear)
        val daysPassed = today.dayOfYear

        AlertDialog(
            onDismissRequest = { showDayCountDialog = false },
            containerColor = colors.cardBg,
            title = { Text("চলতি বছরের দিন গণনা", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• আজকের দিন: বছরের ${NumberUtils.toBengaliDigits(daysPassed.toString())}-তম দিন", color = colors.textPrimary)
                    Text("• বছর শেষ হতে বাকি: ${NumberUtils.toBengaliDigits(daysLeft.toString())} দিন", color = colors.textPrimary)
                    Text("• মোট দিন: ৩৬৫ দিন", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDayCountDialog = false }) { Text("বন্ধ করুন", color = greenColor) }
            }
        )
    }

    // 7. সময় মণ্ডল ডায়ালগ
    if (showWorldClockDialog) {
        AlertDialog(
            onDismissRequest = { showWorldClockDialog = false },
            containerColor = colors.cardBg,
            title = { Text("আন্তর্জাতিক সময় মণ্ডল", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• ঢাকা (বাংলাদেশ): GMT +6:00 (বর্তমান)", color = colors.textPrimary)
                    Text("• মক্কা (সৌদি আরব): GMT +3:00 (-৩ ঘণ্টা)", color = colors.textSecondary)
                    Text("• লন্ডন (যুক্তরাজ্য): GMT +1:00 (-৫ ঘণ্টা)", color = colors.textSecondary)
                    Text("• নিউ ইয়র্ক (যুক্তরাষ্ট্র): GMT -4:00 (-১০ ঘণ্টা)", color = colors.textSecondary)
                    Text("• দুবাই (সংযুক্ত আরব আমিরাত): GMT +4:00 (-২ ঘণ্টা)", color = colors.textSecondary)
                    Text("• টোকিও (জাপান): GMT +9:00 (+৩ ঘণ্টা)", color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showWorldClockDialog = false }) { Text("বন্ধ করুন", color = greenColor) }
            }
        )
    }

    // 8. দিক নির্ণয় ডায়ালগ
    if (showCompassDialog) {
        AlertDialog(
            onDismissRequest = { showCompassDialog = false },
            containerColor = colors.cardBg,
            title = { Text("ক্বিবলা ও দিক নির্ণয়", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = greenColor,
                        modifier = Modifier.size(72.dp)
                    )
                    Text("বাংলাদেশ থেকে ক্বিবলার দিক:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.textPrimary)
                    Text("পশ্চিম-দক্ষিণ-পশ্চিম (প্রায় ২৭৮° কোণ)", color = greenColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("সিরাজগঞ্জ/ঢাকা: ২৭৭.৮° পশ্চিম দিকে মুখ করে সালাত আদায় করুন।", fontSize = 13.sp, textAlign = TextAlign.Center, color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showCompassDialog = false }) { Text("বন্ধ করুন", color = greenColor) }
            }
        )
    }
}

@Composable
private fun MiscRoundButton(
    title: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val greenColor = colors.green

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(76.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(greenColor)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (colors.isDark) colors.textPrimary else greenColor,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
