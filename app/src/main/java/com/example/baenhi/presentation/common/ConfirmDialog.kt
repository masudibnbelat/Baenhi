package com.example.baenhi.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.baenhi.ui.theme.rememberAppColors

/**
 * Standard confirmation modal used by every destructive action (clear history, delete event,
 * reset tape). Replaces ad-hoc `AlertDialog` usages with the shared [AppDialog] shell.
 */
@Composable
fun ConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
    confirmTestTag: String? = null
) {
    val colors = rememberAppColors()
    AppDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
        style = AppDialogStyle.Alert,
        testTag = "confirm_dialog"
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Spacer(Modifier.width(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text(dismissText) }
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .then(if (confirmTestTag != null) Modifier.testTag(confirmTestTag) else Modifier),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (destructive) colors.fridayColor else colors.primary,
                    // Destructive stays semantic red with white text;
                    // otherwise text follows the filled accent.
                    contentColor = if (destructive) Color.White else colors.onPrimary
                )
            ) { Text(confirmText) }
        }
    }
}

/**
 * Small text-input modal (tape note, quick labels) on the shared dialog shell.
 */
@Composable
fun TextInputDialog(
    visible: Boolean,
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = rememberAppColors()
    AppDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
        style = AppDialogStyle.Centered,
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text(dismissText) }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) { Text(confirmText) }
            }
        }
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
    }
}
