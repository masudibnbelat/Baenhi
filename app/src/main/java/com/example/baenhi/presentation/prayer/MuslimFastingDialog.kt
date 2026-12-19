package com.example.baenhi.presentation.prayer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.draw.rotate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.calendar.UnifiedDate
import com.example.baenhi.domain.prayer.MuslimFastingHelper
import com.example.baenhi.domain.prayer.PrayerTimesResult
import com.example.baenhi.ui.theme.rememberAppColors
import java.time.LocalDate
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.ModalIconButton
import com.example.baenhi.presentation.common.ModalBackHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuslimFastingDialog(
    todayDate: LocalDate,
    unifiedDate: UnifiedDate,
    prayerResult: PrayerTimesResult,
    onDismissRequest: () -> Unit
) {
    val colors = rememberAppColors()
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: আজকের রোজা, 1: সব রোজার দিন, 2: নিষিদ্ধ দিন, 3: নিয়ত ও দোয়া

    val todayStatus = remember(todayDate, unifiedDate) {
        MuslimFastingHelper.getTodayStatus(todayDate, unifiedDate)
    }

    BottomSheetDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        heightFraction = 1f
    ) {
        ModalBackHandler(onDismissRequest)
        Scaffold(
            topBar = {
                Column(Modifier.statusBarsPadding()) {
                    ModalHeader(
                        showClose = false,
                        title = "কবে রোজা রাখতে হবে ও ফজিলত",
                        subtitle = "পবিত্র হাদিস ও সুন্নাহ মোতাবেক রোজার বিধান",
                        onDismiss = onDismissRequest,
                        // Full-screen page: UI back arrow is the only
                        // on-screen way out (no X on full pages).
                        leadingBack = true
                    )
                }
            },
            containerColor = colors.screenBg
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Tab Row
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = colors.cardBg,
                    contentColor = colors.primary,
                    edgePadding = 12.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = colors.primary,
                            height = 3.dp
                        )
                    }
                ) {
                    val tabTitles = listOf("আজকের অবস্থা", "কবে রোজা রাখবেন", "নিষিদ্ধ দিনসমূহ", "নিয়ত ও দোয়া")
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == idx) colors.primary else colors.textSecondary
                                )
                            }
                        )
                    }
                }

                // Tab Content (weight so lists get the space below the tab row,
                // not the full column height — the last item was clipped)
                Box(Modifier.weight(1f).fillMaxWidth()) {
                androidx.compose.animation.AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(260)) +
                            androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(260)) { it / 4 }) togetherWith
                            (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(260)) +
                                androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(260)) { -it / 4 })
                    },
                    label = "fastingTab"
                ) { tab ->
                when (tab) {
                    0 -> TodayFastingTabContent(
                        todayStatus = todayStatus,
                        prayerResult = prayerResult,
                        context = context,
                        onGoToAllFasts = { selectedTab = 1 }
                    )
                    1 -> AllFastingRulesTabContent(context = context)
                    2 -> ForbiddenDaysTabContent(context = context)
                    3 -> FastingDuasTabContent(context = context)
                }
                }
                }
            }
        }
    }
}

@Composable
private fun TodayFastingTabContent(
    todayStatus: MuslimFastingHelper.TodayFastingStatus,
    prayerResult: PrayerTimesResult,
    context: Context,
    onGoToAllFasts: () -> Unit
) {
    val colors = rememberAppColors()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Status Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                // High-contrast card (2026-12-18): plain card background,
                // strong coloured border — text stays easy to read.
                color = colors.cardBg,
                border = BorderStroke(
                    2.dp,
                    if (todayStatus.isFastingForbidden) Palette.ErrorRed
                    else if (todayStatus.isFastingRecommended) colors.primary
                    else colors.divider
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                // No left circle emoji squeezing the title: the icon sits
                // big and faint in the background, bottom-right clipped,
                // and all text uses the full card width.
                Box(modifier = Modifier.clip(RoundedCornerShape(16.dp))) {
                    // matchParentSize: background must not size the card
                    Box(modifier = Modifier.matchParentSize()) {
                        Text(
                            text = if (todayStatus.isFastingForbidden) "⚠️" else if (todayStatus.isFastingRecommended) "✨" else "ℹ️",
                            fontSize = 140.sp,
                            lineHeight = 140.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 30.dp, y = 30.dp)
                                // graphicsLayer alpha: text color alpha
                                // does not fade color emoji glyphs.
                                .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                        )
                    }
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = todayStatus.titleBn,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                modifier = Modifier.fillMaxWidth(),
                                softWrap = true
                            )
                            Text(
                                text = todayStatus.subtitleBn,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                modifier = Modifier.fillMaxWidth(),
                                softWrap = true
                            )
                        }

                    Text(
                        text = todayStatus.descriptionBn,
                        fontSize = 15.sp,
                        color = colors.textPrimary,
                        lineHeight = 23.sp,
                        softWrap = true
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "কেন রাখা হয়:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Text(
                                text = todayStatus.reasonBn,
                                fontSize = 14.sp,
                                color = colors.textPrimary,
                                lineHeight = 21.sp,
                                softWrap = true
                            )
                            HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                            Text(
                                text = "হাদিসের ফজিলত:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Text(
                                text = todayStatus.virtueBn,
                                fontSize = 14.sp,
                                color = colors.textPrimary,
                                lineHeight = 21.sp,
                                softWrap = true
                            )
                        }
                    }
                    }
                }
            }
        }

        // 2. Today's Sehri & Iftar Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "🌙 আজকের সেহরি ও ইফতার",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.primaryPillBg,
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("সেহরির শেষ সময়", fontSize = 12.sp, color = colors.textSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = prayerResult.sehriTimeBn,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.primaryPillBg,
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("ইফতারের সময়", fontSize = 12.sp, color = colors.textSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = prayerResult.iftarTimeBn,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Button to view all fasting days
        item {
            Button(
                onClick = onGoToAllFasts,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "বছরের সকল রোজা ও ফজিলতের পূর্ণাঙ্গ তালিকা দেখুন",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary
                )
            }
        }
    }
}

@Composable
private fun AllFastingRulesTabContent(context: Context) {
    val colors = rememberAppColors()
    val rules = remember { MuslimFastingHelper.ALL_FASTING_RULES.filter { !it.isForbidden } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Background icon instead of a side emoji squeezing the text.
                Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))) {
                    Box(modifier = Modifier.matchParentSize()) {
                        Text(
                            text = "📖",
                            fontSize = 140.sp,
                            lineHeight = 140.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 28.dp, y = 28.dp)
                                .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                        )
                    }
                    Text(
                        text = "রাসূলুল্লাহ (সা.) নির্দেশিত সুন্নত ও নফল রোজাসমূহ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        softWrap = true
                    )
                }
            }
        }

        items(rules) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.titleBn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.weight(1f),
                            softWrap = true
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.primaryPillBg,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = when (item.category) {
                                    MuslimFastingHelper.FastingCategory.FARD -> "ফরজ"
                                    MuslimFastingHelper.FastingCategory.SUNNAH -> "সুন্নাত"
                                    else -> "মুস্তাহাব"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.headerBg
                    ) {
                        Text(
                            text = "🗓️ সময়: ${item.timingBn}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            softWrap = true
                        )
                    }

                    // কেন রোজা রাখতে হবে
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "কেন রোজা রাখতে হবে:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = item.whyBn,
                            fontSize = 12.5.sp,
                            color = colors.textPrimary,
                            lineHeight = 18.sp,
                            softWrap = true
                        )
                    }

                    // ফজিলত ও হাদিস
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.primaryPillBg.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "ফজিলত ও রেফারেন্স:",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Text(
                                text = item.virtueBn,
                                fontSize = 12.sp,
                                color = colors.textPrimary,
                                lineHeight = 17.sp,
                                softWrap = true
                            )
                            Text(
                                text = "সূত্র: ${item.hadithReference}",
                                fontSize = 11.sp,
                                color = colors.textSecondary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForbiddenDaysTabContent(context: Context) {
    val colors = rememberAppColors()
    val forbiddenRules = remember {
        MuslimFastingHelper.ALL_FASTING_RULES.filter { it.isForbidden || it.category == MuslimFastingHelper.FastingCategory.MAKRUH }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (colors.isDark) Palette.ErrorOnContainer.copy(alpha = 0.35f) else Palette.ErrorContainer,
                border = BorderStroke(1.dp, Palette.ErrorRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Palette.ErrorRed
                    )
                    Text(
                        text = "শরীয়ত মোতাবেক এই দিনগুলোতে রোজা রাখা সম্পূর্ণ হারাম ও নিষেধ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Palette.ErrorRed,
                        softWrap = true
                    )
                }
            }
        }

        items(forbiddenRules) { item ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, if (item.isForbidden) Palette.ErrorRed.copy(alpha = 0.5f) else colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.titleBn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isForbidden) Palette.ErrorRed else Palette.LightRedAccent,
                            modifier = Modifier.weight(1f),
                            softWrap = true
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (item.isForbidden) Palette.ErrorRed.copy(alpha = 0.15f) else Palette.LightRedAccent.copy(alpha = 0.15f),
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = if (item.isForbidden) "হারাম" else "মাকরূহ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isForbidden) Palette.ErrorRed else Palette.LightRedAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "🗓️ সময়: ${item.timingBn}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        softWrap = true
                    )

                    Text(
                        text = item.whyBn,
                        fontSize = 12.5.sp,
                        color = colors.textPrimary,
                        lineHeight = 18.sp,
                        softWrap = true
                    )

                    Text(
                        text = "হাদিস: ${item.virtueBn}",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 17.sp,
                        softWrap = true
                    )
                }
            }
        }
    }
}

@Composable
private fun FastingDuasTabContent(context: Context) {
    val colors = rememberAppColors()

    fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
    }

    // Folder-like section: collapsed by default, click header to expand.
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "duaFolderChevron"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.divider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { expanded = !expanded }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "📁", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🤲 রোজার নিয়ত ও ইফতারের দোয়া",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.weight(1f),
                            softWrap = true
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "বন্ধ করুন" else "খুলুন",
                            tint = colors.primary,
                            modifier = Modifier.rotate(chevronRotation)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // সেহরির নিয়ত
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "রোজার নিয়ত (সেহরির সময়)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )

                        IconButton(
                            onClick = {
                                val text = "${MuslimFastingHelper.SEHRI_NIYAT_ARABIC}\n\n${MuslimFastingHelper.SEHRI_NIYAT_PRONUNCIATION}\n\n${MuslimFastingHelper.SEHRI_NIYAT_BANGLA}"
                                copyToClipboard(text, "রোজার নিয়ত")
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "কপি করুন",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = MuslimFastingHelper.SEHRI_NIYAT_ARABIC,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        lineHeight = 28.sp,
                        softWrap = true
                    )

                    Text(
                        text = "উচ্চারণ: ${MuslimFastingHelper.SEHRI_NIYAT_PRONUNCIATION}",
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                        lineHeight = 19.sp,
                        softWrap = true
                    )

                    Text(
                        text = "বাংলা অর্থ: ${MuslimFastingHelper.SEHRI_NIYAT_BANGLA}",
                        fontSize = 12.5.sp,
                        color = colors.textSecondary,
                        lineHeight = 18.sp,
                        softWrap = true
                    )

                    Text(
                        text = "* দ্রষ্টব্য: মনে মনে রোজা রাখার দৃঢ় সংকল্প করাই হলো মূল নিয়ত। মুখে আরবি পড়া আবশ্যকীয় নয়, তবে সুন্দর।",
                        fontSize = 11.5.sp,
                        color = colors.primary,
                        softWrap = true
                    )
                }
            }

        // ইফতারের মূল দোয়া
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ইফতারের দোয়া (প্রচলিত)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )

                        IconButton(
                            onClick = {
                                val text = "${MuslimFastingHelper.IFTAR_DUA_ARABIC}\n\n${MuslimFastingHelper.IFTAR_DUA_PRONUNCIATION}\n\n${MuslimFastingHelper.IFTAR_DUA_BANGLA}"
                                copyToClipboard(text, "ইফতারের দোয়া")
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "কপি করুন",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = MuslimFastingHelper.IFTAR_DUA_ARABIC,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        lineHeight = 28.sp,
                        softWrap = true
                    )

                    Text(
                        text = "উচ্চারণ: ${MuslimFastingHelper.IFTAR_DUA_PRONUNCIATION}",
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                        lineHeight = 19.sp,
                        softWrap = true
                    )

                    Text(
                        text = "বাংলা অর্থ: ${MuslimFastingHelper.IFTAR_DUA_BANGLA}",
                        fontSize = 12.5.sp,
                        color = colors.textSecondary,
                        lineHeight = 18.sp,
                        softWrap = true
                    )
                }
            }

        // ইফতারের সহিহ সুন্নাহ দোয়া
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ইফতারের সহিহ সুন্নাহ দোয়া (ইফতারের পর পাঠ্য)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )

                        IconButton(
                            onClick = {
                                val text = "${MuslimFastingHelper.IFTAR_SUNNAH_DUA_ARABIC}\n\n${MuslimFastingHelper.IFTAR_SUNNAH_DUA_PRONUNCIATION}\n\n${MuslimFastingHelper.IFTAR_SUNNAH_DUA_BANGLA}"
                                copyToClipboard(text, "ইফতারের সুন্নত দোয়া")
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "কপি করুন",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = MuslimFastingHelper.IFTAR_SUNNAH_DUA_ARABIC,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        lineHeight = 28.sp,
                        softWrap = true
                    )

                    Text(
                        text = "উচ্চারণ: ${MuslimFastingHelper.IFTAR_SUNNAH_DUA_PRONUNCIATION}",
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                        lineHeight = 19.sp,
                        softWrap = true
                    )

                    Text(
                        text = "বাংলা অর্থ: ${MuslimFastingHelper.IFTAR_SUNNAH_DUA_BANGLA}",
                        fontSize = 12.5.sp,
                        color = colors.textSecondary,
                        lineHeight = 18.sp,
                        softWrap = true
                    )
                }
            }
                    }
                }
            }
        }
    }
}
