package com.example.baenhi.domain.calendar

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int, // 1..31
    val monthNameBn: String,
    val monthNameEn: String
) {
    fun toIsoString(): String = "%04d-%02d-%02d".format(java.util.Locale.ROOT, year, month, day)
}

data class BanglaDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int, // 1..31
    val monthNameBn: String,
    val monthNameEn: String,
    val seasonBn: String,
    val seasonEn: String
)

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int, // 1..30
    val monthNameBn: String,
    val monthNameEn: String
)

enum class HolidayType {
    NATIONAL,
    RELIGIOUS,
    OBSERVANCE
}

data class Holiday(
    val nameBn: String,
    val nameEn: String,
    val type: HolidayType,
    val isPublicHoliday: Boolean = true
)

data class UnifiedDate(
    val gregorian: GregorianDate,
    val bangla: BanglaDate,
    val hijri: HijriDate,
    val dayOfWeekBn: String,
    val dayOfWeekEn: String,
    val holidays: List<Holiday> = emptyList()
)
