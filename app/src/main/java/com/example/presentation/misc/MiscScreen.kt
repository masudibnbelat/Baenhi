package com.example.presentation.misc

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.datastore.LocalUserSettings
import com.example.domain.calendar.BangladeshHolidays
import com.example.presentation.calendar.FullScreenHolidaysDialog
import com.example.presentation.panjika.PanjikaDetailDialog
import com.example.presentation.scriptures.SacredTextsDialog
import com.example.presentation.scriptures.ScriptureType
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
    onNavigateToScripture: (ScriptureType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    var showHolidaysDialog by remember { mutableStateOf(false) }
    var showPanjikaDialog by remember { mutableStateOf(false) }
    var showSacredTextsDialog by remember { mutableStateOf(false) }
    var selectedScriptureType by remember { mutableStateOf(ScriptureType.QURAN) }
    var showTideDialog by remember { mutableStateOf(false) }
    var showEclipseDialog by remember { mutableStateOf(false) }
    var showIftarDialog by remember { mutableStateOf(false) }
    var showDateDiffDialog by remember { mutableStateOf(false) }
    var showDayCountDialog by remember { mutableStateOf(false) }
    var showWorldClockDialog by remember { mutableStateOf(false) }
    var showCompassDialog by remember { mutableStateOf(false) }
    var showZakatDialog by remember { mutableStateOf(false) }
    var showTasbihDialog by remember { mutableStateOf(false) }
    var showIslamicDuasDialog by remember { mutableStateOf(false) }
    var islamicInitialTab by remember { mutableStateOf(IslamicSectionTab.DUAS) }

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
            // Screen Header: টুলস
            Text(
                text = if (isBn) "টুলস ও ইসলামিক আমল" else "Tools & Islamic Utilities",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier
                    .padding(bottom = 18.dp)
                    .testTag("misc_title")
            )

            // Section 0: ইসলামিক আমল ও টুলস
            Text(
                text = if (isBn) "ইসলামিক টুলস ও আমল" else "Islamic Tools & Utilities",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // 4 Circular Buttons for Islamic Tools
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "ডিজিটাল\nতাসবিহ" else "Digital\nTasbih",
                    icon = Icons.Filled.TouchApp,
                    testTag = "btn_islamic_tasbih",
                    onClick = { showTasbihDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "দোয়া\nভাণ্ডার" else "Dua\nCollection",
                    icon = Icons.Filled.AutoStories,
                    testTag = "btn_islamic_duas",
                    onClick = {
                        islamicInitialTab = IslamicSectionTab.DUAS
                        showIslamicDuasDialog = true
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "আল্লাহর\n৯৯ নাম" else "99 Names\nof Allah",
                    icon = Icons.Filled.Star,
                    testTag = "btn_islamic_asmaul_husna",
                    onClick = {
                        islamicInitialTab = IslamicSectionTab.ASMAUL_HUSNA
                        showIslamicDuasDialog = true
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "সকল নামাজের\nনিয়ত" else "Prayer\nIntentions",
                    icon = Icons.Filled.MenuBook,
                    testTag = "btn_islamic_niyats",
                    onClick = {
                        islamicInitialTab = IslamicSectionTab.NIYATS
                        showIslamicDuasDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Section 1: তথ্য
            Text(
                text = if (isBn) "তথ্য" else "Information",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // 4 Circular Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "সরকারি ছুটি\n২০২৬" else "Public\nHolidays",
                    icon = Icons.Filled.FormatListBulleted,
                    testTag = "btn_info_holidays",
                    onClick = { showHolidaysDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "জোয়ার ভাটা" else "Tide\nTimes",
                    icon = Icons.Filled.Waves,
                    testTag = "btn_info_tide",
                    onClick = { showTideDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "গ্রহণ বিবরণ" else "Eclipse\nDetails",
                    icon = Icons.Filled.BrightnessMedium,
                    testTag = "btn_info_eclipse",
                    onClick = { showEclipseDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "ইফতারের\nসময়সূচি" else "Sehri &\nIftar",
                    icon = Icons.Filled.NightsStay,
                    testTag = "btn_info_iftar",
                    onClick = { showIftarDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Section 2: বিবিধ উপযোগিতা
            Text(
                text = if (isBn) "বিবিধ উপযোগিতা" else "Utility Tools",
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
                    title = if (isBn) "বয়স গণনা" else "Age\nCalculator",
                    icon = Icons.Filled.Person,
                    testTag = "btn_util_age",
                    onClick = onNavigateToAgeCalculator
                )
                MiscRoundButton(
                    title = if (isBn) "তারিখ পার্থক্য" else "Date\nDifference",
                    icon = Icons.Filled.DateRange,
                    testTag = "btn_util_date_diff",
                    onClick = { showDateDiffDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "দিন গণনা" else "Day\nCounter",
                    icon = Icons.Filled.CalendarMonth,
                    testTag = "btn_util_day_count",
                    onClick = { showDayCountDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "সময় মণ্ডল" else "World\nClock",
                    icon = Icons.Filled.Public,
                    testTag = "btn_util_world_clock",
                    onClick = { showWorldClockDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 2 of Utilities
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "দিক নির্ণয়" else "Qibla\nCompass",
                    icon = Icons.Filled.Explore,
                    testTag = "btn_util_compass",
                    onClick = { showCompassDialog = true }
                )
                MiscRoundButton(
                    title = if (isBn) "যাকাত গণনা" else "Zakat\nCalculator",
                    icon = Icons.Filled.Savings,
                    testTag = "btn_util_zakat",
                    onClick = { showZakatDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Section 3: পবিত্র ধর্মগ্রন্থ ও পঞ্জিকা (Sacred Scriptures & Panjika)
            Text(
                text = if (isBn) "পবিত্র ধর্মগ্রন্থ ও পঞ্জিকা" else "Sacred Scriptures & Panjika",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // Row 1: কুরআন, বাইবেল, ইঞ্জিল, তাওরাত
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nকুরআন" else "Holy\nQuran",
                    emoji = "📖",
                    testTag = "btn_scripture_quran",
                    onClick = {
                        onNavigateToScripture(ScriptureType.QURAN)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nবাইবেল" else "Holy\nBible",
                    emoji = "✝️",
                    testTag = "btn_scripture_bible",
                    onClick = {
                        onNavigateToScripture(ScriptureType.BIBLE)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nইঞ্জিল" else "Holy\nInjeel",
                    emoji = "🕊️",
                    testTag = "btn_scripture_injeel",
                    onClick = {
                        onNavigateToScripture(ScriptureType.INJEEL)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nতাওরাত" else "Holy\nTorah",
                    emoji = "✡️",
                    testTag = "btn_scripture_torah",
                    onClick = {
                        onNavigateToScripture(ScriptureType.TORAH)
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 2: যাবুর, বেদ, ত্রিপিটক, মহাভারত
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nযাবুর" else "Holy\nZabur",
                    emoji = "📜",
                    testTag = "btn_scripture_zabur",
                    onClick = {
                        onNavigateToScripture(ScriptureType.ZABUR)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nবেদ" else "Vedas",
                    emoji = "🕉️",
                    testTag = "btn_scripture_bedh",
                    onClick = {
                        onNavigateToScripture(ScriptureType.BEDH)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nত্রিপিটক" else "Tripitaka",
                    emoji = "☸️",
                    testTag = "btn_scripture_tripitaka",
                    onClick = {
                        onNavigateToScripture(ScriptureType.TRIPITAKA)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "মহাভারত\nও গীতা" else "Mahabharata\n& Gita",
                    emoji = "🏹",
                    testTag = "btn_scripture_mahabharata",
                    onClick = {
                        onNavigateToScripture(ScriptureType.MAHABHARATA)
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 3: তালমুদ ও বাংলা পঞ্জিকা
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.Top
            ) {
                MiscRoundButton(
                    title = if (isBn) "পবিত্র\nতালমুদ" else "Holy\nTalmud",
                    emoji = "🕎",
                    testTag = "btn_scripture_talmud",
                    onClick = {
                        onNavigateToScripture(ScriptureType.TALMUD)
                    }
                )
                MiscRoundButton(
                    title = if (isBn) "বাংলা\nপঞ্জিকা" else "Bangla\nPanjika",
                    emoji = "🗓️",
                    testTag = "btn_scripture_panjika",
                    onClick = { showPanjikaDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // --- Dialogs for Features ---

    // 1. সরকারি ও ধর্মীয় ছুটি পূর্ণাঙ্গ ফুল-স্ক্রিন মডেল
    if (showHolidaysDialog) {
        FullScreenHolidaysDialog(
            initialYear = LocalDate.now().year,
            onDismiss = { showHolidaysDialog = false }
        )
    }

    // 1.1 পঞ্জিকা বিস্তারিত ডায়ালগ (কপিসহ)
    if (showPanjikaDialog) {
        PanjikaDetailDialog(
            date = LocalDate.now(),
            districtName = userSettings.district,
            onDismiss = { showPanjikaDialog = false }
        )
    }

    // 1.2 পবিত্র ধর্মগ্রন্থ ডায়ালগ (কুরআন, বাইবেল, তালমুদ, তাওরাত, জবুর, বেদ - কপিসহ)
    if (showSacredTextsDialog) {
        SacredTextsDialog(
            initialType = selectedScriptureType,
            onDismiss = { showSacredTextsDialog = false }
        )
    }

    // 2. জোয়ার ভাটা পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ
    if (showTideDialog) {
        FullScreenTideDialog(
            onDismiss = { showTideDialog = false }
        )
    }

    // 3. গ্রহণ বিবরণ পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ
    if (showEclipseDialog) {
        FullScreenEclipseDialog(
            onDismiss = { showEclipseDialog = false }
        )
    }

    // 4. ইফতারের সময়সূচি পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ
    if (showIftarDialog) {
        FullScreenIftarDialog(
            onDismiss = { showIftarDialog = false }
        )
    }

    // 5. তারিখ পার্থক্য পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ
    if (showDateDiffDialog) {
        FullScreenDateDiffDialog(
            onDismiss = { showDateDiffDialog = false },
            isBn = isBn
        )
    }

    // 6. দিন গণনা ও বার্ষিক অগ্রগতি পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ
    if (showDayCountDialog) {
        FullScreenDayCountDialog(
            onDismiss = { showDayCountDialog = false },
            isBn = isBn
        )
    }

    // 7. সময় মণ্ডল ও লাইভ বিশ্ব ঘড়ি ডায়ালগ (Full-Screen Live World Clock)
    if (showWorldClockDialog) {
        FullScreenWorldClockDialog(
            onDismiss = { showWorldClockDialog = false },
            isBn = isBn
        )
    }

    // 8. দিক নির্ণয় ও ক্বিবলা কম্পাস পূর্ণাঙ্গ ফুল-স্ক্রিন ডায়ালগ (Full Screen Sensor Compass)
    if (showCompassDialog) {
        FullScreenCompassDialog(
            onDismiss = { showCompassDialog = false },
            isBn = isBn
        )
    }

    // 8.1 যাকাত পূর্ণাঙ্গ ক্যালকুলেটর ডায়ালগ
    if (showZakatDialog) {
        FullScreenZakatCalculatorDialog(
            onDismiss = { showZakatDialog = false },
            isBn = isBn
        )
    }

    // 9. ডিজিটাল তাসবিহ ডায়ালগ
    if (showTasbihDialog) {
        DigitalTasbihDialog(
            onDismissRequest = { showTasbihDialog = false }
        )
    }

    // 10. দোয়া ও জিকির ভাণ্ডার ডায়ালগ (আয়াতুল কুরসী, আসমাউল হুসনা, নামাজের নিয়ত)
    if (showIslamicDuasDialog) {
        IslamicDuasDialog(
            initialTab = islamicInitialTab,
            onDismissRequest = { showIslamicDuasDialog = false }
        )
    }
}

@Composable
private fun MiscRoundButton(
    title: String,
    icon: ImageVector? = null,
    emoji: String? = null,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val iconBg = if (isDark) colors.green.copy(alpha = 0.18f) else colors.green.copy(alpha = 0.12f)
    val iconTint = colors.green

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
                .background(iconBg)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            } else if (emoji != null) {
                Text(
                    text = emoji,
                    fontSize = 26.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
