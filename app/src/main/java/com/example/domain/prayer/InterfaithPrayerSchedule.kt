package com.example.domain.prayer

import com.example.domain.calendar.BangladeshSunTithiCalculator
import com.example.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class Religion(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val iconEmoji: String,
    val primaryColorHex: Long
) {
    ISLAM("islam", "ইসলাম", "Islam", "☪️", 0xFF10B981),
    HINDUISM("hinduism", "সনাতন ধর্ম", "Hinduism", "🕉️", 0xFFF97316),
    BUDDHISM("buddhism", "বৌদ্ধ ধর্ম", "Buddhism", "☸️", 0xFFEAB308),
    CHRISTIANITY("christianity", "খ্রিস্টধর্ম", "Christianity", "✝️", 0xFF3B82F6),
    JUDAISM("judaism", "ইহুদি ধর্ম", "Judaism", "✡️", 0xFF8B5CF6),
    OTHER("other", "অন্যান্য", "Other", "🕊️", 0xFF64748B);

    companion object {
        fun fromId(id: String): Religion {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: ISLAM
        }
    }
}

data class InterfaithScheduleItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val timeRangeBn: String,
    val timeRangeEn: String,
    val iconEmoji: String,
    val subtitleBn: String,
    val descriptionBn: String,
    val isCurrent: Boolean = false,
    val startTime: LocalTime = LocalTime.of(6, 0),
    val endTime: LocalTime = LocalTime.of(7, 0)
)

data class InterfaithCountdown(
    val currentPeriodNameBn: String,
    val statusLabelBn: String,
    val remainingTimeFormatted: String,
    val remainingProgress: Float,
    val isDaylight: Boolean,
    val celestialProgress: Float,
    val currentIconEmoji: String
)

data class HinduScheduleResult(
    val currentPujaStatusBn: String,
    val currentPujaSubtitleBn: String,
    val isPujaOngoing: Boolean,
    val tithiNameBn: String,
    val pakshaBn: String,
    val nakshatraBn: String,
    val shubhMuhuratBn: String,
    val ashubhTimeBn: String,
    val scheduleItems: List<InterfaithScheduleItem>,
    val countdown: InterfaithCountdown,
    val specialFestivalToday: String? = null
)

data class BuddhistScheduleResult(
    val isUposathaToday: Boolean,
    val uposathaTitleBn: String,
    val uposathaSubtitleBn: String,
    val currentChantingSessionBn: String,
    val moonPhaseIcon: String,
    val scheduleItems: List<InterfaithScheduleItem>,
    val countdown: InterfaithCountdown,
    val preceptAdviceBn: String
)

data class ChristianScheduleResult(
    val isSundayToday: Boolean,
    val liturgicalSeasonBn: String,
    val currentOfficeTitleBn: String,
    val sundayMassTimingBn: String,
    val scheduleItems: List<InterfaithScheduleItem>,
    val countdown: InterfaithCountdown,
    val scriptureThoughtBn: String
)

data class JewishScheduleResult(
    val isShabbatToday: Boolean,
    val isFridayErevShabbat: Boolean,
    val shabbatCandleLightingBn: String,
    val shabbatHavdalahBn: String,
    val currentTefillahBn: String,
    val scheduleItems: List<InterfaithScheduleItem>,
    val countdown: InterfaithCountdown,
    val torahPortionBn: String
)

data class OtherScheduleResult(
    val titleBn: String,
    val subtitleBn: String,
    val scheduleItems: List<InterfaithScheduleItem>,
    val countdown: InterfaithCountdown,
    val dailyThoughtBn: String
)

object InterfaithPrayerScheduleCalculator {

    /**
     * Calculates Hindu daily puja and Sandhya schedule for a given date and district.
     */
    fun calculateHinduSchedule(
        date: LocalDate,
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): HinduScheduleResult {
        val sunTimes = BangladeshSunTithiCalculator.calculateSunTimes(date, districtNameBn)
        val dailyPanjika = BangladeshSunTithiCalculator.calculateDailyPanjika(date, districtNameBn)
        val tithi = dailyPanjika.tithi
        val currentTime = now.toLocalTime()

        // Parse sunrise and sunset
        // sunriseTime e.g. "০৫:৪৭"
        val riseH = parseBengaliOrLatinHour(sunTimes.sunriseTime, 5)
        val riseM = parseBengaliOrLatinMinute(sunTimes.sunriseTime, 45)
        val sunrise = LocalTime.of(riseH, riseM)

        val setH = parseBengaliOrLatinHour(sunTimes.sunsetTime, 18).let { if (it < 12) it + 12 else it }
        val setM = parseBengaliOrLatinMinute(sunTimes.sunsetTime, 15)
        val sunset = LocalTime.of(setH.coerceIn(12, 23), setM.coerceIn(0, 59))

        // 1. Brahma Muhurta: 1 hr 36 min before sunrise (lasts 48 min)
        val brahmaStart = sunrise.minusMinutes(96)
        val brahmaEnd = sunrise.minusMinutes(48)

        // 2. Pratah Sandhya & Puja: Sunrise to +1.5 hr
        val pratahStart = sunrise
        val pratahEnd = sunrise.plusMinutes(90)

        // 3. Madhyahna Sandhya & Bhog Aarti: 11:45 AM - 01:15 PM
        val noonStart = LocalTime.of(11, 45)
        val noonEnd = LocalTime.of(13, 15)

        // 4. Sandhya Aarti & Sayamsandhya: Sunset - 15 min to sunset + 45 min
        val sandhyaStart = sunset.minusMinutes(15)
        val sandhyaEnd = sunset.plusMinutes(45)

        // 5. Shayan Aarti: 08:30 PM - 09:30 PM
        val shayanStart = LocalTime.of(20, 30)
        val shayanEnd = LocalTime.of(21, 30)

        val isBrahma = isTimeBetween(currentTime, brahmaStart, brahmaEnd)
        val isPratah = isTimeBetween(currentTime, pratahStart, pratahEnd)
        val isNoon = isTimeBetween(currentTime, noonStart, noonEnd)
        val isSandhya = isTimeBetween(currentTime, sandhyaStart, sandhyaEnd)
        val isShayan = isTimeBetween(currentTime, shayanStart, shayanEnd)

        val currentStatus = when {
            isBrahma -> "এখন ব্রাহ্মমুহূর্ত (সাধনা, জপ ও ধ্যানের সর্বোত্তম সময়)"
            isPratah -> "এখন প্রাতঃসন্ধ্যা ও প্রভাতী পূজার সময়"
            isNoon -> "এখন মধ্যাহ্ন ভোগ আরতি ও দেব আরাধনা"
            isSandhya -> "এখন সায়ংসন্ধ্যা ও পরম পবিত্র সন্ধ্যা আরতি"
            isShayan -> "এখন রাত্রিকালীন শয়ন আরতি"
            else -> "নিত্য কর্ম ও ঈশ্বর চিন্তার সময়"
        }

        val items = listOf(
            InterfaithScheduleItem(
                id = "brahma_muhurta",
                titleBn = "ব্রাহ্মমুহূর্ত (ধ্যান ও জপ)",
                titleEn = "Brahma Muhurta",
                timeRangeBn = "${formatTimeBn(brahmaStart)} - ${formatTimeBn(brahmaEnd)}",
                timeRangeEn = "${formatTimeEn(brahmaStart)} - ${formatTimeEn(brahmaEnd)}",
                iconEmoji = "🧘‍♂️",
                subtitleBn = "সূর্যোদয়ের ১ ঘণ্টা ৩৬ মিনিট পূর্বে",
                descriptionBn = "ভগবদ্ চিন্তা, গায়ত্রী মন্ত্র জপ, যোগাসন ও আত্মশুদ্ধির সর্বোৎকৃষ্ট শুভলগ্ন।",
                isCurrent = isBrahma,
                startTime = brahmaStart,
                endTime = brahmaEnd
            ),
            InterfaithScheduleItem(
                id = "pratah_puja",
                titleBn = "প্রাতঃসন্ধ্যা ও প্রভাতী পূজা",
                titleEn = "Morning Puja & Aarti",
                timeRangeBn = "${formatTimeBn(pratahStart)} - ${formatTimeBn(pratahEnd)}",
                timeRangeEn = "${formatTimeEn(pratahStart)} - ${formatTimeEn(pratahEnd)}",
                iconEmoji = "🪔",
                subtitleBn = "সূর্যপ্রণাম ও নিত্য গৃহপূজা",
                descriptionBn = "স্নানান্তে সূর্যদেবকে অর্ঘ্য প্রদান, তুলসী তলায় জলদান ও দেববিগ্রহে পুষ্প নিবেদন।",
                isCurrent = isPratah,
                startTime = pratahStart,
                endTime = pratahEnd
            ),
            InterfaithScheduleItem(
                id = "noon_bhog",
                titleBn = "মধ্যাহ্ন সন্ধ্যা ও ভোগ আরতি",
                titleEn = "Noon Sandhya & Bhog",
                timeRangeBn = "${formatTimeBn(noonStart)} - ${formatTimeBn(noonEnd)}",
                timeRangeEn = "${formatTimeEn(noonStart)} - ${formatTimeEn(noonEnd)}",
                iconEmoji = "🍲",
                subtitleBn = "অভিজিৎ মুহূর্ত ও অন্নভোগ নিবেদন",
                descriptionBn = "দেবতাকে অন্ন-ব্যঞ্জন বা মিষ্টান্ন ভোগ নিবেদন ও মধ্যাহ্নিক আরতি দর্শন।",
                isCurrent = isNoon,
                startTime = noonStart,
                endTime = noonEnd
            ),
            InterfaithScheduleItem(
                id = "sandhya_aarti",
                titleBn = "সায়ংসন্ধ্যা ও সন্ধ্যা আরতি",
                titleEn = "Evening Aarti & Sandhya",
                timeRangeBn = "${formatTimeBn(sandhyaStart)} - ${formatTimeBn(sandhyaEnd)}",
                timeRangeEn = "${formatTimeEn(sandhyaStart)} - ${formatTimeEn(sandhyaEnd)}",
                iconEmoji = "🔔",
                subtitleBn = "গোধূলি লগ্ন ও শঙ্খধ্বনি",
                descriptionBn = "প্রদীপ প্রজ্বলন, শঙ্খ ও ঘণ্টা বাজিয়ে সন্ধ্যা আরতি এবং হরিনাম সংকীর্তন।",
                isCurrent = isSandhya,
                startTime = sandhyaStart,
                endTime = sandhyaEnd
            ),
            InterfaithScheduleItem(
                id = "shayan_aarti",
                titleBn = "শয়ন আরতি ও নৈশ স্মরণ",
                titleEn = "Night Shayan Aarti",
                timeRangeBn = "${formatTimeBn(shayanStart)} - ${formatTimeBn(shayanEnd)}",
                timeRangeEn = "${formatTimeEn(shayanStart)} - ${formatTimeEn(shayanEnd)}",
                iconEmoji = "🌙",
                subtitleBn = "দেবতার বিশ্রাম নিবেদন",
                descriptionBn = "দেবতার পুষ্পশয্যা নিবেদন এবং সারাদিনের কর্মের জন্য শান্তি প্রার্থনা।",
                isCurrent = isShayan,
                startTime = shayanStart,
                endTime = shayanEnd
            )
        )

        // Special ongoing puja by Tithi
        val tithiName = tithi.nameBn
        val specialPuja = when {
            tithiName.contains("একাদশী") -> "আজ পরম পবিত্র একাদশী ব্রত (উপবাস, বিষ্ণু পূজা ও তুলসী সেবা)"
            tithiName.contains("পূর্ণিমা") -> "আজ পবিত্র পূর্ণিমা তিথি (শ্রীশ্রী সত্যনারায়ণ পূজা ও ব্রত)"
            tithiName.contains("অমাবস্যা") -> "আজ অমাবস্যা তিথি (মা কালী পূজা, শিব আরাধনা ও পিতৃ তর্পণ)"
            tithiName.contains("ত্রয়োদশী") -> "আজ প্রদোষ ব্রত (সন্ধ্যা লগ্নে দেবাদিদেব মহাদেবের আরাধনা)"
            tithiName.contains("চতুর্থী") -> "আজ শ্রী গণেশ চতুর্থী (সিদ্ধিদাতার বিশেষ পূজা)"
            tithiName.contains("অষ্টমী") -> "আজ মহা অষ্টমী তিথি (দেবী দুর্গা ও শক্তির বিশেষ অর্চনা)"
            else -> "নিত্য পূজা, শিবলিঙ্গে জলদান ও সূর্যপ্রণাম"
        }

        val countdown = calculateCountdown(items, now, sunrise, sunset)

        return HinduScheduleResult(
            currentPujaStatusBn = currentStatus,
            currentPujaSubtitleBn = specialPuja,
            isPujaOngoing = isBrahma || isPratah || isNoon || isSandhya || isShayan,
            tithiNameBn = tithi.nameBn,
            pakshaBn = tithi.pakshaBn,
            nakshatraBn = dailyPanjika.nakshatra.nameBn,
            shubhMuhuratBn = dailyPanjika.shubhTimeBn,
            ashubhTimeBn = dailyPanjika.ashubhTimeBn,
            scheduleItems = items,
            countdown = countdown,
            specialFestivalToday = if (tithiName.contains("একাদশী") || tithiName.contains("পূর্ণিমা") || tithiName.contains("অমাবস্যা")) specialPuja else null
        )
    }

    /**
     * Calculates Buddhist daily timetable (বন্দনা, ধ্যান, বুদ্ধ পূজা ও উপোসথ).
     */
    fun calculateBuddhistSchedule(
        date: LocalDate,
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): BuddhistScheduleResult {
        val dailyPanjika = BangladeshSunTithiCalculator.calculateDailyPanjika(date, districtNameBn)
        val tithiName = dailyPanjika.tithi.nameBn
        val currentTime = now.toLocalTime()

        // Uposatha is held on New Moon (Amavasya), Full Moon (Purnima), and the 8th day of waxing/waning moon
        val isUposatha = tithiName.contains("অমাবস্যা") ||
                tithiName.contains("পূর্ণিমা") ||
                tithiName.contains("অষ্টমী")

        val uposathaTitle = if (isUposatha) {
            "আজ পবিত্র উপোসথ ব্রতের দিন (অষ্টশীল ব্রত)"
        } else {
            "আজ সাধারণ দিন (পঞ্চশীল অনুশীলন)"
        }

        val uposathaSubtitle = if (isUposatha) {
            "আজ উপবাস, কায়মনোবাক্যে শীল রক্ষা, বিহারে দান ও সূত্র শ্রবণ করার দিন।"
        } else {
            "সততা, অহিংসা ও মৈত্রীভাব বজায় রেখে গৃহী জীবন যাপন করুন।"
        }

        // Buddhist 5-fold daily schedule
        val s1Start = LocalTime.of(5, 30)
        val s1End = LocalTime.of(6, 30)

        val s2Start = LocalTime.of(10, 45)
        val s2End = LocalTime.of(11, 45)

        val s3Start = LocalTime.of(13, 0)
        val s3End = LocalTime.of(14, 0)

        val s4Start = LocalTime.of(18, 15)
        val s4End = LocalTime.of(19, 30)

        val s5Start = LocalTime.of(20, 30)
        val s5End = LocalTime.of(21, 30)

        val isS1 = isTimeBetween(currentTime, s1Start, s1End)
        val isS2 = isTimeBetween(currentTime, s2Start, s2End)
        val isS3 = isTimeBetween(currentTime, s3Start, s3End)
        val isS4 = isTimeBetween(currentTime, s4Start, s4End)
        val isS5 = isTimeBetween(currentTime, s5Start, s5End)

        val currentSession = when {
            isS1 -> "এখন প্রাতঃ বন্দনা ও স্মরণ সময়"
            isS2 -> "এখন বুদ্ধ পূজা ও সংঘের মধ্যাহ্ন দান"
            isS3 -> "এখন মধ্যাহ্ন সমথ ও বিদর্শন ভাবনা"
            isS4 -> "এখন সায়ং সূত্রপাঠ ও পরিত্ত শ্রবণ"
            isS5 -> "এখন মৈত্রী ভাবনা ও সমাপনী ধ্যান"
            else -> "সচেতন জীবনযাপন ও সমাধি অনুশীলন"
        }

        val sunTimes = BangladeshSunTithiCalculator.calculateSunTimes(date, districtNameBn)
        val riseH = parseBengaliOrLatinHour(sunTimes.sunriseTime, 5)
        val riseM = parseBengaliOrLatinMinute(sunTimes.sunriseTime, 45)
        val sunrise = LocalTime.of(riseH, riseM)
        val setH = parseBengaliOrLatinHour(sunTimes.sunsetTime, 18).let { if (it < 12) it + 12 else it }
        val setM = parseBengaliOrLatinMinute(sunTimes.sunsetTime, 15)
        val sunset = LocalTime.of(setH.coerceIn(12, 23), setM.coerceIn(0, 59))

        val items = listOf(
            InterfaithScheduleItem(
                id = "morning_vandana",
                titleBn = "প্রাতঃ বন্দনা ও শীল গ্রহণ",
                titleEn = "Morning Vandana",
                timeRangeBn = "${formatTimeBn(s1Start)} - ${formatTimeBn(s1End)}",
                timeRangeEn = "${formatTimeEn(s1Start)} - ${formatTimeEn(s1End)}",
                iconEmoji = "☸️",
                subtitleBn = "ত্রিশরণ ও পঞ্চশীল পাঠ",
                descriptionBn = "বুদ্ধ, ধর্ম ও সংঘের চরণে প্রণাম, প্রদীপ ও ধূপ জ্বালিয়ে দিনের শুভারম্ভ।",
                isCurrent = isS1,
                startTime = s1Start,
                endTime = s1End
            ),
            InterfaithScheduleItem(
                id = "buddha_puja",
                titleBn = "বুদ্ধ পূজা ও আহার উৎসর্গ",
                titleEn = "Buddha Puja & Dana",
                timeRangeBn = "${formatTimeBn(s2Start)} - ${formatTimeBn(s2End)}",
                timeRangeEn = "${formatTimeEn(s2Start)} - ${formatTimeEn(s2End)}",
                iconEmoji = "🍚",
                subtitleBn = "মধ্যাহ্নের পূর্বে সংঘের খাদ্য নিবেদন",
                descriptionBn = "বুদ্ধ মূর্তিতে অন্ন, মিষ্টান্ন ও সুবাসিত পানীয় উৎসর্গ এবং ভিক্ষু সংঘকে অন্নদান।",
                isCurrent = isS2,
                startTime = s2Start,
                endTime = s2End
            ),
            InterfaithScheduleItem(
                id = "midday_meditation",
                titleBn = "মধ্যাহ্ন ভাবনা (বিদর্শন ধ্যান)",
                titleEn = "Midday Meditation",
                timeRangeBn = "${formatTimeBn(s3Start)} - ${formatTimeBn(s3End)}",
                timeRangeEn = "${formatTimeEn(s3Start)} - ${formatTimeEn(s3End)}",
                iconEmoji = "🧘",
                subtitleBn = "আনাপানসতী ও শ্বাস-প্রশ্বাসে একাগ্রতা",
                descriptionBn = "চিত্ত স্থিরীকরণ ও মানসিক প্রশান্তির জন্য আত্মপর্যবেক্ষণ ধ্যান।",
                isCurrent = isS3,
                startTime = s3Start,
                endTime = s3End
            ),
            InterfaithScheduleItem(
                id = "evening_chanting",
                titleBn = "সায়ং বন্দনা ও সূত্রপাঠ (পরিত্ত)",
                titleEn = "Evening Chanting (Paritta)",
                timeRangeBn = "${formatTimeBn(s4Start)} - ${formatTimeBn(s4End)}",
                timeRangeEn = "${formatTimeEn(s4Start)} - ${formatTimeEn(s4End)}",
                iconEmoji = "🕯️",
                subtitleBn = "মঙ্গল সূত্র ও রতন সূত্র শ্রবণ",
                descriptionBn = "সকল অশুভ শক্তি নাশ ও গৃহে শান্তি কামনায় পবিত্র পালি সূত্রের সমবেত পাঠ।",
                isCurrent = isS4,
                startTime = s4Start,
                endTime = s4End
            ),
            InterfaithScheduleItem(
                id = "metta_bhavana",
                titleBn = "মৈত্রী ভাবনা (সর্বজীবের মঙ্গল)",
                titleEn = "Metta Bhavana",
                timeRangeBn = "${formatTimeBn(s5Start)} - ${formatTimeBn(s5End)}",
                timeRangeEn = "${formatTimeEn(s5Start)} - ${formatTimeEn(s5End)}",
                iconEmoji = "🕊️",
                subtitleBn = "জগতের সকল প্রাণী সুখী হোক",
                descriptionBn = "হিংসা ও ক্রোধ বর্জন করে বিশ্ব চরাচরের সকল জীবের প্রতি অপার ভালোবাসা ছড়িয়ে দেওয়া।",
                isCurrent = isS5,
                startTime = s5Start,
                endTime = s5End
            )
        )

        val countdown = calculateCountdown(items, now, sunrise, sunset)

        return BuddhistScheduleResult(
            isUposathaToday = isUposatha,
            uposathaTitleBn = uposathaTitle,
            uposathaSubtitleBn = uposathaSubtitle,
            currentChantingSessionBn = currentSession,
            moonPhaseIcon = dailyPanjika.tithi.moonPhaseIcon,
            scheduleItems = items,
            countdown = countdown,
            preceptAdviceBn = "প্রাণীহত্যা, চুরি, ব্যভিচার, মিথ্যাচার ও মাদক পরিহার করে আত্মকল্যাণ সাধন করুন।"
        )
    }

    /**
     * Calculates Christian daily schedule (Liturgy of the Hours, Sunday Mass, Angelus).
     */
    fun calculateChristianSchedule(
        date: LocalDate,
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): ChristianScheduleResult {
        val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
        val currentTime = now.toLocalTime()
        val sunTimes = BangladeshSunTithiCalculator.calculateSunTimes(date, districtNameBn)
        val riseH = parseBengaliOrLatinHour(sunTimes.sunriseTime, 5)
        val riseM = parseBengaliOrLatinMinute(sunTimes.sunriseTime, 45)
        val sunrise = LocalTime.of(riseH, riseM)
        val setH = parseBengaliOrLatinHour(sunTimes.sunsetTime, 18).let { if (it < 12) it + 12 else it }
        val setM = parseBengaliOrLatinMinute(sunTimes.sunsetTime, 15)
        val sunset = LocalTime.of(setH.coerceIn(12, 23), setM.coerceIn(0, 59))

        // Daily Canonical Hours
        val mStart = LocalTime.of(6, 0)
        val mEnd = LocalTime.of(6, 45)

        val aStart = LocalTime.of(12, 0)
        val aEnd = LocalTime.of(12, 30)

        val eStart = LocalTime.of(18, 0)
        val eEnd = LocalTime.of(18, 45)

        val cStart = LocalTime.of(21, 0)
        val cEnd = LocalTime.of(21, 30)

        val isM = isTimeBetween(currentTime, mStart, mEnd)
        val isA = isTimeBetween(currentTime, aStart, aEnd)
        val isE = isTimeBetween(currentTime, eStart, eEnd)
        val isC = isTimeBetween(currentTime, cStart, cEnd)

        val currentTitle = when {
            isM -> "এখন প্রাতঃকালীন উপাসনা (Lauds)"
            isA -> "এখন মধ্যাহ্ন ঘণ্টা ও প্রার্থনা (Angelus)"
            isE -> "এখন সায়াহ্নিক প্রার্থনা (Vespers)"
            isC -> "এখন নিশীথ সমর্পণ প্রার্থনা (Compline)"
            isSunday -> "আজ প্রভুর পবিত্র রবিবার (Sunday Service / Mass)"
            else -> "প্রভুর উপস্থিতি ও বাইবেল ধ্যানের সময়"
        }

        val items = listOf(
            InterfaithScheduleItem(
                id = "morning_lauds",
                titleBn = "প্রাতঃকালীন প্রার্থনা (Lauds)",
                titleEn = "Morning Prayer (Lauds)",
                timeRangeBn = "${formatTimeBn(mStart)} - ${formatTimeBn(mEnd)}",
                timeRangeEn = "${formatTimeEn(mStart)} - ${formatTimeEn(mEnd)}",
                iconEmoji = "☀️",
                subtitleBn = "নতুন দিনের জন্য ঈশ্বরের ধন্যবাদ",
                descriptionBn = "গীতসংহিতা পাঠ, নতুন প্রত্যুষে প্রভুর অনুগ্রহের জন্য কৃতজ্ঞতা ও দিনের কাজের উৎসর্গ।",
                isCurrent = isM,
                startTime = mStart,
                endTime = mEnd
            ),
            InterfaithScheduleItem(
                id = "midday_angelus",
                titleBn = "মধ্যাহ্ন ঘন্টাধ্বনি ও প্রার্থনা (Angelus)",
                titleEn = "Midday Prayer (Angelus)",
                timeRangeBn = "${formatTimeBn(aStart)} - ${formatTimeBn(aEnd)}",
                timeRangeEn = "${formatTimeEn(aStart)} - ${formatTimeEn(aEnd)}",
                iconEmoji = "🔔",
                subtitleBn = "খ্রিস্টের আগমন ও শান্তির স্মরণ",
                descriptionBn = "দিনের ব্যস্ততার মাঝে থেমে গিয়ে ঈশ্বরের সান্নিধ্য লাভ ও বিশ্বশান্তির জন্য প্রার্থনা।",
                isCurrent = isA,
                startTime = aStart,
                endTime = aEnd
            ),
            InterfaithScheduleItem(
                id = "evening_vespers",
                titleBn = "সায়াহ্নিক উপাসনা (Vespers)",
                titleEn = "Evening Prayer (Vespers)",
                timeRangeBn = "${formatTimeBn(eStart)} - ${formatTimeBn(eEnd)}",
                timeRangeEn = "${formatTimeEn(eStart)} - ${formatTimeEn(eEnd)}",
                iconEmoji = "🕯️",
                subtitleBn = "সূর্যাস্তে ধন্যবাদ ও মহিমা কীর্তন",
                descriptionBn = "দিনের সকল অর্জনের জন্য প্রভুকে ধন্যবাদ, পরিবার ও পীড়িতদের জন্য মধ্যস্থতামূলক প্রার্থনা।",
                isCurrent = isE,
                startTime = eStart,
                endTime = eEnd
            ),
            InterfaithScheduleItem(
                id = "night_compline",
                titleBn = "রাত্রিকালীন কমপ্লাইন (Compline)",
                titleEn = "Night Prayer (Compline)",
                timeRangeBn = "${formatTimeBn(cStart)} - ${formatTimeBn(cEnd)}",
                timeRangeEn = "${formatTimeEn(cStart)} - ${formatTimeEn(cEnd)}",
                iconEmoji = "✝️",
                subtitleBn = "নিশীথ শান্তির জন্য আত্মনিবেদন",
                descriptionBn = "দিনের ভুলত্রুটির জন্য ক্ষমা প্রার্থনা এবং শান্তিপূর্ণ ঘুমের জন্য প্রভুর চরণে সমর্পণ।",
                isCurrent = isC,
                startTime = cStart,
                endTime = cEnd
            )
        )

        val countdown = calculateCountdown(items, now, sunrise, sunset)

        return ChristianScheduleResult(
            isSundayToday = isSunday,
            liturgicalSeasonBn = if (isSunday) "পবিত্র প্রভু দিবস (Lord's Day)" else "নিত্য খ্রিস্টীয় আরাধনা",
            currentOfficeTitleBn = currentTitle,
            sundayMassTimingBn = "প্রভাতী প্রার্থনা: সকাল ০৯:০০ • সায়াহ্নিক উপাসনা: বিকাল ০৫:০০",
            scheduleItems = items,
            countdown = countdown,
            scriptureThoughtBn = "\"প্রভু আমার পালক, আমার কোনো অভাব হবে না।\" (গীতসংহিতা ২৩:১)"
        )
    }

    /**
     * Calculates Jewish daily schedule (Shacharit, Mincha, Maariv, Shabbat candle lighting & Havdalah).
     */
    fun calculateJewishSchedule(
        date: LocalDate,
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): JewishScheduleResult {
        val sunTimes = BangladeshSunTithiCalculator.calculateSunTimes(date, districtNameBn)
        val currentTime = now.toLocalTime()
        val dayOfWeek = date.dayOfWeek

        val isFriday = dayOfWeek == DayOfWeek.FRIDAY
        val isShabbat = dayOfWeek == DayOfWeek.SATURDAY

        // Sunrise & Sunset
        val riseH = parseBengaliOrLatinHour(sunTimes.sunriseTime, 5)
        val riseM = parseBengaliOrLatinMinute(sunTimes.sunriseTime, 45)
        val sunrise = LocalTime.of(riseH, riseM)

        val setH = parseBengaliOrLatinHour(sunTimes.sunsetTime, 18).let { if (it < 12) it + 12 else it }
        val setM = parseBengaliOrLatinMinute(sunTimes.sunsetTime, 15)
        val sunset = LocalTime.of(setH.coerceIn(12, 23), setM.coerceIn(0, 59))

        // 1. Shacharit: Sunrise to ~3 hours after
        val shacharitStart = sunrise
        val shacharitEnd = sunrise.plusHours(3)

        // 2. Mincha: 1 hour before sunset to sunset
        val minchaStart = sunset.minusHours(2)
        val minchaEnd = sunset

        // 3. Maariv: Nightfall (sunset + 35 min) onwards
        val maarivStart = sunset.plusMinutes(35)
        val maarivEnd = LocalTime.of(21, 30)

        val isShach = isTimeBetween(currentTime, shacharitStart, shacharitEnd)
        val isMin = isTimeBetween(currentTime, minchaStart, minchaEnd)
        val isMaar = isTimeBetween(currentTime, maarivStart, maarivEnd)

        val candleLightingTime = sunset.minusMinutes(18)
        val havdalahTime = sunset.plusMinutes(42)

        val currentTitle = when {
            isShabbat -> "আজ মহাপবিত্র শাব্বাত দিবস (Shabbat Shalom)"
            isShach -> "এখন প্রাতঃকালীন শাখারিত প্রার্থনা (Shacharit)"
            isMin -> "এখন অপরাহ্নের মিনহা প্রার্থনা (Mincha)"
            isMaar -> "এখন সান্ধ্য মারিভ প্রার্থনা (Maariv)"
            else -> "তোরাহ পাঠ ও ঈশ্বর স্মরণের সময়"
        }

        val items = listOf(
            InterfaithScheduleItem(
                id = "shacharit",
                titleBn = "শাখারিত (প্রাতঃকালীন প্রার্থনা)",
                titleEn = "Shacharit (Morning Prayer)",
                timeRangeBn = "${formatTimeBn(shacharitStart)} - ${formatTimeBn(shacharitEnd)}",
                timeRangeEn = "${formatTimeEn(shacharitStart)} - ${formatTimeEn(shacharitEnd)}",
                iconEmoji = "✡️",
                subtitleBn = "তালিত ও তেফিলিন পরিধান",
                descriptionBn = "শেমা ইসরায়েল পাঠ, মোদে আনি (কৃতজ্ঞতা) ও অষ্টাদশ আশীর্বাদ (আমিদাহ) নিবেদন।",
                isCurrent = isShach,
                startTime = shacharitStart,
                endTime = shacharitEnd
            ),
            InterfaithScheduleItem(
                id = "mincha",
                titleBn = "মিনহা (অপরাহ্নের প্রার্থনা)",
                titleEn = "Mincha (Afternoon Prayer)",
                timeRangeBn = "${formatTimeBn(minchaStart)} - ${formatTimeBn(minchaEnd)}",
                timeRangeEn = "${formatTimeEn(minchaStart)} - ${formatTimeEn(minchaEnd)}",
                iconEmoji = "📜",
                subtitleBn = "সূর্যাস্তের পূর্বে সংক্ষিপ্ত আমিদাহ",
                descriptionBn = "দিনের ব্যস্ততার মাঝে সৃষ্টিকর্তার স্মরণ ও আত্মশুদ্ধির একাগ্র প্রার্থনা।",
                isCurrent = isMin,
                startTime = minchaStart,
                endTime = minchaEnd
            ),
            InterfaithScheduleItem(
                id = "maariv",
                titleBn = "মারিভ / আরভিত (সান্ধ্য প্রার্থনা)",
                titleEn = "Maariv (Evening Prayer)",
                timeRangeBn = "${formatTimeBn(maarivStart)} - ${formatTimeBn(maarivEnd)}",
                timeRangeEn = "${formatTimeEn(maarivStart)} - ${formatTimeEn(maarivEnd)}",
                iconEmoji = "🕯️",
                subtitleBn = "আকাশে তারকারাজি আবির্ভাবের পর",
                descriptionBn = "রাতের প্রথম ভাগে শেমা পাঠ ও আল্লাহর নিরাপত্তার জন্য হাশকিভেইনু প্রার্থনা।",
                isCurrent = isMaar,
                startTime = maarivStart,
                endTime = maarivEnd
            )
        )

        val countdown = calculateCountdown(items, now, sunrise, sunset)

        return JewishScheduleResult(
            isShabbatToday = isShabbat,
            isFridayErevShabbat = isFriday,
            shabbatCandleLightingBn = "শুক্রবার ${formatTimeBn(candleLightingTime)} (সূর্যাস্তের ১৮ মি. পূর্বে)",
            shabbatHavdalahBn = "শনিবার ${formatTimeBn(havdalahTime)} (সূর্যাস্তের ৪২ মি. পর)",
            currentTefillahBn = currentTitle,
            scheduleItems = items,
            countdown = countdown,
            torahPortionBn = "\"শোনো হে ইসরায়েল, আমাদের ঈশ্বর প্রভু এক ও অদ্বিতীয়।\" (দ্বিতীয় বিবরণ ৬:৪)"
        )
    }

    /**
     * Calculates Universal Spiritual and Mindfulness Schedule (Other).
     */
    fun calculateOtherSchedule(
        date: LocalDate,
        districtNameBn: String = "সিরাজগঞ্জ",
        now: LocalDateTime = LocalDateTime.now()
    ): OtherScheduleResult {
        val sunTimes = BangladeshSunTithiCalculator.calculateSunTimes(date, districtNameBn)
        val currentTime = now.toLocalTime()
        val riseH = parseBengaliOrLatinHour(sunTimes.sunriseTime, 5)
        val riseM = parseBengaliOrLatinMinute(sunTimes.sunriseTime, 45)
        val sunrise = LocalTime.of(riseH, riseM)
        val setH = parseBengaliOrLatinHour(sunTimes.sunsetTime, 18).let { if (it < 12) it + 12 else it }
        val setM = parseBengaliOrLatinMinute(sunTimes.sunsetTime, 15)
        val sunset = LocalTime.of(setH.coerceIn(12, 23), setM.coerceIn(0, 59))

        val s1Start = LocalTime.of(5, 30)
        val s1End = LocalTime.of(6, 30)

        val s2Start = LocalTime.of(12, 0)
        val s2End = LocalTime.of(13, 0)

        val s3Start = LocalTime.of(17, 15)
        val s3End = LocalTime.of(18, 15)

        val s4Start = LocalTime.of(21, 0)
        val s4End = LocalTime.of(22, 0)

        val isS1 = isTimeBetween(currentTime, s1Start, s1End)
        val isS2 = isTimeBetween(currentTime, s2Start, s2End)
        val isS3 = isTimeBetween(currentTime, s3Start, s3End)
        val isS4 = isTimeBetween(currentTime, s4Start, s4End)

        val items = listOf(
            InterfaithScheduleItem(
                id = "morning_mindfulness",
                titleBn = "প্রভাতী ধ্যান ও আত্মশুদ্ধি",
                titleEn = "Morning Mindfulness & Peace",
                timeRangeBn = "${formatTimeBn(s1Start)} - ${formatTimeBn(s1End)}",
                timeRangeEn = "${formatTimeEn(s1Start)} - ${formatTimeEn(s1End)}",
                iconEmoji = "🧘",
                subtitleBn = "শ্বাস-প্রশ্বাস ও ইতিবাচক সংকল্প",
                descriptionBn = "নতুন দিনের সূচনায় মনকে স্থির, শান্ত ও অহিংস ভাবনায় উজ্জীবিত করার সাধনা।",
                isCurrent = isS1,
                startTime = s1Start,
                endTime = s1End
            ),
            InterfaithScheduleItem(
                id = "midday_gratitude",
                titleBn = "মধ্যাহ্ন নীরবতা ও কৃতজ্ঞতা",
                titleEn = "Midday Silence & Gratitude",
                timeRangeBn = "${formatTimeBn(s2Start)} - ${formatTimeBn(s2End)}",
                timeRangeEn = "${formatTimeEn(s2Start)} - ${formatTimeEn(s2End)}",
                iconEmoji = "🌿",
                subtitleBn = "জীবনের উপহারের প্রতি কৃতজ্ঞতা",
                descriptionBn = "কর্মব্যস্ততার মাঝে ৫-১০ মিনিট নীরব থেকে নিজের অনুভূতি ও সৃষ্টির সৌন্দর্যের প্রতি কৃতজ্ঞতা প্রকাশ।",
                isCurrent = isS2,
                startTime = s2Start,
                endTime = s2End
            ),
            InterfaithScheduleItem(
                id = "evening_nature",
                titleBn = "সায়াহ্ন প্রকৃতি সংযোগ ও প্রশান্তি",
                titleEn = "Sunset Reflection & Nature",
                timeRangeBn = "${formatTimeBn(s3Start)} - ${formatTimeBn(s3End)}",
                timeRangeEn = "${formatTimeEn(s3Start)} - ${formatTimeEn(s3End)}",
                iconEmoji = "🌅",
                subtitleBn = "সূর্যাস্ত অবলোকন ও চিত্তবিশ্রাম",
                descriptionBn = "দিনের কর্মশেষে গোধূলির আলোয় মন থেকে ক্লান্তি ও চাপ মুক্ত করে অন্তরকে শান্ত করা।",
                isCurrent = isS3,
                startTime = s3Start,
                endTime = s3End
            ),
            InterfaithScheduleItem(
                id = "night_reflection",
                titleBn = "রাত্রিকালীন আত্মবিশ্লেষণ ও সমাহিত নিদ্রা",
                titleEn = "Night Gratitude & Rest",
                timeRangeBn = "${formatTimeBn(s4Start)} - ${formatTimeBn(s4End)}",
                timeRangeEn = "${formatTimeEn(s4Start)} - ${formatTimeEn(s4End)}",
                iconEmoji = "🌌",
                subtitleBn = "ক্ষমা, সমর্পণ ও প্রশান্ত মন",
                descriptionBn = "সারাদিনের ভুলত্রুটি ক্ষমা করে সবাইকে শুভকামনা জানিয়ে শান্তিময় বিশ্রামের প্রস্তুতি।",
                isCurrent = isS4,
                startTime = s4Start,
                endTime = s4End
            )
        )

        val countdown = calculateCountdown(items, now, sunrise, sunset)

        return OtherScheduleResult(
            titleBn = "সার্বজনীন আধ্যাত্মিকতা ও আত্মশুদ্ধি",
            subtitleBn = "মননশীলতা, অন্তরের শান্তি ও প্রকৃতির সাথে সামঞ্জস্যপূর্ণ জীবনযাপন",
            scheduleItems = items,
            countdown = countdown,
            dailyThoughtBn = "\"শান্তি বাইরে খোঁজার বিষয় নয়; আপনার অন্তরের গভীরেই শান্তির মূল উৎস অবস্থিত।\""
        )
    }

    fun calculateCountdown(
        items: List<InterfaithScheduleItem>,
        now: LocalDateTime,
        sunrise: LocalTime,
        sunset: LocalTime
    ): InterfaithCountdown {
        val today = now.toLocalDate()
        val currentTime = now.toLocalTime()

        val activeItem = items.find { it.isCurrent || isTimeBetween(currentTime, it.startTime, it.endTime) }

        val currentName: String
        val statusLabel: String
        val icon: String
        val remainingSeconds: Long
        val totalSeconds: Long

        if (activeItem != null) {
            currentName = activeItem.titleBn
            statusLabel = "সময় শেষ হতে বাকি"
            icon = activeItem.iconEmoji

            val startDT = LocalDateTime.of(today, activeItem.startTime)
            val endDT = if (activeItem.endTime.isBefore(activeItem.startTime)) {
                LocalDateTime.of(today.plusDays(1), activeItem.endTime)
            } else {
                LocalDateTime.of(today, activeItem.endTime)
            }

            remainingSeconds = maxOf(0L, java.time.temporal.ChronoUnit.SECONDS.between(now, endDT))
            totalSeconds = maxOf(1L, java.time.temporal.ChronoUnit.SECONDS.between(startDT, endDT))
        } else {
            val nextItem = items.firstOrNull { it.startTime.isAfter(currentTime) } ?: items.first()
            currentName = nextItem.titleBn
            statusLabel = "শুরু হতে বাকি"
            icon = nextItem.iconEmoji

            val isTomorrow = !nextItem.startTime.isAfter(currentTime)
            val nextDT = LocalDateTime.of(if (isTomorrow) today.plusDays(1) else today, nextItem.startTime)

            remainingSeconds = maxOf(0L, java.time.temporal.ChronoUnit.SECONDS.between(now, nextDT))
            totalSeconds = maxOf(1L, remainingSeconds)
        }

        val remH = remainingSeconds / 3600
        val remM = (remainingSeconds % 3600) / 60
        val remS = remainingSeconds % 60
        val remFormatted = "%02d:%02d:%02d".format(remH, remM, remS).toBnDigits()

        val progress = if (totalSeconds > 0) {
            (1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())).coerceIn(0.05f, 1f)
        } else 0.5f

        val sunriseDT = LocalDateTime.of(today, sunrise)
        val sunsetDT = LocalDateTime.of(today, sunset)
        val isDaylight = !now.isBefore(sunriseDT) && now.isBefore(sunsetDT)

        val celProgress = if (isDaylight) {
            val totalDay = maxOf(1L, java.time.temporal.ChronoUnit.SECONDS.between(sunriseDT, sunsetDT))
            val elapsed = maxOf(0L, java.time.temporal.ChronoUnit.SECONDS.between(sunriseDT, now))
            (elapsed.toFloat() / totalDay.toFloat()).coerceIn(0f, 1f)
        } else {
            val (nightStart, nightEnd) = if (now.isBefore(sunriseDT)) {
                Pair(sunsetDT.minusDays(1), sunriseDT)
            } else {
                Pair(sunsetDT, sunriseDT.plusDays(1))
            }
            val totalNight = maxOf(1L, java.time.temporal.ChronoUnit.SECONDS.between(nightStart, nightEnd))
            val elapsed = maxOf(0L, java.time.temporal.ChronoUnit.SECONDS.between(nightStart, now))
            (elapsed.toFloat() / totalNight.toFloat()).coerceIn(0f, 1f)
        }

        return InterfaithCountdown(
            currentPeriodNameBn = currentName,
            statusLabelBn = statusLabel,
            remainingTimeFormatted = remFormatted,
            remainingProgress = progress,
            isDaylight = isDaylight,
            celestialProgress = celProgress,
            currentIconEmoji = icon
        )
    }

    private fun isTimeBetween(current: LocalTime, start: LocalTime, end: LocalTime): Boolean {
        return if (start.isBefore(end)) {
            !current.isBefore(start) && !current.isAfter(end)
        } else {
            !current.isBefore(start) || !current.isAfter(end)
        }
    }

    fun formatTimeBn(time: LocalTime): String {
        val h = if (time.hour % 12 == 0) 12 else time.hour % 12
        val period = when (time.hour) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..14 -> "দুপুর"
            in 15..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        return "$period %02d:%02d".format(h, time.minute).toBnDigits()
    }

    fun formatTimeEn(time: LocalTime): String {
        val h = if (time.hour % 12 == 0) 12 else time.hour % 12
        val amPm = if (time.hour < 12) "AM" else "PM"
        return "%02d:%02d %s".format(h, time.minute, amPm)
    }

    private fun parseBengaliOrLatinHour(timeStr: String, fallback: Int): Int {
        val normalized = timeStr.replace("০","0").replace("১","1").replace("২","2").replace("৩","3")
            .replace("৪","4").replace("৫","5").replace("৬","6").replace("৭","7").replace("৮","8").replace("৯","9")
        val parts = normalized.trim().split(':')
        return parts.firstOrNull()?.filter { it.isDigit() }?.toIntOrNull() ?: fallback
    }

    private fun parseBengaliOrLatinMinute(timeStr: String, fallback: Int): Int {
        val normalized = timeStr.replace("০","0").replace("১","1").replace("২","2").replace("৩","3")
            .replace("৪","4").replace("৫","5").replace("৬","6").replace("৭","7").replace("৮","8").replace("৯","9")
        val parts = normalized.trim().split(':')
        return if (parts.size > 1) parts[1].take(2).filter { it.isDigit() }.toIntOrNull() ?: fallback else fallback
    }
}
