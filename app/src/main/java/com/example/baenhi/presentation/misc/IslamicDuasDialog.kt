package com.example.baenhi.presentation.misc

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.domain.islamic.AsmaulHusnaItem
import com.example.baenhi.domain.islamic.AsmaulHusnaRepository
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.islamic.IslamicDua
import com.example.baenhi.domain.islamic.IslamicDuasRepository
import com.example.baenhi.domain.islamic.PrayerNiyatItem
import com.example.baenhi.domain.islamic.PrayerNiyatsRepository
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.Palette

enum class IslamicSectionTab {
    DUAS,          // দোয়া ভাণ্ডার
    ASMAUL_HUSNA,  // আল্লাহর ৯৯টি নাম
    NIYATS         // সকল নামাজের নিয়ত
}

@Composable
fun IslamicDuasDialog(
    initialTab: IslamicSectionTab = IslamicSectionTab.DUAS,
    onDismissRequest: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    val currentTab = initialTab
    var searchQuery by remember { mutableStateOf("") }
    var selectedNiyatId by remember { mutableStateOf<String?>(null) }
    var selectedDuaId by remember { mutableStateOf<String?>(null) }
    var niyatCategoryFilter by remember { mutableStateOf("সব") }

    fun copyToClipboard(title: String, textToCopy: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(title, textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, if (isBn) "$title কপি করা হয়েছে" else "$title copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.screenBg)
                .statusBarsPadding(),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("islamic_duas_dialog")
            ) {
                // Top App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentTab == IslamicSectionTab.NIYATS && selectedNiyatId != null) {
                                selectedNiyatId = null
                            } else if (currentTab == IslamicSectionTab.DUAS && selectedDuaId != null) {
                                selectedDuaId = null
                            } else {
                                onDismissRequest()
                            }
                        },
                        modifier = Modifier.testTag("btn_close_duas")
                    ) {
                        Icon(
                            imageVector = if ((currentTab == IslamicSectionTab.NIYATS && selectedNiyatId != null) ||
                                (currentTab == IslamicSectionTab.DUAS && selectedDuaId != null)
                            ) {
                                Icons.AutoMirrored.Filled.ArrowBack
                            } else {
                                Icons.Default.Close
                            },
                            contentDescription = "Back or Close",
                            tint = colors.textPrimary
                        )
                    }

                    Text(
                        text = when {
                            currentTab == IslamicSectionTab.NIYATS && selectedNiyatId != null -> if (isBn) "নামাজের নিয়ত ও বিবরণ" else "Prayer Intention & Details"
                            currentTab == IslamicSectionTab.NIYATS -> if (isBn) "সকল নামাজের নিয়ত" else "All Prayer Intentions"
                            currentTab == IslamicSectionTab.DUAS && selectedDuaId != null -> if (isBn) "দোয়ার বিস্তারিত বিবরণ" else "Dua Details"
                            currentTab == IslamicSectionTab.DUAS -> if (isBn) "দোয়া ভাণ্ডার ও আমল" else "Dua Collection"
                            else -> if (isBn) "আসমাউল হুসনা (৯৯ নাম)" else "Asmaul Husna (99 Names)"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Right action: Close button if currently in detail view, or balanced spacer
                    if ((currentTab == IslamicSectionTab.NIYATS && selectedNiyatId != null) ||
                        (currentTab == IslamicSectionTab.DUAS && selectedDuaId != null)
                    ) {
                        IconButton(onClick = onDismissRequest) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = colors.textSecondary
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }

                HorizontalDivider(color = colors.divider, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(4.dp))

                // Main Content
                when (currentTab) {
                        // 1. সকল নামাজের নিয়ত (List of prayer names -> Click to open Niyat + details)
                        IslamicSectionTab.NIYATS -> {
                            val allNiyats = PrayerNiyatsRepository.niyats
                            val selectedNiyat = allNiyats.find { it.id == selectedNiyatId }

                            if (selectedNiyat != null) {
                                // DETAIL VIEW of Selected Prayer
                                PrayerNiyatDetailView(
                                    niyat = selectedNiyat,
                                    allNiyats = allNiyats,
                                    onBackToList = { selectedNiyatId = null },
                                    onSelectPrayer = { newId -> selectedNiyatId = newId },
                                    onCopy = {
                                        val prayerTitle = if (isBn) selectedNiyat.prayerNameBn else selectedNiyat.prayerNameEn
                                        val rakatLabel = if (isBn) selectedNiyat.rakatDescBn else selectedNiyat.prayerNameEn
                                        val copyText = buildString {
                                            append("$prayerTitle ($rakatLabel)\n\n")
                                            append(if (isBn) "[আরবি নিয়ত]\n" else "[Arabic Intention]\n").append("${selectedNiyat.arabic}\n\n")
                                            if (isBn) {
                                                append("[বাংলা উচ্চারণ]\n${selectedNiyat.banglaPronunciation}\n\n")
                                                append("[বাংলা অর্থ]\n${selectedNiyat.banglaMeaning}\n\n")
                                            }
                                            append("[English Meaning]\n${selectedNiyat.englishMeaning}\n\n")
                                            if (selectedNiyat.detailsBn.isNotBlank()) {
                                                append(if (isBn) "[নিয়ম ও ফজিলত]\n${selectedNiyat.detailsBn}" else "[Rules & Virtues]\n${selectedNiyat.detailsBn}")
                                            }
                                        }
                                        copyToClipboard(prayerTitle, copyText)
                                    }
                                )
                            } else {
                                // LIST VIEW of Prayer Names
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Search Bar
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = if (isBn) "নামাজের নাম দিয়ে খুঁজুন (যেমন: ফজর, আসর, বিতর)..." else "Search prayer by name (e.g. Fajr, Asr)...",
                                                fontSize = 13.5.sp,
                                                color = colors.textSecondary
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = colors.textSecondary
                                            )
                                        },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { searchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Clear",
                                                        tint = colors.textSecondary
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = greenColor,
                                            unfocusedBorderColor = colors.divider,
                                            focusedContainerColor = colors.cardBg,
                                            unfocusedContainerColor = colors.cardBg
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    )

                                    // Category Filter Chips
                                    val catList = listOf(
                                        "সব" to (if (isBn) "সব" else "All"),
                                        "ফরজ" to (if (isBn) "ফরজ" else "Fard"),
                                        "সুন্নত" to (if (isBn) "সুন্নত" else "Sunnah"),
                                        "ওয়াজিব" to (if (isBn) "ওয়াজিব" else "Wajib"),
                                        "নফল" to (if (isBn) "নফল" else "Nafl")
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        catList.forEach { (catKey, catLabel) ->
                                            val isCatSelected = niyatCategoryFilter == catKey
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isCatSelected) greenColor.copy(alpha = 0.15f) else colors.cardBg,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isCatSelected) greenColor else colors.divider
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { niyatCategoryFilter = catKey }
                                            ) {
                                                Text(
                                                    text = catLabel,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isCatSelected) greenColor else colors.textPrimary,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    val filteredNiyats = remember(searchQuery, niyatCategoryFilter) {
                                        allNiyats.filter { item ->
                                            val matchesCat = when (niyatCategoryFilter) {
                                                "সব" -> true
                                                else -> item.categoryBn.contains(niyatCategoryFilter)
                                            }
                                            val matchesSearch = if (searchQuery.isBlank()) true else {
                                                item.prayerNameBn.contains(searchQuery, ignoreCase = true) ||
                                                        item.prayerNameEn.contains(searchQuery, ignoreCase = true) ||
                                                        item.rakatDescBn.contains(searchQuery, ignoreCase = true)
                                            }
                                            matchesCat && matchesSearch
                                        }
                                    }

                                    // List of Prayer Names
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        item {
                                            Text(
                                                text = if (isBn) "যে নামাজের নিয়ত ও নিয়ম জানতে চান ক্লিক করুন:" else "Tap a prayer to view intentions and rules:",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textSecondary,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }

                                        items(filteredNiyats, key = { it.id }) { item ->
                                            PrayerNameCardItem(
                                                item = item,
                                                onClick = { selectedNiyatId = item.id }
                                            )
                                        }

                                        if (filteredNiyats.isEmpty()) {
                                            item {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 32.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isBn) "কোনো নামাজ খুঁজে পাওয়া যায়নি" else "No prayers found",
                                                        fontSize = 14.sp,
                                                        color = colors.textSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. দোয়া সমূহ (List of Dua titles -> Click to open Dua details)
                        IslamicSectionTab.DUAS -> {
                            val allDuas = IslamicDuasRepository.duas
                            val selectedDua = allDuas.find { it.id == selectedDuaId }

                            if (selectedDua != null) {
                                // DETAIL VIEW of Selected Dua
                                DuaDetailView(
                                    dua = selectedDua,
                                    allDuas = allDuas,
                                    onBackToList = { selectedDuaId = null },
                                    onSelectDua = { newId -> selectedDuaId = newId },
                                    onCopy = {
                                        val dTitle = if (isBn) selectedDua.titleBn else selectedDua.titleEn
                                        val fullText = buildString {
                                            append("$dTitle\n\n")
                                            append(if (isBn) "[আরবি]\n" else "[Arabic]\n").append("${selectedDua.arabic}\n\n")
                                            if (isBn) {
                                                append("[বাংলা উচ্চারণ]\n${selectedDua.banglaPronunciation}\n\n")
                                                append("[বাংলা অর্থ]\n${selectedDua.banglaMeaning}\n\n")
                                            }
                                            append("[English Meaning]\n${selectedDua.englishMeaning}\n\n")
                                            append("${if (isBn) "সূত্র" else "Reference"}: ${selectedDua.reference}")
                                        }
                                        copyToClipboard(dTitle, fullText)
                                    }
                                )
                            } else {
                                // LIST VIEW of Dua Titles
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Search Bar
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = if (isBn) "দোয়া বা ফজিলত খুঁজুন..." else "Search duas...",
                                                fontSize = 13.5.sp,
                                                color = colors.textSecondary
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = colors.textSecondary
                                            )
                                        },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { searchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Clear",
                                                        tint = colors.textSecondary
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = greenColor,
                                            unfocusedBorderColor = colors.divider,
                                            focusedContainerColor = colors.cardBg,
                                            unfocusedContainerColor = colors.cardBg
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    )

                                    val filteredDuas = remember(searchQuery) {
                                        if (searchQuery.isBlank()) allDuas
                                        else allDuas.filter {
                                            it.titleBn.contains(searchQuery, ignoreCase = true) ||
                                                    it.titleEn.contains(searchQuery, ignoreCase = true) ||
                                                    it.banglaPronunciation.contains(searchQuery, ignoreCase = true) ||
                                                    it.banglaMeaning.contains(searchQuery, ignoreCase = true) ||
                                                    it.reference.contains(searchQuery, ignoreCase = true)
                                        }
                                    }

                                    // List of Dua Titles
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        item {
                                            Text(
                                                text = if (isBn) "যে দোয়াটি পড়তে চান ক্লিক করে বিস্তারিত দেখুন:" else "Tap a dua to view details:",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textSecondary,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }

                                        items(filteredDuas, key = { it.id }) { dua ->
                                            DuaTitleCardItem(
                                                dua = dua,
                                                onClick = { selectedDuaId = dua.id }
                                            )
                                        }

                                        if (filteredDuas.isEmpty()) {
                                            item {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 32.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (isBn) "কোনো দোয়া খুঁজে পাওয়া যায়নি" else "No duas found",
                                                        fontSize = 14.sp,
                                                        color = colors.textSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. আসমাউল হুসনা (আল্লাহর ৯৯টি নাম)
                        IslamicSectionTab.ASMAUL_HUSNA -> {
                            val filteredNames = remember(searchQuery) {
                                if (searchQuery.isBlank()) AsmaulHusnaRepository.names
                                else AsmaulHusnaRepository.names.filter {
                                    it.transliterationBn.contains(searchQuery, ignoreCase = true) ||
                                            it.meaningBn.contains(searchQuery, ignoreCase = true) ||
                                            it.transliterationEn.contains(searchQuery, ignoreCase = true) ||
                                            it.meaningEn.contains(searchQuery, ignoreCase = true) ||
                                            it.arabic.contains(searchQuery)
                                }
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = if (isBn) "আল্লাহর নাম খুঁজুন (যেমন: রহমান, রহিম)..." else "Search Allah's 99 names...",
                                            fontSize = 13.5.sp,
                                            color = colors.textSecondary
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = colors.textSecondary
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Clear",
                                                    tint = colors.textSecondary
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = greenColor,
                                        unfocusedBorderColor = colors.divider,
                                        focusedContainerColor = colors.cardBg,
                                        unfocusedContainerColor = colors.cardBg
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                )

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(filteredNames, key = { it.id }) { item ->
                                        AsmaulHusnaCardItem(
                                            item = item,
                                            onCopy = {
                                                val tName = if (isBn) item.transliterationBn else item.transliterationEn
                                                val mName = if (isBn) item.meaningBn else item.meaningEn
                                                val numStr = if (isBn) item.id.toString().toBnDigits() else item.id.toString()
                                                val text = "$numStr. $tName (${item.arabic}) - $mName"
                                                copyToClipboard(tName, text)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

// ---------------------------------------------------------
// PRAYER NAME LIST ITEM (Click to view full details)
// ---------------------------------------------------------
@Composable
private fun PrayerNameCardItem(
    item: PrayerNiyatItem,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    val categoryLabel = if (isBn) item.categoryBn else when (item.categoryBn) {
        "ফরজ" -> "Fard"
        "সুন্নত" -> "Sunnah"
        "ওয়াজিব" -> "Wajib"
        else -> "Nafl"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (item.categoryBn) {
                    "ফরজ" -> Palette.Emerald500.copy(alpha = 0.15f)
                    "সুন্নত" -> Palette.SkySea.copy(alpha = 0.15f)
                    "ওয়াজিব" -> Palette.SunPeach.copy(alpha = 0.15f)
                    else -> Palette.SkySea.copy(alpha = 0.15f)
                },
                border = BorderStroke(
                    1.dp,
                    when (item.categoryBn) {
                        "ফরজ" -> Palette.Emerald500.copy(alpha = 0.35f)
                        "সুন্নত" -> Palette.SkySea.copy(alpha = 0.35f)
                        "ওয়াজিব" -> Palette.SunPeach.copy(alpha = 0.35f)
                        else -> Palette.SkySea.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier.widthIn(min = 44.dp)
            ) {
                Text(
                    text = categoryLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (item.categoryBn) {
                        "ফরজ" -> Palette.Emerald500
                        "সুন্নত" -> Palette.SkySea
                        "ওয়াজিব" -> Palette.SunPeach
                        else -> Palette.SkySea
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Prayer Name & Rakats
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) item.prayerNameBn else item.prayerNameEn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isBn) "${item.rakatDescBn} • ${item.prayerNameEn}" else "${item.prayerNameEn} • $categoryLabel",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View Details",
                tint = greenColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------------------------------------------------------
// PRAYER NIYAT DETAIL VIEW
// ---------------------------------------------------------
@Composable
private fun PrayerNiyatDetailView(
    niyat: PrayerNiyatItem,
    allNiyats: List<PrayerNiyatItem>,
    onBackToList: () -> Unit,
    onSelectPrayer: (String) -> Unit,
    onCopy: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val currentIndex = allNiyats.indexOfFirst { it.id == niyat.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Navigation Back Button & Copy Button Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = greenColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, greenColor.copy(alpha = 0.3f)),
                    modifier = Modifier.clickable(onClick = onBackToList)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = greenColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBn) "সকল নামাজের তালিকা" else "All Prayers",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = greenColor
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = greenColor.copy(alpha = 0.12f),
                        contentColor = greenColor
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "কপি করুন" else "Copy", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Header Title Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBn) niyat.prayerNameBn else niyat.prayerNameEn,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = greenColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, greenColor.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = if (isBn) niyat.rakatDescBn else niyat.categoryBn,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = greenColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) niyat.prayerNameEn else niyat.prayerNameBn,
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }

        // 1. Arabic Niyat Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "আরবি নিয়ত" else "Arabic Intention",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (colors.isDark) Palette.Midnight200 else Palette.Slate100
                    ) {
                        Text(
                            text = niyat.arabic,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        // 2. Bangla Pronunciation Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "বাংলা উচ্চারণ" else "Pronunciation",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = niyat.banglaPronunciation,
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // 3. Bangla Meaning Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "বাংলা অর্থ" else "Bangla Meaning",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = niyat.banglaMeaning,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // 4. English Meaning Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "English Meaning",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = niyat.englishMeaning,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // 5. Prayer Rules / Details Card
        if (niyat.detailsBn.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = greenColor.copy(alpha = 0.07f),
                    border = BorderStroke(1.dp, greenColor.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("💡", fontSize = 15.sp)
                            Text(
                                text = if (isBn) "নামাজের নিয়ম ও ফজিলত" else "Prayer Rules & Virtues",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = greenColor
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = niyat.detailsBn,
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        // Bottom Previous / Next Prayer Navigation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentIndex > 0) {
                    val prevPrayer = allNiyats[currentIndex - 1]
                    val prevName = if (isBn) prevPrayer.prayerNameBn else prevPrayer.prayerNameEn
                    OutlinedButton(
                        onClick = { onSelectPrayer(prevPrayer.id) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = prevName.take(12) + "...",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (currentIndex < allNiyats.size - 1) {
                    val nextPrayer = allNiyats[currentIndex + 1]
                    val nextName = if (isBn) nextPrayer.prayerNameBn else nextPrayer.prayerNameEn
                    OutlinedButton(
                        onClick = { onSelectPrayer(nextPrayer.id) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Text(
                            text = nextName.take(12) + "...",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// DUA TITLE LIST ITEM (Click to view full details)
// ---------------------------------------------------------
@Composable
private fun DuaTitleCardItem(
    dua: IslamicDua,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = greenColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, greenColor.copy(alpha = 0.3f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (dua.category) {
                            "quranic" -> Icons.Default.AutoStories
                            "essential" -> Icons.Default.Star
                            else -> Icons.Default.MenuBook
                        },
                        contentDescription = null,
                        tint = greenColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Reference
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) dua.titleBn else dua.titleEn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isBn) "${dua.reference} • ${dua.titleEn}" else "${dua.reference} • ${dua.titleBn}",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View Details",
                tint = greenColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------------------------------------------------------
// DUA DETAIL VIEW
// ---------------------------------------------------------
@Composable
private fun DuaDetailView(
    dua: IslamicDua,
    allDuas: List<IslamicDua>,
    onBackToList: () -> Unit,
    onSelectDua: (String) -> Unit,
    onCopy: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"
    val currentIndex = allDuas.indexOfFirst { it.id == dua.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Navigation Back Button & Copy Button Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = greenColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, greenColor.copy(alpha = 0.3f)),
                    modifier = Modifier.clickable(onClick = onBackToList)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = greenColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBn) "সকল দোয়ার তালিকা" else "All Duas",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = greenColor
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = greenColor.copy(alpha = 0.12f),
                        contentColor = greenColor
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "কপি করুন" else "Copy", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Header Title Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) dua.titleBn else dua.titleEn,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) dua.titleEn else dua.titleBn,
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = greenColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, greenColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${if (isBn) "সূত্র" else "Reference"}: ${dua.reference}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = greenColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Arabic Dua Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "আরবি দোয়া" else "Arabic Dua",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (colors.isDark) Palette.Midnight200 else Palette.Slate100
                    ) {
                        Text(
                            text = dua.arabic,
                            fontSize = 21.sp,
                            lineHeight = 35.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        // Bangla Pronunciation Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "বাংলা উচ্চারণ" else "Pronunciation",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dua.banglaPronunciation,
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // Bangla Meaning Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "বাংলা অর্থ" else "Bangla Meaning",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dua.banglaMeaning,
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // English Meaning Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "English Meaning",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dua.englishMeaning,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // Bottom Previous / Next Dua Navigation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentIndex > 0) {
                    val prevDua = allDuas[currentIndex - 1]
                    val prevTitle = if (isBn) prevDua.titleBn else prevDua.titleEn
                    OutlinedButton(
                        onClick = { onSelectDua(prevDua.id) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = prevTitle.take(12) + "...",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (currentIndex < allDuas.size - 1) {
                    val nextDua = allDuas[currentIndex + 1]
                    val nextTitle = if (isBn) nextDua.titleBn else nextDua.titleEn
                    OutlinedButton(
                        onClick = { onSelectDua(nextDua.id) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Text(
                            text = nextTitle.take(12) + "...",
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// ASMAUL HUSNA CARD ITEM
// ---------------------------------------------------------
@Composable
private fun AsmaulHusnaCardItem(
    item: AsmaulHusnaItem,
    onCopy: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Index Number
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = greenColor.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isBn) item.id.toString().toBnDigits() else item.id.toString(),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Name & Meanings
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isBn) item.transliterationBn else item.transliterationEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) "(${item.transliterationEn})" else "(${item.transliterationBn})",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isBn) item.meaningBn else item.meaningEn,
                    fontSize = 13.sp,
                    color = greenColor
                )
                Text(
                    text = if (isBn) item.meaningEn else item.meaningBn,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Arabic Calligraphy
            Text(
                text = item.arabic,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            // Copy button
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

