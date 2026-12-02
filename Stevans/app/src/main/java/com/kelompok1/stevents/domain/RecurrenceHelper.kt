package com.kelompok1.stevents.domain

import com.kelompok1.stevents.data.AgendaEntity
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

data class AgendaOccurrence(
    val agenda: AgendaEntity,
    val tanggalKejadian: LocalDate,
    val mulaiKejadian: LocalDateTime,
    val selesaiKejadian: LocalDateTime?
)

object RecurrenceHelper {
    fun expandOccurrences(
        agenda: AgendaEntity,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ): List<AgendaOccurrence> {
        val results = mutableListOf<AgendaOccurrence>()

        if (!agenda.ulangMingguan) {
            val agendaStartDate = agenda.mulai.toLocalDate()
            val agendaEndDate = getEndDateForOccurrence(agenda.mulai, agenda.selesai)

            if (!agendaEndDate.isBefore(rangeStart) && !agendaStartDate.isAfter(rangeEnd)) {
                var date = maxOf(agendaStartDate, rangeStart)
                val lastDate = minOf(agendaEndDate, rangeEnd)
                while (!date.isAfter(lastDate)) {
                    results.add(
                        AgendaOccurrence(
                            agenda = agenda,
                            tanggalKejadian = date,
                            mulaiKejadian = agenda.mulai,
                            selesaiKejadian = agenda.selesai
                        )
                    )
                    date = date.plusDays(1)
                }
            }
        } else {
            val endRepeat = agenda.ulangSampai ?: agenda.mulai.toLocalDate()
            val duration = agenda.selesai?.let { Duration.between(agenda.mulai, it) }
            var currentStart = agenda.mulai

            while (!currentStart.toLocalDate().isAfter(endRepeat)) {
                val currentEnd = duration?.let { currentStart.plus(it) }
                val occStartDate = currentStart.toLocalDate()
                val occEndDate = getEndDateForOccurrence(currentStart, currentEnd)

                if (!occEndDate.isBefore(rangeStart) && !occStartDate.isAfter(rangeEnd)) {
                    var date = maxOf(occStartDate, rangeStart)
                    val lastDate = minOf(occEndDate, rangeEnd)
                    while (!date.isAfter(lastDate)) {
                        results.add(
                            AgendaOccurrence(
                                agenda = agenda,
                                tanggalKejadian = date,
                                mulaiKejadian = currentStart,
                                selesaiKejadian = currentEnd
                            )
                        )
                        date = date.plusDays(1)
                    }
                }
                currentStart = currentStart.plusWeeks(1)
            }
        }

        return results
    }

    private fun getEndDateForOccurrence(start: LocalDateTime, end: LocalDateTime?): LocalDate {
        if (end == null) return start.toLocalDate()
        // If an agenda ends at exactly 00:00, that date is not counted
        return if (end.hour == 0 && end.minute == 0 && end.toLocalDate().isAfter(start.toLocalDate())) {
            end.toLocalDate().minusDays(1)
        } else {
            end.toLocalDate()
        }
    }
}
