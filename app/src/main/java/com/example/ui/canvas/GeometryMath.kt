package com.example.ui.canvas

import com.example.model.ClearanceInfo
import com.example.model.FitStatus
import com.example.model.PlacedFurniture
import com.example.model.RoomConfig
import com.example.model.RoomStats
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class Point2D(val x: Float, val z: Float)

object GeometryMath {

    fun getCorners(item: PlacedFurniture): List<Point2D> {
        val rad = Math.toRadians(item.rotationDeg.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        val hw = item.widthCm / 2f
        val hd = item.depthCm / 2f
        val local = listOf(
            -hw to -hd,
            hw to -hd,
            hw to hd,
            -hw to hd
        )
        return local.map { (lx, lz) ->
            Point2D(
                x = item.xCm + lx * cosA - lz * sinA,
                z = item.zCm + lx * sinA + lz * cosA
            )
        }
    }

    fun getAabb(item: PlacedFurniture): FloatArray {
        val corners = getCorners(item)
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE
        for (c in corners) {
            if (c.x < minX) minX = c.x
            if (c.x > maxX) maxX = c.x
            if (c.z < minZ) minZ = c.z
            if (c.z > maxZ) maxZ = c.z
        }
        return floatArrayOf(minX, minZ, maxX, maxZ)
    }

    fun isOutOfBounds(item: PlacedFurniture, roomWidthCm: Float, roomDepthCm: Float): Boolean {
        val eps = 0.8f
        val corners = getCorners(item)
        return corners.any {
            it.x < -eps || it.x > roomWidthCm + eps || it.z < -eps || it.z > roomDepthCm + eps
        }
    }

    // Separating Axis Theorem (SAT) for rotated rectangles with tiny tolerance for touching edges
    fun overlaps(a: PlacedFurniture, b: PlacedFurniture): Boolean {
        if (a.isRug || b.isRug) return false
        val ca = getCorners(a)
        val cb = getCorners(b)
        val axes = listOf(
            axis(ca[0], ca[1]),
            axis(ca[1], ca[2]),
            axis(cb[0], cb[1]),
            axis(cb[1], cb[2])
        )
        val tolerance = 1.0f // allow snug flush placement within 1 cm
        for (ax in axes) {
            val (minA, maxA) = project(ca, ax)
            val (minB, maxB) = project(cb, ax)
            if (maxA - tolerance <= minB || maxB - tolerance <= minA) {
                return false
            }
        }
        return true
    }

    private fun axis(p1: Point2D, p2: Point2D): Point2D {
        val dx = p2.x - p1.x
        val dz = p2.z - p1.z
        val len = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.0001f)
        return Point2D(-dz / len, dx / len)
    }

    private fun project(points: List<Point2D>, axis: Point2D): Pair<Float, Float> {
        var minP = Float.MAX_VALUE
        var maxP = -Float.MAX_VALUE
        for (p in points) {
            val d = p.x * axis.x + p.z * axis.z
            if (d < minP) minP = d
            if (d > maxP) maxP = d
        }
        return minP to maxP
    }

    fun pointInFurniture(px: Float, pz: Float, item: PlacedFurniture, padCm: Float = 8f): Boolean {
        val rad = -Math.toRadians(item.rotationDeg.toDouble())
        val dx = px - item.xCm
        val dz = pz - item.zCm
        val lx = dx * cos(rad).toFloat() - dz * sin(rad).toFloat()
        val lz = dx * sin(rad).toFloat() + dz * cos(rad).toFloat()
        return abs(lx) <= (item.widthCm / 2f + padCm) && abs(lz) <= (item.depthCm / 2f + padCm)
    }

    fun computeClearance(item: PlacedFurniture, roomWidthCm: Float, roomDepthCm: Float): ClearanceInfo {
        val aabb = getAabb(item)
        return ClearanceInfo(
            leftCm = aabb[0],
            rightCm = roomWidthCm - aabb[2],
            backCm = aabb[1],
            frontCm = roomDepthCm - aabb[3]
        )
    }

    fun computeRoomStats(room: RoomConfig): RoomStats {
        val roomArea = max(room.areaM2, 0.01f)
        val nonRugItems = room.items.filterNot { it.isRug }
        val usedAreaRaw = nonRugItems.sumOf { it.footprintM2.toDouble() }.toFloat()
        val freeArea = max(roomArea - usedAreaRaw, 0f)
        val usedRatio = (usedAreaRaw / roomArea).coerceIn(0f, 1.5f)
        val freeRatio = (freeArea / roomArea).coerceIn(0f, 1f)

        val outOfBounds = mutableSetOf<String>()
        for (item in room.items) {
            if (isOutOfBounds(item, room.widthCm, room.depthCm)) {
                outOfBounds.add(item.id)
            }
        }

        val colliding = mutableSetOf<String>()
        for (i in nonRugItems.indices) {
            for (j in i + 1 until nonRugItems.size) {
                if (overlaps(nonRugItems[i], nonRugItems[j])) {
                    colliding.add(nonRugItems[i].id)
                    colliding.add(nonRugItems[j].id)
                }
            }
        }

        val status = when {
            outOfBounds.isNotEmpty() -> FitStatus.OUT_OF_BOUNDS
            colliding.isNotEmpty() -> FitStatus.COLLISION
            usedRatio <= 0.35f -> FitStatus.SPACIOUS
            usedRatio <= 0.58f -> FitStatus.COMFORTABLE
            else -> FitStatus.TIGHT
        }

        return RoomStats(
            roomAreaM2 = roomArea,
            usedAreaM2 = usedAreaRaw,
            freeAreaM2 = freeArea,
            usedRatio = min(usedRatio, 1f),
            freeRatio = freeRatio,
            collidingIds = colliding,
            outOfBoundsIds = outOfBounds,
            fitStatus = status
        )
    }

    fun clampToRoom(item: PlacedFurniture, roomWidthCm: Float, roomDepthCm: Float): PlacedFurniture {
        val rad = Math.toRadians(item.rotationDeg.toDouble())
        val cosA = abs(cos(rad).toFloat())
        val sinA = abs(sin(rad).toFloat())
        val effHalfW = (item.widthCm * cosA + item.depthCm * sinA) / 2f
        val effHalfD = (item.widthCm * sinA + item.depthCm * cosA) / 2f
        val clampedX = if (effHalfW * 2f <= roomWidthCm) {
            item.xCm.coerceIn(effHalfW, roomWidthCm - effHalfW)
        } else {
            roomWidthCm / 2f
        }
        val clampedZ = if (effHalfD * 2f <= roomDepthCm) {
            item.zCm.coerceIn(effHalfD, roomDepthCm - effHalfD)
        } else {
            roomDepthCm / 2f
        }
        return item.copy(xCm = clampedX, zCm = clampedZ)
    }

    fun formatM2(value: Float): String = String.format(java.util.Locale.US, "%.1f m²", value)
    fun formatCm(value: Float): String = "${kotlin.math.round(value).toInt()} cm"
}
