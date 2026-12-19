package com.example.baenhi.presentation.panjika

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.WeddingData
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.LocalDateTime

private enum class WeddingCategory(val titleBn: String, val icon: String, val descBn: String) {
    AIBURO(
        "আইবুড়ো ভাত তারিখ", "🍚",
        "বিয়ের আগে অবিবাহিত জীবনের শেষ খাওয়া-দাওয়ার অনুষ্ঠানটি দুই পক্ষেই হয়ে থাকে, তাকেই বলে আইবুড়ো ভাত। " +
            "প্রচলিত নিয়মে বিয়ের ২ দিন আগে ও ১ দিন আগে দুপুরে করা যায় — এখানে দুটো বিকল্পই দেওয়া আছে।"
    ),
    GAYE_HOLUD(
        "গায়ে হলুদ তারিখ", "🌼",
        "গায়ে হলুদ বাঙালি জাতির বহু প্রচলিত উৎসবের একটি, বিয়ে সম্পর্কিত আচার যা বর ও কনে উভয় পক্ষ দ্বারা পালিত হয়। " +
            "প্রচলিত নিয়মে বিয়ের দিন সকালে, অথবা আগের দিনও করা যায়।"
    ),
    BIYE(
        "শুভ বিবাহের তারিখ, লগ্ন", "💍",
        "বিশুদ্ধসিদ্ধান্ত পঞ্জিকা ১৪৩৩ অনুযায়ী শুভ বিবাহের দিন ও লগ্নের সময়। মাস অনুযায়ী নিচের গ্রিড থেকেও দেখা যাবে।"
    )
}

private sealed interface WeddingPage {
    data class Category(val category: WeddingCategory) : WeddingPage
    data class Month(val monthIndex: Int) : WeddingPage
}

/**
 * বিয়ে সম্পর্কীয় section inside the panjika page: category cards,
 * 12-month grid, and শুভ-অশুভ পরামর্শ. Tapping opens a full page
 * (back only, no X) with date cards.
 */
@Composable
fun WeddingSection(today: LocalDate = LocalDate.now(), districtName: String = "ঢাকা") {
    val colors = rememberAppColors()
    var page by remember { mutableStateOf<WeddingPage?>(null) }
    val allPast = WeddingData.DAYS_1433.all { it.date.isBefore(today) }

    // Back fallback for the nested month/category page, registered
    // before that page's AppDialog (so the dialog's own animated close
    // wins) but after the parent panjika sheet's handler (so system
    // back closes only this page, one step, never the whole stack).
    // onDismiss of the page also flips page = null, so reopening any
    // month/category afterwards starts fresh.
    androidx.activity.compose.BackHandler(enabled = page != null) { page = null }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "💍 বিয়ে সম্পর্কীয়",
            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
            color = colors.primary, softWrap = true
        )
        Text(
            "বিশুদ্ধসিদ্ধান্ত পঞ্জিকা ১৪৩৩ অনুযায়ী মোট ${NumberUtils.formatNumber(WeddingData.DAYS_1433.size, true)}টি শুভ বিবাহের দিন। " +
                "জ্যৈষ্ঠ, পৌষ ও চৈত্র মাসে এ বছর বিবাহের শুভ দিন নেই।",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary, softWrap = true
        )
        if (allPast) {
            Text(
                "১৪৩৩ সালের সব শুভ দিন পার হয়ে গেছে। পরের বছরের পঞ্জিকা প্রকাশিত হলে এই তালিকা হালনাগাদ করা হবে।",
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary, softWrap = true
            )
        }

        WeddingCategory.entries.forEach { category ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth().clickable { page = WeddingPage.Category(category) }
            ) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))) {
                    // Big watermark icon in the background; no side icon,
                    // text gets the full card width. Alpha via
                    // graphicsLayer: text-color alpha does not affect
                    // color emoji.
                    Text(
                        category.icon, fontSize = 120.sp,
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.BottomEnd)
                            .offset(x = 20.dp, y = 28.dp)
                            .graphicsLayer(alpha = if (colors.isDark) 0.26f else 0.20f)
                    )
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            category.titleBn, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold, color = colors.primary, softWrap = true
                        )
                        Text(
                            category.descBn, style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary, softWrap = true
                        )
                    }
                    Text("›", fontSize = 24.sp, color = colors.textSecondary)
                }
                }
            }
        }

        Text(
            "বিয়ের তারিখ, সময়, লগ্ন — মাস অনুযায়ী",
            fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary, softWrap = true
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }
            val rows = (12 + cols - 1) / cols
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                modifier = Modifier.fillMaxWidth().height((rows * 132).dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                userScrollEnabled = false
            ) {
                items((1..12).toList()) { monthIndex ->
                    val count = WeddingData.countForMonth(monthIndex)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth().clickable { page = WeddingPage.Month(monthIndex) }
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("💑", fontSize = 30.sp)
                            Text(
                                "${WeddingData.MONTHS_BN[monthIndex - 1]} মাস",
                                fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                                color = colors.primary, softWrap = true
                            )
                            Text(
                                if (count == 0) "শুভ দিন নেই"
                                else "${NumberUtils.formatNumber(count, true)}টি শুভ দিন",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (count == 0) colors.textSecondary else colors.textPrimary,
                                softWrap = true
                            )
                        }
                    }
                }
            }
        }

        WeddingAdvice()
    }

    page?.let { current ->
        val (title, subtitle) = when (current) {
            is WeddingPage.Category -> current.category.titleBn to "বিশুদ্ধসিদ্ধান্ত পঞ্জিকা ১৪৩৩"
            is WeddingPage.Month -> "শুভ বিবাহ দিন ও সময়" to
                "${WeddingData.MONTHS_BN[current.monthIndex - 1]} মাস ১৪৩৩"
        }
        AppDialog(
            visible = true,
            onDismissRequest = { page = null },
            title = title,
            subtitle = subtitle,
            style = AppDialogStyle.FullScreenPage,
            leadingBack = true,
            showCloseButton = false
        ) {
            when (current) {
                is WeddingPage.Category -> when (current.category) {
                    WeddingCategory.BIYE -> WeddingDayCards(
                        days = WeddingData.DAYS_1433, today = today, districtName = districtName
                    )
                    WeddingCategory.GAYE_HOLUD -> DerivedDayCards(
                        today = today, districtName = districtName,
                        derived = WeddingData.DAYS_1433.map { w ->
                            DerivedDay(
                                date = w.date,
                                timeBn = "বিয়ের দিন সকালে (আগের দিনও করা যায়)",
                                relatedBn = "বিয়ে: ${PanjikaData.formatBanglaDateOrdinal(w.date)}",
                                wedding = w
                            )
                        }
                    )
                    WeddingCategory.AIBURO -> DerivedDayCards(
                        today = today, districtName = districtName,
                        derived = WeddingData.DAYS_1433.flatMap { w ->
                            listOf(2, 1).map { before ->
                                DerivedDay(
                                    date = w.date.minusDays(before.toLong()),
                                    timeBn = "দুপুরে (বিয়ের ${NumberUtils.formatNumber(before, true)} দিন আগে)",
                                    relatedBn = "বিয়ে: ${PanjikaData.formatBanglaDateOrdinal(w.date)}",
                                    wedding = w
                                )
                            }
                        }
                    )
                }
                is WeddingPage.Month -> {
                    val days = WeddingData.forMonth(current.monthIndex)
                    if (days.isEmpty()) {
                        Text(
                            "বিশুদ্ধসিদ্ধান্ত পঞ্জিকায় ${WeddingData.MONTHS_BN[current.monthIndex - 1]} ১৪৩৩-এ বিবাহের শুভ দিন নেই।",
                            color = colors.textSecondary, softWrap = true
                        )
                    } else {
                        WeddingDayCards(days = days, today = today, districtName = districtName)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                WeddingData.SOURCE_NOTE_BN,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary, softWrap = true
            )
        }
    }
}

@Composable
private fun WeddingAdvice() {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "শুভ বিবাহে পাত্র-পাত্রী নির্বাচন ও পরামর্শ",
                fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                color = colors.primary, softWrap = true
            )
            listOf(
                "✅ শুভ মাস (১৪৩৩): বৈশাখ, আষাঢ়, শ্রাবণ, ভাদ্র, আশ্বিন, কার্তিক, অগ্রহায়ণ, মাঘ ও ফাল্গুন — এই মাসগুলোতে পঞ্জিকায় বিবাহের শুভ দিন আছে।",
                "🚫 অশুভ/বর্জনীয়: জ্যৈষ্ঠ, পৌষ ও চৈত্র ১৪৩৩-এ পঞ্জিকায় বিবাহের দিন নেই, তাই এই মাসগুলোতে বিয়ের তারিখ না রাখাই ভালো।",
                "🩺 স্বাস্থ্য পরীক্ষা: শুভ বিবাহে পাত্র ও পাত্রী নির্বাচনের পূর্বে থ্যালাসেমিয়া, এইচআইভি/এইডসসহ জিনবাহিত কোনো দূষণ বা রোগ পাত্র বা পাত্রীর শরীরে আছে কিনা তা পরীক্ষা করে নেওয়া একান্তই জরুরি। ভবিষ্যৎ প্রজন্মের সন্তান-সন্ততির স্বাস্থ্য রক্ষা হয় সেদিকে অভিভাবকদের দৃষ্টি দেওয়া অত্যন্ত প্রয়োজন।",
                "🩸 কোষ্ঠী বিচারের সঙ্গে সঙ্গে বিশেষজ্ঞ চিকিৎসক দ্বারা পাত্র-পাত্রীর রক্তের গ্রুপ পরীক্ষা করিয়া চিকিৎসকের পরামর্শানুযায়ী পাত্র-পাত্রীর বিবাহ স্থির করা বাঞ্ছনীয়।",
                "🔭 লগ্ন ও কোষ্ঠী: এখানকার লগ্ন পঞ্জিকার (কলকাতা) সময়; বাংলাদেশে চূড়ান্ত লগ্ন, কোষ্ঠী মেলানো ও শুভ-অশুভ বিচার অভিজ্ঞ পুরোহিত/জ্যোতিষীর সঙ্গে মিলিয়ে নিন।",
                "ℹ️ ${WeddingData.SOURCE_NOTE_BN}"
            ).forEach { line ->
                Text(
                    line, style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary, softWrap = true
                )
            }
        }
    }
}

private data class DerivedDay(
    val date: LocalDate,
    val timeBn: String,
    val relatedBn: String,
    val wedding: WeddingData.WeddingDay
)

@Composable
private fun WeddingDayCards(
    days: List<WeddingData.WeddingDay>,
    today: LocalDate,
    districtName: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        days.forEach { day ->
            WeddingDateCard(
                date = day.date,
                today = today,
                districtName = districtName,
                mainLineBn = "লগ্ন (পঞ্জিকার সময়, কলকাতা): ${day.lagnaTextBn}",
                extraLineBn = "পঞ্জিকায়: ${day.panjikaDayBn} ${day.panjikaMonthBn} ১৪৩৩",
                shareTitleBn = "শুভ বিবাহের তারিখ"
            )
        }
    }
}

@Composable
private fun DerivedDayCards(
    derived: List<DerivedDay>,
    today: LocalDate,
    districtName: String
) {
    val colors = rememberAppColors()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "প্রচলিত নিয়ম অনুযায়ী বিয়ের শুভ তারিখ থেকে হিসাব করা — পঞ্জিকায় আলাদা করে এই তারিখগুলো দেওয়া থাকে না।",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary, softWrap = true
        )
        derived.forEach { item ->
            WeddingDateCard(
                date = item.date,
                today = today,
                districtName = districtName,
                mainLineBn = item.timeBn,
                extraLineBn = item.relatedBn,
                shareTitleBn = "বিয়ে সম্পর্কীয় তারিখ"
            )
        }
    }
}

@Composable
private fun WeddingDateCard(
    date: LocalDate,
    today: LocalDate,
    districtName: String,
    mainLineBn: String,
    extraLineBn: String,
    shareTitleBn: String
) {
    val colors = rememberAppColors()
    val context = LocalContext.current
    var expanded by remember(date) { mutableStateOf(false) }
    val calc = BangladeshSunTithiCalculator
    val daily = remember(date, districtName) { calc.calculateDailyPanjika(date, districtName) }

    val daysDiff = (date.toEpochDay() - today.toEpochDay()).toInt()
    val isPast = daysDiff < 0
    val statusBn = when {
        isPast -> "হয়ে গেছে"
        daysDiff == 0 -> "আজ"
        else -> "${NumberUtils.formatNumber(daysDiff, true)} দিন পর"
    }
    val banglaDateBn = PanjikaData.formatBanglaDateOrdinal(date)
    val englishDateBn = calc.formatDateBn(date)
    val decoration = if (isPast) TextDecoration.LineThrough else null
    val titleColor = if (isPast) colors.textSecondary else colors.primary

    fun intervalText(start: LocalDateTime?, end: LocalDateTime?): String =
        "আরম্ভ: ${start?.let { PanjikaData.formatBanglaDateTimeOrdinal(it) } ?: "—"} হইতে\n" +
            "শেষ: ${end?.let { PanjikaData.formatBanglaDateTimeOrdinal(it) } ?: "—"} পর্যন্ত"

    val shareText = buildString {
        appendLine("💍 $shareTitleBn")
        appendLine(banglaDateBn)
        appendLine(englishDateBn)
        appendLine(mainLineBn)
        appendLine(extraLineBn)
        appendLine("তিথি: ${daily.tithi.nameBn} (${daily.tithi.pakshaBn}), নক্ষত্র: ${daily.nakshatra.nameBn}")
        appendLine("বাংলা ক্যালেন্ডার অ্যাপ থেকে সংগৃহীত")
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                banglaDateBn, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
                color = titleColor, textDecoration = decoration, softWrap = true
            )
            Text(
                englishDateBn, style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary, textDecoration = decoration, softWrap = true
            )
            Text(
                mainLineBn, style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary, textDecoration = decoration, softWrap = true
            )
            Text(
                extraLineBn, style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary, softWrap = true
            )
            Text(
                "তিথি: ${daily.tithi.nameBn} (${daily.tithi.pakshaBn}) • নক্ষত্র: ${daily.nakshatra.nameBn}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary, softWrap = true
            )

            if (expanded) {
                Text(
                    "তারিখ তথ্য", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                    color = colors.primary, softWrap = true
                )
                listOf(
                    "তিথি: ${daily.tithi.nameBn} (${daily.tithi.pakshaBn})\n${intervalText(daily.tithi.start, daily.tithi.end)}",
                    "পক্ষ: ${daily.tithi.pakshaBn}\n${intervalText(daily.tithi.pakshaStart, daily.tithi.pakshaEnd)}",
                    "নক্ষত্র: ${daily.nakshatra.nameBn}\n${intervalText(daily.nakshatra.start, daily.nakshatra.end)}",
                    "যোগ: ${daily.jog.nameBn}\n${intervalText(daily.jog.start, daily.jog.end)}",
                    "করণ: ${daily.koron.nameBn}\n${intervalText(daily.koron.start, daily.koron.end)}"
                ).forEach { line ->
                    Text(
                        line, style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary, softWrap = true
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (expanded) "তথ্য লুকান" else "তারিখ তথ্য", softWrap = true)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = colors.primary) {
                    Text(
                        "⏰ $statusBn", color = colors.onPrimary,
                        fontWeight = FontWeight.Bold, softWrap = true,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, shareTitleBn)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "শেয়ার", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
