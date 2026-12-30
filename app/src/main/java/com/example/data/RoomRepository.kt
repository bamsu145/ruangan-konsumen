package com.example.data

import com.example.model.CatalogData
import com.example.model.RoomConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomRepository(private val roomDao: RoomDao) {

    val savedRooms: Flow<List<RoomConfig>> = roomDao.observeRooms().map { entities ->
        entities.map { it.toModel() }
    }

    suspend fun ensureSeeded() {
        if (roomDao.countRooms() == 0) {
            // Seed starter Living Room as initial editable project
            val starter = CatalogData.starterRooms.first().copy(
                id = "room_default_living",
                isTemplate = false,
                updatedAt = System.currentTimeMillis()
            )
            saveRoom(starter)
        }
    }

    suspend fun saveRoom(room: RoomConfig) {
        roomDao.upsertRoom(room.toEntity())
    }

    suspend fun deleteRoom(id: String) {
        roomDao.deleteRoom(id)
    }

    private fun RoomEntity.toModel(): RoomConfig = RoomConfig(
        id = id,
        name = name,
        widthCm = widthCm,
        depthCm = depthCm,
        heightCm = heightCm,
        items = RoomJsonCodec.decodeItems(itemsJson),
        fixtures = RoomJsonCodec.decodeFixtures(fixturesJson),
        isTemplate = false,
        updatedAt = updatedAt
    )

    private fun RoomConfig.toEntity(): RoomEntity = RoomEntity(
        id = id,
        name = name,
        widthCm = widthCm,
        depthCm = depthCm,
        heightCm = heightCm,
        itemsJson = RoomJsonCodec.encodeItems(items),
        fixturesJson = RoomJsonCodec.encodeFixtures(fixtures),
        updatedAt = updatedAt
    )
}
