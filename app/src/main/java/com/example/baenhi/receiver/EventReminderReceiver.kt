package com.example.baenhi.receiver

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.baenhi.MainActivity
import com.example.baenhi.R
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.notification.EventReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Fires event/task reminder notifications; also re-arms alarms after reboot. */
class EventReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        EventReminderScheduler.rescheduleAll(context.applicationContext)
                    } finally {
                        pending.finish()
                    }
                }
            }
            EventReminderScheduler.ACTION_SNOOZE -> {
                val event = eventFrom(intent)
                NotificationManagerCompat.from(context).cancel(notificationId(event.id))
                EventReminderScheduler.snooze(context, event, minutes = 10)
            }
            EventReminderScheduler.ACTION_FIRE -> showNotification(context, intent)
        }
    }

    private fun notificationId(eventId: Long): Int = (eventId % 100_000).toInt() + 60_000

    private fun eventFrom(intent: Intent): EventEntity = EventEntity(
        id = intent.getLongExtra(EventReminderScheduler.EXTRA_ID, 0),
        dateString = intent.getStringExtra(EventReminderScheduler.EXTRA_DATE) ?: "",
        title = intent.getStringExtra(EventReminderScheduler.EXTRA_TITLE) ?: "",
        description = intent.getStringExtra(EventReminderScheduler.EXTRA_DESC) ?: "",
        timeString = intent.getStringExtra(EventReminderScheduler.EXTRA_TIME) ?: ""
    )

    private fun showNotification(context: Context, intent: Intent) {
        EventReminderScheduler.createChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val event = eventFrom(intent)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentPi = PendingIntent.getActivity(
            context, notificationId(event.id), openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = Intent(context, EventReminderReceiver::class.java).apply {
            action = EventReminderScheduler.ACTION_SNOOZE
            putExtra(EventReminderScheduler.EXTRA_ID, event.id)
            putExtra(EventReminderScheduler.EXTRA_TITLE, event.title)
            putExtra(EventReminderScheduler.EXTRA_DESC, event.description)
            putExtra(EventReminderScheduler.EXTRA_DATE, event.dateString)
            putExtra(EventReminderScheduler.EXTRA_TIME, event.timeString)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context, notificationId(event.id) + 100_000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeText = EventReminderScheduler.parseTime(event.timeString)?.let { t ->
            val period = when (t.hour) {
                in 4..5 -> "ভোর"
                in 6..11 -> "সকাল"
                in 12..15 -> "দুপুর"
                in 16..17 -> "বিকাল"
                in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
            "$period $h12:${"%02d".format(t.minute)}"
        } ?: event.timeString

        val body = buildString {
            append("⏰ $timeText")
            if (event.description.isNotBlank()) append("\n${event.description}")
        }

        val notification = NotificationCompat.Builder(context, EventReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🔔 ${event.title}")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPi)
            .setAutoCancel(true)
            .addAction(0, "১০ মিনিট পরে মনে করাও", snoozePi)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId(event.id), notification)
        } catch (_: SecurityException) {
        }
    }
}
