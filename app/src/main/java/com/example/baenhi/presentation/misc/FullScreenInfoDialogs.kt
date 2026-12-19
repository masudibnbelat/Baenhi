package com.example.baenhi.presentation.misc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.presentation.common.DistrictPicker
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

// =========================================================================
// 1. জোয়ার ভাটা পূর্ণাঙ্গ ফুল-স্ক্রিন মডেল (Full Screen Tide Dialog)
// =========================================================================

data class CoastalTideInfo(
    val locationNameBn: String,
    val locationNameEn: String,
    val zoneTypeBn: String,
    val tidePhaseBn: String,
    val firstHighTime: String,
    val firstHighHeight: String,
    val firstLowTime: String,
    val firstLowHeight: String,
    val secondHighTime: String,
    val secondHighHeight: String,
    val secondLowTime: String,
    val secondLowHeight: String,
    val statusNoteBn: String
)

@Composable
fun FullScreenTideDialog(
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val coastalLocations = remember {
        listOf(
            CoastalTideInfo(
                locationNameBn = "চট্টগ্রাম বন্দর ও কর্ণফুলী মোহনা",
                locationNameEn = "Chattogram Port & Karnaphuli",
                zoneTypeBn = "প্রধান সমুদ্র ও নদীবন্দর",
                tidePhaseBn = "ভরা কটাল (Spring Tide) • তীব্র জোয়ার",
                firstHighTime = "০৪:১২ ভোর",
                firstHighHeight = "৩.৮৫ মিটার (১২.৬ ফুট)",
                firstLowTime = "১০:৪৮ সকাল",
                firstLowHeight = "০.৫২ মিটার (১.৭ ফুট)",
                secondHighTime = "১৬:৩৫ বিকেল",
                secondHighHeight = "৩.৯২ মিটার (১২.৮ ফুট)",
                secondLowTime = "২৩:১৫ রাত",
                secondLowHeight = "০.৪৮ মিটার (১.৫ ফুট)",
                statusNoteBn = "কর্ণফুলী নদীতে স্বাভাবিকের চেয়ে পানির বেগ বেশি। জাহাজ চালনা ও পণ্য খালাসে সতর্কতা অবলম্বন করুন।"
            ),
            CoastalTideInfo(
                locationNameBn = "কক্সবাজার সমুদ্র সৈকত ও ইনানী",
                locationNameEn = "Cox's Bazar Beach & Inani",
                zoneTypeBn = "আন্তর্জাতিক পর্যটন উপকূল",
                tidePhaseBn = "স্বাভাবিক জোয়ার-ভাটা",
                firstHighTime = "০৫:০৫ সকাল",
                firstHighHeight = "৩.২০ মিটার (১০.৫ ফুট)",
                firstLowTime = "১১:৩০ দুপুর",
                firstLowHeight = "০.৬৫ মিটার (২.১ ফুট)",
                secondHighTime = "১৭:৪০ সন্ধ্যা",
                secondHighHeight = "৩.৩৫ মিটার (১১.০ ফুট)",
                secondLowTime = "২৩:৫৫ রাত",
                secondLowHeight = "০.৬০ মিটার (২.০ ফুট)",
                statusNoteBn = "ভাটার সময় সমুদ্রে নামা অত্যন্ত ঝুঁকিপূর্ণ। লাইফগার্ডের দেওয়া লাল বা হলুদ পতাকা নির্দেশিকা মেনে চলুন।"
            ),
            CoastalTideInfo(
                locationNameBn = "পতেঙ্গা সমুদ্র সৈকত (চট্টগ্রাম)",
                locationNameEn = "Patenga Sea Beach",
                zoneTypeBn = "উপকূলীয় পর্যটন এলাকা",
                tidePhaseBn = "তেজ কটাল",
                firstHighTime = "০৪:২৫ ভোর",
                firstHighHeight = "৩.৭৫ মিটার (১২.৩ ফুট)",
                firstLowTime = "১১:০০ সকাল",
                firstLowHeight = "০.৫৮ মিটার (১.৯ ফুট)",
                secondHighTime = "১৬:৫০ বিকেল",
                secondHighHeight = "৩.৮০ মিটার (১২.৫ ফুট)",
                secondLowTime = "২৩:৩০ রাত",
                secondLowHeight = "০.৫২ মিটার (১.৭ ফুট)",
                statusNoteBn = "জোয়ারের পূর্ণ উচ্চতার সময় বেড়িবাঁধের কাছাকাছি সতর্ক থাকুন। প্রবল ঢেউয়ের সৃষ্টি হতে পারে।"
            ),
            CoastalTideInfo(
                locationNameBn = "পায়রা বন্দর ও কুয়াকাটা সৈকত",
                locationNameEn = "Payra Port & Kuakata Beach",
                zoneTypeBn = "দক্ষিণাঞ্চলীয় সমুদ্র উপকূল",
                tidePhaseBn = "স্বাভাবিক কটাল",
                firstHighTime = "০৩:৫০ ভোর",
                firstHighHeight = "২.৯০ মিটার (৯.৫ ফুট)",
                firstLowTime = "১০:১৫ সকাল",
                firstLowHeight = "০.৭২ মিটার (২.৩ ফুট)",
                secondHighTime = "১৬:১৫ বিকেল",
                secondHighHeight = "৩.০৫ মিটার (১০.০ ফুট)",
                secondLowTime = "২২:৪০ রাত",
                secondLowHeight = "০.৬৮ মিটার (২.২ ফুট)",
                statusNoteBn = "কুয়াকাটায় সূর্যোদয় ও সূর্যাস্তের সময় নিরাপদ দূরত্ব বজায় রাখুন। মৎস্যজীবী ট্রলারসমূহকে সাবধানে নোঙর করতে পরামর্শ দেওয়া হলো।"
            ),
            CoastalTideInfo(
                locationNameBn = "মোংলা বন্দর ও সুন্দরবন উপকূল",
                locationNameEn = "Mongla Port & Sundarbans",
                zoneTypeBn = "বিশ্ব ঐতিহ্য বন ও নৌপথ",
                tidePhaseBn = "মরা কটাল (Neap Tide)",
                firstHighTime = "০৬:১৫ সকাল",
                firstHighHeight = "২.৬৫ মিটার (৮.৭ ফুট)",
                firstLowTime = "১২:৪৫ দুপুর",
                firstLowHeight = "০.৮০ মিটার (২.৬ ফুট)",
                secondHighTime = "১৮:৫০ রাত",
                secondHighHeight = "২.৭৫ মিটার (৯.০ ফুট)",
                secondLowTime = "০১:১০ গভীর রাত",
                secondLowHeight = "০.৭৫ মিটার (২.৪ ফুট)",
                statusNoteBn = "সুন্দরবনের নদী-খালে জোয়ারের পানিতে হরিণ ও অন্যান্য বন্যপ্রাণীর চলাচলের ওপর প্রভাব পড়ে। নদী পারাপারে অনুমোদিত লঞ্চ ব্যবহার করুন।"
            ),
            CoastalTideInfo(
                locationNameBn = "চাঁদপুর মেঘনা-পদ্মা মোহনা",
                locationNameEn = "Chandpur Estuary",
                zoneTypeBn = "অভ্যন্তরীণ নদী মিলনস্থল",
                tidePhaseBn = "নদী প্রবাহ ও জোয়ার মিশ্রিত",
                firstHighTime = "০৭:৩০ সকাল",
                firstHighHeight = "১.৮৫ মিটার (৬.১ ফুট)",
                firstLowTime = "১৩:৫০ দুপুর",
                firstLowHeight = "০.৪০ মিটার (১.৩ ফুট)",
                secondHighTime = "২০:১০ রাত",
                secondHighHeight = "১.৯৫ মিটার (৬.৪ ফুট)",
                secondLowTime = "০২:১৫ গভীর রাত",
                secondLowHeight = "০.৩৫ মিটার (১.১ ফুট)",
                statusNoteBn = "মেঘনা ও ডাকাতিয়া নদীর মিলনস্থলে তীব্র ঘূর্ণিস্রোতের ঝুঁকি রয়েছে। ছোট নৌকা নিয়ে অতিরিক্ত যাত্রী পরিবহন নিষিদ্ধ।"
            )
        )
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    val currentTide = coastalLocations[selectedIndex]

    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        heightFraction = 1f
    ) {
        // BottomSheetDialog's own BackHandler handles system back (animated).
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ModalHeader(
                    showClose = false,
                    title = "জোয়ার ভাটা সময়সূচি ও তথ্য",
                    subtitle = "উপকূল ও নদীবন্দরের জোয়ার-ভাটার আনুমানিক ধারণা (নমুনা সময়)",
                    onDismiss = onDismiss
                )

                // Scrollable content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = com.example.baenhi.ui.theme.percentWidth(0.045f).coerceIn(14.dp, 32.dp)),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.todayBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ নিচের সময়গুলো আনুমানিক নমুনা মাত্র — জোয়ার প্রতিদিন প্রায় ৫০ মিনিট করে বদলায়। নৌ-চলাচল, মাছ ধরা বা সৈকতে নামার আগে অবশ্যই সরকারি টাইড টেবিল / বন্দর কর্তৃপক্ষের সর্বশেষ তথ্য দেখে নিন।",
                                fontSize = 12.5.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    // Location Horizontal Filter Chips
                    item {
                        Text(
                            text = "উপকূলীয় অঞ্চল বা বন্দর নির্বাচন করুন:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            coastalLocations.forEachIndexed { index, item ->
                                val isSelected = selectedIndex == index
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedIndex = index },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    label = { Text(item.locationNameBn, fontSize = 13.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.primary,
                                        selectedLabelColor = colors.onPrimary
                                    )
                                )
                            }
                        }
                    }

                    // Active Location Summary Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, if (isDark) colors.primary.copy(alpha = 0.4f) else colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentTide.locationNameBn,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.primaryPillBg
                                    ) {
                                        Text(
                                            text = currentTide.zoneTypeBn,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentTide.tidePhaseBn,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                // 4 Tide Timing Grids
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TideStageBox(
                                        stageName = "১ম জোয়ার (High)",
                                        time = currentTide.firstHighTime,
                                        height = currentTide.firstHighHeight,
                                        isHighTide = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TideStageBox(
                                        stageName = "১ম ভাটা (Low)",
                                        time = currentTide.firstLowTime,
                                        height = currentTide.firstLowHeight,
                                        isHighTide = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TideStageBox(
                                        stageName = "২য় জোয়ার (High)",
                                        time = currentTide.secondHighTime,
                                        height = currentTide.secondHighHeight,
                                        isHighTide = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TideStageBox(
                                        stageName = "২য় ভাটা (Low)",
                                        time = currentTide.secondLowTime,
                                        height = currentTide.secondLowHeight,
                                        isHighTide = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = colors.divider, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.Top) {
                                    Text("📢", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = currentTide.statusNoteBn,
                                        fontSize = 12.5.sp,
                                        color = colors.textSecondary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    // Tide Science & Safety Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "🌊 জোয়ার-ভাটা সম্পর্কে গুরুত্বপূর্ণ নিয়মাবলী:",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "• তেজ কটাল বা ভরা কটাল:",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "প্রতি অমাবস্যা ও পূর্ণিমায় চাঁদ ও সূর্যের মিলিত আকর্ষণে তীব্র জোয়ার হয় এবং পানির উচ্চতা সর্বাধিক হয়।",
                                    fontSize = 12.5.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "• মরা কটাল:",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "শুক্ল ও কৃষ্ণপক্ষের সপ্তমী ও অষ্টমী তিথিতে পানির স্ফীতি সর্বনিম্ন হয়।",
                                    fontSize = 12.5.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "• সতর্কতা:",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Palette.ErrorRed
                                )
                                Text(
                                    text = "সাগরে গোসল করার সবচেয়ে নিরাপদ সময় হলো জোয়ারের আগমন মুহূর্ত। ভাটা শুরু হলে সমুদ্রের স্রোত মানুষকে গভীরের দিকে টেনে নিয়ে যায়।",
                                    fontSize = 12.5.sp,
                                    color = Palette.ErrorRed,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                                )
                            }
                        }
                    }
                }

            }
        }
    }
}

@Composable
private fun TideStageBox(
    stageName: String,
    time: String,
    height: String,
    isHighTide: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = rememberAppColors()
    val parts = height.split("(")
    val meterPart = parts.getOrNull(0)?.trim() ?: height
    val feetPart = if (parts.size > 1) "(" + parts[1].trim() else ""

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.primary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stageName,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                maxLines = 1
            )
            Text(
                text = time,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = meterPart,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1
            )
            if (feetPart.isNotEmpty()) {
                Text(
                    text = feetPart,
                    fontSize = 10.5.sp,
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}


// =========================================================================
// 2. গ্রহণ বিবরণ ২০২৬ পূর্ণাঙ্গ ফুল-স্ক্রিন মডেল (Full Screen Eclipse Dialog)
// =========================================================================

data class EclipseInfoItem(
    val titleBn: String,
    val dateBn: String,
    val typeBn: String,
    val visibilityBn: String,
    val isVisibleFromBangladesh: Boolean,
    val phases: List<Pair<String, String>>,
    val descriptionBn: String
)

@Composable
fun FullScreenEclipseDialog(
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val eclipses2026 = remember {
        listOf(
            EclipseInfoItem(
                titleBn = "১. পূর্ণগ্রাস চন্দ্রগ্রহণ (Total Lunar Eclipse)",
                dateBn = "৩ মার্চ ২০২৬ (মঙ্গলবার)",
                typeBn = "পূর্ণগ্রাস চন্দ্রগ্রহণ • রক্তিম চাঁদ (Blood Moon)",
                visibilityBn = "বাংলাদেশ ও সমগ্র দক্ষিণ এশিয়া থেকে পূর্ণ দৃশ্যমান!",
                isVisibleFromBangladesh = true,
                phases = listOf(
                    "উপচ্ছায়া গ্রহণ শুরু" to "দুপুর ০৩:৪৪",
                    "আংশিক গ্রহণ শুরু" to "বিকেল ০৪:৫০",
                    "পূর্ণগ্রাস শুরু (Total Eclipse)" to "সন্ধ্যা ০৬:০৪",
                    "সর্বোচ্চ পূর্ণগ্রাস (Greatest Eclipse)" to "সন্ধ্যা ০৬:৩৩ (চাঁদ রক্তবর্ণ ধারণ করবে)",
                    "পূর্ণগ্রাস সমাপ্তি" to "সন্ধ্যা ০৭:০২",
                    "আংশিক গ্রহণ সমাপ্তি" to "রাত ০৮:১৬",
                    "উপচ্ছায়া গ্রহণ শেষ" to "রাত ০৯:২২"
                ),
                descriptionBn = "২০২৬ সালের সবচেয়ে আকর্ষণীয় মহাজাগতিক ঘটনা এটি। বাংলাদেশের প্রতিটি জেলা থেকে খালি চোখে এই পূর্ণগ্রাস চন্দ্রগ্রহণ স্পষ্ট দেখা যাবে। গ্রহণকালে চাঁদ পৃথিবীর গাঢ় ছায়ায় পুরোপুরি ঢেকে রক্তিম বর্ণ ধারণ করবে। ধর্মপ্রাণ মুসলমানদের জন্য এ সময় 'সালাতুল খুসূফ' (চন্দ্রগ্রহণের নামাজ) আদায় করা সুন্নত।"
            ),
            EclipseInfoItem(
                titleBn = "২. বলয়গ্রাস সূর্যগ্রহণ (Annular Solar Eclipse)",
                dateBn = "১৭ ফেব্রুয়ারি ২০২৬ (মঙ্গলবার)",
                typeBn = "বলয়গ্রাস সূর্যগ্রহণ • আগুনের বলয় (Ring of Fire)",
                visibilityBn = "অ্যান্টার্কটিকা, দক্ষিণ আফ্রিকা ও ভারত মহাসাগরের দক্ষিণাঞ্চল",
                isVisibleFromBangladesh = false,
                phases = listOf(
                    "গ্রহণ শুরু (আন্তর্জাতিক সময়)" to "দুপুর ১২:০১",
                    "সর্বোচ্চ বলয়গ্রাস" to "দুপুর ০২:১২",
                    "গ্রহণ সমাপ্তি" to "বিকেল ০৪:২৪",
                    "বলয়গ্রাসের স্থায়িত্ব" to "২ মিনিট ২০ সেকেন্ড"
                ),
                descriptionBn = "এই গ্রহণে চাঁদ সূর্যের ঠিক মাঝখানে অবস্থান করে একটি উজ্জ্বল আলোর আংটি বা রিং তৈরি করবে। বাংলাদেশ থেকে এই গ্রহণটি দৃশ্যমান হবে না।"
            ),
            EclipseInfoItem(
                titleBn = "৩. পূর্ণগ্রাস সূর্যগ্রহণ (Total Solar Eclipse)",
                dateBn = "১২ আগস্ট ২০২৬ (বুধবার)",
                typeBn = "পূর্ণগ্রাস সূর্যগ্রহণ",
                visibilityBn = "গ্রিনল্যান্ড, আইসল্যান্ড, স্পেন, রাশিয়া ও উত্তর আটলান্টিক",
                isVisibleFromBangladesh = false,
                phases = listOf(
                    "গ্রহণ শুরু" to "সন্ধ্যা ০৬:২০",
                    "সর্বোচ্চ পূর্ণগ্রাস" to "রাত ০৮:০৩",
                    "গ্রহণ সমাপ্তি" to "রাত ০৯:৪৬",
                    "পূর্ণগ্রাসের স্থায়িত্ব" to "২ মিনিট ১৮ সেকেন্ড"
                ),
                descriptionBn = "ইউরোপ মহাদেশে ১৯৯৯ সালের পর এটি প্রথম পূর্ণগ্রাস সূর্যগ্রহণ হতে চলেছে। স্পেন ও আইসল্যান্ডে দিনের বেলা কয়েক মিনিটের জন্য সম্পূর্ণ অন্ধকার নেমে আসবে। তবে ভৌগোলিক অবস্থানের কারণে বাংলাদেশ থেকে এটি দেখা যাবে না।"
            ),
            EclipseInfoItem(
                titleBn = "৪. আংশিক চন্দ্রগ্রহণ (Partial Lunar Eclipse)",
                dateBn = "২৮ আগস্ট ২০২৬ (শুক্রবার)",
                typeBn = "আংশিক চন্দ্রগ্রহণ",
                visibilityBn = "প্রশান্ত মহাসাগর, অস্ট্রেলিয়া ও উত্তর/দক্ষিণ আমেরিকা",
                isVisibleFromBangladesh = false,
                phases = listOf(
                    "গ্রহণ শুরু" to "সকাল ০৮:২৩",
                    "সর্বোচ্চ গ্রহণ" to "সকাল ১০:১১",
                    "গ্রহণ সমাপ্তি" to "দুপুর ১২:০০"
                ),
                descriptionBn = "চাঁদের প্রায় ৯৩% অংশ পৃথিবীর ছায়ায় আবৃত হবে। দিনের বেলা হওয়ায় এশিয়া অঞ্চল থেকে এই গ্রহণ দেখা সম্ভব হবে না।"
            )
        )
    }

    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        heightFraction = 1f
    ) {
        // BottomSheetDialog's own BackHandler handles system back (animated).
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ModalHeader(
                    showClose = false,
                    title = "গ্রহণ বিবরণ ২০২৬ (সূর্য ও চন্দ্রগ্রহণ)",
                    subtitle = "২০২৬ সালের সকল মহাজাগতিক গ্রহণ, বাংলাদেশ সময়সূচি ও বৈজ্ঞানিক তথ্য",
                    onDismiss = onDismiss
                )

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = com.example.baenhi.ui.theme.percentWidth(0.045f).coerceIn(14.dp, 32.dp)),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(eclipses2026) { eclipse ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(
                                1.5.dp,
                                if (eclipse.isVisibleFromBangladesh) colors.primary else colors.divider
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = eclipse.titleBn,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (eclipse.isVisibleFromBangladesh) colors.primaryPillBg else colors.divider.copy(alpha = 0.5f)
                                    ) {
                                        Text(
                                            text = if (eclipse.isVisibleFromBangladesh) "🇧🇩 বাংলাদেশে দৃশ্যমান" else "অন্য দেশে দৃশ্যমান",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (eclipse.isVisibleFromBangladesh) colors.primary else colors.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "তারিখ: ${eclipse.dateBn}",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.primary
                                )
                                Text(
                                    text = "ধরন: ${eclipse.typeBn}",
                                    fontSize = 12.5.sp,
                                    color = colors.textSecondary
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "ধাপসমূহ ও সময়সূচি:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                eclipse.phases.forEach { (phase, time) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("• $phase", fontSize = 12.5.sp, color = colors.textSecondary)
                                        Text(time, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.headerBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = eclipse.descriptionBn,
                                        fontSize = 12.5.sp,
                                        color = colors.textPrimary,
                                        lineHeight = 18.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Eye Safety & Religious Guidelines
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "⚠️ গ্রহণ দেখার বৈজ্ঞানিক সতর্কতা ও ধর্মীয় নির্দেশনা:",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "১. সূর্যগ্রহণ কখনোই সরাসরি খালি চোখে, সাধারণ সানগ্লাস বা এক্স-রে প্লেট দিয়ে দেখবেন না। এতে চোখের রেটিনা মারাত্মকভাবে ক্ষতিগ্রস্ত হতে পারে। সর্বদা সার্টিফাইড ISO ১২৩১২-২ সোলার ফিল্টার ব্যবহার করুন।",
                                    fontSize = 12.5.sp,
                                    color = colors.textPrimary,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "২. চন্দ্রগ্রহণ খালি চোখে দেখা সম্পূর্ণ নিরাপদ ও চোখের জন্য কোনো ক্ষতিকর রশ্মি থাকে না।",
                                    fontSize = 12.5.sp,
                                    color = colors.textPrimary,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "৩. গ্রহণ চলাকালীন গর্ভবতী মায়েদের খাবার খাওয়া বা নড়াচড়া নিয়ে সমাজে প্রচলিত ধারণাগুলো সম্পূর্ণ কুসংস্কার। ইসলামের দৃষ্টিতে গ্রহণের সময় বেশি বেশি নফল নামাজ, তওবা ও দান-সদকা করা নির্দেশিত।",
                                    fontSize = 12.5.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

            }
        }
    }
}


// =========================================================================
// 3. ইফতারের সময়সূচি পূর্ণাঙ্গ ফুল-স্ক্রিন মডেল (Full Screen Ramadan Iftar Dialog)
// =========================================================================

data class RamadanDayInfo(
    val dayNumber: Int,
    val weekdayBn: String,
    val englishDateBn: String,
    val sehriEndBn: String,
    val fajrTimeBn: String,
    val iftarTimeBn: String,
    val phaseBn: String
)

@Composable
fun FullScreenIftarDialog(
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val now = remember { LocalDateTime.now() }
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    var selectedDistrict by remember { mutableStateOf(userSettings.district) }
    var showDistrictPicker by remember { mutableStateOf(false) }
    // Dua section is a collapsed "folder" by default; tap header to expand.
    var duaExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Selecting a district saves it app-wide (default: Dhaka).
    fun selectDistrict(district: String) {
        selectedDistrict = district
        scope.launch {
            com.example.baenhi.data.repository.AppRepository(context).setDistrict(district)
        }
    }
    // DistrictPicker is composed AFTER the BottomSheetDialog below (end of
    // this function), never before it: BackHandler dispatch is LIFO, so a
    // picker composed first would register its handler before the parent
    // sheet's and system back would close Iftar instead of the picker.

    val todayCalc = remember(selectedDistrict, now) {
        PrayerTimesCalculator.calculate(selectedDistrict, now)
    }

    val monthNamesBn = if (isBn) listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর") else listOf("January","February","March","April","May","June","July","August","September","October","November","December")
    val todayDateFormatted = if (isBn) "${NumberUtils.toBengaliDigits(now.dayOfMonth)} ${monthNamesBn[now.monthValue - 1]} ${NumberUtils.toBengaliDigits(now.year)}" else "${now.dayOfMonth} ${monthNamesBn[now.monthValue - 1]} ${now.year}"

    // Real 30-day Ramadan schedule: actual Ramadan dates from the Hijri
    // engine, sehri/iftar computed per day for the selected district.
    // (Before, this was a fabricated table with invented times/weekdays that
    // ignored the district chips entirely.)
    val ramadanSchedule = remember(selectedDistrict, now, userSettings.hijriAdjustment) {
        val today = now.toLocalDate()
        val hijriToday = HijriCalendarEngine.fromLocalDate(today, userSettings.hijriAdjustment)
        val ramadanStart = when {
            hijriToday.month == 9 -> today.minusDays((hijriToday.day - 1).toLong())
            hijriToday.month < 9 ->
                HijriCalendarEngine.toLocalDate(hijriToday.year, 9, 1, userSettings.hijriAdjustment)
            else ->
                HijriCalendarEngine.toLocalDate(hijriToday.year + 1, 9, 1, userSettings.hijriAdjustment)
        }
        val weekdaysBn = if (isBn) listOf("সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার") else listOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday")
        (1..30).map { i ->
            val date = ramadanStart.plusDays((i - 1).toLong())
            val calc = PrayerTimesCalculator.calculate(selectedDistrict, date.atTime(12, 0))
            RamadanDayInfo(
                dayNumber = i,
                weekdayBn = weekdaysBn[date.dayOfWeek.value - 1],
                englishDateBn = if (isBn) "${NumberUtils.toBengaliDigits(date.dayOfMonth)} ${monthNamesBn[date.monthValue - 1]} ${NumberUtils.toBengaliDigits(date.year)}" else "${date.dayOfMonth} ${monthNamesBn[date.monthValue - 1]} ${date.year}",
                sehriEndBn = calc.sehriTimeBn,
                fajrTimeBn = calc.prayerList.firstOrNull()?.startTimeStr ?: calc.sehriTimeBn,
                iftarTimeBn = calc.iftarTimeBn,
                phaseBn = when {
                    i <= 10 -> if (isBn) "রহমত" else "Mercy"
                    i <= 20 -> if (isBn) "মাগফিরাত" else "Forgiveness"
                    else -> if (isBn) "নাজাত" else "Salvation"
                }
            )
        }
    }

    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        heightFraction = 1f
    ) {
        // BottomSheetDialog's own BackHandler handles system back (animated).
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = colors.screenBg
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ModalHeader(
                    showClose = false,
                    title = if (isBn) "আজকের সেহরি ও ইফতারের সময়সূচি" else "Sehri & Iftar Times",
                    subtitle = if (isBn) "আজ $todayDateFormatted • জেলা: $selectedDistrict" else "Today $todayDateFormatted • District: $selectedDistrict",
                    onDismiss = onDismiss
                )

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = com.example.baenhi.ui.theme.percentWidth(0.045f).coerceIn(14.dp, 32.dp)),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick District Selector Chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = false,
                                onClick = { showDistrictPicker = true },
                                modifier = Modifier.heightIn(min = 48.dp),
                                label = { Text(if (isBn) "🔍 সব জেলা" else "🔍 All districts", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.onPrimary
                                )
                            )
                            // All 64 districts of Bangladesh.
                            BangladeshSunTithiCalculator.DISTRICTS.forEach { district ->
                                val dist = if (isBn) district.nameBn else district.nameEn
                                val isSel = selectedDistrict == district.nameBn
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectDistrict(district.nameBn) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    label = { Text(dist, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.primary,
                                        selectedLabelColor = colors.onPrimary
                                    )
                                )
                            }
                        }
                    }

                    // TODAY'S LIVE HERO CARD
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = "🌙", fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isBn) "আজকের লাইভ আপডেট" else "Today\u2019s times",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.primaryPillBg
                                    ) {
                                        Text(
                                            text = todayDateFormatted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Sehri Card
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.primaryPillBg,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isBn) "সেহরি শেষ সময়" else "Sehri ends",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = todayCalc.sehriTimeBn,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "ফজর: ${todayCalc.prayerList.firstOrNull { it.nameEn == "Fajr" }?.startTimeStr ?: "০৪:২৫"}",
                                                fontSize = 11.sp,
                                                color = colors.primary
                                            )
                                        }
                                    }

                                    // Iftar Card
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.accentPale,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (isBn) "ইফতার ও মাগরিব" else "Iftar & Maghrib",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = todayCalc.iftarTimeBn,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "সূর্যাস্ত: ${todayCalc.sunsetTimeBn}",
                                                fontSize = 11.sp,
                                                color = colors.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dua folder: collapsed by default, tap header to expand.
                    // Contains the duas + district note.
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { duaExpanded = !duaExpanded }
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = "📁", fontSize = 18.sp)
                                    Text(
                                        text = if (isBn) "🤲 রোজার নিয়ত ও ইফতারের দোয়া" else "🤲 Fasting intention & iftar dua",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (duaExpanded) "Collapse" else "Expand",
                                        tint = colors.primary,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .graphicsLayer { rotationZ = if (duaExpanded) 180f else 0f }
                                    )
                                }
                                AnimatedVisibility(
                                    visible = duaExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                            Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {

                                Text(
                                    text = "• ইফতারের দোয়া:",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "اَللّٰهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ اَفْطَرْتُ",
                                    fontSize = 15.sp,
                                    color = colors.primary,
                                    lineHeight = 22.sp,
                                    softWrap = true,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                                Text(
                                    text = "উচ্চারণ: আল্লাহুম্মা লাকা ছুমতু ওয়া আলা রিযক্বিকা আফত্বারতু।\nঅর্থ: হে আল্লাহ! আপনার সন্তুষ্টির জন্যই রোজা রেখেছি এবং আপনার রিযিক দ্বারাই ইফতার করছি।",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 17.sp,
                                    softWrap = true
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "• রোজার নিয়ত (মনে মনে সংকল্প করাও যথেষ্ট):",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "উচ্চারণ: নাওয়াইতু আন আছুমা গাদাম মিন শাহরি রামাদানাল মুবারাকি ফারদাল্লাকা ইয়া আল্লাহু ফাতাকাব্বাল মিন্নি ইন্নাকা আনতাস সামিউল আলিম।",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    lineHeight = 17.sp,
                                    softWrap = true,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                // District Adjustment Note (inside the folder)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.primaryPillBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "📍 সময়গুলো নির্বাচিত জেলার অক্ষাংশ-দ্রাঘিমাংশ অনুযায়ী সূর্যের অবস্থান থেকে হিসাব করা। সেহরি শেষ = ফজর শুরুর ৫ মিনিট আগে, ইফতার = সূর্যাস্ত/মাগরিব।",
                                        fontSize = 11.5.sp,
                                        color = colors.textPrimary,
                                        lineHeight = 16.sp,
                                        softWrap = true,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                                }
                            }
                        }
                    }

                    // Compact 30-Day Ramadan Table
                    item {
                        Text(
                            text = if (isBn) "রমজানুল মুবারক পূর্ণাঙ্গ সময়সূচি" else "Full Ramadan Schedule",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }

                    items(ramadanSchedule) { day ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = com.example.baenhi.ui.theme.percentWidth(0.04f).coerceIn(12.dp, 20.dp),
                                        vertical = 10.dp
                                    ),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.primaryPillBg,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = NumberUtils.toBengaliDigits(day.dayNumber),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primary
                                            )
                                        }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (isBn) "${NumberUtils.toBengaliDigits(day.dayNumber)} রমজান • ${day.weekdayBn}" else "Ramadan ${day.dayNumber} • ${day.weekdayBn}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            softWrap = true
                                        )
                                        Text(
                                            text = "${day.englishDateBn} • ${day.phaseBn}",
                                            fontSize = 12.sp,
                                            color = colors.textSecondary,
                                            softWrap = true
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.primaryPillBg,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(if (isBn) "সেহরি শেষ" else "Sehri ends", fontSize = 11.sp, color = colors.textSecondary)
                                            Text(
                                                text = day.sehriEndBn,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primary,
                                                softWrap = true
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.primaryPillBg,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(if (isBn) "ইফতার" else "Iftar", fontSize = 11.sp, color = colors.textSecondary)
                                            Text(
                                                text = day.iftarTimeBn,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primary,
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
        }
    }

    // Nested sub-dialog LAST so its BackHandler registers after the parent
    // sheet's and system back closes the picker first, then Iftar.
    if (showDistrictPicker) {
        DistrictPicker(
            selected = selectedDistrict,
            bn = isBn,
            onDismiss = { showDistrictPicker = false },
            onSelect = { selectDistrict(it); showDistrictPicker = false }
        )
    }
}
