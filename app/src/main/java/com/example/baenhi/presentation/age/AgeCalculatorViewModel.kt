package com.example.baenhi.presentation.age

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import com.example.baenhi.domain.age.AgeCalculationResult
import com.example.baenhi.domain.age.AgeCalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalTime

data class AgeCalculatorUiState(
    val dob: LocalDate = LocalDate.now().minusYears(20),
    val birthTime: LocalTime? = null,
    val targetDate: LocalDate = LocalDate.now(),
    val result: AgeCalculationResult? = null,
    val errorMessage: String? = null,
    val settings: UserSettings = UserSettings()
)

class AgeCalculatorViewModel(private val repository: AppRepository) : ViewModel() {

    private val _dob = MutableStateFlow(LocalDate.now().minusYears(25))
    private val _birthTime = MutableStateFlow<LocalTime?>(null)
    private val _targetDate = MutableStateFlow(LocalDate.now())
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AgeCalculatorUiState> = combine(
        _dob,
        _birthTime,
        _targetDate,
        _errorMessage,
        repository.userSettings
    ) { dob, time, target, err, settings ->
        val calcRes = AgeCalculatorEngine.calculateAge(dob, time, target)
        AgeCalculatorUiState(
            dob = dob,
            birthTime = time,
            targetDate = target,
            result = calcRes.getOrNull(),
            errorMessage = err ?: calcRes.exceptionOrNull()?.message,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AgeCalculatorUiState()
    )

    fun setDob(date: LocalDate) {
        _dob.value = date
        _errorMessage.value = null
    }

    fun setBirthTime(time: LocalTime?) {
        _birthTime.value = time
    }

    fun setTargetDate(date: LocalDate) {
        _targetDate.value = date
        _errorMessage.value = null
    }
}
