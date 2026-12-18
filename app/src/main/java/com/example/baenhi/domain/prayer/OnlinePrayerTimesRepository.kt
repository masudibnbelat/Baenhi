package com.example.baenhi.domain.prayer

import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Internet auto-sync for prayer times (2026-12-18): Aladhan API,
 * University of Islamic Sciences Karachi method (Fajr/Isha 18°) with
 * Hanafi Asr — the convention used in Bangladesh. Fetched once per
 * district per day; offline calculation remains the fallback.
 */
object OnlinePrayerTimesRepository {

    private val fetchedKeys = mutableSetOf<String>()

    suspend fun sync(districtNameBn: String, date: LocalDate): Boolean =
        withContext(Dispatchers.IO) {
            val key = "$districtNameBn|$date"
            if (key in fetchedKeys) return@withContext true
            val district = BangladeshSunTithiCalculator.DISTRICTS
                .firstOrNull { it.nameBn == districtNameBn } ?: return@withContext false
            try {
                val dateStr = date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                val url = URL(
                    "https://api.aladhan.com/v1/timings/$dateStr" +
                        "?latitude=${district.lat}&longitude=${district.lon}" +
                        "&method=1&school=1"
                )
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "Mozilla/5.0")
                }
                if (connection.responseCode != 200) return@withContext false
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                val timings = JSONObject(json).getJSONObject("data").getJSONObject("timings")
                fun time(name: String): LocalTime =
                    LocalTime.parse(timings.getString(name).substring(0, 5))
                PrayerTimesCalculator.setOnlineTimes(
                    districtNameBn, date,
                    OnlinePrayerTimes(
                        fajr = time("Fajr"),
                        sunrise = time("Sunrise"),
                        dhuhr = time("Dhuhr"),
                        asr = time("Asr"),
                        maghrib = time("Maghrib"),
                        isha = time("Isha")
                    )
                )
                fetchedKeys.add(key)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
}
