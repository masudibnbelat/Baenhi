package com.example.baenhi.presentation.misc

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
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
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.presentation.calendar.FullScreenHolidaysDialog
import com.example.baenhi.presentation.panjika.PanjikaDetailDialog
import com.example.baenhi.presentation.scriptures.ScriptureType
import com.example.baenhi.presentation.common.AppCard
import com.example.baenhi.presentation.common.EmptyState
import com.example.baenhi.presentation.common.FavoriteToggle
import com.example.baenhi.presentation.common.ScreenHeader
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiscScreen(
    onNavigateToHijriCalendar: () -> Unit,
    onNavigateToAgeCalculator: () -> Unit,
    onNavigateToSettings: (String) -> Unit,
    onNavigateToScripture: (ScriptureType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    var showHolidaysDialog by remember { mutableStateOf(false) }
    var showPanjikaDialog by remember { mutableStateOf(false) }
    var panjikaListKind by remember { mutableStateOf<com.example.baenhi.presentation.panjika.PanjikaListKind?>(null) }
    var showIftarDialog by remember { mutableStateOf(false) }
    var showDateDiffDialog by remember { mutableStateOf(false) }
    var showWorldClockDialog by remember { mutableStateOf(false) }
    var showCompassDialog by remember { mutableStateOf(false) }
    var showZakatDialog by remember { mutableStateOf(false) }
    var showBmiDialog by remember { mutableStateOf(false) }
    var showLoanDialog by remember { mutableStateOf(false) }
    var showTasbihDialog by remember { mutableStateOf(false) }
    var showIslamicDuasDialog by remember { mutableStateOf(false) }
    var islamicInitialTab by remember { mutableStateOf(IslamicSectionTab.DUAS) }

    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("tool_shelf", 0) }
    var pins by remember { mutableStateOf(prefs.getStringSet("pins", emptySet())?.toSet().orEmpty()) }
    var query by rememberSaveable { mutableStateOf("") }
    var favorites by rememberSaveable { mutableStateOf(false) }
    val sections = if (isBn) listOf("ইসলামিক আমল", "তথ্য", "দৈনন্দিন কাজ", "ধর্মগ্রন্থ ও পঞ্জিকা")
        else listOf("Islamic utilities", "Information", "Everyday tools", "Scriptures & Panjika")
    // Trimmed shelf: only tools with complete, real information stay.
    // Removed: tide (sample times), eclipse (2026-only list), day counter
    // (duplicate of date difference) and the summary-only scriptures
    // (Bible/Injeel/Torah/Zabur/Bedh/Tripitaka/Mahabharata/Talmud) — the
    // Quran is the only scripture here with the full text.
    val tools = listOf(
        ShelfTool(0,
            "ডিজিটাল তাসবিহ", "Digital Tasbih",
            icon = Icons.Filled.TouchApp,
            testTag = "btn_islamic_tasbih",
            onClick = { showTasbihDialog = true }
        ),
        ShelfTool(0,
            "দোয়া ভাণ্ডার", "Dua Collection",
            icon = Icons.Filled.AutoStories,
            testTag = "btn_islamic_duas",
            onClick = {
                islamicInitialTab = IslamicSectionTab.DUAS
                showIslamicDuasDialog = true
            }
        ),
        ShelfTool(0,
            "আল্লাহর ৯৯ নাম", "99 Names of Allah",
            icon = Icons.Filled.Star,
            testTag = "btn_islamic_asmaul_husna",
            onClick = {
                islamicInitialTab = IslamicSectionTab.ASMAUL_HUSNA
                showIslamicDuasDialog = true
            }
        ),
        ShelfTool(0,
            "সকল নামাজের নিয়ত", "Prayer Intentions",
            icon = Icons.Filled.MenuBook,
            testTag = "btn_islamic_niyats",
            onClick = {
                islamicInitialTab = IslamicSectionTab.NIYATS
                showIslamicDuasDialog = true
            }
        ),
        ShelfTool(1,
            "সরকারি ছুটি", "Public Holidays",
            icon = Icons.Filled.FormatListBulleted,
            testTag = "btn_info_holidays",
            onClick = { showHolidaysDialog = true }
        ),
        ShelfTool(1,
            "ইফতারের সময়সূচি", "Sehri & Iftar",
            icon = Icons.Filled.NightsStay,
            testTag = "btn_info_iftar",
            onClick = { showIftarDialog = true }
        ),
        ShelfTool(2,
            "বয়স গণনা", "Age Calculator",
            icon = Icons.Filled.Person,
            testTag = "btn_util_age",
            onClick = onNavigateToAgeCalculator
        ),
        ShelfTool(2,
            "তারিখ পার্থক্য", "Date Difference",
            icon = Icons.Filled.DateRange,
            testTag = "btn_util_date_diff",
            onClick = { showDateDiffDialog = true }
        ),
        ShelfTool(2,
            "সময় মণ্ডল", "World Clock",
            icon = Icons.Filled.Public,
            testTag = "btn_util_world_clock",
            onClick = { showWorldClockDialog = true }
        ),
        ShelfTool(2,
            "দিক নির্ণয়", "Qibla Compass",
            icon = Icons.Filled.Explore,
            testTag = "btn_util_compass",
            onClick = { showCompassDialog = true }
        ),
        ShelfTool(2,
            "যাকাত গণনা", "Zakat Calculator",
            icon = Icons.Filled.Savings,
            testTag = "btn_util_zakat",
            onClick = { showZakatDialog = true }
        ),
        ShelfTool(2,
            "বিএমআই (BMI)", "BMI Calculator",
            icon = Icons.Filled.MonitorWeight,
            testTag = "btn_util_bmi",
            onClick = { showBmiDialog = true }
        ),
        ShelfTool(2,
            "ঋণ ও কিস্তি", "Loan & EMI",
            icon = Icons.Filled.AccountBalance,
            testTag = "btn_util_loan",
            onClick = { showLoanDialog = true }
        ),
        ShelfTool(3,
            "পবিত্র কুরআন", "Holy Quran",
            emoji = "📖",
            testTag = "btn_scripture_quran",
            onClick = {
                onNavigateToScripture(ScriptureType.QURAN)
            }
        ),
        ShelfTool(3,
            "পবিত্র বাইবেল", "Holy Bible (online)",
            emoji = "✝️",
            testTag = "btn_scripture_bible",
            onClick = { onNavigateToScripture(ScriptureType.BIBLE) }
        ),
        ShelfTool(3,
            "পবিত্র ইঞ্জিল", "Injeel (online)",
            emoji = "✝️",
            testTag = "btn_scripture_injeel",
            onClick = { onNavigateToScripture(ScriptureType.INJEEL) }
        ),
        ShelfTool(3,
            "পবিত্র তাওরাত", "Torah (online)",
            emoji = "✡️",
            testTag = "btn_scripture_torah",
            onClick = { onNavigateToScripture(ScriptureType.TORAH) }
        ),
        ShelfTool(3,
            "পবিত্র জবুর", "Zabur / Psalms (online)",
            emoji = "🕊️",
            testTag = "btn_scripture_zabur",
            onClick = { onNavigateToScripture(ScriptureType.ZABUR) }
        ),
        ShelfTool(3,
            "বাংলা পঞ্জিকা", "Bangla Panjika",
            emoji = "🗓️",
            testTag = "btn_scripture_panjika",
            onClick = { showPanjikaDialog = true }
        ),
        // Merged into one card (2026-12-19): পূর্ণিমা/অমাবস্যা/একাদশী
        // and গ্রহণ are the same category; subtitle = next upcoming.
        ShelfTool(3,
            "পূর্ণিমা, অমাবস্যা, একাদশী ও গ্রহণ", "Purnima, Amavasya, Ekadashi & Eclipses",
            emoji = "🌕",
            testTag = "btn_panjika_tithi_days",
            subtitleBn = com.example.baenhi.presentation.panjika
                .nextTithiEclipseSummary(LocalDate.now(), true),
            subtitleEn = com.example.baenhi.presentation.panjika
                .nextTithiEclipseSummary(LocalDate.now(), false),
            onClick = { panjikaListKind = com.example.baenhi.presentation.panjika.PanjikaListKind.TITHI_DAYS }
        ),
        ShelfTool(3,
            "কোন দিন কি দিবস", "Puja & Special Days",
            emoji = "🪔",
            testTag = "btn_panjika_puja_dibosh",
            onClick = { panjikaListKind = com.example.baenhi.presentation.panjika.PanjikaListKind.PUJA_DIBOSH }
        ),
    )
    val results = tools.filter { tool ->
        (!favorites || tool.testTag in pins) && tool.matches(query)
    }.groupBy { it.section }
    // Keep scroll position when returning from a tool (2026-12-18):
    // saveable grid state + only scroll to top when search/filter
    // actually changes, not on first composition after back.
    val grid = androidx.compose.runtime.saveable.rememberSaveable(
        saver = androidx.compose.foundation.lazy.grid.LazyGridState.Saver
    ) { androidx.compose.foundation.lazy.grid.LazyGridState() }
    var lastQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var lastFavorites by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(query, favorites) {
        if (lastQuery != null && (lastQuery != query || lastFavorites != favorites)) {
            grid.scrollToItem(0)
        }
        lastQuery = query
        lastFavorites = favorites
    }
    val dimens = rememberAppDimens()
    Column(
        modifier
            .fillMaxSize()
            .background(colors.screenBg)
            .statusBarsPadding()
            .imePadding()
    ) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = dimens.contentMaxWidth).fillMaxWidth()) {
                ScreenHeader(
                    title = if (isBn) "টুলস" else "Tools",
                    modifier = Modifier
                        .padding(horizontal = dimens.screenGutter, vertical = 10.dp)
                        .testTag("misc_title"),
                    subtitle = if (isBn) "সব সুবিধা এক জায়গায়" else "Everything in one place",
                    trailing = {
                        FilterChip(selected = favorites, onClick = { favorites = !favorites },
                            modifier = Modifier.heightIn(min = 48.dp),
                            leadingIcon = { Icon(Icons.Filled.Star, null, Modifier.size(18.dp)) },
                            label = { Text(if (isBn) "পছন্দের" else "Favorites") })
                    }
                )
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = dimens.screenGutter).testTag("tool_search"),
                    shape = AppShape.card,
                    placeholder = { Text(if (isBn) "টুল খুঁজুন" else "Search tools") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, if (isBn) "মুছুন" else "Clear")
                        }
                    }
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp), state = grid,
            contentPadding = PaddingValues(horizontal = dimens.screenGutter, vertical = dimens.cardGap),
            horizontalArrangement = Arrangement.spacedBy(dimens.cardGap),
            verticalArrangement = Arrangement.spacedBy(dimens.cardGap)
        ) {
            if (results.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = if (query.isNotBlank()) {
                        if (isBn) "কোনো টুল পাওয়া যায়নি" else "No matching tools"
                    } else if (isBn) "এখনো কোনো পছন্দ নেই" else "No favorites yet",
                    message = when {
                        query.isNotBlank() -> if (isBn) "অন্য শব্দ দিয়ে খুঁজুন।" else "Try a different keyword."
                        isBn -> "সব টুল দেখতে পছন্দের ফিল্টার বন্ধ করুন। টুলের পাশে তারায় চাপলে এখানে যোগ হবে।"
                        else -> "Turn off Favorites and tap a star to save a tool here."
                    },
                    icon = Icons.Filled.Search
                )
            }
            results.forEach { (section, entries) ->
                item(key = section, span = { GridItemSpan(maxLineSpan) }) {
                    Text(sections[section], Modifier.padding(top = 10.dp), color = colors.primary,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                itemsIndexed(entries, key = { _, it -> it.testTag }) { index, tool ->
                    val name = if (isBn) tool.bn else tool.en
                    val pinned = tool.testTag in pins
                    // Staggered fade + rise so the grid feels alive instead of snapping in.
                    var appeared by remember { mutableStateOf(false) }
                    LaunchedEffect(tool.testTag) {
                        kotlinx.coroutines.delay((index * 28L).coerceAtMost(280L))
                        appeared = true
                    }
                    val alpha by animateFloatAsState(
                        targetValue = if (appeared) 1f else 0f,
                        animationSpec = tween(durationMillis = 260),
                        label = "tool_alpha"
                    )
                    val offsetY by animateDpAsState(
                        targetValue = if (appeared) 0.dp else 14.dp,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                        label = "tool_offset"
                    )
                    AppCard(
                        onClick = tool.onClick,
                        modifier = Modifier
                            .testTag(tool.testTag)
                            .graphicsLayer { this.alpha = alpha }
                            .offset(y = offsetY),
                        contentPadding = 12.dp
                    ) {
                      Box(Modifier.fillMaxWidth()) {
                        // Huge faint watermark icon behind every tool card
                        // (2026-12-18 request).
                        if (tool.icon != null) {
                            Icon(
                                tool.icon, null,
                                tint = colors.textPrimary.copy(alpha = 0.08f),
                                modifier = Modifier.size(96.dp).align(Alignment.BottomEnd)
                                    .offset(x = 18.dp, y = 18.dp)
                            )
                        } else {
                            Text(
                                tool.emoji.orEmpty(),
                                fontSize = 84.sp,
                                color = colors.textPrimary.copy(alpha = 0.10f),
                                modifier = Modifier.align(Alignment.BottomEnd)
                                    .offset(x = 16.dp, y = 20.dp)
                            )
                        }
                        Column {
                        Row(Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = colors.primaryPillBg) {
                                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                    if (tool.icon != null) Icon(tool.icon, null, tint = colors.primary)
                                    else Text(tool.emoji.orEmpty(), fontSize = 20.sp)
                                }
                            }
                            FavoriteToggle(
                                checked = pinned,
                                contentDescription = if (isBn) "পছন্দ: $name" else "Favorite: $name",
                                onCheckedChange = { checked ->
                                    pins = if (checked) pins + tool.testTag else pins - tool.testTag
                                    prefs.edit().putStringSet("pins", pins).apply()
                                }
                            )
                        }
                        Text(name, minLines = 2, style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                        val subtitle = if (isBn) tool.subtitleBn else tool.subtitleEn
                        if (!subtitle.isNullOrBlank()) {
                            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary, softWrap = true)
                        }
                        }
                      }
                    }
                }
            }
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

    panjikaListKind?.let { kind ->
        com.example.baenhi.presentation.panjika.PanjikaListsDialog(
            kind = kind,
            isBn = isBn,
            hijriAdjustment = userSettings.hijriAdjustment,
            onDismiss = { panjikaListKind = null }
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
    if (showBmiDialog) {
        FullScreenBmiDialog(onDismiss = { showBmiDialog = false }, isBn = isBn)
    }
    if (showLoanDialog) {
        FullScreenLoanDialog(onDismiss = { showLoanDialog = false }, isBn = isBn)
    }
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

private class ShelfTool(
    val section: Int, val bn: String, val en: String, val icon: ImageVector? = null,
    val emoji: String? = null, val testTag: String,
    val subtitleBn: String? = null, val subtitleEn: String? = null,
    val onClick: () -> Unit
) {
    fun matches(query: String): Boolean {
        val term = query.trim()
        return bn.contains(term) || en.contains(term, ignoreCase = true) ||
            testTag.removePrefix("btn_").replace('_', ' ').contains(term, ignoreCase = true)
    }
}
