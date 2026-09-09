package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.datastore.AppPreferences
import com.example.domain.calendar.CalendarConversionEngine
import com.example.utils.NumberUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class CalendarAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateAllWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        updateAllWidgets(context)
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            try {
                val views = RemoteViews(context.packageName, R.layout.widget_transparent_calendar)

                val showSeconds = try {
                    runBlocking { AppPreferences(context).userSettingsFlow.first().widgetShowSeconds }
                } catch (_: Exception) {
                    true
                }

                if (showSeconds) {
                    views.setCharSequence(R.id.widget_text_clock, "setFormat12Hour", "h:mm:ss")
                    views.setCharSequence(R.id.widget_text_clock, "setFormat24Hour", "HH:mm:ss")
                } else {
                    views.setCharSequence(R.id.widget_text_clock, "setFormat12Hour", "h:mm")
                    views.setCharSequence(R.id.widget_text_clock, "setFormat24Hour", "HH:mm")
                }

                val today = LocalDate.now()
                val unified = CalendarConversionEngine.getUnifiedDate(today)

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

        fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, CalendarAppWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
                for (id in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, id)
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
