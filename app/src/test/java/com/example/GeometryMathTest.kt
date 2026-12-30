package com.example

import com.example.model.CatalogData
import com.example.model.FitStatus
import com.example.model.FurnitureType
import com.example.model.PlacedFurniture
import com.example.model.RoomConfig
import com.example.ui.canvas.GeometryMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeometryMathTest {

    @Test
    fun starterRooms_haveNoCollisionsOrOutOfBounds() {
        for (room in CatalogData.starterRooms) {
            val stats = GeometryMath.computeRoomStats(room)
            assertFalse("Expected no collisions in ${room.name}", stats.collidingIds.isNotEmpty())
            assertFalse("Expected in-bounds items in ${room.name}", stats.outOfBoundsIds.isNotEmpty())
            assertTrue("Expected positive free area in ${room.name}", stats.freeAreaM2 > 0f)
        }
    }

    @Test
    fun overlaps_detectsCollidingFurniture_andIgnoresRugs() {
        val sofa = PlacedFurniture("s1", "Sofa", FurnitureType.SOFA, 150f, 150f, 200f, 90f, 80f)
        val tableOverlapping = PlacedFurniture("t1", "Meja", FurnitureType.COFFEE_TABLE, 150f, 170f, 100f, 60f, 42f)
        val rugUnderneath = PlacedFurniture("r1", "Karpet", FurnitureType.RUG, 150f, 150f, 250f, 180f, 2f)

        assertTrue(GeometryMath.overlaps(sofa, tableOverlapping))
        assertFalse(GeometryMath.overlaps(sofa, rugUnderneath))
    }

    @Test
    fun computeClearance_calculatesExactDistancesToWalls() {
        val item = PlacedFurniture("i1", "Meja", FurnitureType.COFFEE_TABLE, 200f, 150f, 100f, 60f, 45f)
        val clr = GeometryMath.computeClearance(item, roomWidthCm = 400f, roomDepthCm = 300f)
        assertEquals(150f, clr.leftCm, 0.01f)
        assertEquals(150f, clr.rightCm, 0.01f)
        assertEquals(120f, clr.backCm, 0.01f)
        assertEquals(120f, clr.frontCm, 0.01f)
    }

    @Test
    fun computeRoomStats_marksOutOfBoundsWhenItemExceedsWall() {
        val oversized = PlacedFurniture("o1", "Sofa", FurnitureType.SOFA, 380f, 100f, 200f, 90f, 80f)
        val room = RoomConfig("r1", "Test", 400f, 300f, items = listOf(oversized))
        val stats = GeometryMath.computeRoomStats(room)
        assertEquals(FitStatus.OUT_OF_BOUNDS, stats.fitStatus)
        assertTrue(stats.outOfBoundsIds.contains("o1"))
    }

    @Test
    fun computeRoomStats_excludesRugFromUsedArea() {
        val rug = PlacedFurniture("r1", "Karpet", FurnitureType.RUG, 200f, 150f, 200f, 150f, 2f)
        val room = RoomConfig("r1", "Test", 400f, 300f, items = listOf(rug))
        val stats = GeometryMath.computeRoomStats(room)
        assertEquals(0f, stats.usedAreaM2, 0.01f)
        assertEquals(12f, stats.freeAreaM2, 0.01f)
    }

    @Test
    fun roomFixture_clampsOffsetInsideWallBounds() {
        val fix = com.example.model.RoomFixture(
            id = "d1",
            type = com.example.model.FixtureType.DOOR,
            wall = com.example.model.WallSide.BACK,
            offsetRatio = 0.0f,
            widthCm = 90f,
            heightCm = 210f
        )
        val startGap = fix.startGapCm(wallLengthCm = 400f)
        val endGap = fix.endGapCm(wallLengthCm = 400f)
        assertTrue("Door should stay inside left corner", startGap >= 5f)
        assertTrue("Door should stay inside right corner", endGap > 0f)
    }

    @Test
    fun catalog_containsRequestedLivingAndBedroomItems() {
        val ids = CatalogData.presets.map { it.id }.toSet()
        assertTrue(ids.contains("vanity_table"))
        assertTrue(ids.contains("sofa_1"))
        assertTrue(ids.contains("sofa_2"))
        assertTrue(ids.contains("partition"))
        assertTrue(ids.contains("puff_stool"))
    }
}
