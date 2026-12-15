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
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * "আজ এক নজরে" — a small, glanceable widget:
 * next prayer + how long is left + today's Bangla date.
 *
 * Everything comes from the local calculation engines, so the widget is fully
 * offline (requirement: the app must work without internet).
 */
class NextPrayerWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action !in setOf(
                AppWidgetManager.ACTION_APPWIDGET_UPDATE,
                AppWidgetManager.ACTION_APPWIDGET_ENABLED,
                AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED,
                AppWidgetManager.ACTION_APPWIDGET_RESTORED,
                Intent.ACTION_DATE_CHANGED,
                Intent.ACTION_TIME_CHANGED,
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
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, NextPrayerWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val settings = AppPreferences(context).userSettingsFlow.first()
                ids.forEach { id -> render(context, manager, id, settings) }
            }
        }

        private fun render(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            settings: UserSettings
        ) {
            try {
                val views = RemoteViews(context.packageName, R.layout.widget_next_prayer)
                val now = LocalDateTime.now()
                val prayer = PrayerTimesCalculator.calculate(settings.district, now)

                views.setTextViewText(R.id.np_next_name, "পরবর্তী: ${prayer.nextWaktNameBn}")
                views.setTextViewText(R.id.np_countdown, prayer.remainingTimeFormatted)
                views.setTextViewText(R.id.np_current, "চলমান: ${prayer.currentWaktNameBn}")

                val unified = CalendarConversionEngine.getUnifiedDate(LocalDate.now(), settings.hijriAdjustment)
                views.setTextViewText(
                    R.id.np_date,
                    "${NumberUtils.toBengaliDigits(unified.bangla.day)} ${unified.bangla.monthNameBn} " +
                        "${NumberUtils.toBengaliDigits(unified.bangla.year)} বঙ্গাব্দ · " +
                        "${NumberUtils.toBengaliDigits(unified.hijri.day)} ${unified.hijri.monthNameBn} হিজরি"
                )

                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    putExtra("navigate_to", "prayer")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    902,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.np_root, pendingIntent)

                manager.updateAppWidget(widgetId, views)
            } catch (_: Exception) {
                // A widget must never crash the app.
            }
        }

        fun requestPinWidget(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                val provider = ComponentName(context, NextPrayerWidgetProvider::class.java)
                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                    val callback = PendingIntent.getBroadcast(
                        context, 903,
                        Intent(context, NextPrayerWidgetProvider::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    appWidgetManager.requestPinAppWidget(provider, null, callback)
                }
            }
        }
    }
}
