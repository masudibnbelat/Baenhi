package com.example.baenhi.presentation.calendar

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.R
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.notification.EventReminderScheduler
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions
import com.example.baenhi.utils.NumberUtils
import java.time.LocalTime

/**
 * Add/edit event or task (2026-12-18): real time picker instead of free
 * text, plus a reminder offset — the notification fires at the chosen
 * date+time minus the offset. No time = plain note, no notification.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventDialog(
    initialEvent: EventEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, time: String, reminderMinutesBefore: Int) -> Unit
) {
    val context = LocalContext.current
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var description by remember { mutableStateOf(initialEvent?.description ?: "") }
    var pickedTime by remember {
        mutableStateOf(initialEvent?.let { EventReminderScheduler.parseTime(it.timeString) })
    }
    var reminderMinutes by remember {
        mutableIntStateOf(initialEvent?.reminderMinutesBefore ?: 0)
    }
    var isTitleError by remember { mutableStateOf(false) }

    fun timeLabel(time: LocalTime): String {
        val period = when (time.hour) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..15 -> "দুপুর"
            in 16..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val h12 = if (time.hour % 12 == 0) 12 else time.hour % 12
        val raw = "$period $h12:${"%02d".format(time.minute)}"
        return if (isBn) NumberUtils.toBengaliDigits(raw) else raw
    }

    val reminderOptions = listOf(
        0 to if (isBn) "ঠিক সময়ে" else "At event time",
        10 to if (isBn) "১০ মিনিট আগে" else "10 min before",
        30 to if (isBn) "৩০ মিনিট আগে" else "30 min before",
        60 to if (isBn) "১ ঘণ্টা আগে" else "1 hour before",
        1440 to if (isBn) "১ দিন আগে" else "1 day before",
        -1 to if (isBn) "বন্ধ" else "Off"
    )

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (initialEvent == null) (if (isBn) "নতুন ইভেন্ট" else "Add Event") else (if (isBn) "ইভেন্ট বদলান" else "Edit Event"),
        style = AppDialogStyle.Centered,
        testTag = "event_dialog",
        footer = {
            DialogActions(
                closeText = if (isBn) "বাতিল" else "Cancel",
                primaryText = if (isBn) "সেভ করুন" else "Save",
                onClose = onDismiss,
                onPrimary = {
                    if (title.isBlank()) {
                        isTitleError = true
                    } else {
                        val timeString = pickedTime?.let { "%02d:%02d".format(it.hour, it.minute) } ?: ""
                        onSave(title.trim(), description.trim(), timeString, reminderMinutes)
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) isTitleError = false
                },
                label = { Text(if (isBn) "ইভেন্টের শিরোনাম" else "Event Title") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Title, contentDescription = null)
                },
                isError = isTitleError,
                supportingText = {
                    if (isTitleError) Text(if (isBn) "শিরোনাম লিখতে হবে" else "Title cannot be empty")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_event_title")
            )

            // Time picker button — no more free-text time.
            OutlinedButton(
                onClick = {
                    val start = pickedTime ?: LocalTime.now()
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> pickedTime = LocalTime.of(hour, minute) },
                        start.hour,
                        start.minute,
                        false
                    ).show()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("btn_event_pick_time")
            ) {
                Icon(Icons.Default.AccessTime, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    maxLines = 1, softWrap = false,
                    text = pickedTime?.let { timeLabel(it) }
                        ?: if (isBn) "🕐 সময় বেছে নিন" else "🕐 Pick a time",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (pickedTime != null) {
                TextButton(
                    onClick = { pickedTime = null },
                    modifier = Modifier.testTag("btn_event_clear_time")
                ) {
                    Text(if (isBn) "সময় মুছে ফেলুন (শুধু নোট থাকবে)" else "Clear time (note only)")
                }
            }

            // Reminder offset chips.
            Row {
                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "কখন মনে করিয়ে দেবে?" else "Remind me",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            reminderOptions.chunked(3).forEach { rowOptions ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowOptions.forEach { (minutes, label) ->
                        FilterChip(
                            selected = reminderMinutes == minutes,
                            onClick = { reminderMinutes = minutes },
                            label = {
                                Text(label, fontSize = 13.sp, maxLines = 1, softWrap = false)
                            },
                            enabled = pickedTime != null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Text(
                text = when {
                    pickedTime == null ->
                        if (isBn) "সময় না দিলে এটা শুধু নোট থাকবে, notification আসবে না।"
                        else "Without a time this stays a note — no notification."
                    reminderMinutes < 0 ->
                        if (isBn) "Reminder বন্ধ — notification আসবে না।"
                        else "Reminder off — no notification."
                    else ->
                        if (isBn) "🔔 ওই তারিখে ${timeLabel(pickedTime!!)}-এর ${reminderOptions.first { it.first == reminderMinutes }.second} notification আসবে।"
                        else "🔔 You will be notified ${reminderOptions.first { it.first == reminderMinutes }.second.lowercase()} ${timeLabel(pickedTime!!)} on that date."
                },
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(if (isBn) "বিবরণ (ঐচ্ছিক)" else "Description (optional)") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null)
                },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("input_event_description")
            )
        }
    }
}
