package com.example.baenhi.domain.calendar

import java.time.LocalDate
import java.time.Year
import java.time.temporal.ChronoUnit

object BanglaCalendarEngine {

    val MONTHS_BN = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    val MONTHS_EN = listOf(
        "Boishakh", "Joishtho", "Ashar", "Srabon", "Bhadro", "Ashwin",
        "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro"
    )

    private val SEASONS_BN = listOf(
        "গ্রীষ্ম", "গ্রীষ্ম",
        "বর্ষা", "বর্ষা",
        "শরৎ", "শরৎ",
        "হেমন্ত", "হেমন্ত",
        "শীত", "শীত",
        "বসন্ত", "বসন্ত"
    )

    private val SEASONS_EN = listOf(
        "Summer", "Summer",
        "Monsoon", "Monsoon",
        "Autumn", "Autumn",
        "Late Autumn", "Late Autumn",
        "Winter", "Winter",
        "Spring", "Spring"
    )

    fun getMonthDays(banglaYear: Int): List<Int> {
        val nextGregorianYear = banglaYear + 594 // Falgun occurs in next Gregorian year
        val isLeapYear = Year.isLeap(nextGregorianYear.toLong())
        val falgunDays = if (isLeapYear) 30 else 29
        return listOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)
    }

    fun fromLocalDate(date: LocalDate): BanglaDate {
        val gregorianYear = date.year
        val startOfThisYearBangla = LocalDate.of(gregorianYear, 4, 14)

        val (banglaYear, startOfYear) = if (!date.isBefore(startOfThisYearBangla)) {
            Pair(gregorianYear - 593, startOfThisYearBangla)
        } else {
            Pair(gregorianYear - 594, LocalDate.of(gregorianYear - 1, 4, 14))
        }

        val daysElapsed = ChronoUnit.DAYS.between(startOfYear, date).toInt()
        val monthDays = getMonthDays(banglaYear)

        var accumulatedDays = 0
        var monthIndex = 0
        var dayOfMonth = 1

        for (i in monthDays.indices) {
            val daysInMonth = monthDays[i]
            if (daysElapsed < accumulatedDays + daysInMonth) {
                monthIndex = i
                dayOfMonth = daysElapsed - accumulatedDays + 1
                break
            }
            accumulatedDays += daysInMonth
        }

        return BanglaDate(
            year = banglaYear,
            month = monthIndex + 1,
            day = dayOfMonth,
            monthNameBn = MONTHS_BN[monthIndex],
            monthNameEn = MONTHS_EN[monthIndex],
            seasonBn = SEASONS_BN[monthIndex],
            seasonEn = SEASONS_EN[monthIndex]
        )
    }

    fun toLocalDate(banglaYear: Int, banglaMonth: Int, banglaDay: Int): LocalDate {
        val safeMonth = banglaMonth.coerceIn(1, 12)
        val monthDays = getMonthDays(banglaYear)
        val safeDay = banglaDay.coerceIn(1, monthDays[safeMonth - 1])

        val gregorianYear = banglaYear + 593
        val startOfYear = LocalDate.of(gregorianYear, 4, 14)

        var daysToAdd = 0
        for (i in 0 until (safeMonth - 1)) {
            daysToAdd += monthDays[i]
        }
        daysToAdd += (safeDay - 1)

        return startOfYear.plusDays(daysToAdd.toLong())
    }
}
