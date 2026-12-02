package com.kelompok1.stevents.ui.week

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.domain.NextAgendaHelper
import com.kelompok1.stevents.domain.RelativeTime
import com.kelompok1.stevents.domain.WeekHelper
import com.kelompok1.stevents.ui.components.AgendaCard
import com.kelompok1.stevents.ui.components.AgendaListSkeleton
import com.kelompok1.stevents.ui.components.CategoryBadge
import com.kelompok1.stevents.ui.components.CategoryFilterRow
import com.kelompok1.stevents.ui.components.DayHeader
import com.kelompok1.stevents.ui.components.EmptyCalendarIllustration
import com.kelompok1.stevents.ui.components.LoadErrorState
import com.kelompok1.stevents.ui.components.SectionLabel
import com.kelompok1.stevents.ui.components.StatusBadge
import com.kelompok1.stevents.ui.components.kategoriLabel
import com.kelompok1.stevents.ui.theme.steventsCardShadow
import com.kelompok1.stevents.ui.theme.steventsHeaderGradient
import com.kelompok1.stevents.ui.theme.warningAmberColor
import com.kelompok1.stevents.ui.theme.warningAmberContainerColor
import kotlinx.coroutines.flow.collect
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WeekScreen(
    onAddClick: () -> Unit,
    onAgendaClick: (Long, String) -> Unit,
    viewModel: WeekViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val showFab = !state.isLoading && state.hasAnyAgendaInWeek
    val listState = rememberLazyListState()
    var hasScrolledToToday by rememberSaveable { mutableStateOf(false) }
    var hasUserDragged by remember { mutableStateOf(false) }
    var lastFilter by remember { mutableStateOf<Kategori?>(state.selectedFilter) }

    val isListVisible = !state.isLoading && state.hasAnyAgendaInWeek &&
        (state.selectedFilter == null || state.occurrencesByDay.isNotEmpty())
    val headerCollapsed by remember(isListVisible) {
        derivedStateOf {
            isListVisible && hasUserDragged &&
                (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 96)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshNow()
    }

    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                hasUserDragged = true
            }
        }
    }

    LaunchedEffect(state.selectedFilter) {
        if (state.selectedFilter != lastFilter) {
            lastFilter = state.selectedFilter
            hasScrolledToToday = true
            hasUserDragged = false
            if (listState.layoutInfo.totalItemsCount > 0) {
                listState.scrollToItem(0)
            }
        }
    }

    LaunchedEffect(isListVisible) {
        if (!isListVisible) {
            hasUserDragged = false
        }
    }

    val visibleDays = buildList {
        var d = state.weekStart
        while (!d.isAfter(state.weekEnd)) {
            val hasOcc = !state.occurrencesByDay[d].isNullOrEmpty()
            if (hasOcc || d == state.today) {
                add(d)
            }
            d = d.plusDays(1)
        }
    }

    LaunchedEffect(state.isLoading, visibleDays.size) {
        if (!state.isLoading && !hasScrolledToToday && visibleDays.isNotEmpty()) {
            val todayIndex = visibleDays.indexOf(state.today)
            if (todayIndex >= 0) {
                var itemIndex = 0
                for (index in 0 until todayIndex) {
                    itemIndex += 1
                    val occs = state.occurrencesByDay[visibleDays[index]]
                    itemIndex += if (occs.isNullOrEmpty()) 1 else occs.size
                }
                listState.scrollToItem(itemIndex)
            }
            hasScrolledToToday = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter = fadeIn(tween(160)) +
                    scaleIn(animationSpec = tween(180), initialScale = 0.85f),
                exit = ExitTransition.None
            ) {
                FloatingActionButton(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.tambah_agenda))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            WeekHeader(
                weekStart = state.weekStart,
                weekEnd = state.weekEnd,
                nextAgenda = state.nextAgenda,
                now = state.now,
                collapsed = headerCollapsed,
                onNextAgendaClick = { occurrence ->
                    onAgendaClick(occurrence.agenda.id, occurrence.tanggalKejadian.toString())
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            CategoryFilterRow(
                selectedFilter = state.selectedFilter,
                onSelectFilter = viewModel::setFilter
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    AgendaListSkeleton(modifier = Modifier.padding(top = 4.dp))
                }
                state.hasError -> {
                    LoadErrorState(
                        message = stringResource(R.string.gagal_memuat_agenda),
                        retryLabel = stringResource(R.string.coba_lagi),
                        onRetry = viewModel::retry
                    )
                }
                !state.hasAnyAgendaInWeek -> {
                    EmptyWeekState(
                        message = stringResource(R.string.belum_ada_agenda_minggu_ini),
                        actionLabel = stringResource(R.string.tambah_agenda),
                        onAction = onAddClick,
                        actionIcon = Icons.Default.Add
                    )
                }
                state.selectedFilter != null && state.occurrencesByDay.isEmpty() -> {
                    val catName = kategoriLabel(state.selectedFilter!!)
                    EmptyFilterState(
                        message = stringResource(R.string.tidak_ada_agenda_kategori_minggu_ini, catName),
                        onShowAll = { viewModel.setFilter(null) }
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        visibleDays.forEach { day ->
                            val isToday = day == state.today
                            stickyHeader(key = "header_$day") {
                                DayHeader(day = day, isToday = isToday)
                            }
                            val occurrences = state.occurrencesByDay[day].orEmpty()
                            if (occurrences.isEmpty() && isToday) {
                                item(key = "empty_today_$day") {
                                    Text(
                                        text = stringResource(R.string.tidak_ada_agenda_hari_ini),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                    )
                                }
                            } else {
                                items(
                                    occurrences,
                                    key = { "${it.agenda.id}_${it.tanggalKejadian}_${it.mulaiKejadian}" }
                                ) { occurrence ->
                                    AgendaCard(
                                        occurrence = occurrence,
                                        now = state.now,
                                        onClick = {
                                            onAgendaClick(
                                                occurrence.agenda.id,
                                                occurrence.tanggalKejadian.toString()
                                            )
                                        },
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekHeader(
    weekStart: java.time.LocalDate,
    weekEnd: java.time.LocalDate,
    nextAgenda: AgendaOccurrence?,
    now: LocalDateTime,
    collapsed: Boolean,
    onNextAgendaClick: (AgendaOccurrence) -> Unit
) {
    var lastOccurrence by remember { mutableStateOf<AgendaOccurrence?>(null) }

    LaunchedEffect(nextAgenda) {
        if (nextAgenda != null) {
            lastOccurrence = nextAgenda
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(steventsHeaderGradient())
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.06f),
                    radius = size.width * 0.72f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent),
                    center = Offset(-size.width * 0.04f, size.height),
                    radius = size.width * 0.50f
                )
            )
        }
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.minggu_ini),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = WeekHelper.formatWeekRange(weekStart, weekEnd),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )

            AnimatedVisibility(
                visible = nextAgenda != null && !collapsed,
                enter = fadeIn(tween(180)) +
                    expandVertically(animationSpec = tween(220), expandFrom = Alignment.Top),
                exit = fadeOut(tween(110)) +
                    shrinkVertically(animationSpec = tween(180), shrinkTowards = Alignment.Top)
            ) {
                val occurrence = nextAgenda ?: lastOccurrence
                if (occurrence != null) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        NextAgendaCard(
                            occurrence = occurrence,
                            now = now,
                            onClick = { onNextAgendaClick(occurrence) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextAgendaCard(
    occurrence: AgendaOccurrence,
    now: LocalDateTime,
    onClick: () -> Unit
) {
    val agenda = occurrence.agenda
    val shape = RoundedCornerShape(20.dp)
    val relativeTime = relativeTimeLabel(
        NextAgendaHelper.relativeTime(occurrence.mulaiKejadian, now)
    )
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .steventsCardShadow(elevation = 10.dp, shape = shape)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(text = stringResource(R.string.agenda_berikutnya))
                CategoryBadge(kategori = agenda.kategori)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = agenda.judul,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(
                    text = relativeTime,
                    containerColor = warningAmberContainerColor(),
                    contentColor = warningAmberColor()
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = buildString {
                        append(occurrence.mulaiKejadian.format(timeFormatter))
                        if (agenda.lokasi.isNotBlank()) {
                            append(" \u00b7 ")
                            append(agenda.lokasi)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun relativeTimeLabel(relativeTime: RelativeTime): String = when (relativeTime) {
    is RelativeTime.Minutes -> stringResource(R.string.menit_lagi, relativeTime.minutes)
    is RelativeTime.Hours -> stringResource(R.string.jam_lagi, relativeTime.hours)
    is RelativeTime.Tomorrow -> stringResource(R.string.besok_pukul, relativeTime.time)
    is RelativeTime.Later -> stringResource(
        R.string.hari_pukul,
        relativeTime.dayName,
        relativeTime.time
    )
}

@Composable
private fun EmptyWeekState(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    actionIcon: ImageVector? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.38f))
        EmptyCalendarIllustration()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onAction,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (actionIcon != null) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(actionLabel, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.weight(0.62f))
    }
}

@Composable
private fun EmptyFilterState(
    message: String,
    onShowAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.36f))
        EmptyCalendarIllustration(modifier = Modifier.size(76.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onShowAll,
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.secondary
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.tampilkan_semua),
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.weight(0.64f))
    }
}
