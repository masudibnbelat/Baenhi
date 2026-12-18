package com.example.baenhi.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.baenhi.MainActivity
import com.example.baenhi.R
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.BangladeshHolidays
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.receiver.HolidayAlarmReceiver
import java.time.LocalDate
import java.util.Calendar

object HolidayNotificationManager {

    const val CHANNEL_ID = "holiday_notifications_channel"
    private const val CHANNEL_NAME = "ছুটি ও দিবস নোটিফিকেশন"
    private const val CHANNEL_DESC = "জাতীয়, সরকারি ও ধর্মীয় ছুটির পূর্বাহ্নে নোটিফিকেশন অ্যালার্ট"
    private const val NOTIFICATION_ID_TODAY = 1001
    private const val NOTIFICATION_ID_UPCOMING = 1002

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Checks today and upcoming holidays (next 1-3 days) and dispatches rich push notifications
     */
    fun checkAndSendHolidayAlerts(context: Context, forceDemo: Boolean = false) {
        createNotificationChannel(context)

        // Check notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val today = LocalDate.now()
        val banglaToday = BanglaCalendarEngine.fromLocalDate(today)
        val hijriToday = HijriCalendarEngine.fromLocalDate(today)

        val todayHolidays = BangladeshHolidays.getHolidaysForDate(today, banglaToday, hijriToday)
        val tomorrow = today.plusDays(1)
        val banglaTom = BanglaCalendarEngine.fromLocalDate(tomorrow)
        val hijriTom = HijriCalendarEngine.fromLocalDate(tomorrow)
        val tomorrowHolidays = BangladeshHolidays.getHolidaysForDate(tomorrow, banglaTom, hijriTom)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager = NotificationManagerCompat.from(context)
        // Send each alert at most once per day (boot/date-change/app-open
        // checks used to re-send the same notification repeatedly).
        val prefs = context.getSharedPreferences("holiday_notifications", Context.MODE_PRIVATE)
        fun alreadySentToday(id: Int): Boolean =
            prefs.getString("sent_$id", null) == today.toString()
        fun markSent(id: Int) =
            prefs.edit().putString("sent_$id", today.toString()).apply()

        if (todayHolidays.isNotEmpty() && !alreadySentToday(NOTIFICATION_ID_TODAY)) {
            val h = todayHolidays.first()
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("🎉 আজকের ছুটি: ${h.nameBn}")
                .setContentText("আজ ${h.nameBn} উপলক্ষে ছুটি। ক্যালেন্ডারে বিস্তারিত দেখুন।")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("আজ ${today.dayOfMonth}/${today.monthValue}/${today.year} (${banglaToday.day} ${BanglaCalendarEngine.MONTHS_BN[banglaToday.month - 1]}), ${h.nameBn} উপলক্ষে সরকারি ও ধর্মীয় ছুটি। শুভ দিন!")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            try {
                notificationManager.notify(NOTIFICATION_ID_TODAY, builder.build())
                markSent(NOTIFICATION_ID_TODAY)
            } catch (_: SecurityException) {}
        } else if (tomorrowHolidays.isNotEmpty() && !alreadySentToday(NOTIFICATION_ID_UPCOMING)) {
            val h = tomorrowHolidays.first()
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("📢 আগামীকাল ছুটি: ${h.nameBn}")
                .setContentText("আগামীকাল ${h.nameBn} উপলক্ষে ছুটি থাকবে।")
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("আগামীকাল ${h.nameBn} (${if (h.isPublicHoliday) "সরকারি ছুটি" else "ঐচ্ছিক ছুটি"})। আপনার পরিকল্পনা সাজাতে ক্যালেন্ডার ওপেন করুন।")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            try {
                notificationManager.notify(NOTIFICATION_ID_UPCOMING, builder.build())
                markSent(NOTIFICATION_ID_UPCOMING)
            } catch (_: SecurityException) {}
        } else if (forceDemo) {
            // Send demo notification when user clicks test button
            val nextHolidays = BangladeshHolidays.getAllHolidaysForYear(today.year)
                .filter { !it.first.isBefore(today) }
            val nextH = nextHolidays.firstOrNull()

            val text = if (nextH != null) {
                "পরবর্তী ছুটি: ${nextH.second.nameBn} (${nextH.first.dayOfMonth}/${nextH.first.monthValue})"
            } else {
                "ছুটি ও দিবস অ্যালার্ট সক্রিয় আছে! যেকোনো ছুটির আগে আপনাকে জানানো হবে।"
            }

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("🔔 ছুটির নোটিফিকেশন সক্রিয়")
                .setContentText(text)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("পুশ নোটিফিকেশন সফলভাবে কাজ করছে। ক্যালেন্ডারে সমন্বিত জাতীয় ও ধর্মীয় ছুটির পূর্বেই আপনি স্বয়ংক্রিয় অ্যালার্ট পাবেন।")
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            try {
                notificationManager.notify(NOTIFICATION_ID_TODAY, builder.build())
            } catch (_: SecurityException) {}
        }
    }

    /**
     * Schedules daily alarm to check holiday alerts every morning at 7:30 AM
     */
    fun scheduleDailyHolidayCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, HolidayAlarmReceiver::class.java).apply {
            action = HolidayAlarmReceiver.ACTION_CHECK_HOLIDAY
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            }
        } catch (_: SecurityException) {}
    }
}
