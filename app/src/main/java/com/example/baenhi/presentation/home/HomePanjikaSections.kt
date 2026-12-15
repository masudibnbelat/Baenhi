package com.example.baenhi.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.presentation.common.SectionHeader
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.rememberAppDimens
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Home sections in the style of a full printed panjika:
 * today's tithi/nakshatra/yoga/karana cards, next Purnima/Amavasya/
 * Ekadashi/Eclipse pills, and upcoming puja/utsab/dibosh cards.
 */
@Composable
fun HomePanjikaSections(
    isBn: Boolean,
    district: String,
    hijriAdjustment: Int,
    onOpenPanjika: () -> Unit,
    onOpenList: (com.example.baenhi.presentation.panjika.PanjikaListKind) -> Unit
) {
    val colors = rememberAppColors()
    val gutter = rememberAppDimens().screenGutter
    val today = remember { LocalDate.now() }
    val daily = remember(today, district) {
        BangladeshSunTithiCalculator.calculateDailyPanjika(today, district)
    }
    val nextPills = remember(today) {
        listOf(
            Triple("🌕", if (isBn) "পূর্ণিমা" else "Purnima", PanjikaData.daysUntilNextTithi(today, "পূর্ণিমা")),
            Triple("🌑", if (isBn) "অমাবস্যা" else "Amavasya", PanjikaData.daysUntilNextTithi(today, "অমাবস্যা")),
            Triple("🪷", if (isBn) "একাদশী" else "Ekadashi", PanjikaData.daysUntilNextTithi(today, "একাদশী"))
        )
    }
    val nextEclipseDays = remember(today, hijriAdjustment) {
        UpcomingEvents.build(today, hijriAdjustment, daysAhead = 400)
            .firstOrNull { it.kind == com.example.baenhi.domain.calendar.UpcomingKind.ECLIPSE }
            ?.let { ChronoUnit.DAYS.between(today, it.date).toInt() }
    }
    val upcoming = remember(today, hijriAdjustment) {
        UpcomingEvents.build(today, hijriAdjustment, daysAhead = 120).take(10)
    }

    SectionHeader(
        title = if (isBn) "আজকের তিথি, নক্ষত্র, অন্যান্য" else "Today's Tithi & Nakshatra",
        modifier = Modifier.padding(horizontal = gutter)
    ) {
        Text(
            text = if (isBn) "আজকের পঞ্জিকা ›" else "Full Panjika ›",
            color = colors.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onOpenPanjika() }
        )
    }
    val cards = listOf(
        Triple(if (isBn) "তিথি" else "Tithi", daily.tithi.nameBn, daily.tithi.detailsBn),
        Triple(if (isBn) "নক্ষত্র" else "Nakshatra", daily.nakshatra.nameBn, daily.nakshatra.detailsBn),
        Triple(if (isBn) "যোগ" else "Yoga", daily.jog.nameBn, daily.jog.detailsBn),
        Triple(if (isBn) "করণ" else "Karana", daily.koron.nameBn, daily.koron.detailsBn)
    )
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = gutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cards) { (label, name, detail) ->
            Surface(
                shape = com.example.baenhi.ui.theme.AppShape.card,
                color = colors.cardBg,
                modifier = Modifier.width(218.dp).clickable { onOpenPanjika() }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(label, color = colors.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(name, color = colors.textPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(detail, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    SectionHeader(
        title = if (isBn) "এরপরের পূর্ণিমা, অমাবস্যা, একাদশী কবে?" else "Next Purnima, Amavasya, Ekadashi?",
        modifier = Modifier.padding(horizontal = gutter)
    )
    Column(
        Modifier.padding(horizontal = gutter),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val allPills = nextPills + listOf(
            Triple("🌑", if (isBn) "গ্রহণ" else "Eclipse", nextEclipseDays ?: -1)
        )
        allPills.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (icon, name, days) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.cardBg,
                        modifier = Modifier.weight(1f).clickable { onOpenList(com.example.baenhi.presentation.panjika.PanjikaListKind.TITHI_DAYS) }
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(icon, fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    days < 0 -> name
                                    days == 0 -> "$name: ${if (isBn) "আজ" else "today"}"
                                    isBn -> "$name: ${NumberUtils.formatNumber(days, true)} দিন পর"
                                    else -> "$name: in $days days"
                                },
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    SectionHeader(
        title = if (isBn) "কবে কোন পূজা, উৎসব, দিবস" else "Upcoming Puja, Festivals & Days",
        modifier = Modifier.padding(horizontal = gutter)
    ) {
        Text(
            text = if (isBn) "সম্পূর্ণ লিস্ট ›" else "Full list ›",
            color = colors.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onOpenList(com.example.baenhi.presentation.panjika.PanjikaListKind.PUJA_DIBOSH) }
        )
    }
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = gutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(upcoming) { event ->
            val days = ChronoUnit.DAYS.between(today, event.date).toInt()
            Surface(
                shape = com.example.baenhi.ui.theme.AppShape.card,
                color = colors.cardBg,
                modifier = Modifier.width(200.dp).clickable { onOpenList(com.example.baenhi.presentation.panjika.PanjikaListKind.PUJA_DIBOSH) }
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
