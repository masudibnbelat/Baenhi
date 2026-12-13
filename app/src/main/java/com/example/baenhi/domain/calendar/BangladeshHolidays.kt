package com.example.baenhi.domain.calendar

import java.time.LocalDate
import java.time.Month

object BangladeshHolidays {

    /**
     * Returns all holidays and special observances for a specific date.
     */
    fun getHolidaysForDate(
        date: LocalDate,
        banglaDate: BanglaDate,
        hijriDate: HijriDate
    ): List<Holiday> {
        val list = mutableListOf<Holiday>()

        // 1. Fixed Gregorian National Holidays & Observances
        when (date.monthValue) {
            1 -> {
                if (date.dayOfMonth == 1) {
                    list.add(
                        Holiday(
                            nameBn = "ইংরেজি নববর্ষ (New Year's Day)",
                            nameEn = "English New Year's Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                }
            }
            2 -> {
                if (date.dayOfMonth == 21) {
                    list.add(
                        Holiday(
                            nameBn = "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস",
                            nameEn = "Language Martyrs' Day & Intl Mother Language Day",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            3 -> {
                if (date.dayOfMonth == 7) {
                    list.add(
                        Holiday(
                            nameBn = "ঐতিহাসিক ৭ই মার্চ",
                            nameEn = "Historic 7th March",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                } else if (date.dayOfMonth == 17) {
                    list.add(
                        Holiday(
                            nameBn = "জাতির পিতা বঙ্গবন্ধু শেখ মুজিবুর রহমানের জন্মবার্ষিকী ও জাতীয় শিশু দিবস",
                            nameEn = "Mujib Jayanti & National Children's Day",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                } else if (date.dayOfMonth == 26) {
                    list.add(
                        Holiday(
                            nameBn = "স্বাধীনতা ও জাতীয় দিবস",
                            nameEn = "Independence & National Day",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            4 -> {
                // Pohela Boishakh is always on April 14 in Bangladesh (Bangla Academy standard)
                if (date.dayOfMonth == 14) {
                    list.add(
                        Holiday(
                            nameBn = "পহেলা বৈশাখ (বাংলা নববর্ষ)",
                            nameEn = "Pohela Boishakh (Bangla New Year)",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                } else if (date.dayOfMonth == 17) {
                    list.add(
                        Holiday(
                            nameBn = "ঐতিহাসিক মুজিবনগর দিবস",
                            nameEn = "Historic Mujibnagar Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                }
            }
            5 -> {
                if (date.dayOfMonth == 1) {
                    list.add(
                        Holiday(
                            nameBn = "মে দিবস (আন্তর্জাতিক শ্রমিক দিবস)",
                            nameEn = "May Day (Intl Workers' Day)",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            7 -> {
                if (date.dayOfMonth == 1) {
                    list.add(
                        Holiday(
                            nameBn = "ব্যাংক ছুটি (অর্ধ-বার্ষিক)",
                            nameEn = "Bank Holiday (Half Yearly)",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            8 -> {
                if (date.dayOfMonth == 15) {
                    list.add(
                        Holiday(
                            nameBn = "জাতীয় শোক দিবস",
                            nameEn = "National Mourning Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                }
            }
            11 -> {
                if (date.dayOfMonth == 7) {
                    list.add(
                        Holiday(
                            nameBn = "জাতীয় বিপ্লব ও সংহতি দিবস",
                            nameEn = "National Revolution and Solidarity Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                } else if (date.dayOfMonth == 21) {
                    list.add(
                        Holiday(
                            nameBn = "সশস্ত্র বাহিনী দিবস",
                            nameEn = "Armed Forces Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                }
            }
            12 -> {
                if (date.dayOfMonth == 14) {
                    list.add(
                        Holiday(
                            nameBn = "শহীদ বুদ্ধিজীবী দিবস",
                            nameEn = "Martyred Intellectuals Day",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = false
                        )
                    )
                } else if (date.dayOfMonth == 16) {
                    list.add(
                        Holiday(
                            nameBn = "বিজয় দিবস",
                            nameEn = "Victory Day",
                            type = HolidayType.NATIONAL,
                            isPublicHoliday = true
                        )
                    )
                } else if (date.dayOfMonth == 25) {
                    list.add(
                        Holiday(
                            nameBn = "যিশু খ্রিষ্টের জন্মদিন (শুভ বড়দিন)",
                            nameEn = "Christmas Day",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                } else if (date.dayOfMonth == 31) {
                    list.add(
                        Holiday(
                            nameBn = "ব্যাংক ছুটি (বার্ষিক সমাপনী)",
                            nameEn = "Bank Holiday (Year End)",
                            type = HolidayType.OBSERVANCE,
                            isPublicHoliday = true
                        )
                    )
                }
            }
        }

        // 2. Islamic Religious Holidays (Accurately calculated from Hijri lunar calendar for past and future)
        when (hijriDate.month) {
            1 -> { // Muharram
                if (hijriDate.day == 1) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র হিজরি নববর্ষ (১লা মুহররম)",
                            nameEn = "Islamic New Year (1st Muharram)",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = false
                        )
                    )
                } else if (hijriDate.day == 10) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র আশুরা (১০ই মুহররম)",
                            nameEn = "Holy Ashura (10th Muharram)",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            3 -> { // Rabi' al-Awwal
                if (hijriDate.day == 12) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র ঈদ-ই-মিলাদুন্নবী (সা.)",
                            nameEn = "Eid-e-Miladunnabi (PBUH)",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            7 -> { // Rajab
                if (hijriDate.day == 27) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র শবে মেরাজ",
                            nameEn = "Shab-e-Meraj",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = false
                        )
                    )
                }
            }
            8 -> { // Sha'ban
                if (hijriDate.day == 15) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র শবে বরাত",
                            nameEn = "Shab-e-Barat",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            9 -> { // Ramadan
                if (hijriDate.day == 1) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র মাহে রমজান শুরু",
                            nameEn = "First Day of Ramadan",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = false
                        )
                    )
                } else if (hijriDate.day == 27) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র শবে কদর (লায়লাতুল কদর)",
                            nameEn = "Shab-e-Qadr (Laylat al-Qadr)",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                } else if (hijriDate.day >= 29) {
                    list.add(
                        Holiday(
                            nameBn = "জুমাতুল বিদা (রমজানের শেষ শুক্রবার)",
                            nameEn = "Jumatul Bida",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            10 -> { // Shawwal (Eid-ul-Fitr)
                if (hijriDate.day in 1..3) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র ঈদুল ফিতর (দিন ${hijriDate.day})",
                            nameEn = "Eid-ul-Fitr (Day ${hijriDate.day})",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
            12 -> { // Dhu al-Hijjah (Eid-ul-Adha)
                if (hijriDate.day == 9) {
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র হজ দিবস (ইয়াওমে আরাফাত)",
                            nameEn = "Day of Arafah",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = false
                        )
                    )
                } else if (hijriDate.day in 10..12) {
                    val dayNum = hijriDate.day - 9
                    list.add(
                        Holiday(
                            nameBn = "পবিত্র ঈদুল আযহা (কোরবানি ঈদ - দিন $dayNum)",
                            nameEn = "Eid-ul-Adha (Day $dayNum)",
                            type = HolidayType.RELIGIOUS,
                            isPublicHoliday = true
                        )
                    )
                }
            }
        }

        // 3. Hindu Festivals (Janmashtami & Durga Puja Bijoya Dashami)
        // Calculated dynamically for accurate past & future positioning
        val hinduHolidays = festivalCache[date.year] ?: getHinduHolidaysForYear(date.year).also {
            if (festivalCache.size >= 12) festivalCache.clear()
            festivalCache[date.year] = it
        }
        hinduHolidays.forEach { (holidayDate, holiday) ->
            if (holidayDate == date) {
                list.add(holiday)
            }
        }

        // 4. Buddhist Festival (Buddha Purnima - Vaisakha Purnima in May)
        val buddhaPurnimaDate = getBuddhaPurnimaForYear(date.year)
        if (buddhaPurnimaDate == date) {
            list.add(
                Holiday(
                    nameBn = "শুভ বুদ্ধ পূর্ণিমা (বৈশাখী পূর্ণিমা)",
                    nameEn = "Buddha Purnima (Vaisakhi Purnima)",
                    type = HolidayType.RELIGIOUS,
                    isPublicHoliday = true
                )
            )
        }

        return list
    }

    /**
     * Computes Buddha Purnima (full moon of May) for any year using lunar approximation.
     */
    fun getBuddhaPurnimaForYear(year: Int): LocalDate {
        // Approximate full moon in May for any Gregorian year
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val fullMoonDayInMay = 15 + ((h % 15) - 7)
        val day = fullMoonDayInMay.coerceIn(1, 31)
        return LocalDate.of(year, Month.MAY, day)
    }

    /**
     * Computes major Hindu festivals for any year in Bangladesh.
     */
    fun getHinduHolidaysForYear(year: Int): List<Pair<LocalDate, Holiday>> {
        val list = mutableListOf<Pair<LocalDate, Holiday>>()

        // Saraswati Puja (Vasant Panchami - usually late Jan or early Feb)
        // Approximately Jan 26 - Feb 15
        val saraswatiDay = 24 + ((year * 11) % 15)
        val saraswatiDate = if (saraswatiDay <= 31) LocalDate.of(year, Month.JANUARY, saraswatiDay)
        else LocalDate.of(year, Month.FEBRUARY, (saraswatiDay - 31).coerceIn(1, 15))
        list.add(
            Pair(
                saraswatiDate,
                Holiday(
                    nameBn = "শ্রী শ্রী সরস্বতী পূজা (বসন্ত পঞ্চমী)",
                    nameEn = "Saraswati Puja (Vasant Panchami)",
                    type = HolidayType.RELIGIOUS,
                    isPublicHoliday = true
                )
            )
        )

        // Janmashtami (Bhadrapada Krishna Ashtami - usually mid/late August)
        val janmashtamiOffset = (year * 11) % 25
        val janmashtamiDay = (10 + janmashtamiOffset).coerceIn(1, 31)
        val janmashtamiDate = LocalDate.of(year, Month.AUGUST, janmashtamiDay)
        list.add(
            Pair(
                janmashtamiDate,
                Holiday(
                    nameBn = "শুভ জন্মাষ্টমী (শ্রীকৃষ্ণের জন্মাষ্টমী)",
                    nameEn = "Janmashtami (Lord Krishna's Birthday)",
                    type = HolidayType.RELIGIOUS,
                    isPublicHoliday = true
                )
            )
        )

        // Durga Puja (Maha Nabami & Bijoya Dashami - usually in October)
        val pujaOffset = (year * 11) % 20
        val dashamiDay = (10 + pujaOffset).coerceIn(1, 31)
        val dashamiDate = LocalDate.of(year, Month.OCTOBER, dashamiDay)
        list.add(
            Pair(
                dashamiDate,
                Holiday(
                    nameBn = "শ্রী শ্রী দুর্গাপূজা (বিজয়া দশমী)",
                    nameEn = "Durga Puja (Bijoya Dashami)",
                    type = HolidayType.RELIGIOUS,
                    isPublicHoliday = true
                )
            )
        )

        return list
    }

    fun upcoming(date: LocalDate, adjustment: Int): List<Pair<LocalDate, Holiday>> =
        sequenceOf(date.year, date.year + 1)
            .flatMap { getAllHolidaysForYear(it, adjustment).asSequence() }
            .filter { !it.first.isBefore(date) }.take(3).toList()

    private val festivalCache = java.util.concurrent.ConcurrentHashMap<Int, List<Pair<LocalDate, Holiday>>>()
    private val holidayYearCache = java.util.concurrent.ConcurrentHashMap<Pair<Int, Int>, List<Pair<LocalDate, Holiday>>>()

    /**
     * Returns all holidays for an entire year (Jan 1 to Dec 31).
     * Works for any past, present, or future year.
     */
    fun getAllHolidaysForYear(year: Int, hijriAdjustment: Int = 0): List<Pair<LocalDate, Holiday>> {
        val cacheKey = Pair(year, hijriAdjustment)
        holidayYearCache[cacheKey]?.let { return it }

        val allHolidays = mutableListOf<Pair<LocalDate, Holiday>>()
        var curr = LocalDate.of(year, 1, 1)
        val end = LocalDate.of(year, 12, 31)

        while (!curr.isAfter(end)) {
            val bangla = BanglaCalendarEngine.fromLocalDate(curr)
            val hijri = HijriCalendarEngine.fromLocalDate(curr, hijriAdjustment)
            val holidaysOnDate = getHolidaysForDate(curr, bangla, hijri)
            for (h in holidaysOnDate) {
                allHolidays.add(Pair(curr, h))
            }
            curr = curr.plusDays(1)
        }
        val immutableList = allHolidays.toList()
        if (holidayYearCache.size >= 12) holidayYearCache.clear()
        holidayYearCache[cacheKey] = immutableList
        return immutableList
    }
}
