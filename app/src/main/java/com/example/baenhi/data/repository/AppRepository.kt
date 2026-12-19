package com.example.baenhi.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.baenhi.data.database.AppDatabase
import com.example.baenhi.data.database.CalculationHistoryEntity
import com.example.baenhi.data.database.CaltapeEntity
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.data.datastore.AppPreferences
import com.example.baenhi.data.datastore.UserSettings
import kotlinx.coroutines.flow.Flow

class AppRepository(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.getInstance(context)
    private val eventDao = database.eventDao()
    private val caltapeDao = database.caltapeDao()
    private val calcHistoryDao = database.calculationHistoryDao()
    private val preferences = AppPreferences(context)

    // User settings
    val userSettings: Flow<UserSettings> = preferences.userSettingsFlow

    suspend fun setThemeMode(mode: String) = preferences.setThemeMode(mode)
    suspend fun setThemeAccent(accent: String) = preferences.setThemeAccent(accent)
    suspend fun setLogoVariant(variant: String) = preferences.setLogoVariant(variant)
    suspend fun setBengaliNumerals(enabled: Boolean) = preferences.setBengaliNumerals(enabled)
    suspend fun setFirstDayOfWeek(day: String) = preferences.setFirstDayOfWeek(day)
    suspend fun setHijriAdjustment(adjustment: Int) = preferences.setHijriAdjustment(adjustment)
    suspend fun setShowHolidays(show: Boolean) = preferences.setShowHolidays(show)
    suspend fun setHapticFeedback(enabled: Boolean) = preferences.setHapticFeedback(enabled)
    suspend fun setDecimalPrecision(precision: Int) = preferences.setDecimalPrecision(precision)
    suspend fun setSaveHistory(save: Boolean) = preferences.setSaveHistory(save)
    suspend fun setOfflineMode(enabled: Boolean) = preferences.setOfflineMode(enabled)
    suspend fun setAngleMode(mode: String) = preferences.setAngleMode(mode)
    suspend fun setWidgetSettings(
        transparency: Int,
        textColor: String,
        showBangla: Boolean,
        showHijri: Boolean,
        showGregorian: Boolean,
        showSeconds: Boolean = true
    ) = preferences.setWidgetSettings(transparency, textColor, showBangla, showHijri, showGregorian, showSeconds)
    suspend fun setWidgetShowSeconds(show: Boolean) = preferences.setWidgetShowSeconds(show)
    suspend fun setDistrict(district: String) {
        preferences.setDistrict(district)
        // Prayer alarm must follow the new district's times.
        com.example.baenhi.notification.PrayerNotificationScheduler.scheduleNext(appContext)
    }
    suspend fun setSelectedReligion(religion: String) = preferences.setSelectedReligion(religion)
    suspend fun setAppLanguage(lang: String) = preferences.setAppLanguage(lang)
    suspend fun setAppFont(font: String) = preferences.setAppFont(font)

    // Events
    fun getEventsForDate(date: String): Flow<List<EventEntity>> = eventDao.getEventsForDate(date)
    fun getAllEvents(): Flow<List<EventEntity>> = eventDao.getAllEvents()
    suspend fun getAllEventsList(): List<EventEntity> = eventDao.getAllEventsList()
    fun getDatesWithEvents(): Flow<List<String>> = eventDao.getDatesWithEvents()
    suspend fun insertEvent(event: EventEntity): Long {
        val id = eventDao.insertEvent(event)
        com.example.baenhi.notification.EventReminderScheduler
            .schedule(appContext, event.copy(id = id))
        return id
    }

    suspend fun updateEvent(event: EventEntity) {
        eventDao.updateEvent(event)
        com.example.baenhi.notification.EventReminderScheduler.schedule(appContext, event)
    }

    suspend fun deleteEvent(event: EventEntity) {
        com.example.baenhi.notification.EventReminderScheduler.cancel(appContext, event.id)
        eventDao.deleteEvent(event)
    }

    suspend fun deleteEventById(id: Long) {
        com.example.baenhi.notification.EventReminderScheduler.cancel(appContext, id)
        eventDao.deleteEventById(id)
    }

    suspend fun clearAllEvents() {
        eventDao.getAllEventsList().forEach {
            com.example.baenhi.notification.EventReminderScheduler.cancel(appContext, it.id)
        }
        eventDao.clearAllEvents()
    }

    // Caltape
    fun getAllTapeItems(): Flow<List<CaltapeEntity>> = caltapeDao.getAllTapeItems()
    suspend fun getAllTapeItemsList(): List<CaltapeEntity> = caltapeDao.getAllTapeItemsList()
    suspend fun insertTapeItem(item: CaltapeEntity) = caltapeDao.insertItem(item)
    suspend fun insertAllTapeItems(items: List<CaltapeEntity>) = caltapeDao.insertAll(items)
    suspend fun updateTapeItem(item: CaltapeEntity) = caltapeDao.updateItem(item)
    suspend fun deleteTapeItem(item: CaltapeEntity) = caltapeDao.deleteItem(item)
    suspend fun deleteTapeItemById(id: Long) = caltapeDao.deleteItemById(id)
    suspend fun clearTape() = caltapeDao.clearTape()

    // Calculation History
    fun getAllCalcHistory(): Flow<List<CalculationHistoryEntity>> = calcHistoryDao.getAllHistory()
    suspend fun getAllCalcHistoryList(): List<CalculationHistoryEntity> = calcHistoryDao.getAllHistoryList()
    fun searchCalcHistory(query: String): Flow<List<CalculationHistoryEntity>> = calcHistoryDao.searchHistory(query)
    suspend fun insertCalcHistory(item: CalculationHistoryEntity) = calcHistoryDao.insertHistory(item)
    suspend fun insertAllCalcHistory(items: List<CalculationHistoryEntity>) = calcHistoryDao.insertAll(items)
    suspend fun deleteCalcHistory(item: CalculationHistoryEntity) = calcHistoryDao.deleteHistory(item)
    suspend fun deleteCalcHistoryById(id: Long) = calcHistoryDao.deleteHistoryById(id)
    suspend fun clearCalcHistory() = calcHistoryDao.clearHistory()

    suspend fun <T> transaction(block: suspend () -> T): T = database.withTransaction(block)

    // Clear all data
    suspend fun clearAllData() = transaction {
        eventDao.clearAllEvents()
        caltapeDao.clearTape()
        calcHistoryDao.clearHistory()
    }
}
