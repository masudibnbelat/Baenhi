package com.example.baenhi.presentation.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.baenhi.R
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.DialogActions

@Composable
fun EventDialog(
    initialEvent: EventEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, time: String) -> Unit
) {
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var description by remember { mutableStateOf(initialEvent?.description ?: "") }
    var timeString by remember { mutableStateOf(initialEvent?.timeString ?: "") }
    var isTitleError by remember { mutableStateOf(false) }

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (initialEvent == null) stringResource(R.string.add_event) else stringResource(R.string.edit_event),
        style = AppDialogStyle.Centered,
        testTag = "event_dialog",
        footer = {
            DialogActions(
                closeText = stringResource(R.string.cancel),
                primaryText = stringResource(R.string.save),
                onClose = onDismiss,
                onPrimary = {
                    if (title.isBlank()) {
                        isTitleError = true
                    } else {
                        onSave(title.trim(), description.trim(), timeString.trim())
                    }
                }
            )
        }
    ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text(stringResource(R.string.event_title)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Title, contentDescription = null)
                    },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) Text("Title cannot be empty")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_event_title")
                )

                OutlinedTextField(
                    value = timeString,
                    onValueChange = { timeString = it },
                    label = { Text(stringResource(R.string.event_time)) },
                    placeholder = { Text("e.g. 10:30 AM") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.AccessTime, contentDescription = null)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_event_time")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.event_description)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Description, contentDescription = null)
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_event_description")
                )
            }
    }
}
