package com.example.baenhi.presentation.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.data.update.UpdateManager
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.DistrictPicker
import com.example.baenhi.presentation.update.UpdateStatusBadge
import com.example.baenhi.presentation.update.UpdateViewModel
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.widget.CalendarAppWidgetProvider
import com.example.baenhi.widget.MinimalTransparentWidgetProvider

/**
 * Settings — simple grouped layout.
 *
 * One update card first (tap to check, as before), then clean groups:
 * appearance (light red / dark red only), general, widgets & offline, about.
 * Every row is the same shape: small red icon tile, title, subtitle, control.
 */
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
    val dimens = rememberAppDimens()
    val updateVm = updateViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel<UpdateViewModel>()
    val installedVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    } ?: updateVm.installedVersion()
    val isBn = settings.appLanguage != "en"

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearStatusMessage()
        }
    }

    var showCityDialog by remember { mutableStateOf(false) }
    var showLogoDialog by remember { mutableStateOf(false) }

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = colors.onPrimary,
        checkedTrackColor = colors.primary,
        uncheckedThumbColor = colors.textPrimary,
        uncheckedTrackColor = colors.border,
        uncheckedBorderColor = Color.Transparent
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .statusBarsPadding()
    ) {
            var settingsShown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { settingsShown = true }
    val settingsProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (settingsShown) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(450),
        label = "settingsEntrance"
    )
    Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = dimens.contentMaxWidth)
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    alpha = settingsProgress
                    translationY = (1f - settingsProgress) * 36f
                }
                .padding(horizontal = dimens.screenGutter, vertical = 16.dp)
                .testTag("settings_scroll_view")
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: centred logo, app name, version (2026-12-18).
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_title")
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LogoTile(size = 76.dp)
                Text(
                    text = "Baenhi", // app name always English (2026-12-18)
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                    Text(
                        text = if (isBn) "ভার্সন v$installedVersion" else "Version v$installedVersion",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            // --- App update (first card). Auto-update is always on. ---
            val updateState by updateVm.state.collectAsStateWithLifecycle()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_card"),
                shape = AppShape.card,
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(Modifier.clip(AppShape.card)) {
                    com.example.baenhi.presentation.common.ThinGradientLine()
                    Column(
                        modifier = Modifier.padding(dimens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(colors.heroGradientColors)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.SystemUpdateAlt, null,
                                    tint = colors.onHeroPrimary,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "অ্যাপ আপডেট" else "App update",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Baenhi v$installedVersion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                                Text(
                                    text = "v$installedVersion",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                )
                            }
                        }
                        // Status banner: colour + icon per state.
                        val statusBg = when (updateState.phase) {
                            UpdateManager.Phase.Error ->
                                colors.fridayColor.copy(alpha = if (colors.isDark) 0.16f else 0.08f)
                            UpdateManager.Phase.Ready, UpdateManager.Phase.Available,
                            UpdateManager.Phase.Downloading -> colors.accentPale
                            else -> colors.headerBg
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = statusBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                UpdateStatusBadge(updateState)
                                if (updateState.phase == UpdateManager.Phase.Error &&
                                    !updateState.error.isNullOrBlank()
                                ) {
                                    Text(
                                        updateState.error ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                        // Auto-update toggle (actually wired).
                        var autoUpdate by remember {
                            mutableStateOf(updateVm.isAutoUpdateEnabled())
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (isBn) "অটো আপডেট" else "Auto-update",
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    if (isBn) "নতুন সংস্করণ এলে নিজে নিজে ডাউনলোড হবে"
                                    else "Download new versions automatically",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            Switch(
                                checked = autoUpdate,
                                onCheckedChange = {
                                    autoUpdate = it
                                    updateVm.setAutoUpdateEnabled(it)
                                },
                                colors = switchColors
                            )
                        }
                        if (updateState.phase == UpdateManager.Phase.Downloading) {
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { (updateState.progress / 100f).coerceIn(0f, 1f) },
                                color = colors.primary,
                                trackColor = colors.primaryPillBg,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Button(
                            onClick = {
                                if (updateState.phase == UpdateManager.Phase.Ready) {
                                    updateVm.openPrompt()
                                } else {
                                    updateVm.checkNow()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("update_check_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemUpdateAlt,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (updateState.phase) {
                                    UpdateManager.Phase.Ready ->
                                        if (isBn) "আপডেট ইনস্টল করুন" else "Install update"
                                    UpdateManager.Phase.Checking ->
                                        if (isBn) "চেক হচ্ছে…" else "Checking…"
                                    UpdateManager.Phase.Downloading ->
                                        if (isBn) "ডাউনলোড হচ্ছে ${updateState.progress}%"
                                        else "Downloading ${updateState.progress}%"
                                    else -> if (isBn) "এখনই আপডেট চেক করুন" else "Check for updates now"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val lastCheck = updateVm.lastCheckMs()
                        if (lastCheck > 0L) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Schedule, null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = (if (isBn) "শেষ চেক: " else "Last checked: ") +
                                        java.text.SimpleDateFormat("d MMM, h:mm a", java.util.Locale.ENGLISH)
                                            .format(java.util.Date(lastCheck)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // --- Appearance: light/dark toggle + theme colour ---
            SectionLabel(if (isBn) "চেহারা" else "Appearance")
            AppearancePicker(
                themeMode = settings.themeMode,
                themeAccent = settings.themeAccent,
                isBn = isBn,
                onThemeChange = { viewModel.setThemeMode(it) },
                onAccentChange = { accent ->
                    viewModel.setThemeAccent(accent)
                    // Launcher icon becomes the selected colour too.
                    com.example.baenhi.ui.theme.applyLauncherIcon(
                        context, accent, settings.logoVariant
                    )
                }
            )
            Spacer(Modifier.size(10.dp))
            GroupCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoDialog = true }
                        .testTag("setting_logo")
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (settings.logoVariant == "black") Color.Black else Color.White,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.size(48.dp)
                    ) {
                        // In-app logo follows the selected theme colour.
                        Icon(
                            painter = painterResource(R.drawable.ic_app_logo_vector),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isBn) "লোগো" else "Logo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            if (settings.logoVariant == "black")
                                if (isBn) "কালো ব্যাকগ্রাউন্ড" else "Black background"
                            else
                                if (isBn) "সাদা ব্যাকগ্রাউন্ড" else "White background",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = colors.textSecondary)
                }
            }

            // --- General ---
            SectionLabel(if (isBn) "সাধারণ" else "General")
            GroupCard {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = if (isBn) "অ্যাপ ভাষা" else "App language",
                    subtitle = if (isBn) "বাংলা / English" else "English / বাংলা"
                ) {
                    Row(
                        modifier = Modifier
                            .clip(AppShape.pill)
                            .background(colors.headerBg)
                            .padding(3.dp)
                    ) {
                        LanguageChip("বাং", selected = isBn) { viewModel.setAppLanguage("bn") }
                        LanguageChip("EN", selected = !isBn) { viewModel.setAppLanguage("en") }
                    }
                }
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.Place,
                    title = if (isBn) "শহর / জেলা" else "District / City",
                    subtitle = settings.district,
                    testTag = "setting_city",
                    onClick = { showCityDialog = true }
                )
            }

            // --- Widgets & offline ---
            SectionLabel(if (isBn) "উইজেট" else "Widgets")
            GroupCard {
                SwitchRow(
                    icon = Icons.Filled.Timer,
                    title = if (isBn) "উইজেটে লাইভ সেকেন্ড" else "Live seconds on widget",
                    subtitle = if (isBn) "হোম স্ক্রিন উইজেটের ঘড়িতে সেকেন্ড দেখাবে"
                    else "Show seconds on the home-screen widget clock",
                    checked = settings.widgetShowSeconds,
                    onCheckedChange = { viewModel.setWidgetShowSeconds(it) },
                    testTag = "setting_widget_show_seconds",
                    switchColors = switchColors
                )
                // Widget previews: tap a preview to add that widget.
                WidgetPreviewCard(
                    title = if (isBn) "স্বচ্ছ ক্যালেন্ডার উইজেট" else "Transparent calendar widget",
                    subtitle = if (isBn) "৪×২ • ঘড়ি ও পূর্ণাঙ্গ দিনপঞ্জি" else "4×2 • clock & full calendar",
                    testTag = "setting_pin_widget_1",
                    onClick = {
                        CalendarAppWidgetProvider.requestPinWidget(context)
                        Toast.makeText(context, if (isBn) "উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget pin request sent", Toast.LENGTH_SHORT).show()
                    }
                ) { CalendarWidgetPreview(isBn) }
                WidgetPreviewCard(
                    title = if (isBn) "মিনিমাল নামাজ উইজেট" else "Minimal prayer widget",
                    subtitle = if (isBn) "ঘড়ি, ওয়াক্ত ও ইফতারের সময়" else "Clock, waqt & iftar time",
                    testTag = "setting_pin_widget_2",
                    onClick = {
                        MinimalTransparentWidgetProvider.requestPinWidget(context)
                        Toast.makeText(context, if (isBn) "উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget pin request sent", Toast.LENGTH_SHORT).show()
                    }
                ) { MinimalWidgetPreview(isBn) }
                WidgetPreviewCard(
                    title = if (isBn) "পরবর্তী নামাজ উইজেট" else "Next prayer widget",
                    subtitle = if (isBn) "৪×২ • পরবর্তী ওয়াক্ত ও বাকি সময়" else "4×2 • next waqt & countdown",
                    testTag = "setting_pin_widget_3",
                    onClick = {
                        com.example.baenhi.widget.NextPrayerWidgetProvider.requestPinWidget(context)
                        Toast.makeText(context, if (isBn) "উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget pin request sent", Toast.LENGTH_SHORT).show()
                    }
                ) { NextPrayerWidgetPreview(isBn) }
                WidgetPreviewCard(
                    title = if (isBn) "বাংলা তারিখ উইজেট" else "Bangla date widget",
                    subtitle = if (isBn) "২×২ • বাংলা, ইংরেজি ও হিজরি তারিখ" else "2×2 • Bangla, English & Hijri date",
                    testTag = "setting_pin_widget_4",
                    onClick = {
                        com.example.baenhi.widget.BanglaDateWidgetProvider.requestPinWidget(context)
                        Toast.makeText(context, if (isBn) "উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget pin request sent", Toast.LENGTH_SHORT).show()
                    }
                ) { BanglaDateWidgetPreview(isBn) }
                WidgetPreviewCard(
                    title = if (isBn) "সেহরি ও ইফতার উইজেট" else "Sehri & Iftar widget",
                    subtitle = if (isBn) "৪×১ • আজকের সেহরি শেষ ও ইফতার" else "4×1 • today's sehri end & iftar",
                    testTag = "setting_pin_widget_5",
                    onClick = {
                        com.example.baenhi.widget.SehriIftarWidgetProvider.requestPinWidget(context)
                        Toast.makeText(context, if (isBn) "উইজেট রিকোয়েস্ট পাঠানো হয়েছে" else "Widget pin request sent", Toast.LENGTH_SHORT).show()
                    }
                ) { SehriIftarWidgetPreview(isBn) }
            }

            // --- About ---
            SectionLabel(if (isBn) "সম্পর্কে" else "About")
            GroupCard {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = if (isBn) "ডেভেলপারের ওয়েবসাইট" else "Developer website",
                    subtitle = "github.com/masudibnbelat",
                    testTag = "setting_developer_website",
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/masudibnbelat"))
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "https://github.com/masudibnbelat",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = if (isBn) "সংস্করণ" else "App version",
                    subtitle = "Baenhi v${com.example.baenhi.BuildConfig.VERSION_NAME}",
                    testTag = "setting_version",
                    onClick = {
                        Toast.makeText(
                            context,
                            "Baenhi v${com.example.baenhi.BuildConfig.VERSION_NAME}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LogoTile(size = 40.dp)
                Text(
                    text = "Baenhi v${com.example.baenhi.BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }

    if (showCityDialog) {
        DistrictPicker(settings.district, isBn, { showCityDialog = false }, viewModel::setDistrict)
    }

    if (showLogoDialog) {
        AppDialog(
            visible = true,
            onDismissRequest = { showLogoDialog = false },
            title = if (isBn) "লোগো বাছুন" else "Choose logo",
            subtitle = if (isBn) "হোম স্ক্রিনের আইকনও বদলে যাবে" else "The home-screen icon changes too",
            testTag = "logo_picker_dialog"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("white", "black").forEach { variant ->
                    val selected = settings.logoVariant == variant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (variant == "black") Color.Black else Color.White)
                            .clickable {
                                viewModel.setLogoVariant(variant)
                                com.example.baenhi.ui.theme.applyLauncherIcon(
                                    context, settings.themeAccent, variant
                                )
                                showLogoDialog = false
                            }
                            .testTag("logo_option_$variant")
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_app_logo_vector),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(84.dp)
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(
                            if (variant == "black")
                                if (isBn) "কালো" else "Black"
                            else
                                if (isBn) "সাদা" else "White",
                            fontWeight = FontWeight.Bold,
                            color = if (variant == "black") Color.White else Color.Black
                        )
                        Text(
                            if (selected) if (isBn) "✓ চালু আছে" else "✓ Active" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

}

/** App logo tinted with the selected theme colour, on a white/black tile. */
@Composable
private fun LogoTile(size: androidx.compose.ui.unit.Dp) {
    val black = com.example.baenhi.data.datastore.LocalUserSettings.current.logoVariant == "black"
    val colors = rememberAppColors()
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size / 3))
            .background(if (black) Color.Black else Color.White),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_app_logo_vector),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier
                .fillMaxSize()
                .padding(size / 6)
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = rememberAppColors().primary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

/** One clean rounded group holding related settings rows. */
@Composable
private fun GroupCard(content: @Composable () -> Unit) {
    val colors = rememberAppColors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShape.card,
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            content()
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = rememberAppColors().divider,
        modifier = Modifier.padding(start = 68.dp, end = 16.dp)
    )
}

/** The one settings row shape: red icon tile, title, subtitle, trailing control. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    testTag: String = "",
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = rememberAppColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryPillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
        when {
            trailing != null -> trailing()
            onClick != null -> Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    switchColors: SwitchColors
) {
    SettingsRow(icon = icon, title = title, subtitle = subtitle, testTag = testTag) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = switchColors
        )
    }
}

@Composable
private fun LanguageChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = rememberAppColors()
    Box(
        modifier = Modifier
            .clip(AppShape.pill)
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.onPrimary else colors.textSecondary
        )
    }
}

@Composable
private fun PinBadge() {
    val colors = rememberAppColors()
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.primaryPillBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.PushPin,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp)
        )
    }
}


// ---------------------------------------------------------------------
// Widget previews (2026-12-18): each preview looks like the real widget
// on a home-screen wallpaper; tapping it adds that widget.
// ---------------------------------------------------------------------
@androidx.compose.runtime.Composable
private fun WidgetPreviewCard(
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    preview: @androidx.compose.runtime.Composable () -> Unit
) {
    val colors = com.example.baenhi.ui.theme.rememberAppColors()
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // Wallpaper-like backdrop so the transparent widget reads clearly
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF2B1055), Color(0xFF7597DE))
                    )
                )
                .padding(14.dp)
        ) {
            preview()
            // The gradient is only a mock wallpaper in the preview; the
            // real widget is transparent (2026-12-18).
            androidx.compose.material3.Text(
                text = "ওয়ালপেপার (প্রিভিউ)",
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    softWrap = true
                )
                androidx.compose.material3.Text(
                    subtitle,
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    softWrap = true
                )
            }
            PinBadge()
        }
    }
}

@androidx.compose.runtime.Composable
private fun PreviewText(text: String, size: Int, bold: Boolean = false, color: Color = Color.White) {
    androidx.compose.material3.Text(
        text,
        fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        maxLines = 1,
        softWrap = false
    )
}

@androidx.compose.runtime.Composable
private fun CalendarWidgetPreview(isBn: Boolean) {
    val colors = rememberAppColors()
    Column {
        PreviewText(if (isBn) "শুক্রবার, ১৮ ডিসেম্বর ২০২৬" else "Friday, 18 December 2026", 13, color = Color.White.copy(alpha = 0.85f))
        PreviewText(if (isBn) "রাত ১০:০৩" else "10:03 PM", 34, bold = true)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(2.dp).background(colors.primary))
        Spacer(Modifier.height(6.dp))
        PreviewText(if (isBn) "৩ পৌষ ১৪৩৩ বঙ্গাব্দ · ২৭ জমাদিউস সানি ১৪৪৮ হিজরি" else "3 Poush 1433 · 27 Jumada al-Akhirah 1448", 12)
        PreviewText(if (isBn) "নামাজ: এশা | ইফতার ও সেহরি" else "Prayer: Isha | Iftar & Sehri", 12, color = colors.onHeroSecondary)
    }
}

@androidx.compose.runtime.Composable
private fun MinimalWidgetPreview(isBn: Boolean) {
    Column {
        PreviewText(if (isBn) "রাত ১০:০৩" else "10:03 PM", 30, bold = true)
        PreviewText(if (isBn) "চলমান: এশা · ইফতার বিকাল ৫:১৮" else "Now: Isha · Iftar 5:18 PM", 12, color = Color.White.copy(alpha = 0.9f))
    }
}

@androidx.compose.runtime.Composable
private fun NextPrayerWidgetPreview(isBn: Boolean) {
    val colors = rememberAppColors()
    Column {
        PreviewText(if (isBn) "পরবর্তী: ফজর" else "Next: Fajr", 20, bold = true)
        PreviewText(if (isBn) "ভোর ৫:১৯ · বাকি ৭ ঘণ্টা ১৬ মিনিট" else "5:19 AM · in 7h 16m", 13, color = colors.onHeroSecondary)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(2.dp).background(colors.primary))
        Spacer(Modifier.height(6.dp))
        PreviewText(if (isBn) "শুক্রবার • ১৮ ডিসেম্বর ২০২৬" else "Friday • 18 December 2026", 12, color = Color.White.copy(alpha = 0.85f))
    }
}

@androidx.compose.runtime.Composable
private fun BanglaDateWidgetPreview(isBn: Boolean) {
    val colors = rememberAppColors()
    Column {
        PreviewText(if (isBn) "৩" else "3", 40, bold = true)
        PreviewText(if (isBn) "পৌষ ১৪৩৩" else "Poush 1433", 15, bold = true)
        PreviewText(if (isBn) "১৮ ডিসেম্বর ২০২৬" else "18 December 2026", 12, color = Color.White.copy(alpha = 0.85f))
        PreviewText(if (isBn) "২৭ জমাদিউস সানি ১৪৪৮ হিজরি" else "27 Jumada al-Akhirah 1448", 12, color = colors.onHeroSecondary)
    }
}

@androidx.compose.runtime.Composable
private fun SehriIftarWidgetPreview(isBn: Boolean) {
    Column {
        PreviewText(if (isBn) "আজকের সেহরি ও ইফতার" else "Today's Sehri & Iftar", 13, bold = true)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                PreviewText(if (isBn) "সেহরি শেষ" else "Sehri ends", 12, color = Color.White.copy(alpha = 0.85f))
                PreviewText(if (isBn) "ভোর ৫:১২" else "5:12 AM", 18, bold = true)
            }
            Column(Modifier.weight(1f)) {
                PreviewText(if (isBn) "ইফতার" else "Iftar", 12, color = Color.White.copy(alpha = 0.85f))
                PreviewText(if (isBn) "বিকাল ৫:১৮" else "5:18 PM", 18, bold = true)
            }
        }
    }
}
