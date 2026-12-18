package com.example.baenhi.presentation.scriptures

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

enum class BibleVersion(val code: String, val displayNameBn: String, val displayNameEn: String) {
    BANGLA("BEN_OCV", "বাংলা (সমকালীন সংস্করণ)", "Bengali (Open Contemporary Version)"),
    ORIGINAL("ORIGINAL", "মূল গ্রীক / হিব্রু পাঠ", "Original Language (Greek/Hebrew)"),
    KJV("KJV", "King James Version (KJV)", "King James Version"),
    WEB("WEB", "World English Bible (WEB)", "World English Bible"),
    YLT("YLT", "Young's Literal Translation", "Young's Literal Translation")
}

data class BibleBook(
    val id: Int,                     // 1..66 (matching bolls.life bookid)
    val nameEn: String,
    val nameBn: String,
    val nameOriginal: String,
    val testament: String,           // "পুরাতন নিয়ম" (Old Testament) or "নতুন নিয়ম" (New Testament)
    val category: String,            // "সুসমাচার" (Gospel), "ইতিহাস", "পত্র", "নবুয়ত", "তোরাহ/আইন"
    val chaptersCount: Int
)

data class BibleVerse(
    val verseNumber: Int,
    val reference: String,
    val text: String
)

data class ParallelBibleVerse(
    val verseNumber: Int,
    val reference: String,
    val textOriginal: String,
    val textBangla: String,
    val textEnglish: String
)

object OnlineBibleRepository {

    // Cache of fetched chapters: key = "${version.code}_${bookId}_${chapter}"
    private val chapterCache = ConcurrentHashMap<String, List<BibleVerse>>()

    val allBooks: List<BibleBook> = listOf(
        // The Four Holy Gospels (বিশেষ সুসমাচার)
        BibleBook(40, "Matthew", "মথি লিখিত সুসমাচার", "ΚΑΤΑ ΜΑΘΘΑΙΟΝ", "নতুন নিয়ম", "সুসমাচার (Gospel)", 28),
        BibleBook(41, "Mark", "মার্ক লিখিত সুসমাচার", "ΚΑΤΑ ΜΑΡΚΟΝ", "নতুন নিয়ম", "সুসমাচার (Gospel)", 16),
        BibleBook(42, "Luke", "লূক লিখিত সুসমাচার", "ΚΑΤΑ ΛΟΥΚΑΝ", "নতুন নিয়ম", "সুসমাচার (Gospel)", 24),
        BibleBook(43, "John", "যোহন লিখিত সুসমাচার", "ΚΑΤΑ ΙΩΑΝΝΗΝ", "নতুন নিয়ম", "সুসমাচার (Gospel)", 21),

        // New Testament: Acts, Epistles, Revelation
        BibleBook(44, "Acts", "প্রেরিতদের কার্য", "ΠΡΑΞΕΙΣ ΤΩΝ ΑΠΟΣΤΟΛΩΝ", "নতুন নিয়ম", "ইতিহাস", 28),
        BibleBook(45, "Romans", "রোমীয়দের প্রতি পত্র", "ΠΡΟΣ ΡΩΜΑΙΟΥΣ", "নতুন নিয়ম", "পত্র (Epistle)", 16),
        BibleBook(46, "1 Corinthians", "১ম করিন্থীয়", "ΠΡΟΣ ΚΟΡΙΝΘΙΟΥΣ Α", "নতুন নিয়ম", "পত্র (Epistle)", 16),
        BibleBook(47, "2 Corinthians", "২য় করিন্থীয়", "ΠΡΟΣ ΚΟΡΙΝΘΙΟΥΣ Β", "নতুন নিয়ম", "পত্র (Epistle)", 13),
        BibleBook(48, "Galatians", "গালাতীয়দের প্রতি পত্র", "ΠΡΟΣ ΓΑΛΑΤΑΣ", "নতুন নিয়ম", "পত্র (Epistle)", 6),
        BibleBook(49, "Ephesians", "ইফিষীয়দের প্রতি পত্র", "ΠΡΟΣ ΕΦΕΣΙΟΥΣ", "নতুন নিয়ম", "পত্র (Epistle)", 6),
        BibleBook(50, "Philippians", "ফিলিপীয়দের প্রতি পত্র", "ΠΡΟΣ ΦΙΛΙΠΠΗΣΙΟΥΣ", "নতুন নিয়ম", "পত্র (Epistle)", 4),
        BibleBook(51, "Colossians", "কলসীয়দের প্রতি পত্র", "ΠΡΟΣ ΚΟΛΟΣΣΑΕΙΣ", "নতুন নিয়ম", "পত্র (Epistle)", 4),
        BibleBook(52, "1 Thessalonians", "১ম থিষলনীকীয়", "ΠΡΟΣ ΘΕΣΣΑΛΟΝΙΚΕΙΣ Α", "নতুন নিয়ম", "পত্র (Epistle)", 5),
        BibleBook(53, "2 Thessalonians", "২য় থিষলনীকীয়", "ΠΡΟΣ ΘΕΣΣΑΛΟΝΙΚΕΙΣ Β", "নতুন নিয়ম", "পত্র (Epistle)", 3),
        BibleBook(54, "1 Timothy", "১ম তীমথিয়", "ΠΡΟΣ ΤΙΜΟΘΕΟΝ Α", "নতুন নিয়ম", "পত্র (Epistle)", 6),
        BibleBook(55, "2 Timothy", "২য় তীমথিয়", "ΠΡΟΣ ΤΙΜΟΘΕΟΝ Β", "নতুন নিয়ম", "পত্র (Epistle)", 4),
        BibleBook(56, "Titus", "তীত", "ΠΡΟΣ ΤΙΤΟΝ", "নতুন নিয়ম", "পত্র (Epistle)", 3),
        BibleBook(57, "Philemon", "ফিলিমন", "ΠΡΟΣ ΦΙΛΗΜΟΝΑ", "নতুন নিয়ম", "পত্র (Epistle)", 1),
        BibleBook(58, "Hebrews", "ইব্রীয়দের প্রতি পত্র", "ΠΡΟΣ ΕΒΡΑΙΟΥΣ", "নতুন নিয়ম", "পত্র (Epistle)", 13),
        BibleBook(59, "James", "যাকোবের পত্র", "ΙΑΚΩΒΟΥ", "নতুন নিয়ম", "পত্র (Epistle)", 5),
        BibleBook(60, "1 Peter", "১ম পিতর", "ΠΕΤΡΟΥ Α", "নতুন নিয়ম", "পত্র (Epistle)", 5),
        BibleBook(61, "2 Peter", "২য় পিতর", "ΠΕΤΡΟΥ Β", "নতুন নিয়ম", "পত্র (Epistle)", 3),
        BibleBook(62, "1 John", "১ম যোহন", "ΙΩΑΝΝΟΥ Α", "নতুন নিয়ম", "পত্র (Epistle)", 5),
        BibleBook(63, "2 John", "২য় যোহন", "ΙΩΑΝΝΟΥ Β", "নতুন নিয়ম", "পত্র (Epistle)", 1),
        BibleBook(64, "3 John", "৩য় যোহন", "ΙΩΑΝΝΟΥ Γ", "নতুন নিয়ম", "পত্র (Epistle)", 1),
        BibleBook(65, "Jude", "যিহূদা", "ΙΟΥΔΑ", "নতুন নিয়ম", "পত্র (Epistle)", 1),
        BibleBook(66, "Revelation", "প্রকাশিত বাক্য", "ΑΠΟΚΑΛΥΨΙΣ ΙΩΑΝΝΟΥ", "নতুন নিয়ম", "নবুয়ত (Prophecy)", 22),

        // Old Testament (পুরাতন নিয়ম ও তোরাহ/তানাক)
        BibleBook(1, "Genesis", "আদিপুস্তক", "בְּרֵאשִׁית", "পুরাতন নিয়ম", "তাওরাত / আইন", 50),
        BibleBook(2, "Exodus", "যাত্রাপুস্তক", "שְׁמוֹת", "পুরাতন নিয়ম", "তাওরাত / আইন", 40),
        BibleBook(3, "Leviticus", "লেবীয় পুস্তক", "וַיִּקְרָא", "পুরাতন নিয়ম", "তাওরাত / আইন", 27),
        BibleBook(4, "Numbers", "গণনা পুস্তক", "בְּמִדְבַּר", "পুরাতন নিয়ম", "তাওরাত / আইন", 36),
        BibleBook(5, "Deuteronomy", "দ্বিতীয় বিবরণ", "דְּבָרִים", "পুরাতন নিয়ম", "তাওরাত / আইন", 34),
        BibleBook(6, "Joshua", "যিহোশূয়", "יְהוֹשֻׁעַ", "পুরাতন নিয়ম", "ইতিহাস", 24),
        BibleBook(7, "Judges", "বিচারকর্তৃগণ", "שֹׁפְטִים", "পুরাতন নিয়ম", "ইতিহাস", 21),
        BibleBook(8, "Ruth", "রূথ", "רוּת", "পুরাতন নিয়ম", "ইতিহাস", 4),
        BibleBook(9, "1 Samuel", "১ম শমূয়েল", "שְׁמוּאֵל א", "পুরাতন নিয়ম", "ইতিহাস", 31),
        BibleBook(10, "2 Samuel", "২য় শমূয়েল", "שְׁמוּאֵל ב", "পুরাতন নিয়ম", "ইতিহাস", 24),
        BibleBook(11, "1 Kings", "১ম রাজাবলি", "מְלָכִים א", "পুরাতন নিয়ম", "ইতিহাস", 22),
        BibleBook(12, "2 Kings", "২য় রাজাবলি", "מְלָכִים ב", "পুরাতন নিয়ম", "ইতিহাস", 25),
        BibleBook(13, "1 Chronicles", "১ম বংশাবলি", "דִּבְרֵי הַיָּמִים א", "পুরাতন নিয়ম", "ইতিহাস", 29),
        BibleBook(14, "2 Chronicles", "২য় বংশাবলি", "דִּבְרֵי הַיָּמִים ב", "পুরাতন নিয়ম", "ইতিহাস", 36),
        BibleBook(15, "Ezra", "ইষ্রা", "עֶזְרָא", "পুরাতন নিয়ম", "ইতিহাস", 10),
        BibleBook(16, "Nehemiah", "নহিমিয়", "נְחֶמְיָה", "পুরাতন নিয়ম", "ইতিহাস", 13),
        BibleBook(17, "Esther", "ইষ্টের", "אֶסְתֵּר", "পুরাতন নিয়ম", "ইতিহাস", 10),
        BibleBook(18, "Job", "ইয়োব", "אִיּוֹב", "পুরাতন নিয়ম", "কবিতা ও হিতোপদেশ", 42),
        BibleBook(19, "Psalms", "সামসঙ্গীত (জবুর)", "תְּהִלִּים", "পুরাতন নিয়ম", "কবিতা ও উপাসনা", 150),
        BibleBook(20, "Proverbs", "হিতোপদেশ", "מִשְׁלֵי", "পুরাতন নিয়ম", "প্রজ্ঞা", 31),
        BibleBook(21, "Ecclesiastes", "উপদেশক", "קֹהֶלֶת", "পুরাতন নিয়ম", "প্রজ্ঞা", 12),
        BibleBook(22, "Song of Solomon", "পরমগীত", "שִׁיר הַשִּׁירִים", "পুরাতন নিয়ম", "কবিতা", 8),
        BibleBook(23, "Isaiah", "যিশাইয়", "יְשַׁעְיָהוּ", "পুরাতন নিয়ম", "প্রধান ভাববাদী", 66),
        BibleBook(24, "Jeremiah", "যিরমিয়", "יִרְמְיָהוּ", "পুরাতন নিয়ম", "প্রধান ভাববাদী", 52),
        BibleBook(25, "Lamentations", "বিলাপ", "אֵיכָה", "পুরাতন নিয়ম", "কবিতা", 5),
        BibleBook(26, "Ezekiel", "যিহিষ্কেল", "יְחֶזְקֵאל", "পুরাতন নিয়ম", "প্রধান ভাববাদী", 48),
        BibleBook(27, "Daniel", "দানিয়েল", "דָּנִיֵּאל", "পুরাতন নিয়ম", "প্রধান ভাববাদী", 12),
        BibleBook(28, "Hosea", "হোশেয়", "הוֹשֵׁעַ", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 14),
        BibleBook(29, "Joel", "যোয়েল", "יוֹאֵל", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 3),
        BibleBook(30, "Amos", "আমোষ", "עָמוֹס", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 9),
        BibleBook(31, "Obadiah", "ওবদিয়", "עֹבַדְיָה", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 1),
        BibleBook(32, "Jonah", "যূনা", "יוֹנָה", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 4),
        BibleBook(33, "Micah", "মীখা", "מִיכָה", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 7),
        BibleBook(34, "Nahum", "নাহূম", "נַחוּם", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 3),
        BibleBook(35, "Habakkuk", "হবক্‌কূক", "חֲבַקּוּק", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 3),
        BibleBook(36, "Zephaniah", "সফনিয়", "צְפַנְיָה", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 3),
        BibleBook(37, "Haggai", "হগয়", "חַגַּי", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 2),
        BibleBook(38, "Zechariah", "যিশাইয়", "זְכַרְיָה", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 14),
        BibleBook(39, "Malachi", "মালাখি", "מַלְאָכִי", "পুরাতন নিয়ম", "ক্ষুদ্র ভাববাদী", 4)
    )

    suspend fun getChapterVerses(book: BibleBook, chapter: Int, version: BibleVersion): List<BibleVerse> =
        withContext(Dispatchers.IO) {
            val cacheKey = "${version.code}_${book.id}_$chapter"
            chapterCache[cacheKey]?.let { return@withContext it }
            // Determine API version string for bolls.life
            val apiVersion = when (version) {
                BibleVersion.ORIGINAL -> if (book.id >= 40) "NTGT" else "WLCa"
                BibleVersion.KJV -> "KJV"
                BibleVersion.WEB -> "WEB"
                BibleVersion.YLT -> "YLT"
                BibleVersion.BANGLA -> "BEN_OCV"
            }
            if (version == BibleVersion.BANGLA) {
                val bangla = fetchBanglaChapter(book.id, chapter)
                if (bangla.isNotEmpty()) chapterCache[cacheKey] = bangla
                return@withContext bangla
            }

            try {
                val urlString = "https://bolls.life/get-chapter/$apiVersion/${book.id}/$chapter/"
                val url = URL(urlString)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "Mozilla/5.0")
                }

                if (connection.responseCode == 200) {
                    val jsonStr = connection.inputStream.bufferedReader().use { it.readText() }
                    val arr = JSONArray(jsonStr)
                    val result = mutableListOf<BibleVerse>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val verseNum = obj.getInt("verse")
                        var text = obj.getString("text")
                        // Remove Strong's number tags like <S>1234</S>
                        text = text.replace(Regex("<S>.*?</S>"), "").trim()
                        result.add(
                            BibleVerse(
                                verseNumber = verseNum,
                                reference = "${book.nameBn} $chapter:$verseNum",
                                text = text
                            )
                        )
                    }
                    if (result.isNotEmpty()) {
                        chapterCache[cacheKey] = result
                        return@withContext result
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // No fabricated fallback: empty means "could not load, retry".
            emptyList()
        }


    // Full Bengali Bible (Open Bengali Contemporary Version, 66 books)
    // from the free HelloAO API — online only (2026-12-18).
    private val bookCodes = listOf(
        "GEN","EXO","LEV","NUM","DEU","JOS","JDG","RUT","1SA","2SA","1KI","2KI",
        "1CH","2CH","EZR","NEH","EST","JOB","PSA","PRO","ECC","SNG","ISA","JER",
        "LAM","EZK","DAN","HOS","JOL","AMO","OBA","JON","MIC","NAM","HAB","ZEP",
        "HAG","ZEC","MAL","MAT","MRK","LUK","JHN","ACT","ROM","1CO","2CO","GAL",
        "EPH","PHP","COL","1TH","2TH","1TI","2TI","TIT","PHM","HEB","JAS","1PE",
        "2PE","1JN","2JN","3JN","JUD","REV"
    )

    private fun fetchBanglaChapter(bookId: Int, chapter: Int): List<BibleVerse> {
        val code = bookCodes.getOrNull(bookId - 1) ?: return emptyList()
        val book = allBooks.firstOrNull { it.id == bookId }
        return try {
            val url = URL("https://bible.helloao.org/api/ben_ocv/$code/$chapter.json")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            if (connection.responseCode != 200) return emptyList()
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val content = JSONObject(json).getJSONObject("chapter").getJSONArray("content")
            val result = mutableListOf<BibleVerse>()
            for (i in 0 until content.length()) {
                val item = content.getJSONObject(i)
                if (item.optString("type") != "verse") continue
                val verseNum = item.optInt("number", result.size + 1)
                val parts = item.optJSONArray("content") ?: continue
                val text = buildString {
                    for (j in 0 until parts.length()) {
                        when (val part = parts.get(j)) {
                            is String -> append(part)
                            is JSONObject -> append(part.optString("text"))
                        }
                        append(" ")
                    }
                }.trim()
                if (text.isNotBlank()) {
                    result.add(
                        BibleVerse(
                            verseNumber = verseNum,
                            reference = "${book?.nameBn ?: code} $chapter:$verseNum",
                            text = text
                        )
                    )
                }
            }
            result
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getParallelChapter(book: BibleBook, chapter: Int): List<ParallelBibleVerse> =
        withContext(Dispatchers.IO) {
            val originalVerses = getChapterVerses(book, chapter, BibleVersion.ORIGINAL)
            val banglaVerses = getChapterVerses(book, chapter, BibleVersion.BANGLA)
            val englishVerses = getChapterVerses(book, chapter, BibleVersion.KJV)
            val maxCount = maxOf(originalVerses.size, banglaVerses.size, englishVerses.size, 1)

            val list = mutableListOf<ParallelBibleVerse>()
            for (i in 1..maxCount) {
                val orig = originalVerses.firstOrNull { it.verseNumber == i }?.text
                    ?: "[$chapter:$i পাঠ উপলব্ধ]"
                val eng = englishVerses.firstOrNull { it.verseNumber == i }?.text
                    ?: "[$chapter:$i verse available]"

                list.add(
                    ParallelBibleVerse(
                        verseNumber = i,
                        reference = "${book.nameBn} $chapter:$i",
                        textOriginal = orig,
                        textBangla = banglaVerses.firstOrNull { it.verseNumber == i }?.text ?: "",
                        textEnglish = eng
                    )
                )
            }
            list
        }

}
