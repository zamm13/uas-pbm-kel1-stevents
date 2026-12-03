package com.kelompok1.stevents.ui.week

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok1.stevents.SteventsApp
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.domain.NextAgendaHelper
import com.kelompok1.stevents.domain.RecurrenceHelper
import com.kelompok1.stevents.domain.WeekHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalDateTime

data class WeekUiState(
    val weekStart: LocalDate = WeekHelper.getWeekStart(LocalDate.now()),
    val weekEnd: LocalDate = WeekHelper.getWeekEnd(LocalDate.now()),
    val today: LocalDate = LocalDate.now(),
    val now: LocalDateTime = LocalDateTime.now(),
    val selectedFilter: Kategori? = null,
    val occurrencesByDay: Map<LocalDate, List<AgendaOccurrence>> = emptyMap(),
    val hasAnyAgendaInWeek: Boolean = false,
    val nextAgenda: AgendaOccurrence? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class WeekViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as SteventsApp).repository
    private val _filter = MutableStateFlow<Kategori?>(null)
    private val _refreshTrigger = MutableStateFlow(0)
    private val _retryTrigger = MutableStateFlow(0)

    private val agendaFlow: Flow<Result<List<AgendaEntity>>> = _retryTrigger.flatMapLatest {
        repository.observeAll()
            .map { Result.success(it) }
            .catch { emit(Result.failure(it)) }
    }

    private val nowFlow: Flow<LocalDateTime> = merge(
        flow {
            while (true) {
                emit(LocalDateTime.now())
                delay(60_000L)
            }
        },
        _refreshTrigger.map { LocalDateTime.now() }
    )

    val uiState: StateFlow<WeekUiState> = combine(
        agendaFlow,
        _filter,
        nowFlow
    ) { agendaResult, filter, now ->
        val today = now.toLocalDate()
        val (weekStart, weekEnd) = WeekHelper.getWeekRange(today)
        if (agendaResult.isFailure) {
            return@combine WeekUiState(
                weekStart = weekStart,
                weekEnd = weekEnd,
                today = today,
                now = now,
                selectedFilter = filter,
                isLoading = false,
                hasError = true
            )
        }
        val allAgendas = agendaResult.getOrThrow()

        val allWeekOccurrences = allAgendas.flatMap { agenda ->
            RecurrenceHelper.expandOccurrences(agenda, weekStart, weekEnd)
        }

        val filteredOccurrences = if (filter != null) {
            allWeekOccurrences.filter { it.agenda.kategori == filter }
        } else {
            allWeekOccurrences
        }

        val byDay = filteredOccurrences.groupBy { it.tanggalKejadian }
            .mapValues { (_, occs) ->
                occs.sortedWith(compareBy({ it.mulaiKejadian }, { it.agenda.judul }))
            }

        // Next agenda is unaffected by category filter
        val nextAgenda = NextAgendaHelper.findNextAgenda(allAgendas, now)

        WeekUiState(
            weekStart = weekStart,
            weekEnd = weekEnd,
            today = today,
            now = now,
            selectedFilter = filter,
            occurrencesByDay = byDay,
            hasAnyAgendaInWeek = allWeekOccurrences.isNotEmpty(),
            nextAgenda = nextAgenda,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeekUiState())

    fun setFilter(kategori: Kategori?) {
        _filter.value = kategori
    }

    fun refreshNow() {
        _refreshTrigger.value += 1
    }

    fun retry() {
        _retryTrigger.value += 1
    }
}
