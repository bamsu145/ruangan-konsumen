package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RoomRepository
import com.example.data.RuangPasDatabase
import com.example.model.AppTab
import com.example.model.CatalogData
import com.example.model.FixtureType
import com.example.model.FurniturePreset
import com.example.model.FurnitureSwatch
import com.example.model.FurnitureType
import com.example.model.PlacedFurniture
import com.example.model.RoomConfig
import com.example.model.RoomFixture
import com.example.model.RoomStats
import com.example.model.ViewMode
import com.example.model.WallSide
import com.example.ui.canvas.GeometryMath
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.round

data class RuangPasUiState(
    val activeTab: AppTab = AppTab.STUDIO,
    val viewMode: ViewMode = ViewMode.VIEW_3D,
    val activeRoom: RoomConfig = CatalogData.starterRooms.first().copy(
        id = "room_default_living",
        isTemplate = false
    ),
    val savedRooms: List<RoomConfig> = emptyList(),
    val selectedItemId: String? = null,
    val selectedFixtureId: String? = null,
    val showGrid: Boolean = true,
    val showDimensions: Boolean = true,
    val showHumanScale: Boolean = true,
    val snapToGrid: Boolean = true,
    val canUndo: Boolean = false,
    val statusMessage: String? = null,
    val showRoomEditor: Boolean = false,
    val isCreatingNewRoom: Boolean = false,
    val showCustomFurnitureDialog: Boolean = false
) {
    val selectedItem: PlacedFurniture?
        get() = activeRoom.items.find { it.id == selectedItemId }

    val selectedFixture: RoomFixture?
        get() = activeRoom.fixtures.find { it.id == selectedFixtureId }

    val stats: RoomStats
        get() = GeometryMath.computeRoomStats(activeRoom)
}

class RuangPasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RoomRepository(RuangPasDatabase.getInstance(application).roomDao())

    private val _uiState = MutableStateFlow(RuangPasUiState())
    val uiState: StateFlow<RuangPasUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<RoomConfig>()
    private var persistJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.savedRooms.collect { rooms ->
                _uiState.update { state ->
                    val shouldLoadFirst = state.savedRooms.isEmpty() && rooms.isNotEmpty()
                    val matched = if (shouldLoadFirst) {
                        rooms.first()
                    } else {
                        state.activeRoom
                    }
                    state.copy(
                        savedRooms = rooms,
                        activeRoom = matched
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setViewMode(mode: ViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun selectItem(id: String?) {
        _uiState.update {
            it.copy(
                selectedItemId = id,
                selectedFixtureId = if (id != null) null else it.selectedFixtureId
            )
        }
    }

    fun selectFixture(id: String?) {
        _uiState.update {
            it.copy(
                selectedFixtureId = id,
                selectedItemId = if (id != null) null else it.selectedItemId
            )
        }
    }

    fun toggleGrid() = _uiState.update { it.copy(showGrid = !it.showGrid) }
    fun toggleDimensions() = _uiState.update { it.copy(showDimensions = !it.showDimensions) }
    fun toggleHumanScale() = _uiState.update { it.copy(showHumanScale = !it.showHumanScale) }
    fun toggleSnap() = _uiState.update { it.copy(snapToGrid = !it.snapToGrid) }

    fun clearMessage() = _uiState.update { it.copy(statusMessage = null) }

    fun openEditCurrentRoom() = _uiState.update {
        it.copy(showRoomEditor = true, isCreatingNewRoom = false)
    }

    fun openNewRoomDialog() = _uiState.update {
        it.copy(showRoomEditor = true, isCreatingNewRoom = true)
    }

    fun dismissRoomEditor() = _uiState.update {
        it.copy(showRoomEditor = false)
    }

    fun openCustomFurnitureDialog() = _uiState.update {
        it.copy(showCustomFurnitureDialog = true)
    }

    fun dismissCustomFurnitureDialog() = _uiState.update {
        it.copy(showCustomFurnitureDialog = false)
    }

    private fun pushUndo(room: RoomConfig) {
        if (undoStack.size >= 20) undoStack.removeFirst()
        undoStack.addLast(room)
    }

    private fun commitRoom(
        updated: RoomConfig,
        recordUndo: Boolean = true,
        selectedId: String? = _uiState.value.selectedItemId,
        selectedFixtureId: String? = _uiState.value.selectedFixtureId,
        message: String? = null
    ) {
        if (recordUndo) {
            pushUndo(_uiState.value.activeRoom)
        }
        val stamped = updated.copy(updatedAt = System.currentTimeMillis())
        _uiState.update {
            it.copy(
                activeRoom = stamped,
                selectedItemId = selectedId,
                selectedFixtureId = selectedFixtureId,
                canUndo = undoStack.isNotEmpty(),
                statusMessage = message ?: it.statusMessage
            )
        }
        schedulePersist(stamped)
    }

    private fun schedulePersist(room: RoomConfig) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(250)
            repository.saveRoom(room)
        }
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        val restoredId = _uiState.value.selectedItemId?.takeIf { id ->
            previous.items.any { it.id == id }
        }
        val restoredFixtureId = _uiState.value.selectedFixtureId?.takeIf { id ->
            previous.fixtures.any { it.id == id }
        }
        _uiState.update {
            it.copy(
                activeRoom = previous,
                selectedItemId = restoredId,
                selectedFixtureId = restoredFixtureId,
                canUndo = undoStack.isNotEmpty(),
                statusMessage = "Perubahan dibatalkan"
            )
        }
        schedulePersist(previous)
    }

    fun addFurnitureFromPreset(preset: FurniturePreset) {
        val room = _uiState.value.activeRoom
        val id = "item_${UUID.randomUUID().toString().take(8)}"
        val offsetIndex = (room.items.size % 5) - 2
        val raw = PlacedFurniture(
            id = id,
            name = preset.name,
            type = preset.type,
            xCm = (room.widthCm / 2f + offsetIndex * 18f).coerceIn(30f, room.widthCm - 30f),
            zCm = (room.depthCm / 2f + offsetIndex * 14f).coerceIn(30f, room.depthCm - 30f),
            widthCm = preset.defaultWidthCm,
            depthCm = preset.defaultDepthCm,
            heightCm = preset.defaultHeightCm,
            rotationDeg = 0f,
            colorLong = preset.defaultColorLong
        )
        val clamped = GeometryMath.clampToRoom(raw, room.widthCm, room.depthCm)
        commitRoom(
            updated = room.copy(items = room.items + clamped),
            selectedId = clamped.id,
            message = "${preset.name} ditambahkan"
        )
        _uiState.update { it.copy(activeTab = AppTab.STUDIO) }
    }

    fun addCustomFurniture(
        name: String,
        type: FurnitureType,
        widthCm: Float,
        depthCm: Float,
        heightCm: Float,
        colorLong: Long
    ) {
        val room = _uiState.value.activeRoom
        val id = "cust_${UUID.randomUUID().toString().take(8)}"
        val cleanName = name.trim().ifBlank { type.label }
        val raw = PlacedFurniture(
            id = id,
            name = cleanName,
            type = type,
            xCm = room.widthCm / 2f,
            zCm = room.depthCm / 2f,
            widthCm = widthCm.coerceIn(20f, 450f),
            depthCm = depthCm.coerceIn(10f, 350f),
            heightCm = heightCm.coerceIn(2f, 260f),
            rotationDeg = 0f,
            colorLong = colorLong
        )
        val clamped = GeometryMath.clampToRoom(raw, room.widthCm, room.depthCm)
        _uiState.update { it.copy(showCustomFurnitureDialog = false, activeTab = AppTab.STUDIO) }
        commitRoom(
            updated = room.copy(items = room.items + clamped),
            selectedId = clamped.id,
            message = "$cleanName (${widthCm.toInt()}×${depthCm.toInt()} cm) ditambahkan"
        )
    }

    fun updateItemPosition(id: String, newXCm: Float, newZCm: Float, recordUndo: Boolean = false) {
        val room = _uiState.value.activeRoom
        val snap = _uiState.value.snapToGrid
        val target = room.items.find { it.id == id } ?: return
        val sx = if (snap) round(newXCm / 5f) * 5f else newXCm
        val sz = if (snap) round(newZCm / 5f) * 5f else newZCm
        // Allow gentle movement with margin so users can test out-of-bounds warning too
        val boundedX = sx.coerceIn(-40f, room.widthCm + 40f)
        val boundedZ = sz.coerceIn(-40f, room.depthCm + 40f)
        val updatedItem = target.copy(xCm = boundedX, zCm = boundedZ)
        commitRoom(
            updated = room.copy(items = room.items.map { if (it.id == id) updatedItem else it }),
            recordUndo = recordUndo,
            selectedId = id
        )
    }

    fun nudgeSelectedItem(dxCm: Float, dzCm: Float) {
        val item = _uiState.value.selectedItem ?: return
        updateItemPosition(item.id, item.xCm + dxCm, item.zCm + dzCm, recordUndo = true)
    }

    fun updateItemSize(id: String, widthCm: Float, depthCm: Float, heightCm: Float) {
        val room = _uiState.value.activeRoom
        val target = room.items.find { it.id == id } ?: return
        val maxH = (room.heightCm - 5f).coerceAtLeast(100f)
        val updatedItem = target.copy(
            widthCm = widthCm.coerceIn(20f, 450f),
            depthCm = depthCm.coerceIn(10f, 350f),
            heightCm = heightCm.coerceIn(2f, maxH)
        )
        commitRoom(
            updated = room.copy(items = room.items.map { if (it.id == id) updatedItem else it }),
            recordUndo = false,
            selectedId = id
        )
    }

    fun updateItemRotation(id: String, rotationDeg: Float, recordUndo: Boolean = true) {
        val room = _uiState.value.activeRoom
        val target = room.items.find { it.id == id } ?: return
        val normalized = ((rotationDeg % 360f) + 360f) % 360f
        val updatedItem = target.copy(rotationDeg = normalized)
        commitRoom(
            updated = room.copy(items = room.items.map { if (it.id == id) updatedItem else it }),
            recordUndo = recordUndo,
            selectedId = id
        )
    }

    fun rotateSelected90() {
        val item = _uiState.value.selectedItem ?: return
        updateItemRotation(item.id, item.rotationDeg + 90f, recordUndo = true)
    }

    fun updateItemColor(id: String, swatch: FurnitureSwatch) {
        val room = _uiState.value.activeRoom
        commitRoom(
            updated = room.copy(items = room.items.map {
                if (it.id == id) it.copy(colorLong = swatch.colorLong) else it
            }),
            selectedId = id
        )
    }

    fun duplicateSelected() {
        val room = _uiState.value.activeRoom
        val item = _uiState.value.selectedItem ?: return
        val copyId = "item_${UUID.randomUUID().toString().take(8)}"
        val copy = GeometryMath.clampToRoom(
            item.copy(id = copyId, xCm = item.xCm + 30f, zCm = item.zCm + 30f),
            room.widthCm,
            room.depthCm
        )
        commitRoom(
            updated = room.copy(items = room.items + copy),
            selectedId = copyId,
            message = "${item.name} diduplikat"
        )
    }

    fun deleteSelected() {
        val room = _uiState.value.activeRoom
        val item = _uiState.value.selectedItem ?: return
        commitRoom(
            updated = room.copy(items = room.items.filterNot { it.id == item.id }),
            selectedId = null,
            message = "${item.name} dihapus"
        )
    }

    fun updateFixture(
        id: String,
        wall: WallSide? = null,
        offsetRatio: Float? = null,
        widthCm: Float? = null,
        heightCm: Float? = null,
        sillHeightCm: Float? = null,
        recordUndo: Boolean = false
    ) {
        val room = _uiState.value.activeRoom
        val target = room.fixtures.find { it.id == id } ?: return
        val newWall = wall ?: target.wall
        val wallLen = if (newWall == WallSide.BACK || newWall == WallSide.FRONT) room.widthCm else room.depthCm
        val maxW = (wallLen - 16f).coerceAtLeast(60f)
        val newWidth = (widthCm ?: target.widthCm).coerceIn(55f, maxW)
        val newSill = if (target.type == FixtureType.DOOR) {
            0f
        } else {
            (sillHeightCm ?: target.sillHeightCm).coerceIn(20f, (room.heightCm - 70f).coerceAtLeast(40f))
        }
        val maxH = (room.heightCm - newSill - 10f).coerceAtLeast(60f)
        val minH = if (target.type == FixtureType.DOOR) 160f.coerceAtMost(maxH) else 50f
        val newHeight = (heightCm ?: target.heightCm).coerceIn(minH, maxH)
        val candidate = target.copy(
            wall = newWall,
            widthCm = newWidth,
            heightCm = newHeight,
            sillHeightCm = newSill,
            offsetRatio = offsetRatio ?: target.offsetRatio
        )
        val clamped = candidate.copy(offsetRatio = candidate.clampedOffsetRatio(wallLen))
        commitRoom(
            updated = room.copy(fixtures = room.fixtures.map { if (it.id == id) clamped else it }),
            recordUndo = recordUndo,
            selectedId = null,
            selectedFixtureId = id
        )
    }

    fun addFixture(type: FixtureType, wall: WallSide = WallSide.BACK) {
        val room = _uiState.value.activeRoom
        val wallLen = if (wall == WallSide.BACK || wall == WallSide.FRONT) room.widthCm else room.depthCm
        val id = "${type.name.lowercase()}_${UUID.randomUUID().toString().take(6)}"
        val countOnWall = room.fixtures.count { it.wall == wall }
        val offset = when (countOnWall % 3) {
            0 -> 0.50f
            1 -> 0.28f
            else -> 0.72f
        }
        val baseWidth = if (type == FixtureType.DOOR) 90f else 140f
        val baseHeight = if (type == FixtureType.DOOR) 210f else 120f
        val baseSill = if (type == FixtureType.DOOR) 0f else 85f
        val raw = RoomFixture(
            id = id,
            type = type,
            wall = wall,
            offsetRatio = offset,
            widthCm = baseWidth.coerceAtMost((wallLen - 20f).coerceAtLeast(60f)),
            heightCm = baseHeight.coerceAtMost((room.heightCm - baseSill - 10f).coerceAtLeast(60f)),
            sillHeightCm = baseSill
        )
        val clamped = raw.copy(offsetRatio = raw.clampedOffsetRatio(wallLen))
        commitRoom(
            updated = room.copy(fixtures = room.fixtures + clamped),
            recordUndo = true,
            selectedId = null,
            selectedFixtureId = clamped.id,
            message = "${type.label} ditambahkan"
        )
    }

    fun deleteFixture(id: String) {
        val room = _uiState.value.activeRoom
        val target = room.fixtures.find { it.id == id } ?: return
        commitRoom(
            updated = room.copy(fixtures = room.fixtures.filterNot { it.id == id }),
            recordUndo = true,
            selectedId = null,
            selectedFixtureId = null,
            message = "${target.type.label} dihapus"
        )
    }

    fun saveRoomConfig(
        name: String,
        widthCm: Float,
        depthCm: Float,
        heightCm: Float,
        fixtures: List<RoomFixture>,
        isNew: Boolean
    ) {
        val cleanName = name.trim().ifBlank { "Ruangan Pembeli" }
        val safeW = widthCm.coerceIn(180f, 1000f)
        val safeD = depthCm.coerceIn(180f, 1000f)
        val safeH = heightCm.coerceIn(220f, 450f)
        val clampedFixtures = fixtures.map { f ->
            val wallLen = if (f.wall == WallSide.BACK || f.wall == WallSide.FRONT) safeW else safeD
            val w = f.widthCm.coerceIn(55f, (wallLen - 16f).coerceAtLeast(60f))
            val sill = if (f.type == FixtureType.DOOR) 0f else f.sillHeightCm.coerceIn(20f, (safeH - 70f).coerceAtLeast(40f))
            val h = f.heightCm.coerceIn(if (f.type == FixtureType.DOOR) 160f else 50f, (safeH - sill - 10f).coerceAtLeast(60f))
            val c = f.copy(widthCm = w, heightCm = h, sillHeightCm = sill)
            c.copy(offsetRatio = c.clampedOffsetRatio(wallLen))
        }
        val room = if (isNew) {
            RoomConfig(
                id = "room_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                widthCm = safeW,
                depthCm = safeD,
                heightCm = safeH,
                items = emptyList(),
                fixtures = clampedFixtures,
                isTemplate = false
            )
        } else {
            val current = _uiState.value.activeRoom
            current.copy(
                name = cleanName,
                widthCm = safeW,
                depthCm = safeD,
                heightCm = safeH,
                fixtures = clampedFixtures
            )
        }
        _uiState.update { it.copy(showRoomEditor = false, activeTab = AppTab.STUDIO) }
        commitRoom(
            updated = room,
            selectedId = null,
            selectedFixtureId = null,
            message = if (isNew) "Ruangan \"$cleanName\" dibuat" else "Ukuran ruangan & pintu/jendela diperbarui"
        )
    }

    fun openSavedRoom(room: RoomConfig) {
        undoStack.clear()
        _uiState.update {
            it.copy(
                activeRoom = room,
                selectedItemId = null,
                selectedFixtureId = null,
                canUndo = false,
                activeTab = AppTab.STUDIO,
                statusMessage = "Membuka ${room.name}"
            )
        }
    }

    fun applyTemplate(template: RoomConfig) {
        val newRoom = template.copy(
            id = "room_${UUID.randomUUID().toString().take(8)}",
            isTemplate = false,
            updatedAt = System.currentTimeMillis()
        )
        undoStack.clear()
        _uiState.update {
            it.copy(
                activeRoom = newRoom,
                selectedItemId = null,
                selectedFixtureId = null,
                canUndo = false,
                activeTab = AppTab.STUDIO,
                statusMessage = "Template \"${template.name}\" diterapkan"
            )
        }
        schedulePersist(newRoom)
    }

    fun deleteSavedRoom(room: RoomConfig) {
        viewModelScope.launch {
            repository.deleteRoom(room.id)
            _uiState.update { state ->
                val msg = "Ruangan \"${room.name}\" dihapus"
                if (state.activeRoom.id == room.id) {
                    val fallback = state.savedRooms.firstOrNull { it.id != room.id }
                        ?: CatalogData.starterRooms.first().copy(id = "room_${UUID.randomUUID().toString().take(8)}")
                    state.copy(activeRoom = fallback, selectedItemId = null, statusMessage = msg)
                } else {
                    state.copy(statusMessage = msg)
                }
            }
        }
    }

    fun buildShareSummaryText(): String {
        val room = _uiState.value.activeRoom
        val stats = _uiState.value.stats
        val sb = StringBuilder()
        sb.appendLine("📐 Ringkasan Tata Letak — RuangPas")
        sb.appendLine("Ruangan: ${room.name}")
        sb.appendLine("Ukuran Ruangan: ${GeometryMath.formatCm(room.widthCm)} × ${GeometryMath.formatCm(room.depthCm)} × Tinggi ${GeometryMath.formatCm(room.heightCm)}")
        sb.appendLine("Luas Total: ${GeometryMath.formatM2(stats.roomAreaM2)}")
        sb.appendLine("Terpakai Furniture: ${GeometryMath.formatM2(stats.usedAreaM2)} (${(stats.usedRatio * 100).toInt()}%)")
        sb.appendLine("Sisa Ruang Kosong: ${GeometryMath.formatM2(stats.freeAreaM2)} (${(stats.freeRatio * 100).toInt()}%)")
        sb.appendLine("Status Ruang: ${stats.fitStatus.label} — ${stats.fitStatus.advice}")
        sb.appendLine()
        sb.appendLine("Daftar Furniture (${room.items.size} item):")
        if (room.items.isEmpty()) {
            sb.appendLine("- Belum ada furniture diletakkan")
        } else {
            room.items.forEachIndexed { idx, item ->
                val flag = when {
                    stats.outOfBoundsIds.contains(item.id) -> " [Melebihi Dinding]"
                    stats.collidingIds.contains(item.id) -> " [Tabrakan]"
                    else -> " [Pas]"
                }
                sb.appendLine("${idx + 1}. ${item.name} — ${item.widthCm.toInt()}×${item.depthCm.toInt()}×${item.heightCm.toInt()} cm (${GeometryMath.formatM2(item.footprintM2)})$flag")
            }
        }
        return sb.toString().trim()
    }
}
