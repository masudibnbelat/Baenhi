package com.example.baenhi.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate

enum class UpcomingKind { HOLIDAY, PUJA, NAFAL_ROJA, ECLIPSE, ISLAMIC }

data class UpcomingEvent(
    val date: LocalDate,
    val titleBn: String,
    val titleEn: String,
    val kind: UpcomingKind,
    val detailBn: String = "",
    val detailEn: String = ""
)

/**
 * Everything coming up that the notification centre shows: holidays,
 * puja/parbon, nafal roja days, Islamic days and eclipses.
 *
 * Dates are computed from the Bangla/Hijri engines already in the app
 * (the same Bishuddha Siddhanta style calculation printed panjikas use),
 * so they roll forward every year without an online source. Eclipses are
 * the published 2026-2027 list; Bangladesh visibility is marked.
 */
object UpcomingEvents {

    private data class Eclipse(
        val date: LocalDate,
        val titleBn: String,
        val titleEn: String,
        val visibleBn: String,
        val visibleEn: String
    )

    private val ECLIPSES = listOf(
        Eclipse(LocalDate.of(2026, 3, 3), "পূর্ণগ্রাস চন্দ্রগ্রহণ", "Total lunar eclipse",
            "বাংলাদেশ থেকে দেখা যাবে", "Visible from Bangladesh"),
        Eclipse(LocalDate.of(2026, 8, 12), "পূর্ণগ্রাস সূর্যগ্রহণ", "Total solar eclipse",
            "বাংলাদেশ থেকে দেখা যাবে না", "Not visible from Bangladesh"),
        Eclipse(LocalDate.of(2026, 8, 28), "আংশিক চন্দ্রগ্রহণ", "Partial lunar eclipse",
            "বাংলাদেশ থেকে দেখা যাবে না", "Not visible from Bangladesh"),
        Eclipse(LocalDate.of(2027, 2, 6), "বলয়গ্রাস সূর্যগ্রহণ", "Annular solar eclipse",
            "বাংলাদেশ থেকে আংশিক দেখা যেতে পারে", "May be partly visible from Bangladesh"),
        Eclipse(LocalDate.of(2027, 2, 20), "উপচ্ছায়া চন্দ্রগ্রহণ", "Penumbral lunar eclipse",
            "বাংলাদেশ থেকে দেখা যেতে পারে", "May be visible from Bangladesh"),
        Eclipse(LocalDate.of(2027, 7, 18), "উপচ্ছায়া চন্দ্রগ্রহণ", "Penumbral lunar eclipse",
            "বাংলাদেশ থেকে দেখা যাবে না", "Not visible from Bangladesh"),
        Eclipse(LocalDate.of(2027, 8, 2), "পূর্ণগ্রাস সূর্যগ্রহণ", "Total solar eclipse",
            "বাংলাদেশ থেকে দেখা যাবে না", "Not visible from Bangladesh")
    )

    private val PUJA_MARKERS = listOf(
        "পূজা", "জন্মাষ্টমী", "দুর্গা", "সরস্বতী", "লক্ষ্মী", "কালী", "শিবরাত্রি",
        "রথযাত্রা", "দোল", "হোলি", "বুদ্ধ পূর্ণিমা", "মধু পূর্ণিমা", "প্রবারণা"
    )

    fun build(today: LocalDate, hijriAdjustment: Int = 0, daysAhead: Int = 180): List<UpcomingEvent> {
        val events = mutableListOf<UpcomingEvent>()
        val limit = today.plusDays(daysAhead.toLong())

        // Holidays + puja/parbon from the holiday engine (this year + next).
        for (year in today.year..today.year + 1) {
            for ((date, holiday) in BangladeshHolidays.getAllHolidaysForYear(year, hijriAdjustment)) {
                if (date.isBefore(today) || date.isAfter(limit)) continue
                val isPuja = PUJA_MARKERS.any { holiday.nameBn.contains(it) }
                events += UpcomingEvent(
                    date = date,
                    titleBn = holiday.nameBn,
                    titleEn = holiday.nameEn.ifBlank { holiday.nameBn },
                    kind = if (isPuja) UpcomingKind.PUJA else UpcomingKind.HOLIDAY,
                    detailBn = if (holiday.isPublicHoliday) "সরকারি ছুটি" else "দিবস / পার্বণ",
                    detailEn = if (holiday.isPublicHoliday) "Public holiday" else "Observance / festival"
                )
            }
        }

        // Nafal roja: Monday & Thursday of the coming week.
        var d = today
        var addedWeekdayRoja = 0
        while (addedWeekdayRoja < 2) {
            if (d.dayOfWeek == DayOfWeek.MONDAY || d.dayOfWeek == DayOfWeek.THURSDAY) {
                val dayBn = if (d.dayOfWeek == DayOfWeek.MONDAY) "সোমবার" else "বৃহস্পতিবার"
                val dayEn = if (d.dayOfWeek == DayOfWeek.MONDAY) "Monday" else "Thursday"
                events += UpcomingEvent(
                    d, "নফল রোজা ($dayBn)", "Nafal fast ($dayEn)", UpcomingKind.NAFAL_ROJA,
                    "সোম ও বৃহস্পতিবারের সুন্নত রোজা", "Sunnah fast of Monday & Thursday"
                )
                addedWeekdayRoja++
            }
            d = d.plusDays(1)
        }

        // Hijri-based days: Ayyamul Beed, Ashura, Arafah, Shab-e-Barat,
        // Laylatul Qadr (27 Ramadan, approximate), Ramadan start.
        val hijriToday = HijriCalendarEngine.fromLocalDate(today, hijriAdjustment)
        fun hijriEvent(month: Int, day: Int, bn: String, en: String, kind: UpcomingKind, dBn: String, dEn: String) {
            var date = HijriCalendarEngine.toLocalDate(hijriToday.year, month, day, hijriAdjustment)
            if (date.isBefore(today)) {
                date = HijriCalendarEngine.toLocalDate(hijriToday.year + 1, month, day, hijriAdjustment)
            }
            if (!date.isAfter(limit)) events += UpcomingEvent(date, bn, en, kind, dBn, dEn)
        }
        hijriEvent(1, 10, "আশুরার রোজা (১০ মহররম)", "Ashura fast (10 Muharram)", UpcomingKind.NAFAL_ROJA,
            "আগের বা পরের দিনসহ রোজা রাখা সুন্নত", "Fast with the day before or after")
        hijriEvent(8, 15, "শবে বরাত (১৫ শাবান)", "Shab-e-Barat (15 Shaban)", UpcomingKind.ISLAMIC,
            "চাঁদ দেখার উপর নির্ভরশীল, ১ দিন এদিক-ওদিক হতে পারে", "Moon-sighting dependent, may shift a day")
        hijriEvent(9, 1, "রমজান শুরু (সম্ভাব্য)", "Ramadan begins (expected)", UpcomingKind.ISLAMIC,
            "চাঁদ দেখার উপর নির্ভরশীল", "Moon-sighting dependent")
        hijriEvent(9, 27, "লাইলাতুল কদর (সম্ভাব্য ২৭ রমজান)", "Laylatul Qadr (expected 27 Ramadan)", UpcomingKind.ISLAMIC,
            "শেষ দশকের বেজোড় রাতে খুঁজুন", "Seek it in the odd nights of the last ten")
        hijriEvent(12, 9, "আরাফার রোজা (৯ জিলহজ)", "Arafah fast (9 Dhul Hijjah)", UpcomingKind.NAFAL_ROJA,
            "হজে না থাকলে রোজা রাখা মুস্তাহাব", "Recommended fast for non-pilgrims")
        // Ayyamul Beed: 13-15 of the current/next Hijri month.
        run {
            var start = HijriCalendarEngine.toLocalDate(hijriToday.year, hijriToday.month, 13, hijriAdjustment)
            if (start.plusDays(2).isBefore(today)) {
                val nextMonth = if (hijriToday.month == 12) 1 else hijriToday.month + 1
                val nextYear = if (hijriToday.month == 12) hijriToday.year + 1 else hijriToday.year
                start = HijriCalendarEngine.toLocalDate(nextYear, nextMonth, 13, hijriAdjustment)
            }
            if (!start.isAfter(limit)) {
                events += UpcomingEvent(
                    start, "আইয়ামে বীজের রোজা (১৩–১৫ হিজরি)", "Ayyamul Beed fasts (13-15 Hijri)",
                    UpcomingKind.NAFAL_ROJA,
                    "প্রতি হিজরি মাসের ১৩, ১৪ ও ১৫ তারিখ", "13th, 14th and 15th of every Hijri month"
                )
            }
        }

        // Eclipses.
        for (e in ECLIPSES) {
            if (!e.date.isBefore(today) && !e.date.isAfter(limit)) {
                events += UpcomingEvent(e.date, e.titleBn, e.titleEn, UpcomingKind.ECLIPSE, e.visibleBn, e.visibleEn)
            }
        }

        return events
            .distinctBy { it.date to it.titleBn }
            .sortedWith(compareBy({ it.date }, { it.kind.ordinal }))
    }
}
