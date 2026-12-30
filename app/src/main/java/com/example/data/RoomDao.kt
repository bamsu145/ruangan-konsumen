package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {
    @Query("SELECT * FROM saved_rooms ORDER BY updatedAt DESC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: RoomEntity)

    @Query("DELETE FROM saved_rooms WHERE id = :id")
    suspend fun deleteRoom(id: String)

    @Query("SELECT COUNT(*) FROM saved_rooms")
    suspend fun countRooms(): Int
}
