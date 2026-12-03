package com.kelompok1.stevents.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(agenda: AgendaEntity): Long

    @Update
    suspend fun update(agenda: AgendaEntity)

    @Delete
    suspend fun delete(agenda: AgendaEntity)

    @Query("SELECT * FROM agenda WHERE id = :id")
    suspend fun getById(id: Long): AgendaEntity?

    @Query("SELECT * FROM agenda WHERE id = :id")
    fun observeById(id: Long): Flow<AgendaEntity?>

    @Query("SELECT * FROM agenda ORDER BY mulai ASC")
    fun observeAll(): Flow<List<AgendaEntity>>

    @Query("SELECT * FROM agenda WHERE kategori = :kategori ORDER BY mulai ASC")
    fun observeByKategori(kategori: String): Flow<List<AgendaEntity>>

    @Query("SELECT * FROM agenda WHERE mulai >= :start AND mulai < :end ORDER BY mulai ASC")
    fun observeByRange(start: String, end: String): Flow<List<AgendaEntity>>

    @Query("SELECT * FROM agenda ORDER BY mulai ASC")
    suspend fun getAll(): List<AgendaEntity>

    @Query("SELECT * FROM agenda WHERE pengingatMenit IS NOT NULL")
    suspend fun getAllWithReminder(): List<AgendaEntity>
}
