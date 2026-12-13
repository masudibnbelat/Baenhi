package com.example.baenhi.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate

object CalendarConversionEngine {

    val GREGORIAN_MONTHS_BN = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val GREGORIAN_MONTHS_EN = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val DAYS_OF_WEEK_BN = mapOf(
        DayOfWeek.SUNDAY to "রবিবার",
        DayOfWeek.MONDAY to "সোমবার",
        DayOfWeek.TUESDAY to "মঙ্গলবার",
        DayOfWeek.WEDNESDAY to "বুধবার",
        DayOfWeek.THURSDAY to "বৃহস্পতিবার",
        DayOfWeek.FRIDAY to "শুক্রবার",
        DayOfWeek.SATURDAY to "শনিবার"
    )

    val DAYS_OF_WEEK_EN = mapOf(
        DayOfWeek.SUNDAY to "Sunday",
        DayOfWeek.MONDAY to "Monday",
        DayOfWeek.TUESDAY to "Tuesday",
        DayOfWeek.WEDNESDAY to "Wednesday",
        DayOfWeek.THURSDAY to "Thursday",
        DayOfWeek.FRIDAY to "Friday",
        DayOfWeek.SATURDAY to "Saturday"
    )

    fun getUnifiedDate(date: LocalDate, hijriAdjustment: Int = 0): UnifiedDate {
        val monthIdx = date.monthValue - 1
        val gregorian = GregorianDate(
            year = date.year,
            month = date.monthValue,
            day = date.dayOfMonth,
            monthNameBn = GREGORIAN_MONTHS_BN[monthIdx],
            monthNameEn = GREGORIAN_MONTHS_EN[monthIdx]
        )

        val bangla = BanglaCalendarEngine.fromLocalDate(date)
        val hijri = HijriCalendarEngine.fromLocalDate(date, hijriAdjustment)

        val dayOfWeek = date.dayOfWeek
        val dayOfWeekBn = DAYS_OF_WEEK_BN[dayOfWeek] ?: ""
        val dayOfWeekEn = DAYS_OF_WEEK_EN[dayOfWeek] ?: ""

        val holidays = BangladeshHolidays.getHolidaysForDate(date, bangla, hijri)

        return UnifiedDate(
            gregorian = gregorian,
            bangla = bangla,
            hijri = hijri,
            dayOfWeekBn = dayOfWeekBn,
            dayOfWeekEn = dayOfWeekEn,
            holidays = holidays
        )
    }

    fun fromBanglaDate(banglaYear: Int, banglaMonth: Int, banglaDay: Int, hijriAdjustment: Int = 0): UnifiedDate {
        val localDate = BanglaCalendarEngine.toLocalDate(banglaYear, banglaMonth, banglaDay)
        return getUnifiedDate(localDate, hijriAdjustment)
    }

    fun fromHijriDate(hijriYear: Int, hijriMonth: Int, hijriDay: Int, hijriAdjustment: Int = 0): UnifiedDate {
        val localDate = HijriCalendarEngine.toLocalDate(hijriYear, hijriMonth, hijriDay, hijriAdjustment)
        return getUnifiedDate(localDate, hijriAdjustment)
    }
}
