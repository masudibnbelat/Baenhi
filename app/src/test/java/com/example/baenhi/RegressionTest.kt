package com.example.baenhi

import com.example.baenhi.domain.calendar.*
import com.example.baenhi.domain.prayer.PrayerTimesCalculator
import com.example.baenhi.domain.calculator.*
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class RegressionTest {
    @Test fun banglaRoundTripLeapAndNewYear() {
        val start = LocalDate.of(2023, 1, 1)
        repeat(1461) { i ->
            val date = start.plusDays(i.toLong())
            val b = BanglaCalendarEngine.fromLocalDate(date)
            assertEquals(date, BanglaCalendarEngine.toLocalDate(b.year, b.month, b.day))
        }
    }

    @Test fun upcomingIncludesNextYear() {
        val date = LocalDate.of(2026, 12, 31)
        val upcoming = BangladeshHolidays.upcoming(date, 0)
        assertEquals(3, upcoming.size)
        assertTrue(upcoming.any { it.first == date.plusDays(1) })
        assertTrue(upcoming.zipWithNext().all { (a, b) -> a.first <= b.first })
    }

    @Test fun timeRoundingCarriesAndWraps() {
        assertEquals(LocalTime.NOON, PrayerTimesCalculator.roundedClockTime(11.999))
        assertEquals(LocalTime.MIDNIGHT, PrayerTimesCalculator.roundedClockTime(23.999))
        assertEquals(LocalTime.of(23, 45), PrayerTimesCalculator.roundedClockTime(-0.25))
    }

    @Test fun countdownHasAValidEndAcrossDistricts() {
        val districts = BangladeshSunTithiCalculator.DISTRICTS
        assertEquals(64, districts.map { it.nameEn }.distinct().size)
        val day = LocalDate.of(2026, 12, 12)
        districts.forEach { district ->
            for (hour in listOf(0, 6, 12, 18, 23)) {
                val now = day.atTime(hour, 30)
                val result = PrayerTimesCalculator.calculate(district.nameBn, now)
                assertEquals(5, result.prayerList.size)
                assertTrue(result.countdownEnd > now)
            }
        }
    }

    @Test fun isoKeyIndependentOfDeviceLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("bn-BD"))
            assertEquals("2026-04-01", GregorianDate(2026, 4, 1, "", "").toIsoString())
        } finally { Locale.setDefault(original) }
    }

    @Test fun solarTimesAgreeAcrossScreens() {
        for (day in listOf(LocalDate.of(2026, 6, 21), LocalDate.of(2026, 12, 21))) {
            for (district in BangladeshSunTithiCalculator.DISTRICTS) {
                val sun = BangladeshSunTithiCalculator.calculateSunTimes(day, district.nameBn)
                val prayer = PrayerTimesCalculator.calculate(district.nameBn, day.atTime(12, 0))
                assertEquals(sun.sunriseEn, prayer.sunriseTimeEn)
                assertEquals(sun.sunsetEn, prayer.sunsetTimeEn)
            }
        }
    }

    @Test fun bengaliInputAndScientificResultReuse() {
        fun evaluate(input: String) = ExpressionParser.evaluate(input) as CalcResult.Success
        assertEquals("14", evaluate("২+৩×৪").formatted)
        val tiny = evaluate("1/10^16").formatted
        assertEquals(1e16, evaluate("1/$tiny").value, 1.0)
        assertEquals(2 * Math.E, evaluate("2e").value, 1e-10)
        assertTrue(ExpressionParser.evaluate("১÷০") is CalcResult.Error)
    }

    @Test fun hijriRamadanAnchorMatchesSightingConvention() {
        val firstFast = HijriCalendarEngine.fromLocalDate(LocalDate.of(2024, 3, 12), 0)
        assertEquals(9, firstFast.month)
        assertEquals(1, firstFast.day)
        assertEquals(LocalDate.of(2024, 3, 12), HijriCalendarEngine.toLocalDate(1445, 9, 1, 0))
    }

    @Test fun hijriAdjustmentRoundTrip() {
        for (adj in -2..2) {
            var day = LocalDate.of(2024, 1, 1)
            repeat(1000) {
                val h = HijriCalendarEngine.fromLocalDate(day, adj)
                assertEquals(day, HijriCalendarEngine.toLocalDate(h.year, h.month, h.day, adj))
                day = day.plusDays(1)
            }
        }
    }
}
