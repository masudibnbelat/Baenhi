package com.example.baenhi.domain.prayer

import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.calendar.UnifiedDate
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Helper for Muslim Fasting (রোজার দিন, সময়সূচী, নিয়ম ও ফজিলত)
 * - কবে রোজা রাখতে হবে
 * - কেন রাখতে হবে (হাদিস ও কুরআনভিত্তিক কারণ)
 * - কোন দিন রোজা রাখা হারাম/নিষিদ্ধ
 * - আজকের দিনটি কি রোজা রাখার দিন?
 * - সেহরি ও ইফতারের নিয়ত ও দোয়া
 */
object MuslimFastingHelper {

    enum class FastingCategory {
        FARD,       // ফরজ (রমজান)
        SUNNAH,     // সুন্নাত (সোম-বৃহস্পতি, আশুরা, আরাফাহ, আইয়ামে বীজ)
        MUSTAHAB,   // মুস্তাহাব (শাওয়ালের ৬ রোজা, জিলহজের প্রথম ৯ দিন)
        FORBIDDEN,  // হারাম/নিষিদ্ধ (২ ঈদ ও তাশরিকের ৩ দিন)
        MAKRUH,     // মাকরূহ (শুধুমাত্র শুক্রবার বা শনিবার এককভাবে)
        GENERAL     // সাধারণ দিন (নফল জায়েয)
    }

    data class TodayFastingStatus(
        val isFastingRecommended: Boolean,
        val isFastingForbidden: Boolean,
        val category: FastingCategory,
        val titleBn: String,
        val subtitleBn: String,
        val descriptionBn: String,
        val reasonBn: String,
        val virtueBn: String
    )

    data class FastingRuleItem(
        val id: String,
        val titleBn: String,
        val timingBn: String,
        val category: FastingCategory,
        val whyBn: String,      // কেন রোজা রাখতে হবে
        val virtueBn: String,   // ফজিলত ও তাৎপর্য
        val hadithReference: String,
        val isForbidden: Boolean = false
    )

    /**
     * Calculates today's fasting status based on Hijri and Gregorian calendar.
     */
    fun getTodayStatus(date: LocalDate, unified: UnifiedDate): TodayFastingStatus {
        val hijriMonth = unified.hijri.month // 1: Muharram ... 9: Ramadan, 10: Shawwal, 12: Dhul Hijjah
        val hijriDay = unified.hijri.day
        val dayOfWeek = date.dayOfWeek

        // 1. FORBIDDEN DAYS (হারাম দিনসমূহ)
        // ১লা শাওয়াল (ঈদুল ফিতর)
        if (hijriMonth == 10 && hijriDay == 1) {
            return TodayFastingStatus(
                isFastingRecommended = false,
                isFastingForbidden = true,
                category = FastingCategory.FORBIDDEN,
                titleBn = "ঈদুল ফিতর (আজ রোজা রাখা সম্পূর্ণ হারাম)",
                subtitleBn = "১লা শাওয়াল আনন্দের দিন",
                descriptionBn = "আজকের দিনে রোজা রাখা শরীয়ত মোতাবেক সম্পূর্ণ নিষিদ্ধ ও হারাম। আজ মুমিনদের জন্য পানাহারের ও আনন্দের দিন।",
                reasonBn = "আল্লাহ তায়ালা মুসলমানদের জন্য বছরে দুটি দিনকে ভোজনের ও আনন্দের জন্য নির্ধারণ করেছেন।",
                virtueBn = "রাসূলুল্লাহ (সা.) ঈদুল ফিতর ও ঈদুল আজহার দিনে রোজা রাখতে কঠোরভাবে নিষেধ করেছেন। (সহিহ বুখারি: ১৯৯১)"
            )
        }
        // ১০ই জিলহজ (ঈদুল আজহা)
        if (hijriMonth == 12 && hijriDay == 10) {
            return TodayFastingStatus(
                isFastingRecommended = false,
                isFastingForbidden = true,
                category = FastingCategory.FORBIDDEN,
                titleBn = "ঈদুল আজহা (আজ রোজা রাখা সম্পূর্ণ হারাম)",
                subtitleBn = "১০ই জিলহজ কুরবানির দিন",
                descriptionBn = "আজকের দিনে রোজা রাখা সম্পূর্ণ হারাম। কোরবানির পশু জবাই ও আহার করার দিন।",
                reasonBn = "কুরবানির দিন আল্লাহ তায়ালার সন্তুষ্টিতে পশু জবাই করে আহার গ্রহণের দিন।",
                virtueBn = "বুখারি ও মুসলিমের সহিহ হাদিসে দুই ঈদের দিনে রোজা রাখা স্পষ্টভাবে নিষিদ্ধ করা হয়েছে।"
            )
        }
        // ১১, ১২, ১৩ই জিলহজ (আইয়ামে তাশরিক)
        if (hijriMonth == 12 && (hijriDay in 11..13)) {
            return TodayFastingStatus(
                isFastingRecommended = false,
                isFastingForbidden = true,
                category = FastingCategory.FORBIDDEN,
                titleBn = "আইয়ামে তাশরিক (আজ রোজা রাখা নিষিদ্ধ)",
                subtitleBn = "${hijriDay.toString().toBnDigits()}ই জিলহজ",
                descriptionBn = "কুরবানির পরবর্তী তিন দিন (১১, ১২ ও ১৩ জিলহজ) রোজা রাখা নিষিদ্ধ।",
                reasonBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আইয়ামে তাশরিক হলো পানাহার ও আল্লাহর জিকিরের দিন।' (সহিহ মুসলিম: ১১৪১)",
                virtueBn = "এই দিনগুলোতে তকবিরে তাশরিক পাঠ করা ওয়াজিব এবং রোজা পরিহার করা আবশ্যক।"
            )
        }

        // 2. RAMADAN (পবিত্র রমজান মাস - ফরজ রোজা)
        if (hijriMonth == 9) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.FARD,
                titleBn = "পবিত্র রমজানের ফরজ রোজা",
                subtitleBn = "রমজান মোবারক • ${hijriDay.toString().toBnDigits()}ই রমজান",
                descriptionBn = "আজ পবিত্র রমজান মাসের ফরজ রোজা পালন আবশ্যক। সেহরি ও ইফতার সহকারে রোজা পূর্ণ করুন।",
                reasonBn = "আল্লাহ তায়ালা ইরশাদ করেছেন: 'তোমাদের মধ্যে যে এ মাসটি পাবে, সে যেন এতে রোজা রাখে।' (সূরা বাকারা: ১৮৫)",
                virtueBn = "যে ব্যক্তি ঈমান ও সওয়াবের আশায় রমজানের রোজা রাখবে, তার অতীতের সমস্ত গুনাহ ক্ষমা করে দেওয়া হবে। (সহিহ বুখারি: ৩৮)"
            )
        }

        // 3. DAY OF ARAFAH (আরাফাত দিবসের রোজা - ৯ই জিলহজ)
        if (hijriMonth == 12 && hijriDay == 9) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.SUNNAH,
                titleBn = "মহিমান্বিত আরাফাত দিবসের রোজা",
                subtitleBn = "৯ই জিলহজ • অতি ফযীলতপূর্ণ সুন্নত",
                descriptionBn = "আজ হজের মূল দিন আরাফাত দিবস। হজ্বযাত্রী ব্যতীত সাধারণ সকল মুসলমানের জন্য আজকের রোজা অত্যন্ত বরকতময়।",
                reasonBn = "আল্লাহর প্রিয় দিনগুলোর অন্যতম সর্বশ্রেষ্ঠ দিন এটি।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আরাফার দিনের রোজার ব্যাপারে আমি আল্লাহর কাছে আশা রাখি যে, তিনি বিগত এক বছর ও আগামী এক বছরের গুনাহ ক্ষমা করে দেবেন।' (সহিহ মুসলিম: ১১৬২)"
            )
        }

        // 4. ASHURA (আশুরার রোজা - ৯ ও ১০ অথবা ১০ ও ১১ই মহররম)
        if (hijriMonth == 1 && (hijriDay == 9 || hijriDay == 10 || hijriDay == 11)) {
            val dayDesc = when (hijriDay) {
                9 -> "আশুরার পূর্বের রোজা (তাসূআ)"
                10 -> "পবিত্র আশুরার মূল রোজা"
                else -> "আশুরার পরবর্তী রোজা"
            }
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.SUNNAH,
                titleBn = "পবিত্র আশুরার রোজা ($dayDesc)",
                subtitleBn = "${hijriDay.toString().toBnDigits()}ই মহররম",
                descriptionBn = "আশুরার মূল রোজা ১০ই মহররম। ইহুদিদের বিপরীত করার জন্য ৯ ও ১০ অথবা ১০ ও ১১ই মহররম মিলিয়ে রোজা রাখা উত্তম সুন্নত।",
                reasonBn = "হযরত মূসা (আ.) ও বনি ইসরাইলকে ফেরাউনের কবল থেকে আল্লাহ নাজাত দিয়েছিলেন, তার কৃতজ্ঞতাস্বরূপ মূসা (আ.) রোজা রেখেছিলেন।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আশুরার দিনের রোজার ব্যাপারে আমি আশা রাখি আল্লাহ বিগত এক বছরের গুনাহ ক্ষমা করে দেবেন।' (সহিহ মুসলিম: ১১৬২)"
            )
        }

        // 4b. 15 SHA'BAN — must precede Ayyam al-Beed, whose 13..15 range
        // otherwise captures it and this status can never be shown.
        if (hijriMonth == 8 && hijriDay == 15) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.MUSTAHAB,
                titleBn = "১৫ই শাবানের নফল রোজা (শবে বরাত)",
                subtitleBn = "শাবান মাস • বরকতের রাত পরবর্তী দিন",
                descriptionBn = "শাবান মাসের ১৫ তারিখে নফল রোজা রাখা পূর্বসূরি আলেমদের নিকট অত্যন্ত প্রশংসনীয় আমল।",
                reasonBn = "রাসূল (সা.) শাবান মাসে অন্যান্য মাসের চেয়ে অধিক পরিমাণে রোজা রাখতেন।",
                virtueBn = "হযরত আয়েশা (রা.) বলেন: 'আমি রাসূলুল্লাহ (সা.)-কে রমজান ছাড়া শাবান মাসের মতো এত বেশি রোজা রাখতে আর কখনো দেখিনি।' (সহিহ বুখারি: ১৯৬৯)"
            )
        }

        // 5. AYYAM AL-BEED (আইয়ামে বীজ - প্রতি চন্দ্রমাসের ১৩, ১৪ ও ১৫ তারিখ)
        if (hijriDay in 13..15) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.SUNNAH,
                titleBn = "আইয়ামে বীজের সুন্নত রোজা",
                subtitleBn = "চন্দ্রমাসের ${hijriDay.toString().toBnDigits()}ই তারিখ (পূর্ণিমার রাতসমূহ)",
                descriptionBn = "আজ আইয়ামে বীজের রোজা। প্রতি হিজরি মাসের ১৩, ১৪ ও ১৫ তারিখ রোজা রাখা প্রিয় নবীজির অবিচল সুন্নত।",
                reasonBn = "প্রতি মাসে ৩টি রোজা রাখলে তা সারা বছর রোজা রাখার সমতুল্য সওয়াব বয়ে আনে।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'প্রতি মাসে ৩ দিন রোজা রাখা সারা বছর রোজা রাখার সমান।' (সহিহ বুখারি: ১৯৭৫)"
            )
        }

        // 6. MONDAY & THURSDAY (সোম ও বৃহস্পতিবারের সুন্নত রোজা)
        if (dayOfWeek == DayOfWeek.MONDAY) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.SUNNAH,
                titleBn = "সোমবারের বরকতময় সুন্নত রোজা",
                subtitleBn = "সাপ্তাহিক প্রিয় আমল",
                descriptionBn = "আজ সোমবার। প্রতি সোমবার ও বৃহস্পতিবার রোজা রাখা অত্যন্ত বরকতময় সুন্নত।",
                reasonBn = "রাসূলুল্লাহ (সা.)-কে সোমবারের রোজা সম্পর্কে জিজ্ঞেস করা হলে তিনি বলেন: 'এই দিনে আমি জন্মগ্রহণ করেছি এবং এই দিনেই আমার ওপর ওহি নাজিল হয়েছে।' (সহিহ মুসলিম: ১১৬২)",
                virtueBn = "সোমবার ও বৃহস্পতিবার বান্দার আমল আল্লাহর দরবারে পেশ করা হয়। রাসূল (সা.) বলেছেন: 'আমি পছন্দ করি যে রোজা অবস্থায় আমার আমল পেশ করা হোক।' (তিরমিজি: ৭৪৭)"
            )
        }

        if (dayOfWeek == DayOfWeek.THURSDAY) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.SUNNAH,
                titleBn = "বৃহস্পতিবারের বরকতময় সুন্নত রোজা",
                subtitleBn = "সাপ্তাহিক প্রিয় আমল",
                descriptionBn = "আজ বৃহস্পতিবার। প্রতি সপ্তাহে এই দিনে আল্লাহর দরবারে আমলনামা পেশ করা হয় বিধায় রোজা রাখা সুন্নত।",
                reasonBn = "বান্দার আমলসমূহ প্রতি সোম ও বৃহস্পতিবার আল্লাহর সামনে পেশ করা হয়।",
                virtueBn = "রাসূলুল্লাহ (সা.) বৃহস্পতিবার নিয়মিত রোজা রাখার অনুসন্ধান করতেন। (জামে তিরমিজি: ৭৪৫)"
            )
        }

        // 7. SHABAN FASTING (শাবান মাসের বিশেষ রোজা, বিশেষ করে ১৫ই শাবান)
        if (hijriMonth == 8) {
            if (hijriDay == 15) {
                return TodayFastingStatus(
                    isFastingRecommended = true,
                    isFastingForbidden = false,
                    category = FastingCategory.MUSTAHAB,
                    titleBn = "১৫ই শাবানের নফল রোজা (শবে বরাত)",
                    subtitleBn = "শাবান মাস • বরকতের রাত পরবর্তী দিন",
                    descriptionBn = "শাবান মাসের ১৫ তারিখে নফল রোজা রাখা পূর্বসূরি আলেমদের নিকট অত্যন্ত প্রশংসনীয় আমল।",
                    reasonBn = "রাসূল (সা.) শাবান মাসে অন্যান্য মাসের চেয়ে অধিক পরিমাণে রোজা রাখতেন।",
                    virtueBn = "হযরত আয়েশা (রা.) বলেন: 'আমি রাসূলুল্লাহ (সা.)-কে রমজান ছাড়া শাবান মাসের মতো এত বেশি রোজা রাখতে আর কখনো দেখিনি।' (সহিহ বুখারি: ১৯৬৯)"
                )
            } else {
                return TodayFastingStatus(
                    isFastingRecommended = true,
                    isFastingForbidden = false,
                    category = FastingCategory.MUSTAHAB,
                    titleBn = "শাবান মাসের নফল রোজা",
                    subtitleBn = "${hijriDay.toString().toBnDigits()}ই শাবান",
                    descriptionBn = "রমজানের প্রস্তুতি হিসেবে শাবান মাসে বেশি বেশি নফল রোজা রাখা সুন্নাত।",
                    reasonBn = "রজব ও শাবান হলো রমজানের আগাম প্রস্তুতি ও ফসল ফলানোর মাস।",
                    virtueBn = "শাবান মাসে আমলনামা আল্লাহর দরবারে ওঠানো হয়, তাই এ মাসে রোজা রাখা পছন্দনীয়।"
                )
            }
        }

        // 8. DHUL HIJJAH FIRST 9 DAYS (জিলহজের প্রথম ৯ দিন)
        if (hijriMonth == 12 && hijriDay in 1..8) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.MUSTAHAB,
                titleBn = "জিলহজের প্রথম দশকের নফল রোজা",
                subtitleBn = "${hijriDay.toString().toBnDigits()}ই জিলহজ",
                descriptionBn = "জিলহজ মাসের প্রথম ৯ দিনের যেকোনো দিনে রোজা রাখা আল্লাহর নিকট বছরের সবচেয়ে প্রিয় নেক আমল।",
                reasonBn = "আল্লাহ তায়ালা পবিত্র কুরআনে 'দশ রাতের শপথ' করেছেন, যা জিলহজের প্রথম দশ রাত।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'জিলহজের প্রথম দশকের চেয়ে অন্য কোনো দিনের নেক আমল আল্লাহর কাছে এত বেশি প্রিয় নয়।' (সহিহ বুখারি: ৯৬৯)"
            )
        }

        // 9. SHAWWAL 6 FASTS (শাওয়ালের ৬ রোজা)
        if (hijriMonth == 10 && hijriDay in 2..29) {
            return TodayFastingStatus(
                isFastingRecommended = true,
                isFastingForbidden = false,
                category = FastingCategory.MUSTAHAB,
                titleBn = "শাওয়াল মাসের ৬ রোজা (মুস্তাহাব)",
                subtitleBn = "${hijriDay.toString().toBnDigits()}ই শাওয়াল",
                descriptionBn = "ঈদুল ফিতরের পর শাওয়াল মাসে যেকোনো ৬টি রোজা রাখা মুস্তাহাব। এগুলো একসাথে বা বিচ্ছিন্নভাবে রাখা যায়।",
                reasonBn = "রমজানের ফরজ রোজার অপূর্ণতা দূর করতে ও এক বছরের সওয়াব অর্জনে শাওয়ালের ৬ রোজা পালনীয়।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'যে ব্যক্তি রমজানের রোজা রাখল, অতঃপর শাওয়াল মাসে ছয়টি রোজা রাখল, সে যেন সারা বছরই রোজা রাখল।' (সহিহ মুসলিম: ১১৬৪)"
            )
        }

        // 9b. FRIDAY / SATURDAY ALONE (শুধু শুক্র/শনিবার একক রোজা মাকরুহ)
        // Reached only when no recommended day above matched.
        if (dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY) {
            val dayBn = if (dayOfWeek == DayOfWeek.FRIDAY) "শুক্রবার" else "শনিবার"
            return TodayFastingStatus(
                isFastingRecommended = false,
                isFastingForbidden = false,
                category = FastingCategory.MAKRUH,
                titleBn = "শুধু ${dayBn}ে একক নফল রোজা মাকরুহ",
                subtitleBn = "আগের বা পরের দিন মিলিয়ে রাখুন",
                descriptionBn = "কেবল ${dayBn}কে নির্দিষ্ট করে একক নফল রোজা রাখা মাকরুহ। আগের দিন বা পরের দিনসহ মিলিয়ে রাখলে কোনো অসুবিধা নেই। কাজা/মানতের রোজা হলে তা রাখা যাবে।",
                reasonBn = "রাসূলুল্লাহ (সা.) শুক্রবারকে রোজার জন্য নির্দিষ্ট করতে নিষেধ করেছেন।",
                virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'তোমাদের কেউ যেন শুক্রবার রোজা না রাখে, তবে তার আগে বা পরে আরেকটি রোজা রাখলে ভিন্ন কথা।' (সহিহ বুখারি: ১৯৮৫)"
            )
        }

        // 10. GENERAL DAY
        return TodayFastingStatus(
            isFastingRecommended = false,
            isFastingForbidden = false,
            category = FastingCategory.GENERAL,
            titleBn = "সাধারণ দিন (নফল রোজা রাখা জায়েয)",
            subtitleBn = "আজ কোনো নির্দিষ্ট ফরজ বা খাস সুন্নাত দিবস নেই",
            descriptionBn = "আজকের দিনে যেকোনো সাধারণ নফল রোজা বা কাজা রোজা রাখা জায়েয ও সওয়াবের কাজ।",
            reasonBn = "রোজা বান্দা ও জাহান্নামের মাঝে ঢালস্বরূপ। যেকোনো দিন নফল রোজা আল্লাহর নৈকট্য দান করে।",
            virtueBn = "রাসূল (সা.) বলেছেন: 'যে ব্যক্তি আল্লাহর সন্তুষ্টির জন্য একদিন রোজা রাখে, আল্লাহ তার মুখমণ্ডলকে জাহান্নাম থেকে সত্তর বছরের পথ দূরে সরিয়ে দেন।' (সহিহ মুসলিম: ১১৫৩)"
        )
    }

    /**
     * All fasting rules, guidelines, dates, and explanations.
     */
    val ALL_FASTING_RULES: List<FastingRuleItem> = listOf(
        FastingRuleItem(
            id = "fard_ramadan",
            titleBn = "রমজান মাসের রোজা (ফরজ)",
            timingBn = "হিজরি ৯ম মাস (সারা রমজান মাস)",
            category = FastingCategory.FARD,
            whyBn = "প্রাপ্তবয়স্ক ও সুস্থ সকল মুসলিম নর-নারীর ওপর রমজান মাসের রোজা রাখা ইসলামের পাঁচটি স্তম্ভের একটি ও সরাসরি আল্লাহর অকাট্য নির্দেশ। কুরআন এই মাসেই অবতীর্ণ হয়েছে।",
            virtueBn = "রাসূলুল্লাহ (সা.) বলেন: 'যে ব্যক্তি ঈমানের সাথে ও সওয়াবের আশায় রমজানের রোজা পালন করবে, তার অতীতের সব গুনাহ মাফ করে দেওয়া হবে।' (সহিহ বুখারি)",
            hadithReference = "সূরা বাকারা: ১৮৩-১৮৫, সহিহ বুখারি: ৩৮"
        ),
        FastingRuleItem(
            id = "sunnah_arafah",
            titleBn = "আরাফাত দিবসের রোজা (সুন্নত)",
            timingBn = "জিলহজ মাসের ৯ তারিখ (হজের দিন)",
            category = FastingCategory.SUNNAH,
            whyBn = "আরাফাতের দিন হলো বছরের শ্রেষ্ঠতম দিন। হাজি সাহেবগণ আরাফাতের ময়দানে থাকেন, আর বিশ্বের অন্যান্য সকল মুসলিমদের জন্য এদিন রোজা রাখা সুন্নাতে মুয়াক্কাদা।",
            virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আরাফার দিনের রোজার ব্যাপারে আমি আল্লাহর নিকট আশাবাদী যে, তিনি এর দ্বারা বিগত এক বছর এবং আগামী এক বছরের গুনাহ ক্ষমা করে দেবেন।' (সহিহ মুসলিম)",
            hadithReference = "সহিহ মুসলিম: ১১৬২"
        ),
        FastingRuleItem(
            id = "sunnah_ashura",
            titleBn = "পবিত্র আশুরার রোজা (সুন্নত)",
            timingBn = "মহররম মাসের ৯ ও ১০ অথবা ১০ ও ১১ তারিখ (২টি)",
            category = FastingCategory.SUNNAH,
            whyBn = "১০ই মহররম আল্লাহ তায়ালা হযরত মুসা (আ.) ও বনি ইসরাইলকে ফেরাউনের অত্যাচার থেকে রক্ষা করেছিলেন ও ফেরাউনকে ডুবিয়ে মেরেছিলেন। এর কৃতজ্ঞতাস্বরূপ মুসা (আ.) রোজা রেখেছিলেন এবং মহানবী (সা.) রোজা রাখার নির্দেশ দেন।",
            virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আশুরার দিনের রোজা বিগত এক বছরের গুনাহের কাফফারা স্বরূপ।' ইহুদিদের সাথে সাদৃশ্য এড়াতে ৯ ও ১০ অথবা ১০ ও ১১ মিলিয়ে ২ দিন রাখা উত্তম।",
            hadithReference = "সহিহ বুখারি: ২০০৪, সহিহ মুসলিম: ১১৩৪"
        ),
        FastingRuleItem(
            id = "sunnah_ayyam_beed",
            titleBn = "আইয়ামে বীজের ৩ রোজা (সুন্নত)",
            timingBn = "প্রতি চন্দ্রমাসের ১৩, ১৪ ও ১৫ তারিখ",
            category = FastingCategory.SUNNAH,
            whyBn = "চন্দ্রকলার আলো পূর্ণ থাকার ৩টি রাতকে 'আইয়ামে বীজ' (উজ্জ্বল দিনসমূহ) বলা হয়। রাসূলুল্লাহ (সা.) ঘরে কিংবা সফরে কখনো এই তিন দিনের রোজা বাদ দিতেন না।",
            virtueBn = "এক নেকিতে দশ গুণ সওয়াব। ৩ দিনের রোজা ৩০ দিনের সমান। ফলে প্রতি মাসে ৩ দিন রোজা রাখলে সারা বছর রোজা রাখার সমান সওয়াব লাভ হয়।",
            hadithReference = "সহিহ বুখারি: ১৯৭৫, সুনানে নাসাঈ: ২৩৪৫"
        ),
        FastingRuleItem(
            id = "sunnah_mon_thu",
            titleBn = "সোম ও বৃহস্পতিবারের রোজা (সুন্নত)",
            timingBn = "প্রতি সপ্তাহের সোমবার ও বৃহস্পতিবার",
            category = FastingCategory.SUNNAH,
            whyBn = "সোমবার রাসূলুল্লাহ (সা.)-এর জন্ম ও নবুওয়াত লাভের দিন। তাছাড়া এই দুই দিন মহান আল্লাহর দরবারে বান্দার আমলনামা সরাসরি পেশ করা হয়।",
            virtueBn = "নবীজী (সা.) বলেন: 'সোমবার ও বৃহস্পতিবার আল্লাহর কাছে আমলসমূহ পেশ করা হয়। সুতরাং আমি ভালোবাসি যে রোজা থাকা অবস্থায় আমার আমল পেশ করা হোক।' (তিরমিজি)",
            hadithReference = "জামে তিরমিজি: ৭৪৭, সুনানে আবু দাউদ: ২৪৩৬"
        ),
        FastingRuleItem(
            id = "mustahab_shawwal",
            titleBn = "শাওয়াল মাসের ৬ রোজা (মুস্তাহাব)",
            timingBn = "ঈদুল ফিতরের পর শাওয়াল মাসের যেকোনো ৬ দিন",
            category = FastingCategory.MUSTAHAB,
            whyBn = "রমজানের ফরজ ইবাদতের শুকরিয়া হিসেবে এবং সারা বছর সিয়ামের পুণ্য অর্জনের জন্য শাওয়ালের ৬ রোজা রাখতে বলা হয়েছে। একসাথে বা বিচ্ছিন্নভাবে উভয়ভাবেই রাখা যায়।",
            virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'যে ব্যক্তি রমজানের রোজা রাখল, অতঃপর শাওয়াল মাসে ছয়টি রোজা রাখল, সে যেন সারা বছর রোজা রাখল।' (সহিহ মুসলিম)",
            hadithReference = "সহিহ মুসলিম: ১১৬৪"
        ),
        FastingRuleItem(
            id = "mustahab_dhulhijjah",
            titleBn = "জিলহজের প্রথম ৯ দিনের রোজা (মুস্তাহাব)",
            timingBn = "জিলহজ মাসের ১ থেকে ৯ তারিখ পর্যন্ত",
            category = FastingCategory.MUSTAHAB,
            whyBn = "জিলহজের প্রথম ১০ দিন বছরের সর্বোত্তম দিন। এই দিনগুলোর ইবাদত আল্লাহর নিকট সবচেয়ে বেশি প্রিয়। ৯ তারিখের আরাফা সহ পুরো ৯ দিন রোজা রাখা অতি উত্তম।",
            virtueBn = "হযরত হাফসা (রা.) বলেন: 'নবীজী (সা.) চারটি আমল কখনো ছাড়তেন না: আশুরার রোজা, জিলহজের প্রথম ৯ দিনের রোজা, প্রতি মাসের ৩ দিনের রোজা এবং ফজরের পূর্বে দুই রাকাত সুন্নত।' (নাসাঈ)",
            hadithReference = "সুনানে নাসাঈ: ২৪১৫"
        ),
        FastingRuleItem(
            id = "mustahab_shaban",
            titleBn = "শাবান মাসের রোজা (মুস্তাহাব)",
            timingBn = "শাবান মাস (বিশেষত ১ থেকে ১৫ই শাবান)",
            category = FastingCategory.MUSTAHAB,
            whyBn = "রজব ও শাবান হলো রমজানের আগাম প্রস্তুতি। রাসূলুল্লাহ (সা.) রমজানের পর শাবান মাসেই সর্বাধিক রোজা রাখতেন। তবে রমজানের ১-২ দিন পূর্বে রোজা রাখতে নিষেধ করা হয়েছে যাতে রমজানের আলাদা স্বকীয়তা থাকে।",
            virtueBn = "আমলনামা আল্লাহর দরবারে উত্তোলনের এই বরকতময় মাসে রোজা পালন অত্যন্ত প্রশংসনীয়।",
            hadithReference = "সহিহ বুখারি: ১৯৬৯"
        ),
        FastingRuleItem(
            id = "forbidden_eids",
            titleBn = "ঈদুল ফিতর ও ঈদুল আজহা (রোজা রাখা হারাম)",
            timingBn = "১লা শাওয়াল এবং ১০ই জিলহজ",
            category = FastingCategory.FORBIDDEN,
            whyBn = "আল্লাহ তায়ালা মুসলমানদের জন্য এই দুটি দিনকে আনন্দের ও পানাহারের উৎসব হিসেবে নির্ধারণ করেছেন। এই দুই দিন রোজা রাখা সম্পূর্ণ হারাম ও কবিরা গুনাহ।",
            virtueBn = "হযরত আবু সাইদ খুদরি (রা.) বলেন: 'রাসূলুল্লাহ (সা.) ঈদুল ফিতর ও ঈদুল আজহার দিনে রোজা রাখতে নিষেধ করেছেন।' (সহিহ বুখারি: ১৯৯১)",
            hadithReference = "সহিহ বুখারি: ১৯৯১, সহিহ মুসলিম: ৮২৭",
            isForbidden = true
        ),
        FastingRuleItem(
            id = "forbidden_tashreeq",
            titleBn = "আইয়ামে তাশরিকের ৩ দিন (রোজা রাখা হারাম)",
            timingBn = "১১, ১২ ও ১৩ই জিলহজ (কুরবানির পরবর্তী ৩ দিন)",
            category = FastingCategory.FORBIDDEN,
            whyBn = "কুরবানির মাংস আহার, পরিবার-পরিজনের সাথে খাওয়া-দাওয়া ও তাকবিরে তাশরিক পাঠের মাধ্যমে আল্লাহর জিকির করার জন্য এই ৩ দিন নির্ধারিত। এদিন রোজা রাখা হারাম।",
            virtueBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'আইয়ামে তাশরিক হলো পানাহার ও আল্লাহর জিকিরের দিন।' (সহিহ মুসলিম)",
            hadithReference = "সহিহ মুসলিম: ১১৪১",
            isForbidden = true
        ),
        FastingRuleItem(
            id = "makruh_single_days",
            titleBn = "শুধুমাত্র শুক্রবার বা শনিবার একক রোজা (মাকরূহ)",
            timingBn = "শুক্রবার বা শনিবার একা একা নফল রোজা রাখা",
            category = FastingCategory.MAKRUH,
            whyBn = "শুক্রবার মুসলমানদের সাপ্তাহিক ঈদের দিন, আর শনিবার ইহুদিদের সম্মানীয় দিন। তাই শুক্রবার বা শনিবারকে খাস করে এককভাবে নফল রোজা রাখা মাকরূহে তানজিহি।",
            virtueBn = "রোজা রাখতে চাইলে আগের দিন বা পরের দিন অর্থাৎ বৃহস্পতি-শুক্র অথবা শুক্র-শনি মিলিয়ে রোজা রাখতে হবে। (সহিহ বুখারি: ১৯৮৫)",
            hadithReference = "সহিহ বুখারি: ১৯৮৫"
        )
    )

    // রোজার নিয়ত ও ইফতারের দোয়া
    val SEHRI_NIYAT_ARABIC = "نَوَيْتُ اَنْ اُصُوْمَ غَدًا مِّنْ شَهْرِ رَمَضَانَ الْمُبَارَكِ فَرْضًا لَكَ يَا اللهُ فَتَقَبَّلْ مِنِّيْ اِنَّكَ اَنْتَ السَّمِيْعُ الْعَلِيْمُ"
    val SEHRI_NIYAT_PRONUNCIATION = "নাওয়াইতু আন আছুমা গাদাম মিন শাহরি রমাদানাল মুবারাকি ফারদাল্লাকা ইয়া আল্লাহু ফাতাকাব্বাল মিন্নি, ইন্নাকা আনতাস সামিউল আলিম।"
    val SEHRI_NIYAT_BANGLA = "হে আল্লাহ! আমি আগামীকাল পবিত্র রমজান মাসের তোমার পক্ষ থেকে নির্ধারিত ফরজ রোজা রাখার নিয়ত করলাম। অতএব তুমি আমার পক্ষ থেকে তা কবুল করো; নিশ্চয়ই তুমি সর্বশ্রোতা ও সর্বজ্ঞ।"

    val IFTAR_DUA_ARABIC = "اَللَّهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ اَفْطَرْتُ"
    val IFTAR_DUA_PRONUNCIATION = "আল্লাহুম্মা লাকা ছুমতু ওয়া আলা রিযক্বিকা আফতারতু।"
    val IFTAR_DUA_BANGLA = "হে আল্লাহ! আমি তোমার সন্তুষ্টির জন্যই রোজা রেখেছিলাম এবং তোমার দেওয়া রিজিক দ্বারাই ইফতার করলাম।"

    val IFTAR_SUNNAH_DUA_ARABIC = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ"
    val IFTAR_SUNNAH_DUA_PRONUNCIATION = "যাহাবায জামাউ ওয়াবতাল্লাতিল উরূকু ওয়া ছাবাতাল আজরু ইনশাআল্লাহ।"
    val IFTAR_SUNNAH_DUA_BANGLA = "পিপাসা দূর হলো, শিরা-উপশিরা সিক্ত হলো এবং ইনশাআল্লাহ পুরস্কার নির্ধারিত হলো। (আবু দাউদ: ২৩৫৭)"
}
