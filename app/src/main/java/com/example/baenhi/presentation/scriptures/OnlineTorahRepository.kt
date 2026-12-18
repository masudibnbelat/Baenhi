package com.example.baenhi.presentation.scriptures

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

data class TorahBook(
    val id: Int,                      // 1..5 matching Chumash
    val nameBn: String,
    val nameHebrew: String,
    val nameEn: String,
    val chaptersCount: Int,
    val summaryBn: String
)

data class TorahVerse(
    val verseNumber: Int,
    val reference: String,
    val textHebrew: String,           // עברית מקראית עם ניקוד
    val textBangla: String,           // তাওরাত শরিফ বাংলা অনুবাদ
    val textEnglish: String           // JPS / English
)

object OnlineTorahRepository {

    private val cache = ConcurrentHashMap<String, List<TorahVerse>>()

    val books = listOf(
        TorahBook(
            id = 1,
            nameBn = "বেরেশিত (আদিপুস্তক / সৃষ্টি)",
            nameHebrew = "בְּרֵאשִׁית",
            nameEn = "Bereshit (Genesis)",
            chaptersCount = 50,
            summaryBn = "পবিত্র তাওরাতের প্রথম গ্রন্থ। মহাবিশ্ব সৃষ্টি, আদম ও হাওয়ার ঘটনা, নূহ (আ.) এর মহাপ্লাবন এবং ইব্রাহিম, ইসহাক, ইয়াকুব ও ইউসুফ (আ.) এর ইতিহাস।"
        ),
        TorahBook(
            id = 2,
            nameBn = "শেমোত (যাত্রাপুস্তক / প্রস্থান)",
            nameHebrew = "שְׁמוֹת",
            nameEn = "Shemot (Exodus)",
            chaptersCount = 40,
            summaryBn = "পবিত্র তাওরাতের দ্বিতীয় গ্রন্থ। মিসরের দাসত্ব থেকে মূসা (আ.) এর নেতৃত্বে মুক্তি, লোহিত সাগর পার হওয়া, সিনাই পর্বতে ১০ আদেশ (দশ বিধান) ও পবিত্র নিয়মের সিন্দুক।"
        ),
        TorahBook(
            id = 3,
            nameBn = "ভায়িকরা (লেবীয় পুস্তক / বিধান)",
            nameHebrew = "וַיִּקְרָא",
            nameEn = "Vayikra (Leviticus)",
            chaptersCount = 27,
            summaryBn = "পবিত্র তাওরাতের তৃতীয় গ্রন্থ। পবিত্রতা, উপাসনা ও কুরবানি বিধি, খাদ্যাভ্যাস (কোশার/হালাল), পবিত্র সাবাথ ও উৎসব এবং সামাজিক ন্যায়বিচারের বিধান।"
        ),
        TorahBook(
            id = 4,
            nameBn = "বেমিদবার (গণনা পুস্তক / অরণ্য)",
            nameHebrew = "בְּמִדְבַּר",
            nameEn = "Bemidbar (Numbers)",
            chaptersCount = 36,
            summaryBn = "পবিত্র তাওরাতের চতুর্থ গ্রন্থ। সিনাই মরুভূমিতে ৪০ বছরের যাত্রা, বনী ইসরাঈলের আদমশুমারি, দলপতিদের দায়িত্ব এবং প্রতিশ্রুত দেশের প্রবেশপথের ইতিহাস।"
        ),
        TorahBook(
            id = 5,
            nameBn = "দেভারিম (দ্বিতীয় বিবরণ / পুনরুক্তি)",
            nameHebrew = "דְּבָרִים",
            nameEn = "Devarim (Deuteronomy)",
            chaptersCount = 34,
            summaryBn = "পবিত্র তাওরাতের পঞ্চম গ্রন্থ। প্রতিশ্রুত ভূমির প্রবেশদ্বারে মূসা (আ.) এর অন্তিম ভাষণ, তাওরাতের বিধানের পূর্ণ পর্যালোচনা ও শেমাহ ইসরায়েল (তাওহীদ ঘোষণা)।"
        )
    )

    suspend fun getChapter(book: TorahBook, chapter: Int): List<TorahVerse> =
        withContext(Dispatchers.IO) {
            val key = "${book.id}_$chapter"
            cache[key]?.let { return@withContext it }

            var hebrewVerses = fetchVersesFromBolls("WLCa", book.id, chapter)
            var englishVerses = fetchVersesFromBolls("KJV", book.id, chapter)
            val banglaVerses = OnlineBibleRepository
                .getChapterVerses(
                    OnlineBibleRepository.allBooks.first { it.id == book.id },
                    chapter,
                    BibleVersion.BANGLA
                )
                .sortedBy { it.verseNumber }
                .map { it.text }
            val fetchedRealText = hebrewVerses.isNotEmpty() && englishVerses.isNotEmpty()

            // No fabricated fallback: empty means "could not load, retry".
            if (hebrewVerses.isEmpty() && englishVerses.isEmpty()) {
                return@withContext emptyList()
            }

            val maxCount = maxOf(hebrewVerses.size, englishVerses.size, banglaVerses.size, 1)
            val list = mutableListOf<TorahVerse>()

            for (i in 1..maxCount) {
                val heb = hebrewVerses.getOrNull(i - 1) ?: ""
                val eng = englishVerses.getOrNull(i - 1) ?: ""

                list.add(
                    TorahVerse(
                        verseNumber = i,
                        reference = "${book.nameBn.split(' ')[0]} $chapter:$i",
                        textHebrew = heb,
                        textBangla = banglaVerses.getOrNull(i - 1) ?: "",
                        textEnglish = eng
                    )
                )
            }

            // Only cache real fetched text; caching fallback placeholders made
            // one offline moment stick for the whole process lifetime.
            if (fetchedRealText) cache[key] = list
            list
        }

    private fun fetchVersesFromBolls(version: String, bookId: Int, chapter: Int): List<String> {
        return try {
            val urlString = "https://bolls.life/get-chapter/$version/$bookId/$chapter/"
            val url = URL(urlString)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            if (conn.responseCode == 200) {
                val json = conn.inputStream.bufferedReader().use { it.readText() }
                val arr = JSONArray(json)
                val res = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val txt = arr.getJSONObject(i).getString("text")
                        .replace(Regex("<S>.*?</S>"), "").trim()
                    res.add(txt)
                }
                res
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

}
