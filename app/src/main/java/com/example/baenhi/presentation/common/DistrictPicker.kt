package com.example.baenhi.presentation.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.utils.NumberUtils
import kotlinx.coroutines.delay

/**
 * Shared 64-district picker used by Home, Settings and Sehri/Iftar.
 * Full screen (lots of data), modern cards, big faint location icon in
 * the background, animated rows, no bottom button — tap a district and
 * it is selected and saved (2026-12-18).
 */
@Composable
fun DistrictPicker(
    selected: String,
    bn: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    // Plain remember (not saveable): reopening the picker must start with
    // an empty search, not restore the previous session's query.
    var term by remember { mutableStateOf("") }
    val colors = rememberAppColors()
    val groups = remember(term) {
        val query = term.trim()
        BangladeshSunTithiCalculator.DISTRICTS.filter {
            query.isEmpty() || it.nameBn.contains(query) || it.nameEn.contains(query, ignoreCase = true)
        }.groupBy { it.divisionBn }
    }
    val total = remember { BangladeshSunTithiCalculator.DISTRICTS.size }
    fun num(value: Int) = if (bn) NumberUtils.toBengaliDigits(value) else value.toString()

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (bn) "জেলা নির্বাচন" else "Choose district",
        subtitle = if (bn) "${num(total)}টি জেলার মধ্যে থেকে বেছে নিন" else "Pick from $total districts",
        badge = if (bn) "📍 অবস্থান" else "📍 Location",
        style = AppDialogStyle.FullScreenPage,
        testTag = "district_picker_dialog",
        scrollable = false
    ) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            // Big faint location icon in the background
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = colors.primary.copy(alpha = 0.07f),
                modifier = Modifier
                    .size(320.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 70.dp, y = 70.dp)
            )
            Column(Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("district_search"),
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text(if (bn) "জেলা খুঁজুন" else "Search districts", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (term.isNotEmpty()) IconButton(onClick = { term = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = if (bn) "মুছুন" else "Clear")
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                if (groups.isEmpty()) {
                    EmptyState(
                        title = if (bn) "জেলা পাওয়া যায়নি" else "No district found",
                        message = if (bn) "অন্য নাম লিখে আবার চেষ্টা করুন।" else "Try a different spelling."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("district_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        groups.forEach { (division, districts) ->
                            item(key = "header_$division") {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.primaryPillBg,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                ) {
                                    Text(
                                        text = if (bn) "$division বিভাগ · ${num(districts.size)}টি"
                                               else "$division · ${districts.size}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            items(districts, key = { it.nameEn }) { district ->
                                val isSelected = district.nameBn == selected
                                DistrictRow(
                                    name = if (bn) district.nameBn else district.nameEn,
                                    subName = if (bn) district.nameEn else district.nameBn,
                                    isSelected = isSelected,
                                    onClick = {
                                        onSelect(district.nameBn)
                                        onDismiss()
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

@Composable
private fun DistrictRow(
    name: String,
    subName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(30)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "districtRow"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) colors.primaryPillBg else colors.cardBg,
        border = BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) colors.primary else colors.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 24f
            }
            .clickable { onClick() }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.primary else colors.primaryPillBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.Check else Icons.Filled.Place,
                        contentDescription = null,
                        tint = if (isSelected) colors.onPrimary else colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1, softWrap = false
                )
                Text(
                    subName,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1, softWrap = false
                )
            }
            if (isSelected) {
                Text(
                    "✓",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primary
                )
            }
        }
    }
}
