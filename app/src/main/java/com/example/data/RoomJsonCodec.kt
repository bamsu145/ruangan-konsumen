package com.example.data

import com.example.model.FixtureType
import com.example.model.FurnitureSwatch
import com.example.model.FurnitureType
import com.example.model.PlacedFurniture
import com.example.model.RoomFixture
import com.example.model.WallSide
import org.json.JSONArray
import org.json.JSONObject

object RoomJsonCodec {

    fun encodeItems(items: List<PlacedFurniture>): String {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
                .put("id", item.id)
                .put("name", item.name)
                .put("type", item.type.name)
                .put("xCm", item.xCm.toDouble())
                .put("zCm", item.zCm.toDouble())
                .put("widthCm", item.widthCm.toDouble())
                .put("depthCm", item.depthCm.toDouble())
                .put("heightCm", item.heightCm.toDouble())
                .put("rotationDeg", item.rotationDeg.toDouble())
                .put("colorLong", item.colorLong)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeItems(json: String): List<PlacedFurniture> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val type = runCatching {
                        FurnitureType.valueOf(obj.getString("type"))
                    }.getOrDefault(FurnitureType.CUSTOM_BOX)
                    add(
                        PlacedFurniture(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            type = type,
                            xCm = obj.getDouble("xCm").toFloat(),
                            zCm = obj.getDouble("zCm").toFloat(),
                            widthCm = obj.getDouble("widthCm").toFloat(),
                            depthCm = obj.getDouble("depthCm").toFloat(),
                            heightCm = obj.getDouble("heightCm").toFloat(),
                            rotationDeg = obj.optDouble("rotationDeg", 0.0).toFloat(),
                            colorLong = obj.optLong("colorLong", FurnitureSwatch.LINEN_CREAM.colorLong)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeFixtures(fixtures: List<RoomFixture>): String {
        val arr = JSONArray()
        for (f in fixtures) {
            val obj = JSONObject()
                .put("id", f.id)
                .put("type", f.type.name)
                .put("wall", f.wall.name)
                .put("offsetRatio", f.offsetRatio.toDouble())
                .put("widthCm", f.widthCm.toDouble())
                .put("heightCm", f.heightCm.toDouble())
                .put("sillHeightCm", f.sillHeightCm.toDouble())
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeFixtures(json: String): List<RoomFixture> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val type = runCatching { FixtureType.valueOf(obj.getString("type")) }
                        .getOrDefault(FixtureType.DOOR)
                    val wall = runCatching { WallSide.valueOf(obj.getString("wall")) }
                        .getOrDefault(WallSide.BACK)
                    val defaultSill = if (type == FixtureType.WINDOW) 85.0 else 0.0
                    add(
                        RoomFixture(
                            id = obj.getString("id"),
                            type = type,
                            wall = wall,
                            offsetRatio = obj.getDouble("offsetRatio").toFloat(),
                            widthCm = obj.getDouble("widthCm").toFloat(),
                            heightCm = obj.getDouble("heightCm").toFloat(),
                            sillHeightCm = obj.optDouble("sillHeightCm", defaultSill).toFloat()
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
