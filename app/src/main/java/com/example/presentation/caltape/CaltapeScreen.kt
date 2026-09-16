package com.example.presentation.caltape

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
import com.example.R
import com.example.data.database.CaltapeEntity
import com.example.utils.NumberUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaltapeScreen(
    viewModel: CaltapeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.clear_tape)) },
            text = { Text(stringResource(R.string.confirm_clear_tape)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearTape()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("btn_confirm_clear_tape")
                ) {
                    Text(stringResource(R.string.clear), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("হিসাবের বিবরণ / নোট") },
            text = {
                OutlinedTextField(
                    value = noteInputText,
                    onValueChange = { noteInputText = it },
                    placeholder = { Text("যেমন: বাজার খরচ, বাড়ি ভাড়া, বেতন...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setNote(noteInputText.trim())
                        showNoteDialog = false
                        noteInputText = ""
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Action Bottom Sheet for a selected tape entry
    if (actionSheetItem != null) {
        val item = actionSheetItem!!
        ModalBottomSheet(
            onDismissRequest = { actionSheetItem = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "ধাপ #${NumberUtils.formatNumber(item.stepIndex, useBengali)} • ${item.operator} ${NumberUtils.formatDouble(item.operand, uiState.settings.decimalPrecision, useBengali)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (item.note.isNotBlank()) {
                    Text(
                        text = "নোট: ${item.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))

                // Action 1: Edit Entry
                ListItem(
                    headlineContent = { Text("এন্ট্রি পরিবর্তন করুন (Edit Entry)") },
                    supportingContent = { Text("সংখ্যা, চিহ্ন বা নোট পরিবর্তন করুন ও পুনরায় হিসাব করুন") },
                    leadingContent = { Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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
                    leadingContent = { Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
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
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("ধাপ #${NumberUtils.formatNumber(item.stepIndex, useBengali)} সম্পাদন") },
            text = {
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
                                label = { Text(op, fontWeight = FontWeight.Bold) }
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = editAmountText.toDoubleOrNull()
                        if (parsed != null) {
                            viewModel.editTapeItem(item, editOperator, parsed, editNoteText.trim())
                            Toast.makeText(context, "হিসাব পুনরায় গণনা সম্পন্ন হয়েছে!", Toast.LENGTH_SHORT).show()
                            editingItem = null
                        } else {
                            Toast.makeText(context, "সঠিক সংখ্যা লিখুন", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Dialog: Insert Tape Entry After
    if (insertingAfterItem != null) {
        val target = insertingAfterItem!!
        AlertDialog(
            onDismissRequest = { insertingAfterItem = null },
            title = { Text("ধাপ #${NumberUtils.formatNumber(target.stepIndex, useBengali)} এর পর নতুন ধাপ") },
            text = {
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
                                label = { Text(op, fontWeight = FontWeight.Bold) }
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = insertAmountText.toDoubleOrNull()
                        if (parsed != null) {
                            viewModel.insertTapeItem(target.stepIndex, insertOperator, parsed, insertNoteText.trim())
                            Toast.makeText(context, "মাঝখানে নতুন ধাপ সফলভাবে যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
                            insertingAfterItem = null
                        } else {
                            Toast.makeText(context, "সঠিক সংখ্যা লিখুন", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("যোগ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { insertingAfterItem = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Worksheet • হিসাবের বিবরণী",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Caltape ক্যালকুলেটর",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            contentDescription = stringResource(R.string.copy_tape)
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
                            contentDescription = stringResource(R.string.share)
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
                    containerColor = MaterialTheme.colorScheme.surface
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
                    .background(Color(0xFF1E2124)) // Modern dark worksheet background matching Image 3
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
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "কোন হিসাব যুক্ত করা হয়নি\nনিচের কিপ্যাড দিয়ে সংখ্যা ও অপরেটর চাপুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray,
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
                                            color = Color.Gray,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = item.operator,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.LightGray,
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
                                        color = Color.White,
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
                                            tint = Color.Gray,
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
                                            color = Color(0xFFFFB74D)
                                        )
                                    }
                                }

                                // Subtotal line divider
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(
                                    color = Color.Gray.copy(alpha = 0.4f),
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
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = NumberUtils.formatDouble(item.runningTotal, uiState.settings.decimalPrecision, useBengali),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF64B5F6),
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
                color = Color(0xFF2C3036),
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
                                containerColor = if (uiState.currentNote.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else Color(0xFF3F444D),
                                contentColor = Color.White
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
                                tint = if (uiState.tapeItems.isNotEmpty()) Color.White else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        if (uiState.currentNote.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = uiState.currentNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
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
                            color = Color.White,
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
                                tint = Color(0xFF64B5F6),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Full Tape Calculator Keypad (Directly from Image 3!)
            Surface(
                color = Color(0xFF262A30),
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
                            backgroundColor = Color(0xFFD35400), // Orange/Coral like Image 3
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.clearInput() }
                        )
                        KeypadIconButton(
                            icon = Icons.AutoMirrored.Filled.Backspace,
                            backgroundColor = Color(0xFF383D45),
                            iconColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.backspace() }
                        )
                        KeypadButton(
                            text = "MR",
                            backgroundColor = Color(0xFF383D45),
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryRecall() }
                        )
                        KeypadButton(
                            text = "Note",
                            backgroundColor = Color(0xFF383D45),
                            textColor = Color(0xFF90CAF9),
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
                            backgroundColor = Color(0xFF383D45),
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryPlus() }
                        )
                        KeypadButton(
                            text = "M-",
                            backgroundColor = Color(0xFF383D45),
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryMinus() }
                        )
                        KeypadButton(
                            text = "MC",
                            backgroundColor = Color(0xFF383D45),
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.memoryClear() }
                        )
                        KeypadButton(
                            text = "÷",
                            backgroundColor = Color(0xFF37474F),
                            textColor = Color(0xFF81D4FA),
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
                            backgroundColor = Color(0xFF37474F),
                            textColor = Color(0xFF81D4FA),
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
                            backgroundColor = Color(0xFF37474F),
                            textColor = Color(0xFF81D4FA),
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
                            backgroundColor = Color(0xFF37474F),
                            textColor = Color(0xFF81D4FA),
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
                            backgroundColor = Color(0xFF37474F),
                            textColor = Color(0xFF81D4FA),
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.handleOperatorKey("%") }
                        )
                        KeypadButton(
                            text = "= / ↵",
                            backgroundColor = MaterialTheme.colorScheme.primary, // Modern primary enter key
                            textColor = Color.White,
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
    backgroundColor: Color = Color(0xFF32363E),
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = backgroundColor,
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
                color = textColor
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF32363E),
    iconColor: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(50.dp)
            .testTag("keypad_icon")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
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
