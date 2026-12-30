package com.example.ui.canvas

import androidx.compose.ui.graphics.Color
import com.example.model.FurnitureType
import com.example.model.PlacedFurniture
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Face3D(
    val corners: List<Vec3>,
    val normal: Vec3,
    val baseColor: Color,
    val itemId: String? = null,
    val isFloorOrShadow: Boolean = false,
    val strokeColor: Color? = null,
    val strokeAlpha: Float = 0.22f,
    val sortBias: Float = 0f
)

object FurnitureMesh3D {

    private val legWood = Color(0xFF5D4331)
    private val darkTrim = Color(0xFF3A2E26)
    private val pillowLight = Color(0xFFF8F4EE)
    private val terracottaPot = Color(0xFFB55D3C)
    private val foliageDark = Color(0xFF3D6949)
    private val foliageMid = Color(0xFF52835B)
    private val foliageLight = Color(0xFF6B9E70)
    private val tvScreen = Color(0xFF1F2328)
    private val bookAccentA = Color(0xFFB85D3B)
    private val bookAccentB = Color(0xFF2F5D5B)
    private val bookAccentC = Color(0xFFCFA25A)

    fun shade(color: Color, factor: Float): Color {
        return Color(
            red = (color.red * factor).coerceIn(0f, 1f),
            green = (color.green * factor).coerceIn(0f, 1f),
            blue = (color.blue * factor).coerceIn(0f, 1f),
            alpha = color.alpha
        )
    }

    fun mix(a: Color, b: Color, t: Float): Color {
        val k = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * k,
            green = a.green + (b.green - a.green) * k,
            blue = a.blue + (b.blue - a.blue) * k,
            alpha = a.alpha + (b.alpha - a.alpha) * k
        )
    }

    fun buildItemFaces(
        item: PlacedFurniture,
        roomHalfW: Float,
        roomHalfD: Float,
        tintColor: Color? = null
    ): List<Face3D> {
        val out = mutableListOf<Face3D>()
        val base = if (tintColor != null) mix(item.color, tintColor, 0.55f) else item.color
        val cx = item.xCm - roomHalfW
        val cz = item.zCm - roomHalfD
        val rad = Math.toRadians(item.rotationDeg.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()

        fun toWorld(lx: Float, ly: Float, lz: Float): Vec3 = Vec3(
            x = cx + lx * cosA - lz * sinA,
            y = ly,
            z = cz + lx * sinA + lz * cosA
        )

        fun rotNormal(nx: Float, ny: Float, nz: Float): Vec3 = Vec3(
            x = nx * cosA - nz * sinA,
            y = ny,
            z = nx * sinA + nz * cosA
        )

        fun addBox(
            lx0: Float, lx1: Float,
            ly0: Float, ly1: Float,
            lz0: Float, lz1: Float,
            color: Color,
            strokeAlpha: Float = 0.22f,
            bias: Float = 0f
        ) {
            val minX = min(lx0, lx1)
            val maxX = max(lx0, lx1)
            val minY = min(ly0, ly1)
            val maxY = max(ly0, ly1)
            val minZ = min(lz0, lz1)
            val maxZ = max(lz0, lz1)

            val p000 = toWorld(minX, minY, minZ)
            val p100 = toWorld(maxX, minY, minZ)
            val p110 = toWorld(maxX, maxY, minZ)
            val p010 = toWorld(minX, maxY, minZ)
            val p001 = toWorld(minX, minY, maxZ)
            val p101 = toWorld(maxX, minY, maxZ)
            val p111 = toWorld(maxX, maxY, maxZ)
            val p011 = toWorld(minX, maxY, maxZ)

            // Top (+Y)
            out.add(Face3D(listOf(p010, p110, p111, p011), Vec3(0f, 1f, 0f), color, item.id, strokeAlpha = strokeAlpha, sortBias = bias))
            // Front (+Z)
            out.add(Face3D(listOf(p001, p101, p111, p011), rotNormal(0f, 0f, 1f), color, item.id, strokeAlpha = strokeAlpha, sortBias = bias))
            // Back (-Z)
            out.add(Face3D(listOf(p100, p000, p010, p110), rotNormal(0f, 0f, -1f), color, item.id, strokeAlpha = strokeAlpha, sortBias = bias))
            // Right (+X)
            out.add(Face3D(listOf(p101, p100, p110, p111), rotNormal(1f, 0f, 0f), color, item.id, strokeAlpha = strokeAlpha, sortBias = bias))
            // Left (-X)
            out.add(Face3D(listOf(p000, p001, p011, p010), rotNormal(-1f, 0f, 0f), color, item.id, strokeAlpha = strokeAlpha, sortBias = bias))
        }

        val w = item.widthCm
        val d = item.depthCm
        val h = item.heightCm
        val hw = w / 2f
        val hd = d / 2f

        // Soft ground contact shadow slightly larger than footprint (skip for thin rugs)
        if (!item.isRug) {
            val sp = 4f
            out.add(
                Face3D(
                    corners = listOf(
                        toWorld(-hw - sp, 0.4f, -hd - sp),
                        toWorld(hw + sp, 0.4f, -hd - sp),
                        toWorld(hw + sp, 0.4f, hd + sp),
                        toWorld(-hw - sp, 0.4f, hd + sp)
                    ),
                    normal = Vec3(0f, 1f, 0f),
                    baseColor = Color(0x38281D15),
                    itemId = null,
                    isFloorOrShadow = true,
                    strokeAlpha = 0f,
                    sortBias = -1000f
                )
            )
        }

        when (item.type) {
            FurnitureType.SOFA_1, FurnitureType.SOFA_2, FurnitureType.SOFA -> {
                val legH = (h * 0.14f).coerceIn(6f, 14f)
                val seatH = h * 0.48f
                val armW = when (item.type) {
                    FurnitureType.SOFA_1 -> (w * 0.14f).coerceIn(9f, 15f)
                    FurnitureType.SOFA_2 -> (w * 0.12f).coerceIn(10f, 16f)
                    else -> (w * 0.10f).coerceIn(10f, 18f)
                }
                val backD = (d * 0.22f).coerceIn(14f, 24f)
                val legColor = tintColor?.let { mix(legWood, it, 0.4f) } ?: legWood
                // 4 wooden legs
                val lx = hw - 7f
                val lz = hd - 7f
                addBox(-lx - 3f, -lx + 3f, 0f, legH, -lz - 3f, -lz + 3f, legColor, 0.15f)
                addBox(lx - 3f, lx + 3f, 0f, legH, -lz - 3f, -lz + 3f, legColor, 0.15f)
                addBox(-lx - 3f, -lx + 3f, 0f, legH, lz - 3f, lz + 3f, legColor, 0.15f)
                addBox(lx - 3f, lx + 3f, 0f, legH, lz - 3f, lz + 3f, legColor, 0.15f)
                // Base frame
                addBox(-hw, hw, legH, seatH - 8f, -hd, hd, shade(base, 0.92f))
                // Seat cushions matched exactly to seating capacity
                val innerW = w - armW * 2f
                val cCount = when (item.type) {
                    FurnitureType.SOFA_1 -> 1
                    FurnitureType.SOFA_2 -> 2
                    else -> if (w >= 175f) 3 else 2
                }
                val cw = innerW / cCount
                for (i in 0 until cCount) {
                    val x0 = -hw + armW + i * cw + 1.2f
                    val x1 = x0 + cw - 2.4f
                    addBox(x0, x1, seatH - 8f, seatH + 3f, -hd + backD - 2f, hd - 1f, shade(base, 1.03f), 0.18f)
                }
                // Backrest
                addBox(-hw, hw, legH, h, -hd, -hd + backD, shade(base, 0.97f))
                // Armrests
                val armH = h * 0.72f
                addBox(-hw, -hw + armW, legH, armH, -hd + backD, hd, shade(base, 0.94f))
                addBox(hw - armW, hw, legH, armH, -hd + backD, hd, shade(base, 0.94f))
                // Accent pillows
                val pillowC = mix(pillowLight, Color(0xFFB85D3B), 0.18f)
                if (item.type == FurnitureType.SOFA_1) {
                    val pw = (innerW * 0.56f).coerceIn(22f, 36f)
                    addBox(-pw / 2f, pw / 2f, seatH + 3f, seatH + 25f, -hd + backD + 1f, -hd + backD + 11f, pillowLight, 0.12f)
                } else {
                    val pw = (innerW * 0.24f).coerceIn(18f, 26f)
                    addBox(-hw + armW + 4f, -hw + armW + 4f + pw, seatH + 3f, seatH + 26f, -hd + backD + 1f, -hd + backD + 11f, pillowC, 0.12f)
                    addBox(hw - armW - 4f - pw, hw - armW - 4f, seatH + 3f, seatH + 26f, -hd + backD + 1f, -hd + backD + 11f, pillowLight, 0.12f)
                }
            }

            FurnitureType.SOFA_L -> {
                val legH = (h * 0.13f).coerceIn(6f, 12f)
                val seatH = h * 0.48f
                val armW = 14f
                val backD = 20f
                val mainD = (d * 0.56f).coerceIn(72f, 96f)
                val chaiseW = (w * 0.36f).coerceIn(72f, 100f)
                // Main base
                addBox(-hw, hw, legH, seatH, -hd, -hd + mainD, shade(base, 0.98f))
                // L extension (chaise on right front)
                addBox(hw - chaiseW, hw, legH, seatH, -hd + mainD, hd, shade(base, 1.02f))
                // Backrest
                addBox(-hw, hw, legH, h, -hd, -hd + backD, shade(base, 0.95f))
                // Armrests
                addBox(-hw, -hw + armW, legH, h * 0.72f, -hd + backD, -hd + mainD, shade(base, 0.92f))
                addBox(hw - armW, hw, legH, h * 0.72f, -hd + backD, -hd + mainD * 0.9f, shade(base, 0.92f))
                // Cushions accent
                addBox(-hw + armW + 4f, -hw + armW + 28f, seatH, seatH + 24f, -hd + backD + 2f, -hd + backD + 12f, pillowLight, 0.12f)
            }

            FurnitureType.ARMCHAIR -> {
                val legH = h * 0.22f
                val seatH = h * 0.50f
                val armW = 10f
                val backD = 16f
                val lx = hw - 6f
                val lz = hd - 6f
                addBox(-lx - 2.5f, -lx + 2.5f, 0f, legH, -lz - 2.5f, -lz + 2.5f, legWood, 0.12f)
                addBox(lx - 2.5f, lx + 2.5f, 0f, legH, -lz - 2.5f, -lz + 2.5f, legWood, 0.12f)
                addBox(-lx - 2.5f, -lx + 2.5f, 0f, legH, lz - 2.5f, lz + 2.5f, legWood, 0.12f)
                addBox(lx - 2.5f, lx + 2.5f, 0f, legH, lz - 2.5f, lz + 2.5f, legWood, 0.12f)
                addBox(-hw + armW, hw - armW, legH, seatH, -hd + backD, hd, shade(base, 1.03f))
                addBox(-hw, hw, legH, h, -hd, -hd + backD, shade(base, 0.96f))
                addBox(-hw, -hw + armW, legH, h * 0.70f, -hd + backD, hd - 2f, shade(base, 0.90f))
                addBox(hw - armW, hw, legH, h * 0.70f, -hd + backD, hd - 2f, shade(base, 0.90f))
            }

            FurnitureType.COFFEE_TABLE, FurnitureType.DINING_TABLE, FurnitureType.DESK -> {
                val topT = if (item.type == FurnitureType.COFFEE_TABLE) 5f else 4.5f
                val legT = if (item.type == FurnitureType.DINING_TABLE) 6f else 5f
                val inset = if (item.type == FurnitureType.DINING_TABLE) 10f else 7f
                val legColor = shade(base, 0.72f)
                addBox(-hw + inset, -hw + inset + legT, 0f, h - topT, -hd + inset, -hd + inset + legT, legColor, 0.15f)
                addBox(hw - inset - legT, hw - inset, 0f, h - topT, -hd + inset, -hd + inset + legT, legColor, 0.15f)
                addBox(-hw + inset, -hw + inset + legT, 0f, h - topT, hd - inset - legT, hd - inset, legColor, 0.15f)
                addBox(hw - inset - legT, hw - inset, 0f, h - topT, hd - inset - legT, hd - inset, legColor, 0.15f)
                // Tabletop slab
                addBox(-hw, hw, h - topT, h, -hd, hd, shade(base, 1.04f))
                // Small drawer accent for desk
                if (item.type == FurnitureType.DESK) {
                    addBox(hw - inset - 32f, hw - inset, h - topT - 12f, h - topT, -hd + inset, hd - inset, shade(base, 0.88f))
                }
            }

            FurnitureType.TV_STAND -> {
                val legH = 12f
                val bodyTop = h
                val lx = hw - 8f
                val lz = hd - 6f
                addBox(-lx - 2.5f, -lx + 2.5f, 0f, legH, -lz - 2.5f, -lz + 2.5f, legWood, 0.1f)
                addBox(lx - 2.5f, lx + 2.5f, 0f, legH, -lz - 2.5f, -lz + 2.5f, legWood, 0.1f)
                addBox(-lx - 2.5f, -lx + 2.5f, 0f, legH, lz - 2.5f, lz + 2.5f, legWood, 0.1f)
                addBox(lx - 2.5f, lx + 2.5f, 0f, legH, lz - 2.5f, lz + 2.5f, legWood, 0.1f)
                addBox(-hw, hw, legH, bodyTop, -hd, hd, base)
                // Recessed door divider panels on front
                addBox(-hw + 4f, -hw * 0.34f, legH + 4f, bodyTop - 4f, hd - 1f, hd + 1.5f, shade(base, 0.88f), 0.18f)
                addBox(hw * 0.34f, hw - 4f, legH + 4f, bodyTop - 4f, hd - 1f, hd + 1.5f, shade(base, 0.88f), 0.18f)
                // Sleek flat-screen TV silhouette perched on top
                val tvW = (w * 0.72f).coerceAtMost(135f)
                val tvH = (tvW * 0.54f).coerceAtMost(74f)
                addBox(-tvW * 0.25f, tvW * 0.25f, bodyTop, bodyTop + 3f, -6f, 6f, darkTrim, 0.1f)
                addBox(-tvW / 2f, tvW / 2f, bodyTop + 3f, bodyTop + 3f + tvH, -2.5f, 2.5f, tvScreen, 0.15f)
            }

            FurnitureType.PARTITION -> {
                val baseH = 9f
                val topBarH = 6f
                val frameW = 5.5f
                val slatD = (d * 0.55f).coerceIn(5f, 12f)
                val accentColor = tintColor?.let { mix(legWood, it, 0.4f) } ?: shade(base, 0.86f)
                // Weighted base plinth runner
                addBox(-hw, hw, 0f, baseH, -hd, hd, shade(base, 0.80f), 0.18f)
                // Top lintel frame
                addBox(-hw, hw, h - topBarH, h, -slatD / 2f, slatD / 2f, accentColor, 0.16f)
                // Left & right outer vertical stiles
                addBox(-hw, -hw + frameW, baseH, h - topBarH, -slatD / 2f, slatD / 2f, accentColor, 0.16f)
                addBox(hw - frameW, hw, baseH, h - topBarH, -slatD / 2f, slatD / 2f, accentColor, 0.16f)
                // Decorative horizontal shelf bar at waist height
                val shelfY = (h * 0.34f).coerceIn(45f, 75f)
                addBox(-hw + frameW, hw - frameW, shelfY, shelfY + 3.5f, -hd * 0.85f, hd * 0.85f, shade(base, 1.04f), 0.18f)
                // Evenly spaced vertical wooden slats (kisi-kisi)
                val innerSpan = (w - frameW * 2f).coerceAtLeast(20f)
                val slatCount = (innerSpan / 16f).toInt().coerceIn(4, 14)
                val step = innerSpan / (slatCount + 1)
                val slatHalfW = 2.2f
                for (i in 1..slatCount) {
                    val sx = -hw + frameW + i * step
                    addBox(sx - slatHalfW, sx + slatHalfW, baseH, h - topBarH, -slatD * 0.42f, slatD * 0.42f, shade(base, if (i % 2 == 0) 0.98f else 0.92f), 0.16f)
                }
            }

            FurnitureType.PUFF_STOOL -> {
                val legH = (h * 0.18f).coerceIn(5f, 10f)
                val legT = 4.2f
                val inset = (min(w, d) * 0.14f).coerceIn(4f, 10f)
                val legColor = tintColor?.let { mix(legWood, it, 0.4f) } ?: legWood
                // 4 compact wooden feet
                addBox(-hw + inset, -hw + inset + legT, 0f, legH, -hd + inset, -hd + inset + legT, legColor, 0.12f)
                addBox(hw - inset - legT, hw - inset, 0f, legH, -hd + inset, -hd + inset + legT, legColor, 0.12f)
                addBox(-hw + inset, -hw + inset + legT, 0f, legH, hd - inset - legT, hd - inset, legColor, 0.12f)
                addBox(hw - inset - legT, hw - inset, 0f, legH, hd - inset - legT, hd - inset, legColor, 0.12f)
                // Lower upholstered body
                val midY = legH + (h - legH) * 0.56f
                addBox(-hw, hw, legH, midY, -hd, hd, shade(base, 0.90f), 0.18f)
                // Subtle piping seam band
                addBox(-hw - 0.6f, hw + 0.6f, midY, midY + 2.2f, -hd - 0.6f, hd + 0.6f, shade(base, 0.78f), 0.14f)
                // Plush top cushion pad
                addBox(-hw + 1.5f, hw - 1.5f, midY + 2.2f, h, -hd + 1.5f, hd - 1.5f, shade(base, 1.06f), 0.18f)
                // Subtle central tufted button accent on top
                val btn = (min(w, d) * 0.08f).coerceIn(2.5f, 5f)
                addBox(-btn, btn, h, h + 1.2f, -btn, btn, shade(base, 0.74f), 0.12f)
            }

            FurnitureType.BED -> {
                val frameH = 26f
                val mattH = (h * 0.44f).coerceIn(40f, 52f)
                val headT = 9f
                // Wooden frame
                addBox(-hw, hw, 0f, frameH, -hd, hd, legWood)
                // Tall headboard at back
                addBox(-hw - 1f, hw + 1f, 0f, h, -hd, -hd + headT, shade(legWood, 1.08f))
                // Crisp mattress
                addBox(-hw + 3f, hw - 3f, frameH, mattH, -hd + headT, hd - 3f, pillowLight, 0.14f)
                // Folded blanket across lower 60%
                val blanketZ = -hd + headT + d * 0.34f
                addBox(-hw + 2f, hw - 2f, mattH - 2f, mattH + 5f, blanketZ, hd - 2f, shade(base, 0.98f), 0.18f)
                // 2 pillows (1 if single width <= 115)
                val pCount = if (w <= 115f) 1 else 2
                val pAreaW = w - 20f
                val pw = pAreaW / pCount
                for (i in 0 until pCount) {
                    val px0 = -pAreaW / 2f + i * pw + 4f
                    val px1 = px0 + pw - 8f
                    addBox(px0, px1, mattH, mattH + 11f, -hd + headT + 6f, -hd + headT + 42f, Color(0xFFFFFCF7), 0.16f)
                }
            }

            FurnitureType.WARDROBE -> {
                addBox(-hw, hw, 0f, 8f, -hd + 2f, hd - 2f, darkTrim, 0.12f)
                addBox(-hw, hw, 8f, h, -hd, hd, base)
                // Door seam accent strips
                val doors = if (w >= 140f) 3 else 2
                val dw = (w - 6f) / doors
                for (i in 0 until doors) {
                    val x0 = -hw + 3f + i * dw + 1.5f
                    val x1 = x0 + dw - 3f
                    addBox(x0, x1, 12f, h - 4f, hd - 1f, hd + 1.5f, shade(base, 0.93f), 0.22f)
                }
            }

            FurnitureType.NIGHTSTAND -> {
                addBox(-hw + 4f, -hw + 9f, 0f, 10f, -hd + 4f, -hd + 9f, legWood, 0.1f)
                addBox(hw - 9f, hw - 4f, 0f, 10f, -hd + 4f, -hd + 9f, legWood, 0.1f)
                addBox(-hw + 4f, -hw + 9f, 0f, 10f, hd - 9f, hd - 4f, legWood, 0.1f)
                addBox(hw - 9f, hw - 4f, 0f, 10f, hd - 9f, hd - 4f, legWood, 0.1f)
                addBox(-hw, hw, 10f, h, -hd, hd, base)
                // Drawer fronts
                addBox(-hw + 3f, hw - 3f, h * 0.56f, h - 4f, hd - 1f, hd + 1.5f, shade(base, 0.88f), 0.16f)
                addBox(-hw + 3f, hw - 3f, 14f, h * 0.50f, hd - 1f, hd + 1.5f, shade(base, 0.88f), 0.16f)
            }

            FurnitureType.VANITY_TABLE -> {
                val deskH = (h * 0.54f).coerceIn(70f, 78f)
                val drawerH = 14f
                val legT = 4.2f
                val inset = 5f
                val legColor = tintColor?.let { mix(legWood, it, 0.4f) } ?: legWood
                // 4 slender wooden legs
                addBox(-hw + inset, -hw + inset + legT, 0f, deskH - drawerH, -hd + inset, -hd + inset + legT, legColor, 0.12f)
                addBox(hw - inset - legT, hw - inset, 0f, deskH - drawerH, -hd + inset, -hd + inset + legT, legColor, 0.12f)
                addBox(-hw + inset, -hw + inset + legT, 0f, deskH - drawerH, hd - inset - legT, hd - inset, legColor, 0.12f)
                addBox(hw - inset - legT, hw - inset, 0f, deskH - drawerH, hd - inset - legT, hd - inset, legColor, 0.12f)
                // Tabletop + drawer box
                addBox(-hw, hw, deskH - drawerH, deskH, -hd, hd, shade(base, 1.02f))
                // Two front drawers with subtle recess & knobs
                val halfGap = 2f
                addBox(-hw + 4f, -halfGap, deskH - drawerH + 2.5f, deskH - 2.5f, hd - 0.5f, hd + 1.8f, shade(base, 0.88f), 0.16f)
                addBox(halfGap, hw - 4f, deskH - drawerH + 2.5f, deskH - 2.5f, hd - 0.5f, hd + 1.8f, shade(base, 0.88f), 0.16f)
                addBox(-hw * 0.52f - 2f, -hw * 0.52f + 2f, deskH - drawerH * 0.5f - 1.5f, deskH - drawerH * 0.5f + 1.5f, hd + 1.8f, hd + 3.6f, Color(0xFFCFA25A), 0.1f)
                addBox(hw * 0.52f - 2f, hw * 0.52f + 2f, deskH - drawerH * 0.5f - 1.5f, deskH - drawerH * 0.5f + 1.5f, hd + 1.8f, hd + 3.6f, Color(0xFFCFA25A), 0.1f)
                // Framed upright mirror panel mounted at back edge
                val mirrorW = (w * 0.58f).coerceIn(42f, 76f)
                val mirrorTop = h
                val mirrorFrameC = tintColor?.let { mix(legWood, it, 0.35f) } ?: legWood
                addBox(-mirrorW / 2f - 4f, mirrorW / 2f + 4f, deskH, mirrorTop, -hd + 2f, -hd + 7f, mirrorFrameC, 0.18f)
                // Soft sky-tinted reflective mirror glass
                addBox(-mirrorW / 2f, mirrorW / 2f, deskH + 5f, mirrorTop - 4f, -hd + 7f, -hd + 8.6f, Color(0xFFDCEBF0), 0.14f)
                // Small vanity organizer jar accent on tabletop
                addBox(hw - 18f, hw - 8f, deskH, deskH + 10f, -hd + 10f, -hd + 20f, Color(0xFFB85D3B), 0.12f)
                // Compact cushioned stool tucked under center front
                val stoolW = 28f
                val stoolD = 24f
                val stoolH = 44f
                val stoolZ0 = hd - 16f
                addBox(-stoolW / 2f + 2f, -stoolW / 2f + 5.5f, 0f, stoolH - 7f, stoolZ0, stoolZ0 + 3.5f, legColor, 0.1f)
                addBox(stoolW / 2f - 5.5f, stoolW / 2f - 2f, 0f, stoolH - 7f, stoolZ0, stoolZ0 + 3.5f, legColor, 0.1f)
                addBox(-stoolW / 2f + 2f, -stoolW / 2f + 5.5f, 0f, stoolH - 7f, stoolZ0 + stoolD - 3.5f, stoolZ0 + stoolD, legColor, 0.1f)
                addBox(stoolW / 2f - 5.5f, stoolW / 2f - 2f, 0f, stoolH - 7f, stoolZ0 + stoolD - 3.5f, stoolZ0 + stoolD, legColor, 0.1f)
                addBox(-stoolW / 2f, stoolW / 2f, stoolH - 7f, stoolH, stoolZ0, stoolZ0 + stoolD, pillowLight, 0.16f)
            }

            FurnitureType.DINING_CHAIR -> {
                val seatH = h * 0.54f
                val legT = 3.5f
                addBox(-hw + 2f, -hw + 2f + legT, 0f, seatH, -hd + 2f, -hd + 2f + legT, legWood, 0.1f)
                addBox(hw - 2f - legT, hw - 2f, 0f, seatH, -hd + 2f, -hd + 2f + legT, legWood, 0.1f)
                addBox(-hw + 2f, -hw + 2f + legT, 0f, seatH, hd - 2f - legT, hd - 2f, legWood, 0.1f)
                addBox(hw - 2f - legT, hw - 2f, 0f, seatH, hd - 2f - legT, hd - 2f, legWood, 0.1f)
                addBox(-hw, hw, seatH, seatH + 5f, -hd, hd, shade(base, 1.04f))
                addBox(-hw, hw, seatH + 5f, h, -hd, -hd + 6f, shade(base, 0.94f))
            }

            FurnitureType.BOOKSHELF -> {
                val sideT = 4f
                val backT = 3f
                addBox(-hw, -hw + sideT, 0f, h, -hd, hd, base)
                addBox(hw - sideT, hw, 0f, h, -hd, hd, base)
                addBox(-hw, hw, 0f, h, -hd, -hd + backT, shade(base, 0.82f))
                val shelves = 4
                val stepY = (h - 6f) / shelves
                for (i in 0..shelves) {
                    val sy = i * stepY
                    addBox(-hw, hw, sy, sy + 3.5f, -hd, hd, shade(base, 1.03f), 0.18f)
                    if (i in 0 until shelves) {
                        val bookC = when (i % 3) {
                            0 -> bookAccentA
                            1 -> bookAccentB
                            else -> bookAccentC
                        }
                        addBox(-hw + sideT + 4f, -hw + sideT + (w * 0.42f), sy + 3.5f, sy + stepY * 0.72f, -hd + 6f, hd - 6f, bookC, 0.12f)
                    }
                }
            }

            FurnitureType.RUG -> {
                out.add(
                    Face3D(
                        corners = listOf(
                            toWorld(-hw, 1.6f, -hd),
                            toWorld(hw, 1.6f, -hd),
                            toWorld(hw, 1.6f, hd),
                            toWorld(-hw, 1.6f, hd)
                        ),
                        normal = Vec3(0f, 1f, 0f),
                        baseColor = shade(base, 1.02f),
                        itemId = item.id,
                        isFloorOrShadow = true,
                        strokeColor = shade(base, 0.72f),
                        strokeAlpha = 0.45f,
                        sortBias = -500f
                    )
                )
            }

            FurnitureType.PLANT -> {
                val potH = h * 0.34f
                val potR = hw * 0.62f
                val potColor = tintColor?.let { mix(terracottaPot, it, 0.5f) } ?: terracottaPot
                addBox(-potR, potR, 0f, potH, -potR, potR, potColor, 0.15f)
                // Trunk
                addBox(-3f, 3f, potH, h * 0.60f, -3f, 3f, legWood, 0.08f)
                // Layered stylized botanical foliage clusters
                val leafC1 = tintColor?.let { mix(foliageDark, it, 0.45f) } ?: foliageDark
                val leafC2 = tintColor?.let { mix(foliageMid, it, 0.45f) } ?: foliageMid
                val leafC3 = tintColor?.let { mix(foliageLight, it, 0.45f) } ?: foliageLight
                addBox(-hw * 0.85f, hw * 0.25f, h * 0.45f, h * 0.78f, -hd * 0.75f, hd * 0.45f, leafC1, 0.10f)
                addBox(-hw * 0.25f, hw * 0.85f, h * 0.52f, h * 0.86f, -hd * 0.45f, hd * 0.80f, leafC2, 0.10f)
                addBox(-hw * 0.52f, hw * 0.52f, h * 0.70f, h, -hd * 0.52f, hd * 0.52f, leafC3, 0.10f)
            }

            FurnitureType.CUSTOM_BOX -> {
                addBox(-hw, hw, 0f, h, -hd, hd, base)
            }
        }

        return out
    }

    // Minimalist 170cm human figure for spatial scale intuition
    fun buildHumanScaleFaces(xCm: Float, zCm: Float, roomHalfW: Float, roomHalfD: Float): List<Face3D> {
        val out = mutableListOf<Face3D>()
        val cx = xCm - roomHalfW
        val cz = zCm - roomHalfD
        val bodyC = Color(0xFF3E5E5C)
        val headC = Color(0xFFD9C6B4)
        val pantC = Color(0xFF42403E)

        fun addBox(x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float, c: Color) {
            val p000 = Vec3(cx + x0, y0, cz + z0)
            val p100 = Vec3(cx + x1, y0, cz + z0)
            val p110 = Vec3(cx + x1, y1, cz + z0)
            val p010 = Vec3(cx + x0, y1, cz + z0)
            val p001 = Vec3(cx + x0, y0, cz + z1)
            val p101 = Vec3(cx + x1, y0, cz + z1)
            val p111 = Vec3(cx + x1, y1, cz + z1)
            val p011 = Vec3(cx + x0, y1, cz + z1)
            out.add(Face3D(listOf(p010, p110, p111, p011), Vec3(0f, 1f, 0f), c, null, strokeAlpha = 0.1f))
            out.add(Face3D(listOf(p001, p101, p111, p011), Vec3(0f, 0f, 1f), c, null, strokeAlpha = 0.1f))
            out.add(Face3D(listOf(p100, p000, p010, p110), Vec3(0f, 0f, -1f), c, null, strokeAlpha = 0.1f))
            out.add(Face3D(listOf(p101, p100, p110, p111), Vec3(1f, 0f, 0f), c, null, strokeAlpha = 0.1f))
            out.add(Face3D(listOf(p000, p001, p011, p010), Vec3(-1f, 0f, 0f), c, null, strokeAlpha = 0.1f))
        }

        // Shadow disk
        out.add(
            Face3D(
                listOf(
                    Vec3(cx - 16f, 0.5f, cz - 14f),
                    Vec3(cx + 16f, 0.5f, cz - 14f),
                    Vec3(cx + 16f, 0.5f, cz + 14f),
                    Vec3(cx - 16f, 0.5f, cz + 14f)
                ),
                Vec3(0f, 1f, 0f),
                Color(0x2F1F1812),
                null,
                isFloorOrShadow = true,
                strokeAlpha = 0f,
                sortBias = -999f
            )
        )
        // Legs (0..84 cm)
        addBox(-11f, -2f, 0f, 84f, -7f, 7f, pantC)
        addBox(2f, 11f, 0f, 84f, -7f, 7f, pantC)
        // Torso (84..144 cm)
        addBox(-15f, 15f, 84f, 144f, -9f, 9f, bodyC)
        // Head (146..170 cm)
        addBox(-9f, 9f, 146f, 170f, -9f, 9f, headC)
        return out
    }
}
