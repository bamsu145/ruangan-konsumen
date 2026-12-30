package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [RoomEntity::class], version = 1, exportSchema = false)
abstract class RuangPasDatabase : RoomDatabase() {
    abstract fun roomDao(): RoomDao

    companion object {
        @Volatile
        private var INSTANCE: RuangPasDatabase? = null

        fun getInstance(context: Context): RuangPasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RuangPasDatabase::class.java,
                    "ruangpas_rooms.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
