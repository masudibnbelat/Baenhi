package com.example.domain.prayer

import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlin.math.*

data class PrayerTimeItem(
    val nameBn: String,          // e.g. "ফজর", "যুহর", "আসর", "মাগরিব", "ইশা"
    val nameEn: String,
    val icon: String,            // e.g. "🌅", "☀️", "🌤️", "🌇", "🌙"
    val startTimeStr: String,    // e.g. "০৪:২৮"
    val endTimeStr: String,      // e.g. "০৫:৪৪"
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val isCurrent: Boolean
)

data class ForbiddenPrayerTime(
    val titleBn: String,         // e.g. "সূর্যোদয়কালীন", "দ্বিপ্রহর (সূর্য মধ্যাকাশে)", "সূর্যাস্তকালীন"
    val timeRangeBn: String      // e.g. "০৫:৪৬ – ০৬:০৯"
)

data class PrayerTimesResult(
    val districtNameBn: String,
    val dateBn: String,          // "বুধ, ২৬ রবিউল আউয়াল / ০৯ সেপ্টেম্বর, ২৫ ভাদ্র"
    val currentWaktNameBn: String, // e.g. "ইশা" or "তাহাজ্জুদ"
    val nextWaktNameBn: String,
    val remainingTimeFormatted: String, // e.g. "০৮:৩৭:১৮"
    val remainingProgress: Float, // 0.0f to 1.0f for circular/curved arc gauge
    val sunriseTimeBn: String,
    val sunsetTimeBn: String,
    val sehriTimeBn: String,     // শেষ সময় (Fajr start - 5 min)
    val iftarTimeBn: String,     // Sunset / Maghrib start
    val tahajjudTimeBn: String,  // তাহাজ্জুদ সময়সীমা (রাত ১২:০০ - ফজর পূর্ব)
    val chashtTimeBn: String,    // চাশত/ইশরাক সময়সীমা (সূর্যোদয়ের ২০ মি. পর - দ্বিপ্রহরের পূর্ব)
    val forbiddenTimes: List<ForbiddenPrayerTime>, // সালাতের নিষিদ্ধ সময়সমূহ
    val prayerList: List<PrayerTimeItem>
)

object PrayerTimesCalculator {

    fun calculate(
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): PrayerTimesResult {
        val today = now.toLocalDate()
        val district = BangladeshSunTithiCalculator.DISTRICTS.find { it.nameBn == districtNameBn }
            ?: BangladeshSunTithiCalculator.DISTRICTS.first { it.nameBn == "সিরাজগঞ্জ" }

        val lat = district.lat
        val lon = district.lon

        fun getSunParams(date: LocalDate): Pair<Double, Double> {
            val dayOfYear = date.dayOfYear
            val declination = 0.4095 * sin(2.0 * PI * (dayOfYear - 79.75) / 365.25)
            val b = 2.0 * PI * (dayOfYear - 81) / 365.0
            val equationOfTime = 9.87 * sin(2.0 * b) - 7.53 * cos(b) - 1.5 * sin(b)
            val solarNoon = 12.0 - (lon - 15.0 * 6.0) / 15.0 - equationOfTime / 60.0
            return Pair(declination, solarNoon)
        }

        val (declination, solarNoon) = getSunParams(today)
        val latRad = Math.toRadians(lat)

        fun hourAngleForAltitude(altitudeDeg: Double): Double {
            val altRad = Math.toRadians(altitudeDeg)
            val cosHA = (sin(altRad) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
            return Math.toDegrees(acos(cosHA.coerceIn(-1.0, 1.0)))
        }

        // Sunrise & Sunset: sun angle -0.833°
        val sunHA = hourAngleForAltitude(-0.833)
        val sunriseHours = solarNoon - sunHA / 15.0
        val sunsetHours = solarNoon + sunHA / 15.0

        // Fajr: astronomical twilight 18.0 degrees below horizon (-18°)
        val fajrHA = hourAngleForAltitude(-18.0)
        val fajrHours = solarNoon - fajrHA / 15.0

        // Dhuhr: solar noon + 2 min safety
        val dhuhrHours = solarNoon + (2.0 / 60.0)

        // Asr (Hanafi - shadow length = twice object height + noon shadow)
        // tan(alt) = 1 / (2 + tan(abs(latRad - declination)))
        val noonZenith = abs(latRad - declination)
        val asrAltRad = atan(1.0 / (2.0 + tan(noonZenith)))
        val asrAltDeg = Math.toDegrees(asrAltRad)
        val asrHA = hourAngleForAltitude(asrAltDeg)
        val asrHours = solarNoon + asrHA / 15.0

        // Maghrib: sunset + 2 min
        val maghribHours = sunsetHours + (1.0 / 60.0)

        // Isha: sun angle 18 degrees below horizon
        val ishaHA = hourAngleForAltitude(-18.0)
        val ishaHours = solarNoon + ishaHA / 15.0

        fun toTime(decimalHours: Double): LocalTime {
            var h = decimalHours.toInt() % 24
            if (h < 0) h += 24
            val m = ((abs(decimalHours - decimalHours.toInt())) * 60.0).roundToInt().coerceIn(0, 59)
            return LocalTime.of(h, m)
        }

        val fajrStart = toTime(fajrHours)
        val sunriseTime = toTime(sunriseHours)
        val sunsetTime = toTime(sunsetHours)
        val dhuhrStart = toTime(dhuhrHours)
        val asrStart = toTime(asrHours)
        val maghribStart = toTime(maghribHours)
        val ishaStart = toTime(ishaHours)

        // End times
        val fajrEnd = sunriseTime.minusMinutes(2)
        val dhuhrEnd = asrStart.minusMinutes(1)
        val asrEnd = sunsetTime.minusMinutes(3)
        val maghribEnd = ishaStart.minusMinutes(1)
        val midnightTime = LocalTime.of(23, 59)

        fun toDateTime(time: LocalTime, isTomorrow: Boolean = false): LocalDateTime {
            val d = if (isTomorrow) today.plusDays(1) else today
            return LocalDateTime.of(d, time)
        }

        // Format to Bengali "HH:MM"
        fun formatBn(time: LocalTime): String {
            return "%02d:%02d".format(time.hour, time.minute).toBnDigits()
        }

        val fajrItem = PrayerTimeItem(
            nameBn = "ফজর",
            nameEn = "Fajr",
            icon = "🌅",
            startTimeStr = formatBn(fajrStart),
            endTimeStr = formatBn(fajrEnd),
            startDateTime = toDateTime(fajrStart),
            endDateTime = toDateTime(fajrEnd),
            isCurrent = false
        )

        val dhuhrItem = PrayerTimeItem(
            nameBn = "যুহর",
            nameEn = "Dhuhr",
            icon = "☀️",
            startTimeStr = formatBn(dhuhrStart),
            endTimeStr = formatBn(dhuhrEnd),
            startDateTime = toDateTime(dhuhrStart),
            endDateTime = toDateTime(dhuhrEnd),
            isCurrent = false
        )

        val asrItem = PrayerTimeItem(
            nameBn = "আসর",
            nameEn = "Asr",
            icon = "🌤️",
            startTimeStr = formatBn(asrStart),
            endTimeStr = formatBn(asrEnd),
            startDateTime = toDateTime(asrStart),
            endDateTime = toDateTime(asrEnd),
            isCurrent = false
        )

        val maghribItem = PrayerTimeItem(
            nameBn = "মাগরিব",
            nameEn = "Maghrib",
            icon = "🌇",
            startTimeStr = formatBn(maghribStart),
            endTimeStr = formatBn(maghribEnd),
            startDateTime = toDateTime(maghribStart),
            endDateTime = toDateTime(maghribEnd),
            isCurrent = false
        )

        val ishaItem = PrayerTimeItem(
            nameBn = "ইশা",
            nameEn = "Isha",
            icon = "🌙",
            startTimeStr = formatBn(ishaStart),
            endTimeStr = formatBn(fajrStart), // runs until next fajr
            startDateTime = toDateTime(ishaStart),
            endDateTime = toDateTime(fajrStart, isTomorrow = true),
            isCurrent = false
        )

        val items = listOf(fajrItem, dhuhrItem, asrItem, maghribItem, ishaItem)

        // Find current prayer or tahajjud / sunrise interval
        var currentWakt = "ইশা"
        var nextWakt = "ফজর"
        var endOfCurrent = toDateTime(fajrStart, isTomorrow = true)
        var startOfCurrent = toDateTime(ishaStart)

        val nowTime = now.toLocalTime()
        val mappedItems = items.map { item ->
            val matches = if (item.nameBn == "ইশা") {
                nowTime.isAfter(ishaStart) || nowTime.isBefore(fajrStart)
            } else {
                (nowTime.isAfter(item.startDateTime.toLocalTime()) || nowTime == item.startDateTime.toLocalTime()) &&
                        nowTime.isBefore(item.endDateTime.toLocalTime())
            }
            if (matches) {
                currentWakt = item.nameBn
                endOfCurrent = item.endDateTime
                startOfCurrent = item.startDateTime
            }
            item.copy(isCurrent = matches)
        }

        // Check if after midnight until Fajr -> Tahajjud
        val isTahajjudTime = (nowTime.isAfter(LocalTime.of(0, 0)) || nowTime == LocalTime.of(0, 0)) && nowTime.isBefore(fajrStart)
        val displayCurrentWakt = if (isTahajjudTime) "তাহাজ্জুদ" else currentWakt

        // Remaining time calculation
        val remainingSeconds = max(0L, ChronoUnit.SECONDS.between(now, endOfCurrent))
        val remHours = (remainingSeconds / 3600)
        val remMins = ((remainingSeconds % 3600) / 60)
        val remSecs = (remainingSeconds % 60)
        val remainingTimeBn = "%02d:%02d:%02d".format(remHours, remMins, remSecs).toBnDigits()

        val totalDurationSeconds = max(1L, ChronoUnit.SECONDS.between(startOfCurrent, endOfCurrent))
        val elapsedSeconds = max(0L, ChronoUnit.SECONDS.between(startOfCurrent, now))
        val progress = (elapsedSeconds.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0.05f, 1.0f)

        // Sehri & Iftar times
        val sehriTime = fajrStart.minusMinutes(5)
        val sehriBn = formatBn(sehriTime)
        val iftarBn = formatBn(maghribStart)

        // Tahajjud: midnight (12:00 AM) to fajr start
        val tahajjudStart = LocalTime.of(0, 0)
        val tahajjudEnd = fajrStart.minusMinutes(10)
        val tahajjudTimeBn = "${formatBn(tahajjudStart)} – ${formatBn(tahajjudEnd)}"

        // Charch / Chasht (Ishraq & Chasht): approx 20 mins after sunrise to 15 mins before Dhuhr
        val chashtStart = sunriseTime.plusMinutes(20)
        val chashtEnd = dhuhrStart.minusMinutes(15)
        val chashtTimeBn = "${formatBn(chashtStart)} – ${formatBn(chashtEnd)}"

        // Salater Nisiddho Shomoy (Forbidden Prayer Times):
        // 1. সূর্যোদয়কালীন: সূর্যোদয় থেকে ২০ মিনিট পর্যন্ত
        // 2. ঠিক দ্বিপ্রহর: যুহরের ওয়াক্ত শুরু হওয়ার পূর্ববর্তী প্রায় ১০-১২ মিনিট (সূর্য মাথার উপরে অবস্থানকালে)
        // 3. সূর্যাস্তকালীন: সূর্যাস্তের পূর্ববর্তী প্রায় ১৫ মিনিট থেকে সূর্যাস্ত পর্যন্ত (আসর সালাত ব্যতীত অন্য সালাত নিষিদ্ধ)
        val forbiddenTimes = listOf(
            ForbiddenPrayerTime(
                titleBn = "সূর্যোদয়কালীন",
                timeRangeBn = "${formatBn(sunriseTime)} – ${formatBn(sunriseTime.plusMinutes(20))}"
            ),
            ForbiddenPrayerTime(
                titleBn = "দ্বিপ্রহর (সূর্য মধ্যাকাশে)",
                timeRangeBn = "${formatBn(dhuhrStart.minusMinutes(12))} – ${formatBn(dhuhrStart)}"
            ),
            ForbiddenPrayerTime(
                titleBn = "সূর্যাস্তকালীন",
                timeRangeBn = "${formatBn(sunsetTime.minusMinutes(15))} – ${formatBn(sunsetTime)}"
            )
        )

        return PrayerTimesResult(
            districtNameBn = districtNameBn,
            dateBn = "",
            currentWaktNameBn = displayCurrentWakt,
            nextWaktNameBn = nextWakt,
            remainingTimeFormatted = remainingTimeBn,
            remainingProgress = progress,
            sunriseTimeBn = formatBn(sunriseTime),
            sunsetTimeBn = formatBn(sunsetTime),
            sehriTimeBn = sehriBn,
            iftarTimeBn = iftarBn,
            tahajjudTimeBn = tahajjudTimeBn,
            chashtTimeBn = chashtTimeBn,
            forbiddenTimes = forbiddenTimes,
            prayerList = mappedItems
        )
    }
}
