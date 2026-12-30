package com.example.model

enum class ViewMode {
    PLAN_2D,
    VIEW_3D
}

enum class FitStatus(val label: String, val advice: String) {
    SPACIOUS("Lega", "Sisa ruang sangat luas untuk jalur jalan & aktivitas."),
    COMFORTABLE("Pas & Nyaman", "Proporsi ideal, jalur gerak terasa lapang."),
    TIGHT("Cukup Sempit", "Pertimbangkan ukuran furniture yang sedikit lebih ringkas."),
    COLLISION("Ada Tabrakan", "Terdapat furniture yang saling bertumpuk."),
    OUT_OF_BOUNDS("Melebihi Dinding", "Ada furniture yang keluar dari batas ruangan.")
}

data class RoomConfig(
    val id: String,
    val name: String,
    val widthCm: Float,   // Left-Right (X)
    val depthCm: Float,   // Back-Front (Z)
    val heightCm: Float = 280f, // Floor-Ceiling (Y)
    val items: List<PlacedFurniture> = emptyList(),
    val fixtures: List<RoomFixture> = emptyList(),
    val isTemplate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val areaM2: Float get() = (widthCm * depthCm) / 10_000f
}

data class ClearanceInfo(
    val leftCm: Float,
    val rightCm: Float,
    val backCm: Float,
    val frontCm: Float
)

data class RoomStats(
    val roomAreaM2: Float,
    val usedAreaM2: Float,
    val freeAreaM2: Float,
    val usedRatio: Float,
    val freeRatio: Float,
    val collidingIds: Set<String>,
    val outOfBoundsIds: Set<String>,
    val fitStatus: FitStatus
) {
    val hasIssues: Boolean get() = collidingIds.isNotEmpty() || outOfBoundsIds.isNotEmpty()
}

enum class AppTab(val route: String) {
    STUDIO("studio"),
    CATALOG("catalog"),
    ROOMS("rooms")
}
