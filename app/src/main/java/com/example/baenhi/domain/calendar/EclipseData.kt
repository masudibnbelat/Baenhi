package com.example.baenhi.domain.calendar

import java.time.LocalDate

/**
 * Real solar/lunar eclipses 2026–2027 (plus the next Bangladesh-visible
 * lunar eclipse in 2028). Times are Bangladesh time (UTC+6), Dhaka,
 * rounded to the minute from published eclipse tables; district times
 * differ by a few minutes. Visibility is for Bangladesh.
 */
object EclipseData {

    data class Eclipse(
        val date: LocalDate,
        /** "পূর্ণ চন্দ্রগ্রহণ", "বলয় সূর্যগ্রহণ" … */
        val titleBn: String,
        val titleEn: String,
        val isSolar: Boolean,
        /** বাংলাদেশ থেকে দেখা যাবে কিনা */
        val visibleFromBangladesh: Boolean,
        val visibilityBn: String,
        /** আরম্ভ / সর্বোচ্চ / শেষ — বাংলাদেশ সময়, আনুমানিক */
        val timingBn: String,
        val sutakBn: String
    )

    val ECLIPSES: List<Eclipse> = listOf(
        Eclipse(
            date = LocalDate.of(2026, 2, 17),
            titleBn = "বলয় সূর্যগ্রহণ", titleEn = "Annular Solar Eclipse",
            isSolar = true, visibleFromBangladesh = false,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে না (অ্যান্টার্কটিকা ও দক্ষিণ আমেরিকার দক্ষিণাংশে দৃশ্যমান)।",
            timingBn = "সর্বোচ্চ গ্রহণ: সন্ধ্যা প্রায় ৬:১১ (বাংলাদেশ সময়, তখন এখানে সূর্যাস্তের পর)।",
            sutakBn = "বাংলাদেশে দৃশ্যমান নয়, তাই এখানে সূতক কাল প্রযোজ্য নয়।"
        ),
        Eclipse(
            date = LocalDate.of(2026, 3, 3),
            titleBn = "পূর্ণ চন্দ্রগ্রহণ", titleEn = "Total Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = true,
            visibilityBn = "বাংলাদেশ থেকে আংশিকভাবে দেখা গেছে — চন্দ্রোদয়ের পর গ্রহণের শেষাংশ (পূর্ণগ্রাসের শেষ মুহূর্ত ও আংশিক পর্যায়) দৃশ্যমান ছিল।",
            timingBn = "উপচ্ছায়া আরম্ভ: দুপুর ২:৪৪, আংশিক আরম্ভ: বিকাল ৩:৫০, পূর্ণগ্রাস: বিকাল ৫:০৪ – সন্ধ্যা ৬:০২, সর্বোচ্চ: বিকাল ৫:৩৩, আংশিক শেষ: সন্ধ্যা ৭:১৭, উপচ্ছায়া শেষ: রাত ৮:২৩ (ঢাকা, বাংলাদেশ সময়)। চাঁদ উঠেছিল সন্ধ্যা প্রায় ৫:৫৯-এ, তাই দৃশ্যমান অংশ সন্ধ্যা ৬:০২ থেকে রাত ৮:২৩ পর্যন্ত।",
            sutakBn = "চন্দ্রগ্রহণের সূতক সাধারণত গ্রহণ আরম্ভের প্রায় ৯ ঘণ্টা আগে থেকে ধরা হয়; দৃশ্যমান অঞ্চলে প্রযোজ্য।"
        ),
        Eclipse(
            date = LocalDate.of(2026, 8, 12),
            titleBn = "পূর্ণ সূর্যগ্রহণ", titleEn = "Total Solar Eclipse",
            isSolar = true, visibleFromBangladesh = false,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে না (ইউরোপ ও উত্তর আটলান্টিকে দৃশ্যমান)।",
            timingBn = "সর্বোচ্চ গ্রহণ: রাত প্রায় ১১:৪৫ (বাংলাদেশ সময়)।",
            sutakBn = "বাংলাদেশে দৃশ্যমান নয়, তাই এখানে সূতক কাল প্রযোজ্য নয়।"
        ),
        Eclipse(
            date = LocalDate.of(2026, 8, 28),
            titleBn = "আংশিক চন্দ্রগ্রহণ", titleEn = "Partial Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = false,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে না (আমেরিকা মহাদেশে দৃশ্যমান; এখানে তখন দিনের বেলা)।",
            timingBn = "সর্বোচ্চ গ্রহণ: সকাল প্রায় ১০:১২ (বাংলাদেশ সময়)।",
            sutakBn = "বাংলাদেশে দৃশ্যমান নয়, তাই এখানে সূতক কাল প্রযোজ্য নয়।"
        ),
        Eclipse(
            date = LocalDate.of(2027, 2, 6),
            titleBn = "বলয় সূর্যগ্রহণ", titleEn = "Annular Solar Eclipse",
            isSolar = true, visibleFromBangladesh = false,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে না (দক্ষিণ আমেরিকা ও আফ্রিকায় দৃশ্যমান)।",
            timingBn = "সর্বোচ্চ গ্রহণ: রাত প্রায় ৯:৫৯ (বাংলাদেশ সময়)।",
            sutakBn = "বাংলাদেশে দৃশ্যমান নয়, তাই এখানে সূতক কাল প্রযোজ্য নয়।"
        ),
        Eclipse(
            date = LocalDate.of(2027, 2, 21),
            titleBn = "উপচ্ছায়া চন্দ্রগ্রহণ", titleEn = "Penumbral Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = true,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে, তবে উপচ্ছায়া গ্রহণে চাঁদের গায়ে হালকা ছায়া পড়ে মাত্র — খালি চোখে প্রায় বোঝা যায় না।",
            timingBn = "আরম্ভ: শেষরাত প্রায় ৩:১১, সর্বোচ্চ: ভোর প্রায় ৫:১২, শেষ: সকাল প্রায় ৭:১৩ (ঢাকা, বাংলাদেশ সময়; চন্দ্রাস্তের আগেই শেষাংশ)।",
            sutakBn = "উপচ্ছায়া গ্রহণে সাধারণত সূতক কাল ধরা হয় না।"
        ),
        Eclipse(
            date = LocalDate.of(2027, 7, 18),
            titleBn = "উপচ্ছায়া চন্দ্রগ্রহণ", titleEn = "Penumbral Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = true,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে, তবে খুবই হালকা উপচ্ছায়া — খালি চোখে প্রায় বোঝা যাবে না।",
            timingBn = "আরম্ভ: রাত প্রায় ৯:৫০, সর্বোচ্চ: রাত প্রায় ১০:০২, শেষ: রাত প্রায় ১০:১৫ (ঢাকা, বাংলাদেশ সময়)।",
            sutakBn = "উপচ্ছায়া গ্রহণে সাধারণত সূতক কাল ধরা হয় না।"
        ),
        Eclipse(
            date = LocalDate.of(2027, 8, 2),
            titleBn = "পূর্ণ সূর্যগ্রহণ (বাংলাদেশে আংশিক)", titleEn = "Total Solar Eclipse (partial in Bangladesh)",
            isSolar = true, visibleFromBangladesh = true,
            visibilityBn = "বাংলাদেশ থেকে আংশিক সূর্যগ্রহণ হিসেবে দেখা যাবে — ঢাকায় সূর্যের প্রায় ৩–৯% ঢাকা পড়বে বিকালে। খালি চোখে কখনোই সূর্যের দিকে তাকাবেন না; প্রত্যয়িত গ্রহণ-চশমা ব্যবহার করুন।",
            timingBn = "ঢাকায় আরম্ভ: বিকাল প্রায় ৪:৪৯, সর্বোচ্চ: বিকাল প্রায় ৫:১২, শেষ: বিকাল প্রায় ৫:৩৫ (বাংলাদেশ সময়; জেলাভেদে কয়েক মিনিট এদিক-ওদিক)।",
            sutakBn = "সূর্যগ্রহণের সূতক সাধারণত গ্রহণ আরম্ভের প্রায় ১২ ঘণ্টা আগে থেকে ধরা হয়; দৃশ্যমান অঞ্চলে প্রযোজ্য।"
        ),
        Eclipse(
            date = LocalDate.of(2027, 8, 17),
            titleBn = "উপচ্ছায়া চন্দ্রগ্রহণ", titleEn = "Penumbral Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = false,
            visibilityBn = "বাংলাদেশ থেকে দেখা যাবে না (প্রশান্ত মহাসাগর ও আমেরিকায় দৃশ্যমান; এখানে তখন দিনের বেলা)।",
            timingBn = "সর্বোচ্চ গ্রহণ: দুপুর প্রায় ১:১৩ (বাংলাদেশ সময়)।",
            sutakBn = "বাংলাদেশে দৃশ্যমান নয়, তাই এখানে সূতক কাল প্রযোজ্য নয়।"
        ),
        Eclipse(
            date = LocalDate.of(2028, 7, 7),
            titleBn = "আংশিক চন্দ্রগ্রহণ", titleEn = "Partial Lunar Eclipse",
            isSolar = false, visibleFromBangladesh = true,
            visibilityBn = "বাংলাদেশ থেকে পুরো গ্রহণ দেখা যাবে — চাঁদের প্রায় ৪০% ঢাকা পড়বে।",
            timingBn = "আংশিক আরম্ভ: রাত প্রায় ১১:০৮, সর্বোচ্চ: শেষরাত প্রায় ১২:১৯ (৮ জুলাই), শেষ: শেষরাত প্রায় ১:৩০ (ঢাকা, বাংলাদেশ সময়, আনুমানিক)।",
            sutakBn = "চন্দ্রগ্রহণের সূতক সাধারণত গ্রহণ আরম্ভের প্রায় ৯ ঘণ্টা আগে থেকে ধরা হয়; দৃশ্যমান অঞ্চলে প্রযোজ্য।"
        )
    )

    fun nextEclipse(from: LocalDate): Eclipse? =
        ECLIPSES.firstOrNull { !it.date.isBefore(from) }
}
