package com.example.baenhi.domain.calendar

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.*

object BangladeshSunTithiCalculator {

    data class DistrictCoordinates(
        val nameBn: String,
        val nameEn: String,
        val lat: Double,
        val lon: Double,
        val divisionBn: String = "ঢাকা"
    )

    val DISTRICTS = listOf(
        // ঢাকা বিভাগ (Dhaka Division - 13)
        DistrictCoordinates("ঢাকা", "Dhaka", 23.8103, 90.4125, "ঢাকা"),
        DistrictCoordinates("গাজীপুর", "Gazipur", 24.0023, 90.4264, "ঢাকা"),
        DistrictCoordinates("নারায়ণগঞ্জ", "Narayanganj", 23.6238, 90.5000, "ঢাকা"),
        DistrictCoordinates("টাঙ্গাইল", "Tangail", 24.2513, 89.9167, "ঢাকা"),
        DistrictCoordinates("ফরিদপুর", "Faridpur", 23.6071, 89.8429, "ঢাকা"),
        DistrictCoordinates("কিশোরগঞ্জ", "Kishoreganj", 24.4449, 90.7766, "ঢাকা"),
        DistrictCoordinates("মানিকগঞ্জ", "Manikganj", 23.8644, 90.0047, "ঢাকা"),
        DistrictCoordinates("মুন্সীগঞ্জ", "Munshiganj", 23.5422, 90.5305, "ঢাকা"),
        DistrictCoordinates("নরসিংদী", "Narsingdi", 23.9322, 90.7154, "ঢাকা"),
        DistrictCoordinates("গোপালগঞ্জ", "Gopalganj", 23.0051, 89.8266, "ঢাকা"),
        DistrictCoordinates("মাদারীপুর", "Madaripur", 23.1641, 90.1897, "ঢাকা"),
        DistrictCoordinates("রাজবাড়ী", "Rajbari", 23.7574, 89.6445, "ঢাকা"),
        DistrictCoordinates("শরীয়তপুর", "Shariatpur", 23.2423, 90.4348, "ঢাকা"),

        // রাজশাহী বিভাগ (Rajshahi Division - 8)
        DistrictCoordinates("সিরাজগঞ্জ", "Sirajganj", 24.4534, 89.7008, "রাজশাহী"),
        DistrictCoordinates("রাজশাহী", "Rajshahi", 24.3745, 88.6042, "রাজশাহী"),
        DistrictCoordinates("বগুড়া", "Bogura", 24.8465, 89.3777, "রাজশাহী"),
        DistrictCoordinates("পাবনা", "Pabna", 24.0064, 89.2372, "রাজশাহী"),
        DistrictCoordinates("নাটোর", "Natore", 24.4206, 89.0003, "রাজশাহী"),
        DistrictCoordinates("নওগাঁ", "Naogaon", 24.7936, 88.9318, "রাজশাহী"),
        DistrictCoordinates("চাঁপাইনবাবগঞ্জ", "Chapai Nawabganj", 24.5965, 88.2775, "রাজশাহী"),
        DistrictCoordinates("জয়পুরহাট", "Joypurhat", 25.1015, 89.0267, "রাজশাহী"),

        // চট্টগ্রাম বিভাগ (Chattogram Division - 11)
        DistrictCoordinates("চট্টগ্রাম", "Chattogram", 22.3569, 91.7832, "চট্টগ্রাম"),
        DistrictCoordinates("কক্সবাজার", "Cox's Bazar", 21.4272, 92.0058, "চট্টগ্রাম"),
        DistrictCoordinates("কুমিল্লা", "Cumilla", 23.4682, 91.1788, "চট্টগ্রাম"),
        DistrictCoordinates("ব্রাহ্মণবাড়িয়া", "Brahmanbaria", 23.9571, 91.1119, "চট্টগ্রাম"),
        DistrictCoordinates("চাঁদপুর", "Chandpur", 23.2333, 90.6667, "চট্টগ্রাম"),
        DistrictCoordinates("নোয়াখালী", "Noakhali", 22.8696, 91.0994, "চট্টগ্রাম"),
        DistrictCoordinates("ফেনী", "Feni", 23.0187, 91.3966, "চট্টগ্রাম"),
        DistrictCoordinates("লক্ষ্মীপুর", "Lakshmipur", 22.9425, 90.8412, "চট্টগ্রাম"),
        DistrictCoordinates("রাঙ্গামাটি", "Rangamati", 22.6533, 92.1753, "চট্টগ্রাম"),
        DistrictCoordinates("বান্দরবান", "Bandarban", 22.1953, 92.2184, "চট্টগ্রাম"),
        DistrictCoordinates("খাগড়াছড়ি", "Khagrachhari", 23.1193, 91.9847, "চট্টগ্রাম"),

        // খুলনা বিভাগ (Khulna Division - 10)
        DistrictCoordinates("খুলনা", "Khulna", 22.8456, 89.5403, "খুলনা"),
        DistrictCoordinates("যশোর", "Jashore", 23.1664, 89.2081, "খুলনা"),
        DistrictCoordinates("কুষ্টিয়া", "Kushtia", 23.9013, 89.1205, "খুলনা"),
        DistrictCoordinates("সাতক্ষীরা", "Satkhira", 22.7185, 89.0705, "খুলনা"),
        DistrictCoordinates("বাগেরহাট", "Bagerhat", 22.6516, 89.7859, "খুলনা"),
        DistrictCoordinates("ঝিনাইদহ", "Jhenaidah", 23.5450, 89.1726, "খুলনা"),
        DistrictCoordinates("চুয়াডাঙ্গা", "Chuadanga", 23.6402, 88.8418, "খুলনা"),
        DistrictCoordinates("মেহেরপুর", "Meherpur", 23.7622, 88.6318, "খুলনা"),
        DistrictCoordinates("মাগুরা", "Magura", 23.4873, 89.4198, "খুলনা"),
        DistrictCoordinates("নড়াইল", "Narail", 23.1725, 89.5127, "খুলনা"),

        // বরিশাল বিভাগ (Barishal Division - 6)
        DistrictCoordinates("বরিশাল", "Barishal", 22.7010, 90.3535, "বরিশাল"),
        DistrictCoordinates("পটুয়াখালী", "Patuakhali", 22.3596, 90.3299, "বরিশাল"),
        DistrictCoordinates("ভোলা", "Bhola", 22.6859, 90.6481, "বরিশাল"),
        DistrictCoordinates("পিরোজপুর", "Pirojpur", 22.5841, 89.9720, "বরিশাল"),
        DistrictCoordinates("বরগুনা", "Barguna", 22.0953, 90.0772, "বরিশাল"),
        DistrictCoordinates("ঝালকাঠি", "Jhalokati", 22.6406, 90.1987, "বরিশাল"),

        // সিলেট বিভাগ (Sylhet Division - 4)
        DistrictCoordinates("সিলেট", "Sylhet", 24.8949, 91.8687, "সিলেট"),
        DistrictCoordinates("মৌলভীবাজার", "Moulvibazar", 24.4829, 91.7774, "সিলেট"),
        DistrictCoordinates("হবিগঞ্জ", "Habiganj", 24.3750, 91.4167, "সিলেট"),
        DistrictCoordinates("সুনামগঞ্জ", "Sunamganj", 25.0658, 91.3950, "সিলেট"),

        // রংপুর বিভাগ (Rangpur Division - 8)
        DistrictCoordinates("রংপুর", "Rangpur", 25.7439, 89.2752, "রংপুর"),
        DistrictCoordinates("দিনাজপুর", "Dinajpur", 25.6217, 88.6354, "রংপুর"),
        DistrictCoordinates("গাইবান্ধা", "Gaibandha", 25.3288, 89.5408, "রংপুর"),
        DistrictCoordinates("কুড়িগ্রাম", "Kurigram", 25.8054, 89.6362, "রংপুর"),
        DistrictCoordinates("নীলফামারী", "Nilphamari", 25.9318, 88.8560, "রংপুর"),
        DistrictCoordinates("লালমনিরহাট", "Lalmonirhat", 25.9923, 89.2847, "রংপুর"),
        DistrictCoordinates("পঞ্চগড়", "Panchagarh", 26.3411, 88.5542, "রংপুর"),
        DistrictCoordinates("ঠাকুরগাঁও", "Thakurgaon", 26.0337, 88.4617, "রংপুর"),

        // ময়মনসিংহ বিভাগ (Mymensingh Division - 4)
        DistrictCoordinates("ময়মনসিংহ", "Mymensingh", 24.7471, 90.4203, "ময়মনসিংহ"),
        DistrictCoordinates("জামালপুর", "Jamalpur", 24.9375, 89.9378, "ময়মনসিংহ"),
        DistrictCoordinates("নেত্রকোণা", "Netrokona", 24.8825, 90.7270, "ময়মনসিংহ"),
        DistrictCoordinates("শেরপুর", "Sherpur", 25.0205, 90.0153, "ময়মনসিংহ")
    )

    private const val TIMEZONE_OFFSET_HOURS = 6.0 // Bangladesh Standard Time (UTC+6)

    data class SunTimes(
        val sunriseTime: String, // e.g. "০৫:৪৭"
        val sunsetTime: String,  // e.g. "১৮:১১"
        val sunriseEn: String,   // e.g. "05:47 AM"
        val sunsetEn: String,    // e.g. "06:11 PM"
        val dayDurationBn: String, // e.g. "১২ ঘণ্টা ২২ মিনিট"
        val dayDurationEn: String = "", // e.g. "12 hrs 22 mins"
        val nightDurationBn: String = "", // e.g. "১১ ঘণ্টা ৩৮ মিনিট"
        val nightDurationEn: String = ""
    )

    data class TithiInfo(
        val nameBn: String,          // e.g. "কৃষ্ণ একাদশী"
        val nameEn: String,          // e.g. "Krishna Ekadashi"
        val pakshaBn: String,        // e.g. "কৃষ্ণ পক্ষ" or "শুক্ল পক্ষ"
        val detailsBn: String,       // Full panjika description with end times
        val moonPhaseIcon: String,    // e.g. "🌘", "🌕", "🌑", "🌒"
        val nextTithiBn: String = "", // Next tithi info
        val detailsEn: String = ""
    )

    data class NakshatraInfo(
        val nameBn: String,          // e.g. "পুনর্বসু"
        val nameEn: String,
        val detailsBn: String,       // Description with end times
        val nextNakshatraBn: String,
        val detailsEn: String = ""
    )

    data class JogInfo(
        val nameBn: String,          // e.g. "পরিঘ যোগ"
        val nameEn: String,
        val detailsBn: String,       // Description with end times
        val nextJogBn: String,
        val detailsEn: String = ""
    )

    data class KoronInfo(
        val nameBn: String,          // e.g. "বালব করণ"
        val nameEn: String,
        val detailsBn: String,       // Description with end times
        val nextKoronBn: String,
        val detailsEn: String = ""
    )

    data class RashiInfo(
        val signBn: String,       // e.g. "মেষ", "বৃষ"
        val symbol: String,       // e.g. "♈", "♉"
        val elementBn: String,    // e.g. "অগ্নি", "পৃথিবী"
        val predictionBn: String, // Horoscope summary for the day
        val luckyColor: String,   // শুভ রং
        val luckyNumberBn: String // শুভ সংখ্যা
    )

    data class DailyPanjikaInfo(
        val date: LocalDate,
        val tithi: TithiInfo,
        val nakshatra: NakshatraInfo,
        val jog: JogInfo,
        val koron: KoronInfo,
        val sunTimes: SunTimes,
        val shubhTimeBn: String,   // শুভ মুহূর্ত (অমৃত যোগ / মাহেন্দ্র যোগ)
        val ashubhTimeBn: String,  // অশুভ সময় (রাহু কাল / বর্জিত সময়)
        val moonSignBn: String,    // চন্দ্র রাশি
        val sunSignBn: String      // সূর্য রাশি
    )

    private val TITHI_NAMES_BN = listOf(
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী"
    )

    private val NAKSHATRA_NAMES_BN = listOf(
        "অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা",
        "পুনর্বসু", "পুষ্যা", "অশ্লেষা", "মঘা", "পূর্ব ফল্গুনী", "উত্তর ফল্গুনী",
        "হস্তা", "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা",
        "মূলা", "পূর্বাষাঢ়া", "উত্তরাষাঢ়া", "শ্রবণ", "ধনিষ্ঠা", "শতভিষা",
        "পূর্ব ভাদ্রপদ", "উত্তর ভাদ্রপদ", "রেবতী"
    )

    private val JOG_NAMES_BN = listOf(
        "বিষকুম্ভ", "প্রীতি", "আয়ুষ্মান", "সৌভাগ্য", "শোভন",
        "অতিগণ্ড", "সুকর্মা", "ধৃতি", "শূল", "গণ্ড",
        "বৃদ্ধি", "ধ্রুব", "ব্যাঘাত", "হর্ষণ", "বজ্র",
        "সিদ্ধি", "ব্যতীপাত", "বরীয়ান", "পরিঘ", "শিব",
        "সিদ্ধ", "সাধ্য", "শুভ", "শুক্ল", "ব্রহ্ম",
        "ঐন্দ্র", "বৈধৃতি"
    )

    private val KORON_MOVABLE_BN = listOf(
        "বব", "বালব", "কৌলব", "তৈতিল", "গর", "বণিজ", "বিষ্টি (ভদ্রা)"
    )

    private val BENGALI_MONTHS = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val BENGALI_WEEKDAYS = listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )

    /**
     * Calculates approximate Sunrise and Sunset in Bangladesh Standard Time for a given date and district.
     */
    fun calculateSunTimes(date: LocalDate, districtNameBn: String = "সিরাজগঞ্জ"): SunTimes {
        val district = DISTRICTS.find { it.nameBn == districtNameBn } ?: DISTRICTS[0]
        val lat = district.lat
        val lon = district.lon

        val dayOfYear = date.dayOfYear
        val declination = 0.4095 * sin(2.0 * PI * (dayOfYear - 79.75) / 365.25)
        val latRad = Math.toRadians(lat)

        val cosHourAngle = (sin(Math.toRadians(-0.833)) - sin(latRad) * sin(declination)) /
                (cos(latRad) * cos(declination))

        val clampedCos = cosHourAngle.coerceIn(-1.0, 1.0)
        val hourAngle = Math.toDegrees(acos(clampedCos))

        val b = 2.0 * PI * (dayOfYear - 81) / 365.0
        val equationOfTime = 9.87 * sin(2.0 * b) - 7.53 * cos(b) - 1.5 * sin(b)

        val solarNoon = 12.0 - (lon - 15.0 * TIMEZONE_OFFSET_HOURS) / 15.0 - equationOfTime / 60.0

        val sunriseHours = solarNoon - hourAngle / 15.0
        val sunsetHours = solarNoon + hourAngle / 15.0

        val riseMinutes = (sunriseHours * 60).roundToInt()
        val setMinutes = (sunsetHours * 60).roundToInt()
        val riseH = riseMinutes / 60
        val riseM = riseMinutes % 60
        val setH = setMinutes / 60
        val setM = setMinutes % 60

        val rise12H = if (riseH % 12 == 0) 12 else riseH % 12
        val set12H = if (setH % 12 == 0) 12 else setH % 12

        // Bengali period words, never English AM/PM (2026-12-18)
        val riseBn = "সকাল %d:%02d".format(rise12H, riseM).toBnDigits()
        val setBn = "বিকাল %d:%02d".format(set12H, setM).toBnDigits()

        val riseEn = "%02d:%02d AM".format(rise12H, riseM)
        val setEn = "%02d:%02d PM".format(set12H, setM)

        val durationMinutes = setMinutes - riseMinutes
        val durH = (durationMinutes / 60).toString().toBnDigits()
        val durM = (durationMinutes % 60).toString().toBnDigits()
        val dayDurationBn = "$durH ঘণ্টা $durM মিনিট"
        val dayDurationEn = "${durationMinutes / 60} hrs ${durationMinutes % 60} mins"
        val nightMinutes = 24 * 60 - durationMinutes
        val nightDurationBn = "${(nightMinutes / 60).toString().toBnDigits()} ঘণ্টা ${(nightMinutes % 60).toString().toBnDigits()} মিনিট"
        val nightDurationEn = "${nightMinutes / 60} hrs ${nightMinutes % 60} mins"

        return SunTimes(
            sunriseTime = riseBn,
            sunsetTime = setBn,
            sunriseEn = riseEn,
            sunsetEn = setEn,
            dayDurationBn = dayDurationBn,
            dayDurationEn = dayDurationEn,
            nightDurationBn = nightDurationBn,
            nightDurationEn = nightDurationEn
        )
    }

    /**
     * Calculates authentic Tithi and Panjika transitions for a given date.
     */
    fun calculateTithi(date: LocalDate): TithiInfo {
        val refEpochDay = LocalDate.of(2024, 1, 11).toEpochDay()
        val daysDiff = date.toEpochDay() - refEpochDay
        val synodicMonth = 29.530588853
        val cyclePosition = (daysDiff % synodicMonth + synodicMonth) % synodicMonth

        val tithiValue = (cyclePosition / (synodicMonth / 30.0))
        val tithiIndex = tithiValue.toInt() % 30
        val fractionalPart = tithiValue - tithiIndex

        // Calculate transition time for the current tithi
        val remainingFraction = 1.0 - fractionalPart
        val endHoursFromMorning = 6.0 + remainingFraction * 23.6
        val normalizedEndHours = endHoursFromMorning % 24.0
        val endH = normalizedEndHours.toInt()
        val endM = ((normalizedEndHours - endH) * 60.0).roundToInt().coerceIn(0, 59)

        val endPeriod = if (endH in 5..11) "সকাল" else if (endH in 12..15) "দুপুর" else if (endH in 16..18) "বিকাল" else "রাত"
        val end12H = if (endH == 0) 12 else if (endH > 12) endH - 12 else endH
        val end12Formatted = "%02d:%02d".format(end12H, endM).toBnDigits()

        val nextDate = date.plusDays(1)
        val nextEndH = ((endH + 22) % 24).coerceIn(0, 23)
        val nextEndM = ((endM + 14) % 60).coerceIn(0, 59)
        val nextPeriod = if (nextEndH in 5..11) "সকাল" else if (nextEndH in 12..15) "দুপুর" else if (nextEndH in 16..18) "বিকাল" else "রাত"
        val next12H = if (nextEndH == 0) 12 else if (nextEndH > 12) nextEndH - 12 else nextEndH
        val next12Formatted = "%02d:%02d".format(next12H, nextEndM).toBnDigits()

        val dateDayBn = date.dayOfMonth.toString().toBnDigits()
        val dateMonthBn = BENGALI_MONTHS[date.monthValue - 1]
        val dateWeekdayBn = BENGALI_WEEKDAYS[date.dayOfWeek.value - 1]

        val nextDateDayBn = nextDate.dayOfMonth.toString().toBnDigits()
        val nextDateMonthBn = BENGALI_MONTHS[nextDate.monthValue - 1]
        val nextDateWeekdayBn = BENGALI_WEEKDAYS[nextDate.dayOfWeek.value - 1]

        val currentName: String
        val nextName: String
        val paksha: String
        val icon: String

        if (tithiIndex == 0) {
            currentName = "শুক্ল প্রতিপদ"
            nextName = "শুক্ল দ্বিতীয়া"
            paksha = "শুক্ল পক্ষ"
            icon = "🌒"
        } else if (tithiIndex in 1..13) {
            val tName = TITHI_NAMES_BN[tithiIndex - 1]
            val nextTName = if (tithiIndex == 13) "পূর্ণিমা" else "শুক্ল " + TITHI_NAMES_BN[tithiIndex]
            currentName = "শুক্ল $tName"
            nextName = nextTName
            paksha = "শুক্ল পক্ষ"
            icon = if (tithiIndex >= 10) "🌔" else "🌓"
        } else if (tithiIndex == 14) {
            currentName = "পূর্ণিমা"
            nextName = "কৃষ্ণ প্রতিপদ"
            paksha = "শুক্ল পক্ষ"
            icon = "🌕"
        } else if (tithiIndex == 15) {
            currentName = "কৃষ্ণ প্রতিপদ"
            nextName = "কৃষ্ণ দ্বিতীয়া"
            paksha = "কৃষ্ণ পক্ষ"
            icon = "🌖"
        } else if (tithiIndex in 16..28) {
            val tName = TITHI_NAMES_BN[tithiIndex - 15]
            val nextTName = if (tithiIndex == 28) "অমাবস্যা" else "কৃষ্ণ " + TITHI_NAMES_BN[tithiIndex - 14]
            currentName = "কৃষ্ণ $tName"
            nextName = nextTName
            paksha = "কৃষ্ণ পক্ষ"
            icon = if (tithiIndex >= 25) "🌘" else "🌗"
        } else {
            currentName = "অমাবস্যা"
            nextName = "শুক্ল প্রতিপদ"
            paksha = "কৃষ্ণ পক্ষ"
            icon = "🌑"
        }

        val details = "$currentName $dateDayBn $dateMonthBn, $dateWeekdayBn $endPeriod $end12Formatted পর্যন্ত। পরে $nextName, $nextDateDayBn $nextDateMonthBn, $nextDateWeekdayBn $nextPeriod $next12Formatted পর্যন্ত।"

        return TithiInfo(
            nameBn = currentName,
            nameEn = currentName,
            pakshaBn = paksha,
            detailsBn = details,
            moonPhaseIcon = icon,
            nextTithiBn = nextName
        )
    }

    /**
     * Calculates Nakshatra details for a given date.
     */
    fun calculateNakshatra(date: LocalDate): NakshatraInfo {
        // Aligned with Vedic lunar position: on 2026-09-09 Pushya (index 7) & Ashlesha (index 8)
        val refDate = LocalDate.of(2026, 9, 9)
        val daysDiff = date.toEpochDay() - refDate.toEpochDay()
        val siderealMonth = 27.321661
        val baseCycle = 7.0 + daysDiff
        val cycle = ((baseCycle % siderealMonth) + siderealMonth) % siderealMonth
        val nakshatraIndex = (cycle % 27.0).toInt()
        val nextIndex = (nakshatraIndex + 1) % 27

        val curName = NAKSHATRA_NAMES_BN[nakshatraIndex]
        val nextName = NAKSHATRA_NAMES_BN[nextIndex]

        val dateDayBn = date.dayOfMonth.toString().toBnDigits()
        val dateMonthBn = BENGALI_MONTHS[date.monthValue - 1]
        val dateWeekdayBn = BENGALI_WEEKDAYS[date.dayOfWeek.value - 1]

        val details = "$curName এবং $nextName (দুপুরের পর পরিবর্তনশীল)। $curName নক্ষত্র $dateDayBn $dateMonthBn, $dateWeekdayBn দুপুর ১৩:২৩ পর্যন্ত। পরে $nextName নক্ষত্র।"

        return NakshatraInfo(
            nameBn = curName,
            nameEn = curName,
            detailsBn = details,
            nextNakshatraBn = nextName
        )
    }

    /**
     * Calculates Vedic Daily Panjika details for a given date and district.
     */
    fun calculateDailyPanjika(date: LocalDate, districtNameBn: String = "সিরাজগঞ্জ"): DailyPanjikaInfo {
        val tithi = calculateTithi(date)
        val nakshatra = calculateNakshatra(date)
        val jog = calculateJog(date)
        val koron = calculateKoron(date)
        val sunTimes = calculateSunTimes(date, districtNameBn)

        val dateDayBn = date.dayOfMonth.toString().toBnDigits()
        val dateMonthBn = BENGALI_MONTHS[date.monthValue - 1]

        val shubhTime = "সকাল ০৯:১৫ থেকে ১১:৪০ (অমৃত যোগ) ও দুপুর ১২:৩০ থেকে ০১:২০ (অভিজিৎ মুহূর্ত)"
        val ashubhTime = "দুপুর ০১:৩০ থেকে ০৩:০০ (রাহু কাল - বর্জনীয়)"

        // Moon sign / Sun sign by date
        val rashiList = listOf("মেষ", "বৃষ", "মিথুন", "কর্কট", "সিংহ", "কন্যা", "তুলা", "বৃশ্চিক", "ধনু", "মকর", "কুম্ভ", "মীন")
        val moonSign = rashiList[(((nakshatra.nameBn.hashCode() + date.dayOfMonth) % 12) + 12) % 12]
        val sunSign = rashiList[(date.monthValue + 8) % 12]

        return DailyPanjikaInfo(
            date = date,
            tithi = tithi,
            nakshatra = nakshatra,
            jog = jog,
            koron = koron,
            sunTimes = sunTimes,
            shubhTimeBn = shubhTime,
            ashubhTimeBn = ashubhTime,
            moonSignBn = moonSign,
            sunSignBn = sunSign
        )
    }

    /**
     * Calculates Vedic Horoscopes (১২ রাশির রাশিফল) by date.
     */
    fun calculateHoroscopes(date: LocalDate): List<RashiInfo> {
        val daysDiff = (date.toEpochDay() % 30).toInt()

        val signs = listOf(
            Triple("মেষ", "♈", "অগ্নি"),
            Triple("বৃষ", "♉", "পৃথিবী"),
            Triple("মিথুন", "♊", "বায়ু"),
            Triple("কর্কট", "♋", "জল"),
            Triple("সিংহ", "♌", "অগ্নি"),
            Triple("কন্যা", "♍", "পৃথিবী"),
            Triple("তুলা", "♎", "বায়ু"),
            Triple("বৃশ্চিক", "♏", "জল"),
            Triple("ধনু", "♐", "অগ্নি"),
            Triple("মকর", "♑", "পৃথিবী"),
            Triple("কুম্ভ", "♒", "বায়ু"),
            Triple("মীন", "♓", "জল")
        )

        val predictions = listOf(
            "কর্মক্ষেত্রে নতুন সাফল্যের সূচনা হবে। আর্থিক লেনদেনে সতর্কতা অবলম্বন করুন। পারিবারিক শান্তি বজায় থাকবে।",
            "ধৈর্য ও নিষ্ঠার সাথে কাজ করুন, আর্থিক লাভ নিশ্চিত। বন্ধুদের সাথে গঠনমূলক আলোচনায় সময় কাটবে।",
            "মানসিক প্রশান্তি বজায় থাকবে। পারিবারিক দায়িত্ব পালনে মনোযোগ দিন। ভ্রমণের শুভ যোগ বিদ্যমান।",
            "কর্মক্ষেত্রে পদোন্নতির ইঙ্গিত। সৃজনশীল কাজে বিশেষ সাফল্য আসবে। স্বাস্থ্যের যত্ন নিন।",
            "নতুন বিনিয়োগে লাভবান হবেন। প্রিয়জনের সাথে সুন্দর সময় কাটবে। আত্মবিশ্বাস শীর্ষে থাকবে।",
            "কাজের চাপ থাকলেও দক্ষতা দিয়ে কাটিয়ে উঠবেন। পুরনো বন্ধুর সাথে অপ্রত্যাশিত সাক্ষাৎ হতে পারে।",
            "ব্যবসায় নতুন সুযোগ আসবে। অংশীদারিত্বের কাজে সতর্কতা প্রয়োজন। পারিবারিক সুখ বজায় থাকবে।",
            "উচ্চশিক্ষায় আগ্রহ বাড়বে। কর্মক্ষেত্রে আপনার মতামতের মূল্যায়ন হবে। মানসিক উৎফুল্লতা থাকবে।",
            "আর্থিক অবস্থা সন্তোষজনক থাকবে। ভ্রমণের পরিকল্পনা সফল হবে। আধ্যাত্মিক কাজে আগ্রহ বৃদ্ধি পাবে।",
            "কঠোর পরিশ্রমের উপযুক্ত ফল পাবেন। সহকর্মীদের সহযোগিতা পাবেন। পরিবারের প্রবীণদের সেবা করুন।",
            "নতুন কোনো উদ্যোগ সফল হতে পারে। সামাজিক কর্মকাণ্ডে সুনাম বৃদ্ধি পাবে। ব্যয় নিয়ন্ত্রণে রাখুন।",
            "পারিবারিক সমস্যার শান্তিপূর্ণ সমাধান হবে। শিক্ষার্থীদের জন্য শুভ দিন। শারীরিক সতেজতা বজায় থাকবে।"
        )

        val colors = listOf("লাল", "সাদা", "সবুজ", "গোলাপী", "কমলা", "নীল", "হলুদ", "মেরুন", "বেগুনী", "কালো", "আকাশি", "সোনালী")
        val numbers = listOf("১", "৭", "৫", "২", "৯", "৩", "৬", "৪", "৮", "১০", "১১", "১২")

        return signs.mapIndexed { idx, (name, symbol, element) ->
            val pIndex = (idx + daysDiff) % predictions.size
            val cIndex = (idx + daysDiff) % colors.size
            val nIndex = (idx + daysDiff) % numbers.size

            RashiInfo(
                signBn = name,
                symbol = symbol,
                elementBn = element,
                predictionBn = predictions[pIndex],
                luckyColor = colors[cIndex],
                luckyNumberBn = numbers[nIndex]
            )
        }
    }

    /**
     * Calculates Jog (Yoga) details for a given date.
     */
    fun calculateJog(date: LocalDate): JogInfo {
        val refDate = LocalDate.of(2026, 9, 7)
        val daysDiff = date.toEpochDay() - refDate.toEpochDay()
        val baseIndex = 18 // "পরিঘ" (Parigha on 2026-09-07)
        val jogIndex = (((baseIndex + daysDiff) % 27) + 27) % 27
        val nextIndex = (jogIndex + 1) % 27

        val curName = JOG_NAMES_BN[jogIndex.toInt()]
        val nextName = JOG_NAMES_BN[nextIndex.toInt()]

        val dateDayBn = date.dayOfMonth.toString().toBnDigits()
        val dateMonthBn = BENGALI_MONTHS[date.monthValue - 1]
        val dateWeekdayBn = BENGALI_WEEKDAYS[date.dayOfWeek.value - 1]

        val nextDate = date.plusDays(1)
        val nextDateDayBn = nextDate.dayOfMonth.toString().toBnDigits()
        val nextDateMonthBn = BENGALI_MONTHS[nextDate.monthValue - 1]
        val nextDateWeekdayBn = BENGALI_WEEKDAYS[nextDate.dayOfWeek.value - 1]

        val details = "$curName যোগ $dateDayBn $dateMonthBn,$dateWeekdayBn রাত ১০:১৫ পর্যন্ত। পরে $nextName যোগ, $nextDateDayBn $nextDateMonthBn,$nextDateWeekdayBn রাত ৯:৪০ পর্যন্ত।"

        return JogInfo(
            nameBn = "$curName যোগ",
            nameEn = "$curName Jog",
            detailsBn = details,
            nextJogBn = "$nextName যোগ"
        )
    }

    /**
     * Calculates Koron (Karana) details for a given date.
     */
    fun calculateKoron(date: LocalDate): KoronInfo {
        val refDate = LocalDate.of(2026, 9, 7)
        val daysDiff = date.toEpochDay() - refDate.toEpochDay()
        // On 2026-09-07 (Krishna Ekadashi), first half is Balava (index 1), second half is Kaulava (index 2)
        val totalMovable = KORON_MOVABLE_BN.size
        val curIndex = (((1 + daysDiff * 2) % totalMovable) + totalMovable) % totalMovable
        val nextIndex = (curIndex + 1) % totalMovable

        val curName = KORON_MOVABLE_BN[curIndex.toInt()]
        val nextName = KORON_MOVABLE_BN[nextIndex.toInt()]

        val dateDayBn = date.dayOfMonth.toString().toBnDigits()
        val dateMonthBn = BENGALI_MONTHS[date.monthValue - 1]
        val dateWeekdayBn = BENGALI_WEEKDAYS[date.dayOfWeek.value - 1]

        val details = "$curName করণ $dateDayBn $dateMonthBn,$dateWeekdayBn সকাল ০৯:২৫ পর্যন্ত। পরে $nextName করণ $dateDayBn $dateMonthBn,$dateWeekdayBn সন্ধ্যা ৭:৫৩ পর্যন্ত।"

        return KoronInfo(
            nameBn = "$curName করণ",
            nameEn = "$curName Koron",
            detailsBn = details,
            nextKoronBn = "$nextName করণ"
        )
    }

    fun String.toBnDigits(): String {
        return this.map { ch ->
            when (ch) {
                '0' -> '০'
                '1' -> '১'
                '2' -> '২'
                '3' -> '৩'
                '4' -> '৪'
                '5' -> '৫'
                '6' -> '৬'
                '7' -> '৭'
                '8' -> '৮'
                '9' -> '৯'
                else -> ch
            }
        }.joinToString("")
    }
}
