package com.example.baenhi.utils

object NumberUtils {
    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val ENGLISH_DIGITS = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

    fun toBengaliDigits(input: String): String {
        val sb = java.lang.StringBuilder()
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(BENGALI_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())
    fun toBengaliDigits(number: Long): String = toBengaliDigits(number.toString())

    fun toEnglishDigits(input: String): String {
        val sb = java.lang.StringBuilder()
        for (ch in input) {
            val idx = BENGALI_DIGITS.indexOf(ch)
            if (idx != -1) {
                sb.append(ENGLISH_DIGITS[idx])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Number, useBengali: Boolean): String {
        val formatter = java.text.NumberFormat.getNumberInstance(java.util.Locale.US)
        val str = formatter.format(value)
        return if (useBengali) toBengaliDigits(str) else str
    }

    fun formatDouble(value: Double, precision: Int = 2, useBengali: Boolean = false): String {
        if (!value.isFinite()) return if (useBengali) toBengaliDigits(value.toString()) else value.toString()
        val safePrecision = precision.coerceIn(0, 10)
        // Pin the locale: the default-locale DecimalFormat prints a comma as the
        // decimal separator on some devices, breaking Bengali digit conversion.
        val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
        val df = java.text.DecimalFormat(
            "#,##0" + if (safePrecision > 0) "." + "#".repeat(safePrecision) else "",
            symbols
        )
        val formatted = df.format(value)
        return if (useBengali) toBengaliDigits(formatted) else formatted
    }
}
