package com.example.baenhi.presentation.scriptures

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils

/**
 * SacredTextsScreen: Screen reachable via NavHost path/route.
 * Not a Dialog so back button / gesture navigates naturally.
 */
@Composable
fun SacredTextsScreen(
    initialType: ScriptureType = ScriptureType.QURAN,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val colors = rememberAppColors()

    // Keyed by initialType: if the nav destination is reused for a
    // different scripture, chapter/search/filter must reset instead of
    // reopening on the previous scripture's chapter or query.
    var currentScriptureType by remember(initialType) { mutableStateOf(initialType) }
    var selectedChapter by remember(initialType) { mutableStateOf<ScriptureChapter?>(null) }
    var searchQuery by remember(initialType) { mutableStateOf("") }
    var filterCategory by remember(initialType) { mutableStateOf("all") } // "all", "makki", "madani"

    val audioState by QuranAudioPlayer.state.collectAsState()

    // Handle physical back button: return to list if inside a chapter, else navigate back
    BackHandler(enabled = true) {
        if (selectedChapter != null) {
            selectedChapter = null
        } else if (currentScriptureType != initialType) {
            currentScriptureType = initialType
        } else {
            onBackClick()
        }
    }

    // Direct routing to specialized full-screen online readers
    when (currentScriptureType) {
        ScriptureType.BIBLE -> {
            OnlineBibleView(
                onBack = {
                    if (initialType == ScriptureType.BIBLE) onBackClick() else currentScriptureType = initialType
                }
            )
            return
        }
        ScriptureType.INJEEL -> {
            OnlineBibleView(
                onBack = {
                    if (initialType == ScriptureType.INJEEL) onBackClick() else currentScriptureType = initialType
                },
                initialBookId = 40,
                filterBooks = { it.testament == "নতুন নিয়ম" },
                titleBn = "পবিত্র ইঞ্জিল শরিফ",
                subtitleBn = "সকল ২৭টি খণ্ড • মূল গ্রীক পাঠ ও সম্পূর্ণ ইংরেজি (অনলাইন)"
            )
            return
        }
        ScriptureType.ZABUR -> {
            OnlineBibleView(
                onBack = {
                    if (initialType == ScriptureType.ZABUR) onBackClick() else currentScriptureType = initialType
                },
                initialBookId = 19,
                filterBooks = { it.id == 19 },
                titleBn = "পবিত্র যাবুর শরিফ (গীতসংহিতা)",
                subtitleBn = "দাউদ (আ.)-এর ১৫০টি মজমূর • মূল হিব্রু পাঠ ও সম্পূর্ণ ইংরেজি (অনলাইন)"
            )
            return
        }
        ScriptureType.TORAH -> {
            OnlineTorahView(
                onBack = {
                    if (initialType == ScriptureType.TORAH) onBackClick() else currentScriptureType = initialType
                }
            )
            return
        }
        ScriptureType.TALMUD -> {
            OnlineTalmudView(
                onBack = {
                    if (initialType == ScriptureType.TALMUD) onBackClick() else currentScriptureType = initialType
                }
            )
            return
        }
        else -> {
            // Quran, Bedh, Tripitaka, Mahabharata handled by full ScriptureChapter views below
        }
    }

    val allChapters = remember(currentScriptureType) {
        ScriptureRepository.getChapters(context, currentScriptureType)
    }

    val filteredChapters = remember(allChapters, searchQuery, filterCategory) {
        allChapters.filter { chapter ->
            val matchesCategory = when (filterCategory) {
                "makki" -> chapter.classificationBn.contains("মাক্কী")
                "madani" -> chapter.classificationBn.contains("মাদানী")
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                chapter.nameBn.contains(searchQuery, ignoreCase = true) ||
                        chapter.nameOriginal.contains(searchQuery, ignoreCase = true) ||
                        chapter.nameEn.contains(searchQuery, ignoreCase = true) ||
                        chapter.chapterNumber.toString() == searchQuery.trim() ||
                        NumberUtils.toBengaliDigits(chapter.chapterNumber).contains(searchQuery.trim()) ||
                        chapter.summaryBn.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sacred_texts_screen"),
        color = colors.screenBg
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 8.dp)
                    .navigationBarsPadding()
            ) {
                if (selectedChapter == null) {
                    // SCREEN 1: CHAPTER / SURAH LIST
                    ScriptureChapterListView(
                        scriptureType = currentScriptureType,
                        totalCount = allChapters.size,
                        chapters = filteredChapters,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        filterCategory = filterCategory,
                        onFilterChange = { filterCategory = it },
                        audioState = audioState,
                        onPlaySurahAudio = { num, name ->
                            QuranAudioPlayer.playSurah(num, name)
                        },
                        onSelectChapter = { chapter ->
                            selectedChapter = ScriptureRepository.ensureChapterLoaded(context, chapter)
                        },
                        onClose = onBackClick
                    )
                } else {
                    // SCREEN 2: FULL CHAPTER / SURAH READER
                    ScriptureChapterDetailView(
                        scriptureType = currentScriptureType,
                        chapter = selectedChapter!!,
                        audioState = audioState,
                        onPlayAudio = {
                            QuranAudioPlayer.playSurah(selectedChapter!!.chapterNumber, selectedChapter!!.nameBn)
                        },
                        onBack = { selectedChapter = null },
                        onCopyAll = {
                            val ch = selectedChapter!!
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = buildString {
                                appendLine("══════════════════════════════════")
                                appendLine("${currentScriptureType.titleBn}")
                                appendLine("${ch.chapterNumber}. ${ch.nameBn} (${ch.nameOriginal})")
                                appendLine("${ch.nameEn} • ${ch.classificationBn} (${ch.verseCount} আয়াত/শ্লোক)")
                                appendLine("══════════════════════════════════")
                                appendLine("পরিচিতি ও সারসংক্ষেপ:")
                                appendLine(ch.summaryBn)
                                appendLine("──────────────────────────────────")
                                if (ch.bismillahRequired) {
                                    appendLine("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
                                    appendLine("পরম করুণাময় অসীম দয়ালু আল্লাহর নামে শুরু করছি")
                                    appendLine("──────────────────────────────────")
                                }
                                ch.verses.forEach { v ->
                                    appendLine("[${v.reference}]")
                                    appendLine(v.textPrimary)
                                    if (v.textSecondary != null) {
                                        appendLine(v.textSecondary)
                                    }
                                    if (v.textPhonetic != null) {
                                        appendLine("উচ্চারণ: ${v.textPhonetic}")
                                    }
                                    appendLine("বাংলা: ${v.textBangla}")
                                    appendLine("English: ${v.textEnglish}")
                                    appendLine("──────────────────────────────────")
                                }
                            }
                            val clip = ClipData.newPlainText(ch.nameBn, fullText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "${ch.nameBn}-এর সম্পূর্ণ পাঠ কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                        },
                        onCopyVerse = { verse ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = buildString {
                                appendLine("══════════════════════════════════")
                                appendLine("${currentScriptureType.titleBn} (${verse.reference})")
                                appendLine("══════════════════════════════════")
                                appendLine(verse.textPrimary)
                                if (verse.textSecondary != null) {
                                    appendLine("---")
                                    appendLine(verse.textSecondary)
                                }
                                if (verse.textPhonetic != null) {
                                    appendLine("উচ্চারণ: ${verse.textPhonetic}")
                                }
                                appendLine("বাংলা অনুবাদ:")
                                appendLine(verse.textBangla)
                                appendLine("---")
                                appendLine("English:")
                                appendLine(verse.textEnglish)
                                appendLine("══════════════════════════════════")
                            }
                            val clip = ClipData.newPlainText(verse.reference, fullText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "${verse.reference} কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            // Floating Bottom Quran Audio Bar
            if (currentScriptureType == ScriptureType.QURAN) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    QuranAudioBottomBar(
                        audioState = audioState,
                        onTogglePlayPause = { QuranAudioPlayer.togglePlayPause() },
                        onSeek = { QuranAudioPlayer.seekTo(it) },
                        onClose = { QuranAudioPlayer.stop() }
                    )
                }
            }
        }
    }
}

/**
 * Backward compatibility wrapper
 */
@Composable
fun SacredTextsDialog(
    initialType: ScriptureType = ScriptureType.QURAN,
    onDismiss: () -> Unit
) {
    SacredTextsScreen(
        initialType = initialType,
        onBackClick = onDismiss
    )
}

/**
 * Screen 1: Chapter / Surah List View
 * Searchable, filterable, no inner tabs.
 */
@Composable
private fun ScriptureChapterListView(
    scriptureType: ScriptureType,
    totalCount: Int,
    chapters: List<ScriptureChapter>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filterCategory: String,
    onFilterChange: (String) -> Unit,
    audioState: QuranAudioState? = null,
    onPlaySurahAudio: ((Int, String) -> Unit)? = null,
    onSelectChapter: (ScriptureChapter) -> Unit,
    onClose: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"

    Column(modifier = Modifier.fillMaxSize()) {
        // Modern Top App Bar
        Surface(
            color = colors.screenBg,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                            .testTag("btn_scripture_nav_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = if (isDark) 0.25f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(scriptureType.iconEmoji, fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) scriptureType.titleBn else scriptureType.titleEn,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 2
                        )
                        Text(
                            text = when (scriptureType) {
                                ScriptureType.QURAN -> "১১৪টি পূর্ণাঙ্গ সূরার তালিকা (${NumberUtils.toBengaliDigits(chapters.size)}টি প্রদর্শিত)"
                                ScriptureType.BIBLE -> "পুরাতন ও নতুন নিয়মের পুস্তকসমূহ (${NumberUtils.toBengaliDigits(chapters.size)}টি)"
                                ScriptureType.TORAH -> "তাওরাতের প্রধান ৫টি খণ্ড ও পবিত্র বিধানাবলী"
                                ScriptureType.ZABUR -> "দাউদ (আ.)-এর গীতসংহিতা ও প্রার্থনাসমূহ"
                                ScriptureType.TALMUD -> "মিশনা ও নীতিশিক্ষার প্রধান অধ্যায়সমূহ"
                                ScriptureType.BEDH -> "বেদ, উপনিষদ ও শ্রীমদ্ভগবদ্গীতা"
                                ScriptureType.INJEEL -> "পবিত্র ইঞ্জিল শরীফের সুসংবাদ ও শিক্ষা"
                                ScriptureType.TRIPITAKA -> "ত্রিপিটকের সূত্র, বিনয় ও অভিধর্ম"
                                ScriptureType.MAHABHARATA -> "মহাভারতের ১৮টি পর্ব ও শ্রীমদ্ভগবদ্গীতা"
                            },
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 2
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scripture_search_field"),
                    placeholder = {
                        Text(
                            text = when (scriptureType) {
                                ScriptureType.QURAN -> "সূরা খুঁজুন (নাম বা নম্বর লিখুন, যেমন: ফাতিহা, ৩৬)..."
                                ScriptureType.INJEEL -> "ইঞ্জিলের খণ্ড, পত্র বা পদ খুঁজুন (যেমন: মথি, রোমীয়, প্রেম)..."
                                ScriptureType.TORAH -> "তাওরাতের খণ্ড বা পদ খুঁজুন (যেমন: আদিপুস্তক, দশ আজ্ঞা, শ্যমা)..."
                                ScriptureType.ZABUR -> "মজমূর বা গীত খুঁজুন (যেমন: ২৩, ৯১, ১০৩)..."
                                ScriptureType.BEDH -> "বেদসংহিতা, সূক্ত বা মন্ত্র খুঁজুন (যেমন: নাসদীয়, গায়ত্রী)..."
                                ScriptureType.TRIPITAKA -> "পিটক, সূত্র বা গাথা খুঁজুন (যেমন: ধম্মপদ, মেত্ত সুত্ত)..."
                                else -> "অধ্যায় বা বিষয় খুঁজুন..."
                            },
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.cardBg,
                        unfocusedContainerColor = colors.cardBg,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    )
                )

                // Filter chips for Quran (Makki / Madani / All)
                if (scriptureType == ScriptureType.QURAN) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterCategory == "all",
                            onClick = { onFilterChange("all") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(if (isBn) "সকল সূরা (১১৪)" else "All Surahs (114)", fontSize = 12.sp, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "makki",
                            onClick = { onFilterChange("makki") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(if (isBn) "মাক্কী সূরা (৮৬)" else "Makki (86)", fontSize = 12.sp, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "madani",
                            onClick = { onFilterChange("madani") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text(if (isBn) "মাদানী সূরা (২৮)" else "Madani (28)", fontSize = 12.sp, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                    }
                } else if (scriptureType == ScriptureType.BIBLE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterCategory == "all",
                            onClick = { onFilterChange("all") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text("সকল পুস্তক (৬৬)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "old_testament",
                            onClick = { onFilterChange("old_testament") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text("পুরাতন নিয়ম (৩৯)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "new_testament",
                            onClick = { onFilterChange("new_testament") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text("নতুন নিয়ম (২৭)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "gospels",
                            onClick = { onFilterChange("gospels") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text("সুসমাচার (৪)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                        FilterChip(
                            selected = filterCategory == "epistles",
                            onClick = { onFilterChange("epistles") },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = { Text("পৌলীয় ও সাধারণ পত্র (২১)", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // List of Chapters / Surahs
        if (chapters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", fontSize = 40.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isBn) "কোনো ফলাফল পাওয়া যায়নি" else "No results found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "'$searchQuery' দিয়ে কোনো অধ্যায় মেলেনি। অন্য শব্দ লিখে চেষ্টা করুন।",
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                // Extra bottom padding while the floating audio bar is
                // visible so it never covers/blocks the last chapters.
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = if (audioState?.surahNumber != null) 140.dp else 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    val isPlayingThis = audioState?.surahNumber == chapter.chapterNumber && (audioState?.isPlaying == true)
                    val isLoadingThis = audioState?.surahNumber == chapter.chapterNumber && (audioState?.isLoading == true)
                    ChapterListItemCard(
                        scriptureType = scriptureType,
                        chapter = chapter,
                        onPlayAudio = if (scriptureType == ScriptureType.QURAN && onPlaySurahAudio != null) {
                            { onPlaySurahAudio(chapter.chapterNumber, chapter.nameBn) }
                        } else null,
                        isPlayingAudio = isPlayingThis,
                        isLoadingAudio = isLoadingThis,
                        onClick = { onSelectChapter(chapter) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterListItemCard(
    scriptureType: ScriptureType,
    chapter: ScriptureChapter,
    onPlayAudio: (() -> Unit)? = null,
    isPlayingAudio: Boolean = false,
    isLoadingAudio: Boolean = false,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_item_${chapter.id}"),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chapter Number Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primary.copy(alpha = if (isDark) 0.25f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = NumberUtils.toBengaliDigits(chapter.chapterNumber),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Title & Info (Bengali only in index as requested)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = chapter.nameBn,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    lineHeight = 21.sp,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (chapter.classificationBn.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (chapter.classificationBn.contains("মাক্কী"))
                                colors.accentPale
                            else if (chapter.classificationBn.contains("মাদানী"))
                                colors.primaryPillBg
                            else
                                colors.screenBg
                        ) {
                            Text(
                                text = chapter.classificationBn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.primary,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (scriptureType == ScriptureType.BIBLE) {
                            "• ${NumberUtils.toBengaliDigits(chapter.verseCount)}টি অধ্যায় (${NumberUtils.toBengaliDigits(chapter.verses.size)}টি মূল অংশ)"
                        } else {
                            "• ${NumberUtils.toBengaliDigits(chapter.verseCount)} ${scriptureType.verseUnitBn}"
                        },
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        softWrap = false,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }

            // Play Audio Button if available
            if (onPlayAudio != null) {
                IconButton(
                    onClick = onPlayAudio,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isPlayingAudio) colors.primary else colors.screenBg)
                ) {
                    if (isLoadingAudio) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = colors.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play Audio",
                            tint = if (isPlayingAudio) colors.onPrimary else colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            // Arrow on right
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Read",
                tint = colors.textSecondary.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Screen 2: Full Chapter / Surah Reader
 * Shows verses, header, bismillah banner, copy actions.
 */
@Composable
private fun ScriptureChapterDetailView(
    scriptureType: ScriptureType,
    chapter: ScriptureChapter,
    audioState: QuranAudioState? = null,
    onPlayAudio: (() -> Unit)? = null,
    onBack: () -> Unit,
    onCopyAll: () -> Unit,
    onCopyVerse: (ScriptureVerse) -> Unit
) {
    val colors = rememberAppColors()
    val isDark = colors.isDark

    Column(modifier = Modifier.fillMaxSize()) {
        // Reader Top Bar
        Surface(
            color = colors.screenBg,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                            .testTag("btn_back_to_chapter_list")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to List",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.padding(end = 6.dp)) {
                        Text(
                            text = if (chapter.nameOriginal.isNotBlank()) "${chapter.nameBn} (${chapter.nameOriginal})" else chapter.nameBn,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 2,
                            lineHeight = 22.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${scriptureType.titleBn} • ${chapter.classificationBn}",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 2
                        )
                    }
                }

                // Copy Full Chapter Button
                Button(
                    onClick = onCopyAll,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy All",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("কপি", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Verses Scrollable List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            // Extra bottom padding while the floating audio bar is visible
            // so it never covers/blocks the last verses or return button.
            contentPadding = PaddingValues(
                top = 10.dp,
                bottom = if (audioState?.surahNumber != null) 140.dp else 6.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Surah Audio Header Banner
            if (scriptureType == ScriptureType.QURAN && audioState != null && onPlayAudio != null) {
                item {
                    SurahAudioHeaderBanner(
                        surahNumber = chapter.chapterNumber,
                        surahName = chapter.nameBn,
                        audioState = audioState,
                        onPlay = onPlayAudio
                    )
                }
            }

            // Chapter Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = chapter.nameEn,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.primary.copy(alpha = if (colors.isDark) 0.25f else 0.12f)
                            ) {
                                Text(
                                    text = "${NumberUtils.toBengaliDigits(chapter.verseCount)} ${scriptureType.verseUnitBn}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = chapter.summaryBn,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Bismillah Banner (if required)
            if (chapter.bismillahRequired) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.accentPale,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "বিসমিল্লাহির রাহমানির রাহীম",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে শুরু করছি",
                                fontSize = 12.sp,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Verses List
            items(chapter.verses) { verse ->
                VerseDetailCard(
                    scriptureType = scriptureType,
                    verse = verse,
                    onCopy = { onCopyVerse(verse) }
                )
            }

            // Bottom Navigation Return Button
            item {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("সূচি বা অধ্যায় তালিকায় ফিরে যান", fontSize = 13.5.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun VerseDetailCard(
    scriptureType: ScriptureType,
    verse: ScriptureVerse,
    onCopy: () -> Unit
) {
    val colors = rememberAppColors()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Verse Header: Reference & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.primary.copy(alpha = if (colors.isDark) 0.25f else 0.12f)
                ) {
                    Text(
                        text = verse.reference,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Button(
                    onClick = onCopy,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কপি", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Primary Text (Arabic / Hebrew / Sanskrit)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.screenBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (scriptureType) {
                            ScriptureType.QURAN -> "القرآن الكريم (الأصل)"
                            ScriptureType.BIBLE, ScriptureType.TORAH, ScriptureType.TALMUD -> "עִבְרִית (Hebrew Original)"
                            ScriptureType.ZABUR -> "زبور / עִבְרִית"
                            ScriptureType.BEDH -> "संस्कृतम् (Vedic Sanskrit)"
                            ScriptureType.MAHABHARATA -> "संस्कृतम् (Sanskrit Original)"
                            ScriptureType.INJEEL -> "Ελληνικά / ܐܪܡܝܐ (Original Text)"
                            ScriptureType.TRIPITAKA -> "पाळि (Pali Canon)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Text(
                        text = verse.textPrimary,
                        fontSize = if (scriptureType == ScriptureType.QURAN) 20.sp else 16.5.sp,
                        lineHeight = if (scriptureType == ScriptureType.QURAN) 34.sp else 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        softWrap = true,
                        textAlign = if (scriptureType == ScriptureType.QURAN || scriptureType == ScriptureType.BIBLE || scriptureType == ScriptureType.TORAH || scriptureType == ScriptureType.TALMUD || scriptureType == ScriptureType.ZABUR) TextAlign.End else TextAlign.Start
                    )
                }
            }

            // Phonetic Pronunciation if available
            if (verse.textPhonetic != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.screenBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "উচ্চারণ:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = verse.textPhonetic,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.textSecondary,
                            softWrap = true
                        )
                    }
                }
            }

            // Secondary Script if available
            if (verse.textSecondary != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.headerBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "العربية (Arabic Translation):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = verse.textSecondary,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = colors.textPrimary,
                            softWrap = true,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            // Bangla Translation
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "বাংলা অনুবাদ:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Text(
                    text = verse.textBangla,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = colors.textPrimary,
                    softWrap = true
                )
            }

            // English Translation
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "English Translation:",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary
                )
                Text(
                    text = verse.textEnglish,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary,
                    softWrap = true
                )
            }
        }
    }
}
