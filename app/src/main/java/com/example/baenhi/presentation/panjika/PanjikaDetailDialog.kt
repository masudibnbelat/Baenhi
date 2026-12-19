package com.example.baenhi.presentation.panjika

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.domain.calendar.UpcomingKind
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Full panjika page: every value computed from the sun/moon engine —
 * day summary, tithi/paksha, nakshatra, yoga, karana with start/end/
 * duration/next, sun/moon, muhurta windows, and upcoming
 * Purnima/Amavasya/Ekadashi in reference-panjika style
 * (উপবাস / নিশিপালন / আরম্ভ / শেষ).
 */
@Composable
fun PanjikaDetailDialog(
    date: LocalDate = LocalDate.now(),
    districtName: String = "ঢাকা",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    val colors = rememberAppColors()
    val calc = BangladeshSunTithiCalculator

    val bangla = remember(date) { BanglaCalendarEngine.fromLocalDate(date) }
    val hijri = remember(date) { HijriCalendarEngine.fromLocalDate(date) }

    // (section title, watermark, rows of label to value)
    val sections = remember(date, districtName, isBn) {
        val daily = calc.calculateDailyPanjika(date, districtName)
        val tithi = daily.tithi
        val extra = panjikaExtraTimes(daily.sunTimes.sunriseEn, daily.sunTimes.sunsetEn, date)
        val windows = PanjikaData.dayWindows(date, districtName)
        val moon = PanjikaData.moonTimes(date, districtName)
        val upcoming = UpcomingEvents.build(date, 0, daysAhead = 365)
        val now = LocalDateTime.now()
        val dikShul = when (date.dayOfWeek) {
            java.time.DayOfWeek.SUNDAY, java.time.DayOfWeek.FRIDAY -> "পশ্চিম দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.SATURDAY -> "পূর্ব দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.WEDNESDAY -> "উত্তর দিক (যাত্রায় বর্জনীয়)"
            else -> "দক্ষিণ দিক (যাত্রায় বর্জনীয়)"
        }

        fun dt(v: LocalDateTime?): String = v?.let {
            "${PanjikaData.formatBanglaDateTimeOrdinal(it)}\n(${calc.formatDateTimeBn(it)})"
        } ?: "—"

        fun intervalRows(
            nameLabel: String, name: String,
            start: LocalDateTime?, end: LocalDateTime?,
            nextName: String, nextStart: LocalDateTime?, nextEnd: LocalDateTime?
        ): List<Pair<String, String>> {
            val rows = mutableListOf<Pair<String, String>>()
            rows += nameLabel to name
            rows += "আরম্ভ" to (start?.let { "${PanjikaData.formatBanglaDateTimeOrdinal(it)} হইতে\n(${calc.formatDateTimeBn(it)})" } ?: "—")
            rows += "শেষ" to (end?.let { "${PanjikaData.formatBanglaDateTimeOrdinal(it)} পর্যন্ত\n(${calc.formatDateTimeBn(it)})" } ?: "—")
            rows += "মোট স্থায়িত্ব" to PanjikaData.durationBn(start, end)
            if (date == LocalDate.now() && end != null && end.isAfter(now)) {
                rows += "এখন থেকে বাকি" to PanjikaData.durationBn(now, end)
            }
            rows += "পরবর্তী" to nextName
            rows += "পরবর্তী আরম্ভ" to dt(nextStart)
            rows += "পরবর্তী শেষ" to dt(nextEnd)
            rows += "পরবর্তীর স্থায়িত্ব" to PanjikaData.durationBn(nextStart, nextEnd)
            return rows
        }

        val tithiOrdinal = listOf(
            "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী", "ষষ্ঠী", "সপ্তমী",
            "অষ্টমী", "নবমী", "দশমী", "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী"
        ).indexOfFirst { tithi.nameBn.contains(it) }.let {
            if (it >= 0) it + 1 else 15
        }

        val nextObservances = listOf("পূর্ণিমা", "অমাবস্যা", "একাদশী").mapNotNull { marker ->
            PanjikaData.nextTithiDays(date, marker, 1).firstOrNull()
        }

        listOf(
            Triple(
                if (isBn) "আজকের দিন" else "Today", "📅",
                listOf(
                    "বাংলা তারিখ" to "${PanjikaData.formatBanglaDateOrdinal(date, withYear = false)} ${NumberUtils.formatNumber(bangla.year, true)} বঙ্গাব্দ",
                    "ইংরেজি তারিখ" to calc.formatDateBn(date),
                    "হিজরি তারিখ" to "${NumberUtils.formatNumber(hijri.day, true)} ${hijri.monthNameBn} ${NumberUtils.formatNumber(hijri.year, true)} হিজরি",
                    "বার" to PanjikaData.weekdayBn(date),
                    "ঋতু" to "${bangla.seasonBn} কাল",
                    "জেলা" to districtName,
                    "সূর্যোদয়" to daily.sunTimes.sunriseTime,
                    "সূর্যাস্ত" to daily.sunTimes.sunsetTime,
                    "দিবাভাগ" to daily.sunTimes.dayDurationBn,
                    "রাত্রিভাগ" to daily.sunTimes.nightDurationBn,
                    "চন্দ্রোদয় (আনুমানিক)" to moon.first,
                    "চন্দ্রাস্ত (আনুমানিক)" to moon.second,
                    "চাঁদের অবস্থা" to "${tithi.moonPhaseIcon} ${tithi.nameBn} (${tithi.pakshaBn})"
                )
            ),
            Triple(
                if (isBn) "তিথি ও পক্ষ বিস্তারিত" else "Tithi & Paksha in Detail", "🌕",
                intervalRows(
                    "তিথি", "${tithi.nameBn} (${tithi.pakshaBn})",
                    tithi.start, tithi.end,
                    tithi.nextTithiBn, tithi.nextStart, tithi.nextEnd
                ) + listOf(
                    "পক্ষ" to tithi.pakshaBn,
                    "পক্ষের কততম তিথি" to "${NumberUtils.formatNumber(tithiOrdinal, true)} নম্বর তিথি (মোট ১৫টি)",
                    "পক্ষ আরম্ভ" to dt(tithi.pakshaStart),
                    "পক্ষ শেষ" to dt(tithi.pakshaEnd),
                    "পক্ষের মোট স্থায়িত্ব" to PanjikaData.durationBn(tithi.pakshaStart, tithi.pakshaEnd)
                )
            ),
            Triple(
                if (isBn) "নক্ষত্র বিস্তারিত" else "Nakshatra in Detail", "⭐",
                intervalRows(
                    "নক্ষত্র", daily.nakshatra.nameBn,
                    daily.nakshatra.start, daily.nakshatra.end,
                    daily.nakshatra.nextNakshatraBn, daily.nakshatra.nextStart, daily.nakshatra.nextEnd
                ) + listOf("চন্দ্ররাশি" to daily.moonSignBn)
            ),
            Triple(
                if (isBn) "যোগ বিস্তারিত" else "Yoga in Detail", "🧘",
                intervalRows(
                    "যোগ", daily.jog.nameBn,
                    daily.jog.start, daily.jog.end,
                    daily.jog.nextJogBn, daily.jog.nextStart, daily.jog.nextEnd
                )
            ),
            Triple(
                if (isBn) "করণ বিস্তারিত" else "Karana in Detail", "⚡",
                intervalRows(
                    "করণ", daily.koron.nameBn,
                    daily.koron.start, daily.koron.end,
                    daily.koron.nextKoronBn, daily.koron.nextStart, daily.koron.nextEnd
                )
            ),
            Triple(
                if (isBn) "আসন্ন পূর্ণিমা, অমাবস্যা ও একাদশী" else "Upcoming Purnima, Amavasya & Ekadashi", "🪷",
                nextObservances.map { day ->
                    val icon = when {
                        day.nameBn.contains("পূর্ণিমা") -> "🌕"
                        day.nameBn.contains("অমাবস্যা") -> "🌑"
                        else -> "🪷"
                    }
                    "$icon ${PanjikaData.observanceFor(day).titleBn}" to
                        PanjikaData.observanceBlockBn(day, date)
                            .lineSequence().drop(1).joinToString("\n")
                }
            ),
            Triple(
                if (isBn) "সূর্য, চন্দ্র ও রাশি" else "Sun, Moon & Signs", "🌅",
                listOf(
                    "সূর্যোদয়" to daily.sunTimes.sunriseTime,
                    "সূর্যাস্ত" to daily.sunTimes.sunsetTime,
                    "দিবাভাগ" to daily.sunTimes.dayDurationBn,
                    "রাত্রিভাগ" to daily.sunTimes.nightDurationBn,
                    "চন্দ্রোদয় (আনুমানিক)" to moon.first,
                    "চন্দ্রাস্ত (আনুমানিক)" to moon.second,
                    "সূর্য রাশি" to daily.sunSignBn,
                    "চন্দ্র রাশি" to daily.moonSignBn
                )
            ),
            Triple(
                if (isBn) "শুভ মুহূর্ত ও বর্জনীয় কাল" else "Auspicious & Avoid Times", "✨",
                listOf(
                    "✨ অমৃতযোগ/শুভ সময়" to daily.shubhTimeBn,
                    "⚠️ রাহুকাল (বর্জনীয়)" to daily.ashubhTimeBn,
                    "🧭 দিকশূল" to dikShul,
                    "ব্রহ্ম মুহূর্ত" to extra.first,
                    "অভিজিৎ মুহূর্ত" to extra.second,
                    "রাহুকাল (হিসাবি)" to extra.third,
                    "গুলিক কাল" to extra.fourth,
                    "যমগণ্ড" to extra.fifth,
                    "অমৃতযোগ" to windows.amritaYoga,
                    "মাহেন্দ্রযোগ" to windows.mahendraYoga,
                    "বারবেলা" to windows.barBela,
                    "কালবেলা" to windows.kalBela,
                    "কালরাত্রি" to windows.kalRatri
                ) + listOfNotNull(
                    upcoming.firstOrNull { it.kind == UpcomingKind.PUJA }?.let { puja ->
                        "এরপরের পূজা/পার্বণ" to
                            "${puja.titleBn} — ${PanjikaData.formatBanglaDateOrdinal(puja.date)}\n(${calc.formatDateBn(puja.date)})"
                    },
                    upcoming.firstOrNull { it.kind == UpcomingKind.ECLIPSE }?.let { eclipse ->
                        "এরপরের গ্রহণ" to
                            "${eclipse.titleBn} — ${PanjikaData.formatBanglaDateOrdinal(eclipse.date)}\n(${calc.formatDateBn(eclipse.date)}) ${eclipse.detailBn}"
                    }
                )
            )
        )
    }

    val formattedPanjikaText = remember(sections, bangla, date, districtName) {
        buildString {
            appendLine("═════════════════════════════")
            appendLine("📜 বিশুদ্ধ বাংলা পঞ্জিকা")
            appendLine("═════════════════════════════")
            appendLine("${PanjikaData.formatBanglaDateOrdinal(date)} • $districtName")
            sections.forEach { (title, _, rows) ->
                appendLine()
                appendLine("— $title —")
                rows.forEach { (label, value) -> appendLine("$label: $value") }
            }
            appendLine()
            appendLine("বাংলা ক্যালেন্ডার অ্যাপ থেকে সংগৃহীত")
        }
    }

    // Back fallback, registered BEFORE the sheet (and before any nested
    // wedding page) so dispatcher LIFO order stays: wedding page first,
    // then this sheet's own animated close, then this. The old
    // ModalBackHandler sat inside the sheet content, registered after
    // the sheet's handler, so it won and unmounted the page instantly,
    // bypassing the sheet close animation/state.
    androidx.activity.compose.BackHandler { onDismiss() }
    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
        heightFraction = 1f
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("panjika_detail_dialog"),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Back-only page header, no cross button.
                ModalHeader(
                    showClose = false,
                    title = if (isBn) "বিশুদ্ধ বাংলা পঞ্জিকা" else "Bangla Panjika",
                    subtitle = "${NumberUtils.formatNumber(bangla.day, true)} ${bangla.monthNameBn} ${NumberUtils.formatNumber(bangla.year, true)} বঙ্গাব্দ • $districtName",
                    onDismiss = onDismiss
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = com.example.baenhi.ui.theme.percentWidth(0.045f).coerceIn(14.dp, 32.dp), vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "তিথি, নক্ষত্র, যোগ ও করণ প্রতিদিন সূর্য-চন্দ্রের অবস্থান থেকে জ্যোতির্বিজ্ঞান গণনায় (বিশুদ্ধ সিদ্ধান্ত পদ্ধতি) জেলার সূর্যোদয় অনুযায়ী হিসাব করা হয় — তাই প্রতিদিন নিজে নিজে হালনাগাদ হয়, পুরনো ছাপা পঞ্জিকার মতো মেয়াদ শেষ হয় না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        softWrap = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Panjika Details", formattedPanjikaText))
                                Toast.makeText(context, "সম্পূর্ণ পঞ্জিকা কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_copy_panjika")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isBn) "পঞ্জিকা কপি করুন" else "Copy Panjika", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "বিশুদ্ধ বাংলা পঞ্জিকা")
                                    putExtra(Intent.EXTRA_TEXT, formattedPanjikaText)
                                }
                                context.startActivity(Intent.createChooser(intent, if (isBn) "পঞ্জিকা শেয়ার করুন" else "Share Panjika"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("btn_share_panjika")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBn) "শেয়ার" else "Share", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    sections.forEach { (title, watermark, rows) ->
                        PanjikaSection(title = title, watermark = watermark) {
                            rows.forEach { (label, value) -> PanjikaRowItem(label, value) }
                        }
                    }

                    // বিয়ে সম্পর্কীয়: আইবুড়ো ভাত, গায়ে হলুদ, শুভ বিবাহের
                    // তারিখ ও লগ্ন (মাস অনুযায়ী), শুভ-অশুভ পরামর্শ.
                    WeddingSection(today = LocalDate.now(), districtName = districtName)
                }
            }
        }
    }
}

@Composable
private fun PanjikaRowItem(label: String, value: String) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryPillBg.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                softWrap = true
            )
            Text(
                text = value,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                softWrap = true
            )
        }
    }
}

@Composable
private fun PanjikaSection(
    title: String,
    watermark: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.cardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))) {
            Text(
                text = watermark,
                fontSize = 120.sp,
                color = colors.textPrimary.copy(alpha = 0.08f),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 24.dp, y = 28.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primary,
                    softWrap = true
                )
                content()
            }
        }
    }
}

private data class PanjikaExtra(
    val first: String, val second: String, val third: String,
    val fourth: String, val fifth: String
)

/**
 * Muhurta windows computed from the district sunrise/sunset, the way a
 * printed panjika derives them: daylight split into 8 parts; Rahu Kalam,
 * Gulika and Yamaganda each take one part depending on the weekday.
 */
private fun panjikaExtraTimes(sunriseEn: String, sunsetEn: String, date: LocalDate): PanjikaExtra {
    fun parse(s: String): Int {
        val parts = s.trim().split(" ")
        val hm = parts[0].split(":")
        var h = hm[0].toIntOrNull() ?: 6
        val m = hm.getOrNull(1)?.toIntOrNull() ?: 0
        if (parts.getOrNull(1)?.uppercase() == "PM" && h != 12) h += 12
        if (parts.getOrNull(1)?.uppercase() == "AM" && h == 12) h = 0
        return h * 60 + m
    }
    fun fmt(minutes: Int): String {
        val h24 = ((minutes / 60) % 24 + 24) % 24
        val m = ((minutes % 60) + 60) % 60
        val period = when (h24) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..15 -> "দুপুর"
            in 16..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val digits = mapOf('0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
            '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯')
        return "$period " + "%d:%02d".format(h12, m).map { digits[it] ?: it }.joinToString("")
    }
    val rise = parse(sunriseEn)
    val set = parse(sunsetEn)
    val part = (set - rise) / 8
    val rahuPart = listOf(8, 2, 7, 5, 6, 4, 3)
    val gulikaPart = listOf(7, 6, 5, 4, 3, 2, 1)
    val yamaPart = listOf(5, 4, 3, 2, 1, 7, 6)
    val idx = date.dayOfWeek.value % 7 // Sunday=0
    fun window(p: Int) = "${fmt(rise + (p - 1) * part)} – ${fmt(rise + p * part)}"
    val midday = (rise + set) / 2
    return PanjikaExtra(
        first = "${fmt(rise - 96)} – ${fmt(rise - 48)}",
        second = "${fmt(midday - 24)} – ${fmt(midday + 24)}",
        third = window(rahuPart[idx]),
        fourth = window(gulikaPart[idx]),
        fifth = window(yamaPart[idx])
    )
}
