package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.FurniturePreset
import com.example.model.PlacedFurniture
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Renders a crisp real-time isometric 3D thumbnail of any furniture preset
 * using our exact FurnitureMesh3D geometry builder.
 */
@Composable
fun FurniturePreviewThumb(
    preset: FurniturePreset,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val sample = PlacedFurniture(
            id = preset.id,
            name = preset.name,
            type = preset.type,
            xCm = 0f,
            zCm = 0f,
            widthCm = preset.defaultWidthCm,
            depthCm = preset.defaultDepthCm,
            heightCm = preset.defaultHeightCm,
            rotationDeg = 0f,
            colorLong = preset.defaultColorLong
        )
        val faces = FurnitureMesh3D.buildItemFaces(sample, 0f, 0f)
        val maxDim = max(max(preset.defaultWidthCm, preset.defaultDepthCm), preset.defaultHeightCm)
        val scale = min(size.width, size.height) * 0.72f / maxDim.coerceAtLeast(30f)

        val yaw = Math.toRadians(-35.0)
        val pitch = Math.toRadians(28.0)
        val cy = cos(yaw).toFloat()
        val sy = sin(yaw).toFloat()
        val cp = cos(pitch).toFloat()
        val sp = sin(pitch).toFloat()
        val eyeX = -sy * cp
        val eyeY = sp
        val eyeZ = cy * cp

        val lRaw = Vec3(-0.4f, 0.85f, 0.45f)
        val lLen = sqrt(lRaw.x * lRaw.x + lRaw.y * lRaw.y + lRaw.z * lRaw.z)

        val cx = size.width / 2f
        val cz = size.height * 0.62f + preset.defaultHeightCm * 0.14f * scale

        fun proj(v: Vec3): Pair<Offset, Float> {
            val rx = v.x * cy + v.z * sy
            val rz = -v.x * sy + v.z * cy
            val up = v.y * cp - rz * sp
            val camZ = v.y * sp + rz * cp
            return Offset(cx + rx * scale, cz - up * scale) to (400f - camZ)
        }

        val sorted = faces.mapNotNull { face ->
            if (!face.isFloorOrShadow) {
                val dot = face.normal.x * eyeX + face.normal.y * eyeY + face.normal.z * eyeZ
                if (dot < -0.02f) return@mapNotNull null
            }
            var dSum = 0f
            val pts = face.corners.map { c ->
                val (p, d) = proj(c)
                dSum += d
                p
            }
            val color = if (face.isFloorOrShadow) {
                face.baseColor
            } else {
                val ndl = (face.normal.x * (lRaw.x / lLen) + face.normal.y * (lRaw.y / lLen) + face.normal.z * (lRaw.z / lLen)).coerceIn(0f, 1f)
                FurnitureMesh3D.shade(face.baseColor, 0.72f + ndl * 0.36f)
            }
            Triple(pts, color, dSum / pts.size + face.sortBias)
        }.sortedByDescending { it.third }

        for ((pts, color, _) in sorted) {
            val p = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                close()
            }
            drawPath(p, color)
            if (color.alpha > 0.5f) {
                drawPath(p, Color.Black.copy(alpha = 0.14f), style = Stroke(width = 1f))
            }
        }
    }
}
