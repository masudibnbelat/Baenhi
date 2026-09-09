package com.example.presentation.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.rememberAppColors
import com.example.widget.CalendarAppWidgetProvider
import com.example.widget.MinimalTransparentWidgetProvider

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

    val isBn = settings.appLanguage != "en"

    // Display toast when backup status changes
    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearStatusMessage()
        }
    }

    // Dialog states
    var showCityDialog by remember { mutableStateOf(false) }
    var showWeekStartDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    // Selected city & week start
    var selectedCity by remember { mutableStateOf(settings.district) }
    var weekStartDay by remember { mutableStateOf(if (settings.firstDayOfWeek == "sunday") "রবিবার" else "শনিবার") }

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

    // Palette definition for icon-only theme selector:
    // (themeKey, primaryPreviewColor, secondaryBorderColor)
    val themeColorList = listOf(
        Triple("light", Color(0xFF1B5E20), Color(0xFF81C784)),      // Emerald Green
        Triple("blue", Color(0xFF0D47A1), Color(0xFF64B5F6)),       // Royal Blue
        Triple("teal", Color(0xFF004D40), Color(0xFF4DB6AC)),       // Teal
        Triple("purple", Color(0xFF4A148C), Color(0xFFBA68C8)),     // Purple
        Triple("crimson", Color(0xFF9F1239), Color(0xFFFDA4AF)),    // Crimson
        Triple("amber", Color(0xFFD97706), Color(0xFFFDE68A)),      // Amber
        Triple("pink", Color(0xFFDB2777), Color(0xFFF9A8D4)),       // Pink
        Triple("dark", Color(0xFF1E293B), Color(0xFF64748B)),       // Dark
        Triple("amoled", Color(0xFF000000), Color(0xFF424242))      // AMOLED Black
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
            // Screen Header
            Text(
                text = if (isBn) "সেটিংস" else "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("settings_title")
            )

            // 1. থিম কালার (Theme Palette Icons - No text, click to set immediately)
            Text(
                text = if (isBn) "থিম কালার" else "Theme Palette",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = if (isBn) "পছন্দের কালার আইকনে ক্লিক করে সরাসরি থিম সেট করুন" else "Tap a color icon to instantly apply the theme",
                fontSize = 13.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                themeColorList.forEach { (key, primaryColor, accentColor) ->
                    val isSelected = settings.themeMode == key
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(primaryColor)
                            .border(
                                width = if (isSelected) 3.5.dp else 1.5.dp,
                                color = if (isSelected) greenColor else accentColor,
                                shape = CircleShape
                            )
                            .clickable {
                                viewModel.setThemeMode(key)
                            }
                            .testTag("theme_color_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 2. অ্যাপ ভাষা (App Language - Immediate toggle)
            Text(
                text = if (isBn) "ভাষা ও হরফ" else "Language & Typography",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBn) "অ্যাপ ভাষা (Language)" else "App Language",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isBn) "বর্তমান: বাংলা (বাংলা / English)" else "Current: English (English / বাংলা)",
                        fontSize = 13.5.sp,
                        color = colors.textSecondary
                    )
                }

                // Immediate switch or pill buttons for BN/EN
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (colors.isDark) Color(0xFF262626) else Color(0xFFE2E8F0))
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isBn) greenColor else Color.Transparent)
                            .clickable { viewModel.setAppLanguage("bn") }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "বাং",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (isBn) Color.White else colors.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (!isBn) greenColor else Color.Transparent)
                            .clickable { viewModel.setAppLanguage("en") }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (!isBn) Color.White else colors.textSecondary
                        )
                    }
                }
            }

            // Global Font Selection
            val currentFontLabel = when (settings.appFont) {
                "serif" -> if (isBn) "সেরিফ (Serif)" else "Serif"
                "sans" -> if (isBn) "স্যান্স-সেরিফ (Sans-Serif)" else "Sans-Serif"
                "monospace" -> if (isBn) "মনোস্পেস (Monospace)" else "Monospace"
                "cursive" -> if (isBn) "কার্সিভ (Cursive)" else "Cursive"
                else -> if (isBn) "সিস্টেম ডিফল্ট (Default)" else "System Default"
            }

            SettingsRowWithSubtitle(
                title = if (isBn) "ফন্ট নির্বাচন (Font Style)" else "App Font Style",
                subtitle = currentFontLabel,
                testTag = "setting_font_style",
                onClick = { showFontDialog = true }
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "শহর নির্বাচন করুন" else "Select District / City",
                subtitle = selectedCity,
                testTag = "setting_city",
                onClick = { showCityDialog = true }
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "সপ্তাহ শুরু" else "First Day of Week",
                subtitle = weekStartDay,
                testTag = "setting_week_start",
                onClick = { showWeekStartDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 3. হোম স্ক্রিন উইজেট (Home Screen Widgets & Live seconds toggle)
            Text(
                text = if (isBn) "হোম স্ক্রিন উইজেট" else "Home Screen Widgets",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSwitch(
                title = if (isBn) "উইজেটে সেকেন্ড লাইভ প্রদর্শন" else "Show Live Seconds on Widget",
                checked = settings.widgetShowSeconds,
                onCheckedChange = { isChecked ->
                    viewModel.setWidgetShowSeconds(isChecked)
                    // Immediately trigger updates across all active widgets
                    CalendarAppWidgetProvider.updateAllWidgets(context)
                    MinimalTransparentWidgetProvider.updateAllWidgets(context)
                },
                testTag = "setting_widget_show_seconds",
                switchColors = switchColors
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "১ম উইজেট: স্বচ্ছ ঘড়ি ও বিস্তারিত দিনপঞ্জি" else "Widget 1: Transparent Clock & Unified Calendar",
                subtitle = if (isBn) "হোম স্ক্রিনে স্বচ্ছ দিনপঞ্জি ও ঘড়ি পিন করুন" else "Pin transparent clock & Bengali calendar to home screen",
                testTag = "setting_pin_widget_1",
                onClick = {
                    CalendarAppWidgetProvider.requestPinWidget(context)
                    Toast.makeText(
                        context,
                        if (isBn) "১ম উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget 1 pinned request sent",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "২য় উইজেট: মিনিমাল স্বচ্ছ ঘড়ি ও নামাজের সময়" else "Widget 2: Minimal Transparent Clock & Prayer Times",
                subtitle = if (isBn) "হোম স্ক্রিনে সরাসরি নামাজের ওয়াক্তসহ ঘড়ি পিন করুন" else "Pin minimal transparent clock & live prayer time widget",
                testTag = "setting_pin_widget_2",
                onClick = {
                    MinimalTransparentWidgetProvider.requestPinWidget(context)
                    Toast.makeText(
                        context,
                        if (isBn) "২য় উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget 2 pinned request sent",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 4. যোগাযোগ ও তথ্য (Simplified Developer Contact & Info)
            Text(
                text = if (isBn) "যোগাযোগ ও তথ্য" else "Contact & Information",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Contact us: masudibnbelat@gmail.com
            SettingsRowWithSubtitle(
                title = if (isBn) "Contact us: masudibnbelat@gmail.com" else "Contact us: masudibnbelat@gmail.com",
                subtitle = if (isBn) "ফিডব্যাক বা যোগাযোগ করতে ট্যাপ করুন" else "Tap to send feedback or inquiries",
                testTag = "setting_developer_email",
                onClick = {
                    val email = "masudibnbelat@gmail.com"
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$email")
                        putExtra(Intent.EXTRA_SUBJECT, "Bangla Calendar App Feedback (v9.0)")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Contact Email", email))
                        Toast.makeText(context, if (isBn) "ইমেইল কপি করা হয়েছে: $email" else "Copied: $email", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "সংস্করণ" else "App Version",
                subtitle = "v9.0",
                testTag = "setting_version",
                onClick = {
                    Toast.makeText(context, if (isBn) "বাংলা ক্যালেন্ডার v9.0" else "Bangla Calendar v9.0", Toast.LENGTH_SHORT).show()
                }
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "সাবস্ক্রিপশন স্ট্যাটাস" else "Subscription Status",
                subtitle = if (isBn) "বিজ্ঞাপনমুক্ত প্রিমিয়াম সক্রিয়" else "Ad-free Premium Active",
                testTag = "setting_subscription",
                onClick = { showSubscriptionDialog = true }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // --- Dialogs ---

    // Font Selection Dialog
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text(
                    text = if (isBn) "অ্যাপের ফন্ট নির্বাচন করুন" else "Choose App Font",
                    fontWeight = FontWeight.Bold,
                    color = greenColor
                )
            },
            text = {
                val fontList = listOf(
                    "default" to (if (isBn) "ডিফল্ট (System Default)" else "System Default"),
                    "serif" to (if (isBn) "সেরিফ ক্লাসিক (Serif Classic)" else "Serif Classic"),
                    "sans" to (if (isBn) "স্যান্স-সেরিফ ক্লিন (Sans-Serif Clean)" else "Sans-Serif Clean"),
                    "monospace" to (if (isBn) "মনোস্পেস (Monospace Code)" else "Monospace"),
                    "cursive" to (if (isBn) "কার্সিভ শৈল্পিক (Cursive Stylish)" else "Cursive")
                )
                Column {
                    fontList.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setAppFont(key)
                                    showFontDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.appFont == key,
                                onClick = {
                                    viewModel.setAppFont(key)
                                    showFontDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 15.5.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = greenColor)
                }
            }
        )
    }

    // City Selector Dialog
    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text(
                    text = if (isBn) "শহর নির্বাচন করুন" else "Select District",
                    fontWeight = FontWeight.Bold,
                    color = greenColor
                )
            },
            text = {
                val cities = listOf(
                    "সিরাজগঞ্জ",
                    "ঢাকা",
                    "চট্টগ্রাম",
                    "রাজশাহী",
                    "সিলেট",
                    "খুলনা",
                    "বরিশাল",
                    "রংপুর",
                    "ময়মনসিংহ",
                    "বগুড়া",
                    "কুমিল্লা",
                    "পাবনা",
                    "নাটোর",
                    "গাজীপুর"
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
                                    viewModel.setThemeMode(settings.themeMode) // trigger save or district if available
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
                TextButton(onClick = { showCityDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = greenColor)
                }
            }
        )
    }

    // Week Start Dialog
    if (showWeekStartDialog) {
        AlertDialog(
            onDismissRequest = { showWeekStartDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text(
                    text = if (isBn) "সপ্তাহ শুরুর দিন" else "First Day of Week",
                    fontWeight = FontWeight.Bold,
                    color = greenColor
                )
            },
            text = {
                Column {
                    listOf("শনিবার" to "saturday", "রবিবার" to "sunday", "সোমবার" to "monday").forEach { (label, key) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    weekStartDay = label
                                    viewModel.setFirstDayOfWeek(key)
                                    showWeekStartDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = weekStartDay == label,
                                onClick = {
                                    weekStartDay = label
                                    viewModel.setFirstDayOfWeek(key)
                                    showWeekStartDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenColor,
                                    unselectedColor = colors.textSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 16.sp, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWeekStartDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = greenColor)
                }
            }
        )
    }

    // Subscription Dialog
    if (showSubscriptionDialog) {
        AlertDialog(
            onDismissRequest = { showSubscriptionDialog = false },
            containerColor = colors.cardBg,
            title = {
                Text(
                    text = if (isBn) "সাবস্ক্রিপশন এর তথ্য" else "Subscription Details",
                    fontWeight = FontWeight.Bold,
                    color = greenColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBn) "বর্তমান স্ট্যাটাস: প্রিমিয়াম লাইফটাইম" else "Status: Premium Lifetime",
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Text(
                        text = if (isBn) "• বিজ্ঞাপন সম্পূর্ণ বন্ধ" else "• 100% Ad-Free experience",
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (isBn) "• উভয় স্বচ্ছ উইজেট ও নামাজ ফিচার সক্রিয়" else "• Both transparent widgets & prayer times unlocked",
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (isBn) "• অফলাইন ক্যালেন্ডার ও ক্যালকুলেটর এক্সেস" else "• Complete offline utilities enabled",
                        color = colors.textPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubscriptionDialog = false }) {
                    Text(if (isBn) "ঠিক আছে" else "OK", color = greenColor)
                }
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
