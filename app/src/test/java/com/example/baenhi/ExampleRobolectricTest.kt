package com.example.baenhi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.baenhi.domain.age.AgeCalculatorEngine
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.domain.calculator.AngleMode
import com.example.baenhi.domain.calculator.CalcResult
import com.example.baenhi.domain.calculator.ExpressionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Baenhi", appName)
    }

    @Test
    fun `bangla calendar engine converts Pohela Boishakh correctly`() {
        val pohelaBoishakh = LocalDate.of(2026, 4, 14)
        val banglaDate = BanglaCalendarEngine.fromLocalDate(pohelaBoishakh)

        assertEquals(1, banglaDate.day)
        assertEquals(1, banglaDate.month) // Boishakh
        assertEquals("বৈশাখ", banglaDate.monthNameBn)
        assertEquals(1433, banglaDate.year)
    }

    @Test
    fun `hijri calendar engine produces valid islamic dates`() {
        val date = LocalDate.of(2026, 9, 6)
        val hijriDate = HijriCalendarEngine.fromLocalDate(date, adjustmentDays = 0)

        assertTrue("Hijri day should be between 1 and 30", hijriDate.day in 1..30)
        assertTrue("Hijri month should be between 1 and 12", hijriDate.month in 1..12)
        assertEquals(1448, hijriDate.year)
    }

    @Test
    fun `expression parser evaluates arithmetic with operator precedence`() {
        val res = ExpressionParser.evaluate("2+3*4")
        assertTrue(res is CalcResult.Success)
        assertEquals("14", (res as CalcResult.Success).formatted)
    }

    @Test
    fun `expression parser evaluates scientific functions and factorials`() {
        val sinRes = ExpressionParser.evaluate("sin(90)", AngleMode.DEG)
        assertTrue(sinRes is CalcResult.Success)
        assertEquals("1", (sinRes as CalcResult.Success).formatted)

        val factRes = ExpressionParser.evaluate("5!")
        assertTrue(factRes is CalcResult.Success)
        assertEquals("120", (factRes as CalcResult.Success).formatted)

        val sqrtRes = ExpressionParser.evaluate("sqrt(144)")
        assertTrue(sqrtRes is CalcResult.Success)
        assertEquals("12", (sqrtRes as CalcResult.Success).formatted)
    }

    @Test
    fun `age calculator engine computes exact age and countdown`() {
        val birthDate = LocalDate.of(2000, 1, 1)
        val asOfDate = LocalDate.of(2026, 1, 1)

        val ageResult = AgeCalculatorEngine.calculateAge(
            dob = birthDate,
            birthTime = LocalTime.of(0, 0),
            targetDate = asOfDate
        ).getOrThrow()

        assertEquals(26, ageResult.years)
        assertEquals(0, ageResult.months)
        assertEquals(0, ageResult.days)
        assertEquals("মকর", ageResult.zodiac.nameBn)
    }
}
