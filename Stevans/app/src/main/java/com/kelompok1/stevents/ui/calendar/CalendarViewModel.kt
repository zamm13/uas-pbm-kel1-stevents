package com.kelompok1.stevents.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok1.stevents.SteventsApp
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.domain.RecurrenceHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedFilter: Kategori? = null,
    val categoriesByDate: Map<LocalDate, List<Kategori>> = emptyMap(),
    val selectedDateOccurrences: List<AgendaOccurrence> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as SteventsApp).repository
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _filter = MutableStateFlow<Kategori?>(null)
    private val _retryTrigger = MutableStateFlow(0)

    private val agendaFlow: Flow<Result<List<AgendaEntity>>> = _retryTrigger.flatMapLatest {
        repository.observeAll()
            .map { Result.success(it) }
            .catch { emit(Result.failure(it)) }
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        agendaFlow,
        _currentMonth,
        _selectedDate,
        _filter
    ) { agendaResult, month, selectedDate, filter ->
        if (agendaResult.isFailure) {
            return@combine CalendarUiState(
                currentMonth = month,
                selectedDate = selectedDate,
                selectedFilter = filter,
                isLoading = false,
                hasError = true
            )
        }
        val allAgendas = agendaResult.getOrThrow()
        val filteredAgendas = if (filter != null) {
            allAgendas.filter { it.kategori == filter }
        } else allAgendas

        val monthStart = month.atDay(1)
        val monthEnd = month.atEndOfMonth()

        val categoriesByDate = filteredAgendas
            .flatMap { RecurrenceHelper.expandOccurrences(it, monthStart, monthEnd) }
            .groupBy { it.tanggalKejadian }
            .mapValues { (_, occs) ->
                occs.map { it.agenda.kategori }.distinct()
            }

        val selectedOccurrences = filteredAgendas.flatMap { agenda ->
            RecurrenceHelper.expandOccurrences(agenda, selectedDate, selectedDate)
        }.sortedWith(compareBy({ it.mulaiKejadian }, { it.agenda.judul }))

        CalendarUiState(
            currentMonth = month,
            selectedDate = selectedDate,
            selectedFilter = filter,
            categoriesByDate = categoriesByDate,
            selectedDateOccurrences = selectedOccurrences,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarUiState())

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _currentMonth.value = YearMonth.from(date)
    }

    fun changeMonth(month: YearMonth) {
        _currentMonth.value = month
        val selected = _selectedDate.value
        if (YearMonth.from(selected) != month) {
            _selectedDate.value = month.atDay(selected.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
        }
    }

    fun goToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _currentMonth.value = YearMonth.from(today)
    }

    fun setFilter(kategori: Kategori?) {
        _filter.value = kategori
    }

    fun retry() {
        _retryTrigger.value += 1
    }
}
