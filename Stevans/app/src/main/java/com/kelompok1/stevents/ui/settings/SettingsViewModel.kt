package com.kelompok1.stevents.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok1.stevents.SteventsApp
import com.kelompok1.stevents.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultReminderMinutes: Int? = null,
    val notificationPermissionGranted: Boolean = false,
    val exactAlarmPermissionGranted: Boolean = false,
    val appVersion: String = "1.0.0",
    val isLoading: Boolean = true
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val userPrefs = (application as SteventsApp).userPreferencesRepository
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPrefs.themeMode.collect { mode ->
                _uiState.value = _uiState.value.copy(themeMode = mode, isLoading = false)
            }
        }
        viewModelScope.launch {
            userPrefs.defaultReminderMinutes.collect { minutes ->
                _uiState.value = _uiState.value.copy(defaultReminderMinutes = minutes, isLoading = false)
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { userPrefs.setThemeMode(mode) }
    }

    fun setDefaultReminder(minutes: Int?) {
        viewModelScope.launch { userPrefs.setDefaultReminder(minutes) }
    }

    fun updatePermissionStatus(notificationGranted: Boolean, exactAlarmGranted: Boolean) {
        _uiState.value = _uiState.value.copy(
            notificationPermissionGranted = notificationGranted,
            exactAlarmPermissionGranted = exactAlarmGranted
        )
    }
}
