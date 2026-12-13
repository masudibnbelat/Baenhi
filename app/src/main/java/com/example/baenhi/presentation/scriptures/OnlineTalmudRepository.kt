package com.example.baenhi.presentation.scriptures

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class TalmudTractate(
    val id: String,
    val orderBn: String,              // সেদার (Order)
    val nameBn: String,
    val nameHebrew: String,
    val nameEn: String,
    val summaryBn: String,
    val passagesCount: Int
)

data class TalmudPassage(
    val number: Int,
    val reference: String,
    val textAramaicHebrew: String,
    val textBangla: String,
    val textEnglish: String
)

object OnlineTalmudRepository {

    val tractates = listOf(
        TalmudTractate(
            id = "talmud_1",
            orderBn = "সেদার নেজিকিন (প্রজ্ঞা ও নীতি)",
            nameBn = "পিরকেই আভোট (পূর্বপুরুষদের নীতিশাস্ত্র)",
            nameHebrew = "פִּרְקֵי אָבוֹת",
            nameEn = "Pirkei Avot (Ethics of the Fathers)",
            summaryBn = "জ্ঞানীদের গভীর প্রজ্ঞা, বিনম্রতা, অধ্যবসায় এবং পৃথিবীর তিনটি স্তম্ভ: সত্য, ন্যায়বিচার ও শান্তি।",
            passagesCount = 6
        ),
        TalmudTractate(
            id = "talmud_2",
            orderBn = "সেদার জেরাইম (প্রার্থনা ও শোকরিয়া)",
            nameBn = "বেরাখোট (দোয়া, আশীর্বাদ ও শোকরিয়া)",
            nameHebrew = "בְּרָכוֹת",
            nameEn = "Berakhot (Blessings & Prayers)",
            summaryBn = "প্রতিদিনের জীবন, খাদ্য গ্রহণ, প্রকৃতির সৌন্দর্য দর্শন এবং সংকটের মুখে মহান স্রষ্টার প্রতি শোকরিয়া ও কৃতজ্ঞতার বিধান।",
            passagesCount = 9
        ),
        TalmudTractate(
            id = "talmud_3",
            orderBn = "সেদার নেজিকিন (আইন ও বিচারব্যবস্থা)",
            nameBn = "সানহেদ্রিন (মানবজীবনের পবিত্রতা ও আদালত)",
            nameHebrew = "סַנְהֶדְרִין",
            nameEn = "Sanhedrin (Justice & Courts)",
            summaryBn = "আদালতের ন্যায়নিষ্ঠা, নিরপেক্ষ সাক্ষ্য এবং প্রতিটি নিরপরাধ মানবপ্রাণের অপরিসীম মর্যাদা ও পবিত্রতার কালজয়ী বাণী।",
            passagesCount = 11
        ),
        TalmudTractate(
            id = "talmud_4",
            orderBn = "সেদার মোয়েদ (উৎসব ও সাবাথ)",
            nameBn = "শাব্বাত (পবিত্র বিশ্রাম ও আধ্যাত্মিক শান্তি)",
            nameHebrew = "שַׁבָּת",
            nameEn = "Shabbat (Sabbath Observance)",
            summaryBn = "সাপ্তাহিক কর্মবিরতি, পরিবারের সাথে আত্মিক মিলন, শান্তি ও পরকালীন শান্তির প্রতিচ্ছবি।",
            passagesCount = 7
        ),
        TalmudTractate(
            id = "talmud_5",
            orderBn = "সেদার নেজিকিন (নাগরিক অধিকার ও ন্যায়)",
            nameBn = "বাভা মেৎসিয়া (নাগরিক অধিকার ও সততা)",
            nameHebrew = "בָּבָא מְצִיעָא",
            nameEn = "Bava Metzia (Civil Ethics & Property)",
            summaryBn = "হারানো বস্তু ফিরিয়ে দেওয়া, শ্রমিকদের ন্যায্য অধিকার, আমানত রক্ষা এবং ব্যবসায়িক সততার মূলনীতি।",
            passagesCount = 8
        )
    )

    suspend fun getPassages(context: Context, tractateId: String): List<TalmudPassage> =
        withContext(Dispatchers.IO) {
            val chapters = ScriptureRepository.getChapters(context, ScriptureType.TALMUD)
            val matching = chapters.firstOrNull { it.id == tractateId }
            if (matching != null && matching.verses.isNotEmpty()) {
                matching.verses.map { v ->
                    TalmudPassage(
                        number = v.verseNumber,
                        reference = v.reference,
                        textAramaicHebrew = v.textPrimary,
                        textBangla = v.textBangla,
                        textEnglish = v.textEnglish
                    )
                }
            } else {
                emptyList()
            }
        }
}
