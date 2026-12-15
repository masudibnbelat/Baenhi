package com.example.baenhi.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.baenhi.R
import com.example.baenhi.domain.calendar.BanglaCalendarEngine
import com.example.baenhi.domain.calendar.HijriCalendarEngine
import com.example.baenhi.utils.NumberUtils
import java.time.LocalDate
import com.example.baenhi.presentation.common.BottomSheetDialog

@Composable
fun YearMonthPickerDialog(
    calendarMode: Int, // 0: Bangla, 1: Hijri, 2: Gregorian
    currentYear: Int,
    currentMonth: Int,
    useBengali: Boolean,
    onDismiss: () -> Unit,
    onSelectYearMonth: (year: Int, month: Int) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(currentYear) }
    var selectedMonth by remember { mutableIntStateOf(currentMonth) }

    val monthNames = when (calendarMode) {
        0 -> if (useBengali) BanglaCalendarEngine.MONTHS_BN else BanglaCalendarEngine.MONTHS_EN
        1 -> if (useBengali) HijriCalendarEngine.MONTHS_BN else HijriCalendarEngine.MONTHS_EN
        else -> if (useBengali) listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        ) else listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
    }

    val modeTitle = when (calendarMode) {
        0 -> stringResource(R.string.calendar_bangla) + " " + stringResource(R.string.bengali_era)
        1 -> stringResource(R.string.calendar_hijri) + " " + stringResource(R.string.hijri_era)
        else -> stringResource(R.string.calendar_gregorian) + " " + stringResource(R.string.gregorian_era)
    }

    BottomSheetDialog(onDismissRequest = onDismiss, heightFraction = null) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .testTag("dialog_year_month_picker")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = stringResource(R.string.year_picker),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = modeTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Year Selector Row with Fast Jump
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { selectedYear -= 10 },
                            modifier = Modifier.testTag("btn_year_sub_10")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastRewind,
                                contentDescription = "-10 Years",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { selectedYear -= 1 },
                            modifier = Modifier.testTag("btn_year_sub_1")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "-1 Year",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = NumberUtils.formatNumber(selectedYear, useBengali),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("txt_picker_selected_year")
                        )

                        IconButton(
                            onClick = { selectedYear += 1 },
                            modifier = Modifier.testTag("btn_year_add_1")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "+1 Year",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { selectedYear += 10 },
                            modifier = Modifier.testTag("btn_year_add_10")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = "+10 Years",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick preset buttons for landmark years
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val presets = when (calendarMode) {
                        0 -> listOf(1378 to "১৯৭১ (মুক্তিযুদ্ধ)", 1400 to "১৪০০ বঙ্গাব্দ", 1433 to "চলতি বছর")
                        1 -> listOf(1391 to "১৯৭১ সাল", 1400 to "১৪০০ হিজরি", 1448 to "চলতি বছর")
                        else -> listOf(1971 to "1971", 2000 to "2000", LocalDate.now().year to "চলতি বছর", 2030 to "2030")
                    }
                    presets.forEach { (yearVal, label) ->
                        AssistChip(
                            onClick = { selectedYear = yearVal },
                            label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
                            colors = if (selectedYear == yearVal) {
                                AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                AssistChipDefaults.assistChipColors()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Month Grid (3 columns x 4 rows)
                Text(
                    text = "মাস নির্বাচন করুন",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    itemsIndexed(monthNames) { index, name ->
                        val monthNum = index + 1
                        val isSelected = (monthNum == selectedMonth)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedMonth = monthNum }
                                .testTag("btn_month_pick_$monthNum")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSelectYearMonth(selectedYear, selectedMonth)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("btn_apply_year_month")
                    ) {
                        Text("প্রয়োগ করুন")
                    }
                }
            }
        }
    }
}
