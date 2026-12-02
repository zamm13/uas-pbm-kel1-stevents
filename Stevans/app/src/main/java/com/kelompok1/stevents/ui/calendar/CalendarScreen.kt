package com.kelompok1.stevents.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.ui.components.AgendaCard
import com.kelompok1.stevents.ui.components.AgendaListSkeleton
import com.kelompok1.stevents.ui.components.CategoryFilterRow
import com.kelompok1.stevents.ui.components.EmptyCalendarIllustration
import com.kelompok1.stevents.ui.components.LoadErrorState
import com.kelompok1.stevents.ui.components.StatusBadge
import com.kelompok1.stevents.ui.theme.kategoriColor
import com.kelompok1.stevents.ui.theme.steventsCardShadow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.ceil

@Composable
fun CalendarScreen(
    onAddClick: () -> Unit,
    onAgendaClick: (Long, String) -> Unit,
    viewModel: CalendarViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.tambah_agenda))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "month_header") {
                MonthHeader(
                    currentMonth = state.currentMonth,
                    onPreviousMonth = { viewModel.changeMonth(state.currentMonth.minusMonths(1)) },
                    onNextMonth = { viewModel.changeMonth(state.currentMonth.plusMonths(1)) },
                    onTodayClick = viewModel::goToToday
                )
            }

            item(key = "filter") {
                CategoryFilterRow(
                    selectedFilter = state.selectedFilter,
                    onSelectFilter = viewModel::setFilter
                )
            }

            item(key = "calendar") {
                CalendarCard(
                    currentMonth = state.currentMonth,
                    selectedDate = state.selectedDate,
                    categoriesByDate = state.categoriesByDate,
                    onDateClick = viewModel::selectDate
                )
            }

            item(key = "selected_header") {
                SelectedDateHeader(
                    selectedDate = state.selectedDate,
                    count = state.selectedDateOccurrences.size
                )
            }

            when {
                state.isLoading -> {
                    item(key = "skeleton") {
                        AgendaListSkeleton(modifier = Modifier.padding(top = 2.dp))
                    }
                }
                state.hasError -> {
                    item(key = "error") {
                        LoadErrorState(
                            message = stringResource(R.string.gagal_memuat_agenda),
                            retryLabel = stringResource(R.string.coba_lagi),
                            onRetry = viewModel::retry
                        )
                    }
                }
                state.selectedDateOccurrences.isEmpty() -> {
                    item(key = "empty") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmptyCalendarIllustration(modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = stringResource(R.string.tidak_ada_agenda),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    items(
                        state.selectedDateOccurrences,
                        key = { "${it.agenda.id}_${it.tanggalKejadian}_${it.mulaiKejadian}" }
                    ) { occurrence ->
                        CalendarAgendaRow(
                            occurrence = occurrence,
                            onClick = {
                                onAgendaClick(occurrence.agenda.id, occurrence.tanggalKejadian.toString())
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit
) {
    val localeId = Locale.forLanguageTag("id-ID")
    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL, localeId)
        .replaceFirstChar { it.uppercase() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                Icons.Default.ChevronLeft,
                contentDescription = stringResource(R.string.bulan_sebelumnya)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = monthName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = currentMonth.year.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            onClick = onTodayClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.height(40.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.hari_ini),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        IconButton(onClick = onNextMonth) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.bulan_berikutnya)
            )
        }
    }
}

@Composable
private fun CalendarCard(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    categoriesByDate: Map<LocalDate, List<Kategori>>,
    onDateClick: (LocalDate) -> Unit
) {
    val localeId = Locale.forLanguageTag("id-ID")
    val shape = RoundedCornerShape(20.dp)
    val today = LocalDate.now()
    val daysOfWeek = listOf(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .steventsCardShadow(elevation = 6.dp, shape = shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                daysOfWeek.forEach { day ->
                    Text(
                        text = day.getDisplayName(TextStyle.SHORT, localeId),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            CalendarGrid(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                today = today,
                categoriesByDate = categoriesByDate,
                onDateClick = onDateClick
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    categoriesByDate: Map<LocalDate, List<Kategori>>,
    onDateClick: (LocalDate) -> Unit
) {
    val startOffset = currentMonth.atDay(1).dayOfWeek.value - 1
    val daysInMonth = currentMonth.lengthOfMonth()
    val totalCells = startOffset + daysInMonth
    val rows = ceil(totalCells / 7f).toInt()

    Column {
        repeat(rows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val cellIndex = row * 7 + column
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (cellIndex in startOffset until startOffset + daysInMonth) {
                            val day = currentMonth.atDay(cellIndex - startOffset + 1)
                            DayCell(
                                day = day,
                                isSelected = day == selectedDate,
                                isToday = day == today,
                                categories = categoriesByDate[day].orEmpty(),
                                onClick = { onDateClick(day) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    categories: List<Kategori>,
    onClick: () -> Unit
) {
    val numberColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val dotColor = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(3.dp)
            .clip(CircleShape)
            .then(
                when {
                    isSelected -> Modifier.background(MaterialTheme.colorScheme.primary)
                    isToday -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                    else -> Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                color = numberColor,
                fontSize = 13.sp
            )
            if (categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (categories.size > 3) {
                        categories.take(2).forEach { kategori ->
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) dotColor else kategoriColor(kategori))
                            )
                        }
                        Text(
                            text = "+",
                            fontSize = 9.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) dotColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        categories.forEach { kategori ->
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) dotColor else kategoriColor(kategori))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDateHeader(
    selectedDate: LocalDate,
    count: Int
) {
    val localeId = Locale.forLanguageTag("id-ID")
    val dayName = selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, localeId)
    val dateText = selectedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", localeId))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (count > 0) {
            StatusBadge(
                text = stringResource(R.string.jumlah_agenda, count),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CalendarAgendaRow(
    occurrence: AgendaOccurrence,
    onClick: () -> Unit
) {
    AgendaCard(
        occurrence = occurrence,
        now = LocalDateTime.now(),
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}
