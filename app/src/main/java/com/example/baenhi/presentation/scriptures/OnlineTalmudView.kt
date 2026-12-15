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
fun OnlineTalmudView(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = rememberAppColors()
    val isDark = colors.isDark

    var selectedTractate by remember { mutableStateOf(OnlineTalmudRepository.tractates.first()) }
    var passages by remember { mutableStateOf<List<TalmudPassage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTractate) {
        isLoading = true
        try {
            passages = OnlineTalmudRepository.getPassages(context, selectedTractate.id)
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
            .testTag("online_talmud_view")
    ) {
        // Header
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
                        Text("📜", fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পবিত্র তালমুদ (The Talmud Bavli)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${selectedTractate.nameBn} (${selectedTractate.nameHebrew})",
                            fontSize = 12.sp,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val fullText = buildString {
                                appendLine("══════════════════════════════════")
                                appendLine("পবিত্র তালমুদ: ${selectedTractate.nameBn} (${selectedTractate.nameHebrew})")
                                appendLine("${selectedTractate.orderBn} • ${selectedTractate.nameEn}")
                                appendLine("সারসংক্ষেপ: ${selectedTractate.summaryBn}")
                                appendLine("══════════════════════════════════")
                                passages.forEach { p ->
                                    appendLine("[${p.reference}]")
                                    appendLine("মূল পাঠ: ${p.textAramaicHebrew}")
                                    appendLine("বাংলা ব্যাখ্যা: ${p.textBangla}")
                                    appendLine("English: ${p.textEnglish}")
                                    appendLine("──────────────────────────────")
                                }
                            }
                            val clip = ClipData.newPlainText(selectedTractate.nameBn, fullText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "${selectedTractate.nameBn} কপি করা হয়েছে! 📋", Toast.LENGTH_SHORT).show()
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

                // Tractates Selector
                Text(
                    text = "তালমুদের প্রধান অধ্যায় ও ত্রাকতাত (Tractates of Babylonian Talmud):",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(OnlineTalmudRepository.tractates) { t ->
                        val isSel = selectedTractate.id == t.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) colors.primary else colors.cardBg,
                            modifier = Modifier.clickable {
                                selectedTractate = t
                            }
                        ) {
                            Text(
                                text = "${t.nameBn.split(' ')[0]} (${t.nameHebrew})",
                                fontSize = 12.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Palette.OnPrimary else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Passages
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.primary)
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
                                text = selectedTractate.nameBn,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${selectedTractate.orderBn} • ${selectedTractate.nameEn}",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = selectedTractate.summaryBn,
                                fontSize = 13.sp,
                                color = colors.textPrimary,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                items(passages) { p ->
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
                                        text = p.reference,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText(p.reference, "${p.reference}\n${p.textAramaicHebrew}\n${p.textBangla}\n${p.textEnglish}")
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "${p.reference} কপি হয়েছে! 📋", Toast.LENGTH_SHORT).show()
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

                            // Aramaic/Hebrew text
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) Palette.DarkSurface200 else Palette.Neutral50,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "মূল আরামাইক ও হিব্রু পাঠ (Aramaic/Hebrew Original):",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = p.textAramaicHebrew,
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.End,
                                        softWrap = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Bangla explanation
                            Column {
                                Text(
                                    text = "বাংলা মর্মার্থ ও ব্যাখ্যা:",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = p.textBangla,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = colors.textPrimary,
                                    softWrap = true
                                )
                            }

                            // English translation
                            Column {
                                Text(
                                    text = "English (William Davidson Talmud):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = p.textEnglish,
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
