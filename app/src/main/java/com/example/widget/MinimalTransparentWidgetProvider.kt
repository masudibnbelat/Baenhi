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
import com.example.domain.prayer.PrayerTimesCalculator
import com.example.utils.NumberUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalDateTime

class MinimalTransparentWidgetProvider : AppWidgetProvider() {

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
                val views = RemoteViews(context.packageName, R.layout.widget_minimal_transparent)

                val (showSeconds, district) = try {
                    runBlocking {
                        val s = AppPreferences(context).userSettingsFlow.first()
                        Pair(s.widgetShowSeconds, s.district)
                    }
                } catch (_: Exception) {
                    Pair(true, "সিরাজগঞ্জ")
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

                // Prayer & Sehri/Iftar snippet
                try {
                    val prayer = PrayerTimesCalculator.calculate(district, LocalDateTime.now())
                    views.setTextViewText(
                        R.id.widget_prayer,
                        "বর্তমান: ${prayer.currentWaktNameBn} | ইফতার: ${prayer.iftarTimeBn} | সেহরি শেষ: ${prayer.sehriTimeBn}"
                    )
                } catch (_: Exception) {}

                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    101,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, MinimalTransparentWidgetProvider::class.java)
                val ids = appWidgetManager.getAppWidgetIds(component)
                for (id in ids) {
                    updateAppWidget(context, appWidgetManager, id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun requestPinWidget(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                val myProvider = ComponentName(context, MinimalTransparentWidgetProvider::class.java)
                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                    val pinnedWidgetCallbackIntent = Intent(context, MinimalTransparentWidgetProvider::class.java)
                    val successCallback = PendingIntent.getBroadcast(
                        context,
                        102,
                        pinnedWidgetCallbackIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    appWidgetManager.requestPinAppWidget(myProvider, null, successCallback)
                }
            }
        }
    }
}
