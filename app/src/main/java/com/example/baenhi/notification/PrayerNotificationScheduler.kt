package com.example.baenhi.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.baenhi.MainActivity
import com.example.baenhi.R
import com.example.baenhi.data.datastore.AppPreferences
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.receiver.PrayerAlarmReceiver
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Prayer-time notifications (added 2026-12-18 audit: none existed).
 * One exact alarm for the next prayer; each firing schedules the next.
 */
object PrayerNotificationScheduler {

    const val CHANNEL_ID = "prayer_notifications_channel"
    private const val REQUEST_CODE = 3001
    private const val NOTIFICATION_ID = 3002

    suspend fun scheduleNext(context: Context) {
        val district = try {
            AppPreferences(context).userSettingsFlow.first().district
        } catch (e: Exception) {
            "ঢাকা"
        }
        val now = LocalDateTime.now()
        val today = PrayerTimesCalculator.calculate(district, now)
        val next = today.prayerList.firstOrNull { it.startDateTime.isAfter(now) }
            ?: PrayerTimesCalculator.calculate(district, now.plusDays(1))
                .prayerList.first()
        val triggerMillis = next.startDateTime
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra("prayer_name", next.nameBn)
            putExtra("prayer_time", next.startTimeStr)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent
                )
            }
        } catch (_: SecurityException) {
        }
    }

    fun showPrayerNotification(context: Context, nameBn: String, timeStr: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID, "নামাজের সময়", NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "প্রতিটি ওয়াক্ত শুরুর সময় জানানো হয়" }
            )
        }
        val openIntent = PendingIntent.getActivity(
            context, NOTIFICATION_ID,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🕌 $nameBn-এর ওয়াক্ত শুরু")
            .setContentText("সময়: $timeStr")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
