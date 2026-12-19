package com.example.baenhi.presentation.caltape

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.baenhi.R
import com.example.baenhi.data.database.CaltapeEntity
import com.example.baenhi.utils.NumberUtils
import com.example.baenhi.presentation.common.ConfirmDialog
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.TextInputDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.Palette
import com.example.baenhi.ui.theme.rememberAppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaltapeScreen(
    viewModel: CaltapeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = rememberAppColors()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val useBengali = uiState.settings.bengaliNumerals

    var showClearDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteInputText by remember { mutableStateOf("") }
    
    // Tape Item Action & Editing state
    var actionSheetItem by remember { mutableStateOf<CaltapeEntity?>(null) }
    var editingItem by remember { mutableStateOf<CaltapeEntity?>(null) }
    var editOperator by remember { mutableStateOf("+") }
    var editAmountText by remember { mutableStateOf("") }
    var editNoteText by remember { mutableStateOf("") }

    // Tape Item Insert state
    var insertingAfterItem by remember { mutableStateOf<CaltapeEntity?>(null) }
    var insertOperator by remember { mutableStateOf("+") }
    var insertAmountText by remember { mutableStateOf("") }
    var insertNoteText by remember { mutableStateOf("") }

    // Auto-scroll to bottom of tape when items change
    LaunchedEffect(uiState.tapeItems.size) {
        if (uiState.tapeItems.isNotEmpty()) {
            listState.animateScrollToItem(uiState.tapeItems.size - 1)
        }
    }

    fun copyWholeCalculation() {
        val textToCopy = formatTapeAsText(uiState.tapeItems, uiState.runningTotal, useBengali)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Caltape", textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "হিসাব ক্লিপবোর্ডে কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
    }

    fun copySingleValue(value: Double) {
        val formatted = NumberUtils.formatDouble(value, uiState.settings.decimalPrecision, useBengali)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Amount", formatted))
        Toast.makeText(context, "কপি করা হয়েছে: $formatted", Toast.LENGTH_SHORT).show()
    }

    ConfirmDialog(
        visible = showClearDialog,
        title = stringResource(R.string.clear_tape),
        message = stringResource(R.string.confirm_clear_tape),
        confirmText = stringResource(R.string.clear),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            viewModel.clearTape()
            showClearDialog = false
        },
        onDismiss = { showClearDialog = false },
        confirmTestTag = "btn_confirm_clear_tape"
    )

    TextInputDialog(
        visible = showNoteDialog,
        title = "হিসাবের বিবরণ / নোট",
        value = noteInputText,
        onValueChange = { noteInputText = it },
        placeholder = "যেমন: বাজার খরচ, বাড়ি ভাড়া, বেতন...",
        confirmText = stringResource(R.string.save),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            viewModel.setNote(noteInputText.trim())
            showNoteDialog = false
            noteInputText = ""
        },
        onDismiss = { showNoteDialog = false }
    )

    // Action Bottom Sheet for a selected tape entry
    if (actionSheetItem != null) {
        val item = actionSheetItem!!
        ModalBottomSheet(
            onDismissRequest = { actionSheetItem = null },
            containerColor = colors.cardBg,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ধাপ #${NumberUtils.formatNumber(item.stepIndex, useBengali)} • ${item.operator} ${NumberUtils.formatDouble(item.operand, uiState.settings.decimalPrecision, useBengali)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    // UI close (48dp) in addition to drag/scrim/system back.
                    IconButton(
                        onClick = { actionSheetItem = null },
                        modifier = Modifier.size(48.dp).testTag("btn_close_tape_actions")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                if (item.note.isNotBlank()) {
                    Text(
                        text = "নোট: ${item.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primary
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))

                // Action 1: Edit Entry
                ListItem(
                    headlineContent = { Text("এন্ট্রি পরিবর্তন করুন (Edit Entry)") },
                    supportingContent = { Text("সংখ্যা, চিহ্ন বা নোট পরিবর্তন করুন ও পুনরায় হিসাব করুন") },
                    leadingContent = { Icon(Icons.Default.Edit, contentDescription = null, tint = colors.primary) },
                    modifier = Modifier.clickable {
                        editingItem = item
                        editOperator = item.operator
                        editAmountText = if (item.operand % 1.0 == 0.0) item.operand.toLong().toString() else item.operand.toString()
                        editNoteText = item.note
                        actionSheetItem = null
                    }
                )

                // Action 2: Insert After This
                ListItem(
                    headlineContent = { Text("মাঝখানে নতুন ধাপ যোগ করুন (Insert After)") },
                    supportingContent = { Text("এই ধাপের ঠিক পরে নতুন একটি হিসাব ঢোকান") },
                    leadingContent = { Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = colors.primary) },
                    modifier = Modifier.clickable {
                        insertingAfterItem = item
                        insertOperator = "+"
                        insertAmountText = ""
                        insertNoteText = ""
                        actionSheetItem = null
                    }
                )

                // Action 3: Copy Amount
                ListItem(
                    headlineContent = { Text("পরিমাণ কপি করুন") },
                    leadingContent = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                    modifier = Modifier.clickable {
                        copySingleValue(item.operand)
                        actionSheetItem = null
                    }
                )

                // Action 4: Delete Entry
                ListItem(
                    headlineContent = { Text("এই ধাপটি মুছে ফেলুন (Delete Step)", color = MaterialTheme.colorScheme.error) },
                    leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    modifier = Modifier.clickable {
                        viewModel.deleteItem(item)
                        Toast.makeText(context, "ধাপ #${NumberUtils.formatNumber(item.stepIndex, useBengali)} মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                        actionSheetItem = null
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Dialog: Edit Tape Entry
    if (editingItem != null) {
        val item = editingItem!!
        AppDialog(
            visible = true,
            onDismissRequest = { editingItem = null },
            title = "ধাপ #${NumberUtils.formatNumber(item.stepIndex, useBengali)} সম্পাদন",
            style = AppDialogStyle.Centered,
            footer = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(onClick = { editingItem = null }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = {
                            val parsed = NumberUtils.toEnglishDigits(editAmountText.trim()).toDoubleOrNull()?.takeIf { it.isFinite() }
                            if (parsed != null) {
                                viewModel.editTapeItem(item, editOperator, parsed, editNoteText.trim())
                                editingItem = null
                            } else {
                                Toast.makeText(context, "সঠিক সংখ্যা লিখুন", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        modifier = Modifier.weight(1f)
                    ) { Text(stringResource(R.string.save)) }
                }
            }
        ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Operator Selector
            Text("চিহ্ন নির্বাচন করুন:", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("+", "-", "×", "÷", "%").forEach { op ->
                    FilterChip(
                        selected = editOperator == op,
                        onClick = { editOperator = op },
                        label = { Text(op, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary,
                            containerColor = colors.cardBg,
                            labelColor = colors.textPrimary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = editAmountText,
                onValueChange = { editAmountText = it },
                label = { Text("পরিমাণ (Amount)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = editNoteText,
                onValueChange = { editNoteText = it },
                label = { Text("নোট / বিবরণ (ঐচ্ছিক)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        }
    }

    // Dialog: Insert Tape Entry After
    if (insertingAfterItem != null) {
        val target = insertingAfterItem!!
        AppDialog(
            visible = true,
            onDismissRequest = { insertingAfterItem = null },
            title = "ধাপ #${NumberUtils.formatNumber(target.stepIndex, useBengali)} এর পর নতুন ধাপ",
            style = AppDialogStyle.Centered,
            footer = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(onClick = { insertingAfterItem = null }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = {
                            val parsed = NumberUtils.toEnglishDigits(insertAmountText.trim()).toDoubleOrNull()?.takeIf { it.isFinite() }
                            if (parsed != null) {
                                viewModel.insertTapeItem(target.stepIndex, insertOperator, parsed, insertNoteText.trim())
                                Toast.makeText(context, "মাঝখানে নতুন ধাপ সফলভাবে যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
                                insertingAfterItem = null
                            } else {
                                Toast.makeText(context, "সঠিক সংখ্যা লিখুন", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        modifier = Modifier.weight(1f)
                    ) { Text("যোগ করুন") }
                }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("চিহ্ন নির্বাচন করুন:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("+", "-", "×", "÷", "%").forEach { op ->
                        FilterChip(
                            selected = insertOperator == op,
                            onClick = { insertOperator = op },
                            label = { Text(op, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary,
                                containerColor = colors.cardBg,
                                labelColor = colors.textPrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = insertAmountText,
                    onValueChange = { insertAmountText = it },
                    label = { Text("পরিমাণ (Amount)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = insertNoteText,
                    onValueChange = { insertNoteText = it },
                    label = { Text("নোট / বিবরণ (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Worksheet • হিসাবের বিবরণী",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Caltape ক্যালকুলেটর",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                },
                actions = {
                    // Copy Tape Button
                    IconButton(
                        onClick = { copyWholeCalculation() },
                        modifier = Modifier.testTag("btn_copy_tape")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.copy_tape),
                            tint = colors.textPrimary
                        )
                    }

                    // Share Tape
                    IconButton(
                        onClick = {
                            val tapeText = formatTapeAsText(uiState.tapeItems, uiState.runningTotal, useBengali)
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, tapeText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "হিসাব শেয়ার করুন"))
                        },
                        modifier = Modifier.testTag("btn_share_tape")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.share),
                            tint = colors.textPrimary
                        )
                    }

                    // Clear Tape
                    if (uiState.tapeItems.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("btn_clear_tape")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = stringResource(R.string.clear_tape),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.headerBg
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Upper Area: Digital Tape / Worksheet (Inspired by Image 3)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(colors.screenBg) // Worksheet background
            ) {
                if (uiState.tapeItems.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = colors.textSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "কোন হিসাব যুক্ত করা হয়নি\nনিচের কিপ্যাড দিয়ে সংখ্যা ও অপরেটর চাপুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("tape_list"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(uiState.tapeItems, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { actionSheetItem = item }
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                            ) {
                                // Operator, Amount Line and quick action button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Step Index & Operator
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "#${NumberUtils.formatNumber(item.stepIndex, useBengali)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = item.operator,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.width(30.dp)
                                        )
                                    }

                                    // Amount
                                    Text(
                                        text = NumberUtils.formatDouble(item.operand, uiState.settings.decimalPrecision, useBengali),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Options / Edit Icon
                                    IconButton(
                                        onClick = { actionSheetItem = item },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "Options",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Note line if present
                                if (item.note.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp, end = 32.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = "📝 ${item.note}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primary
                                        )
                                    }
                                }

                                // Subtotal line divider
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(
                                    color = colors.divider,
                                    thickness = 1.dp
                                )

                                // Running subtotal indicator
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp, horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "মোট (${NumberUtils.formatNumber(item.stepIndex, useBengali)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                    Text(
                                        text = NumberUtils.formatDouble(item.runningTotal, uiState.settings.decimalPrecision, useBengali),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Middle Action Ribbon (Matching Image 3)
            Surface(
                color = colors.headerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left action controls: ABC (Note), Undo, Active Note tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // ABC / Note Button
                        FilledTonalIconButton(
                            onClick = { showNoteDialog = true },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (uiState.currentNote.isNotEmpty()) colors.primaryPillBg else colors.accentPale,
                                contentColor = colors.accentDeep
                            ),
                            modifier = Modifier.size(36.dp).testTag("btn_caltape_note")
                        ) {
                            Text(
                                text = "ABC",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Undo last tape item
                        IconButton(
                            onClick = { viewModel.undoLastEntry() },
                            enabled = uiState.tapeItems.isNotEmpty(),
                            modifier = Modifier.size(36.dp).testTag("btn_caltape_undo")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (uiState.tapeItems.isNotEmpty()) colors.textPrimary else colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (uiState.currentNote.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primaryPillBg
                            ) {
                                Text(
                                    text = uiState.currentNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Right action controls: Active Display & COPY BUTTON
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Display Current Input or Grand Running Total
                        val displayValue = if (uiState.currentInput.isNotEmpty()) {
                            uiState.currentInput
                        } else {
                            NumberUtils.formatDouble(uiState.runningTotal, uiState.settings.decimalPrecision, useBengali)
                        }

                        Text(
                            text = displayValue,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontFamily = FontFamily.Monospace
                        )

                        // Dedicated Copy Button on Ribbon (Directly fulfills user request "chaile hisab copy kora jabe"!)
                        IconButton(
                            onClick = { copyWholeCalculation() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_ribbon_copy")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "হিসাব কপি করুন",
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Full Tape Calculator Keypad (Directly from Image 3!)
            Surface(
                color = colors.bottomBarBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: AC, Backspace, MR, Note
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KeypadButton(
                            text = "AC",
                            // Clear is destructive: keep semantic error red.
                            backgroundColor = Palette.ErrorRed,
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.clearInput() }
                        )
                        KeypadIconButton(
                            icon = Icons.AutoMirrored.Filled.Backspace,
                            backgroundColor = colors.cardBg,
                            iconColor = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.backspace() }
                        )
                        KeypadButton(
                            text = "MR",
                            backgroundColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryRecall() }
                        )
                        KeypadButton(
                            text = "Note",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { showNoteDialog = true }
                        )
                    }

                    // Row 2: M+, M-, MC, ÷
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KeypadButton(
                            text = "M+",
                            backgroundColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryPlus() }
                        )
                        KeypadButton(
                            text = "M-",
                            backgroundColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryMinus() }
                        )
                        KeypadButton(
                            text = "MC",
                            backgroundColor = colors.cardBg,
                            textColor = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryClear() }
                        )
                        KeypadButton(
                            text = "÷",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("÷") }
                        )
                    }

                    // Row 3: 7, 8, 9, ×
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val d7 = if (useBengali) "৭" else "7"
                        val d8 = if (useBengali) "৮" else "8"
                        val d9 = if (useBengali) "৯" else "9"
                        KeypadButton(text = d7, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("7") })
                        KeypadButton(text = d8, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("8") })
                        KeypadButton(text = d9, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("9") })
                        KeypadButton(
                            text = "×",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("×") }
                        )
                    }

                    // Row 4: 4, 5, 6, -
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val d4 = if (useBengali) "৪" else "4"
                        val d5 = if (useBengali) "৫" else "5"
                        val d6 = if (useBengali) "৬" else "6"
                        KeypadButton(text = d4, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("4") })
                        KeypadButton(text = d5, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("5") })
                        KeypadButton(text = d6, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("6") })
                        KeypadButton(
                            text = "-",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("-") }
                        )
                    }

                    // Row 5: 1, 2, 3, +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val d1 = if (useBengali) "১" else "1"
                        val d2 = if (useBengali) "২" else "2"
                        val d3 = if (useBengali) "৩" else "3"
                        KeypadButton(text = d1, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("1") })
                        KeypadButton(text = d2, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("2") })
                        KeypadButton(text = d3, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("3") })
                        KeypadButton(
                            text = "+",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("+") }
                        )
                    }

                    // Row 6: 0, ., %, =
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val d0 = if (useBengali) "০" else "0"
                        KeypadButton(text = d0, modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit("0") })
                        KeypadButton(text = ".", modifier = Modifier.weight(1f), onClick = { viewModel.appendDigit(".") })
                        KeypadButton(
                            text = "%",
                            backgroundColor = colors.cardBg,
                            textColor = colors.primary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("%") }
                        )
                        KeypadButton(
                            text = "= / ↵",
                            backgroundColor = colors.primary, // Modern primary enter key
                            textColor = colors.onPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleEqualsKey() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    textColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    Surface(
        onClick = onClick,
        color = backgroundColor ?: colors.cardBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(50.dp)
            .testTag("keypad_$text")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor ?: colors.textPrimary
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    iconColor: Color? = null,
    contentDescription: String = "Backspace",
    onClick: () -> Unit
) {
    val colors = rememberAppColors()
    Surface(
        onClick = onClick,
        color = backgroundColor ?: colors.cardBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(50.dp)
            .testTag("keypad_icon")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor ?: colors.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun formatTapeAsText(
    items: List<CaltapeEntity>,
    total: Double,
    useBengali: Boolean
): String {
    return buildString {
        appendLine("📜 CALTAPE হিসাবের বিবরণী")
        appendLine("--------------------------------")
        if (items.isEmpty()) {
            appendLine("মোট সর্বমোট: ${NumberUtils.formatDouble(total, 2, useBengali)}")
        } else {
            for (item in items) {
                val idx = NumberUtils.formatNumber(item.stepIndex, useBengali)
                val op = item.operator
                val operand = NumberUtils.formatDouble(item.operand, 2, useBengali)
                val runTotal = NumberUtils.formatDouble(item.runningTotal, 2, useBengali)
                val note = if (item.note.isNotBlank()) " (${item.note})" else ""
                appendLine("#$idx: $op $operand = $runTotal$note")
            }
            appendLine("--------------------------------")
            appendLine("সর্বমোট: ${NumberUtils.formatDouble(total, 2, useBengali)}")
        }
    }
}
