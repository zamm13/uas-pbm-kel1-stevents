package com.kelompok1.stevents.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok1.stevents.SteventsApp
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.reminder.NotificationHelper
import com.kelompok1.stevents.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val agenda: AgendaEntity? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val notFound: Boolean = false
)

class DetailViewModel(
    application: Application,
    private val agendaId: Long
) : AndroidViewModel(application) {
    private val repository = (application as SteventsApp).repository
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeById(agendaId).collect { agenda ->
                if (_uiState.value.isDeleted) return@collect
                _uiState.value = if (agenda != null) {
                    DetailUiState(agenda = agenda, isLoading = false)
                } else {
                    DetailUiState(isLoading = false, notFound = true)
                }
            }
        }
    }

    fun deleteAgenda() {
        viewModelScope.launch {
            val agenda = _uiState.value.agenda ?: return@launch
            ReminderScheduler.cancelReminder(getApplication(), agenda.id)
            NotificationHelper.cancelNotification(getApplication(), agenda.id)
            repository.delete(agenda)
            _uiState.value = _uiState.value.copy(isDeleted = true)
        }
    }
}
