package com.example.baenhi.presentation.panjika

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.ModalBackHandler
import java.time.LocalDate

data class PanjikaViewData(
    val tithiBn: String,
    val tithiPakshaBn: String,
    val nakshatraBn: String,
    val yogaBn: String,
    val karanaBn: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val sunSignBn: String,
    val moonSignBn: String,
    val amritaYogaBn: String,
    val rahuKalamBn: String,
    val dikShulBn: String
)

@Composable
fun PanjikaDetailDialog(
    date: LocalDate = LocalDate.now(),
    districtName: String = "ঢাকা",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    val colors = rememberAppColors()
    val isDark = colors.isDark

    val panjika = remember(date, districtName) {
        val daily = BangladeshSunTithiCalculator.calculateDailyPanjika(date, districtName)
        val dikShul = when (date.dayOfWeek) {
            java.time.DayOfWeek.SUNDAY -> "পশ্চিম দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.MONDAY -> "পূর্ব দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.TUESDAY -> "উত্তর দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.WEDNESDAY -> "উত্তর দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.THURSDAY -> "দক্ষিণ দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.FRIDAY -> "পশ্চিম দিক (যাত্রায় বর্জনীয়)"
            java.time.DayOfWeek.SATURDAY -> "পূর্ব দিক (যাত্রায় বর্জনীয়)"
            else -> "পূর্ব দিক"
        }
        PanjikaViewData(
            tithiBn = daily.tithi.nameBn,
            tithiPakshaBn = daily.tithi.pakshaBn,
            nakshatraBn = daily.nakshatra.nameBn,
            yogaBn = daily.jog.nameBn,
            karanaBn = daily.koron.nameBn,
            sunriseTime = daily.sunTimes.sunriseTime,
            sunsetTime = daily.sunTimes.sunsetTime,
            sunSignBn = daily.sunSignBn,
            moonSignBn = daily.moonSignBn,
            amritaYogaBn = daily.shubhTimeBn,
            rahuKalamBn = daily.ashubhTimeBn,
            dikShulBn = dikShul
        )
    }
    val bangla = remember(date) {
        BanglaCalendarEngine.fromLocalDate(date)
    }

    // Formatted text for clipboard copy
    val formattedPanjikaText = remember(panjika, bangla, date) {
        buildString {
            appendLine("═════════════════════════════")
            appendLine("📜 আজকের খাঁটি বাংলা পঞ্জিকা")
            appendLine("═════════════════════════════")
            appendLine("📅 ইংরেজি তারিখ: ${date.dayOfMonth}/${date.monthValue}/${date.year}")
            appendLine("🇧🇩 বঙ্গাব্দ: ${NumberUtils.formatNumber(bangla.day, true)} ${BanglaCalendarEngine.MONTHS_BN[bangla.month - 1]} ${NumberUtils.formatNumber(bangla.year, true)}")
            appendLine("🌿 ঋতু: ${bangla.seasonBn}")
            appendLine("-----------------------------")
            appendLine("🌕 তিথি: ${panjika.tithiBn} (${panjika.tithiPakshaBn})")
            appendLine("⭐ নক্ষত্র: ${panjika.nakshatraBn}")
            appendLine("🧘 যোগ: ${panjika.yogaBn}")
            appendLine("⚡ করণ: ${panjika.karanaBn}")
            appendLine("🌅 সূর্যোদয়: ${panjika.sunriseTime} | 🌇 সূর্যাস্ত: ${panjika.sunsetTime}")
            appendLine("☀️ সূর্য রাশি: ${panjika.sunSignBn} | 🌙 চন্দ্র রাশি: ${panjika.moonSignBn}")
            appendLine("✨ অমৃতযোগ/শুভ সময়: ${panjika.amritaYogaBn}")
            appendLine("⚠️ রাহুকাল (বর্জনীয়): ${panjika.rahuKalamBn}")
            appendLine("🧭 দিকশূল: ${panjika.dikShulBn}")
            appendLine("═════════════════════════════")
            appendLine("বাংলা ক্যালেন্ডার অ্যাপ থেকে সংগৃহীত")
        }
    }

    BottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
        heightFraction = 1f
    ) {
        ModalBackHandler(onDismiss)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("panjika_detail_dialog"),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                ModalHeader(
                    showClose = false,
                    title = if (isBn) "বিশুদ্ধ বাংলা পঞ্জিকা" else "Bangla Panjika",
                    subtitle = "${NumberUtils.formatNumber(bangla.day, true)} ${BanglaCalendarEngine.MONTHS_BN[bangla.month - 1]} ${NumberUtils.formatNumber(bangla.year, true)} বঙ্গাব্দ • $districtName",
                    onDismiss = onDismiss
                )

                // Scrollable Panjika Content
                Column(
                    modifier = Modifier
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
                    // Action Bar: Copy Button & Share Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Panjika Details", formattedPanjikaText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "সম্পূর্ণ পঞ্জিকা কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_copy_panjika")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "পঞ্জিকা কপি করুন" else "Copy Panjika", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    PanjikaSection(
                        title = if (isBn) "তিথি, পক্ষ ও নক্ষত্র বিবরণ" else "Tithi, Paksha & Nakshatra",
                        watermark = "🌕"
                    ) {

                            PanjikaRowItem(if (isBn) "তিথি" else "Tithi", "${panjika.tithiBn} (${panjika.tithiPakshaBn})")
                            PanjikaRowItem(if (isBn) "নক্ষত্র" else "Nakshatra", panjika.nakshatraBn)
                            PanjikaRowItem(if (isBn) "যোগ" else "Yoga", panjika.yogaBn)
                            PanjikaRowItem(if (isBn) "করণ" else "Karana", panjika.karanaBn)
                            PanjikaRowItem(if (isBn) "ঋতু" else "Season", "${bangla.seasonBn} কাল")
                    }

                    PanjikaSection(
                        title = if (isBn) "সূর্যোদয়, সূর্যাস্ত ও রাশি" else "Sunrise, Sunset & Signs",
                        watermark = "🌅"
                    ) {

                            PanjikaRowItem(if (isBn) "সূর্যোদয়" else "Sunrise", panjika.sunriseTime)
                            PanjikaRowItem(if (isBn) "সূর্যাস্ত" else "Sunset", panjika.sunsetTime)
                            PanjikaRowItem(if (isBn) "সূর্য রাশি" else "Sun sign", panjika.sunSignBn)
                            PanjikaRowItem(if (isBn) "চন্দ্র রাশি" else "Moon sign", panjika.moonSignBn)
                    }

                    PanjikaSection(
                        title = if (isBn) "শুভ মুহূর্ত ও বর্জনীয় কাল" else "Auspicious & Avoid Times",
                        watermark = "✨"
                    ) {

                            PanjikaRowItem(if (isBn) "✨ অমৃতযোগ/শুভ সময়" else "✨ Amrita Yoga (auspicious)", panjika.amritaYogaBn)
                            PanjikaRowItem(if (isBn) "⚠️ রাহুকাল (বর্জনীয়)" else "⚠️ Rahu Kalam (avoid)", panjika.rahuKalamBn)
                            PanjikaRowItem(if (isBn) "🧭 দিকশূল" else "🧭 Dikshul", panjika.dikShulBn)
                    }

                    // Card 4: আরও তথ্য — মুহূর্ত, দিনের দৈর্ঘ্য, আসন্ন পার্বণ
                    run {
                        val daily = remember(date, districtName) {
                            BangladeshSunTithiCalculator.calculateDailyPanjika(date, districtName)
                        }
                        val extra = remember(daily, date) { panjikaExtraTimes(daily.sunTimes.sunriseEn, daily.sunTimes.sunsetEn, date) }
                        val upcoming = remember(date) {
                            com.example.baenhi.domain.calendar.UpcomingEvents.build(date, 0, daysAhead = 365)
                        }
                        PanjikaSection(
                            title = if (isBn) "আরও পঞ্জিকা তথ্য" else "More Panjika Info",
                            watermark = "🔮"
                        ) {
                                PanjikaRowItem(if (isBn) "দিনের দৈর্ঘ্য" else "Day length",
                                    if (isBn) daily.sunTimes.dayDurationBn else daily.sunTimes.dayDurationEn)
                                PanjikaRowItem(if (isBn) "চাঁদের অবস্থা" else "Moon phase",
                                    "${daily.tithi.moonPhaseIcon} ${daily.tithi.nameBn}")
                                PanjikaRowItem(if (isBn) "ব্রহ্ম মুহূর্ত" else "Brahma Muhurta", extra.first)
                                PanjikaRowItem(if (isBn) "অভিজিৎ মুহূর্ত" else "Abhijit Muhurta", extra.second)
                                PanjikaRowItem(if (isBn) "রাহুকাল (হিসাবি)" else "Rahu Kalam (computed)", extra.third)
                                PanjikaRowItem(if (isBn) "গুলিক কাল" else "Gulika Kalam", extra.fourth)
                                PanjikaRowItem(if (isBn) "যমগণ্ড" else "Yamaganda", extra.fifth)
                                val windows = remember(date, districtName) {
                                    com.example.baenhi.domain.calendar.PanjikaData.dayWindows(date, districtName)
                                }
                                val moon = remember(date, districtName) {
                                    com.example.baenhi.domain.calendar.PanjikaData.moonTimes(date, districtName)
                                }
                                PanjikaRowItem(if (isBn) "অমৃতযোগ" else "Amrita Yoga", windows.amritaYoga)
                                PanjikaRowItem(if (isBn) "মাহেন্দ্রযোগ" else "Mahendra Yoga", windows.mahendraYoga)
                                PanjikaRowItem(if (isBn) "বারবেলা" else "Bar-bela", windows.barBela)
                                PanjikaRowItem(if (isBn) "কালবেলা" else "Kal-bela", windows.kalBela)
                                PanjikaRowItem(if (isBn) "কালরাত্রি" else "Kal-ratri", windows.kalRatri)
                                PanjikaRowItem(if (isBn) "চন্দ্রোদয় (আনুমানিক)" else "Moonrise (approx.)", moon.first)
                                PanjikaRowItem(if (isBn) "চন্দ্রাস্ত (আনুমানিক)" else "Moonset (approx.)", moon.second)
                                upcoming.firstOrNull {
                                    it.kind == com.example.baenhi.domain.calendar.UpcomingKind.PUJA
                                }?.let { puja ->
                                    PanjikaRowItem(if (isBn) "এরপরের পূজা/পার্বণ" else "Next puja/parbon",
                                        "${if (isBn) puja.titleBn else puja.titleEn} — ${puja.date.dayOfMonth}/${puja.date.monthValue}/${puja.date.year}")
                                }
                                upcoming.firstOrNull {
                                    it.kind == com.example.baenhi.domain.calendar.UpcomingKind.ECLIPSE
                                }?.let { eclipse ->
                                    PanjikaRowItem(if (isBn) "এরপরের গ্রহণ" else "Next eclipse",
                                        "${if (isBn) eclipse.titleBn else eclipse.titleEn} — ${eclipse.date.dayOfMonth}/${eclipse.date.monthValue}/${eclipse.date.year} (${if (isBn) eclipse.detailBn else eclipse.detailEn})")
                                }
                        }
                    }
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
        // Label above value, compact: long values wrap under the label
        // instead of squeezing it out and stretching the card.
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
    }
}
