package com.example.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.FixtureType
import com.example.model.FurnitureType
import com.example.model.RoomConfig
import com.example.model.RoomFixture
import com.example.model.RoomStats
import com.example.model.WallSide
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.FloorGridLine
import com.example.ui.theme.FloorWoodLight
import com.example.ui.theme.SlateTealSecondary
import com.example.ui.theme.TerracottaPrimary
import com.example.ui.theme.WallOuterFill
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun RoomCanvas2D(
    room: RoomConfig,
    stats: RoomStats,
    selectedItemId: String?,
    selectedFixtureId: String?,
    showGrid: Boolean,
    showDimensions: Boolean,
    onSelectItem: (String?) -> Unit,
    onSelectFixture: (String?) -> Unit,
    onMoveItem: (id: String, newXCm: Float, newZCm: Float, recordUndo: Boolean) -> Unit,
    onMoveFixture: (id: String, wall: WallSide, offsetRatio: Float, recordUndo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRoom by rememberUpdatedState(room)
    val currentSelected by rememberUpdatedState(selectedItemId)
    val currentSelectedFixture by rememberUpdatedState(selectedFixtureId)
    var draggingItemId by remember { mutableStateOf<String?>(null) }
    var draggingFixtureId by remember { mutableStateOf<String?>(null) }
    var dragFirstMove by remember { mutableStateOf(false) }

    val textColor = MaterialTheme.colorScheme.onBackground.toArgb()
    val dimBgColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f).toArgb()

    val itemLabelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#211E1B")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val itemDimPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#4F4840")
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
    }
    val roomDimPaint = remember(textColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val clearanceTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SlateTealSecondary.toArgb()
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val fixtureTagPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val fixtureTagBg = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TerracottaPrimary.toArgb()
            style = Paint.Style.FILL
        }
    }
    val clearanceBgPaint = remember(dimBgColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dimBgColor
            style = Paint.Style.FILL
        }
    }

    fun hitTestFixture(cmX: Float, cmZ: Float, r: RoomConfig): RoomFixture? {
        val wallHitMargin = 28f
        return r.fixtures.firstOrNull { fix ->
            when (fix.wall) {
                WallSide.BACK -> {
                    val cx = fix.centerCm(r.widthCm)
                    abs(cmZ) <= wallHitMargin && abs(cmX - cx) <= fix.widthCm / 2f + 18f
                }
                WallSide.FRONT -> {
                    val cx = fix.centerCm(r.widthCm)
                    abs(cmZ - r.depthCm) <= wallHitMargin && abs(cmX - cx) <= fix.widthCm / 2f + 18f
                }
                WallSide.LEFT -> {
                    val cz = fix.centerCm(r.depthCm)
                    abs(cmX) <= wallHitMargin && abs(cmZ - cz) <= fix.widthCm / 2f + 18f
                }
                WallSide.RIGHT -> {
                    val cz = fix.centerCm(r.depthCm)
                    abs(cmX - r.widthCm) <= wallHitMargin && abs(cmZ - cz) <= fix.widthCm / 2f + 18f
                }
            }
        }
    }

    fun closestWallAndRatio(cmX: Float, cmZ: Float, r: RoomConfig, activeWall: WallSide): Pair<WallSide, Float> {
        // Stay on current wall unless clearly dragged close to a perpendicular wall near a corner
        val dBack = abs(cmZ)
        val dFront = abs(cmZ - r.depthCm)
        val dLeft = abs(cmX)
        val dRight = abs(cmX - r.widthCm)
        val nearest = listOf(
            WallSide.BACK to dBack,
            WallSide.FRONT to dFront,
            WallSide.LEFT to dLeft,
            WallSide.RIGHT to dRight
        ).minBy { it.second }
        val chosenWall = if (nearest.second < 42f) nearest.first else activeWall
        val ratio = when (chosenWall) {
            WallSide.BACK, WallSide.FRONT -> (cmX / r.widthCm).coerceIn(0f, 1f)
            WallSide.LEFT, WallSide.RIGHT -> (cmZ / r.depthCm).coerceIn(0f, 1f)
        }
        return chosenWall to ratio
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val r = currentRoom
                        val pad = 76f
                        val scale = min((size.width - pad * 2f) / r.widthCm, (size.height - pad * 2f) / r.depthCm)
                        val ox = (size.width - r.widthCm * scale) / 2f
                        val oz = (size.height - r.depthCm * scale) / 2f
                        val cmX = (tap.x - ox) / scale
                        val cmZ = (tap.y - oz) / scale

                        val fixHit = hitTestFixture(cmX, cmZ, r)
                        if (fixHit != null) {
                            onSelectFixture(fixHit.id)
                            return@detectTapGestures
                        }

                        val hit = r.items
                            .sortedByDescending { if (it.isRug) -1 else 1 }
                            .firstOrNull { GeometryMath.pointInFurniture(cmX, cmZ, it, padCm = 8f) }
                        if (hit != null) {
                            onSelectItem(hit.id)
                        } else {
                            onSelectItem(null)
                            onSelectFixture(null)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val r = currentRoom
                            val pad = 76f
                            val scale = min((size.width - pad * 2f) / r.widthCm, (size.height - pad * 2f) / r.depthCm)
                            val ox = (size.width - r.widthCm * scale) / 2f
                            val oz = (size.height - r.depthCm * scale) / 2f
                            val cmX = (start.x - ox) / scale
                            val cmZ = (start.y - oz) / scale

                            val fixHit = hitTestFixture(cmX, cmZ, r)
                            if (fixHit != null) {
                                draggingFixtureId = fixHit.id
                                draggingItemId = null
                                dragFirstMove = true
                                onSelectFixture(fixHit.id)
                                return@detectDragGestures
                            }

                            val hit = r.items
                                .sortedByDescending {
                                    when {
                                        it.id == currentSelected -> 2
                                        it.isRug -> -1
                                        else -> 1
                                    }
                                }
                                .firstOrNull { GeometryMath.pointInFurniture(cmX, cmZ, it, padCm = 12f) }
                            draggingItemId = hit?.id
                            draggingFixtureId = null
                            dragFirstMove = true
                            if (hit != null) onSelectItem(hit.id)
                        },
                        onDragEnd = {
                            draggingItemId = null
                            draggingFixtureId = null
                        },
                        onDragCancel = {
                            draggingItemId = null
                            draggingFixtureId = null
                        },
                        onDrag = { change, dragAmount ->
                            val r = currentRoom
                            val pad = 76f
                            val scale = min((size.width - pad * 2f) / r.widthCm, (size.height - pad * 2f) / r.depthCm)
                            val ox = (size.width - r.widthCm * scale) / 2f
                            val oz = (size.height - r.depthCm * scale) / 2f

                            val fId = draggingFixtureId
                            if (fId != null) {
                                val fix = r.fixtures.find { it.id == fId } ?: return@detectDragGestures
                                change.consume()
                                val cmX = (change.position.x - ox) / scale
                                val cmZ = (change.position.y - oz) / scale
                                val (newWall, newRatio) = closestWallAndRatio(cmX, cmZ, r, fix.wall)
                                onMoveFixture(fId, newWall, newRatio, dragFirstMove)
                                dragFirstMove = false
                                return@detectDragGestures
                            }

                            val id = draggingItemId ?: return@detectDragGestures
                            change.consume()
                            val item = r.items.find { it.id == id } ?: return@detectDragGestures
                            onMoveItem(
                                id,
                                item.xCm + dragAmount.x / scale,
                                item.zCm + dragAmount.y / scale,
                                dragFirstMove
                            )
                            dragFirstMove = false
                        }
                    )
                }
        ) {
            val pad = 76f
            val scale = min((size.width - pad * 2f) / room.widthCm, (size.height - pad * 2f) / room.depthCm)
            if (scale <= 0f) return@Canvas
            val roomPxW = room.widthCm * scale
            val roomPxD = room.depthCm * scale
            val ox = (size.width - roomPxW) / 2f
            val oz = (size.height - roomPxD) / 2f

            // Subtle floor fill
            drawRect(
                color = FloorWoodLight.copy(alpha = 0.72f),
                topLeft = Offset(ox, oz),
                size = Size(roomPxW, roomPxD)
            )

            // 50cm Architectural Grid
            if (showGrid) {
                var gx = 50f
                while (gx < room.widthCm) {
                    val isMajor = (gx % 100f) < 1f
                    drawLine(
                        color = FloorGridLine.copy(alpha = if (isMajor) 0.75f else 0.35f),
                        start = Offset(ox + gx * scale, oz),
                        end = Offset(ox + gx * scale, oz + roomPxD),
                        strokeWidth = if (isMajor) 2f else 1.1f
                    )
                    gx += 50f
                }
                var gz = 50f
                while (gz < room.depthCm) {
                    val isMajor = (gz % 100f) < 1f
                    drawLine(
                        color = FloorGridLine.copy(alpha = if (isMajor) 0.75f else 0.35f),
                        start = Offset(ox, oz + gz * scale),
                        end = Offset(ox + roomPxW, oz + gz * scale),
                        strokeWidth = if (isMajor) 2f else 1.1f
                    )
                    gz += 50f
                }
            }

            // Room thick walls
            drawRect(
                color = WallOuterFill,
                topLeft = Offset(ox, oz),
                size = Size(roomPxW, roomPxD),
                style = Stroke(width = 10f)
            )

            // Draw furniture items (rugs first so they stay underneath)
            val ordered = room.items.sortedBy { if (it.isRug) 0 else 1 }
            val nc = drawContext.canvas.nativeCanvas

            for (item in ordered) {
                val isSelected = item.id == selectedItemId
                val isIssue = stats.collidingIds.contains(item.id) || stats.outOfBoundsIds.contains(item.id)
                val corners = GeometryMath.getCorners(item).map { Offset(ox + it.x * scale, oz + it.z * scale) }
                val path = Path().apply {
                    moveTo(corners[0].x, corners[0].y)
                    lineTo(corners[1].x, corners[1].y)
                    lineTo(corners[2].x, corners[2].y)
                    lineTo(corners[3].x, corners[3].y)
                    close()
                }
                val fill = when {
                    isIssue -> CollisionCoral.copy(alpha = 0.36f)
                    item.isRug -> item.color.copy(alpha = 0.45f)
                    else -> item.color.copy(alpha = 0.90f)
                }
                val stroke = when {
                    isIssue -> CollisionCoral
                    isSelected -> TerracottaPrimary
                    else -> Color(0xFF3E352D).copy(alpha = 0.55f)
                }
                drawPath(path, fill)
                drawPath(path, stroke, style = Stroke(width = if (isSelected || isIssue) 5f else 2f))

                // Orientation backrest tick (top edge of local rectangle)
                if (!item.isRug && item.type != FurnitureType.PLANT && item.type != FurnitureType.COFFEE_TABLE) {
                    val backMid = Offset((corners[0].x + corners[1].x) / 2f, (corners[0].y + corners[1].y) / 2f)
                    drawLine(
                        color = stroke.copy(alpha = 0.75f),
                        start = corners[0] + (corners[1] - corners[0]) * 0.1f,
                        end = corners[0] + (corners[1] - corners[0]) * 0.9f,
                        strokeWidth = 6f
                    )
                    drawCircle(color = stroke, radius = 4f, center = backMid)
                }

                // Name & size label inside furniture
                val cx = ox + item.xCm * scale
                val cz = oz + item.zCm * scale
                val minSidePx = min(item.widthCm, item.depthCm) * scale
                if (minSidePx >= 52f) {
                    nc.drawText(item.name.take(14), cx, cz - 4f, itemLabelPaint)
                    if (showDimensions) {
                        nc.drawText(
                            "${item.widthCm.roundToInt()}×${item.depthCm.roundToInt()}",
                            cx,
                            cz + 22f,
                            itemDimPaint
                        )
                    }
                }
            }

            // Interactive Fixtures (Doors with swing arc & Windows with frame + draggable handles)
            room.fixtures.forEach { fix ->
                val isSelected = fix.id == currentSelectedFixture
                val wallLen = if (fix.wall == WallSide.BACK || fix.wall == WallSide.FRONT) room.widthCm else room.depthCm
                val centerCm = fix.centerCm(wallLen)
                val fixW = fix.widthCm * scale
                val activeColor = if (isSelected) TerracottaPrimary else if (fix.type == FixtureType.WINDOW) Color(0xFF4CA1C2) else Color(0xFF9C724E)
                val strokeW = if (isSelected) 16f else 11f

                when (fix.wall) {
                    WallSide.BACK -> {
                        val cx = ox + centerCm * scale
                        val x0 = cx - fixW / 2f
                        val x1 = cx + fixW / 2f
                        if (fix.type == FixtureType.DOOR) {
                            drawLine(FloorWoodLight, Offset(x0, oz), Offset(x1, oz), strokeWidth = 14f)
                            drawLine(activeColor, Offset(x0, oz), Offset(x0, oz + fixW * 0.85f), strokeWidth = 4.5f)
                            drawArc(
                                color = activeColor.copy(alpha = 0.78f),
                                startAngle = 0f, sweepAngle = 90f, useCenter = false,
                                topLeft = Offset(x0 - fixW * 0.85f, oz - fixW * 0.85f),
                                size = Size(fixW * 1.7f, fixW * 1.7f),
                                style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                            )
                        } else {
                            drawLine(activeColor, Offset(x0, oz), Offset(x1, oz), strokeWidth = strokeW)
                        }
                        if (isSelected) {
                            drawCircle(Color.White, 10f, Offset(x0, oz))
                            drawCircle(TerracottaPrimary, 10f, Offset(x0, oz), style = Stroke(width = 3.5f))
                            drawCircle(Color.White, 10f, Offset(x1, oz))
                            drawCircle(TerracottaPrimary, 10f, Offset(x1, oz), style = Stroke(width = 3.5f))
                            drawTinyTag("${fix.type.label} ${fix.widthCm.roundToInt()}×${fix.heightCm.roundToInt()}", cx, oz + 34f, fixtureTagPaint, fixtureTagBg)
                        }
                    }
                    WallSide.FRONT -> {
                        val cx = ox + centerCm * scale
                        val y = oz + roomPxD
                        val x0 = cx - fixW / 2f
                        val x1 = cx + fixW / 2f
                        if (fix.type == FixtureType.DOOR) {
                            drawLine(FloorWoodLight, Offset(x0, y), Offset(x1, y), strokeWidth = 14f)
                            drawLine(activeColor, Offset(x0, y), Offset(x0, y - fixW * 0.85f), strokeWidth = 4.5f)
                            drawArc(
                                color = activeColor.copy(alpha = 0.78f),
                                startAngle = 270f, sweepAngle = 90f, useCenter = false,
                                topLeft = Offset(x0 - fixW * 0.85f, y - fixW * 0.85f),
                                size = Size(fixW * 1.7f, fixW * 1.7f),
                                style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                            )
                        } else {
                            drawLine(activeColor, Offset(x0, y), Offset(x1, y), strokeWidth = strokeW)
                        }
                        if (isSelected) {
                            drawCircle(Color.White, 10f, Offset(x0, y))
                            drawCircle(TerracottaPrimary, 10f, Offset(x0, y), style = Stroke(width = 3.5f))
                            drawCircle(Color.White, 10f, Offset(x1, y))
                            drawCircle(TerracottaPrimary, 10f, Offset(x1, y), style = Stroke(width = 3.5f))
                            drawTinyTag("${fix.type.label} ${fix.widthCm.roundToInt()}×${fix.heightCm.roundToInt()}", cx, y - 34f, fixtureTagPaint, fixtureTagBg)
                        }
                    }
                    WallSide.LEFT -> {
                        val cz = oz + centerCm * scale
                        val z0 = cz - fixW / 2f
                        val z1 = cz + fixW / 2f
                        if (fix.type == FixtureType.DOOR) {
                            drawLine(FloorWoodLight, Offset(ox, z0), Offset(ox, z1), strokeWidth = 14f)
                            drawLine(activeColor, Offset(ox, z1), Offset(ox + fixW * 0.85f, z1), strokeWidth = 4.5f)
                            drawArc(
                                color = activeColor.copy(alpha = 0.78f),
                                startAngle = 270f, sweepAngle = 90f, useCenter = false,
                                topLeft = Offset(ox - fixW * 0.85f, z1 - fixW * 0.85f),
                                size = Size(fixW * 1.7f, fixW * 1.7f),
                                style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                            )
                        } else {
                            drawLine(activeColor, Offset(ox, z0), Offset(ox, z1), strokeWidth = strokeW)
                        }
                        if (isSelected) {
                            drawCircle(Color.White, 10f, Offset(ox, z0))
                            drawCircle(TerracottaPrimary, 10f, Offset(ox, z0), style = Stroke(width = 3.5f))
                            drawCircle(Color.White, 10f, Offset(ox, z1))
                            drawCircle(TerracottaPrimary, 10f, Offset(ox, z1), style = Stroke(width = 3.5f))
                            drawTinyTag("${fix.type.label} ${fix.widthCm.roundToInt()}×${fix.heightCm.roundToInt()}", ox + 98f, cz, fixtureTagPaint, fixtureTagBg)
                        }
                    }
                    WallSide.RIGHT -> {
                        val cz = oz + centerCm * scale
                        val x = ox + roomPxW
                        val z0 = cz - fixW / 2f
                        val z1 = cz + fixW / 2f
                        if (fix.type == FixtureType.DOOR) {
                            drawLine(FloorWoodLight, Offset(x, z0), Offset(x, z1), strokeWidth = 14f)
                            drawLine(activeColor, Offset(x, z1), Offset(x - fixW * 0.85f, z1), strokeWidth = 4.5f)
                            drawArc(
                                color = activeColor.copy(alpha = 0.78f),
                                startAngle = 180f, sweepAngle = 90f, useCenter = false,
                                topLeft = Offset(x - fixW * 0.85f, z1 - fixW * 0.85f),
                                size = Size(fixW * 1.7f, fixW * 1.7f),
                                style = Stroke(width = 2.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                            )
                        } else {
                            drawLine(activeColor, Offset(x, z0), Offset(x, z1), strokeWidth = strokeW)
                        }
                        if (isSelected) {
                            drawCircle(Color.White, 10f, Offset(x, z0))
                            drawCircle(TerracottaPrimary, 10f, Offset(x, z0), style = Stroke(width = 3.5f))
                            drawCircle(Color.White, 10f, Offset(x, z1))
                            drawCircle(TerracottaPrimary, 10f, Offset(x, z1), style = Stroke(width = 3.5f))
                            drawTinyTag("${fix.type.label} ${fix.widthCm.roundToInt()}×${fix.heightCm.roundToInt()}", x - 98f, cz, fixtureTagPaint, fixtureTagBg)
                        }
                    }
                }
            }

            // Clearance measurement dashed lines from selected item to ALL 4 walls!
            val sel = room.items.find { it.id == selectedItemId }
            if (sel != null && showDimensions) {
                val aabb = GeometryMath.getAabb(sel)
                val clr = GeometryMath.computeClearance(sel, room.widthCm, room.depthCm)
                val cx = ox + sel.xCm * scale
                val cz = oz + sel.zCm * scale
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))

                val leftEdgePx = ox + aabb[0] * scale
                drawLine(SlateTealSecondary, Offset(ox, cz), Offset(leftEdgePx, cz), strokeWidth = 3f, pathEffect = dash)
                drawTinyTag("${clr.leftCm.roundToInt()} cm", (ox + leftEdgePx) / 2f, cz - 14f, clearanceTextPaint, clearanceBgPaint)

                val rightEdgePx = ox + aabb[2] * scale
                drawLine(SlateTealSecondary, Offset(rightEdgePx, cz), Offset(ox + roomPxW, cz), strokeWidth = 3f, pathEffect = dash)
                drawTinyTag("${clr.rightCm.roundToInt()} cm", (rightEdgePx + ox + roomPxW) / 2f, cz - 14f, clearanceTextPaint, clearanceBgPaint)

                val backEdgePx = oz + aabb[1] * scale
                drawLine(SlateTealSecondary, Offset(cx, oz), Offset(cx, backEdgePx), strokeWidth = 3f, pathEffect = dash)
                drawTinyTag("${clr.backCm.roundToInt()} cm", cx, (oz + backEdgePx) / 2f, clearanceTextPaint, clearanceBgPaint)

                val frontEdgePx = oz + aabb[3] * scale
                drawLine(SlateTealSecondary, Offset(cx, frontEdgePx), Offset(cx, oz + roomPxD), strokeWidth = 3f, pathEffect = dash)
                drawTinyTag("${clr.frontCm.roundToInt()} cm", cx, (frontEdgePx + oz + roomPxD) / 2f, clearanceTextPaint, clearanceBgPaint)
            }

            // Room outer dimension ruler lines
            if (showDimensions) {
                val topY = oz - 28f
                drawLine(WallOuterFill.copy(alpha = 0.7f), Offset(ox, topY), Offset(ox + roomPxW, topY), strokeWidth = 2.4f)
                drawLine(WallOuterFill.copy(alpha = 0.7f), Offset(ox, topY - 8f), Offset(ox, topY + 8f), strokeWidth = 2.4f)
                drawLine(WallOuterFill.copy(alpha = 0.7f), Offset(ox + roomPxW, topY - 8f), Offset(ox + roomPxW, topY + 8f), strokeWidth = 2.4f)
                nc.drawText("${room.widthCm.roundToInt()} cm", ox + roomPxW / 2f, topY - 12f, roomDimPaint)

                val rightX = ox + roomPxW + 30f
                drawLine(WallOuterFill.copy(alpha = 0.7f), Offset(rightX, oz), Offset(rightX, oz + roomPxD), strokeWidth = 2.4f)
                nc.save()
                nc.rotate(90f, rightX + 20f, oz + roomPxD / 2f)
                nc.drawText("${room.depthCm.roundToInt()} cm", rightX + 20f, oz + roomPxD / 2f, roomDimPaint)
                nc.restore()
            }
        }
    }
}

private fun DrawScope.drawTinyTag(
    text: String,
    x: Float,
    y: Float,
    textPaint: Paint,
    bgPaint: Paint
) {
    val nc = drawContext.canvas.nativeCanvas
    val w = textPaint.measureText(text)
    val rect = android.graphics.RectF(x - w / 2f - 10f, y - 16f, x + w / 2f + 10f, y + 12f)
    nc.drawRoundRect(rect, 10f, 10f, bgPaint)
    nc.drawText(text, x, y + 6f, textPaint)
}
