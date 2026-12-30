package com.example.model

import androidx.compose.ui.graphics.Color

enum class FurnitureCategory(val label: String) {
    ALL("Semua"),
    LIVING("Ruang Tamu"),
    BEDROOM("Kamar Tidur"),
    DINING("Ruang Makan"),
    WORK("Kerja & Rak"),
    DECOR("Dekorasi")
}

enum class FurnitureType(val label: String, val defaultCategory: FurnitureCategory) {
    SOFA_1("Sofa 1-Dudukan", FurnitureCategory.LIVING),
    SOFA_2("Sofa 2-Dudukan", FurnitureCategory.LIVING),
    SOFA("Sofa 3-Dudukan", FurnitureCategory.LIVING),
    SOFA_L("Sofa L-Shape", FurnitureCategory.LIVING),
    ARMCHAIR("Kursi Santai", FurnitureCategory.LIVING),
    COFFEE_TABLE("Meja Kopi", FurnitureCategory.LIVING),
    TV_STAND("Rak TV", FurnitureCategory.LIVING),
    PARTITION("Partisi Ruangan", FurnitureCategory.LIVING),
    PUFF_STOOL("Puff / Stool Sofa", FurnitureCategory.LIVING),
    BED("Tempat Tidur", FurnitureCategory.BEDROOM),
    WARDROBE("Lemari Pakaian", FurnitureCategory.BEDROOM),
    NIGHTSTAND("Nakas", FurnitureCategory.BEDROOM),
    VANITY_TABLE("Meja Rias", FurnitureCategory.BEDROOM),
    DINING_TABLE("Meja Makan", FurnitureCategory.DINING),
    DINING_CHAIR("Kursi Makan", FurnitureCategory.DINING),
    DESK("Meja Kerja", FurnitureCategory.WORK),
    BOOKSHELF("Rak Buku", FurnitureCategory.WORK),
    RUG("Karpet", FurnitureCategory.DECOR),
    PLANT("Tanaman Sudut", FurnitureCategory.DECOR),
    CUSTOM_BOX("Furniture Custom", FurnitureCategory.LIVING)
}

enum class FurnitureSwatch(val label: String, val colorLong: Long, val isWood: Boolean = false) {
    NATURAL_OAK("Kayu Oak", 0xFFCBA072, true),
    WALNUT("Walnut", 0xFF6B4C3B, true),
    LINEN_CREAM("Linen Krem", 0xFFE5DAC8, false),
    TERRACOTTA("Terakota", 0xFFB85D3B, false),
    SAGE("Hijau Sage", 0xFF6F8F77, false),
    SLATE_TEAL("Teal Tua", 0xFF3E6A68, false),
    CHARCOAL("Arang", 0xFF42403E, false),
    DUSTY_ROSE("Rose Lembut", 0xFFC88B85, false);

    val color: Color get() = Color(colorLong)
}

data class PlacedFurniture(
    val id: String,
    val name: String,
    val type: FurnitureType,
    val xCm: Float,        // Center X in room coordinates (0..roomWidthCm)
    val zCm: Float,        // Center Z in room coordinates (0..roomDepthCm)
    val widthCm: Float,    // Local X dimension (Panjang)
    val depthCm: Float,    // Local Z dimension (Lebar/Dalam)
    val heightCm: Float,   // Vertical Y dimension (Tinggi)
    val rotationDeg: Float = 0f, // Y-axis rotation in degrees
    val colorLong: Long = FurnitureSwatch.LINEN_CREAM.colorLong
) {
    val color: Color get() = Color(colorLong)
    val footprintM2: Float get() = (widthCm * depthCm) / 10_000f
    val isRug: Boolean get() = type == FurnitureType.RUG
}

data class SizeOption(
    val label: String,
    val widthCm: Float,
    val depthCm: Float,
    val heightCm: Float
)

data class FurniturePreset(
    val id: String,
    val name: String,
    val type: FurnitureType,
    val category: FurnitureCategory,
    val defaultWidthCm: Float,
    val defaultDepthCm: Float,
    val defaultHeightCm: Float,
    val defaultColorLong: Long,
    val description: String,
    val quickSizes: List<SizeOption> = emptyList()
)

enum class WallSide(val label: String) {
    BACK("Belakang"),
    FRONT("Depan"),
    LEFT("Kiri"),
    RIGHT("Kanan")
}

enum class FixtureType(val label: String) {
    DOOR("Pintu"),
    WINDOW("Jendela")
}

data class RoomFixture(
    val id: String,
    val type: FixtureType,
    val wall: WallSide,
    val offsetRatio: Float, // clamped position along wall (0..1)
    val widthCm: Float,
    val heightCm: Float,
    val sillHeightCm: Float = if (type == FixtureType.WINDOW) 85f else 0f
) {
    fun clampedOffsetRatio(wallLengthCm: Float): Float {
        val margin = ((widthCm / 2f) + 6f) / wallLengthCm.coerceAtLeast(100f)
        return if (margin >= 0.5f) 0.5f else offsetRatio.coerceIn(margin, 1f - margin)
    }

    fun centerCm(wallLengthCm: Float): Float = clampedOffsetRatio(wallLengthCm) * wallLengthCm
    fun startGapCm(wallLengthCm: Float): Float = (centerCm(wallLengthCm) - widthCm / 2f).coerceAtLeast(0f)
    fun endGapCm(wallLengthCm: Float): Float = (wallLengthCm - (centerCm(wallLengthCm) + widthCm / 2f)).coerceAtLeast(0f)
}
