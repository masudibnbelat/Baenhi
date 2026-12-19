package com.example.baenhi.presentation.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.baenhi.data.backup.BackupRestoreManager
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val isExporting: Boolean = false,
    val isRestoring: Boolean = false,
    val statusMessage: String? = null
)

class SettingsViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val backupManager = BackupRestoreManager(repository)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isExporting = MutableStateFlow(false)
    private val _isRestoring = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = repository.userSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    ).let { baseFlow ->
        kotlinx.coroutines.flow.combine(
            baseFlow,
            _isExporting,
            _isRestoring,
            _statusMessage
        ) { settings, exporting, restoring, msg ->
            SettingsUiState(
                settings = settings,
                isExporting = exporting,
                isRestoring = restoring,
                statusMessage = msg
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUiState()
        )
    }

    fun setDistrict(name: String) {
        viewModelScope.launch { repository.setDistrict(name) }
    }

    fun setLogoVariant(variant: String) {
        viewModelScope.launch { repository.setLogoVariant(variant) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setThemeAccent(accent: String) {
        viewModelScope.launch { repository.setThemeAccent(accent) }
    }

    fun setBengaliNumerals(enabled: Boolean) {
        viewModelScope.launch { repository.setBengaliNumerals(enabled) }
    }

    fun setFirstDayOfWeek(day: String) {
        viewModelScope.launch { repository.setFirstDayOfWeek(day) }
    }

    fun setHijriAdjustment(adjustment: Int) {
        viewModelScope.launch { repository.setHijriAdjustment(adjustment) }
    }

    fun setShowHolidays(show: Boolean) {
        viewModelScope.launch { repository.setShowHolidays(show) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun setDecimalPrecision(precision: Int) {
        viewModelScope.launch { repository.setDecimalPrecision(precision) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch { repository.setOfflineMode(enabled) }
    }

    fun setSaveHistory(save: Boolean) {
        viewModelScope.launch { repository.setSaveHistory(save) }
    }

    fun setAngleMode(mode: String) {
        viewModelScope.launch { repository.setAngleMode(mode) }
    }

    fun setWidgetSettings(
        transparency: Int,
        textColor: String,
        showBangla: Boolean,
        showHijri: Boolean,
        showGregorian: Boolean,
        showSeconds: Boolean = true
    ) {
        viewModelScope.launch {
            repository.setWidgetSettings(transparency, textColor, showBangla, showHijri, showGregorian, showSeconds)
        }
    }

    fun setWidgetShowSeconds(show: Boolean) {
        viewModelScope.launch {
            repository.setWidgetShowSeconds(show)
        }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch {
            repository.setAppLanguage(lang)
        }
    }

    fun setAppFont(font: String) {
        viewModelScope.launch {
            repository.setAppFont(font)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _isExporting.value = true
            val result = backupManager.exportBackup(getApplication(), uri)
            _isExporting.value = false
            _statusMessage.value = if (result.isSuccess) {
                "Backup exported successfully!"
            } else {
                "Failed to export backup: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            _isRestoring.value = true
            val result = backupManager.restoreBackup(getApplication(), uri)
            _isRestoring.value = false
            _statusMessage.value = if (result.isSuccess) {
                "Restored ${result.getOrNull()} items successfully!"
            } else {
                "Failed to restore backup: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearCalcHistory()
            _statusMessage.value = "Calculation history cleared"
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _statusMessage.value = "All user data cleared"
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
