package com.example.ui.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.FixtureType
import com.example.model.RoomConfig
import com.example.model.RoomStats
import com.example.model.WallSide
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.FloorGridLine
import com.example.ui.theme.FloorWoodLight
import com.example.ui.theme.FloorWoodWarm
import com.example.ui.theme.SlateTealSecondary
import com.example.ui.theme.TerracottaPrimary
import com.example.ui.theme.WallInnerLight
import com.example.ui.theme.WallInnerShade
import com.example.ui.theme.WallOuterFill
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Camera3DState(
    val yawDeg: Float = -34f,
    val pitchDeg: Float = 31f,
    val zoom: Float = 1.0f,
    val panX: Float = 0f,
    val panY: Float = 0f
)

private data class ProjectedFace(
    val path: Path,
    val screenPts: List<Offset>,
    val fillColor: Color,
    val strokeColor: Color?,
    val depth: Float,
    val itemId: String?,
    val isFloorOrShadow: Boolean
)

@Composable
fun RoomCanvas3D(
    room: RoomConfig,
    stats: RoomStats,
    selectedItemId: String?,
    selectedFixtureId: String?,
    showGrid: Boolean,
    showDimensions: Boolean,
    showHumanScale: Boolean,
    cameraResetToken: Int,
    onSelectItem: (String?) -> Unit,
    onSelectFixture: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var yawDeg by remember(cameraResetToken) { mutableFloatStateOf(-34f) }
    var pitchDeg by remember(cameraResetToken) { mutableFloatStateOf(31f) }
    var zoom by remember(cameraResetToken) { mutableFloatStateOf(1.0f) }

    // Cache projected selectable faces and wall fixtures from latest draw frame for accurate tap hit-testing
    var lastInteractiveFaces by remember { mutableStateOf<List<ProjectedFace>>(emptyList()) }
    var lastFixtureQuads by remember { mutableStateOf<List<Pair<String, List<Offset>>>>(emptyList()) }

    val bgColor = MaterialTheme.colorScheme.background
    val labelTextColor = MaterialTheme.colorScheme.onBackground.toArgb()
    val pillBgColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f).toArgb()
    val pillBorderColor = MaterialTheme.colorScheme.outline.toArgb()

    val labelPaint = remember(labelTextColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelTextColor
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val pillPaint = remember(pillBgColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillBgColor
            style = Paint.Style.FILL
        }
    }
    val pillStrokePaint = remember(pillBorderColor) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        yawDeg = (yawDeg + pan.x * 0.28f) % 360f
                        pitchDeg = (pitchDeg + pan.y * 0.20f).coerceIn(13f, 82f)
                        zoom = (zoom * gestureZoom).coerceIn(0.62f, 2.15f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val hit = lastInteractiveFaces
                            .asReversed()
                            .firstOrNull { pf ->
                                pf.itemId != null && pointInPolygon(tap, pf.screenPts)
                            }
                        if (hit?.itemId != null) {
                            onSelectItem(hit.itemId)
                            return@detectTapGestures
                        }
                        val fixHit = lastFixtureQuads.firstOrNull { (_, pts) ->
                            pointInPolygon(tap, pts)
                        }
                        if (fixHit != null) {
                            onSelectFixture(fixHit.first)
                        } else {
                            onSelectItem(null)
                            onSelectFixture(null)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val rw = room.widthCm
            val rd = room.depthCm
            val rh = room.heightCm
            val halfW = rw / 2f
            val halfD = rd / 2f
            val maxDim = max(rw, rd)

            val yawRad = Math.toRadians(yawDeg.toDouble())
            val pitchRad = Math.toRadians(pitchDeg.toDouble())
            val cy = cos(yawRad).toFloat()
            val sy = sin(yawRad).toFloat()
            val cp = cos(pitchRad).toFloat()
            val sp = sin(pitchRad).toFloat()

            // Unit vector from room center toward camera (for backface culling & wall cutaway)
            val eyeX = -sy * cp
            val eyeY = sp
            val eyeZ = cy * cp

            // Warm sunlight direction (slightly elevated from upper-left front)
            val lightRaw = Vec3(-0.38f, 0.82f, 0.44f)
            val lightLen = sqrt(lightRaw.x * lightRaw.x + lightRaw.y * lightRaw.y + lightRaw.z * lightRaw.z)
            val lx = lightRaw.x / lightLen
            val ly = lightRaw.y / lightLen
            val lz = lightRaw.z / lightLen

            val camDist = maxDim * 2.7f + rh * 0.9f
            val baseScale = (min(w, h) * 0.62f / maxDim) * zoom
            val centerX = w / 2f
            val centerY = h * 0.56f + (rh * 0.14f * baseScale * cp)

            fun project(v: Vec3): Pair<Offset, Float> {
                val rx = v.x * cy + v.z * sy
                val rz = -v.x * sy + v.z * cy
                val up = v.y * cp - rz * sp
                val camZ = v.y * sp + rz * cp
                val dist = (camDist - camZ).coerceAtLeast(100f)
                val persp = camDist / dist
                val sx = centerX + rx * persp * baseScale
                val syScreen = centerY - up * persp * baseScale
                return Offset(sx, syScreen) to dist
            }

            // 1. Floor slab base (architectural diorama plinth)
            val slabDepth = 16f
            drawFloorPlinth(halfW, halfD, slabDepth, ::project, bgColor)

            // 2. Floor surface (subtle warm wood)
            val f0 = project(Vec3(-halfW, 0f, -halfD)).first
            val f1 = project(Vec3(halfW, 0f, -halfD)).first
            val f2 = project(Vec3(halfW, 0f, halfD)).first
            val f3 = project(Vec3(-halfW, 0f, halfD)).first
            val floorPath = Path().apply {
                moveTo(f0.x, f0.y); lineTo(f1.x, f1.y); lineTo(f2.x, f2.y); lineTo(f3.x, f3.y); close()
            }
            drawPath(floorPath, FloorWoodLight)

            // Subtle floor plank stripes for tactile scale
            val plankStep = 50f
            var px = -halfW + plankStep
            var alt = false
            while (px < halfW) {
                if (alt) {
                    val xEnd = min(px + plankStep, halfW)
                    val s0 = project(Vec3(px, 0.1f, -halfD)).first
                    val s1 = project(Vec3(xEnd, 0.1f, -halfD)).first
                    val s2 = project(Vec3(xEnd, 0.1f, halfD)).first
                    val s3 = project(Vec3(px, 0.1f, halfD)).first
                    val p = Path().apply { moveTo(s0.x, s0.y); lineTo(s1.x, s1.y); lineTo(s2.x, s2.y); lineTo(s3.x, s3.y); close() }
                    drawPath(p, FloorWoodWarm.copy(alpha = 0.42f))
                }
                alt = !alt
                px += plankStep
            }

            // 3. Architectural 50 cm grid on floor
            if (showGrid) {
                var gx = -halfW
                while (gx <= halfW + 0.5f) {
                    val isMajor = abs((gx + halfW) % 100f) < 1f
                    val a = project(Vec3(gx, 0.2f, -halfD)).first
                    val b = project(Vec3(gx, 0.2f, halfD)).first
                    drawLine(
                        color = FloorGridLine.copy(alpha = if (isMajor) 0.72f else 0.38f),
                        start = a,
                        end = b,
                        strokeWidth = if (isMajor) 2.2f else 1.2f
                    )
                    gx += 50f
                }
                var gz = -halfD
                while (gz <= halfD + 0.5f) {
                    val isMajor = abs((gz + halfD) % 100f) < 1f
                    val a = project(Vec3(-halfW, 0.2f, gz)).first
                    val b = project(Vec3(halfW, 0.2f, gz)).first
                    drawLine(
                        color = FloorGridLine.copy(alpha = if (isMajor) 0.72f else 0.38f),
                        start = a,
                        end = b,
                        strokeWidth = if (isMajor) 2.2f else 1.2f
                    )
                    gz += 50f
                }
            }

            // Floor edge border
            drawPath(floorPath, WallOuterFill.copy(alpha = 0.5f), style = Stroke(width = 2.4f))

            // 4. Cutaway Walls (only render walls facing the camera eye!)
            val showBack = eyeZ > -0.05f
            val showFront = -eyeZ > -0.05f
            val showLeft = eyeX > -0.05f
            val showRight = -eyeX > -0.05f

            val wallThickness = 10f
            val wallHeight = rh * 0.78f // slightly lowered architectural cutaway so interior feels airy

            fun drawWallWithFixtures(side: WallSide): List<Pair<String, List<Offset>>> {
                val (c0, c1, c2, c3, baseColor) = when (side) {
                    WallSide.BACK -> WallQuad(
                        Vec3(-halfW, 0f, -halfD), Vec3(halfW, 0f, -halfD),
                        Vec3(halfW, wallHeight, -halfD), Vec3(-halfW, wallHeight, -halfD),
                        WallInnerLight
                    )
                    WallSide.FRONT -> WallQuad(
                        Vec3(halfW, 0f, halfD), Vec3(-halfW, 0f, halfD),
                        Vec3(-halfW, wallHeight, halfD), Vec3(halfW, wallHeight, halfD),
                        WallInnerLight
                    )
                    WallSide.LEFT -> WallQuad(
                        Vec3(-halfW, 0f, halfD), Vec3(-halfW, 0f, -halfD),
                        Vec3(-halfW, wallHeight, -halfD), Vec3(-halfW, wallHeight, halfD),
                        WallInnerShade
                    )
                    WallSide.RIGHT -> WallQuad(
                        Vec3(halfW, 0f, -halfD), Vec3(halfW, 0f, halfD),
                        Vec3(halfW, wallHeight, halfD), Vec3(halfW, wallHeight, -halfD),
                        WallInnerShade
                    )
                }

                val p0 = project(c0).first
                val p1 = project(c1).first
                val p2 = project(c2).first
                val p3 = project(c3).first
                val wp = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close() }
                drawPath(wp, baseColor)
                // Baseboard skirting
                val b2 = project(c0.copy(y = 11f)).first
                val b3 = project(c1.copy(y = 11f)).first
                val sk = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(b3.x, b3.y); lineTo(b2.x, b2.y); close() }
                drawPath(sk, Color(0xFFD2C4B0))
                drawPath(wp, Color(0xFFB5A996), style = Stroke(width = 2f))

                // Top wall thickness rim
                val rim = when (side) {
                    WallSide.BACK -> listOf(c3, c2, c2.copy(z = -halfD - wallThickness), c3.copy(z = -halfD - wallThickness))
                    WallSide.FRONT -> listOf(c3, c2, c2.copy(z = halfD + wallThickness), c3.copy(z = halfD + wallThickness))
                    WallSide.LEFT -> listOf(c3, c2, c2.copy(x = -halfW - wallThickness), c3.copy(x = -halfW - wallThickness))
                    WallSide.RIGHT -> listOf(c3, c2, c2.copy(x = halfW + wallThickness), c3.copy(x = halfW + wallThickness))
                }.map { project(it).first }
                val rp = Path().apply { moveTo(rim[0].x, rim[0].y); lineTo(rim[1].x, rim[1].y); lineTo(rim[2].x, rim[2].y); lineTo(rim[3].x, rim[3].y); close() }
                drawPath(rp, Color(0xFFCDC2B2))

                val frameFixtureQuads = mutableListOf<Pair<String, List<Offset>>>()

                // Fixtures (doors & windows) on this wall
                room.fixtures.filter { it.wall == side }.forEach { fix ->
                    val isSelected = fix.id == selectedFixtureId
                    val y0 = if (fix.type == FixtureType.DOOR) 0f else fix.sillHeightCm.coerceAtLeast(15f)
                    val y1 = min(y0 + fix.heightCm, wallHeight - 6f).coerceAtLeast(y0 + 30f)
                    val span = if (side == WallSide.BACK || side == WallSide.FRONT) rw else rd
                    val centerOffset = (fix.clampedOffsetRatio(span) - 0.5f) * span
                    val hwFix = (fix.widthCm / 2f).coerceAtMost(span / 2f - 4f)
                    val fc = when (side) {
                        WallSide.BACK -> listOf(
                            Vec3(centerOffset - hwFix, y0, -halfD + 0.8f),
                            Vec3(centerOffset + hwFix, y0, -halfD + 0.8f),
                            Vec3(centerOffset + hwFix, y1, -halfD + 0.8f),
                            Vec3(centerOffset - hwFix, y1, -halfD + 0.8f)
                        )
                        WallSide.FRONT -> listOf(
                            Vec3(centerOffset - hwFix, y0, halfD - 0.8f),
                            Vec3(centerOffset + hwFix, y0, halfD - 0.8f),
                            Vec3(centerOffset + hwFix, y1, halfD - 0.8f),
                            Vec3(centerOffset - hwFix, y1, halfD - 0.8f)
                        )
                        WallSide.LEFT -> listOf(
                            Vec3(-halfW + 0.8f, y0, centerOffset - hwFix),
                            Vec3(-halfW + 0.8f, y0, centerOffset + hwFix),
                            Vec3(-halfW + 0.8f, y1, centerOffset + hwFix),
                            Vec3(-halfW + 0.8f, y1, centerOffset - hwFix)
                        )
                        WallSide.RIGHT -> listOf(
                            Vec3(halfW - 0.8f, y0, centerOffset - hwFix),
                            Vec3(halfW - 0.8f, y0, centerOffset + hwFix),
                            Vec3(halfW - 0.8f, y1, centerOffset + hwFix),
                            Vec3(halfW - 0.8f, y1, centerOffset - hwFix)
                        )
                    }.map { project(it).first }
                    frameFixtureQuads.add(fix.id to fc)
                    val fp = Path().apply { moveTo(fc[0].x, fc[0].y); lineTo(fc[1].x, fc[1].y); lineTo(fc[2].x, fc[2].y); lineTo(fc[3].x, fc[3].y); close() }
                    val strokeColor = if (isSelected) TerracottaPrimary else if (fix.type == FixtureType.DOOR) Color(0xFF5D4331) else Color(0xFF8C7A68)
                    val strokeWidth = if (isSelected) 6f else 3.2f
                    if (fix.type == FixtureType.DOOR) {
                        drawPath(fp, Color(0xFF9C724E))
                        drawPath(fp, strokeColor, style = Stroke(width = strokeWidth))
                    } else {
                        drawPath(fp, Color(0xFFD5E6EE))
                        drawPath(fp, strokeColor, style = Stroke(width = strokeWidth))
                        val midTop = Offset((fc[2].x + fc[3].x) / 2f, (fc[2].y + fc[3].y) / 2f)
                        val midBot = Offset((fc[0].x + fc[1].x) / 2f, (fc[0].y + fc[1].y) / 2f)
                        drawLine(strokeColor, midTop, midBot, strokeWidth = 2.2f)
                    }
                }
                return frameFixtureQuads
            }

            val collectedFixtures = mutableListOf<Pair<String, List<Offset>>>()
            if (showBack) collectedFixtures.addAll(drawWallWithFixtures(WallSide.BACK))
            if (showFront) collectedFixtures.addAll(drawWallWithFixtures(WallSide.FRONT))
            if (showLeft) collectedFixtures.addAll(drawWallWithFixtures(WallSide.LEFT))
            if (showRight) collectedFixtures.addAll(drawWallWithFixtures(WallSide.RIGHT))
            lastFixtureQuads = collectedFixtures

            // 5. Build all 3D furniture faces + optional human scale figure
            val allFaces = mutableListOf<Face3D>()
            room.items.forEach { item ->
                val isIssue = stats.collidingIds.contains(item.id) || stats.outOfBoundsIds.contains(item.id)
                val isSelected = item.id == selectedItemId
                val tint = when {
                    isIssue -> CollisionCoral
                    isSelected -> TerracottaPrimary
                    else -> null
                }
                allFaces.addAll(FurnitureMesh3D.buildItemFaces(item, halfW, halfD, tint))
            }

            if (showHumanScale) {
                // Place scale figure near the right front corner (or slightly outside if room crowded)
                val hx = (rw - 36f).coerceAtLeast(36f)
                val hz = (rd - 38f).coerceAtLeast(38f)
                allFaces.addAll(FurnitureMesh3D.buildHumanScaleFaces(hx, hz, halfW, halfD))
            }

            // 6. Project, cull backfaces, shade, and painter-sort
            val projectedFaces = ArrayList<ProjectedFace>(allFaces.size)
            for (face in allFaces) {
                // Backface cull for solid non-floor faces
                if (!face.isFloorOrShadow) {
                    val dotEye = face.normal.x * eyeX + face.normal.y * eyeY + face.normal.z * eyeZ
                    if (dotEye < -0.02f) continue
                }
                var depthSum = 0f
                val pts = ArrayList<Offset>(face.corners.size)
                for (c in face.corners) {
                    val (pt, dist) = project(c)
                    pts.add(pt)
                    depthSum += dist
                }
                val avgDepth = depthSum / face.corners.size + face.sortBias

                val shadedColor = if (face.isFloorOrShadow) {
                    face.baseColor
                } else {
                    val ndl = (face.normal.x * lx + face.normal.y * ly + face.normal.z * lz).coerceIn(0f, 1f)
                    val factor = 0.68f + ndl * 0.40f
                    FurnitureMesh3D.shade(face.baseColor, factor)
                }

                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                    close()
                }
                val sColor = face.strokeColor ?: if (face.strokeAlpha > 0f) {
                    Color.Black.copy(alpha = face.strokeAlpha)
                } else null

                projectedFaces.add(
                    ProjectedFace(
                        path = path,
                        screenPts = pts,
                        fillColor = shadedColor,
                        strokeColor = sColor,
                        depth = avgDepth,
                        itemId = face.itemId,
                        isFloorOrShadow = face.isFloorOrShadow
                    )
                )
            }

            // Painter's algorithm: farthest first (largest depth)
            projectedFaces.sortByDescending { it.depth }
            lastInteractiveFaces = projectedFaces

            for (pf in projectedFaces) {
                drawPath(pf.path, pf.fillColor)
                pf.strokeColor?.let {
                    drawPath(pf.path, it, style = Stroke(width = if (pf.itemId == selectedItemId) 1.8f else 1.1f))
                }
            }

            // 7. Highlight ring around selected or colliding furniture on floor
            room.items.forEach { item ->
                val isSelected = item.id == selectedItemId
                val isIssue = stats.collidingIds.contains(item.id) || stats.outOfBoundsIds.contains(item.id)
                if (isSelected || isIssue) {
                    val ringColor = if (isIssue) CollisionCoral else TerracottaPrimary
                    val corners = GeometryMath.getCorners(item)
                    val rp = corners.map { project(Vec3(it.x - halfW, 2.5f, it.z - halfD)).first }
                    val rPath = Path().apply {
                        moveTo(rp[0].x, rp[0].y)
                        for (i in 1 until rp.size) lineTo(rp[i].x, rp[i].y)
                        close()
                    }
                    drawPath(rPath, ringColor.copy(alpha = 0.14f))
                    drawPath(rPath, ringColor, style = Stroke(width = 4f))
                }
            }

            // 8. Architectural dimension labels on room outer edges + selected item badge
            if (showDimensions) {
                // Front width label
                val wMid = project(Vec3(0f, -6f, halfD + 30f)).first
                drawDimPill(
                    text = "${rw.toInt()} cm",
                    x = wMid.x,
                    y = wMid.y,
                    textPaint = labelPaint,
                    bgPaint = pillPaint,
                    strokePaint = pillStrokePaint
                )
                // Right/Left depth label
                val dX = if (eyeX > 0f) halfW + 34f else -halfW - 34f
                val dMid = project(Vec3(dX, -6f, 0f)).first
                drawDimPill(
                    text = "${rd.toInt()} cm",
                    x = dMid.x,
                    y = dMid.y,
                    textPaint = labelPaint,
                    bgPaint = pillPaint,
                    strokePaint = pillStrokePaint
                )

                // Selected item floating dimension tag
                room.items.find { it.id == selectedItemId }?.let { sel ->
                    val topCenter = project(Vec3(sel.xCm - halfW, sel.heightCm + 26f, sel.zCm - halfD)).first
                    val tagText = "${sel.widthCm.toInt()}×${sel.depthCm.toInt()}×${sel.heightCm.toInt()} cm"
                    val accentPaint = Paint(pillPaint).apply { color = SlateTealSecondary.toArgb() }
                    val whiteText = Paint(labelPaint).apply { color = android.graphics.Color.WHITE }
                    drawDimPill(tagText, topCenter.x, topCenter.y, whiteText, accentPaint, null)
                }
            }
        }
    }
}

private data class WallQuad(
    val c0: Vec3,
    val c1: Vec3,
    val c2: Vec3,
    val c3: Vec3,
    val color: Color
)

private fun DrawScope.drawFloorPlinth(
    halfW: Float,
    halfD: Float,
    slabDepth: Float,
    project: (Vec3) -> Pair<Offset, Float>,
    bgColor: Color
) {
    val sides = listOf(
        Triple(
            listOf(Vec3(-halfW, -slabDepth, halfD), Vec3(halfW, -slabDepth, halfD), Vec3(halfW, 0f, halfD), Vec3(-halfW, 0f, halfD)),
            Color(0xFFCBBBA4),
            bgColor
        ),
        Triple(
            listOf(Vec3(halfW, -slabDepth, -halfD), Vec3(-halfW, -slabDepth, -halfD), Vec3(-halfW, 0f, -halfD), Vec3(halfW, 0f, -halfD)),
            Color(0xFFC3B29B),
            bgColor
        ),
        Triple(
            listOf(Vec3(-halfW, -slabDepth, -halfD), Vec3(-halfW, -slabDepth, halfD), Vec3(-halfW, 0f, halfD), Vec3(-halfW, 0f, -halfD)),
            Color(0xFFBBA992),
            bgColor
        ),
        Triple(
            listOf(Vec3(halfW, -slabDepth, halfD), Vec3(halfW, -slabDepth, -halfD), Vec3(halfW, 0f, -halfD), Vec3(halfW, 0f, halfD)),
            Color(0xFFBBA992),
            bgColor
        )
    )
    for ((corners, color, _) in sides) {
        val pts = corners.map { project(it).first }
        val p = Path().apply {
            moveTo(pts[0].x, pts[0].y); lineTo(pts[1].x, pts[1].y); lineTo(pts[2].x, pts[2].y); lineTo(pts[3].x, pts[3].y); close()
        }
        drawPath(p, color)
    }
}

private fun DrawScope.drawDimPill(
    text: String,
    x: Float,
    y: Float,
    textPaint: Paint,
    bgPaint: Paint,
    strokePaint: Paint?
) {
    val nc = drawContext.canvas.nativeCanvas
    val textW = textPaint.measureText(text)
    val padX = 16f
    val halfH = 18f
    val rect = android.graphics.RectF(x - textW / 2f - padX, y - halfH, x + textW / 2f + padX, y + halfH)
    nc.drawRoundRect(rect, 18f, 18f, bgPaint)
    if (strokePaint != null) nc.drawRoundRect(rect, 18f, 18f, strokePaint)
    val baseline = y - (textPaint.descent() + textPaint.ascent()) / 2f
    nc.drawText(text, x, baseline, textPaint)
}

private fun pointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
    if (polygon.size < 3) return false
    var inside = false
    var j = polygon.size - 1
    for (i in polygon.indices) {
        val pi = polygon[i]
        val pj = polygon[j]
        val intersect = ((pi.y > point.y) != (pj.y > point.y)) &&
            (point.x < (pj.x - pi.x) * (point.y - pi.y) / ((pj.y - pi.y).takeIf { abs(it) > 0.0001f } ?: 0.0001f) + pi.x)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}
