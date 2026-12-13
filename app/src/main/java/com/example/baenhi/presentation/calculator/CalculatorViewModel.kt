package com.example.baenhi.presentation.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.baenhi.data.database.CalculationHistoryEntity
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import com.example.baenhi.domain.calculator.AngleMode
import com.example.baenhi.domain.calculator.CalcResult
import com.example.baenhi.domain.calculator.ExpressionParser
import com.example.baenhi.utils.VibratorHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val liveResult: String = "",
    val memory: Double = 0.0,
    val isScientific: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val history: List<CalculationHistoryEntity> = emptyList(),
    val searchQuery: String = "",
    val settings: UserSettings = UserSettings()
)

class CalculatorViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val _expression = MutableStateFlow("")
    private val _liveResult = MutableStateFlow("")
    private val _memory = MutableStateFlow(0.0)
    private val _isScientific = MutableStateFlow(false)
    private val _angleMode = MutableStateFlow(AngleMode.DEG)
    private val _searchQuery = MutableStateFlow("")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val historyFlow: Flow<List<CalculationHistoryEntity>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) repository.getAllCalcHistory()
        else repository.searchCalcHistory(query)
    }

    val uiState: StateFlow<CalculatorUiState> = combine(
        _expression,
        _liveResult,
        _memory,
        _isScientific,
        _angleMode,
        historyFlow,
        _searchQuery,
        repository.userSettings
    ) { args ->
        val expr = args[0] as String
        val live = args[1] as String
        val mem = args[2] as Double
        val isSci = args[3] as Boolean
        val ang = args[4] as AngleMode
        @Suppress("UNCHECKED_CAST")
        val hist = args[5] as List<CalculationHistoryEntity>
        val search = args[6] as String
        val settings = args[7] as UserSettings

        CalculatorUiState(
            expression = expr,
            liveResult = live,
            memory = mem,
            isScientific = isSci,
            angleMode = ang,
            history = hist,
            searchQuery = search,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState()
    )

    init {
        // Sync angle mode from settings if available
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                _angleMode.value = when (settings.angleMode) {
                    "RAD" -> AngleMode.RAD
                    "GRAD" -> AngleMode.GRAD
                    else -> AngleMode.DEG
                }
            }
        }
    }

    fun setScientific(scientific: Boolean) {
        _isScientific.value = scientific
    }

    fun toggleAngleMode() {
        val next = when (_angleMode.value) {
            AngleMode.DEG -> AngleMode.RAD
            AngleMode.RAD -> AngleMode.GRAD
            AngleMode.GRAD -> AngleMode.DEG
        }
        _angleMode.value = next
        recomputeLiveResult(_expression.value)
    }

    fun onKeyPress(key: String) {
        vibrate()
        val current = _expression.value
        val updated = when (key) {
            "C" -> ""
            "DEL" -> if (current.isNotEmpty()) current.dropLast(1) else ""
            "=" -> {
                evaluateAndSave()
                return
            }
            "±" -> toggleSign(current)
            "%" -> {
                if (current.isNotEmpty() && current.last().isDigit()) "$current%" else current
            }
            "sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh", "ln", "log", "sqrt", "abs" -> {
                "$current$key("
            }
            "x²" -> "$current^2"
            "xʸ" -> "$current^"
            "10ˣ" -> "${current}10^"
            "eˣ" -> "${current}e^"
            "n!" -> "$current!"
            "π" -> "${current}π"
            "e" -> "${current}e"
            else -> "$current$key"
        }

        _expression.value = updated
        recomputeLiveResult(updated)
    }

    private fun toggleSign(current: String): String {
        if (current.isBlank()) return "-"
        if (current.startsWith("-")) return current.removePrefix("-")
        return "-$current"
    }

    private fun recomputeLiveResult(expr: String) {
        if (expr.isBlank()) {
            _liveResult.value = ""
            return
        }
        when (val res = ExpressionParser.evaluate(expr, _angleMode.value)) {
            is CalcResult.Success -> _liveResult.value = res.formatted
            is CalcResult.Error -> _liveResult.value = ""
        }
    }

    private fun evaluateAndSave() {
        val expr = _expression.value
        if (expr.isBlank()) return

        when (val res = ExpressionParser.evaluate(expr, _angleMode.value)) {
            is CalcResult.Success -> {
                val formatted = res.formatted
                _expression.value = formatted
                _liveResult.value = ""

                // Save to Room history if enabled
                if (uiState.value.settings.saveHistory) {
                    viewModelScope.launch {
                        repository.insertCalcHistory(
                            CalculationHistoryEntity(
                                expression = expr,
                                result = formatted,
                                isScientific = _isScientific.value
                            )
                        )
                    }
                }
            }
            is CalcResult.Error -> {
                _liveResult.value = res.message
            }
        }
    }

    // Memory operations
    fun memoryClear() {
        vibrate()
        _memory.value = 0.0
    }

    fun memoryRecall() {
        vibrate()
        val memStr = if (_memory.value % 1.0 == 0.0) _memory.value.toLong().toString() else _memory.value.toString()
        _expression.value = _expression.value + memStr
        recomputeLiveResult(_expression.value)
    }

    fun memoryAdd() {
        vibrate()
        val currentVal = _expression.value.toDoubleOrNull() ?: _liveResult.value.toDoubleOrNull() ?: 0.0
        _memory.value += currentVal
    }

    fun memorySubtract() {
        vibrate()
        val currentVal = _expression.value.toDoubleOrNull() ?: _liveResult.value.toDoubleOrNull() ?: 0.0
        _memory.value -= currentVal
    }

    fun restoreFromHistory(item: CalculationHistoryEntity) {
        _expression.value = item.result
        _liveResult.value = ""
    }

    fun restoreExpression(item: CalculationHistoryEntity) {
        _expression.value = item.expression
        recomputeLiveResult(item.expression)
    }

    fun restoreResult(item: CalculationHistoryEntity) {
        _expression.value = item.result
        _liveResult.value = ""
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun deleteHistoryItem(item: CalculationHistoryEntity) {
        viewModelScope.launch {
            repository.deleteCalcHistory(item)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearCalcHistory()
        }
    }

    private fun vibrate() {
        VibratorHelper.vibrateKeyClick(getApplication(), uiState.value.settings.hapticFeedback)
    }
}
