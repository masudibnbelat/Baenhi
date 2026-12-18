package com.example.baenhi.presentation.panjika

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val today = remember { LocalDate.now() }
    val title = when (kind) {
        PanjikaListKind.TITHI_DAYS -> if (isBn) "পূর্ণিমা, অমাবস্যা, একাদশী" else "Purnima, Amavasya, Ekadashi"
        PanjikaListKind.ECLIPSES -> if (isBn) "গ্রহণের সময়" else "Eclipse Schedule"
        PanjikaListKind.PUJA_DIBOSH -> if (isBn) "কোন দিন কি দিবস" else "Puja & Special Days"
    }
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = title,
        subtitle = if (isBn) "সূর্য-চাঁদের হিসাব থেকে গণনা করা" else "Computed from sun & moon positions",
        // Eclipse list is short: bottom sheet sized to data, no empty
        // bottom (2026-12-18). Long lists stay full screen.
        style = if (kind == PanjikaListKind.ECLIPSES) AppDialogStyle.Centered
                else AppDialogStyle.FullScreenPage,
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
                        ListRow(
                            icon = icon,
                            index = index,
                            title = day.nameBn,
                            subtitle = "${day.date.dayOfMonth}/${day.date.monthValue}/${day.date.year} • ${day.pakshaBn}",
                            days = ChronoUnit.DAYS.between(today, day.date).toInt(),
                            isBn = isBn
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
                            subtitle = "${event.date.dayOfMonth}/${event.date.monthValue}/${event.date.year} • " +
                                if (isBn) event.detailBn else event.detailEn,
                            days = ChronoUnit.DAYS.between(today, event.date).toInt(),
                            isBn = isBn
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
                            subtitle = "${event.date.dayOfMonth}/${event.date.monthValue}/${event.date.year} • " +
                                if (isBn) event.detailBn else event.detailEn,
                            days = ChronoUnit.DAYS.between(today, event.date).toInt(),
                            isBn = isBn
                        )
                    }
            }
        }
    }
}

@Composable
private fun ListRow(title: String, subtitle: String, days: Int, isBn: Boolean, icon: String = "🌕", index: Int = 0) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).entrance(index % 8)
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))) {
            Text(
                text = icon,
                fontSize = 84.sp,
                color = colors.textPrimary.copy(alpha = 0.10f),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 20.dp)
            )
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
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
                Column(Modifier.weight(1f)) {
                    Text(title, color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text(subtitle, color = colors.textSecondary, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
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
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
