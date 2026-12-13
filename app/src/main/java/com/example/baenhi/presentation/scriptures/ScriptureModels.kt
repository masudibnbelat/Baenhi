package com.example.baenhi.presentation.scriptures

enum class ScriptureType(
    val titleBn: String,
    val titleEn: String,
    val iconEmoji: String,
    val verseUnitBn: String,
    val chapterUnitBn: String,
    val originalLangName: String
) {
    QURAN("পবিত্র কুরআন", "The Holy Quran", "📖", "আয়াত", "সূরা", "পবিত্র আরবি"),
    INJEEL("পবিত্র ইঞ্জিল শরিফ", "The Holy Injeel (Gospels & Epistles)", "✝️", "পদ / অনুচ্ছেদ", "খণ্ড ও পর্ব", "আরামাইক ও মূল পাঠ"),
    TORAH("পবিত্র তাওরাত", "The Torah (Old Testament)", "✡️", "পদ ও শ্লোক", "পঞ্জগ্রন্থ ও পর্ব", "মূল হিব্রু (עִבְרִית)"),
    ZABUR("পবিত্র জবুর শরিফ", "The Zabur (Psalms)", "🕊️", "শ্লোক ও গীত", "মজমূর ও পর্ব", "হিব্রু ও আরবি পাঠ"),
    BEDH("পবিত্র বেদ ও উপনিষদ", "The Vedas & Upanishads", "🕉️", "মন্ত্র ও শ্লোক", "বেদসংহিতা ও কাণ্ড", "মূল বৈদিক সংস্কৃত (সংস্কৃত ও বাংলা লিপি)"),
    TRIPITAKA("পবিত্র ত্রিপিটক", "The Holy Tripitaka", "☸️", "গাথা ও সূত্র", "পিটক ও সুত্ত", "মূল পালি (Pali)"),
    TALMUD("পবিত্র তালমুদ", "The Talmud", "📜", "মিশনা ও অনুচ্ছেদ", "সেদার ও ত্রাকতাত", "হিব্রু ও আরামাইক"),
    BIBLE("পবিত্র বাইবেল", "The Holy Bible", "✝️", "পদ ও অধ্যায়", "পুস্তক ও অধ্যায়", "মূল পাঠ"),
    MAHABHARATA("মহাভারত ও গীতা", "The Mahabharata & Gita", "🏹", "শ্লোক ও মন্ত্র", "পর্ব ও অধ্যায়", "মূল সংস্কৃত (Sanskrit)")
}

data class ScriptureVerse(
    val verseNumber: Int,
    val reference: String,
    val textPrimary: String,           // Arabic / Hebrew / Sanskrit
    val textSecondary: String? = null, // Secondary script (e.g. Arabic translation for Bible/Zabur)
    val textPhonetic: String? = null,  // উচ্চারণ (বাংলা)
    val textBangla: String,
    val textEnglish: String
)

data class ScriptureChapter(
    val id: String,
    val chapterNumber: Int,
    val nameBn: String,
    val nameOriginal: String,          // e.g. الفاتحة, בְּרֵאשִׁית, etc.
    val nameEn: String,
    val classificationBn: String,      // e.g. "মাক্কী" / "মাদানী" / "পুরাতন নিয়ম" / "শ্রুতি"
    val verseCount: Int,
    val summaryBn: String,
    val bismillahRequired: Boolean = true,
    val verses: List<ScriptureVerse>
)
