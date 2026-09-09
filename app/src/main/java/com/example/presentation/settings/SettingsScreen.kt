package com.example.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.rememberAppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    initialSection: String? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val context = LocalContext.current
    val colors = rememberAppColors()

    // Display toast when backup status changes
    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearStatusMessage()
        }
    }

    // Dialog states
    var showThemeDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showWeekStartDialog by remember { mutableStateOf(false) }
    var showDateSizeDialog by remember { mutableStateOf(false) }
    var showDateColorDialog by remember { mutableStateOf(false) }
    var showDateStyleDialog by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    // Selected values
    var selectedCity by remember { mutableStateOf("সিরাজগঞ্জ (রাজশাহী)") }
    var soundEnabled by remember { mutableStateOf(true) }
    var tithiEnabled by remember { mutableStateOf(true) }
    var englishFontEnabled by remember { mutableStateOf(true) }
    var weekStartDay by remember { mutableStateOf("শনিবার") }
    var reformedCalendarEnabled by remember { mutableStateOf(true) }
    var dateSize by remember { mutableStateOf("বড়") }
    var dateColor by remember { mutableStateOf("নীল") }
    var hijriDateEnabled by remember { mutableStateOf(true) }
    var dateStyle by remember { mutableStateOf("০ ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯") }

    val greenColor = colors.green
    val dividerColor = colors.divider
    val screenBg = colors.screenBg

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = greenColor,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = if (colors.isDark) Color(0xFF424242) else Color(0xFFB0BEC5),
        uncheckedBorderColor = Color.Transparent
    )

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
                .testTag("settings_scroll_view")
        ) {
            // Screen Header: বৈশিষ্ট্যাবলী
            Text(
                text = "বৈশিষ্ট্যাবলী",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("settings_title")
            )

            // 1. সাধারণ
            Text(
                text = "সাধারণ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithAction(
                title = "থিম পরিবর্তন",
                testTag = "setting_theme",
                onClick = { showThemeDialog = true },
                action = {
                    IconButton(onClick = { showThemeDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "থিম পরিবর্তন",
                            tint = greenColor
                        )
                    }
                }
            )

            SettingsRowWithSubtitle(
                title = "শহর নির্বাচন করুন",
                subtitle = selectedCity,
                testTag = "setting_city",
                onClick = { showCityDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 2. নোটিফিকেশন
            Text(
                text = "নোটিফিকেশন",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSwitch(
                title = "শব্দ",
                checked = soundEnabled,
                onCheckedChange = { soundEnabled = it },
                testTag = "setting_sound",
                switchColors = switchColors
            )

            SettingsRowWithSwitch(
                title = "তিথি",
                checked = tithiEnabled,
                onCheckedChange = { tithiEnabled = it },
                testTag = "setting_tithi",
                switchColors = switchColors
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 3. ইংরেজি ক্যালেন্ডার
            Text(
                text = "ইংরেজি ক্যালেন্ডার",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSwitch(
                title = "ইংরেজি হরফ",
                checked = englishFontEnabled,
                onCheckedChange = {
                    englishFontEnabled = it
                    viewModel.setBengaliNumerals(!it)
                },
                testTag = "setting_english_font",
                switchColors = switchColors
            )

            SettingsRowWithSubtitle(
                title = "সপ্তাহ শুরু",
                subtitle = weekStartDay,
                testTag = "setting_week_start",
                onClick = { showWeekStartDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 4. ক্যালেন্ডার
            Text(
                text = "ক্যালেন্ডার",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSwitch(
                title = "১৪২৬ সংশোধিত বর্ষপঞ্জি",
                checked = reformedCalendarEnabled,
                onCheckedChange = { reformedCalendarEnabled = it },
                testTag = "setting_reformed_calendar",
                switchColors = switchColors
            )

            SettingsRowWithSubtitle(
                title = "তারিখ আকার",
                subtitle = dateSize,
                testTag = "setting_date_size",
                onClick = { showDateSizeDialog = true }
            )

            SettingsRowWithSubtitle(
                title = "তারিখ রঙ",
                subtitle = dateColor,
                testTag = "setting_date_color",
                onClick = { showDateColorDialog = true }
            )

            SettingsRowWithSwitch(
                title = "হিজরী তারিখ",
                checked = hijriDateEnabled,
                onCheckedChange = { hijriDateEnabled = it },
                testTag = "setting_hijri_date",
                switchColors = switchColors
            )

            SettingsRowWithSubtitle(
                title = "তারিখ শৈলী",
                subtitle = dateStyle,
                testTag = "setting_date_style",
                onClick = { showDateStyleDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 5. অন্যান্য
            Text(
                text = "অন্যান্য",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSubtitle(
                title = "সাবস্ক্রিপশন এর তথ্য",
                subtitle = "বিজ্ঞাপনমুক্ত প্রিমিয়াম সক্রিয়",
                testTag = "setting_subscription",
                onClick = { showSubscriptionDialog = true }
            )

            SettingsRowWithSubtitle(
                title = "সংস্করণ",
                subtitle = "2.6.05e (Feijoa)",
                testTag = "setting_version",
                onClick = {
                    Toast.makeText(context, "বাংলা ক্যালেন্ডার v2.6.05e (Feijoa) - সর্বশেষ সংস্করণ", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // --- Dialogs ---

    // Theme Dialog
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = colors.cardBg,
            title = { Text("থিম কালার নির্বাচন করুন", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column {
                    listOf(
                        "light" to "প্রাকৃতিক সবুজ (Classic Green)",
                        "dark" to "মিডনাইট ডার্ক (Midnight Dark)",
                        "blue" to "রয়েল ব্লু (Royal Blue)",
                        "teal" to "এমারেল্ড টিল (Forest Teal)",
                        "purple" to "রয়েল পার্পল (Royal Purple)",
                        "amoled" to "পিওর ব্ল্যাক (AMOLED Black)",
                        "system" to "সিস্টেম ডিফল্ট (System Default)"
                    ).forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setThemeMode(key)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.themeMode == key,
                                onClick = {
                                    viewModel.setThemeMode(key)
                                    showThemeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 15.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // City Selector Dialog
    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = colors.cardBg,
            title = { Text("শহর নির্বাচন করুন", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                val cities = listOf(
                    "সিরাজগঞ্জ (রাজশাহী)",
                    "ঢাকা (ঢাকা বিভাগ)",
                    "চট্টগ্রাম (চট্টগ্রাম বিভাগ)",
                    "রাজশাহী (রাজশাহী বিভাগ)",
                    "সিলেট (সিলেট বিভাগ)",
                    "খুলনা (খুলনা বিভাগ)",
                    "বরিশাল (বরিশাল বিভাগ)",
                    "রংপুর (রংপুর বিভাগ)",
                    "ময়মনসিংহ (ময়মনসিংহ বিভাগ)",
                    "বগুড়া (রাজশাহী বিভাগ)",
                    "কুমিল্লা (চট্টগ্রাম বিভাগ)"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    cities.forEach { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCity = city
                                    showCityDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedCity == city,
                                onClick = {
                                    selectedCity = city
                                    showCityDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(city, fontSize = 15.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // Week Start Dialog
    if (showWeekStartDialog) {
        AlertDialog(
            onDismissRequest = { showWeekStartDialog = false },
            containerColor = colors.cardBg,
            title = { Text("সপ্তাহ শুরুর দিন", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column {
                    listOf("শনিবার", "রবিবার", "সোমবার").forEach { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    weekStartDay = day
                                    val key = when (day) {
                                        "রবিবার" -> "sunday"
                                        "সোমবার" -> "monday"
                                        else -> "saturday"
                                    }
                                    viewModel.setFirstDayOfWeek(key)
                                    showWeekStartDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = weekStartDay == day,
                                onClick = {
                                    weekStartDay = day
                                    showWeekStartDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(day, fontSize = 16.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWeekStartDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // Date Size Dialog
    if (showDateSizeDialog) {
        AlertDialog(
            onDismissRequest = { showDateSizeDialog = false },
            containerColor = colors.cardBg,
            title = { Text("তারিখের আকার", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column {
                    listOf("ছোট", "মাঝারি", "বড়").forEach { size ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dateSize = size
                                    showDateSizeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = dateSize == size,
                                onClick = {
                                    dateSize = size
                                    showDateSizeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(size, fontSize = 16.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDateSizeDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // Date Color Dialog
    if (showDateColorDialog) {
        AlertDialog(
            onDismissRequest = { showDateColorDialog = false },
            containerColor = colors.cardBg,
            title = { Text("তারিখের রঙ", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column {
                    listOf("নীল", "সবুজ", "লাল", "কালো").forEach { color ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dateColor = color
                                    showDateColorDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = dateColor == color,
                                onClick = {
                                    dateColor = color
                                    showDateColorDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(color, fontSize = 16.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDateColorDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // Date Style Dialog
    if (showDateStyleDialog) {
        AlertDialog(
            onDismissRequest = { showDateStyleDialog = false },
            containerColor = colors.cardBg,
            title = { Text("তারিখের শৈলী", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column {
                    listOf("০ ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯", "0 1 2 3 4 5 6 7 8 9").forEach { style ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dateStyle = style
                                    showDateStyleDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = dateStyle == style,
                                onClick = {
                                    dateStyle = style
                                    showDateStyleDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(style, fontSize = 16.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDateStyleDialog = false }) { Text("বাতিল", color = greenColor) }
            }
        )
    }

    // Subscription Dialog
    if (showSubscriptionDialog) {
        AlertDialog(
            onDismissRequest = { showSubscriptionDialog = false },
            containerColor = colors.cardBg,
            title = { Text("সাবস্ক্রিপশন এর তথ্য", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("বর্তমান স্ট্যাটাস: প্রিমিয়াম লাইফটাইম", fontWeight = FontWeight.Bold, color = greenColor)
                    Text("• বিজ্ঞাপন সম্পূর্ণ বন্ধ", color = colors.textPrimary)
                    Text("• সকল উইজেট ও টুলস আনলকড", color = colors.textPrimary)
                    Text("• অফলাইন সিঙ্ক ও ব্যাকআপ সক্রিয়", color = colors.textPrimary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubscriptionDialog = false }) { Text("ঠিক আছে", color = greenColor) }
            }
        )
    }
}

@Composable
private fun SettingsRowWithSubtitle(
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 13.5.sp,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun SettingsRowWithSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    switchColors: SwitchColors,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = colors.textPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = switchColors
        )
    }
}

@Composable
private fun SettingsRowWithAction(
    title: String,
    testTag: String,
    onClick: () -> Unit,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = colors.textPrimary
        )
        action()
    }
}
