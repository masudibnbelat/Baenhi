package com.example.baenhi.presentation.panjika

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import com.example.baenhi.presentation.common.entrance
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.PanjikaData
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.domain.calendar.UpcomingKind
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class PanjikaListKind { TITHI_DAYS, ECLIPSES, PUJA_DIBOSH }

/**
 * Full lists behind the home pills: next Purnima/Amavasya/Ekadashi
 * dates, eclipse schedule, and puja/utsab/dibosh — all computed.
 */
@Composable
fun PanjikaListsDialog(
    kind: PanjikaListKind,
    isBn: Boolean,
    hijriAdjustment: Int,
    // Which merged-page tab the entry point asked for (অমাবস্যা /
    // একাদশী pills must not land on পূর্ণিমা). Null = kind's default.
    // Kept before onDismiss so trailing-lambda callers still compile.
    initialTab: TithiEclipseTab? = null,
    onDismiss: () -> Unit
) {
    // Back fallback registered before any routed page/dialog below:
    // their own animated close wins; this only fires if that handler
    // is absent, and still flips the parent state null (one step).
    androidx.activity.compose.BackHandler { onDismiss() }
    // পূর্ণিমা/অমাবস্যা/একাদশী and গ্রহণ are one merged full page now
    // (2026-12-19): both old entries route into it, on their own tab.
    when (kind) {
        PanjikaListKind.TITHI_DAYS -> {
            MergedTithiEclipsePage(
                isBn = isBn,
                initialTab = initialTab ?: TithiEclipseTab.PURNIMA,
                onDismiss = onDismiss
            )
            return
        }
        PanjikaListKind.ECLIPSES -> {
            MergedTithiEclipsePage(isBn = isBn, initialTab = TithiEclipseTab.ECLIPSE, onDismiss = onDismiss)
            return
        }
        PanjikaListKind.PUJA_DIBOSH -> Unit
    }
    val colors = rememberAppColors()
    val today = remember { LocalDate.now() }
    val title = if (isBn) "কোন দিন কি দিবস" else "Puja & Special Days"
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = title,
        subtitle = if (isBn) "সূর্য-চাঁদের হিসাব থেকে গণনা করা" else "Computed from sun & moon positions",
        // Eclipse list is short: bottom sheet sized to data, no empty
        // bottom (2026-12-18). Long lists stay full screen.
        style = AppDialogStyle.FullScreenPage,
        testTag = "panjika_list_dialog"
    ) {
        when (kind) {
            PanjikaListKind.TITHI_DAYS -> {
                listOf("পূর্ণিমা" to "🌕", "অমাবস্যা" to "🌑", "একাদশী" to "🪷").forEach { (marker, icon) ->
                    Text(
                        text = "$icon $marker",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    PanjikaData.nextTithiDays(today, marker, 12).forEachIndexed { index, day ->
                        // Reference-panjika style block: উপবাস date (Bangla +
                        // weekday + English), নিশিপালন, আরম্ভ হইতে, শেষ পর্যন্ত,
                        // স্থায়িত্ব, days left.
                        val block = PanjikaData.observanceBlockBn(day, today)
                        ListRow(
                            icon = icon,
                            index = index,
                            title = "$icon ${PanjikaData.observanceFor(day).titleBn}",
                            subtitle = block.lineSequence().drop(1).joinToString("\n") +
                                "\nপক্ষ: ${day.pakshaBn}",
                            days = ChronoUnit.DAYS.between(today, day.date).toInt(),
                            isBn = isBn,
                            shareText = block
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
            PanjikaListKind.ECLIPSES -> {
                UpcomingEvents.build(today, hijriAdjustment, daysAhead = 3650)
                    .filter { it.kind == UpcomingKind.ECLIPSE }
                    .forEachIndexed { index, event ->
                        ListRow(
                            icon = "🌑",
                            index = index,
                            title = if (isBn) event.titleBn else event.titleEn,
                            subtitle = "${PanjikaData.formatBanglaDateOrdinal(event.date)}\n" +
                                "${com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.formatDateBn(event.date)}\n" +
                                if (isBn) event.detailBn else event.detailEn,
                            days = ChronoUnit.DAYS.between(today, event.date).toInt(),
                            isBn = isBn,
                            shareText = "${event.titleBn}\n${PanjikaData.formatBanglaDateOrdinal(event.date)}\n" +
                                "${com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.formatDateBn(event.date)}\n${event.detailBn}"
                        )
                    }
            }
            PanjikaListKind.PUJA_DIBOSH -> {
                UpcomingEvents.build(today, hijriAdjustment, daysAhead = 365)
                    .forEachIndexed { index, event ->
                        ListRow(
                            icon = "🪔",
                            index = index,
                            title = if (isBn) event.titleBn else event.titleEn,
                            subtitle = "${PanjikaData.formatBanglaDateOrdinal(event.date)}\n" +
                                "${com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.formatDateBn(event.date)}\n" +
                                if (isBn) event.detailBn else event.detailEn,
                            days = ChronoUnit.DAYS.between(today, event.date).toInt(),
                            isBn = isBn,
                            shareText = "${event.titleBn}\n${PanjikaData.formatBanglaDateOrdinal(event.date)}\n" +
                                "${com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.formatDateBn(event.date)}\n${event.detailBn}"
                        )
                    }
            }
        }
    }
}

@Composable
private fun ListRow(
    title: String, subtitle: String, days: Int, isBn: Boolean,
    icon: String = "🌕", index: Int = 0, shareText: String? = null
) {
    val colors = rememberAppColors()
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(bottom = 10.dp).entrance(index % 8)
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))) {
            Text(
                text = icon,
                fontSize = 84.sp,
                color = colors.textPrimary.copy(alpha = 0.10f),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 20.dp)
            )
            // Responsive: on narrow screens / large font scale the
            // days-left pill stacks under the text instead of squeezing it.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth < 380.dp || LocalDensity.current.fontScale > 1.3f
                val daysPill: @Composable () -> Unit = {
                    Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                        Text(
                            text = when {
                                days == 0 -> if (isBn) "আজ" else "Today"
                                days == 1 -> if (isBn) "আগামীকাল" else "Tomorrow"
                                isBn -> "${NumberUtils.formatNumber(days, true)} দিন পর"
                                else -> "in $days days"
                            },
                            color = colors.primary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryPillBg,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(icon, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, softWrap = true)
                        Text(subtitle, color = colors.textSecondary, fontSize = 13.5.sp, lineHeight = 20.sp, softWrap = true)
                        if (stacked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                daysPill()
                                if (shareText != null) shareButton(shareText, title, isBn, context, colors.primary)
                            }
                        }
                    }
                    if (!stacked) {
                        Spacer(Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            daysPill()
                            if (shareText != null) shareButton(shareText, title, isBn, context, colors.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun shareButton(
    text: String, subject: String, isBn: Boolean,
    context: android.content.Context, tint: Color
) {
    IconButton(
        onClick = {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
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
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
