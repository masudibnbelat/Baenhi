package com.example.baenhi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.baenhi.MainActivity
import com.example.baenhi.R
import com.example.baenhi.data.datastore.AppPreferences
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/** 4×1 dark widget: today's sehri end + iftar for the selected district. */
class SehriIftarWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action !in setOf(
                AppWidgetManager.ACTION_APPWIDGET_UPDATE,
                AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED,
                AppWidgetManager.ACTION_APPWIDGET_ENABLED,
                AppWidgetManager.ACTION_APPWIDGET_RESTORED,
                Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED
            )
        ) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllWidgets(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            settings: UserSettings
        ) {
            try {
                val views = RemoteViews(context.packageName, R.layout.widget_sehri_iftar)
                val prayer = PrayerTimesCalculator.calculate(
                    settings.district, LocalDateTime.now()
                )
                views.setTextViewText(
                    R.id.widget_sehri_title,
                    "আজকের সেহরি ও ইফতার • ${settings.district}"
                )
                views.setTextViewText(R.id.widget_sehri_time, prayer.sehriTimeBn)
                views.setTextViewText(R.id.widget_iftar_time, prayer.iftarTimeBn)
                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                views.setOnClickPendingIntent(
                    R.id.widget_sehri_root,
                    PendingIntent.getActivity(
                        context, 211, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        suspend fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(
                    ComponentName(context, SehriIftarWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return
                val settings = AppPreferences(context).userSettingsFlow.first()
                for (id in ids) updateAppWidget(context, appWidgetManager, id, settings)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun requestPinWidget(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                val provider = ComponentName(context, SehriIftarWidgetProvider::class.java)
                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                    val callback = PendingIntent.getBroadcast(
                        context, 212,
                        Intent(context, SehriIftarWidgetProvider::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    appWidgetManager.requestPinAppWidget(provider, null, callback)
                }
            }
        }
    }
}
