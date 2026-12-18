package com.example.baenhi.presentation.scriptures

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.ui.theme.Palette

@Composable
fun OnlineTorahView(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = rememberAppColors()
    val isDark = colors.isDark

    var selectedBook by remember { mutableStateOf(OnlineTorahRepository.books.first()) }
    var selectedChapter by remember { mutableIntStateOf(1) }
    var verses by remember { mutableStateOf<List<TorahVerse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(selectedBook, selectedChapter) {
        isLoading = true
        try {
            verses = OnlineTorahRepository.getChapter(selectedBook, selectedChapter)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp)
            .testTag("online_torah_view")
    ) {
        // Header Bar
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
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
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
                        Text("✡️", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পবিত্র তাওরাত শরিফ (The Torah)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${selectedBook.nameBn.split(' ')[0]} (${selectedBook.nameHebrew}) • অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)}",
                            fontSize = 12.sp,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Copy entire chapter
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = buildString {
                                appendLine("══════════════════════════════════")
                                appendLine("পবিত্র তাওরাত শরিফ: ${selectedBook.nameBn}")
                                appendLine("অধ্যায় ${NumberUtils.toBengaliDigits(selectedChapter)} (${selectedBook.nameHebrew})")
                                appendLine("══════════════════════════════════")
                                verses.forEach { v ->
                                    appendLine("[${v.reference}]")
                                    appendLine("עברית: ${v.textHebrew}")
                                    if (v.textBangla.isNotBlank()) appendLine("বাংলা: ${v.textBangla}")
                                                                        appendLine("English: ${v.textEnglish}")
                                    appendLine("──────────────────────────────")
                                }
                            }
                            val clip = ClipData.newPlainText("${selectedBook.nameBn} $selectedChapter", fullText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "${selectedBook.nameBn} এর ${NumberUtils.toBengaliDigits(selectedChapter)} অধ্যায় কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.cardBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // The 5 Books of Moses Tabs
                Text(
                    text = "তাওরাতের প্রধান ৫টি খণ্ড (Chumash / Five Books of Moses):",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(OnlineTorahRepository.books) { b ->
                        val isSel = selectedBook.id == b.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) colors.primary else colors.cardBg,
                            modifier = Modifier.clickable {
                                selectedBook = b
                                selectedChapter = 1
                            }
                        ) {
                            Text(
                                text = "${b.nameBn.split(' ')[0]} (${b.nameHebrew})",
                                fontSize = 12.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Palette.OnPrimary else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chapter Picker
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
                                    .size(34.dp)
                                    .clickable { selectedChapter = ch }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = NumberUtils.toBengaliDigits(ch),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) Palette.OnPrimary else colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Verses View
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
                        text = "অনলাইন তাওরাত পদ লোড হচ্ছে...",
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
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = selectedBook.nameBn,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = selectedBook.summaryBn,
                                fontSize = 12.5.sp,
                                color = colors.textPrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                items(verses) { v ->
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
                                        text = "পদ ${NumberUtils.toBengaliDigits(v.verseNumber)} (${v.reference})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText(v.reference, "${v.reference}\n${v.textHebrew}\n${v.textEnglish}")
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "${v.reference} কপি হয়েছে! 📋", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = colors.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Hebrew text
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) Palette.DarkSurface200 else Palette.Neutral50,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "মূল হিব্রু পাঠ (עִבְרִית):",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = v.textHebrew,
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.End,
                                        softWrap = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Bengali meaning
                            if (v.textBangla.isNotBlank()) {
                                Column {
                                    Text(
                                        text = "বাংলা অর্থ:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = v.textBangla,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        color = colors.textPrimary,
                                        softWrap = true
                                    )
                                }
                            }

                            // English text
                            Column {
                                Text(
                                    text = "English (JPS / KJV):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = v.textEnglish,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = colors.textSecondary,
                                    softWrap = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
