package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_rooms")
data class RoomEntity(
    @PrimaryKey val id: String,
    val name: String,
    val widthCm: Float,
    val depthCm: Float,
    val heightCm: Float,
    val itemsJson: String,
    val fixturesJson: String,
    val updatedAt: Long
)
