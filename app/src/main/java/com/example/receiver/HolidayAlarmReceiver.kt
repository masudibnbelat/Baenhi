package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.notification.HolidayNotificationManager

class HolidayAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CHECK_HOLIDAY = "com.example.ACTION_CHECK_HOLIDAY"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                HolidayNotificationManager.scheduleDailyHolidayCheck(context)
                HolidayNotificationManager.checkAndSendHolidayAlerts(context)
            }
            ACTION_CHECK_HOLIDAY,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                HolidayNotificationManager.checkAndSendHolidayAlerts(context)
            }
        }
    }
}
