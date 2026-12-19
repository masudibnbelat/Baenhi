package com.example.baenhi.domain.calendar

import java.time.LocalDate

object HijriCalendarEngine {

    val MONTHS_BN = listOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    val MONTHS_EN = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = Math.floor(y / 100.0)
        val b = 2 - a + Math.floor(a / 4.0)
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun julianDayToGregorian(jd: Double): LocalDate {
        val z = Math.floor(jd + 0.5).toInt()
        val a = if (z < 2299161) {
            z
        } else {
            val alpha = Math.floor((z - 1867216.25) / 36524.25).toInt()
            z + 1 + alpha - Math.floor(alpha / 4.0).toInt()
        }
        val b = a + 1524
        val c = Math.floor((b - 122.1) / 365.25).toInt()
        val d = Math.floor(365.25 * c).toInt()
        val e = Math.floor((b - d) / 30.6001).toInt()

        val day = b - d - Math.floor(30.6001 * e).toInt()
        val month = if (e < 14) e - 1 else e - 13
        val year = if (month > 2) c - 4716 else c - 4715

        return LocalDate.of(year, month, day)
    }

    fun fromLocalDate(date: LocalDate, adjustmentDays: Int = 0): HijriDate {
        // gregorianToJulianDay returns the Julian Day at midnight starting the
        // civil date (fraction .5); the Kuwaiti tabular algorithm below expects
        // the integer Julian Day Number, hence the +0.5. Without it every Hijri
        // date came out one day early (e.g. 19 Dec 2026 showed ৮ রজব ১৪৪৮
        // instead of the Bangladesh sighting date ৯ রজব ১৪৪৮).
        // adjustmentDays is the user's moon-sighting correction on top of the
        // tabular calendar: -1 when Bangladesh starts a month a day later than
        // the tabular date, +1 when it starts a day earlier. Default 0 already
        // matches Bangladesh on 19 Dec 2026 (৯ রজব ১৪৪৮).
        val jd = gregorianToJulianDay(date.year, date.monthValue, date.dayOfMonth) + 0.5 + adjustmentDays

        var l = (Math.floor(jd - 1948440 + 10632)).toLong()
        val n = ((l - 1) / 10631).toInt()
        l = l - 10631L * n + 354

        val j = (((10985 - l) / 5316).toInt()) * (((50 * l) / 17719).toInt()) +
                (((l / 5670).toInt())) * (((43 * l) / 15238).toInt())
        l = l - (((30 - j) / 15).toInt()) * (((17719 * j) / 50).toInt()) -
                (((j / 16).toInt())) * (((15238 * j) / 43).toInt()) + 29

        var m = ((24 * l) / 709).toInt()
        var d = (l - ((709 * m) / 24)).toInt()
        val y = 30 * n + j - 30

        if (m < 1) m = 1
        if (m > 12) m = 12
        if (d < 1) d = 1

        val monthIndex = m - 1
        return HijriDate(
            year = y,
            month = m,
            day = d,
            monthNameBn = MONTHS_BN.getOrElse(monthIndex) { "মুহররম" },
            monthNameEn = MONTHS_EN.getOrElse(monthIndex) { "Muharram" }
        )
    }

    fun toLocalDate(hijriYear: Int, hijriMonth: Int, hijriDay: Int, adjustmentDays: Int = 0): LocalDate {
        val y = hijriYear.toDouble()
        val m = hijriMonth.coerceIn(1, 12).toDouble()
        val d = hijriDay.coerceIn(1, 30).toDouble()

        // Standard tabular Hijri -> Julian Day Number.
        val jdn = Math.floor((11.0 * y + 3.0) / 30.0) +
                354.0 * y +
                30.0 * m -
                Math.floor((m - 1.0) / 2.0) +
                d + 1948440.0 - 385.0

        // jdn is the integer Julian Day Number of the civil date; the inverse
        // conversion floors (jd + 0.5), so pass jdn - 0.5 to land on that same
        // civil date. Subtracting adjustmentDays mirrors fromLocalDate, keeping
        // fromLocalDate(toLocalDate(...)) an exact round trip.
        return julianDayToGregorian(jdn - adjustmentDays - 0.5)
    }
}
