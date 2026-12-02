package com.kelompok1.stevents.ui.form

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok1.stevents.SteventsApp
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaValidation
import com.kelompok1.stevents.domain.ReminderTimeHelper
import com.kelompok1.stevents.domain.ValidationResult
import com.kelompok1.stevents.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class FormUiState(
    val isEditing: Boolean = false,
    val judul: String = "",
    val kategori: Kategori = Kategori.KULIAH,
    val mulaiDate: LocalDate = LocalDate.now(),
    val mulaiTime: LocalTime = LocalTime.MIDNIGHT,
    val hasSelesai: Boolean = false,
    val selesaiDate: LocalDate = LocalDate.now(),
    val selesaiTime: LocalTime = LocalTime.of(1, 0),
    val lokasi: String = "",
    val catatan: String = "",
    val pengingatMenit: Int? = null,
    val ulangMingguan: Boolean = false,
    val ulangSampai: LocalDate? = null,
    val validation: ValidationResult = ValidationResult(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isLoading: Boolean = false,
    val hasChanges: Boolean = false,
    val pengingatLewat: Boolean = false,
    val saveError: Boolean = false
)

private fun createInitialFormState(): FormUiState {
    val mulai = LocalDateTime.now()
        .plusHours(1)
        .withMinute(0)
        .withSecond(0)
        .withNano(0)
    val selesai = mulai.plusHours(1)
    return FormUiState(
        mulaiDate = mulai.toLocalDate(),
        mulaiTime = mulai.toLocalTime(),
        selesaiDate = selesai.toLocalDate(),
        selesaiTime = selesai.toLocalTime()
    )
}

class FormViewModel(
    application: Application,
    private val agendaId: Long?
) : AndroidViewModel(application) {
    private val repository = (application as SteventsApp).repository
    private val userPrefs = (application as SteventsApp).userPreferencesRepository
    private val _uiState = MutableStateFlow(createInitialFormState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    private var originalEntity: AgendaEntity? = null
    private var isSaveInProgress = false

    init {
        if (agendaId != null) {
            _uiState.value = _uiState.value.copy(isLoading = true, isEditing = true)
            viewModelScope.launch {
                val agenda = repository.getById(agendaId)
                if (agenda != null) {
                    val defaultSelesai = agenda.selesai ?: agenda.mulai.plusHours(1)
                    originalEntity = agenda
                    _uiState.value = _uiState.value.copy(
                        isEditing = true,
                        judul = agenda.judul,
                        kategori = agenda.kategori,
                        mulaiDate = agenda.mulai.toLocalDate(),
                        mulaiTime = agenda.mulai.toLocalTime(),
                        hasSelesai = agenda.selesai != null,
                        selesaiDate = defaultSelesai.toLocalDate(),
                        selesaiTime = defaultSelesai.toLocalTime(),
                        lokasi = agenda.lokasi,
                        catatan = agenda.catatan,
                        pengingatMenit = agenda.pengingatMenit,
                        ulangMingguan = agenda.ulangMingguan,
                        ulangSampai = agenda.ulangSampai,
                        isLoading = false,
                        hasChanges = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        } else {
            viewModelScope.launch {
                userPrefs.defaultReminderMinutes.collect { defaultMinutes ->
                    if (!_uiState.value.hasChanges) {
                        _uiState.value = _uiState.value.copy(pengingatMenit = defaultMinutes)
                    }
                }
            }
        }
    }

    fun updateJudul(value: String) { _uiState.value = _uiState.value.copy(judul = value, hasChanges = true) }
    fun updateKategori(value: Kategori) { _uiState.value = _uiState.value.copy(kategori = value, hasChanges = true) }
    fun updateMulaiDate(value: LocalDate) { _uiState.value = _uiState.value.copy(mulaiDate = value, hasChanges = true) }
    fun updateMulaiTime(value: LocalTime) { _uiState.value = _uiState.value.copy(mulaiTime = value, hasChanges = true) }
    fun updateHasSelesai(value: Boolean) { _uiState.value = _uiState.value.copy(hasSelesai = value, hasChanges = true) }
    fun updateSelesaiDate(value: LocalDate) { _uiState.value = _uiState.value.copy(selesaiDate = value, hasChanges = true) }
    fun updateSelesaiTime(value: LocalTime) { _uiState.value = _uiState.value.copy(selesaiTime = value, hasChanges = true) }
    fun updateLokasi(value: String) { _uiState.value = _uiState.value.copy(lokasi = value, hasChanges = true) }
    fun updateCatatan(value: String) { _uiState.value = _uiState.value.copy(catatan = value, hasChanges = true) }
    fun updatePengingatMenit(value: Int?) { _uiState.value = _uiState.value.copy(pengingatMenit = value, hasChanges = true) }

    fun updateUlangMingguan(value: Boolean) {
        _uiState.value = _uiState.value.copy(
            ulangMingguan = value,
            ulangSampai = if (value && _uiState.value.ulangSampai == null) {
                _uiState.value.mulaiDate.plusMonths(1)
            } else if (!value) null else _uiState.value.ulangSampai,
            hasChanges = true
        )
    }

    fun updateUlangSampai(value: LocalDate?) { _uiState.value = _uiState.value.copy(ulangSampai = value, hasChanges = true) }

    fun clearSaveError() { _uiState.value = _uiState.value.copy(saveError = false) }

    fun save() {
        if (isSaveInProgress || _uiState.value.isSaved) return
        isSaveInProgress = true

        val state = _uiState.value
        if (state.isEditing && originalEntity == null) {
            _uiState.value = state.copy(saveError = true)
            isSaveInProgress = false
            return
        }

        val mulai = LocalDateTime.of(state.mulaiDate, state.mulaiTime)
        val selesai = if (state.hasSelesai) LocalDateTime.of(state.selesaiDate, state.selesaiTime) else null

        val validation = AgendaValidation.validate(
            judul = state.judul,
            mulai = mulai,
            selesai = selesai,
            lokasi = state.lokasi,
            catatan = state.catatan,
            ulangMingguan = state.ulangMingguan,
            ulangSampai = state.ulangSampai
        )

        if (!validation.isValid) {
            _uiState.value = state.copy(validation = validation)
            isSaveInProgress = false
            return
        }

        _uiState.value = state.copy(isSaving = true, validation = ValidationResult(), saveError = false)

        viewModelScope.launch {
            try {
                val sekarang = Instant.now()
                val entity = if (state.isEditing && originalEntity != null) {
                    originalEntity!!.copy(
                        judul = state.judul.trim(),
                        kategori = state.kategori,
                        mulai = mulai,
                        selesai = selesai,
                        lokasi = state.lokasi.trim(),
                        catatan = state.catatan.trim(),
                        pengingatMenit = state.pengingatMenit,
                        ulangMingguan = state.ulangMingguan,
                        ulangSampai = if (state.ulangMingguan) state.ulangSampai else null,
                        diubahPada = sekarang
                    )
                } else {
                    AgendaEntity(
                        judul = state.judul.trim(),
                        kategori = state.kategori,
                        mulai = mulai,
                        selesai = selesai,
                        lokasi = state.lokasi.trim(),
                        catatan = state.catatan.trim(),
                        pengingatMenit = state.pengingatMenit,
                        ulangMingguan = state.ulangMingguan,
                        ulangSampai = if (state.ulangMingguan) state.ulangSampai else null,
                        dibuatPada = sekarang,
                        diubahPada = sekarang
                    )
                }

                val savedId = if (state.isEditing) {
                    repository.update(entity)
                    entity.id
                } else {
                    repository.insert(entity)
                }

                val savedEntity = repository.getById(savedId) ?: entity.copy(id = savedId)
                val context = getApplication<SteventsApp>()

                val reminderNow = LocalDateTime.now()
                val nextReminder = savedEntity.pengingatMenit?.let {
                    ReminderTimeHelper.getNextReminderTime(savedEntity, reminderNow)
                }
                if (nextReminder != null) {
                    ReminderScheduler.scheduleReminder(context, savedEntity, reminderNow)
                } else {
                    ReminderScheduler.cancelReminder(context, savedEntity.id)
                }
                val reminderPast = savedEntity.pengingatMenit != null && nextReminder == null

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    isSaved = true,
                    pengingatLewat = reminderPast
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false, saveError = true)
            } finally {
                isSaveInProgress = false
            }
        }
    }
}
