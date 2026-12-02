package com.kelompok1.stevents.ui.form

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok1.stevents.R
import com.kelompok1.stevents.domain.ValidationError
import com.kelompok1.stevents.ui.components.CategorySelector
import com.kelompok1.stevents.ui.components.CustomReminderDialog
import com.kelompok1.stevents.ui.components.SectionLabel
import com.kelompok1.stevents.ui.components.SteventsPill
import com.kelompok1.stevents.ui.components.isCustomReminder
import com.kelompok1.stevents.ui.components.reminderLabel
import com.kelompok1.stevents.ui.components.reminderPresets
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    agendaId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: FormViewModel = viewModel(factory = FormViewModelFactory(agendaId))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var showMulaiDatePicker by rememberSaveable { mutableStateOf(false) }
    var showMulaiTimePicker by rememberSaveable { mutableStateOf(false) }
    var showSelesaiDatePicker by rememberSaveable { mutableStateOf(false) }
    var showSelesaiTimePicker by rememberSaveable { mutableStateOf(false) }
    var showUlangSampaiDatePicker by rememberSaveable { mutableStateOf(false) }
    var showCustomReminderDialog by rememberSaveable { mutableStateOf(false) }
    var showMoreOptions by rememberSaveable { mutableStateOf(agendaId != null) }
    var scrollToBottomRequested by remember { mutableStateOf(false) }
    val customReminderMinutes = state.pengingatMenit?.takeIf { isCustomReminder(it) }

    val localeId = Locale.forLanguageTag("id-ID")
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", localeId)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val deniedWarning = stringResource(R.string.izin_notifikasi_ditolak)
    val pastReminderMsg = stringResource(R.string.pengingat_lewat)
    val failSaveMsg = stringResource(R.string.gagal_simpan)

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            scope.launch { snackbarHostState.showSnackbar(deniedWarning) }
        }
    }

    fun onReminderSelected(minutes: Int?) {
        viewModel.updatePengingatMenit(minutes)
        if (minutes != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            if (state.pengingatLewat) {
                snackbarHostState.showSnackbar(pastReminderMsg)
            }
            onSaved()
        }
    }

    LaunchedEffect(state.saveError) {
        if (state.saveError) {
            snackbarHostState.showSnackbar(failSaveMsg)
            viewModel.clearSaveError()
        }
    }

    LaunchedEffect(state.validation) {
        val validation = state.validation
        if (!validation.isValid) {
            if (validation.judulError != null ||
                validation.waktuError != null ||
                validation.durasiError != null
            ) {
                scrollState.animateScrollTo(0)
            } else if (validation.lokasiError != null ||
                validation.catatanError != null ||
                validation.ulangSampaiError != null
            ) {
                showMoreOptions = true
                scrollToBottomRequested = true
            }
        }
    }

    LaunchedEffect(scrollToBottomRequested, showMoreOptions) {
        if (scrollToBottomRequested) {
            yield()
            scrollState.animateScrollTo(scrollState.maxValue)
            scrollToBottomRequested = false
        }
    }

    BackHandler {
        when {
            state.isSaving || state.isSaved -> Unit
            state.hasChanges -> showExitDialog = true
            else -> onBack()
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.form_keluar_konfirmasi)) },
            text = { Text(stringResource(R.string.form_keluar_pesan)) },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showExitDialog = false; onBack() }) {
                    Text(stringResource(R.string.ya_keluar))
                }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.tetap_di_sini))
                }
            }
        )
    }

    if (showMulaiDatePicker) {
        val dps = rememberDatePickerState(
            initialSelectedDateMillis = state.mulaiDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showMulaiDatePicker = false },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    dps.selectedDateMillis?.let { m ->
                        viewModel.updateMulaiDate(Instant.ofEpochMilli(m).atZone(ZoneId.of("UTC")).toLocalDate())
                    }
                    showMulaiDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showMulaiDatePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        ) { DatePicker(state = dps) }
    }

    if (showMulaiTimePicker) {
        val tps = rememberTimePickerState(
            initialHour = state.mulaiTime.hour,
            initialMinute = state.mulaiTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showMulaiTimePicker = false },
            title = { Text(stringResource(R.string.pilih_waktu_mulai)) },
            text = { TimePicker(state = tps) },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    viewModel.updateMulaiTime(LocalTime.of(tps.hour, tps.minute))
                    showMulaiTimePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showMulaiTimePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        )
    }

    if (showSelesaiDatePicker) {
        val dps = rememberDatePickerState(
            initialSelectedDateMillis = state.selesaiDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showSelesaiDatePicker = false },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    dps.selectedDateMillis?.let { m ->
                        viewModel.updateSelesaiDate(Instant.ofEpochMilli(m).atZone(ZoneId.of("UTC")).toLocalDate())
                    }
                    showSelesaiDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showSelesaiDatePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        ) { DatePicker(state = dps) }
    }

    if (showSelesaiTimePicker) {
        val tps = rememberTimePickerState(
            initialHour = state.selesaiTime.hour,
            initialMinute = state.selesaiTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showSelesaiTimePicker = false },
            title = { Text(stringResource(R.string.pilih_waktu_selesai)) },
            text = { TimePicker(state = tps) },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    viewModel.updateSelesaiTime(LocalTime.of(tps.hour, tps.minute))
                    showSelesaiTimePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showSelesaiTimePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        )
    }

    if (showUlangSampaiDatePicker) {
        val dps = rememberDatePickerState(
            initialSelectedDateMillis = (state.ulangSampai ?: state.mulaiDate.plusMonths(1))
                .atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showUlangSampaiDatePicker = false },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    dps.selectedDateMillis?.let { m ->
                        viewModel.updateUlangSampai(Instant.ofEpochMilli(m).atZone(ZoneId.of("UTC")).toLocalDate())
                    }
                    showUlangSampaiDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showUlangSampaiDatePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        ) { DatePicker(state = dps) }
    }

    if (showCustomReminderDialog) {
        CustomReminderDialog(
            initialMinutes = customReminderMinutes,
            onDismissRequest = { showCustomReminderDialog = false },
            onConfirm = { onReminderSelected(it) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (state.isEditing) R.string.ubah_agenda else R.string.tambah_agenda))
                },
                navigationIcon = {
                    IconButton(onClick = {
                        when {
                            state.isSaving || state.isSaved -> Unit
                            state.hasChanges -> showExitDialog = true
                            else -> onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.kembali))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    FormSection(title = stringResource(R.string.bagian_detail)) {
                        OutlinedTextField(
                            value = state.judul,
                            onValueChange = viewModel::updateJudul,
                            label = { Text(stringResource(R.string.judul)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = formFieldColors(),
                            isError = state.validation.judulError != null,
                            supportingText = state.validation.judulError?.let { err ->
                                { Text(validationMessage(err), color = MaterialTheme.colorScheme.error) }
                            },
                            singleLine = true
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionLabel(text = stringResource(R.string.kategori))
                            CategorySelector(
                                selected = state.kategori,
                                onSelect = viewModel::updateKategori
                            )
                        }
                    }

                    FormSection(title = stringResource(R.string.bagian_waktu)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PickerField(
                                label = stringResource(R.string.tanggal),
                                value = state.mulaiDate.format(dateFormatter),
                                icon = Icons.Default.CalendarToday,
                                onClick = { showMulaiDatePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                            PickerField(
                                label = stringResource(R.string.jam),
                                value = state.mulaiTime.format(timeFormatter),
                                icon = Icons.Default.AccessTime,
                                onClick = { showMulaiTimePicker = true },
                                modifier = Modifier.width(100.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.waktu_selesai),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.waktu_selesai_bantuan),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(checked = state.hasSelesai, onCheckedChange = viewModel::updateHasSelesai)
                        }

                        AnimatedVisibility(visible = state.hasSelesai) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PickerField(
                                        label = stringResource(R.string.tanggal),
                                        value = state.selesaiDate.format(dateFormatter),
                                        icon = Icons.Default.CalendarToday,
                                        onClick = { showSelesaiDatePicker = true },
                                        modifier = Modifier.weight(1f),
                                        isError = state.validation.waktuError != null ||
                                            state.validation.durasiError != null
                                    )
                                    PickerField(
                                        label = stringResource(R.string.jam),
                                        value = state.selesaiTime.format(timeFormatter),
                                        icon = Icons.Default.AccessTime,
                                        onClick = { showSelesaiTimePicker = true },
                                        modifier = Modifier.width(100.dp),
                                        isError = state.validation.waktuError != null ||
                                            state.validation.durasiError != null
                                    )
                                }
                                state.validation.waktuError?.let { ErrorText(validationMessage(it)) }
                                state.validation.durasiError?.let { ErrorText(validationMessage(it)) }
                            }
                        }
                    }

                    Surface(
                        onClick = { showMoreOptions = !showMoreOptions },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.opsi_lainnya),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.opsi_lainnya_ringkas),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (showMoreOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AnimatedVisibility(visible = showMoreOptions) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.lokasi,
                                    onValueChange = viewModel::updateLokasi,
                                    label = { Text(stringResource(R.string.lokasi)) },
                                    leadingIcon = {
                                        Icon(Icons.Default.LocationOn, contentDescription = null)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = formFieldColors(),
                                    isError = state.validation.lokasiError != null,
                                    supportingText = state.validation.lokasiError?.let { e ->
                                        { Text(validationMessage(e), color = MaterialTheme.colorScheme.error) }
                                    },
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = state.catatan,
                                    onValueChange = viewModel::updateCatatan,
                                    label = { Text(stringResource(R.string.catatan)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = formFieldColors(),
                                    isError = state.validation.catatanError != null,
                                    supportingText = state.validation.catatanError?.let { e ->
                                        { Text(validationMessage(e), color = MaterialTheme.colorScheme.error) }
                                    },
                                    minLines = 3,
                                    maxLines = 5
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SectionLabel(text = stringResource(R.string.pengingat))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        reminderPresets.forEach { minutes ->
                                            SteventsPill(
                                                selected = state.pengingatMenit == minutes,
                                                onClick = { onReminderSelected(minutes) },
                                                label = reminderLabel(minutes)
                                            )
                                        }
                                        SteventsPill(
                                            selected = customReminderMinutes != null,
                                            onClick = { showCustomReminderDialog = true },
                                            label = customReminderMinutes?.let {
                                                stringResource(R.string.kustom_menit, it)
                                            } ?: stringResource(R.string.kustom)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.ulang_mingguan),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Switch(checked = state.ulangMingguan, onCheckedChange = viewModel::updateUlangMingguan)
                                }

                                AnimatedVisibility(visible = state.ulangMingguan) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PickerField(
                                            label = stringResource(R.string.ulang_sampai),
                                            value = state.ulangSampai?.format(dateFormatter)
                                                ?: stringResource(R.string.pilih_tanggal),
                                            icon = Icons.Default.CalendarToday,
                                            onClick = { showUlangSampaiDatePicker = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            isError = state.validation.ulangSampaiError != null
                                        )
                                        state.validation.ulangSampaiError?.let { ErrorText(validationMessage(it)) }
                                        if (state.isEditing && state.ulangMingguan) {
                                            Text(
                                                text = stringResource(R.string.konfirmasi_ubah_berulang),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 16.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = viewModel::save,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !state.isSaving && !state.isSaved
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.simpan),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = title, modifier = Modifier.padding(start = 4.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun PickerField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .border(
                width = 1.dp,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun validationMessage(error: ValidationError): String = stringResource(
    when (error) {
        ValidationError.JUDUL_KOSONG -> R.string.judul_wajib
        ValidationError.JUDUL_TERLALU_PANJANG -> R.string.judul_terlalu_panjang
        ValidationError.WAKTU_TIDAK_VALID -> R.string.selesai_harus_setelah_mulai
        ValidationError.LOKASI_TERLALU_PANJANG -> R.string.lokasi_terlalu_panjang
        ValidationError.CATATAN_TERLALU_PANJANG -> R.string.catatan_terlalu_panjang
        ValidationError.ULANG_SAMPAI_KOSONG -> R.string.ulang_sampai_wajib
        ValidationError.ULANG_SAMPAI_INVALID -> R.string.ulang_sampai_invalid
        ValidationError.DURASI_MELEBIHI_BATAS -> R.string.durasi_melebihi_batas
        ValidationError.DURASI_BERULANG_MELEBIHI_BATAS -> R.string.durasi_berulang_melebihi_batas
    }
)

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.secondary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.secondary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.secondary
)
