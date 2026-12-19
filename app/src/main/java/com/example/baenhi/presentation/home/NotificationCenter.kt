package com.example.baenhi.presentation.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.UpcomingEvent
import com.example.baenhi.domain.calendar.UpcomingEvents
import com.example.baenhi.domain.calendar.UpcomingKind
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay

/**
 * Bell with a pulsing badge counting events in the next 7 days.
 * [onHero] renders it for the gradient hero header: translucent
 * on-hero circle with an on-hero icon instead of the pill colours.
 */
@Composable
fun NotificationBell(badgeCount: Int, onHero: Boolean = false, onClick: () -> Unit) {
    val colors = rememberAppColors()
    val transition = rememberInfiniteTransition(label = "bellPulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (badgeCount > 0) 1.18f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "badgeScale"
    )
    val swing by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "bellSwing"
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (onHero) colors.onHeroPrimary.copy(alpha = 0.22f)
                else colors.primaryPillBg
            )
            .clickable { onClick() }
            .testTag("btn_notifications"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Notifications,
            contentDescription = "Notifications",
            tint = if (onHero) colors.onHeroPrimary else colors.primary,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = if (badgeCount > 0) swing else 0f }
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (onHero) colors.onHeroPrimary else colors.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.coerceAtMost(9).toString(),
                    color = if (onHero) colors.accentDeep else colors.onPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun NotificationCenterDialog(
    isBn: Boolean,
    district: String,
    hijriAdjustment: Int,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    val today = remember { LocalDate.now() }
    val events = remember(today, hijriAdjustment) {
        UpcomingEvents.build(today, hijriAdjustment, daysAhead = 0).filter { it.date == today }
    }

    // Live sehri/iftar countdown, ticking every 30 seconds.
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }
    val countdown = remember(now, district) { sehriIftarCountdown(district, now, isBn) }

    // Back fallback registered before AppDialog: the dialog's own
    // animated close wins; this only fires if that handler is absent,
    // and still flips the parent's showNotifications to false.
    androidx.activity.compose.BackHandler { onDismiss() }
    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "নোটিফিকেশন" else "Notifications",
        subtitle = if (isBn) "আজকের নোটিশ — প্রতিদিন নতুন, ২৪ ঘণ্টা পর চলে যায়" else "Today's notices — fresh daily, gone after 24 hours",
        style = AppDialogStyle.FullScreenPage,
        testTag = "notification_center"
    ) {
        // Sehri / iftar countdown card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.primaryPillBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = countdown.first,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = countdown.second,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
        Spacer(Modifier.size(6.dp))

        if (events.isEmpty()) {
            Text(
                text = if (isBn) "আজ বিশেষ কোনো ছুটি, পূজা বা দিবস নেই।" else "No holiday, puja or special day today.",
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        events.forEach { event ->
            EventRow(event, today, isBn)
        }
    }
}

@Composable
private fun EventRow(event: UpcomingEvent, today: LocalDate, isBn: Boolean) {
    val colors = rememberAppColors()
    val days = ChronoUnit.DAYS.between(today, event.date).toInt()
    val whenText = when {
        days == 0 -> if (isBn) "আজ" else "Today"
        days == 1 -> if (isBn) "আগামীকাল" else "Tomorrow"
        else -> if (isBn) "${NumberUtils.formatNumber(days, true)} দিন পর" else "in $days days"
    }
    val icon = when (event.kind) {
        UpcomingKind.PUJA -> "🪔"
        UpcomingKind.NAFAL_ROJA -> "🌙"
        UpcomingKind.ECLIPSE -> "🌑"
        UpcomingKind.ISLAMIC -> "🕌"
        UpcomingKind.HOLIDAY -> "🎉"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isBn) event.titleBn else event.titleEn,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
                val detail = if (isBn) event.detailBn else event.detailEn
                if (detail.isNotBlank()) {
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
                Text(
                    text = if (isBn)
                        "${NumberUtils.formatNumber(event.date.dayOfMonth, true)}/${NumberUtils.formatNumber(event.date.monthValue, true)}/${NumberUtils.formatNumber(event.date.year, true)}"
                    else "${event.date.dayOfMonth}/${event.date.monthValue}/${event.date.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Surface(shape = RoundedCornerShape(50), color = colors.primaryPillBg) {
                Text(
                    text = whenText,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
    Spacer(Modifier.size(8.dp))
}

/** "ইফতারের আর ২ ঘণ্টা ১০ মিনিট বাকি" style live countdown. */
private fun sehriIftarCountdown(district: String, now: LocalDateTime, isBn: Boolean): Pair<String, String> {
    val calc = PrayerTimesCalculator.calculate(district, now)
    val fajr = calc.prayerList.firstOrNull { it.nameEn == "Fajr" }?.startDateTime
    val maghrib = calc.prayerList.firstOrNull { it.nameEn == "Maghrib" }?.startDateTime
    fun fmt(duration: Duration): String {
        val h = duration.toHours()
        val m = duration.toMinutes() % 60
        return if (isBn)
            "${NumberUtils.formatNumber(h.toInt(), true)} ঘণ্টা ${NumberUtils.formatNumber(m.toInt(), true)} মিনিট"
        else "$h hrs $m mins"
    }
    return when {
        fajr != null && now.isBefore(fajr.minusMinutes(5)) -> {
            val sehriEnd = fajr.minusMinutes(5)
            (if (isBn) "সেহরির শেষ সময়ের আর ${fmt(Duration.between(now, sehriEnd))} বাকি"
             else "Sehri ends in ${fmt(Duration.between(now, sehriEnd))}") to
                (if (isBn) "সেহরি শেষ: ${calc.sehriTimeBn} • ইফতার: ${calc.iftarTimeBn}"
                 else "Sehri ends ${calc.sehriTimeBn} • Iftar ${calc.iftarTimeBn}")
        }
        maghrib != null && now.isBefore(maghrib) -> {
            (if (isBn) "ইফতারের আর ${fmt(Duration.between(now, maghrib))} বাকি"
             else "Iftar in ${fmt(Duration.between(now, maghrib))}") to
                (if (isBn) "আজকের ইফতার: ${calc.iftarTimeBn} • সেহরি শেষ ছিল: ${calc.sehriTimeBn}"
                 else "Today's iftar ${calc.iftarTimeBn} • Sehri ended ${calc.sehriTimeBn}")
        }
        else -> {
            val tomorrow = PrayerTimesCalculator.calculate(district, now.plusDays(1))
            (if (isBn) "আজকের ইফতার হয়ে গেছে" else "Today's iftar is done") to
                (if (isBn) "আগামীকাল সেহরি শেষ: ${tomorrow.sehriTimeBn} • ইফতার: ${tomorrow.iftarTimeBn}"
                 else "Tomorrow sehri ends ${tomorrow.sehriTimeBn} • iftar ${tomorrow.iftarTimeBn}")
        }
    }
}
