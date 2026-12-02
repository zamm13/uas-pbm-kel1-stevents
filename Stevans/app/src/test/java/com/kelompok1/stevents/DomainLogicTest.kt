package com.kelompok1.stevents

import com.kelompok1.stevents.data.AgendaEntity
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.domain.AgendaOccurrence
import com.kelompok1.stevents.domain.AgendaValidation
import com.kelompok1.stevents.domain.NextAgendaHelper
import com.kelompok1.stevents.domain.RecurrenceHelper
import com.kelompok1.stevents.domain.RelativeTime
import com.kelompok1.stevents.domain.ReminderTimeHelper
import com.kelompok1.stevents.domain.WeekHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class DomainLogicTest {

    @Test
    fun weekHelper_returnsMondayToSunday() {
        val wednesday = LocalDate.of(2026, 11, 25)
        val (start, end) = WeekHelper.getWeekRange(wednesday)
        assertEquals(LocalDate.of(2026, 11, 23), start)
        assertEquals(LocalDate.of(2026, 11, 29), end)
    }

    @Test
    fun weekHelper_formatsSameMonthCrossMonthAndCrossYear() {
        assertEquals(
            "23–29 November 2026",
            WeekHelper.formatWeekRange(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29))
        )
        assertEquals(
            "30 Nov – 6 Des 2026",
            WeekHelper.formatWeekRange(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 6))
        )
        assertEquals(
            "28 Des 2026 – 3 Jan 2027",
            WeekHelper.formatWeekRange(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3))
        )
    }

    @Test
    fun validation_rejectsBlankTitleAndInvalidEndTime() {
        val start = LocalDateTime.of(2026, 11, 27, 8, 0)
        val invalid = AgendaValidation.validate(
            judul = "   ",
            mulai = start,
            selesai = start,
            lokasi = "",
            catatan = "",
            ulangMingguan = false,
            ulangSampai = null
        )
        assertFalse(invalid.isValid)
        assertNotNull(invalid.judulError)
        assertNotNull(invalid.waktuError)
    }

    @Test
    fun validation_accepts100CharTitleAndRejects101CharTitle() {
        val start = LocalDateTime.of(2026, 11, 27, 8, 0)
        val valid100 = AgendaValidation.validate(
            judul = "a".repeat(100),
            mulai = start,
            selesai = null,
            lokasi = "",
            catatan = "",
            ulangMingguan = false,
            ulangSampai = null
        )
        assertTrue(valid100.isValid)

        val invalid101 = AgendaValidation.validate(
            judul = "a".repeat(101),
            mulai = start,
            selesai = null,
            lokasi = "",
            catatan = "",
            ulangMingguan = false,
            ulangSampai = null
        )
        assertFalse(invalid101.isValid)
        assertNotNull(invalid101.judulError)
    }

    @Test
    fun validation_enforcesDurationAndRecurrenceLimits() {
        val start = LocalDateTime.of(2026, 11, 27, 8, 0)
        val tooLongRecurring = AgendaValidation.validate(
            judul = "Kuliah",
            mulai = start,
            selesai = start.plusDays(7),
            lokasi = "",
            catatan = "",
            ulangMingguan = true,
            ulangSampai = start.toLocalDate().plusMonths(1)
        )
        assertFalse(tooLongRecurring.isValid)
        assertNotNull(tooLongRecurring.durasiError)

        val overOneYear = AgendaValidation.validate(
            judul = "Kuliah",
            mulai = start,
            selesai = start.plusHours(2),
            lokasi = "",
            catatan = "",
            ulangMingguan = true,
            ulangSampai = start.toLocalDate().plusYears(1).plusDays(1)
        )
        assertFalse(overOneYear.isValid)
        assertNotNull(overOneYear.ulangSampaiError)
    }

    @Test
    fun validation_durationLimitsUseExactDurations() {
        val start = LocalDateTime.of(2026, 11, 27, 8, 0)

        val exactly30Days = AgendaValidation.validate(
            judul = "Konferensi",
            mulai = start,
            selesai = start.plusDays(30),
            lokasi = "",
            catatan = "",
            ulangMingguan = false,
            ulangSampai = null
        )
        assertTrue(exactly30Days.isValid)

        val over30Days = AgendaValidation.validate(
            judul = "Konferensi",
            mulai = start,
            selesai = start.plusDays(30).plusMinutes(1),
            lokasi = "",
            catatan = "",
            ulangMingguan = false,
            ulangSampai = null
        )
        assertFalse(over30Days.isValid)
        assertNotNull(over30Days.durasiError)

        val under7DaysRecurring = AgendaValidation.validate(
            judul = "Kuliah",
            mulai = start,
            selesai = start.plusDays(7).minusMinutes(1),
            lokasi = "",
            catatan = "",
            ulangMingguan = true,
            ulangSampai = start.toLocalDate().plusMonths(1)
        )
        assertTrue(under7DaysRecurring.isValid)
    }

    @Test
    fun validation_ignoresTrailingWhitespaceForLocationAndNotes() {
        val start = LocalDateTime.of(2026, 11, 27, 8, 0)
        val result = AgendaValidation.validate(
            judul = "Kuliah",
            mulai = start,
            selesai = null,
            lokasi = " ".repeat(101),
            catatan = " ".repeat(501),
            ulangMingguan = false,
            ulangSampai = null
        )
        assertTrue(result.isValid)
    }

    @Test
    fun recurrence_crossMidnightSundayToMonday_appearsInBothWeeks() {
        val agenda = AgendaEntity(
            id = 1L,
            judul = "Lembur Tugas",
            kategori = Kategori.KULIAH,
            mulai = LocalDateTime.of(2026, 11, 29, 23, 0),
            selesai = LocalDateTime.of(2026, 11, 30, 1, 0)
        )
        val week1 = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 11, 23),
            LocalDate.of(2026, 11, 29)
        )
        val week2 = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 11, 30),
            LocalDate.of(2026, 12, 6)
        )
        assertEquals(1, week1.size)
        assertEquals(LocalDate.of(2026, 11, 29), week1[0].tanggalKejadian)
        assertEquals(1, week2.size)
        assertEquals(LocalDate.of(2026, 11, 30), week2[0].tanggalKejadian)
    }

    @Test
    fun recurrence_endsAtMidnight_doesNotCountNextDay() {
        val agenda = AgendaEntity(
            id = 2L,
            judul = "Acara Malam",
            kategori = Kategori.ACARA,
            mulai = LocalDateTime.of(2026, 11, 29, 20, 0),
            selesai = LocalDateTime.of(2026, 11, 30, 0, 0)
        )
        val occs = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 11, 29),
            LocalDate.of(2026, 11, 30)
        )
        assertEquals(1, occs.size)
        assertEquals(LocalDate.of(2026, 11, 29), occs[0].tanggalKejadian)
    }

    @Test
    fun recurrence_weeklyAcrossYearBoundary_stopsAtEndDateInclusive() {
        val agenda = AgendaEntity(
            id = 3L,
            judul = "Rapat Organisasi",
            kategori = Kategori.ORGANISASI,
            mulai = LocalDateTime.of(2026, 12, 21, 10, 0),
            ulangMingguan = true,
            ulangSampai = LocalDate.of(2027, 1, 4)
        )
        val occs = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2027, 1, 31)
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 28),
                LocalDate.of(2027, 1, 4)
            ),
            occs.map { it.tanggalKejadian }
        )
    }

    @Test
    fun recurrence_weeklyMultiDayOccurrence_appearsOnEverySpanningDay() {
        val agenda = AgendaEntity(
            id = 6L,
            judul = "Lembur",
            kategori = Kategori.ORGANISASI,
            mulai = LocalDateTime.of(2026, 11, 23, 23, 0),
            selesai = LocalDateTime.of(2026, 11, 24, 1, 0),
            ulangMingguan = true,
            ulangSampai = LocalDate.of(2026, 12, 7)
        )

        val tuesdayOnly = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 11, 24),
            LocalDate.of(2026, 11, 24)
        )
        assertEquals(1, tuesdayOnly.size)
        assertEquals(LocalDateTime.of(2026, 11, 23, 23, 0), tuesdayOnly[0].mulaiKejadian)

        val nextWeek = RecurrenceHelper.expandOccurrences(
            agenda,
            LocalDate.of(2026, 11, 30),
            LocalDate.of(2026, 12, 6)
        )
        assertEquals(
            listOf(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 1)),
            nextWeek.map { it.tanggalKejadian }
        )
    }

    @Test
    fun nextAgendaHelper_skipsPastAndPicksSoonestFutureAgenda() {
        val now = LocalDateTime.of(2026, 11, 27, 10, 0)
        val past = AgendaEntity(
            id = 7L,
            judul = "Sudah Lewat",
            kategori = Kategori.KULIAH,
            mulai = LocalDateTime.of(2026, 11, 27, 9, 0),
            selesai = LocalDateTime.of(2026, 11, 27, 9, 30)
        )
        val soon = AgendaEntity(
            id = 8L,
            judul = "Rapat",
            kategori = Kategori.ORGANISASI,
            mulai = LocalDateTime.of(2026, 11, 27, 13, 0)
        )

        val next = NextAgendaHelper.findNextAgenda(listOf(past, soon), now)
        assertNotNull(next)
        assertEquals("Rapat", next!!.agenda.judul)
    }

    @Test
    fun nextAgendaHelper_formatsRelativeTimesAndStatuses() {
        val now = LocalDateTime.of(2026, 11, 27, 10, 0) // Jumat
        assertEquals(RelativeTime.Minutes(45), NextAgendaHelper.relativeTime(now.plusMinutes(45), now))
        assertEquals(RelativeTime.Hours(2), NextAgendaHelper.relativeTime(now.plusHours(2), now))
        assertEquals(
            RelativeTime.Tomorrow("09.00"),
            NextAgendaHelper.relativeTime(LocalDateTime.of(2026, 11, 28, 9, 0), now)
        )
        assertEquals(
            RelativeTime.Later("Senin", "09.00"),
            NextAgendaHelper.relativeTime(LocalDateTime.of(2026, 11, 30, 9, 0), now)
        )

        val ongoingOcc = AgendaOccurrence(
            agenda = AgendaEntity(
                id = 10L,
                judul = "Kuliah",
                kategori = Kategori.KULIAH,
                mulai = now.minusMinutes(15),
                selesai = now.plusMinutes(45)
            ),
            tanggalKejadian = now.toLocalDate(),
            mulaiKejadian = now.minusMinutes(15),
            selesaiKejadian = now.plusMinutes(45)
        )
        assertTrue(NextAgendaHelper.isOngoing(ongoingOcc, now))
        assertFalse(NextAgendaHelper.isPast(ongoingOcc, now))

        val pastOcc = ongoingOcc.copy(
            mulaiKejadian = now.minusHours(2),
            selesaiKejadian = now.minusHours(1)
        )
        assertFalse(NextAgendaHelper.isOngoing(pastOcc, now))
        assertTrue(NextAgendaHelper.isPast(pastOcc, now))
    }

    @Test
    fun reminderTime_picksNextFutureOccurrenceWithClock() {
        val agenda = AgendaEntity(
            id = 4L,
            judul = "Ujian",
            kategori = Kategori.UJIAN,
            mulai = LocalDateTime.of(2026, 11, 27, 9, 0),
            pengingatMenit = 60,
            ulangMingguan = true,
            ulangSampai = LocalDate.of(2026, 12, 11)
        )
        val fixedClock = Clock.fixed(
            LocalDateTime.of(2026, 11, 27, 8, 30).atZone(ZoneId.of("Asia/Jakarta")).toInstant(),
            ZoneId.of("Asia/Jakarta")
        )
        val next = ReminderTimeHelper.getNextReminderTime(agenda, fixedClock)
        assertNotNull(next)
        assertEquals(LocalDateTime.of(2026, 12, 4, 8, 0), next!!.first)
        assertEquals(LocalDateTime.of(2026, 12, 4, 9, 0), next.second)
    }

    @Test
    fun reminderTime_returnsNullWhenPast() {
        val agenda = AgendaEntity(
            id = 5L,
            judul = "Kuliah",
            kategori = Kategori.KULIAH,
            mulai = LocalDateTime.of(2026, 11, 27, 9, 0),
            pengingatMenit = 10
        )
        val next = ReminderTimeHelper.getNextReminderTime(
            agenda,
            LocalDateTime.of(2026, 11, 27, 8, 55)
        )
        assertNull(next)
    }
}
