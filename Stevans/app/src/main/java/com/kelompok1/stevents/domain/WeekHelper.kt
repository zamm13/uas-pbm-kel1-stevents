package com.kelompok1.stevents.domain

import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object WeekHelper {
    private val localeId = Locale.forLanguageTag("id-ID")
    private val fullMonthFormatter = DateTimeFormatter.ofPattern("MMMM", localeId)
    private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM", localeId)

    fun getWeekStart(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun getWeekEnd(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    fun getWeekRange(date: LocalDate): Pair<LocalDate, LocalDate> =
        getWeekStart(date) to getWeekEnd(date)

    fun getCurrentWeekRange(clock: Clock = Clock.systemDefaultZone()): Pair<LocalDate, LocalDate> =
        getWeekRange(LocalDate.now(clock))

    fun formatWeekRange(start: LocalDate, end: LocalDate): String {
        return when {
            start.year != end.year -> {
                val startMonth = start.format(shortMonthFormatter).replace(".", "")
                val endMonth = end.format(shortMonthFormatter).replace(".", "")
                "${start.dayOfMonth} $startMonth ${start.year} – ${end.dayOfMonth} $endMonth ${end.year}"
            }
            start.month != end.month -> {
                val startMonth = start.format(shortMonthFormatter).replace(".", "")
                val endMonth = end.format(shortMonthFormatter).replace(".", "")
                "${start.dayOfMonth} $startMonth – ${end.dayOfMonth} $endMonth ${end.year}"
            }
            else -> {
                val month = end.format(fullMonthFormatter)
                "${start.dayOfMonth}–${end.dayOfMonth} $month ${end.year}"
            }
        }
    }
}
