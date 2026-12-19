package com.example.baenhi.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "baenhi_settings")

data class UserSettings(
    // Appearance: mode is "light" or "dark" ("system" is the untouched
    // default and follows the device until the user taps the toggle).
    // The accent colour is independent and applies on top of either mode;
    // "red" is the original look. Older values that encoded the colour in
    // the mode string ("violet:dark") migrate via accentIdFromThemeMode.
    val themeMode: String = "system",
    val themeAccent: String = "red",
    val bengaliNumerals: Boolean = true,
    val firstDayOfWeek: String = "sunday", // "sunday", "saturday", "monday"
    val hijriAdjustment: Int = 0, // -2 to +2
    val showHolidays: Boolean = true,
    val hapticFeedback: Boolean = true,
    val decimalPrecision: Int = 2,
    val saveHistory: Boolean = true,
    val angleMode: String = "DEG", // "DEG", "RAD", "GRAD"
    val widgetTransparency: Int = 80, // percentage 0..100
    val widgetTextColor: String = "white", // "white", "dark"
    val widgetShowBangla: Boolean = true,
    val widgetShowHijri: Boolean = true,
    val widgetShowGregorian: Boolean = true,
    val widgetShowSeconds: Boolean = true,
    val district: String = "ঢাকা",
    val appLanguage: String = "bn", // "bn" (Bangla), "en" (English)
    val appFont: String = "default", // "default", "serif", "sans", "monospace"
    val selectedReligion: String = "islam", // "islam", "hinduism", "buddhism", "christianity", "judaism"
    // Offline-first: when true (default) every feature except location lookup and the
    // update check uses local data only. Bible/Torah online text and Quran audio are
    // disabled while this stays on.
    val offlineMode: Boolean = true,
    val logoVariant: String = "white" // "white" or "black" launcher/in-app logo
)

class AppPreferences(private val context: Context) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_ACCENT = stringPreferencesKey("theme_accent")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val BENGALI_NUMERALS = booleanPreferencesKey("bengali_numerals")
        val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment")
        val SHOW_HOLIDAYS = booleanPreferencesKey("show_holidays")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
        val WIDGET_TRANSPARENCY = intPreferencesKey("widget_transparency")
        val WIDGET_TEXT_COLOR = stringPreferencesKey("widget_text_color")
        val WIDGET_SHOW_BANGLA = booleanPreferencesKey("widget_show_bangla")
        val WIDGET_SHOW_HIJRI = booleanPreferencesKey("widget_show_hijri")
        val WIDGET_SHOW_GREGORIAN = booleanPreferencesKey("widget_show_gregorian")
        val WIDGET_SHOW_SECONDS = booleanPreferencesKey("widget_show_seconds")
        val DISTRICT = stringPreferencesKey("district")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val APP_FONT = stringPreferencesKey("app_font")
        val SELECTED_RELIGION = stringPreferencesKey("selected_religion")
        val LOGO_VARIANT = stringPreferencesKey("logo_variant")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { preferences ->
        UserSettings(
            themeMode = preferences[PreferencesKeys.THEME_MODE] ?: "system",
            // No stored accent yet: migrate from an old "colour:mode"
            // value if there is one, otherwise the default red.
            themeAccent = preferences[PreferencesKeys.THEME_ACCENT]
                ?: com.example.baenhi.ui.theme.accentIdFromThemeMode(
                    preferences[PreferencesKeys.THEME_MODE] ?: "system"
                ),
            bengaliNumerals = preferences[PreferencesKeys.BENGALI_NUMERALS] ?: true,
            firstDayOfWeek = preferences[PreferencesKeys.FIRST_DAY_OF_WEEK] ?: "sunday",
            hijriAdjustment = (preferences[PreferencesKeys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2),
            showHolidays = preferences[PreferencesKeys.SHOW_HOLIDAYS] ?: true,
            hapticFeedback = preferences[PreferencesKeys.HAPTIC_FEEDBACK] ?: true,
            decimalPrecision = (preferences[PreferencesKeys.DECIMAL_PRECISION] ?: 2).coerceIn(0, 10),
            saveHistory = preferences[PreferencesKeys.SAVE_HISTORY] ?: true,
            angleMode = preferences[PreferencesKeys.ANGLE_MODE] ?: "DEG",
            widgetTransparency = (preferences[PreferencesKeys.WIDGET_TRANSPARENCY] ?: 80).coerceIn(0, 100),
            widgetTextColor = preferences[PreferencesKeys.WIDGET_TEXT_COLOR] ?: "white",
            widgetShowBangla = preferences[PreferencesKeys.WIDGET_SHOW_BANGLA] ?: true,
            widgetShowHijri = preferences[PreferencesKeys.WIDGET_SHOW_HIJRI] ?: true,
            widgetShowGregorian = preferences[PreferencesKeys.WIDGET_SHOW_GREGORIAN] ?: true,
            widgetShowSeconds = preferences[PreferencesKeys.WIDGET_SHOW_SECONDS] ?: true,
            district = preferences[PreferencesKeys.DISTRICT]?.takeIf { it.isNotBlank() } ?: "ঢাকা",
            appLanguage = preferences[PreferencesKeys.APP_LANGUAGE] ?: "bn",
            appFont = preferences[PreferencesKeys.APP_FONT] ?: "default",
            selectedReligion = preferences[PreferencesKeys.SELECTED_RELIGION] ?: "islam",
            offlineMode = false, // offline-mode option removed; never block online features
            logoVariant = preferences[PreferencesKeys.LOGO_VARIANT] ?: "white"
        )
    }

    suspend fun setSelectedReligion(religion: String) {
        context.dataStore.edit { it[PreferencesKeys.SELECTED_RELIGION] = religion }
    }

    suspend fun setDistrict(district: String) {
        context.dataStore.edit { it[PreferencesKeys.DISTRICT] = district }
    }

    suspend fun setLogoVariant(variant: String) {
        context.dataStore.edit { it[PreferencesKeys.LOGO_VARIANT] = variant }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[PreferencesKeys.THEME_MODE] = mode }
    }

    suspend fun setThemeAccent(accent: String) {
        context.dataStore.edit { it[PreferencesKeys.THEME_ACCENT] = accent }
    }

    suspend fun setBengaliNumerals(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.BENGALI_NUMERALS] = enabled }
    }

    suspend fun setFirstDayOfWeek(day: String) {
        context.dataStore.edit { it[PreferencesKeys.FIRST_DAY_OF_WEEK] = day }
    }

    suspend fun setHijriAdjustment(adjustment: Int) {
        context.dataStore.edit { it[PreferencesKeys.HIJRI_ADJUSTMENT] = adjustment }
    }

    suspend fun setShowHolidays(show: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SHOW_HOLIDAYS] = show }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.dataStore.edit { it[PreferencesKeys.DECIMAL_PRECISION] = precision }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.OFFLINE_MODE] = enabled }
        OfflineState.enabled = enabled
    }

    suspend fun setSaveHistory(save: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.SAVE_HISTORY] = save }
    }

    suspend fun setAngleMode(mode: String) {
        context.dataStore.edit { it[PreferencesKeys.ANGLE_MODE] = mode }
    }

    suspend fun setAppLanguage(lang: String) {
        context.dataStore.edit { it[PreferencesKeys.APP_LANGUAGE] = lang }
    }

    suspend fun setAppFont(font: String) {
        context.dataStore.edit { it[PreferencesKeys.APP_FONT] = font }
    }

    suspend fun setWidgetShowSeconds(show: Boolean) {
        context.dataStore.edit {
            it[PreferencesKeys.WIDGET_SHOW_SECONDS] = show
        }
    }

    suspend fun setWidgetSettings(
        transparency: Int,
        textColor: String,
        showBangla: Boolean,
        showHijri: Boolean,
        showGregorian: Boolean,
        showSeconds: Boolean = true
    ) {
        context.dataStore.edit {
            it[PreferencesKeys.WIDGET_TRANSPARENCY] = transparency
            it[PreferencesKeys.WIDGET_TEXT_COLOR] = textColor
            it[PreferencesKeys.WIDGET_SHOW_BANGLA] = showBangla
            it[PreferencesKeys.WIDGET_SHOW_HIJRI] = showHijri
            it[PreferencesKeys.WIDGET_SHOW_GREGORIAN] = showGregorian
            it[PreferencesKeys.WIDGET_SHOW_SECONDS] = showSeconds
        }
    }
}


/**
 * Process-wide mirror of [UserSettings.offlineMode].
 *
 * Settings updates it whenever the preference changes (see MainActivity) so
 * non-Compose code such as the scripture repositories can check it without a
 * composition. Defaults to true: the app is offline-first.
 */
object OfflineState {
    @Volatile
    var enabled: Boolean = true
}
