package com.example.baenhi.presentation.panjika

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.EclipseData
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.entrance
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class TithiEclipseTab(val bn: String, val en: String, val icon: String) {
    PURNIMA("পূর্ণিমা", "Purnima", "🌕"),
    AMAVASYA("অমাবস্যা", "Amavasya", "🌑"),
    EKADASHI("একাদশী", "Ekadashi", "🪷"),
    ECLIPSE("গ্রহণ", "Eclipses", "🌒")
}

/** Next upcoming item across all four, for the merged card subtitle. */
fun nextTithiEclipseSummary(today: LocalDate, isBn: Boolean): String {
    data class Item(val date: LocalDate, val labelBn: String, val labelEn: String)
    val items = mutableListOf<Item>()
    listOf("পূর্ণিমা" to "Purnima", "অমাবস্যা" to "Amavasya", "একাদশী" to "Ekadashi")
        .forEach { (marker, en) ->
            PanjikaData.nextTithiDays(today, marker, 1).firstOrNull()?.let { day ->
                items += Item(day.date, PanjikaData.observanceFor(day).titleBn, en)
            }
        }
    EclipseData.nextEclipse(today)?.let { items += Item(it.date, it.titleBn, it.titleEn) }
    val next = items.minByOrNull { it.date } ?: return ""
    val days = ChronoUnit.DAYS.between(today, next.date).toInt()
    val whenText = when {
        days == 0 -> if (isBn) "আজ" else "today"
        days == 1 -> if (isBn) "আগামীকাল" else "tomorrow"
        isBn -> "${NumberUtils.formatNumber(days, true)} দিন পর"
        else -> "in $days days"
    }
    return if (isBn) {
        "পরবর্তী: ${next.labelBn} — ${PanjikaData.formatBanglaDateOrdinal(next.date, withYear = false)} ($whenText)"
    } else {
        "Next: ${next.labelEn} — ${next.date} ($whenText)"
    }
}

/**
 * Merged full page: পূর্ণিমা | অমাবস্যা | একাদশী | গ্রহণ.
 * Replaces the two separate tool cards/modals.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MergedTithiEclipsePage(
    isBn: Boolean,
    initialTab: TithiEclipseTab = TithiEclipseTab.PURNIMA,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val today = remember { LocalDate.now() }
    // Keyed on initialTab: reopening (or re-routing while composed)
    // via a different entry — e.g. গ্রহণ after পূর্ণিমা — must land on
    // that entry's tab, not the tab left selected last time. Closing
    // also disposes this page (parent state goes null), so tab state
    // never leaks into the next open.
    var tab by remember(initialTab) { mutableStateOf(initialTab) }
    // Back fallback registered before AppDialog: the dialog's own
    // animated close wins; this only fires if that handler is absent,
    // and still closes just this page (parent flips its state null).
    // Back never cycles tabs — it leaves the page from any tab.
    androidx.activity.compose.BackHandler { onDismiss() }
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "পূর্ণিমা, অমাবস্যা, একাদশী ও গ্রহণ"
        else "Purnima, Amavasya, Ekadashi & Eclipses",
        subtitle = nextTithiEclipseSummary(today, isBn),
        style = AppDialogStyle.FullScreenPage,
        leadingBack = true,
        showCloseButton = false,
        testTag = "merged_tithi_eclipse_page"
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TithiEclipseTab.entries.forEach { t ->
                FilterChip(
                    selected = tab == t,
                    onClick = { tab = t },
                    label = {
                        Text(
                            "${t.icon} ${if (isBn) t.bn else t.en}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        when (tab) {
            TithiEclipseTab.PURNIMA -> TithiSection("পূর্ণিমা", "🌕", today, isBn)
            TithiEclipseTab.AMAVASYA -> TithiSection("অমাবস্যা", "🌑", today, isBn)
            TithiEclipseTab.EKADASHI -> TithiSection("একাদশী", "🪷", today, isBn)
            TithiEclipseTab.ECLIPSE -> EclipseSection(today, isBn)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isBn) {
                "তিথির সময় সূর্য-চাঁদের অবস্থান থেকে গণনা করা (বাংলাদেশ সময়)। " +
                    "গ্রহণের সময় ঢাকার আনুমানিক সময়; জেলাভেদে কয়েক মিনিট এদিক-ওদিক হতে পারে। " +
                    "ব্রত-উপবাসের চূড়ান্ত দিন নিজের পঞ্জিকা/পুরোহিতের সঙ্গে মিলিয়ে নিন।"
            } else {
                "Tithi times are computed from sun/moon positions (Bangladesh time). " +
                    "Eclipse times are approximate for Dhaka. Confirm observance days with your panjika."
            },
            color = colors.textSecondary, fontSize = 12.5.sp, lineHeight = 18.sp, softWrap = true
        )
    }
}

@Composable
private fun TithiSection(marker: String, icon: String, today: LocalDate, isBn: Boolean) {
    val colors = rememberAppColors()
    // Past 2 + next 10 = 12 cards, past ones marked হয়ে গেছে.
    val days = remember(marker, today) {
        val all = PanjikaData.nextTithiDays(today.minusDays(75), marker, 20)
        val past = all.filter { it.date.isBefore(today) }.takeLast(2)
        val future = all.filter { !it.date.isBefore(today) }.take(10)
        past + future
    }
    if (marker == "একাদশী") {
        Text(
            text = if (isBn) {
                "একাদশী প্রতি পক্ষেই আসে (শুক্ল ও কৃষ্ণ)। উপবাসের পারণ সাধারণত পরের দিন সূর্যোদয়ের পর, " +
                    "দ্বাদশী তিথি থাকতে থাকতে করা হয়।"
            } else {
                "Ekadashi falls in both pakshas. Parana is usually after sunrise next day, within Dwadashi."
            },
            color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp, softWrap = true
        )
        Spacer(Modifier.height(10.dp))
    }
    days.forEachIndexed { index, day ->
        val block = PanjikaData.observanceBlockBn(day, today)
        val obs = PanjikaData.observanceFor(day)
        val extra = buildString {
            append("পক্ষ: ${day.pakshaBn}")
            if (marker == "একাদশী") {
                ekadashiNameBn(day)?.let { append("\nপরিচিত নাম: $it") }
                append("\nপারণ: পরের দিন (${PanjikaData.formatBanglaDateOrdinal(day.date.plusDays(1), withYear = false)}) সূর্যোদয়ের পর")
            }
            day.pakshaStart?.let {
                append("\nপক্ষ আরম্ভ: ${PanjikaData.formatBanglaDateTimeOrdinal(it)}")
            }
            day.pakshaEnd?.let {
                append("\nপক্ষ শেষ: ${PanjikaData.formatBanglaDateTimeOrdinal(it)}")
            }
        }
        DetailCard(
            icon = icon,
            index = index,
            title = "$icon ${obs.titleBn}",
            subtitle = block.lineSequence().drop(1).joinToString("\n") + "\n" + extra,
            days = ChronoUnit.DAYS.between(today, day.date).toInt(),
            isBn = isBn,
            shareText = block + "\n" + extra
        )
    }
}

/** Common Ekadashi names by Bangla month + paksha (amanta naming varies). */
private fun ekadashiNameBn(day: PanjikaData.TithiDay): String? {
    val month = BanglaCalendarEngine.fromLocalDate(day.date).month // 1=বৈশাখ
    val shukla = day.pakshaBn.contains("শুক্ল")
    val names = mapOf(
        1 to ("মোহিনী একাদশী" to "বরূথিনী একাদশী"),
        2 to ("নির্জলা একাদশী" to "অপরা একাদশী"),
        3 to ("শয়নী একাদশী" to "যোগিনী একাদশী"),
        4 to ("পুত্রদা একাদশী" to "কামিকা একাদশী"),
        5 to ("পরিবর্তিনী একাদশী" to "অজা একাদশী"),
        6 to ("পাপাঙ্কুশা একাদশী" to "ইন্দিরা একাদশী"),
        7 to ("প্রবোধিনী একাদশী" to "রমা একাদশী"),
        8 to ("মোক্ষদা একাদশী" to "উৎপন্না একাদশী"),
        9 to ("পুত্রদা একাদশী" to "সফলা একাদশী"),
        10 to ("জয়া একাদশী" to "ষটতিলা একাদশী"),
        11 to ("আমলকী একাদশী" to "বিজয়া একাদশী"),
        12 to ("কামদা একাদশী" to "পাপমোচনী একাদশী")
    )
    val pair = names[month] ?: return null
    return if (shukla) pair.first else pair.second
}

@Composable
private fun EclipseSection(today: LocalDate, isBn: Boolean) {
    val colors = rememberAppColors()
    Text(
        text = if (isBn) {
            "২০২৬–২০২৭ সালের সব সূর্যগ্রহণ ও চন্দ্রগ্রহণ, বাংলাদেশ থেকে দেখা যাবে কিনা তা-সহ। " +
                "এরপর বাংলাদেশ থেকে ভালোভাবে দেখা যাবে এমন চন্দ্রগ্রহণ ৭ জুলাই ২০২৮।"
        } else {
            "All solar and lunar eclipses of 2026–2027, with Bangladesh visibility."
        },
        color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp, softWrap = true
    )
    Spacer(Modifier.height(10.dp))
    EclipseData.ECLIPSES.forEachIndexed { index, e ->
        val icon = if (e.isSolar) "☀️" else "🌑"
        val subtitle = buildString {
            appendLine(PanjikaData.formatBanglaDateOrdinal(e.date))
            appendLine(BangladeshSunTithiCalculator.formatDateBn(e.date))
            appendLine(
                if (e.visibleFromBangladesh) "✅ বাংলাদেশ থেকে দেখা যাবে"
                else "❌ বাংলাদেশ থেকে দেখা যাবে না"
            )
            appendLine(e.visibilityBn)
            appendLine("সময়: ${e.timingBn}")
            append("সূতক: ${e.sutakBn}")
        }
        DetailCard(
            icon = icon,
            index = index,
            title = "$icon ${if (isBn) e.titleBn else e.titleEn}",
            subtitle = subtitle,
            days = ChronoUnit.DAYS.between(today, e.date).toInt(),
            isBn = isBn,
            shareText = "${e.titleBn}\n$subtitle"
        )
    }
}

@Composable
private fun DetailCard(
    title: String, subtitle: String, days: Int, isBn: Boolean,
    icon: String, index: Int, shareText: String
) {
    val colors = rememberAppColors()
    val context = LocalContext.current
    val past = days < 0
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
            .padding(bottom = 10.dp).entrance(index % 8)
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))) {
            Text(
                text = icon, fontSize = 84.sp,
                color = colors.textPrimary.copy(alpha = 0.10f),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 20.dp)
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 380.dp || LocalDensity.current.fontScale > 1.3f
                val daysPill: @Composable () -> Unit = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (past) colors.border else colors.primaryPillBg
                    ) {
                        Text(
                            text = when {
                                days == 0 -> if (isBn) "আজ" else "Today"
                                days == 1 -> if (isBn) "আগামীকাল" else "Tomorrow"
                                days > 1 && isBn -> "${NumberUtils.formatNumber(days, true)} দিন পর"
                                days > 1 -> "in $days days"
                                isBn -> "হয়ে গেছে"
                                else -> "Passed"
                            },
                            color = if (past) colors.textSecondary else colors.primary,
                            fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                val share: @Composable () -> Unit = {
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, title)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(
                                Intent.createChooser(intent, if (isBn) "শেয়ার করুন" else "Share")
                            )
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = if (isBn) "শেয়ার করুন" else "Share",
                            tint = colors.primary, modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50), color = colors.primaryPillBg,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(icon, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            title,
                            color = if (past) colors.textSecondary else colors.textPrimary,
                            fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, softWrap = true,
                            textDecoration = if (past) TextDecoration.LineThrough else null
                        )
                        Text(
                            subtitle,
                            color = colors.textSecondary, fontSize = 13.5.sp,
                            lineHeight = 20.sp, softWrap = true,
                            textDecoration = if (past) TextDecoration.LineThrough else null
                        )
                        if (stacked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                daysPill(); share()
                            }
                        }
                    }
                    if (!stacked) {
                        Spacer(Modifier.width(10.dp))
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) { daysPill(); share() }
                    }
                }
            }
        }
    }
}
