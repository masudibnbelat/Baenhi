package com.example.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.EventEntity
import com.example.data.datastore.UserSettings
import com.example.data.repository.AppRepository
import com.example.domain.calendar.CalendarConversionEngine
import com.example.domain.calendar.UnifiedDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val unifiedDate: UnifiedDate = CalendarConversionEngine.getUnifiedDate(LocalDate.now()),
    val settings: UserSettings = UserSettings(),
    val todayEvents: List<EventEntity> = emptyList()
)

class HomeViewModel(private val repository: AppRepository) : ViewModel() {

    private val _today = MutableStateFlow(LocalDate.now())
    val today: StateFlow<LocalDate> = _today.asStateFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        _today,
        repository.userSettings,
        repository.getEventsForDate(LocalDate.now().toString())
    ) { currentDate, settings, events ->
        val unified = CalendarConversionEngine.getUnifiedDate(
            currentDate,
            settings.hijriAdjustment
        )
        HomeUiState(
            today = currentDate,
            unifiedDate = unified,
            settings = settings,
            todayEvents = events
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun refreshToday() {
        _today.value = LocalDate.now()
    }

    fun setDistrict(district: String) {
        viewModelScope.launch {
            repository.setDistrict(district)
        }
    }

    fun setSelectedReligion(religion: String) {
        viewModelScope.launch {
            repository.setSelectedReligion(religion)
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }
}
