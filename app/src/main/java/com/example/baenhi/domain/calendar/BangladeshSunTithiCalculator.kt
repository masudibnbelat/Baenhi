package com.example.baenhi.domain.calendar

import java.time.LocalDate
import java.time.LocalDateTime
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
        val detailsBn: String,       // Start/end with date + weekday + time (BD)
        val moonPhaseIcon: String,    // e.g. "🌘", "🌕", "🌑", "🌒"
        val nextTithiBn: String = "", // Next tithi info
        val detailsEn: String = "",
        /** Actual interval of this tithi, Bangladesh local time. */
        val start: LocalDateTime? = null,
        val end: LocalDateTime? = null,
        /** Actual interval of the whole paksha containing this tithi. */
        val pakshaStart: LocalDateTime? = null,
        val pakshaEnd: LocalDateTime? = null,
        /** Next tithi interval (nextStart == end). */
        val nextStart: LocalDateTime? = null,
        val nextEnd: LocalDateTime? = null
    )

    data class NakshatraInfo(
        val nameBn: String,          // e.g. "পুনর্বসু"
        val nameEn: String,
        val detailsBn: String,       // Start/end with date + weekday + time (BD)
        val nextNakshatraBn: String,
        val detailsEn: String = "",
        val start: LocalDateTime? = null,
        val end: LocalDateTime? = null,
        val nextStart: LocalDateTime? = null,
        val nextEnd: LocalDateTime? = null
    )

    data class JogInfo(
        val nameBn: String,          // e.g. "পরিঘ যোগ"
        val nameEn: String,
        val detailsBn: String,       // Start/end with date + weekday + time (BD)
        val nextJogBn: String,
        val detailsEn: String = "",
        val start: LocalDateTime? = null,
        val end: LocalDateTime? = null,
        val nextStart: LocalDateTime? = null,
        val nextEnd: LocalDateTime? = null
    )

    data class KoronInfo(
        val nameBn: String,          // e.g. "বালব করণ"
        val nameEn: String,
        val detailsBn: String,       // Start/end with date + weekday + time (BD)
        val nextKoronBn: String,
        val detailsEn: String = "",
        val start: LocalDateTime? = null,
        val end: LocalDateTime? = null,
        val nextStart: LocalDateTime? = null,
        val nextEnd: LocalDateTime? = null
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

    private val TITHI_NAMES_EN = listOf(
        "Pratipad", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi"
    )

    private val NAKSHATRA_NAMES_EN = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purvashadha", "Uttarashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val JOG_NAMES_EN = listOf(
        "Vishkumbha", "Priti", "Ayushman", "Saubhagya", "Shobhana",
        "Atiganda", "Sukarma", "Dhriti", "Shula", "Ganda",
        "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyana", "Parigha", "Shiva",
        "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma",
        "Indra", "Vaidhriti"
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

    // =====================================================================
    // Astronomy engine (2026-12-19): real sun/moon longitudes, no fake
    // or hard-coded transition times.
    //
    // Sun: NOAA/Meeus low-precision apparent longitude (~0.01 deg).
    // Moon: Meeus truncated periodic series (~0.01-0.03 deg), good to a
    // few minutes of tithi time. Sidereal values use Lahiri ayanamsa.
    // All instants are epoch minutes; display converts to Bangladesh
    // local time (UTC+6, no DST).
    // =====================================================================

    private fun norm360(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

    /** Julian day for an epoch-minute instant (UTC based). */
    private fun julianDay(epochMinute: Long): Double =
        epochMinute / 1440.0 + 2440587.5

    /** Apparent ecliptic longitude of the sun, degrees 0..360. */
    private fun sunLongitude(epochMinute: Long): Double {
        val t = (julianDay(epochMinute) - 2451545.0) / 36525.0
        val l0 = 280.46646 + t * (36000.76983 + 0.0003032 * t)
        val m = Math.toRadians(357.52911 + t * (35999.05029 - 0.0001537 * t))
        val c = (1.914602 - t * (0.004817 + 0.000014 * t)) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) +
            0.000289 * sin(3 * m)
        val omega = Math.toRadians(125.04 - 1934.136 * t)
        return norm360(l0 + c - 0.00569 - 0.00478 * sin(omega))
    }

    // Meeus moon longitude periodic terms: (D, M, M', F multipliers, coeff 1e-6 deg)
    private val MOON_TERMS = arrayOf(
        intArrayOf(0, 0, 1, 0) to 6288774, intArrayOf(2, 0, -1, 0) to 1274027,
        intArrayOf(2, 0, 0, 0) to 658314, intArrayOf(0, 0, 2, 0) to 213618,
        intArrayOf(0, 1, 0, 0) to -185116, intArrayOf(0, 0, 0, 2) to -114332,
        intArrayOf(2, 0, -2, 0) to 58793, intArrayOf(2, -1, -1, 0) to 57066,
        intArrayOf(2, 0, 1, 0) to 53322, intArrayOf(2, -1, 0, 0) to 45758,
        intArrayOf(0, 1, -1, 0) to -40923, intArrayOf(1, 0, 0, 0) to -34720,
        intArrayOf(0, 1, 1, 0) to -30383, intArrayOf(2, 0, 0, -2) to 15327,
        intArrayOf(0, 0, 1, 2) to -12528, intArrayOf(0, 0, 1, -2) to 10980,
        intArrayOf(4, 0, -1, 0) to 10675, intArrayOf(0, 0, 3, 0) to 10034,
        intArrayOf(4, 0, -2, 0) to 8548, intArrayOf(2, 1, -1, 0) to -7888,
        intArrayOf(2, 1, 0, 0) to -6766, intArrayOf(1, 0, -1, 0) to -5163,
        intArrayOf(1, 1, 0, 0) to 4987, intArrayOf(2, -1, 1, 0) to 4036,
        intArrayOf(2, 0, 2, 0) to 3994, intArrayOf(4, 0, 0, 0) to 3861,
        intArrayOf(2, 0, -3, 0) to 3665, intArrayOf(0, 1, -2, 0) to -2689,
        intArrayOf(2, 0, -1, 2) to -2602, intArrayOf(2, -1, -2, 0) to 2390,
        intArrayOf(1, 0, 1, 0) to -2348, intArrayOf(2, -2, 0, 0) to 2236,
        intArrayOf(0, 1, 2, 0) to -2120, intArrayOf(0, 2, 0, 0) to -2069,
        intArrayOf(2, -2, -1, 0) to 2048, intArrayOf(2, 0, 1, -2) to -1773,
        intArrayOf(2, 0, 0, 2) to -1595, intArrayOf(4, -1, -1, 0) to 1215,
        intArrayOf(0, 0, 2, 2) to -1110, intArrayOf(3, 0, -1, 0) to -892,
        intArrayOf(2, 1, 1, 0) to -810, intArrayOf(4, -1, -2, 0) to 759,
        intArrayOf(0, 2, -1, 0) to -713, intArrayOf(2, 2, -1, 0) to -700,
        intArrayOf(2, 1, -2, 0) to 691, intArrayOf(2, -1, 0, -2) to 596,
        intArrayOf(4, 0, 1, 0) to 549, intArrayOf(0, 0, 4, 0) to 537,
        intArrayOf(4, 1, 0, 0) to 520, intArrayOf(1, 0, -2, 0) to -487,
        intArrayOf(2, 1, 0, -2) to -399, intArrayOf(0, 0, 2, -2) to -381,
        intArrayOf(1, 1, 1, 0) to 351, intArrayOf(3, -2, -1, 0) to -340,
        intArrayOf(4, 0, -3, 0) to 330, intArrayOf(2, -1, 2, 0) to 327,
        intArrayOf(0, 2, 1, 0) to -323, intArrayOf(1, 1, -1, 0) to 299,
        intArrayOf(2, 0, 3, 0) to 294
    )

    /** Geocentric ecliptic longitude of the moon, degrees 0..360. */
    private fun moonLongitude(epochMinute: Long): Double {
        val t = (julianDay(epochMinute) - 2451545.0) / 36525.0
        val lPrime = 218.3164477 + t * (481267.88123421 - t * (0.0015786 - t / 538841.0))
        val d = 297.8501921 + t * (445267.1114034 - t * (0.0018819 - t / 545868.0))
        val m = 357.5291092 + t * (35999.0502909 - 0.0001536 * t)
        val mPrime = 134.9633964 + t * (477198.8675055 + t * (0.0087414 + t / 69699.0))
        val f = 93.2720950 + t * (483202.0175233 - t * (0.0036539 - t / 3526000.0))
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        var sum = 0.0
        for ((mult, coeff) in MOON_TERMS) {
            val arg = Math.toRadians(mult[0] * d + mult[1] * m + mult[2] * mPrime + mult[3] * f)
            val eFactor = when (abs(mult[1])) {
                0 -> 1.0
                1 -> e
                else -> e * e
            }
            sum += coeff * eFactor * sin(arg)
        }
        // Nutation in longitude (main term) so it matches apparent sun.
        val omega = Math.toRadians(125.04 - 1934.136 * t)
        return norm360(lPrime + sum / 1000000.0 - 0.00478 * sin(omega))
    }

    /** Lahiri ayanamsa, degrees. */
    private fun ayanamsa(epochMinute: Long): Double =
        23.85306 + (julianDay(epochMinute) - 2451545.0) * (50.290966 / 3600.0 / 365.25)

    private fun elongation(epochMinute: Long): Double =
        norm360(moonLongitude(epochMinute) - sunLongitude(epochMinute))

    private fun siderealMoon(epochMinute: Long): Double =
        norm360(moonLongitude(epochMinute) - ayanamsa(epochMinute))

    private fun siderealSun(epochMinute: Long): Double =
        norm360(sunLongitude(epochMinute) - ayanamsa(epochMinute))

    private fun yogaAngle(epochMinute: Long): Double =
        norm360(siderealSun(epochMinute) + siderealMoon(epochMinute))

    /**
     * Reference instant for a calendar date: 06:00 Bangladesh time
     * (around sunrise, the panjika convention for the day's tithi),
     * expressed as epoch minutes. 06:00 BD == 00:00 UTC.
     */
    private fun referenceMinute(date: LocalDate): Long = date.toEpochDay() * 1440L

    private fun toBdLocal(epochMinute: Long): LocalDateTime =
        LocalDateTime.ofEpochSecond(epochMinute * 60L, 0, java.time.ZoneOffset.ofHours(6))

    /**
     * Interval [start, end) in epoch minutes during which [indexAt]
     * equals the index at [refMinute]. Steps outward until the index
     * changes, then binary-searches the boundary to the minute.
     */
    private fun intervalOf(
        refMinute: Long,
        stepMinutes: Long,
        maxSteps: Int,
        indexAt: (Long) -> Int
    ): Pair<Long, Long> {
        val target = indexAt(refMinute)
        // Backward boundary.
        var lo = refMinute
        var steps = 0
        while (steps < maxSteps && indexAt(lo - stepMinutes) == target) {
            lo -= stepMinutes; steps++
        }
        var start = lo - stepMinutes
        var startHi = lo
        repeat(24) {
            val mid = (start + startHi) / 2
            if (mid == start || mid == startHi) return@repeat
            if (indexAt(mid) == target) startHi = mid else start = mid
        }
        // Forward boundary.
        var hi = refMinute
        steps = 0
        while (steps < maxSteps && indexAt(hi + stepMinutes) == target) {
            hi += stepMinutes; steps++
        }
        var endLo = hi
        var end = hi + stepMinutes
        repeat(24) {
            val mid = (endLo + end) / 2
            if (mid == endLo || mid == end) return@repeat
            if (indexAt(mid) == target) endLo = mid else end = mid
        }
        return startHi to end
    }

    private fun tithiIndexAt(epochMinute: Long): Int =
        (elongation(epochMinute) / 12.0).toInt().coerceIn(0, 29)

    private fun karanaIndexAt(epochMinute: Long): Int =
        (elongation(epochMinute) / 6.0).toInt().coerceIn(0, 59)

    private fun nakshatraIndexAt(epochMinute: Long): Int =
        (siderealMoon(epochMinute) / (360.0 / 27.0)).toInt().coerceIn(0, 26)

    private fun yogaIndexAt(epochMinute: Long): Int =
        (yogaAngle(epochMinute) / (360.0 / 27.0)).toInt().coerceIn(0, 26)

    private fun pakshaIndexAt(epochMinute: Long): Int =
        if (elongation(epochMinute) < 180.0) 0 else 1

    /** Tithi name for index 0..29 (0 = Shukla Pratipad, 14 = Purnima, 29 = Amavasya). */
    private fun tithiNameBn(index: Int): String = when (index) {
        14 -> "পূর্ণিমা"
        29 -> "অমাবস্যা"
        in 0..13 -> "শুক্ল " + TITHI_NAMES_BN[index]
        else -> "কৃষ্ণ " + TITHI_NAMES_BN[index - 15]
    }

    /** Cheap tithi name for a date (no interval search) — for list scans. */
    fun tithiNameBnForDate(date: LocalDate): String =
        tithiNameBn(tithiIndexAt(referenceMinute(date)))

    private fun karanaNameBn(index: Int): String = when (index) {
        0 -> "কিংস্তুঘ্ন করণ"
        57 -> "শকুনি করণ"
        58 -> "চতুষ্পদ করণ"
        59 -> "নাগ করণ"
        else -> KORON_MOVABLE_BN[(index - 1) % 7] + " করণ"
    }

    private fun moonPhaseIcon(tithiIndex: Int): String = when (tithiIndex) {
        14 -> "🌕"
        29 -> "🌑"
        in 0..3 -> "🌒"
        in 4..6 -> "🌓"
        in 7..13 -> "🌔"
        in 15..18 -> "🌖"
        in 19..21 -> "🌗"
        else -> "🌘"
    }

    /** "রাত ৪:১৬" style Bangla period + 12-hour clock. */
    fun formatTimeBn(dt: LocalDateTime): String {
        val period = when (dt.hour) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..15 -> "দুপুর"
            in 16..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = if (dt.hour % 12 == 0) 12 else dt.hour % 12
        return "$period " + "%d:%02d".format(h12, dt.minute).toBnDigits()
    }

    /** "১৯ ডিসেম্বর ২০২৬, শনিবার, রাত ৪:১৬" — date + weekday + time, Bangla. */
    fun formatDateTimeBn(dt: LocalDateTime): String {
        val day = dt.dayOfMonth.toString().toBnDigits()
        val month = BENGALI_MONTHS[dt.monthValue - 1]
        val year = dt.year.toString().toBnDigits()
        val weekday = BENGALI_WEEKDAYS[dt.dayOfWeek.value - 1]
        return "$day $month $year, $weekday, ${formatTimeBn(dt)}"
    }

    /** "১৯ ডিসেম্বর ২০২৬, শনিবার" — date + weekday, Bangla. */
    fun formatDateBn(date: LocalDate): String {
        val day = date.dayOfMonth.toString().toBnDigits()
        val month = BENGALI_MONTHS[date.monthValue - 1]
        val year = date.year.toString().toBnDigits()
        val weekday = BENGALI_WEEKDAYS[date.dayOfWeek.value - 1]
        return "$day $month $year, $weekday"
    }

    fun formatDateTimeEn(dt: LocalDateTime): String {
        val h12 = if (dt.hour % 12 == 0) 12 else dt.hour % 12
        val amPm = if (dt.hour < 12) "AM" else "PM"
        val weekday = dt.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        val month = dt.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        return "${dt.dayOfMonth} $month ${dt.year}, $weekday, %d:%02d %s".format(h12, dt.minute, amPm)
    }

    /**
     * Calculates authentic Tithi and Panjika transitions for a given date.
     */
    fun calculateTithi(date: LocalDate): TithiInfo {
        val ref = referenceMinute(date)
        val index = tithiIndexAt(ref)
        val currentName = tithiNameBn(index)
        val nextName = tithiNameBn((index + 1) % 30)
        val paksha = if (index < 15) "শুক্ল পক্ষ" else "কৃষ্ণ পক্ষ"
        val (startMin, endMin) = intervalOf(ref, 180L, 24) { tithiIndexAt(it) }
        val (_, nextEndMin) = intervalOf(endMin + 1, 180L, 24) { tithiIndexAt(it) }
        // Paksha spans 15 tithis (~14.8 days): step 12h, up to 20 days.
        val (pakshaStartMin, pakshaEndMin) = intervalOf(ref, 720L, 40) { pakshaIndexAt(it) }
        val start = toBdLocal(startMin)
        val end = toBdLocal(endMin)
        val nextEnd = toBdLocal(nextEndMin)
        val pakshaStart = toBdLocal(pakshaStartMin)
        val pakshaEnd = toBdLocal(pakshaEndMin)
        val details = "$currentName শুরু: ${formatDateTimeBn(start)}। " +
            "শেষ: ${formatDateTimeBn(end)}। " +
            "পরে $nextName, শুরু: ${formatDateTimeBn(end)}, শেষ: ${formatDateTimeBn(nextEnd)}। " +
            "$paksha শুরু: ${formatDateTimeBn(pakshaStart)}, শেষ: ${formatDateTimeBn(pakshaEnd)}।"
        val currentNameEn = when (index) {
            14 -> "Purnima"
            29 -> "Amavasya"
            in 0..13 -> "Shukla " + TITHI_NAMES_EN[index]
            else -> "Krishna " + TITHI_NAMES_EN[index - 15]
        }
        val pakshaEn = if (index < 15) "Shukla Paksha" else "Krishna Paksha"
        val detailsEn = "$currentNameEn starts ${formatDateTimeEn(start)}, " +
            "ends ${formatDateTimeEn(end)}. Next tithi ends ${formatDateTimeEn(nextEnd)}. " +
            "$pakshaEn: ${formatDateTimeEn(pakshaStart)} to ${formatDateTimeEn(pakshaEnd)}."
        return TithiInfo(
            nameBn = currentName,
            nameEn = currentNameEn,
            pakshaBn = paksha,
            detailsBn = details,
            moonPhaseIcon = moonPhaseIcon(index),
            nextTithiBn = nextName,
            detailsEn = detailsEn,
            start = start, end = end,
            pakshaStart = pakshaStart, pakshaEnd = pakshaEnd,
            nextStart = end, nextEnd = nextEnd
        )
    }

    /**
     * Calculates Nakshatra details for a given date.
     */
    fun calculateNakshatra(date: LocalDate): NakshatraInfo {
        val ref = referenceMinute(date)
        val index = nakshatraIndexAt(ref)
        val curName = NAKSHATRA_NAMES_BN[index]
        val nextName = NAKSHATRA_NAMES_BN[(index + 1) % 27]
        val (startMin, endMin) = intervalOf(ref, 180L, 24) { nakshatraIndexAt(it) }
        val (_, nextEndMin) = intervalOf(endMin + 1, 180L, 24) { nakshatraIndexAt(it) }
        val start = toBdLocal(startMin)
        val end = toBdLocal(endMin)
        val nextEnd = toBdLocal(nextEndMin)
        val details = "$curName নক্ষত্র শুরু: ${formatDateTimeBn(start)}। " +
            "শেষ: ${formatDateTimeBn(end)}। " +
            "পরে $nextName নক্ষত্র, শুরু: ${formatDateTimeBn(end)}, শেষ: ${formatDateTimeBn(nextEnd)}।"
        val detailsEn = "${NAKSHATRA_NAMES_EN[index]} nakshatra starts ${formatDateTimeEn(start)}, " +
            "ends ${formatDateTimeEn(end)}. Next ${NAKSHATRA_NAMES_EN[(index + 1) % 27]} ends ${formatDateTimeEn(nextEnd)}."
        return NakshatraInfo(
            nameBn = curName,
            nameEn = NAKSHATRA_NAMES_EN[index],
            detailsBn = details,
            nextNakshatraBn = nextName,
            detailsEn = detailsEn,
            start = start, end = end, nextStart = end, nextEnd = nextEnd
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

        // Shubh/ashubh windows derived from this district's actual
        // sunrise/sunset (daylight split into 8 parts), not fixed times.
        fun parseMinutes(s: String): Int {
            val parts = s.trim().split(" ")
            val hm = parts[0].split(":")
            var h = hm[0].toIntOrNull() ?: 6
            val m = hm.getOrNull(1)?.toIntOrNull() ?: 0
            if (parts.getOrNull(1)?.uppercase() == "PM" && h != 12) h += 12
            if (parts.getOrNull(1)?.uppercase() == "AM" && h == 12) h = 0
            return h * 60 + m
        }
        fun timeBn(minutes: Int): String =
            formatTimeBn(date.atTime(((minutes / 60) % 24 + 24) % 24, ((minutes % 60) + 60) % 60))
        val rise = parseMinutes(sunTimes.sunriseEn)
        val set = parseMinutes(sunTimes.sunsetEn)
        val part = (set - rise) / 8
        val weekdayIdx = date.dayOfWeek.value % 7 // Sunday = 0
        val rahuPart = listOf(8, 2, 7, 5, 6, 4, 3)[weekdayIdx]
        val midday = (rise + set) / 2
        val shubhTime = "${timeBn(rise + part)} থেকে ${timeBn(rise + 3 * part)} (অমৃত যোগ) ও " +
            "${timeBn(midday - 24)} থেকে ${timeBn(midday + 24)} (অভিজিৎ মুহূর্ত)"
        val ashubhTime = "${timeBn(rise + (rahuPart - 1) * part)} থেকে ${timeBn(rise + rahuPart * part)} (রাহু কাল - বর্জনীয়)"

        // Sidereal moon/sun signs from the same astronomy engine.
        val rashiList = listOf("মেষ", "বৃষ", "মিথুন", "কর্কট", "সিংহ", "কন্যা", "তুলা", "বৃশ্চিক", "ধনু", "মকর", "কুম্ভ", "মীন")
        val ref = referenceMinute(date)
        val moonSign = rashiList[(siderealMoon(ref) / 30.0).toInt().coerceIn(0, 11)]
        val sunSign = rashiList[(siderealSun(ref) / 30.0).toInt().coerceIn(0, 11)]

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
        val ref = referenceMinute(date)
        val index = yogaIndexAt(ref)
        val curName = JOG_NAMES_BN[index]
        val nextName = JOG_NAMES_BN[(index + 1) % 27]
        val (startMin, endMin) = intervalOf(ref, 180L, 24) { yogaIndexAt(it) }
        val (_, nextEndMin) = intervalOf(endMin + 1, 180L, 24) { yogaIndexAt(it) }
        val start = toBdLocal(startMin)
        val end = toBdLocal(endMin)
        val nextEnd = toBdLocal(nextEndMin)
        val details = "$curName যোগ শুরু: ${formatDateTimeBn(start)}। " +
            "শেষ: ${formatDateTimeBn(end)}। " +
            "পরে $nextName যোগ, শুরু: ${formatDateTimeBn(end)}, শেষ: ${formatDateTimeBn(nextEnd)}।"
        val detailsEn = "${JOG_NAMES_EN[index]} yoga starts ${formatDateTimeEn(start)}, " +
            "ends ${formatDateTimeEn(end)}. Next ${JOG_NAMES_EN[(index + 1) % 27]} ends ${formatDateTimeEn(nextEnd)}."
        return JogInfo(
            nameBn = "$curName যোগ",
            nameEn = "${JOG_NAMES_EN[index]} Yoga",
            detailsBn = details,
            nextJogBn = "$nextName যোগ",
            detailsEn = detailsEn,
            start = start, end = end, nextStart = end, nextEnd = nextEnd
        )
    }

    /**
     * Calculates Koron (Karana) details for a given date.
     */
    fun calculateKoron(date: LocalDate): KoronInfo {
        val ref = referenceMinute(date)
        val index = karanaIndexAt(ref)
        val curName = karanaNameBn(index)
        val nextName = karanaNameBn((index + 1) % 60)
        val (startMin, endMin) = intervalOf(ref, 120L, 24) { karanaIndexAt(it) }
        val (_, nextEndMin) = intervalOf(endMin + 1, 120L, 24) { karanaIndexAt(it) }
        val start = toBdLocal(startMin)
        val end = toBdLocal(endMin)
        val nextEnd = toBdLocal(nextEndMin)
        val details = "$curName শুরু: ${formatDateTimeBn(start)}। " +
            "শেষ: ${formatDateTimeBn(end)}। " +
            "পরে $nextName, শুরু: ${formatDateTimeBn(end)}, শেষ: ${formatDateTimeBn(nextEnd)}।"
        val detailsEn = "$curName starts ${formatDateTimeEn(start)}, " +
            "ends ${formatDateTimeEn(end)}. Next $nextName ends ${formatDateTimeEn(nextEnd)}."
        return KoronInfo(
            nameBn = curName,
            nameEn = curName,
            detailsBn = details,
            nextKoronBn = nextName,
            detailsEn = detailsEn,
            start = start, end = end, nextStart = end, nextEnd = nextEnd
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
