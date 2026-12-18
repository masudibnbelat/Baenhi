package com.example.baenhi.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.baenhi.notification.PrayerNotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            val name = intent.getStringExtra("prayer_name") ?: "নামাজ"
            val time = intent.getStringExtra("prayer_time") ?: ""
            PrayerNotificationScheduler.showPrayerNotification(context, name, time)
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerNotificationScheduler.scheduleNext(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }
}
