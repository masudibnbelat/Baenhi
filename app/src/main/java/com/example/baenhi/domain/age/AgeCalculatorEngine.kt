package com.example.baenhi.domain.age

import com.example.baenhi.domain.calendar.CalendarConversionEngine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Period
import java.time.temporal.ChronoUnit

data class ZodiacInfo(
    val nameEn: String,
    val nameBn: String,
    val symbol: String
)

data class NextBirthdayInfo(
    val date: LocalDate,
    val daysRemaining: Long,
    val monthsRemaining: Int,
    val daysRemainingInMonth: Int,
    val dayOfWeekEn: String,
    val dayOfWeekBn: String
)

data class AgeCalculationResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,
    val birthDayOfWeekEn: String,
    val birthDayOfWeekBn: String,
    val nextBirthday: NextBirthdayInfo,
    val zodiac: ZodiacInfo
)

object AgeCalculatorEngine {

    fun calculateAge(
        dob: LocalDate,
        birthTime: LocalTime? = null,
        targetDate: LocalDate = LocalDate.now()
    ): Result<AgeCalculationResult> {
        if (dob.isAfter(targetDate)) {
            return Result.failure(IllegalArgumentException("Date of birth cannot be in the future"))
        }

        val period = Period.between(dob, targetDate)
        val years = period.years
        val months = period.months
        val days = period.days

        val totalMonths = ChronoUnit.MONTHS.between(dob, targetDate)
        val totalWeeks = ChronoUnit.WEEKS.between(dob, targetDate)
        val totalDays = ChronoUnit.DAYS.between(dob, targetDate)

        val startDateTime = dob.atTime(birthTime ?: LocalTime.MIDNIGHT)
        // "Now" only makes sense when the target is today; for a past/future
        // target date measure to the same time of day instead of mixing in
        // the current clock (which could even produce negative totals).
        val targetDateTime = if (targetDate == LocalDate.now()) {
            maxOf(startDateTime, targetDate.atTime(LocalTime.now()))
        } else {
            targetDate.atTime(birthTime ?: LocalTime.MIDNIGHT)
        }
        val totalHours = ChronoUnit.HOURS.between(startDateTime, targetDateTime)
        val totalMinutes = ChronoUnit.MINUTES.between(startDateTime, targetDateTime)
        val totalSeconds = ChronoUnit.SECONDS.between(startDateTime, targetDateTime)

        val birthDayOfWeek = dob.dayOfWeek
        val birthDayOfWeekEn = CalendarConversionEngine.DAYS_OF_WEEK_EN[birthDayOfWeek] ?: ""
        val birthDayOfWeekBn = CalendarConversionEngine.DAYS_OF_WEEK_BN[birthDayOfWeek] ?: ""

        // Next birthday calculation
        var nextBdayDate = try {
            dob.withYear(targetDate.year)
        } catch (_: Exception) {
            // Leap day baby: if target year is not leap, celebrated on Feb 28 or Mar 1
            LocalDate.of(targetDate.year, 2, 28)
        }

        if (nextBdayDate.isBefore(targetDate)) { // birthday today counts as 0 days away
            nextBdayDate = try {
                dob.withYear(targetDate.year + 1)
            } catch (_: Exception) {
                LocalDate.of(targetDate.year + 1, 2, 28)
            }
        }

        val nextBdayPeriod = Period.between(targetDate, nextBdayDate)
        val daysRemaining = ChronoUnit.DAYS.between(targetDate, nextBdayDate)
        val nextBdayDayOfWeek = nextBdayDate.dayOfWeek

        val nextBirthday = NextBirthdayInfo(
            date = nextBdayDate,
            daysRemaining = daysRemaining,
            monthsRemaining = nextBdayPeriod.months,
            daysRemainingInMonth = nextBdayPeriod.days,
            dayOfWeekEn = CalendarConversionEngine.DAYS_OF_WEEK_EN[nextBdayDayOfWeek] ?: "",
            dayOfWeekBn = CalendarConversionEngine.DAYS_OF_WEEK_BN[nextBdayDayOfWeek] ?: ""
        )

        val zodiac = getZodiac(dob.monthValue, dob.dayOfMonth)

        return Result.success(
            AgeCalculationResult(
                years = years,
                months = months,
                days = days,
                totalMonths = totalMonths,
                totalWeeks = totalWeeks,
                totalDays = totalDays,
                totalHours = totalHours,
                totalMinutes = totalMinutes,
                totalSeconds = totalSeconds,
                birthDayOfWeekEn = birthDayOfWeekEn,
                birthDayOfWeekBn = birthDayOfWeekBn,
                nextBirthday = nextBirthday,
                zodiac = zodiac
            )
        )
    }

    fun getZodiac(month: Int, day: Int): ZodiacInfo {
        return when (month) {
            1 -> if (day < 20) ZodiacInfo("Capricorn", "মকর", "♑") else ZodiacInfo("Aquarius", "কুম্ভ", "♒")
            2 -> if (day < 19) ZodiacInfo("Aquarius", "কুম্ভ", "♒") else ZodiacInfo("Pisces", "মীন", "♓")
            3 -> if (day < 21) ZodiacInfo("Pisces", "মীন", "♓") else ZodiacInfo("Aries", "মেষ", "♈")
            4 -> if (day < 20) ZodiacInfo("Aries", "মেষ", "♈") else ZodiacInfo("Taurus", "বৃষ", "♉")
            5 -> if (day < 21) ZodiacInfo("Taurus", "বৃষ", "♉") else ZodiacInfo("Gemini", "মিথুন", "♊")
            6 -> if (day < 21) ZodiacInfo("Gemini", "মিথুন", "♊") else ZodiacInfo("Cancer", "কর্কট", "♋")
            7 -> if (day < 23) ZodiacInfo("Cancer", "কর্কট", "♋") else ZodiacInfo("Leo", "সিংহ", "♌")
            8 -> if (day < 23) ZodiacInfo("Leo", "সিংহ", "♌") else ZodiacInfo("Virgo", "কন্যা", "♍")
            9 -> if (day < 23) ZodiacInfo("Virgo", "কন্যা", "♍") else ZodiacInfo("Libra", "তুলা", "♎")
            10 -> if (day < 23) ZodiacInfo("Libra", "তুলা", "♎") else ZodiacInfo("Scorpio", "বৃশ্চিক", "♏")
            11 -> if (day < 22) ZodiacInfo("Scorpio", "বৃশ্চিক", "♏") else ZodiacInfo("Sagittarius", "ধনু", "♐")
            12 -> if (day < 22) ZodiacInfo("Sagittarius", "ধনু", "♐") else ZodiacInfo("Capricorn", "মকর", "♑")
            else -> ZodiacInfo("Aries", "মেষ", "♈")
        }
    }
}
