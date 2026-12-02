package com.kelompok1.stevents.domain

import com.kelompok1.stevents.data.AgendaEntity
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId

object ReminderTimeHelper {
    fun getNextReminderTime(
        agenda: AgendaEntity,
        now: LocalDateTime
    ): Pair<LocalDateTime, LocalDateTime>? {
        val minutes = agenda.pengingatMenit ?: return null

        if (!agenda.ulangMingguan) {
            val reminderTime = agenda.mulai.minusMinutes(minutes.toLong())
            return if (reminderTime.isAfter(now)) reminderTime to agenda.mulai else null
        }

        val endRepeat = agenda.ulangSampai ?: agenda.mulai.toLocalDate()
        var currentStart = agenda.mulai

        while (!currentStart.toLocalDate().isAfter(endRepeat)) {
            val reminderTime = currentStart.minusMinutes(minutes.toLong())
            if (reminderTime.isAfter(now)) {
                return reminderTime to currentStart
            }
            currentStart = currentStart.plusWeeks(1)
        }
        return null
    }

    fun getNextReminderTime(
        agenda: AgendaEntity,
        clock: Clock = Clock.systemDefaultZone()
    ): Pair<LocalDateTime, LocalDateTime>? = getNextReminderTime(agenda, LocalDateTime.now(clock))

    fun toEpochMillis(
        dateTime: LocalDateTime,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long = dateTime.atZone(zoneId).toInstant().toEpochMilli()
}
