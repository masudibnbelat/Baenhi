package com.example.baenhi.presentation.panjika

import androidx.compose.foundation.layout.Arrangement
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
        PanjikaListKind.PUJA_DIBOSH -> if (isBn) "কোন দিনে কি পূজা, দিবস" else "Puja & Special Days"
    }
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = title,
        subtitle = if (isBn) "সূর্য-চাঁদের হিসাব থেকে গণনা করা" else "Computed from sun & moon positions",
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
                    PanjikaData.nextTithiDays(today, marker, 12).forEach { day ->
                        ListRow(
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
                UpcomingEvents.build(today, hijriAdjustment, daysAhead = 730)
                    .filter { it.kind == UpcomingKind.ECLIPSE }
                    .forEach { event ->
                        ListRow(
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
                    .forEach { event ->
                        ListRow(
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
private fun ListRow(title: String, subtitle: String, days: Int, isBn: Boolean) {
    val colors = rememberAppColors()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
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
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
