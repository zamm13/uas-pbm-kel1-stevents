package com.kelompok1.stevents.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AgendaRepository(private val dao: AgendaDao) {
    private val dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")

    fun observeAll(): Flow<List<AgendaEntity>> = dao.observeAll()

    fun observeByKategori(kategori: Kategori): Flow<List<AgendaEntity>> =
        dao.observeByKategori(kategori.name)

    fun observeByRange(start: LocalDateTime, end: LocalDateTime): Flow<List<AgendaEntity>> =
        dao.observeByRange(start.format(dtFormatter), end.format(dtFormatter))

    fun observeById(id: Long): Flow<AgendaEntity?> = dao.observeById(id)

    suspend fun getById(id: Long): AgendaEntity? = dao.getById(id)

    suspend fun insert(agenda: AgendaEntity): Long = dao.insert(agenda)

    suspend fun update(agenda: AgendaEntity) = dao.update(agenda)

    suspend fun delete(agenda: AgendaEntity) = dao.delete(agenda)

    suspend fun getAll(): List<AgendaEntity> = dao.getAll()

    suspend fun getAllWithReminder(): List<AgendaEntity> = dao.getAllWithReminder()
}
