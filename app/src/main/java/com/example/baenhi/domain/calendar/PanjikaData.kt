package com.example.baenhi.domain.calendar

import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Extra Panjika data computed from the same sun/moon engine the rest of
 * the app uses: upcoming Purnima / Amavasya / Ekadashi dates, the
 * bar-bela / kal-bela / kal-ratri windows, and approximate moonrise.
 */
object PanjikaData {

    data class TithiDay(
        val date: LocalDate,
        val nameBn: String,
        val pakshaBn: String,
        /** Actual tithi interval, Bangladesh local time. */
        val start: LocalDateTime? = null,
        val end: LocalDateTime? = null,
        val pakshaStart: LocalDateTime? = null,
        val pakshaEnd: LocalDateTime? = null
    )

    /**
     * Next [count] days whose tithi name contains [marker]
     * (পূর্ণিমা/অমাবস্যা/একাদশী), each with its real start/end.
     * Scanning uses the cheap name-only lookup; the full interval
     * search runs only for matching days.
     */
    fun nextTithiDays(from: LocalDate, marker: String, count: Int = 12): List<TithiDay> {
        val out = mutableListOf<TithiDay>()
        // A long tithi (>24h) can prevail at two consecutive sunrises;
        // dedupe by interval start so it is listed once. A short
        // (kshaya) tithi can start and end between two sunrises and
        // would be missed entirely; detect that case explicitly.
        val seenStarts = mutableSetOf<LocalDateTime>()
        var d = from
        var guard = 0
        while (out.size < count && guard < 700) {
            val todayName = BangladeshSunTithiCalculator.tithiNameBnForDate(d)
            if (todayName.contains(marker)) {
                val tithi = BangladeshSunTithiCalculator.calculateTithi(d)
                val start = tithi.start
                if (start == null || seenStarts.add(start)) {
                    out += TithiDay(
                        date = d,
                        nameBn = tithi.nameBn,
                        pakshaBn = tithi.pakshaBn,
                        start = tithi.start,
                        end = tithi.end,
                        pakshaStart = tithi.pakshaStart,
                        pakshaEnd = tithi.pakshaEnd
                    )
                }
            } else if (BangladeshSunTithiCalculator.tithiNameBnForDate(d.plusDays(1))
                    .contains(marker)
            ) {
                // Marker tithi begins before tomorrow's sunrise. If it
                // also ends before then, it never prevails at sunrise
                // (kshaya) and today is its observance day.
                val tithi = BangladeshSunTithiCalculator.calculateTithi(d)
                val nextStart = tithi.nextStart
                val nextEnd = tithi.nextEnd
                if (tithi.nextTithiBn.contains(marker) && nextStart != null &&
                    nextEnd != null && nextStart.toLocalDate() == d &&
                    !nextEnd.isAfter(d.plusDays(1).atTime(6, 0)) &&
                    seenStarts.add(nextStart)
                ) {
                    out += TithiDay(
                        date = d,
                        nameBn = tithi.nextTithiBn,
                        pakshaBn = tithi.pakshaBn,
                        start = nextStart,
                        end = nextEnd,
                        pakshaStart = tithi.pakshaStart,
                        pakshaEnd = tithi.pakshaEnd
                    )
                }
            }
            d = d.plusDays(1)
            guard++
        }
        return out
    }

    fun daysUntilNextTithi(from: LocalDate, marker: String): Int =
        nextTithiDays(from, marker, 1).firstOrNull()?.let {
            (it.date.toEpochDay() - from.toEpochDay()).toInt()
        } ?: -1

    // ---- Detailed observance formatting (reference panjika style) ----

    private val WEEKDAYS_BN = listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )

    fun weekdayBn(date: LocalDate): String = WEEKDAYS_BN[date.dayOfWeek.value - 1]

    /** Bangla ordinal suffix: ১লা, ২রা, ৩রা, ৪ঠা, ৫ই–১৮ই, ১৯শে–৩১শে. */
    fun banglaOrdinal(day: Int): String {
        val suffix = when (day) {
            1 -> "লা"; 2, 3 -> "রা"; 4 -> "ঠা"
            in 5..18 -> "ই"
            else -> "শে"
        }
        return day.toString().toBnDigits() + suffix
    }

    /** "৬ই মাঘ ১৪৩৩, বৃহস্পতিবার" */
    fun formatBanglaDateOrdinal(date: LocalDate, withYear: Boolean = true): String {
        val b = BanglaCalendarEngine.fromLocalDate(date)
        val year = if (withYear) " " + b.year.toString().toBnDigits() else ""
        return "${banglaOrdinal(b.day)} ${b.monthNameBn}$year, ${weekdayBn(date)}"
    }

    /** "৬ই মাঘ, বৃহস্পতিবার, রাত্রি ৯:০৩" (রাত shown as রাত্রি, panjika style). */
    fun formatBanglaDateTimeOrdinal(dt: LocalDateTime): String {
        val time = BangladeshSunTithiCalculator.formatTimeBn(dt)
            .replaceFirst("রাত ", "রাত্রি ")
        return "${formatBanglaDateOrdinal(dt.toLocalDate(), withYear = false)}, $time"
    }

    /** "২১ ঘণ্টা ৩৯ মিনিট" / "১৪ দিন ১৮ ঘণ্টা ২ মিনিট" */
    fun durationBn(start: LocalDateTime?, end: LocalDateTime?): String {
        if (start == null || end == null) return "—"
        val mins = Duration.between(start, end).toMinutes().coerceAtLeast(0)
        val days = mins / (24 * 60)
        val hours = (mins % (24 * 60)) / 60
        val minutes = mins % 60
        return buildString {
            if (days > 0) append("${days.toString().toBnDigits()} দিন ")
            if (hours > 0 || days == 0L) append("${hours.toString().toBnDigits()} ঘণ্টা ")
            append("${minutes.toString().toBnDigits()} মিনিট")
        }.trim()
    }

    data class ObservanceInfo(
        /** e.g. "পৌষী পূর্ণিমা", "মাঘী অমাবস্যা", "শুক্ল একাদশী (মাঘ মাস)" */
        val titleBn: String,
        /** Civil date the tithi prevails at sunrise — উপবাস/পালনের দিন. */
        val observanceDate: LocalDate,
        /** First evening/night the tithi is running — নিশিপালন. */
        val nishipalanDate: LocalDate,
        val start: LocalDateTime?,
        val end: LocalDateTime?
    )

    private val MONTH_ADJECTIVE_BN = listOf(
        "বৈশাখী", "জ্যৈষ্ঠী", "আষাঢ়ী", "শ্রাবণী", "ভাদ্রী", "আশ্বিনী",
        "কার্তিকী", "অগ্রহায়ণী", "পৌষী", "মাঘী", "ফাল্গুনী", "চৈত্রী"
    )

    /**
     * নিশিপালন = first civil date whose evening-to-midnight stretch
     * (18:00–24:00) the tithi is running during. Falls back to the
     * evening before the observance day for purely daytime tithis.
     */
    fun nishipalanDate(day: TithiDay): LocalDate {
        val start = day.start ?: return day.date.minusDays(1)
        val end = day.end ?: return day.date.minusDays(1)
        var d = start.toLocalDate().minusDays(1)
        while (!d.isAfter(end.toLocalDate())) {
            val eveningStart = d.atTime(18, 0)
            val midnight = d.plusDays(1).atStartOfDay()
            if (start.isBefore(midnight) && end.isAfter(eveningStart)) return d
            d = d.plusDays(1)
        }
        return day.date.minusDays(1)
    }

    fun observanceFor(day: TithiDay): ObservanceInfo {
        val bangla = BanglaCalendarEngine.fromLocalDate(day.date)
        val adjective = MONTH_ADJECTIVE_BN[bangla.month - 1]
        val title = when {
            day.nameBn.contains("পূর্ণিমা") -> "$adjective পূর্ণিমা"
            day.nameBn.contains("অমাবস্যা") -> "$adjective অমাবস্যা"
            else -> "${day.nameBn} (${bangla.monthNameBn} মাস)"
        }
        return ObservanceInfo(
            titleBn = title,
            observanceDate = day.date,
            nishipalanDate = nishipalanDate(day),
            start = day.start,
            end = day.end
        )
    }

    /**
     * Full reference-style block:
     * পৌষী পূর্ণিমা
     * উপবাস - ০৭ মাঘ ১৪৩৩  শুক্রবার  ২২ জানুয়ারি ২০২৭
     * নিশিপালন: ৬ই মাঘ, বৃহস্পতিবার
     * আরম্ভ: ৬ই মাঘ, বৃহস্পতিবার, রাত্রি ৯:০৩ হইতে
     * শেষ: ৭ই মাঘ, শুক্রবার, রাত্রি ৬:৪২ পর্যন্ত।
     */
    fun observanceBlockBn(day: TithiDay, today: LocalDate): String {
        val obs = observanceFor(day)
        val b = BanglaCalendarEngine.fromLocalDate(obs.observanceDate)
        val days = (obs.observanceDate.toEpochDay() - today.toEpochDay()).toInt()
        return buildString {
            appendLine(obs.titleBn)
            appendLine(
                "উপবাস - ${b.day.toString().padStart(2, '0').toBnDigits()} ${b.monthNameBn} " +
                    "${b.year.toString().toBnDigits()}  ${weekdayBn(obs.observanceDate)}  " +
                    BangladeshSunTithiCalculator.formatDateBn(obs.observanceDate)
                        .substringBeforeLast(",")
            )
            appendLine("নিশিপালন: ${formatBanglaDateOrdinal(obs.nishipalanDate, withYear = false)}")
            obs.start?.let { appendLine("আরম্ভ: ${formatBanglaDateTimeOrdinal(it)} হইতে") }
            obs.end?.let { appendLine("শেষ: ${formatBanglaDateTimeOrdinal(it)} পর্যন্ত।") }
            appendLine("স্থায়িত্ব: ${durationBn(obs.start, obs.end)}")
            append(
                when {
                    days == 0 -> "আজ"
                    days == 1 -> "আগামীকাল"
                    days > 1 -> "${days.toString().toBnDigits()} দিন পর"
                    else -> "${(-days).toString().toBnDigits()} দিন আগে"
                }
            )
        }
    }

    data class DayWindows(
        val barBela: String,
        val kalBela: String,
        val kalRatri: String,
        val amritaYoga: String,
        val mahendraYoga: String
    )

    /**
     * Bar-bela, Kal-bela and Kal-ratri are the inauspicious eighth-parts
     * of day/night by weekday; Amrita/Mahendra yoga windows are derived
     * from the same daylight division. Times are district sunrise based.
     */
    fun dayWindows(date: LocalDate, districtName: String): DayWindows {
        val sun = BangladeshSunTithiCalculator.calculateSunTimes(date, districtName)
        val rise = parse(sun.sunriseEn)
        val set = parse(sun.sunsetEn)
        val dayPart = (set - rise) / 8
        val nightPart = ((24 * 60 - (set - rise)) / 8)
        val idx = date.dayOfWeek.value % 7 // Sunday=0
        // 1-based eighth-part tables, Sunday first.
        val barPart = listOf(8, 2, 7, 5, 6, 4, 3)
        val kalPart = listOf(7, 6, 5, 4, 3, 2, 1)
        fun dayWindow(p: Int) = "${fmt(rise + (p - 1) * dayPart)} – ${fmt(rise + p * dayPart)}"
        fun nightWindow(p: Int) = "${fmt(set + (p - 1) * nightPart)} – ${fmt(set + p * nightPart)}"
        return DayWindows(
            barBela = dayWindow(barPart[idx]),
            kalBela = dayWindow(kalPart[idx]),
            kalRatri = nightWindow(kalPart[idx]),
            amritaYoga = "${fmt(rise + dayPart)} – ${fmt(rise + 3 * dayPart)}",
            mahendraYoga = "${fmt(rise + 3 * dayPart)} – ${fmt(rise + 4 * dayPart)}"
        )
    }

    /** Approximate moonrise/moonset from the moon's age in the cycle. */
    fun moonTimes(date: LocalDate, districtName: String): Pair<String, String> {
        val sun = BangladeshSunTithiCalculator.calculateSunTimes(date, districtName)
        val rise = parse(sun.sunriseEn)
        val refEpochDay = LocalDate.of(2024, 1, 11).toEpochDay()
        val age = ((date.toEpochDay() - refEpochDay) % 29.530588853 + 29.530588853) % 29.530588853
        // Moonrise retards ~50 minutes per day of age from new moon.
        val moonrise = rise + (age * 50).toInt()
        val moonset = moonrise + 12 * 60 + 25
        return fmt(moonrise) to fmt(moonset)
    }

    private fun parse(s: String): Int {
        val parts = s.trim().split(" ")
        val hm = parts[0].split(":")
        var h = hm[0].toIntOrNull() ?: 6
        val m = hm.getOrNull(1)?.toIntOrNull() ?: 0
        if (parts.getOrNull(1)?.uppercase() == "PM" && h != 12) h += 12
        if (parts.getOrNull(1)?.uppercase() == "AM" && h == 12) h = 0
        return h * 60 + m
    }

    private fun fmt(minutes: Int): String {
        val h24 = ((minutes / 60) % 24 + 24) % 24
        val m = ((minutes % 60) + 60) % 60
        val period = when (h24) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..15 -> "দুপুর"
            in 16..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val digits = mapOf('0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
            '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯')
        return "$period " + "%d:%02d".format(h12, m).map { digits[it] ?: it }.joinToString("")
    }
}
