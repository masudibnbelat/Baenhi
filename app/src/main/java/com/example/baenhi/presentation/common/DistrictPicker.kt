package com.example.baenhi.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.rememberAppColors

/**
 * Shared 64-district picker used by both Home and Settings.
 * Rendered through the common [AppDialog] shell for a consistent modal look.
 */
@Composable
fun DistrictPicker(
    selected: String,
    bn: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var term by rememberSaveable { mutableStateOf("") }
    val colors = rememberAppColors()
    val groups = remember(term) {
        val query = term.trim()
        BangladeshSunTithiCalculator.DISTRICTS.filter {
            query.isEmpty() || it.nameBn.contains(query) || it.nameEn.contains(query, ignoreCase = true)
        }.groupBy { it.divisionBn }
    }
    val total = remember { BangladeshSunTithiCalculator.DISTRICTS.size }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (bn) "জেলা নির্বাচন" else "Choose district",
        subtitle = if (bn) "${total}টি জেলার মধ্যে থেকে বেছে নিন" else "Pick from $total districts",
        badge = if (bn) "📍 অবস্থান" else "📍 Location",
        headerActions = {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = if (bn) "বন্ধ করুন" else "Close")
            }
        },
        footer = {
            TextButton(onClick = onDismiss) { Text(if (bn) "বাতিল" else "Cancel") }
        },
        testTag = "district_picker_dialog",
        // The list below scrolls on its own. A LazyColumn inside the dialog's
        // verticalScroll container throws "Vertically scrollable component was measured
        // with an infinity maximum height" and crashes the app.
        scrollable = false
    ) {
        OutlinedTextField(
            value = term,
            onValueChange = { term = it },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("district_search"),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text(if (bn) "জেলা খুঁজুন" else "Search districts") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (term.isNotEmpty()) IconButton(onClick = { term = "" }) {
                    Icon(Icons.Filled.Close, contentDescription = if (bn) "মুছুন" else "Clear")
                }
            }
        )
        if (groups.isEmpty()) {
            EmptyState(
                title = if (bn) "জেলা পাওয়া যায়নি" else "No district found",
                message = if (bn) "অন্য নাম লিখে আবার চেষ্টা করুন।" else "Try a different spelling."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("district_list")
            ) {
                groups.forEach { (division, districts) ->
                    item(key = "header_$division") {
                        Text(
                            text = "$division · ${districts.size}",
                            modifier = Modifier.padding(start = 2.dp, top = 14.dp, bottom = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.green
                        )
                    }
                    items(districts, key = { it.nameEn }) { district ->
                        val isSelected = district.nameBn == selected
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppShape.small)
                                .selectable(
                                    selected = isSelected,
                                    onClick = {
                                        onSelect(district.nameBn)
                                        onDismiss()
                                    }
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = null)
                            Text(
                                text = if (bn) district.nameBn else district.nameEn,
                                modifier = Modifier.padding(start = 10.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
