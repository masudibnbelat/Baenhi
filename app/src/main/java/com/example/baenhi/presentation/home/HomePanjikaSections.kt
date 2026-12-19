package com.example.baenhi.presentation.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.presentation.common.SectionHeader
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private data class NextTithiCard(
    val icon: String,
    val name: String,
    val days: Int,
    val detail: String
)

/**
 * Home sections in the style of a full printed panjika:
 * today's tithi/nakshatra/yoga/karana cards, next Purnima/Amavasya/
 * Ekadashi/Eclipse pills, and upcoming puja/utsab/dibosh cards.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePanjikaSections(
    isBn: Boolean,
    district: String,
    hijriAdjustment: Int,
    onOpenPanjika: () -> Unit,
    // Tithi pills open the merged page on their own tab (অমাবস্যা /
    // একাদশী must not land on পূর্ণিমা). Default + placement before
    // onOpenList keeps old/trailing-lambda callers compiling;
    // HomeScreen wires it to its list-kind + tab state.
    onOpenTithiTab: (com.example.baenhi.presentation.panjika.TithiEclipseTab) -> Unit = {},
    onOpenList: (com.example.baenhi.presentation.panjika.PanjikaListKind) -> Unit
) {
    val colors = rememberAppColors()
    val gutter = rememberAppDimens().screenGutter
    val today = remember { LocalDate.now() }
    val nextPills = remember(today, isBn) {
        val calc = com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
        listOf(
            Triple("🌕", "পূর্ণিমা", if (isBn) "পূর্ণিমা" else "Purnima"),
            Triple("🌑", "অমাবস্যা", if (isBn) "অমাবস্যা" else "Amavasya"),
            Triple("🪷", "একাদশী", if (isBn) "একাদশী" else "Ekadashi")
        ).map { (icon, marker, label) ->
            val day = PanjikaData.nextTithiDays(today, marker, 1).firstOrNull()
            NextTithiCard(
                icon = icon,
                name = label,
                days = day?.let { ChronoUnit.DAYS.between(today, it.date).toInt() } ?: -1,
                detail = when {
                    day == null -> ""
                    isBn && day.start != null && day.end != null ->
                        "${calc.formatDateBn(day.date)}\nশুরু: ${calc.formatDateTimeBn(day.start)}\nশেষ: ${calc.formatDateTimeBn(day.end)}"
                    isBn -> calc.formatDateBn(day.date)
                    day.start != null && day.end != null ->
                        "${day.date}\nStarts: ${calc.formatDateTimeEn(day.start)}\nEnds: ${calc.formatDateTimeEn(day.end)}"
                    else -> "${day.date}"
                }
            )
        }
    }
    val nextEclipse = remember(today, hijriAdjustment) {
        UpcomingEvents.build(today, hijriAdjustment, daysAhead = 400)
            .firstOrNull { it.kind == com.example.baenhi.domain.calendar.UpcomingKind.ECLIPSE }
    }
    val upcoming = remember(today, hijriAdjustment) {
        UpcomingEvents.build(today, hijriAdjustment, daysAhead = 120).take(10)
    }

    // Tithi/Nakshatra/Yoga/Karana cards removed from here (2026-12-18):
    // the same four cards already live in the "এক নজরে" grid below,
    // so showing them twice on Home was duplication.
    Spacer(Modifier.height(18.dp))
    SectionHeader(
        title = if (isBn) "এরপরের পূর্ণিমা, অমাবস্যা, একাদশী কবে?" else "Next Purnima, Amavasya, Ekadashi?",
        modifier = Modifier.padding(horizontal = gutter)
    )
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = gutter)) {
    // Responsive: one column on narrow screens / large font scale.
    val pillColumns = if (maxWidth < 380.dp || LocalDensity.current.fontScale > 1.3f) 1 else 2
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val calc = com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
        val allPills = nextPills + listOf(
            NextTithiCard(
                icon = "🌑",
                name = if (isBn) "গ্রহণ" else "Eclipse",
                days = nextEclipse?.let { ChronoUnit.DAYS.between(today, it.date).toInt() } ?: -1,
                detail = nextEclipse?.let {
                    (if (isBn) calc.formatDateBn(it.date) else "${it.date}") +
                        "\n" + if (isBn) it.detailBn else it.detailEn
                } ?: ""
            )
        )
        allPills.chunked(pillColumns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (icon, name, days, detail) ->
                    // Big modern card (2026-12-18): large icon chip, name,
                    // big days-left, and the same icon huge and faint as a
                    // background watermark clipped by the card corners.
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 132.dp)
                            .clickable {
                                when (name) {
                                    "গ্রহণ", "Eclipse" -> onOpenList(
                                        com.example.baenhi.presentation.panjika.PanjikaListKind.ECLIPSES
                                    )
                                    "অমাবস্যা", "Amavasya" -> onOpenTithiTab(
                                        com.example.baenhi.presentation.panjika.TithiEclipseTab.AMAVASYA
                                    )
                                    "একাদশী", "Ekadashi" -> onOpenTithiTab(
                                        com.example.baenhi.presentation.panjika.TithiEclipseTab.EKADASHI
                                    )
                                    else -> onOpenTithiTab(
                                        com.example.baenhi.presentation.panjika.TithiEclipseTab.PURNIMA
                                    )
                                }
                            }
                    ) {
                        Box(Modifier.clip(RoundedCornerShape(20.dp))) {
                            Text(
                                text = icon,
                                fontSize = 84.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 16.dp, y = 22.dp)
                                    .alpha(0.13f)
                            )
                            Column(
                                Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.primary.copy(alpha = 0.10f),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(icon, fontSize = 24.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Text(
                                        text = name,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = when {
                                        days < 0 -> if (isBn) "তথ্য নেই" else "No data"
                                        days == 0 -> if (isBn) "আজ" else "Today"
                                        isBn -> "${NumberUtils.formatNumber(days, true)} দিন পর"
                                        else -> "in $days days"
                                    },
                                    color = colors.primary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                )
                                if (detail.isNotBlank()) {
                                    Text(
                                        text = detail,
                                        color = colors.textSecondary,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }
                if (row.size == 1 && pillColumns == 2) Spacer(Modifier.weight(1f))
            }
        }
    }
    }

    Spacer(Modifier.height(18.dp))
    // Static heading (2026-12-18 correction): the CARDS row marquees,
    // not the title. No "সম্পূর্ণ লিস্ট" label — tapping the heading
    // opens the full list.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = gutter)
            .clickable { onOpenList(com.example.baenhi.presentation.panjika.PanjikaListKind.PUJA_DIBOSH) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(18.dp)
                .clip(AppShape.pill)
                .background(colors.primary)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = if (isBn) "কবে কোন পূজা, উৎসব, দিবস" else "Upcoming Puja, Festivals & Days",
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(1f)
        )
        Text("›", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
    Spacer(Modifier.height(10.dp))
    // Card row auto-scrolls like a marquee; tapping a card pauses it,
    // tapping again resumes.
    val rowState = rememberLazyListState()
    var paused by remember { mutableStateOf(false) }
    LaunchedEffect(paused, upcoming.size) {
        if (upcoming.isEmpty()) return@LaunchedEffect
        while (!paused) {
            rowState.scrollBy(0.7f)
            // Loop back to the start near the end of the duplicated list.
            val lastVisible = rowState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (lastVisible >= upcoming.size * 2) {
                rowState.scrollToItem(0)
            }
            kotlinx.coroutines.delay(16)
        }
    }
    LazyRow(
        state = rowState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = gutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false
    ) {
        items(upcoming + upcoming + upcoming) { event ->
            val days = ChronoUnit.DAYS.between(today, event.date).toInt()
            Surface(
                shape = com.example.baenhi.ui.theme.AppShape.card,
                color = colors.cardBg,
                modifier = Modifier.width(200.dp).clickable { paused = !paused }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = if (isBn) event.titleBn else event.titleEn,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${event.date.dayOfMonth}/${event.date.monthValue}/${event.date.year}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when {
                            days == 0 -> if (isBn) "আজ" else "Today"
                            days == 1 -> if (isBn) "আগামীকাল" else "Tomorrow"
                            isBn -> "${NumberUtils.formatNumber(days, true)} দিন পর ›"
                            else -> "in $days days ›"
                        },
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(18.dp))
}

/**
 * A link label that scrolls by itself (marquee), repeating so the
 * motion is always visible even when the label would fit its slot.
 * Tapping anywhere on the line opens the target.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarqueeLink(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 14,
    onClick: () -> Unit
) {
    Text(
        text = List(6) { text }.joinToString("      "),
        color = color,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize.sp,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .clickable { onClick() }
            .basicMarquee(iterations = Int.MAX_VALUE, velocity = 32.dp, initialDelayMillis = 1200)
    )
}
