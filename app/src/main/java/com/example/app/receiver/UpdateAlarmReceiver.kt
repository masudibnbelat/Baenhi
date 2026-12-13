package com.example.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.app.data.update.UpdateManager

/**
 * Fires the periodic GitHub release check in the background.
 * Registered for [ACTION_CHECK_UPDATE] and [Intent.ACTION_BOOT_COMPLETED].
 */
class UpdateAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CHECK_UPDATE = "com.example.app.ACTION_CHECK_UPDATE"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Alarms are cleared on reboot: re-arm them and run one immediate check.
                UpdateManager.scheduleBackgroundChecks(context)
                UpdateManager.checkForUpdates(context, force = true)
            }
            ACTION_CHECK_UPDATE, null -> {
                UpdateManager.scheduleBackgroundChecks(context)
                UpdateManager.checkForUpdates(context, force = true)
            }
        }
    }
}
