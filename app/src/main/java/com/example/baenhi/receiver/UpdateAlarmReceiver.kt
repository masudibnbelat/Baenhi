package com.example.baenhi.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.baenhi.data.update.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires the periodic GitHub release check in the background.
 * Registered for [ACTION_CHECK_UPDATE] and [Intent.ACTION_BOOT_COMPLETED].
 */
class UpdateAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CHECK_UPDATE = "com.example.baenhi.ACTION_CHECK_UPDATE"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == "com.example.baenhi.ACTION_INSTALL_STATUS") {
            val status = intent.getIntExtra(
                android.content.pm.PackageInstaller.EXTRA_STATUS, -1
            )
            if (status == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
                val confirm = if (android.os.Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent
                }
                confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (confirm != null) runCatching { context.startActivity(confirm) }
            }
            return
        }
        // Alarms are cleared on reboot, so both paths re-arm + check now.
        UpdateManager.scheduleBackgroundChecks(context)
        if (!UpdateManager.isAutoUpdateEnabled(context)) return
        // goAsync keeps the process alive until the check AND the background
        // APK download finish; without it Android could kill us mid-download.
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                UpdateManager.checkForUpdatesAndWait(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }
}
