package com.kelompok1.stevents.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

enum class ValidationError {
    JUDUL_KOSONG,
    JUDUL_TERLALU_PANJANG,
    WAKTU_TIDAK_VALID,
    LOKASI_TERLALU_PANJANG,
    CATATAN_TERLALU_PANJANG,
    ULANG_SAMPAI_KOSONG,
    ULANG_SAMPAI_INVALID,
    DURASI_MELEBIHI_BATAS,
    DURASI_BERULANG_MELEBIHI_BATAS
}

data class ValidationResult(
    val judulError: ValidationError? = null,
    val waktuError: ValidationError? = null,
    val lokasiError: ValidationError? = null,
    val catatanError: ValidationError? = null,
    val ulangSampaiError: ValidationError? = null,
    val durasiError: ValidationError? = null
) {
    val isValid: Boolean
        get() = judulError == null && waktuError == null && lokasiError == null &&
                catatanError == null && ulangSampaiError == null && durasiError == null
}

object AgendaValidation {
    fun validate(
        judul: String,
        mulai: LocalDateTime,
        selesai: LocalDateTime?,
        lokasi: String,
        catatan: String,
        ulangMingguan: Boolean,
        ulangSampai: LocalDate?
    ): ValidationResult {
        val trimmedJudul = judul.trim()

        val judulError = when {
            trimmedJudul.isEmpty() -> ValidationError.JUDUL_KOSONG
            trimmedJudul.length > 100 -> ValidationError.JUDUL_TERLALU_PANJANG
            else -> null
        }

        val waktuError = if (selesai != null && !selesai.isAfter(mulai)) {
            ValidationError.WAKTU_TIDAK_VALID
        } else null

        val lokasiError = if (lokasi.trim().length > 100) {
            ValidationError.LOKASI_TERLALU_PANJANG
        } else null
        val catatanError = if (catatan.trim().length > 500) {
            ValidationError.CATATAN_TERLALU_PANJANG
        } else null

        val mulaiDate = mulai.toLocalDate()
        val maxUlangSampai = mulaiDate.plusYears(1)
        val ulangSampaiError = when {
            !ulangMingguan -> null
            ulangSampai == null -> ValidationError.ULANG_SAMPAI_KOSONG
            ulangSampai.isBefore(mulaiDate) || ulangSampai.isAfter(maxUlangSampai) ->
                ValidationError.ULANG_SAMPAI_INVALID
            else -> null
        }

        val durasiError = if (selesai != null) {
            val duration = Duration.between(mulai, selesai)
            when {
                ulangMingguan && duration >= Duration.ofDays(7) ->
                    ValidationError.DURASI_BERULANG_MELEBIHI_BATAS
                !ulangMingguan && duration > Duration.ofDays(30) ->
                    ValidationError.DURASI_MELEBIHI_BATAS
                else -> null
            }
        } else null

        return ValidationResult(
            judulError = judulError,
            waktuError = waktuError,
            lokasiError = lokasiError,
            catatanError = catatanError,
            ulangSampaiError = ulangSampaiError,
            durasiError = durasiError
        )
    }
}
