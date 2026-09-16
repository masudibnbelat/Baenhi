package com.example.presentation.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    // Selected city
    var selectedCity by remember { mutableStateOf(settings.district) }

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

            // 1. থিম নির্বাচন (Only 2 Themes: Light Blue and Dark Blue)
            Text(
                text = if (isBn) "থিম নির্বাচন" else "Theme Selection",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = if (isBn) "অ্যাপের থিম নির্বাচন করুন (হালকা নীল বা গাঢ় নীল)" else "Select app theme (Light Blue or Deep Dark Blue)",
                fontSize = 13.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Light Blue Option
                val isLightSelected = settings.themeMode != "dark"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.setThemeMode("light") }
                        .testTag("theme_option_light"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isLightSelected) colors.greenPillBg else colors.cardBg,
                    border = BorderStroke(
                        width = if (isLightSelected) 2.dp else 1.dp,
                        color = if (isLightSelected) greenColor else colors.divider
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF059669))
                                .border(2.dp, Color(0xFFD1FAE5), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLightSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isBn) "হালকা মোড" else "Light Mode",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBn) "মার্জিত ও পরিষ্কার" else "Clean & Bright",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Deep Midnight Dark Mode Option
                val isDarkSelected = settings.themeMode == "dark"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.setThemeMode("dark") }
                        .testTag("theme_option_dark"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDarkSelected) colors.greenPillBg else colors.cardBg,
                    border = BorderStroke(
                        width = if (isDarkSelected) 2.dp else 1.dp,
                        color = if (isDarkSelected) greenColor else colors.divider
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0B111A))
                                .border(2.dp, Color(0xFF34D399), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDarkSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isBn) "ডার্ক মোড" else "Dark Mode",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBn) "রাতের শান্ত রূপ" else "Midnight Mint",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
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

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 3. নামাজের অবস্থান ও জেলা (Location / District)
            Text(
                text = if (isBn) "অবস্থান ও নামাজের সময়" else "Location & Prayer Times",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            SettingsRowWithSubtitle(
                title = if (isBn) "শহর / জেলা নির্বাচন করুন" else "Select District / City",
                subtitle = selectedCity,
                testTag = "setting_city",
                onClick = { showCityDialog = true }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 4. হোম স্ক্রিন উইজেট (Home Screen Widgets & Live seconds toggle)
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

            Spacer(modifier = Modifier.height(6.dp))

            // Visual Widget 1 Preview Card
            WidgetVisualPreviewCard(
                title = if (isBn) "১ম উইজেট: স্বচ্ছ ঘড়ি ও পূর্ণাঙ্গ দিনপঞ্জি" else "Widget 1: Transparent Clock & Calendar",
                subtitle = if (isBn) "হোম স্ক্রিনে সরাসরি ৪x২ আকারের স্বচ্ছ দিনপঞ্জি উইজেট" else "4x2 transparent live clock & full calendar widget",
                buttonText = if (isBn) "হোম স্ক্রিনে পিন করুন" else "Pin to Home Screen",
                testTag = "setting_pin_widget_1",
                onPinClick = {
                    CalendarAppWidgetProvider.requestPinWidget(context)
                    Toast.makeText(
                        context,
                        if (isBn) "১ম উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget 1 pinned request sent",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                // Realistic Widget 1 Mockup
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1E3A2F), Color(0xFF0F2027), Color(0xFF203A43))
                            )
                        )
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isBn) "১০:৪৫" else "10:45",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) "২৬" else "26",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4ADE80)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) "সকাল" else "AM",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = if (isBn) "📍 ঢাকা" else "📍 Dhaka",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF99F6E4)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isBn) "২৩ ভাদ্র ১৪৩৩, শরৎকাল" else "23 Bhadra 1433, Autumn",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isBn) "০৭ সেপ্টেম্বর ২০২৬, সোমবার | ২৫ রবিউল আউয়াল" else "07 Sep 2026, Monday | 25 Rabiul Awwal",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBn) "🌅 ০৫:৪৫" else "🌅 05:45",
                                fontSize = 10.5.sp,
                                color = Color(0xFFFED7AA)
                            )
                            Text(
                                text = if (isBn) "🌇 ০৬:১০" else "🌇 06:10",
                                fontSize = 10.5.sp,
                                color = Color(0xFFFED7AA)
                            )
                            Text(
                                text = if (isBn) "⏱️ ১২ঘ ২৫মি" else "⏱️ 12h 25m",
                                fontSize = 10.5.sp,
                                color = Color(0xFFFED7AA)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Visual Widget 2 Preview Card
            WidgetVisualPreviewCard(
                title = if (isBn) "২য় উইজেট: মিনিমাল স্বচ্ছ ঘড়ি ও নামাজের সময়" else "Widget 2: Minimal Transparent Clock & Prayer",
                subtitle = if (isBn) "হোম স্ক্রিনে সরাসরি নামাজের ওয়াক্তসহ মিনিমাল উইজেট" else "Minimal transparent clock with live waqt & iftar widget",
                buttonText = if (isBn) "হোম স্ক্রিনে পিন করুন" else "Pin to Home Screen",
                testTag = "setting_pin_widget_2",
                onPinClick = {
                    MinimalTransparentWidgetProvider.requestPinWidget(context)
                    Toast.makeText(
                        context,
                        if (isBn) "২য় উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget 2 pinned request sent",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                // Realistic Widget 2 Mockup
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF172554))
                            )
                        )
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBn) "১০:৪৫" else "10:45",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF16A34A).copy(alpha = 0.4f),
                                border = BorderStroke(0.8.dp, Color(0xFF4ADE80))
                            ) {
                                Text(
                                    text = if (isBn) "🕌 যোহর ওয়াক্ত" else "🕌 Dhuhr Waqt",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF86EFAC),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isBn) "পরবর্তী: আসর ০৩:৪৫" else "Next: Asr 03:45",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = if (isBn) "ইফতার: ০৬:১৫" else "Iftar: 06:15",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isBn) "সেহরি শেষ: ০৪:২৩ | সূর্যোদয়: ০৫:৪৫" else "Sehri End: 04:23 | Sunrise: 05:45",
                            fontSize = 10.5.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }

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
                        putExtra(Intent.EXTRA_SUBJECT, "Baenhi App Feedback (v9.0)")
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
                    Toast.makeText(context, "Baenhi v9.0", Toast.LENGTH_SHORT).show()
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

@Composable
private fun WidgetVisualPreviewCard(
    title: String,
    subtitle: String,
    buttonText: String,
    testTag: String,
    onPinClick: () -> Unit,
    modifier: Modifier = Modifier,
    previewContent: @Composable () -> Unit
) {
    val colors = rememberAppColors()
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
            }

            // Visual Rendering Mockup
            previewContent()

            // Pin Action Button
            Button(
                onClick = onPinClick,
                colors = ButtonDefaults.buttonColors(containerColor = colors.green),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = buttonText,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buttonText,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
