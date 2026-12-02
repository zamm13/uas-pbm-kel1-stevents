package com.kelompok1.stevents.domain

import com.kelompok1.stevents.data.AgendaEntity
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

sealed interface RelativeTime {
    data class Minutes(val minutes: Long) : RelativeTime
    data class Hours(val hours: Long) : RelativeTime
    data class Tomorrow(val time: String) : RelativeTime
    data class Later(val dayName: String, val time: String) : RelativeTime
}

object NextAgendaHelper {
    private val localeId = Locale.forLanguageTag("id-ID")
    private val dotTimeFormatter = DateTimeFormatter.ofPattern("HH.mm")

    fun findNextAgenda(
        agendas: List<AgendaEntity>,
        now: LocalDateTime
    ): AgendaOccurrence? {
        val rangeStart = now.toLocalDate()
        val rangeEnd = rangeStart.plusDays(7)
        val limit = now.plusDays(7)

        return agendas
            .flatMap { RecurrenceHelper.expandOccurrences(it, rangeStart, rangeEnd) }
            .filter { occ ->
                occ.mulaiKejadian.isAfter(now) && !occ.mulaiKejadian.isAfter(limit)
            }
            .minWithOrNull(compareBy({ it.mulaiKejadian }, { it.agenda.judul }))
    }

    fun relativeTime(target: LocalDateTime, now: LocalDateTime): RelativeTime {
        val minutesUntil = Duration.between(now, target).toMinutes()
        return when {
            minutesUntil < 60 -> RelativeTime.Minutes(minutesUntil.coerceAtLeast(1))
            target.toLocalDate() == now.toLocalDate() -> {
                RelativeTime.Hours(Duration.between(now, target).toHours().coerceAtLeast(1))
            }
            target.toLocalDate() == now.toLocalDate().plusDays(1) -> {
                RelativeTime.Tomorrow(target.format(dotTimeFormatter))
            }
            else -> {
                RelativeTime.Later(
                    dayName = target.dayOfWeek.getDisplayName(TextStyle.FULL, localeId),
                    time = target.format(dotTimeFormatter)
                )
            }
        }
    }

    fun isOngoing(occurrence: AgendaOccurrence, now: LocalDateTime): Boolean {
        val end = occurrence.selesaiKejadian ?: return false
        return !now.isBefore(occurrence.mulaiKejadian) && now.isBefore(end)
    }

    fun isPast(occurrence: AgendaOccurrence, now: LocalDateTime): Boolean {
        val end = occurrence.selesaiKejadian
        return if (end != null) !now.isBefore(end) else occurrence.mulaiKejadian.isBefore(now)
    }
}
