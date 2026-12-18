package com.example.baenhi.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.baenhi.notification.HolidayNotificationManager

class HolidayAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CHECK_HOLIDAY = "com.example.baenhi.ACTION_CHECK_HOLIDAY"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                HolidayNotificationManager.scheduleDailyHolidayCheck(context)
                HolidayNotificationManager.checkAndSendHolidayAlerts(context)
            }
            ACTION_CHECK_HOLIDAY -> {
                HolidayNotificationManager.checkAndSendHolidayAlerts(context)
                // One-shot exact alarm chain: arm tomorrow's 7:30 check.
                HolidayNotificationManager.scheduleDailyHolidayCheck(context)
            }
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                // Clock moved: re-arm the 7:30 alarm for the new time and
                // re-check today's holiday (widgets refresh via their own
                // DATE_CHANGED receivers, so the date rolls over at midnight).
                HolidayNotificationManager.scheduleDailyHolidayCheck(context)
                HolidayNotificationManager.checkAndSendHolidayAlerts(context)
            }
        }
    }
}
