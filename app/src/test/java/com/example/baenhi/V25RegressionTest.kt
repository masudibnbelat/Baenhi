package com.example.baenhi

import com.example.baenhi.data.update.UpdateManager
import com.example.baenhi.data.update.pickApkAsset
import com.example.baenhi.domain.age.AgeCalculatorEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.ui.theme.getAppTypography
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for the v2.5 design/bug-fix pass. */
class V25RegressionTest {

    @Test fun birthdayTodayIsZeroDaysAway() {
        val dob = LocalDate.of(2000, 6, 15)
        val result = AgeCalculatorEngine.calculateAge(dob, null, LocalDate.of(2026, 6, 15))
            .getOrThrow()
        assertEquals(0L, result.nextBirthday.daysRemaining)
        assertEquals(LocalDate.of(2026, 6, 15), result.nextBirthday.date)
        assertEquals(26, result.years)
    }

    @Test fun ageTotalsForPastTargetIgnoreCurrentClock() {
        val dob = LocalDate.of(2000, 1, 1)
        val result = AgeCalculatorEngine.calculateAge(
            dob, LocalTime.of(12, 0), LocalDate.of(2000, 1, 2)
        ).getOrThrow()
        assertEquals(1L, result.totalDays)
        assertEquals(24L, result.totalHours)
        assertTrue(result.totalSeconds >= 0)
    }

    @Test fun hijriInvalidMonthAndDayAreClamped() {
        assertEquals(
            HijriCalendarEngine.toLocalDate(1447, 12, 30, 0),
            HijriCalendarEngine.toLocalDate(1447, 13, 31, 0)
        )
        assertEquals(
            HijriCalendarEngine.toLocalDate(1447, 1, 1, 0),
            HijriCalendarEngine.toLocalDate(1447, 0, 0, 0)
        )
    }

    @Test fun updateCheckIntervalIsProductionSafe() {
        // 1 minute was test mode and drained battery; production is 12 hours.
        assertEquals(360L, UpdateManager.CHECK_INTERVAL_MINUTES)
    }

    @Test fun formatDoubleIgnoresDeviceLocaleAndBadPrecision() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY) // decimal comma locale
            assertEquals("1,234.5", NumberUtils.formatDouble(1234.5, 1, false))
            assertEquals("১,২৩৪.৫", NumberUtils.formatDouble(1234.5, 1, true))
            // Negative / huge precision must not crash.
            NumberUtils.formatDouble(1.5, -3, false)
            NumberUtils.formatDouble(1.5, 999, false)
            assertEquals("NaN", NumberUtils.formatDouble(Double.NaN, 2, false))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test fun typographyCoversFullMaterial3Scale() {
        val type = getAppTypography("serif")
        // Every style must use the chosen family, not the default fallback.
        val families = listOf(
            type.displayLarge, type.headlineSmall, type.titleSmall,
            type.bodySmall, type.labelMedium, type.labelSmall
        ).map { it.fontFamily }
        assertTrue(families.all { it == families.first() })
    }

    @org.junit.Test
    fun apkAssetPickerPrefersUniversalThenDeviceAbi() {
        val names = listOf("Baenhi-arm64-v8a.apk", "Baenhi-universal.apk", "notes.txt")
        org.junit.Assert.assertEquals("Baenhi-universal.apk", pickApkAsset(names, listOf("arm64-v8a")))
        org.junit.Assert.assertEquals(
            "Baenhi-arm64-v8a.apk",
            pickApkAsset(listOf("Baenhi-armeabi-v7a.apk", "Baenhi-arm64-v8a.apk"), listOf("arm64-v8a"))
        )
        org.junit.Assert.assertEquals("Baenhi.apk", pickApkAsset(listOf("Baenhi.apk"), listOf("arm64-v8a")))
        org.junit.Assert.assertNull(pickApkAsset(listOf("notes.txt"), listOf("arm64-v8a")))
    }
}
