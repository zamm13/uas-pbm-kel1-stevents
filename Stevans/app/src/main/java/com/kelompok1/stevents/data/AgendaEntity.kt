package com.kelompok1.stevents.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(tableName = "agenda")
@TypeConverters(Converters::class)
data class AgendaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val judul: String,
    val kategori: Kategori,
    val mulai: LocalDateTime,
    val selesai: LocalDateTime? = null,
    val lokasi: String = "",
    val catatan: String = "",
    val pengingatMenit: Int? = null,
    val ulangMingguan: Boolean = false,
    val ulangSampai: LocalDate? = null,
    val dibuatPada: Instant = Instant.now(),
    val diubahPada: Instant = Instant.now()
)

class Converters {
    private val dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? =
        value?.format(dtFormatter)

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? =
        value?.let { LocalDateTime.parse(it, dtFormatter) }

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? =
        value?.format(dateFormatter)

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? =
        value?.let { LocalDate.parse(it, dateFormatter) }

    @TypeConverter
    fun fromInstant(value: Instant?): Long? =
        value?.toEpochMilli()

    @TypeConverter
    fun toInstant(value: Long?): Instant? =
        value?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    fun fromKategori(value: Kategori): String = value.name

    @TypeConverter
    fun toKategori(value: String): Kategori = Kategori.valueOf(value)
}
