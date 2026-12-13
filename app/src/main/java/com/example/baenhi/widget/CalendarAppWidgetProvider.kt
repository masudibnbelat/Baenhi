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
import com.example.baenhi.domain.calendar.CalendarConversionEngine
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.baenhi.data.datastore.UserSettings
import java.time.LocalDate

class CalendarAppWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action !in setOf(AppWidgetManager.ACTION_APPWIDGET_UPDATE,
                AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED, AppWidgetManager.ACTION_APPWIDGET_ENABLED,
                AppWidgetManager.ACTION_APPWIDGET_RESTORED,
                Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED)) return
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
                val views = RemoteViews(context.packageName, R.layout.widget_transparent_calendar)
                val showSeconds = settings.widgetShowSeconds
                if (showSeconds) {
                    views.setCharSequence(R.id.widget_text_clock, "setFormat12Hour", "h:mm:ss")
                    views.setCharSequence(R.id.widget_text_clock, "setFormat24Hour", "HH:mm:ss")
                } else {
                    views.setCharSequence(R.id.widget_text_clock, "setFormat12Hour", "h:mm")
                    views.setCharSequence(R.id.widget_text_clock, "setFormat24Hour", "HH:mm")
                }

                val today = LocalDate.now()
                val unified = CalendarConversionEngine.getUnifiedDate(today, settings.hijriAdjustment)

                val bDay = NumberUtils.toBengaliDigits(unified.bangla.day)
                val bYear = NumberUtils.toBengaliDigits(unified.bangla.year)
                val gDayPadded = NumberUtils.toBengaliDigits("%02d".format(unified.gregorian.day))
                val gYear = NumberUtils.toBengaliDigits(unified.gregorian.year)
                val hDay = NumberUtils.toBengaliDigits(unified.hijri.day)
                val hYear = NumberUtils.toBengaliDigits(unified.hijri.year)

                views.setTextViewText(
                    R.id.widget_bangla,
                    "$bDay ${unified.bangla.monthNameBn} $bYear"
                )
                views.setTextViewText(
                    R.id.widget_gregorian,
                    "${unified.dayOfWeekBn}, $gDayPadded ${unified.gregorian.monthNameBn} $gYear"
                )
                views.setTextViewText(
                    R.id.widget_hijri,
                    "$hDay ${unified.hijri.monthNameBn} $hYear হিজরি"
                )

                // Click opens date detail in app directly
                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    putExtra("navigate_to", "date_detail")
                    putExtra("date", today.toString())
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                android.util.Log.e("CalendarWidget", "Error updating widget: ${e.message}", e)
            }
        }

        suspend fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, CalendarAppWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
                if (appWidgetIds.isEmpty()) return
                val settings = AppPreferences(context).userSettingsFlow.first()
                for (id in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, id, settings)
                }
            } catch (e: Exception) {
                android.util.Log.e("CalendarWidget", "Error updating all widgets: ${e.message}", e)
            }
        }

        /**
         * Requests the system to pin the Calendar Widget to the user's home screen on Android 8.0+ (API 26+)
         */
        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val myProvider = ComponentName(context, CalendarAppWidgetProvider::class.java)
                if (appWidgetManager.isRequestPinAppWidgetSupported) {
                    val callbackIntent = Intent(context, CalendarAppWidgetProvider::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    }
                    val successCallback = PendingIntent.getBroadcast(
                        context,
                        0,
                        callbackIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    return appWidgetManager.requestPinAppWidget(myProvider, null, successCallback)
                }
            }
            return false
        }
    }
}
