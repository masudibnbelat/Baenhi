package com.example.baenhi.domain.prayer

import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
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
    val titleBn: String,         // e.g. "১. সূর্যোদয়কালীন", "২. ঠিক দ্বিপ্রহর (সূর্য মাথার উপরে)", "৩. সূর্যাস্তকালীন"
    val titleEn: String = "",
    val timeRangeBn: String,     // e.g. "০৫:৪৭ – ০৬:০৭"
    val timeRangeEn: String = "",
    val subtitleBn: String = "", // e.g. "সূর্যোদয়ের সময় থেকে ২০ মিনিট পর্যন্ত সালাত আদায় নিষিদ্ধ"
    val subtitleEn: String = ""
)

data class PrayerTimesResult(
    val districtNameBn: String,
    val districtNameEn: String = "Sirajganj",
    val dateBn: String,          // "বুধ, ২৬ রবিউল আউয়াল / ০৯ সেপ্টেম্বর, ২৫ ভাদ্র"
    val currentWaktNameBn: String, // e.g. "আসর" or "তাহাজ্জুদ"
    val currentWaktNameEn: String = "Asr",
    val nextWaktNameBn: String,
    val nextWaktNameEn: String = "Maghrib",
    val countdownEnd: LocalDateTime,
    val remainingTimeFormatted: String, // e.g. "০০:১৬:৩৬"
    val remainingTimeFormattedEn: String = "00:16:36",
    val remainingProgress: Float, // 0.0f to 1.0f for prayer waqt progress
    val isDaylight: Boolean = true, // Daytime vs Nighttime
    val celestialProgress: Float = 0.5f, // 0.0f (rise/horizon left) -> 0.5f (zenith top) -> 1.0f (set/horizon right)
    val waktStatusLabelBn: String = "ওয়াক্ত শেষ হতে বাকি",
    val waktStatusLabelEn: String = "Time Remaining",
    val isFardWaktActive: Boolean = true,
    val sunriseTimeBn: String,
    val sunriseTimeEn: String = "",
    val sunsetTimeBn: String,
    val sunsetTimeEn: String = "",
    val sehriTimeBn: String,     // শেষ সময় (Fajr start - 5 min)
    val sehriTimeEn: String = "",
    val iftarTimeBn: String,     // Sunset / Maghrib start
    val iftarTimeEn: String = "",
    val tahajjudTimeBn: String,  // তাহাজ্জুদ সময়সীমা (রাত ১২:০০ - ফজর পূর্ব)
    val tahajjudTimeEn: String = "",
    val chashtTimeBn: String,    // চাশত/ইশরাক সময়সীমা (সূর্যোদয়ের ২০ মি. পর - দ্বিপ্রহরের পূর্ব)
    val chashtTimeEn: String = "",
    val forbiddenTimes: List<ForbiddenPrayerTime>, // সালাতের নিষিদ্ধ সময়সমূহ
    val prayerList: List<PrayerTimeItem>
)

data class OnlinePrayerTimes(
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime
)

object PrayerTimesCalculator {

    // Internet-synced times (Aladhan, Karachi/Hanafi) override the
    // offline calculation when available for that district+date.
    private val onlineTimes = java.util.concurrent.ConcurrentHashMap<String, OnlinePrayerTimes>()

    fun setOnlineTimes(districtNameBn: String, date: LocalDate, times: OnlinePrayerTimes) {
        onlineTimes["$districtNameBn|$date"] = times
    }

    fun hasOnlineTimes(districtNameBn: String, date: LocalDate): Boolean =
        onlineTimes.containsKey("$districtNameBn|$date")

    internal fun roundedClockTime(hours: Double): LocalTime {
        val minute = Math.floorMod((hours * 60).roundToInt(), 1440)
        return LocalTime.of(minute / 60, minute % 60)
    }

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

        fun toTime(decimalHours: Double): LocalTime = roundedClockTime(decimalHours)

        val online = onlineTimes["$districtNameBn|$today"]
        val fajrStart = online?.fajr ?: toTime(fajrHours)
        val sunriseTime = online?.sunrise ?: toTime(sunriseHours)
        val sunsetTime = online?.maghrib ?: toTime(sunsetHours)
        val dhuhrStart = online?.dhuhr ?: toTime(dhuhrHours)
        val asrStart = online?.asr ?: toTime(asrHours)
        val maghribStart = online?.maghrib ?: toTime(maghribHours)
        val ishaStart = online?.isha ?: toTime(ishaHours)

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

        // Format to 12-hour format with natural Bengali time of day: ভোর, সকাল, দুপুর, বিকাল, সন্ধ্যা, রাত
        fun formatBn(time: LocalTime): String {
            val h12 = if (time.hour % 12 == 0) 12 else time.hour % 12
            val period = when (time.hour) {
                in 4..5 -> "ভোর"
                in 6..11 -> "সকাল"
                in 12..14 -> "দুপুর"
                in 15..17 -> "বিকাল"
                in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            return "$period %02d:%02d".format(h12, time.minute).toBnDigits()
        }

        fun formatEn(time: LocalTime): String {
            val h12 = if (time.hour % 12 == 0) 12 else time.hour % 12
            val amPm = if (time.hour < 12) "AM" else "PM"
            return "%02d:%02d %s".format(h12, time.minute, amPm)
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

        val nowTime = now.toLocalTime()
        val sunrise20 = sunriseTime.plusMinutes(20)
        val dhuhrMinus12 = dhuhrStart.minusMinutes(12)

        // Determine if any of the 5 daily obligatory prayers is actively ongoing
        val isFajrActive = (nowTime >= fajrStart) && nowTime.isBefore(fajrEnd)
        val isDhuhrActive = (nowTime >= dhuhrStart) && nowTime.isBefore(dhuhrEnd)
        val isAsrActive = (nowTime >= asrStart) && nowTime.isBefore(asrEnd)
        val isMaghribActive = (nowTime >= maghribStart) && nowTime.isBefore(maghribEnd)
        val isIshaActive = (nowTime >= ishaStart) // From Isha start until midnight

        val mappedItems = listOf(
            fajrItem.copy(isCurrent = isFajrActive),
            dhuhrItem.copy(isCurrent = isDhuhrActive),
            asrItem.copy(isCurrent = isAsrActive),
            maghribItem.copy(isCurrent = isMaghribActive),
            ishaItem.copy(isCurrent = isIshaActive)
        )

        // Comprehensive 24-hour timeline analysis
        val displayCurrentWakt: String
        val currentWaktEn: String
        val nextWakt: String
        val nextWaktEn: String
        val statusLabelBn: String
        val statusLabelEn: String
        val startOfCurrent: LocalDateTime
        val endOfCurrent: LocalDateTime
        val isFardActive: Boolean

        when {
            // 1. Midnight (00:00) to Fajr Start -> Tahajjud
            nowTime.isBefore(fajrStart) -> {
                displayCurrentWakt = "তাহাজ্জুদ"
                currentWaktEn = "Tahajjud"
                nextWakt = "ফজর"
                nextWaktEn = "Fajr"
                statusLabelBn = "ফজর শুরু হতে বাকি"
                statusLabelEn = "Until Fajr"
                startOfCurrent = toDateTime(LocalTime.MIDNIGHT)
                endOfCurrent = toDateTime(fajrStart)
                isFardActive = false
            }
            // 2. Fajr Waqt (fajrStart to fajrEnd)
            isFajrActive -> {
                displayCurrentWakt = "ফজর"
                currentWaktEn = "Fajr"
                nextWakt = "যুহর"
                nextWaktEn = "Dhuhr"
                statusLabelBn = "ওয়াক্ত শেষ হতে বাকি"
                statusLabelEn = "Time Remaining"
                startOfCurrent = toDateTime(fajrStart)
                endOfCurrent = toDateTime(fajrEnd)
                isFardActive = true
            }
            // 3. Sunrise forbidden period (fajrEnd to sunrise + 20 min)
            nowTime.isBefore(sunrise20) -> {
                displayCurrentWakt = "সূর্যোদয় (সালাত নিষিদ্ধ)"
                currentWaktEn = "Sunrise (Forbidden)"
                nextWakt = "ইশরাক ও চাশত"
                nextWaktEn = "Ishraq / Chasht"
                statusLabelBn = "ইশরাক শুরু হতে বাকি"
                statusLabelEn = "Until Ishraq"
                startOfCurrent = toDateTime(fajrEnd)
                endOfCurrent = toDateTime(sunrise20)
                isFardActive = false
            }
            // 4. Ishraq & Chasht (morning till solar noon, e.g. 11:00 AM)
            nowTime.isBefore(dhuhrMinus12) -> {
                displayCurrentWakt = "ইশরাক ও চাশত"
                currentWaktEn = "Ishraq / Chasht"
                nextWakt = "যুহর"
                nextWaktEn = "Dhuhr"
                statusLabelBn = "যুহর শুরু হতে বাকি"
                statusLabelEn = "Until Dhuhr"
                startOfCurrent = toDateTime(sunrise20)
                endOfCurrent = toDateTime(dhuhrStart)
                isFardActive = false
            }
            // 5. Solar Noon / Zawaal (10-12 mins before Dhuhr -> forbidden)
            nowTime.isBefore(dhuhrStart) -> {
                displayCurrentWakt = "দ্বিপ্রহর (সালাত নিষিদ্ধ)"
                currentWaktEn = "Solar Noon (Forbidden)"
                nextWakt = "যুহর"
                nextWaktEn = "Dhuhr"
                statusLabelBn = "যুহর শুরু হতে বাকি"
                statusLabelEn = "Until Dhuhr"
                startOfCurrent = toDateTime(dhuhrMinus12)
                endOfCurrent = toDateTime(dhuhrStart)
                isFardActive = false
            }
            // 6. Dhuhr Waqt (dhuhrStart to dhuhrEnd)
            isDhuhrActive -> {
                displayCurrentWakt = "যুহর"
                currentWaktEn = "Dhuhr"
                nextWakt = "আসর"
                nextWaktEn = "Asr"
                statusLabelBn = "ওয়াক্ত শেষ হতে বাকি"
                statusLabelEn = "Time Remaining"
                startOfCurrent = toDateTime(dhuhrStart)
                endOfCurrent = toDateTime(dhuhrEnd)
                isFardActive = true
            }
            // 7. Transition between Dhuhr end and Asr start (if any)
            nowTime.isBefore(asrStart) -> {
                displayCurrentWakt = "যুহর সমাপ্তি"
                currentWaktEn = "Dhuhr Ending"
                nextWakt = "আসর"
                nextWaktEn = "Asr"
                statusLabelBn = "আসর শুরু হতে বাকি"
                statusLabelEn = "Until Asr"
                startOfCurrent = toDateTime(dhuhrEnd)
                endOfCurrent = toDateTime(asrStart)
                isFardActive = false
            }
            // 8. Asr Waqt (asrStart to asrEnd)
            isAsrActive -> {
                displayCurrentWakt = "আসর"
                currentWaktEn = "Asr"
                nextWakt = "মাগরিব"
                nextWaktEn = "Maghrib"
                statusLabelBn = "ওয়াক্ত শেষ হতে বাকি"
                statusLabelEn = "Time Remaining"
                startOfCurrent = toDateTime(asrStart)
                endOfCurrent = toDateTime(asrEnd)
                isFardActive = true
            }
            // 9. Sunset forbidden period (asrEnd to maghribStart)
            nowTime.isBefore(maghribStart) -> {
                displayCurrentWakt = "সূর্যাস্ত (সালাত নিষিদ্ধ)"
                currentWaktEn = "Sunset (Forbidden)"
                nextWakt = "মাগরিব"
                nextWaktEn = "Maghrib"
                statusLabelBn = "মাগরিব ও ইফতার বাকি"
                statusLabelEn = "Until Maghrib"
                startOfCurrent = toDateTime(asrEnd)
                endOfCurrent = toDateTime(maghribStart)
                isFardActive = false
            }
            // 10. Maghrib Waqt (maghribStart to maghribEnd)
            isMaghribActive -> {
                displayCurrentWakt = "মাগরিব"
                currentWaktEn = "Maghrib"
                nextWakt = "ইশা"
                nextWaktEn = "Isha"
                statusLabelBn = "ওয়াক্ত শেষ হতে বাকি"
                statusLabelEn = "Time Remaining"
                startOfCurrent = toDateTime(maghribStart)
                endOfCurrent = toDateTime(maghribEnd)
                isFardActive = true
            }
            // 11. Transition between Maghrib end and Isha start (if any)
            nowTime.isBefore(ishaStart) -> {
                displayCurrentWakt = "মাগরিব সমাপ্তি"
                currentWaktEn = "Maghrib Ending"
                nextWakt = "ইশা"
                nextWaktEn = "Isha"
                statusLabelBn = "ইশা শুরু হতে বাকি"
                statusLabelEn = "Until Isha"
                startOfCurrent = toDateTime(maghribEnd)
                endOfCurrent = toDateTime(ishaStart)
                isFardActive = false
            }
            // 12. Isha Waqt (ishaStart until midnight)
            else -> {
                displayCurrentWakt = "ইশা"
                currentWaktEn = "Isha"
                nextWakt = "তাহাজ্জুদ"
                nextWaktEn = "Tahajjud"
                statusLabelBn = "ওয়াক্ত শেষ হতে বাকি"
                statusLabelEn = "Time Remaining"
                startOfCurrent = toDateTime(ishaStart)
                endOfCurrent = toDateTime(fajrStart, isTomorrow = true)
                isFardActive = true
            }
        }

        // Remaining time calculation
        val remainingSeconds = max(0L, ChronoUnit.SECONDS.between(now, endOfCurrent))
        val remHours = (remainingSeconds / 3600)
        val remMins = ((remainingSeconds % 3600) / 60)
        val remSecs = (remainingSeconds % 60)
        val remainingTimeBn = "%02d:%02d:%02d".format(remHours, remMins, remSecs).toBnDigits()
        val remainingTimeEn = "%02d:%02d:%02d".format(remHours, remMins, remSecs)

        val totalDurationSeconds = max(1L, ChronoUnit.SECONDS.between(startOfCurrent, endOfCurrent))
        val elapsedSeconds = max(0L, ChronoUnit.SECONDS.between(startOfCurrent, now))
        val progress = (elapsedSeconds.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0.05f, 1.0f)

        // Sunrise & Sunset DateTime
        val sunriseDT = LocalDateTime.of(today, sunriseTime)
        val sunsetDT = LocalDateTime.of(today, sunsetTime)

        val isDaylight = !now.isBefore(sunriseDT) && now.isBefore(sunsetDT)

        val celestialProgress: Float = if (isDaylight) {
            val totalSecs = max(1L, ChronoUnit.SECONDS.between(sunriseDT, sunsetDT))
            val elapsedSecs = max(0L, ChronoUnit.SECONDS.between(sunriseDT, now))
            (elapsedSecs.toFloat() / totalSecs.toFloat()).coerceIn(0f, 1f)
        } else {
            val (nightStartDT, nightEndDT) = if (now.isBefore(sunriseDT)) {
                Pair(sunsetDT.minusDays(1), sunriseDT)
            } else {
                Pair(sunsetDT, sunriseDT.plusDays(1))
            }
            val totalNightSecs = max(1L, ChronoUnit.SECONDS.between(nightStartDT, nightEndDT))
            val elapsedNightSecs = max(0L, ChronoUnit.SECONDS.between(nightStartDT, now))
            (elapsedNightSecs.toFloat() / totalNightSecs.toFloat()).coerceIn(0f, 1f)
        }

        // Sehri & Iftar times
        val sehriTime = fajrStart.minusMinutes(5)
        val sehriBn = formatBn(sehriTime)
        val sehriEn = formatEn(sehriTime)
        val iftarBn = formatBn(maghribStart)
        val iftarEn = formatEn(maghribStart)

        // Tahajjud: midnight (12:00 AM) to fajr start
        val tahajjudStart = LocalTime.of(0, 0)
        val tahajjudEnd = fajrStart.minusMinutes(10)
        val tahajjudTimeBn = "${formatBn(tahajjudStart)} – ${formatBn(tahajjudEnd)}"
        val tahajjudTimeEn = "${formatEn(tahajjudStart)} – ${formatEn(tahajjudEnd)}"

        // Charch / Chasht (Ishraq & Chasht): approx 20 mins after sunrise to 15 mins before Dhuhr
        val chashtStart = sunriseTime.plusMinutes(20)
        val chashtEnd = dhuhrStart.minusMinutes(15)
        val chashtTimeBn = "${formatBn(chashtStart)} – ${formatBn(chashtEnd)}"
        val chashtTimeEn = "${formatEn(chashtStart)} – ${formatEn(chashtEnd)}"

        // Salater Nisiddho Shomoy (Forbidden Prayer Times):
        // 1. সূর্যোদয়কালীন: সূর্যোদয় থেকে ২০ মিনিট পর্যন্ত
        // 2. ঠিক দ্বিপ্রহর: যুহরের ওয়াক্ত শুরু হওয়ার পূর্ববর্তী প্রায় ১০-১২ মিনিট (সূর্য মাথার উপরে অবস্থানকালে)
        // 3. সূর্যাস্তকালীন: সূর্যাস্তের পূর্ববর্তী প্রায় ১৫ মিনিট থেকে সূর্যাস্ত পর্যন্ত (আসর সালাত ব্যতীত অন্য সালাত নিষিদ্ধ)
        val forbiddenTimes = listOf(
            ForbiddenPrayerTime(
                titleBn = "১. সূর্যোদয়কালীন",
                titleEn = "1. At Sunrise",
                timeRangeBn = "${formatBn(sunriseTime)} – ${formatBn(sunriseTime.plusMinutes(20))}",
                timeRangeEn = "${formatEn(sunriseTime)} – ${formatEn(sunriseTime.plusMinutes(20))}",
                subtitleBn = "সূর্যোদয়ের সময় থেকে ২০ মিনিট পর্যন্ত সালাত আদায় নিষিদ্ধ",
                subtitleEn = "Prohibited from sunrise until 20 minutes after"
            ),
            ForbiddenPrayerTime(
                titleBn = "২. ঠিক দ্বিপ্রহর (সূর্য মাথার উপরে)",
                titleEn = "2. Solar Noon (Sun at Zenith)",
                timeRangeBn = "${formatBn(dhuhrStart.minusMinutes(12))} – ${formatBn(dhuhrStart)}",
                timeRangeEn = "${formatEn(dhuhrStart.minusMinutes(12))} – ${formatEn(dhuhrStart)}",
                subtitleBn = "যুহরের ওয়াক্ত শুরুর পূর্ববর্তী ১০-১২ মিনিট",
                subtitleEn = "10-12 minutes prior to the start of Dhuhr"
            ),
            ForbiddenPrayerTime(
                titleBn = "৩. সূর্যাস্তকালীন",
                titleEn = "3. At Sunset",
                timeRangeBn = "${formatBn(sunsetTime.minusMinutes(15))} – ${formatBn(sunsetTime)}",
                timeRangeEn = "${formatEn(sunsetTime.minusMinutes(15))} – ${formatEn(sunsetTime)}",
                subtitleBn = "সূর্যাস্তের পূর্ববর্তী ১৫ মিনিট (আসর ব্যতীত অন্য সালাত নিষিদ্ধ)",
                subtitleEn = "15 minutes before sunset (Only ongoing Asr permitted)"
            )
        )

        val districtCoordinates = BangladeshSunTithiCalculator.DISTRICTS.find { it.nameBn == districtNameBn }
        val districtNameEn = districtCoordinates?.nameEn ?: districtNameBn

        return PrayerTimesResult(
            districtNameBn = districtNameBn,
            districtNameEn = districtNameEn,
            dateBn = "",
            currentWaktNameBn = displayCurrentWakt,
            currentWaktNameEn = currentWaktEn,
            nextWaktNameBn = nextWakt,
            nextWaktNameEn = nextWaktEn,
            countdownEnd = endOfCurrent,
            remainingTimeFormatted = remainingTimeBn,
            remainingTimeFormattedEn = remainingTimeEn,
            remainingProgress = progress,
            isDaylight = isDaylight,
            celestialProgress = celestialProgress,
            waktStatusLabelBn = statusLabelBn,
            waktStatusLabelEn = statusLabelEn,
            isFardWaktActive = isFardActive,
            sunriseTimeBn = formatBn(sunriseTime),
            sunriseTimeEn = formatEn(sunriseTime),
            sunsetTimeBn = formatBn(sunsetTime),
            sunsetTimeEn = formatEn(sunsetTime),
            sehriTimeBn = sehriBn,
            sehriTimeEn = sehriEn,
            iftarTimeBn = iftarBn,
            iftarTimeEn = iftarEn,
            tahajjudTimeBn = tahajjudTimeBn,
            tahajjudTimeEn = tahajjudTimeEn,
            chashtTimeBn = chashtTimeBn,
            chashtTimeEn = chashtTimeEn,
            forbiddenTimes = forbiddenTimes,
            prayerList = mappedItems
        )
    }
}
