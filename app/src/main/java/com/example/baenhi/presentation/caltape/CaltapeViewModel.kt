package com.example.baenhi.presentation.caltape

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.baenhi.data.database.CaltapeEntity
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import com.example.baenhi.utils.VibratorHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CaltapeUiState(
    val tapeItems: List<CaltapeEntity> = emptyList(),
    val runningTotal: Double = 0.0,
    val currentInput: String = "",
    val currentNote: String = "",
    val selectedOperator: String = "+",
    val memory: Double = 0.0,
    val settings: UserSettings = UserSettings()
)

class CaltapeViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val _currentInput = MutableStateFlow("")
    private val _currentNote = MutableStateFlow("")
    private val _selectedOperator = MutableStateFlow("+")
    private val _memory = MutableStateFlow(0.0)

    /** Serializes tape writes so fast taps cannot interleave clear/insert. */
    private val tapeMutex = Mutex()

    val uiState: StateFlow<CaltapeUiState> = combine(
        repository.getAllTapeItems(),
        _currentInput,
        _currentNote,
        _selectedOperator,
        _memory,
        repository.userSettings
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val items = args[0] as List<CaltapeEntity>
        val input = args[1] as String
        val note = args[2] as String
        val op = args[3] as String
        val mem = args[4] as Double
        val settings = args[5] as UserSettings

        val total = items.lastOrNull()?.runningTotal ?: 0.0
        CaltapeUiState(
            tapeItems = items,
            runningTotal = total,
            currentInput = input,
            currentNote = note,
            selectedOperator = op,
            memory = mem,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CaltapeUiState()
    )

    fun setInput(input: String) {
        _currentInput.value = input
    }

    fun setNote(note: String) {
        _currentNote.value = note
    }

    fun setOperator(operator: String) {
        vibrate()
        _selectedOperator.value = operator
    }

    fun appendDigit(digit: String) {
        vibrate()
        // Cap length: ~310 digits overflow Double to Infinity and poison the tape.
        if (_currentInput.value.length >= 15) return
        if (digit == "." && _currentInput.value.contains(".")) return
        if (digit == "00") {
            if (_currentInput.value.isNotEmpty() && _currentInput.value != "0") {
                _currentInput.value += "00"
            }
            return
        }
        _currentInput.value += digit
    }

    fun backspace() {
        vibrate()
        if (_currentInput.value.isNotEmpty()) {
            _currentInput.value = _currentInput.value.dropLast(1)
        }
    }

    fun clearInput() {
        vibrate()
        _currentInput.value = ""
        _currentNote.value = ""
    }

    fun handleOperatorKey(op: String) {
        vibrate()
        val operand = _currentInput.value.toDoubleOrNull()
        if (operand != null) {
            // Apply currently selected operator to the operand and push to tape
            addTapeEntryInternal()
        }
        // Then set the next operator
        _selectedOperator.value = op
    }

    fun handleEqualsKey() {
        vibrate()
        val operand = _currentInput.value.toDoubleOrNull()
        if (operand != null) {
            addTapeEntryInternal()
        }
    }

    fun addTapeEntry() {
        addTapeEntryInternal()
    }

    private fun addTapeEntryInternal() {
        val operand = _currentInput.value.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return
        val op = _selectedOperator.value
        val note = _currentNote.value.trim()
        // Clear synchronously: clearing after the async insert let a double-tap
        // insert the same entry twice and erased digits typed right after "=".
        _currentInput.value = ""
        _currentNote.value = ""

        viewModelScope.launch {
            tapeMutex.withLock {
                // Read the tape inside the lock so totals/stepIndex are never stale.
                val items = repository.getAllTapeItemsList()
                val currentTotal = items.maxByOrNull { it.stepIndex }?.runningTotal ?: 0.0
                val newTotal = when (op) {
                    "+" -> currentTotal + operand
                    "-" -> currentTotal - operand
                    "×", "*" -> currentTotal * operand
                    "÷", "/" -> if (operand != 0.0) currentTotal / operand else currentTotal
                    "%" -> currentTotal * (operand / 100.0)
                    else -> currentTotal + operand
                }
                if (!newTotal.isFinite()) return@withLock
                repository.insertTapeItem(
                    CaltapeEntity(
                        stepIndex = items.size + 1,
                        operator = op,
                        operand = operand,
                        runningTotal = newTotal,
                        note = note
                    )
                )
            }
        }
    }

    fun undoLastEntry() {
        vibrate()
        val last = uiState.value.tapeItems.lastOrNull() ?: return
        viewModelScope.launch {
            repository.deleteTapeItem(last)
        }
    }

    fun memoryPlus() {
        vibrate()
        val value = _currentInput.value.toDoubleOrNull()?.takeIf { it.isFinite() } ?: uiState.value.runningTotal
        _memory.value += value
    }

    fun memoryMinus() {
        vibrate()
        val value = _currentInput.value.toDoubleOrNull()?.takeIf { it.isFinite() } ?: uiState.value.runningTotal
        _memory.value -= value
    }

    fun memoryRecall() {
        vibrate()
        val mem = _memory.value
        if (mem != 0.0) {
            _currentInput.value = if (mem % 1.0 == 0.0) mem.toLong().toString() else mem.toString()
        }
    }

    fun memoryClear() {
        vibrate()
        _memory.value = 0.0
    }

    fun deleteItem(item: CaltapeEntity) {
        viewModelScope.launch {
            val all = repository.getAllTapeItemsList().sortedBy { it.stepIndex }.toMutableList()
            all.removeAll { it.id == item.id }
            recalculateAndSaveTape(all)
        }
    }

    fun editTapeItem(item: CaltapeEntity, newOperator: String, newOperand: Double, newNote: String) {
        if (!newOperand.isFinite()) return
        viewModelScope.launch {
            val all = repository.getAllTapeItemsList().sortedBy { it.stepIndex }.toMutableList()
            val index = all.indexOfFirst { it.id == item.id }
            if (index != -1) {
                all[index] = item.copy(operator = newOperator, operand = newOperand, note = newNote)
                recalculateAndSaveTape(all)
            }
        }
    }

    fun insertTapeItem(atIndex: Int, operator: String, operand: Double, note: String) {
        if (!operand.isFinite()) return
        viewModelScope.launch {
            val all = repository.getAllTapeItemsList().sortedBy { it.stepIndex }.toMutableList()
            val newItem = CaltapeEntity(
                stepIndex = atIndex + 1,
                operator = operator,
                operand = operand,
                runningTotal = 0.0,
                note = note
            )
            val insertPos = atIndex.coerceIn(0, all.size)
            all.add(insertPos, newItem)
            recalculateAndSaveTape(all)
        }
    }

    fun updateItemNote(item: CaltapeEntity, newNote: String) {
        viewModelScope.launch {
            repository.updateTapeItem(item.copy(note = newNote))
        }
    }

    fun clearTape() {
        viewModelScope.launch {
            repository.clearTape()
            _currentInput.value = ""
            _currentNote.value = ""
        }
    }

    private suspend fun recalculateAndSaveTape(items: List<CaltapeEntity>) {
        var running = 0.0
        val updatedList = mutableListOf<CaltapeEntity>()
        for ((idx, item) in items.withIndex()) {
            running = when (item.operator) {
                "+" -> running + item.operand
                "-" -> running - item.operand
                "×", "*" -> running * item.operand
                "÷", "/" -> if (item.operand != 0.0) running / item.operand else running
                "%" -> running * (item.operand / 100.0)
                else -> running + item.operand
            }
            if (!running.isFinite()) running = 0.0
            updatedList.add(item.copy(stepIndex = idx + 1, runningTotal = running))
        }
        // Atomic: process death between clear and insert used to lose the tape.
        tapeMutex.withLock {
            repository.transaction {
                repository.clearTape()
                repository.insertAllTapeItems(updatedList)
            }
        }
    }

    private fun vibrate() {
        VibratorHelper.vibrateKeyClick(getApplication(), uiState.value.settings.hapticFeedback)
    }
}
