package com.example.baenhi.domain.calendar

import java.time.LocalDate

/**
 * Extra Panjika data computed from the same sun/moon engine the rest of
 * the app uses: upcoming Purnima / Amavasya / Ekadashi dates, the
 * bar-bela / kal-bela / kal-ratri windows, and approximate moonrise.
 */
object PanjikaData {

    data class TithiDay(val date: LocalDate, val nameBn: String, val pakshaBn: String)

    /** Next [count] days whose tithi name contains [marker] (পূর্ণিমা/অমাবস্যা/একাদশী). */
    fun nextTithiDays(from: LocalDate, marker: String, count: Int = 12): List<TithiDay> {
        val out = mutableListOf<TithiDay>()
        var d = from
        var guard = 0
        while (out.size < count && guard < 500) {
            val tithi = BangladeshSunTithiCalculator.calculateTithi(d)
            if (tithi.nameBn.contains(marker)) {
                out += TithiDay(d, tithi.nameBn, tithi.pakshaBn)
            }
            d = d.plusDays(1)
            guard++
        }
        return out
    }

    fun daysUntilNextTithi(from: LocalDate, marker: String): Int =
        nextTithiDays(from, marker, 1).firstOrNull()?.let {
            (it.date.toEpochDay() - from.toEpochDay()).toInt()
        } ?: -1

    data class DayWindows(
        val barBela: String,
        val kalBela: String,
        val kalRatri: String,
        val amritaYoga: String,
        val mahendraYoga: String
    )

    /**
     * Bar-bela, Kal-bela and Kal-ratri are the inauspicious eighth-parts
     * of day/night by weekday; Amrita/Mahendra yoga windows are derived
     * from the same daylight division. Times are district sunrise based.
     */
    fun dayWindows(date: LocalDate, districtName: String): DayWindows {
        val sun = BangladeshSunTithiCalculator.calculateSunTimes(date, districtName)
        val rise = parse(sun.sunriseEn)
        val set = parse(sun.sunsetEn)
        val dayPart = (set - rise) / 8
        val nightPart = ((24 * 60 - (set - rise)) / 8)
        val idx = date.dayOfWeek.value % 7 // Sunday=0
        // 1-based eighth-part tables, Sunday first.
        val barPart = listOf(8, 2, 7, 5, 6, 4, 3)
        val kalPart = listOf(7, 6, 5, 4, 3, 2, 1)
        fun dayWindow(p: Int) = "${fmt(rise + (p - 1) * dayPart)} – ${fmt(rise + p * dayPart)}"
        fun nightWindow(p: Int) = "${fmt(set + (p - 1) * nightPart)} – ${fmt(set + p * nightPart)}"
        return DayWindows(
            barBela = dayWindow(barPart[idx]),
            kalBela = dayWindow(kalPart[idx]),
            kalRatri = nightWindow(kalPart[idx]),
            amritaYoga = "${fmt(rise + dayPart)} – ${fmt(rise + 3 * dayPart)}",
            mahendraYoga = "${fmt(rise + 3 * dayPart)} – ${fmt(rise + 4 * dayPart)}"
        )
    }

    /** Approximate moonrise/moonset from the moon's age in the cycle. */
    fun moonTimes(date: LocalDate, districtName: String): Pair<String, String> {
        val sun = BangladeshSunTithiCalculator.calculateSunTimes(date, districtName)
        val rise = parse(sun.sunriseEn)
        val refEpochDay = LocalDate.of(2024, 1, 11).toEpochDay()
        val age = ((date.toEpochDay() - refEpochDay) % 29.530588853 + 29.530588853) % 29.530588853
        // Moonrise retards ~50 minutes per day of age from new moon.
        val moonrise = rise + (age * 50).toInt()
        val moonset = moonrise + 12 * 60 + 25
        return fmt(moonrise) to fmt(moonset)
    }

    private fun parse(s: String): Int {
        val parts = s.trim().split(" ")
        val hm = parts[0].split(":")
        var h = hm[0].toIntOrNull() ?: 6
        val m = hm.getOrNull(1)?.toIntOrNull() ?: 0
        if (parts.getOrNull(1)?.uppercase() == "PM" && h != 12) h += 12
        if (parts.getOrNull(1)?.uppercase() == "AM" && h == 12) h = 0
        return h * 60 + m
    }

    private fun fmt(minutes: Int): String {
        val h24 = ((minutes / 60) % 24 + 24) % 24
        val m = ((minutes % 60) + 60) % 60
        val period = when (h24) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..15 -> "দুপুর"
            in 16..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val digits = mapOf('0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
            '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯')
        return "$period " + "%d:%02d".format(h12, m).map { digits[it] ?: it }.joinToString("")
    }
}
