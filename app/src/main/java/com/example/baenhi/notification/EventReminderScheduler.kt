package com.example.baenhi.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.baenhi.data.database.AppDatabase
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.receiver.EventReminderReceiver
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Event/task reminders (2026-12-18): one exact alarm per event, fired at
 * event date+time minus the chosen reminder offset. Optimized: no polling,
 * no repeating work — a single AlarmManager alarm per event, rescheduled
 * on boot and on app open, cancelled on edit/delete.
 */
object EventReminderScheduler {

    const val CHANNEL_ID = "event_reminders_channel"
    const val ACTION_FIRE = "com.example.baenhi.action.EVENT_REMINDER"
    const val ACTION_SNOOZE = "com.example.baenhi.action.EVENT_REMINDER_SNOOZE"
    const val EXTRA_ID = "event_id"
    const val EXTRA_TITLE = "event_title"
    const val EXTRA_DESC = "event_desc"
    const val EXTRA_DATE = "event_date"
    const val EXTRA_TIME = "event_time"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ইভেন্ট ও টাস্ক রিমাইন্ডার",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "যোগ করা ইভেন্ট/টাস্কের তারিখ ও সময় অনুযায়ী নোটিফিকেশন"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /** Parse stored time: "HH:mm" (new) or legacy "10:30 AM". */
    fun parseTime(timeString: String): LocalTime? {
        val raw = timeString.trim()
        if (raw.isBlank()) return null
        return try {
            val upper = raw.uppercase()
            val isPm = upper.contains("PM")
            val isAm = upper.contains("AM")
            val digits = upper.replace("AM", "").replace("PM", "").trim()
            val parts = digits.split(":")
            var hour = parts[0].trim().toInt()
            val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
            if (isPm && hour < 12) hour += 12
            if (isAm && hour == 12) hour = 0
            LocalTime.of(hour % 24, minute % 60)
        } catch (_: Exception) {
            null
        }
    }

    fun eventDateTime(event: EventEntity): LocalDateTime? {
        val date = try {
            LocalDate.parse(event.dateString)
        } catch (_: Exception) {
            return null
        }
        val time = parseTime(event.timeString) ?: return null
        return LocalDateTime.of(date, time)
    }

    private fun pendingIntent(context: Context, event: EventEntity, action: String): PendingIntent {
        val intent = Intent(context, EventReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_ID, event.id)
            putExtra(EXTRA_TITLE, event.title)
            putExtra(EXTRA_DESC, event.description)
            putExtra(EXTRA_DATE, event.dateString)
            putExtra(EXTRA_TIME, event.timeString)
        }
        // Request code = event id, so each event owns exactly one alarm.
        return PendingIntent.getBroadcast(
            context,
            (event.id % 100_000).toInt() + 50_000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, event: EventEntity) {
        cancel(context, event.id)
        if (event.reminderMinutesBefore < 0) return
        val target = eventDateTime(event) ?: return
        val now = LocalDateTime.now()
        if (!target.isAfter(now)) return // already past, nothing to remind
        var trigger = target.minusMinutes(event.reminderMinutesBefore.toLong())
        if (!trigger.isAfter(now)) {
            // Reminder moment passed but the event has not: remind right away.
            trigger = now.plusSeconds(5)
        }
        val triggerMillis = trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, event, ACTION_FIRE)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } catch (_: SecurityException) {
            }
        }
    }

    fun snooze(context: Context, event: EventEntity, minutes: Long = 10) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, event, ACTION_FIRE)
        val triggerMillis = System.currentTimeMillis() + minutes * 60_000
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
        }
    }

    fun cancel(context: Context, eventId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, EventReminderReceiver::class.java).apply {
            action = ACTION_FIRE
        }
        val pi = PendingIntent.getBroadcast(
            context,
            (eventId % 100_000).toInt() + 50_000,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    /** Re-arm every future event reminder (boot / app open). */
    suspend fun rescheduleAll(context: Context) {
        createChannel(context)
        val events = try {
            AppDatabase.getInstance(context).eventDao().getAllEventsList()
        } catch (_: Exception) {
            return
        }
        events.forEach { schedule(context, it) }
    }
}
