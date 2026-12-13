package com.example.baenhi.presentation.settings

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
import androidx.compose.material.icons.filled.SystemUpdateAlt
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
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.AppListRow
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.presentation.common.ScreenHeader
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.widget.CalendarAppWidgetProvider
import com.example.baenhi.widget.MinimalTransparentWidgetProvider
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.presentation.update.UpdateStatusBadge
import com.example.baenhi.presentation.update.UpdateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    initialSection: String? = null,
    modifier: Modifier = Modifier,
    updateViewModel: UpdateViewModel? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val context = LocalContext.current
    val colors = rememberAppColors()
    val updateVm = updateViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel<UpdateViewModel>()
    val installedVersion = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() } ?: updateVm.installedVersion()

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
    val selectedCity = settings.district

    val greenColor = colors.green
    val dividerColor = colors.divider
    val screenBg = colors.screenBg

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = greenColor,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = if (colors.isDark) Palette.Slate600 else Palette.Slate400,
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
                .widthIn(max = rememberAppDimens().contentMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = rememberAppDimens().screenGutter, vertical = 16.dp)
                .testTag("settings_scroll_view")
                .align(Alignment.TopCenter)
        ) {
            // Screen Header (shared component)
            ScreenHeader(
                title = if (isBn) "সেটিংস" else "Settings",
                subtitle = if (isBn) "অ্যাপ ব্যক্তিগতকরণ ও পছন্দসমূহ" else "Personalise your experience",
                modifier = Modifier.testTag("settings_title")
            )

            // --- App update card (first card in Settings, tap to check) ---
            val updateState by updateVm.state.collectAsStateWithLifecycle()
            var autoUpdate by remember { mutableStateOf(updateVm.isAutoUpdateEnabled()) }
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("update_card"),
                shape = AppShape.card,
                color = colors.cardBg,
                border = BorderStroke(1.5.dp, colors.green.copy(alpha = 0.45f)),
                shadowElevation = if (colors.isDark) 0.dp else 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                id = com.example.baenhi.R.drawable.ic_app_logo
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(46.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (isBn) "অ্যাপ আপডেট" else "App update",
                                color = colors.textPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isBn) "ইনস্টলড ভার্সন v$installedVersion" else "Installed version v$installedVersion",
                                color = colors.textSecondary, fontSize = 13.sp
                            )
                        }
                        UpdateStatusBadge(updateState)
                    }
                    Button(
                        onClick = {
                            if (updateState.phase == com.example.baenhi.data.update.UpdateManager.Phase.Ready) {
                                updateVm.openPrompt()
                            } else {
                                updateVm.checkNow()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("update_check_button"),
                        shape = AppShape.pill,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdateAlt,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when {
                                updateState.phase == com.example.baenhi.data.update.UpdateManager.Phase.Ready ->
                                    if (isBn) "আপডেট ইনস্টল করুন" else "Install update"
                                updateState.phase == com.example.baenhi.data.update.UpdateManager.Phase.Checking ->
                                    if (isBn) "চেক হচ্ছে…" else "Checking…"
                                updateState.phase == com.example.baenhi.data.update.UpdateManager.Phase.Downloading ->
                                    if (isBn) "ডাউনলোড হচ্ছে ${updateState.progress}%" else "Downloading ${updateState.progress}%"
                                else -> if (isBn) "এখনই আপডেট চেক করুন" else "Check for updates now"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (isBn) "অটো আপডেট ডাউনলোড" else "Auto-download updates",
                                color = colors.textPrimary, fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (isBn) "অ্যাপ খোলা থাকলে প্রতি ১ মিনিটে চেক হবে; নতুন রিলিজ এলে ব্যাকগ্রাউন্ডে ডাউনলোড হয়ে ইনস্টল ডায়ালগ আসবে"
                                else "Checks every minute while the app is open; new releases download in the background, then an install dialog appears",
                                color = colors.textSecondary, fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = autoUpdate,
                            onCheckedChange = { autoUpdate = it; updateVm.setAutoUpdateEnabled(it) },
                            colors = switchColors,
                            modifier = Modifier.testTag("auto_update_switch")
                        )
                    }
                    val lastCheck = updateVm.lastCheckMs()
                    if (lastCheck > 0L) {
                        Text(
                            (if (isBn) "শেষ চেক: " else "Last checked: ") +
                                java.text.SimpleDateFormat("d MMM, h:mm:ss a", java.util.Locale.ENGLISH)
                                    .format(java.util.Date(lastCheck)),
                            color = colors.textSecondary, fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text(if (isBn) "থিম ও রঙ" else "Theme & colour", color = greenColor, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            ThemePicker(
                themeMode = settings.themeMode,
                isBn = isBn,
                onThemeChange = { viewModel.setThemeMode(it) }
            )
            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = dividerColor)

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
                        .background(if (colors.isDark) Palette.Midnight200 else Palette.Slate200)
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
                title = if (isBn) "সম্পূর্ণ অফলাইন মোড" else "Fully offline mode",
                checked = settings.offlineMode,
                onCheckedChange = { viewModel.setOfflineMode(it) },
                testTag = "setting_offline_mode",
                switchColors = switchColors
            )
            Text(
                if (isBn)
                    "চালু থাকলে নামাজের সময়, বাংলা/হিজরি ক্যালেন্ডার, দোয়া, কুরআন, ক্যালকুলেটর, উইজেট — সব ইন্টারনেট ছাড়াই চলে। শুধু অবস্থান ও অ্যাপ আপডেটের জন্য নেটওয়ার্ক লাগে।"
                else
                    "When on, prayer times, calendars, duas, Quran, calculators and widgets work with no internet. Only location lookup and app updates use the network.",
                color = colors.textSecondary, fontSize = 12.sp,
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
            )

            SettingsRowWithSwitch(
                title = if (isBn) "উইজেটে সেকেন্ড লাইভ প্রদর্শন" else "Show Live Seconds on Widget",
                checked = settings.widgetShowSeconds,
                onCheckedChange = { isChecked ->
                    viewModel.setWidgetShowSeconds(isChecked)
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
                                colors = listOf(Palette.Midnight300, Palette.Midnight0, Palette.Midnight300)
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
                                    color = Palette.Emerald300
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
                                color = Palette.Emerald300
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
                                color = Palette.CreamMint
                            )
                            Text(
                                text = if (isBn) "🌇 ০৬:১০" else "🌇 06:10",
                                fontSize = 10.5.sp,
                                color = Palette.CreamMint
                            )
                            Text(
                                text = if (isBn) "⏱️ ১২ঘ ২৫মি" else "⏱️ 12h 25m",
                                fontSize = 10.5.sp,
                                color = Palette.CreamMint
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
                                colors = listOf(Palette.Midnight0, Palette.Midnight200, Palette.Midnight300)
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
                                color = Palette.Emerald600.copy(alpha = 0.4f),
                                border = BorderStroke(0.8.dp, Palette.Emerald300)
                            ) {
                                Text(
                                    text = if (isBn) "🕌 যোহর ওয়াক্ত" else "🕌 Dhuhr Waqt",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.Emerald300,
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
                                color = Palette.WarmGold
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
                        putExtra(Intent.EXTRA_SUBJECT, "Baenhi App Feedback (v${com.example.baenhi.BuildConfig.VERSION_NAME})")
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
                subtitle = "v${com.example.baenhi.BuildConfig.VERSION_NAME}",
                testTag = "setting_version",
                onClick = {
                    Toast.makeText(context, "Baenhi v${com.example.baenhi.BuildConfig.VERSION_NAME}", Toast.LENGTH_SHORT).show()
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
        com.example.baenhi.presentation.common.DistrictPicker(selectedCity, isBn, { showCityDialog = false }, viewModel::setDistrict)

    }

    // Subscription modal uses the same shell as every other modal in the app
    AppDialog(
        visible = showSubscriptionDialog,
        onDismissRequest = { showSubscriptionDialog = false },
        title = if (isBn) "সাবস্ক্রিপশন" else "Subscription",
        subtitle = if (isBn) "বর্তমান স্ট্যাটাস: প্রিমিয়াম লাইফটাইম" else "Status: Premium Lifetime",
        badge = if (isBn) "✓ সক্রিয়" else "✓ Active",
        style = AppDialogStyle.Alert,
        footer = {
            DialogActions(
                closeText = if (isBn) "ঠিক আছে" else "OK",
                onClose = { showSubscriptionDialog = false }
            )
        }
    ) {
        listOf(
            if (isBn) "• বিজ্ঞাপন সম্পূর্ণ বন্ধ" else "• 100% Ad-Free experience",
            if (isBn) "• উভয় স্বচ্ছ উইজেট ও নামাজ ফিচার সক্রিয়" else "• Both transparent widgets & prayer times unlocked",
            if (isBn) "• অফলাইন ক্যালেন্ডার ও ক্যালকুলেটর এক্সেস" else "• Complete offline utilities enabled"
        ).forEach { line ->
            Text(line, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
        }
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
    AppListRow(title = title, subtitle = subtitle, testTag = testTag, onClick = onClick, modifier = modifier)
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
            style = MaterialTheme.typography.bodyLarge,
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
