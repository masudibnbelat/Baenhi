package com.example.baenhi.presentation.scriptures

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ScriptureRepository {

    private val cachedChapters = mutableMapOf<ScriptureType, List<ScriptureChapter>>()
    private val cachedVerses = mutableMapOf<String, List<ScriptureVerse>>()

    fun getChapters(context: Context, type: ScriptureType): List<ScriptureChapter> {
        cachedChapters[type]?.let { return it }

        val chapters = when (type) {
            ScriptureType.QURAN -> loadQuranIndex(context)
            ScriptureType.INJEEL -> loadScriptureAsset(context, "injeel/injeel_books.json")
            ScriptureType.TORAH -> loadScriptureAsset(context, "torah/torah_books.json")
            ScriptureType.ZABUR -> loadScriptureAsset(context, "zabur/zabur_psalms.json")
            ScriptureType.BEDH -> loadScriptureAsset(context, "bedh/bedh_scriptures.json")
            ScriptureType.TRIPITAKA -> loadScriptureAsset(context, "tripitaka/tripitaka_books.json")
            ScriptureType.TALMUD -> loadScriptureAsset(context, "talmud/talmud_orders.json")
            ScriptureType.BIBLE -> loadScriptureAsset(context, "bible/bible_books.json")
            ScriptureType.MAHABHARATA -> loadScriptureAsset(context, "mahabharata/mahabharata_books.json")
        }
        cachedChapters[type] = chapters
        return chapters
    }

    fun ensureChapterLoaded(context: Context, chapter: ScriptureChapter): ScriptureChapter {
        if (chapter.verses.isNotEmpty()) return chapter

        cachedVerses[chapter.id]?.let {
            return chapter.copy(verses = it)
        }

        if (chapter.id.startsWith("quran_")) {
            val verses = loadQuranVerses(context, chapter.chapterNumber)
            cachedVerses[chapter.id] = verses
            return chapter.copy(verses = verses)
        }

        return chapter
    }

    private fun loadQuranIndex(context: Context): List<ScriptureChapter> {
        return try {
            val jsonStr = context.assets.open("quran/surahs_index.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<ScriptureChapter>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val number = obj.getInt("number")
                val nameAr = obj.getString("nameAr")
                val nameEn = obj.getString("nameEn")
                val nameEnMeaning = obj.optString("nameEnMeaning", "")
                val nameBn = obj.optString("nameBn", "সূরা $number")
                val nameBnMeaning = obj.optString("nameBnMeaning", "")
                val revelationBn = obj.optString("revelationBn", "মাক্কী")
                val ayahCount = obj.getInt("ayahCount")

                list.add(
                    ScriptureChapter(
                        id = "quran_$number",
                        chapterNumber = number,
                        nameBn = "সূরা $nameBn",
                        nameOriginal = nameAr,
                        nameEn = "$nameEn ($nameEnMeaning)",
                        classificationBn = "$revelationBn • $nameBnMeaning",
                        verseCount = ayahCount,
                        summaryBn = "পবিত্র কুরআনের $number তম সূরা ($nameBn), অবতীর্ণ: $revelationBn। মোট আয়াত সংখ্যা: $ayahCount টি। বাংলা অর্থ: $nameBnMeaning।",
                        bismillahRequired = (number != 1 && number != 9),
                        verses = emptyList()
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun loadQuranVerses(context: Context, surahNumber: Int): List<ScriptureVerse> {
        return try {
            val jsonStr = context.assets.open("quran/surah_$surahNumber.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonStr)
            val arr = root.getJSONArray("verses")
            val list = mutableListOf<ScriptureVerse>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val num = obj.getInt("num")
                var ar = obj.getString("ar").trimStart('\uFEFF')
                if (surahNumber != 1 && surahNumber != 9 && num == 1) {
                    val bismillah = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
                    if (ar.startsWith(bismillah)) {
                        ar = ar.removePrefix(bismillah)
                    }
                }
                val bn = obj.getString("bn")
                val en = obj.getString("en")

                list.add(
                    ScriptureVerse(
                        verseNumber = num,
                        reference = "সূরা $surahNumber:$num",
                        textPrimary = ar,
                        textSecondary = null,
                        textPhonetic = null,
                        textBangla = bn,
                        textEnglish = en
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun loadScriptureAsset(context: Context, assetPath: String): List<ScriptureChapter> {
        return try {
            val jsonStr = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<ScriptureChapter>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val chapterNumber = obj.getInt("chapterNumber")
                val nameBn = obj.getString("nameBn")
                val nameOriginal = obj.getString("nameOriginal")
                val nameEn = obj.getString("nameEn")
                val classificationBn = obj.getString("classificationBn")
                val verseCount = obj.getInt("verseCount")
                val summaryBn = obj.getString("summaryBn")
                val bismillahRequired = obj.optBoolean("bismillahRequired", false)

                val versesList = mutableListOf<ScriptureVerse>()
                val versesArr = obj.optJSONArray("verses")
                if (versesArr != null) {
                    for (j in 0 until versesArr.length()) {
                        val vObj = versesArr.getJSONObject(j)
                        versesList.add(
                            ScriptureVerse(
                                verseNumber = vObj.getInt("verseNumber"),
                                reference = vObj.getString("reference"),
                                textPrimary = vObj.getString("textPrimary"),
                                textSecondary = if (vObj.has("textSecondary") && !vObj.isNull("textSecondary")) vObj.getString("textSecondary") else null,
                                textPhonetic = if (vObj.has("textPhonetic") && !vObj.isNull("textPhonetic")) vObj.getString("textPhonetic") else null,
                                textBangla = vObj.getString("textBangla"),
                                textEnglish = vObj.getString("textEnglish")
                            )
                        )
                    }
                }

                val declaredVerseCount = obj.optInt("verseCount", 0)
                val actualVerseCount = if (versesList.isNotEmpty()) versesList.size else declaredVerseCount

                list.add(
                    ScriptureChapter(
                        id = id,
                        chapterNumber = chapterNumber,
                        nameBn = nameBn,
                        nameOriginal = nameOriginal,
                        nameEn = nameEn,
                        classificationBn = classificationBn,
                        verseCount = actualVerseCount,
                        summaryBn = summaryBn,
                        bismillahRequired = bismillahRequired,
                        verses = versesList
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
