package com.kelompok1.stevents.ui.detail

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.domain.NextAgendaHelper
import com.kelompok1.stevents.domain.RecurrenceHelper
import com.kelompok1.stevents.ui.components.StatusBadge
import com.kelompok1.stevents.ui.components.kategoriIcon
import com.kelompok1.stevents.ui.components.kategoriLabel
import com.kelompok1.stevents.ui.components.reminderLabel
import com.kelompok1.stevents.ui.theme.kategoriBgColor
import com.kelompok1.stevents.ui.theme.kategoriColor
import com.kelompok1.stevents.ui.theme.steventsCardShadow
import com.kelompok1.stevents.ui.theme.warningAmberColor
import com.kelompok1.stevents.ui.theme.warningAmberContainerColor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    agendaId: Long,
    tanggalKejadian: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModelFactory(agendaId))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val localeId = Locale.forLanguageTag("id-ID")
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)
    val dateOnlyFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", localeId)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val shareTitle = stringResource(R.string.bagikan_agenda)
    val lokasiLabel = stringResource(R.string.lokasi)
    val catatanLabel = stringResource(R.string.catatan)

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    if (showDeleteDialog) {
        val isRecurring = state.agenda?.ulangMingguan == true
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.konfirmasi_hapus_title)) },
            text = {
                Text(
                    stringResource(
                        if (isRecurring) R.string.konfirmasi_hapus_berulang else R.string.konfirmasi_hapus
                    )
                )
            },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAgenda()
                }) {
                    Text(stringResource(R.string.ya_hapus), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        )
    }

    val agenda = state.agenda
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_agenda)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.kembali))
                    }
                },
                actions = {
                    agenda?.let { currentAgenda ->
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        buildAgendaShareText(
                                            agenda = currentAgenda,
                                            tanggalKejadian = tanggalKejadian,
                                            dateFormatter = dateFormatter,
                                            timeFormatter = timeFormatter,
                                            lokasiLabel = lokasiLabel,
                                            catatanLabel = catatanLabel
                                        )
                                    )
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, shareTitle)
                                )
                            }
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = stringResource(R.string.bagikan)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (agenda != null && !state.isLoading && !state.notFound) {
                DetailActionBar(
                    onEdit = onEdit,
                    onDelete = { showDeleteDialog = true }
                )
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                }
            }
            state.notFound || agenda == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.agenda_tidak_ditemukan),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.kembali))
                        }
                    }
                }
            }
            else -> {
                val occurrence = rememberOccurrence(agenda, tanggalKejadian)
                val now = LocalDateTime.now()
                val status = detailStatus(occurrence, now)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DetailHero(
                        agenda = agenda,
                        occurrence = occurrence,
                        statusText = status?.text,
                        statusContainerColor = status?.containerColor,
                        statusContentColor = status?.contentColor,
                        dateFormatter = dateFormatter,
                        timeFormatter = timeFormatter
                    )

                    val infoRows = buildList {
                        if (agenda.lokasi.isNotBlank()) {
                            add(InfoRowData(Icons.Default.LocationOn, stringResource(R.string.lokasi), agenda.lokasi))
                        }
                        if (agenda.pengingatMenit != null) {
                            add(
                                InfoRowData(
                                    Icons.Default.Notifications,
                                    stringResource(R.string.pengingat),
                                    reminderLabel(agenda.pengingatMenit)
                                )
                            )
                        }
                        if (agenda.ulangMingguan) {
                            add(
                                InfoRowData(
                                    Icons.Default.Repeat,
                                    stringResource(R.string.ulang_mingguan),
                                    stringResource(R.string.ulang_sampai) + ": " +
                                        (agenda.ulangSampai?.format(dateOnlyFormatter) ?: "-")
                                )
                            )
                        }
                        val end = occurrence.selesaiKejadian
                        if (end != null && end.toLocalDate() != occurrence.mulaiKejadian.toLocalDate()) {
                            add(
                                InfoRowData(
                                    Icons.Default.CalendarToday,
                                    stringResource(R.string.selesai),
                                    end.format(dateFormatter) + " \u00b7 " + end.format(timeFormatter)
                                )
                            )
                        }
                        if (agenda.catatan.isNotBlank()) {
                            add(
                                InfoRowData(
                                    Icons.AutoMirrored.Filled.Notes,
                                    stringResource(R.string.catatan),
                                    agenda.catatan
                                )
                            )
                        }
                    }

                    if (infoRows.isNotEmpty()) {
                        InfoCard(rows = infoRows)
                    }

                    if (agenda.ulangMingguan) {
                        RecurringNote()
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

private fun buildAgendaShareText(
    agenda: AgendaEntity,
    tanggalKejadian: String,
    dateFormatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter,
    lokasiLabel: String,
    catatanLabel: String
): String {
    val tanggal = runCatching { LocalDate.parse(tanggalKejadian) }.getOrNull()
        ?: agenda.mulai.toLocalDate()
    val mulai = agenda.mulai.toLocalTime()
    val selesai = agenda.selesai?.toLocalTime()

    return buildString {
        appendLine(agenda.judul)
        append(tanggal.format(dateFormatter))
        append(" \u00b7 ")
        append(mulai.format(timeFormatter))
        if (selesai != null && selesai != mulai) {
            append("\u2013")
            append(selesai.format(timeFormatter))
        }
        if (agenda.lokasi.isNotBlank()) {
            appendLine()
            append(lokasiLabel)
            append(": ")
            append(agenda.lokasi)
        }
        if (agenda.catatan.isNotBlank()) {
            appendLine()
            append(catatanLabel)
            append(": ")
            append(agenda.catatan)
        }
    }.trimEnd()
}

@Composable
private fun rememberOccurrence(agenda: AgendaEntity, tanggalKejadian: String): AgendaOccurrence {
    val tapDate = remember(tanggalKejadian) {
        runCatching { LocalDate.parse(tanggalKejadian) }.getOrNull() ?: LocalDate.now()
    }
    return remember(agenda, tapDate) {
        RecurrenceHelper.expandOccurrences(agenda, tapDate, tapDate)
            .maxByOrNull { it.mulaiKejadian }
            ?: AgendaOccurrence(
                agenda = agenda,
                tanggalKejadian = agenda.mulai.toLocalDate(),
                mulaiKejadian = agenda.mulai,
                selesaiKejadian = agenda.selesai
            )
    }
}

private data class DetailStatus(
    val text: String,
    val containerColor: Color,
    val contentColor: Color
)

@Composable
private fun detailStatus(occurrence: AgendaOccurrence, now: LocalDateTime): DetailStatus? {
    return when {
        NextAgendaHelper.isOngoing(occurrence, now) -> DetailStatus(
            text = stringResource(R.string.berlangsung),
            containerColor = warningAmberContainerColor(),
            contentColor = warningAmberColor()
        )
        NextAgendaHelper.isPast(occurrence, now) -> DetailStatus(
            text = stringResource(R.string.selesai),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else -> DetailStatus(
            text = stringResource(R.string.akan_datang),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun DetailHero(
    agenda: AgendaEntity,
    occurrence: AgendaOccurrence,
    statusText: String?,
    statusContainerColor: Color?,
    statusContentColor: Color?,
    dateFormatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter
) {
    val categoryColor = kategoriColor(agenda.kategori)
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(kategoriBgColor(agenda.kategori))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-40).dp)
                .size(150.dp)
                .clip(CircleShape)
                .background(categoryColor.copy(alpha = 0.12f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = kategoriIcon(agenda.kategori),
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = kategoriLabel(agenda.kategori),
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryColor
                    )
                }
                if (statusText != null && statusContainerColor != null && statusContentColor != null) {
                    StatusBadge(
                        text = statusText,
                        containerColor = statusContainerColor,
                        contentColor = statusContentColor
                    )
                }
            }

            Text(
                text = agenda.judul,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = occurrence.mulaiKejadian.format(dateFormatter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = categoryColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildString {
                            append(occurrence.mulaiKejadian.format(timeFormatter))
                            occurrence.selesaiKejadian?.let {
                                append(" \u2013 ")
                                append(it.format(timeFormatter))
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private data class InfoRowData(
    val icon: ImageVector,
    val label: String,
    val value: String
)

@Composable
private fun InfoCard(rows: List<InfoRowData>) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .steventsCardShadow(elevation = 6.dp, shape = shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            rows.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = row.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = row.value,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecurringNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(warningAmberContainerColor())
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.Repeat,
            contentDescription = null,
            tint = warningAmberColor(),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.catatan_berulang_detail),
            style = MaterialTheme.typography.bodySmall,
            color = warningAmberColor()
        )
    }
}

@Composable
private fun DetailActionBar(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.hapus))
            }
            Button(
                onClick = onEdit,
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ubah),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
