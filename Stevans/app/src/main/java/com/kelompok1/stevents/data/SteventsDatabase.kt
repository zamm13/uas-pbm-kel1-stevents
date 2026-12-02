package com.kelompok1.stevents.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [AgendaEntity::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class SteventsDatabase : RoomDatabase() {
    abstract fun agendaDao(): AgendaDao

    companion object {
        @Volatile
        private var INSTANCE: SteventsDatabase? = null

        fun getInstance(context: Context): SteventsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SteventsDatabase::class.java,
                    "stevents_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
