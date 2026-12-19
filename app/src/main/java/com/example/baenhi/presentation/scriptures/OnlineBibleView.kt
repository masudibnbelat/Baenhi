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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.launch

@Composable
fun OnlineBibleView(
    onBack: () -> Unit,
    initialBookId: Int = 40,
    filterBooks: ((BibleBook) -> Boolean)? = null,
    titleBn: String = "অনলাইন বাইবেল শরিফ",
    subtitleBn: String = "সকল পুস্তক ও অধ্যায় • মূল গ্রীক/হিব্রু, বাংলা ও ইংরেজি"
) {
    val context = LocalContext.current
    val colors = rememberAppColors()
    val scope = rememberCoroutineScope()

    val availableBooks = remember(filterBooks) {
        if (filterBooks != null) OnlineBibleRepository.allBooks.filter(filterBooks)
        else OnlineBibleRepository.allBooks
    }

    var selectedBook by remember(availableBooks, initialBookId) {
        mutableStateOf(availableBooks.firstOrNull { it.id == initialBookId } ?: availableBooks.first())
    }
    // Keyed by book/title so reusing this view for Bible/Injeel/Zabur
    // resets chapter, filter and picker instead of leaking prior state.
    var selectedChapter by remember(initialBookId, titleBn) { mutableIntStateOf(1) }
    var filterCategory by remember(initialBookId, titleBn) { mutableStateOf(if (filterBooks != null) "all" else "gospels") } // "all", "gospels", "new_testament", "old_testament"
    var selectedVersion by remember { mutableStateOf(BibleVersion.WEB) }
    var searchQuery by remember(initialBookId, titleBn) { mutableStateOf("") }
    var showBookPicker by remember(initialBookId, titleBn) { mutableStateOf(false) }

    // System back closes the book picker first; only then does the
    // parent SacredTextsScreen handler exit the reader. Registered
    // here (after the parent's) so LIFO dispatch picks this first,
    // and only while the picker is actually open.
    BackHandler(enabled = showBookPicker) { showBookPicker = false }

    var verses by remember { mutableStateOf<List<ParallelBibleVerse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // Fetch verses when book or chapter changes
    LaunchedEffect(selectedBook, selectedChapter) {
        isLoading = true
        try {
            verses = OnlineBibleRepository.getParallelChapter(selectedBook, selectedChapter)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    val filteredBooks = remember(availableBooks, filterCategory, searchQuery) {
        availableBooks.filter { book ->
            val matchesCategory = when (filterCategory) {
                "gospels" -> book.category.contains("সুসমাচার")
                "new_testament" -> book.testament == "নতুন নিয়ম"
                "old_testament" -> book.testament == "পুরাতন নিয়ম"
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                book.nameBn.contains(searchQuery, ignoreCase = true) ||
                        book.nameEn.contains(searchQuery, ignoreCase = true) ||
                        book.nameOriginal.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp)
            .testTag("online_bible_view")
    ) {
        // Top Bar
        Surface(
            color = colors.headerBg,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        // UI back mirrors system back: close picker first.
                        onClick = { if (showBookPicker) showBookPicker = false else onBack() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (titleBn.contains("যাবুর")) "🕊️" else "✝️", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleBn,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            softWrap = true
                        )
                        Text(
                            text = "${selectedBook.nameBn} • অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)}",
                            fontSize = 12.sp,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            softWrap = true
                        )
                    }

                    // Copy whole chapter button
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = buildString {
                                appendLine("══════════════════════════════════")
                                appendLine("পবিত্র বাইবেল: ${selectedBook.nameBn} (অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)})")
                                appendLine("${selectedBook.nameEn} • ${selectedBook.nameOriginal}")
                                appendLine("══════════════════════════════════")
                                verses.forEach { v ->
                                    appendLine("[${v.reference}]")
                                    appendLine("মূল পাঠ: ${v.textOriginal}")
                                    if (v.textBangla.isNotBlank()) appendLine("বাংলা: ${v.textBangla}")
                                                                        appendLine("English: ${v.textEnglish}")
                                    appendLine("──────────────────────────────")
                                }
                            }
                            val clip = ClipData.newPlainText("${selectedBook.nameBn} $selectedChapter", fullText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "${selectedBook.nameBn} অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)} কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Chapter",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // The 4 Holy Gospels Fast Selector (Matthew, Mark, Luke, John)
                Text(
                    text = "প্রধান চার সুসমাচার (The Four Holy Gospels):",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val gospelIds = listOf(40, 41, 42, 43)
                    gospelIds.forEach { gid ->
                        val b = OnlineBibleRepository.allBooks.first { it.id == gid }
                        val isSelected = selectedBook.id == gid
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) colors.primary else colors.cardBg,
                            modifier = Modifier.clickable {
                                selectedBook = b
                                selectedChapter = 1
                            }
                        ) {
                            Text(
                                text = "${b.nameBn.split(' ')[0]} (${b.nameEn})",
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 15.dp)
                            )
                        }
                    }

                    // All 66 Books picker button
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.cardBg,
                        modifier = Modifier.clickable { showBookPicker = !showBookPicker }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 15.dp)
                        ) {
                            Text(
                                text = "সকল ৬৬ পুস্তক ▾",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary
                            )
                        }
                    }
                }

                // If Book picker opened:
                if (showBookPicker) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            // Filter row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val filters = listOf(
                                    "gospels" to "সুসমাচার",
                                    "new_testament" to "নতুন নিয়ম (২৭)",
                                    "old_testament" to "পুরাতন নিয়ম (৩৯)",
                                    "all" to "সকল পুস্তক (৬৬)"
                                )
                                filters.forEach { (catKey, label) ->
                                    FilterChip(
                                        selected = filterCategory == catKey,
                                        onClick = { filterCategory = catKey },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.primary,
                                            selectedLabelColor = colors.onPrimary,
                                            containerColor = colors.screenBg,
                                            labelColor = colors.textPrimary
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(filteredBooks) { b ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selectedBook.id == b.id) colors.primary.copy(alpha = 0.15f) else Color.Transparent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedBook = b
                                                selectedChapter = 1
                                                showBookPicker = false
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 10.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${b.nameBn} (${b.nameEn})",
                                                fontSize = 13.sp,
                                                fontWeight = if (selectedBook.id == b.id) FontWeight.Bold else FontWeight.Normal,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "${NumberUtils.toBengaliDigits(b.chaptersCount)} অধ্যায়",
                                                fontSize = 11.5.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chapter Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "অধ্যায়:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((1..selectedBook.chaptersCount).toList()) { ch ->
                            val isSel = selectedChapter == ch
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) colors.primary else colors.cardBg,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { selectedChapter = ch },
                                shadowElevation = if (isSel) 2.dp else 0.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = NumberUtils.toBengaliDigits(ch),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) colors.onPrimary else colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Verses View List
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = colors.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "অনলাইন বাইবেল পদ লোড হচ্ছে...",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Chapter Summary Header
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${selectedBook.nameBn} (${selectedBook.nameOriginal})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${selectedBook.testament} • ${selectedBook.category} • অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)} (মোট ${NumberUtils.toBengaliDigits(verses.size)}টি পদ)",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "মূল গ্রীক/হিব্রু পাঠ, বাংলা তরজমা এবং ইংরেজি অনুবাদ সহ সম্পূর্ণ অধ্যায়।",
                                fontSize = 12.5.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                items(verses) { verse ->
                    BibleVerseCard(verse = verse)
                }
            }
        }
    }
}

@Composable
private fun BibleVerseCard(verse: ParallelBibleVerse) {
    val context = LocalContext.current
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Verse Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "পদ ${NumberUtils.toBengaliDigits(verse.verseNumber)} (${verse.reference})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val copyText = "${verse.reference}\nমূল পাঠ: ${verse.textOriginal}\nবাংলা: ${verse.textBangla}\nEnglish: ${verse.textEnglish}"
                        val clip = ClipData.newPlainText(verse.reference, copyText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "${verse.reference} কপি হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Verse",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Original Greek or Hebrew Text
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.screenBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "মূল পাঠ (Original Text - Greek/Hebrew):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = verse.textOriginal,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = colors.textPrimary,
                        softWrap = true,
                        textAlign = if (verse.textOriginal.any { it in '\u0590'..'\u05FF' }) TextAlign.End else TextAlign.Start
                    )
                }
            }

            // Bengali meaning (full online Bengali Bible)
            if (verse.textBangla.isNotBlank()) {
                Column {
                    Text(
                        text = "বাংলা অর্থ:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = verse.textBangla,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = colors.textPrimary,
                        softWrap = true
                    )
                }
            }

            // English Translation
            Column {
                Text(
                    text = "English (KJV/WEB):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = verse.textEnglish,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.textSecondary,
                    softWrap = true
                )
            }
        }
    }
}
