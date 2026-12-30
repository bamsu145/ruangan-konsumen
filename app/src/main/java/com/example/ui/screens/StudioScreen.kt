package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Grid4x4
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FixtureType
import com.example.model.FurnitureSwatch
import com.example.model.ViewMode
import com.example.model.WallSide
import com.example.ui.canvas.RoomCanvas2D
import com.example.ui.canvas.RoomCanvas3D
import com.example.ui.components.FixtureInspectorSheet
import com.example.ui.components.FurnitureInspectorSheet
import com.example.ui.components.SpaceMetricsCard
import com.example.ui.theme.MeasurementTextStyle
import com.example.viewmodel.RuangPasUiState

@Composable
fun StudioScreen(
    state: RuangPasUiState,
    onViewModeChange: (ViewMode) -> Unit,
    onSelectItem: (String?) -> Unit,
    onSelectFixture: (String?) -> Unit,
    onMoveItem: (String, Float, Float, Boolean) -> Unit,
    onMoveFixture: (String, WallSide, Float, Boolean) -> Unit,
    onSizeChange: (String, Float, Float, Float) -> Unit,
    onUpdateFixture: (String, WallSide?, Float?, Float?, Float?, Float?) -> Unit,
    onAddFixture: (FixtureType) -> Unit,
    onDeleteFixture: (String) -> Unit,
    onRotateSelected90: () -> Unit,
    onNudgeSelected: (Float, Float) -> Unit,
    onColorSelect: (String, FurnitureSwatch) -> Unit,
    onDuplicateSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onUndo: () -> Unit,
    onToggleGrid: () -> Unit,
    onToggleDimensions: () -> Unit,
    onToggleHumanScale: () -> Unit,
    onEditRoom: () -> Unit,
    onOpenCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cameraResetToken by remember { mutableIntStateOf(0) }
    val stats = state.stats
    val selected = state.selectedItem
    val selectedFixture = state.selectedFixture
    val hasSelection = selected != null || selectedFixture != null

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    StudioHeader(
                        state = state,
                        onEditRoom = onEditRoom,
                        onUndo = onUndo,
                        onResetCamera = { cameraResetToken++ }
                    )
                    StudioToolbar(
                        state = state,
                        onViewModeChange = onViewModeChange,
                        onToggleGrid = onToggleGrid,
                        onToggleDimensions = onToggleDimensions,
                        onToggleHumanScale = onToggleHumanScale,
                        onAddFixture = onAddFixture
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ViewportContent(
                            state = state,
                            cameraResetToken = cameraResetToken,
                            onSelectItem = onSelectItem,
                            onSelectFixture = onSelectFixture,
                            onMoveItem = onMoveItem,
                            onMoveFixture = onMoveFixture
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SpaceMetricsCard(stats = stats, itemCount = state.activeRoom.items.size)
                        when {
                            selected != null -> FurnitureInspectorSheet(
                                item = selected,
                                room = state.activeRoom,
                                stats = stats,
                                onSizeChange = { w, d, h -> onSizeChange(selected.id, w, d, h) },
                                onRotate90 = onRotateSelected90,
                                onNudge = onNudgeSelected,
                                onColorSelect = { sw -> onColorSelect(selected.id, sw) },
                                onDuplicate = onDuplicateSelected,
                                onDelete = onDeleteSelected,
                                onClose = { onSelectItem(null) },
                                modifier = Modifier.weight(1f)
                            )
                            selectedFixture != null -> FixtureInspectorSheet(
                                fixture = selectedFixture,
                                room = state.activeRoom,
                                onWallChange = { w -> onUpdateFixture(selectedFixture.id, w, null, null, null, null) },
                                onPositionChange = { r -> onUpdateFixture(selectedFixture.id, null, r, null, null, null) },
                                onSizeChange = { w, h, sill -> onUpdateFixture(selectedFixture.id, null, null, w, h, sill) },
                                onDelete = { onDeleteFixture(selectedFixture.id) },
                                onClose = { onSelectFixture(null) },
                                modifier = Modifier.weight(1f)
                            )
                            else -> {
                                Spacer(modifier = Modifier.weight(1f))
                                ExtendedFloatingActionButton(
                                    onClick = onOpenCatalog,
                                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                    text = { Text("Tambah Furniture") },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("studio_add_fab")
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                StudioHeader(
                    state = state,
                    onEditRoom = onEditRoom,
                    onUndo = onUndo,
                    onResetCamera = { cameraResetToken++ }
                )
                StudioToolbar(
                    state = state,
                    onViewModeChange = onViewModeChange,
                    onToggleGrid = onToggleGrid,
                    onToggleDimensions = onToggleDimensions,
                    onToggleHumanScale = onToggleHumanScale,
                    onAddFixture = onAddFixture
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    ViewportContent(
                        state = state,
                        cameraResetToken = cameraResetToken,
                        onSelectItem = onSelectItem,
                        onSelectFixture = onSelectFixture,
                        onMoveItem = onMoveItem,
                        onMoveFixture = onMoveFixture
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                    ) {
                        Text(
                            text = if (state.viewMode == ViewMode.VIEW_3D) {
                                "Geser putar 3D · Ketuk item, pintu, atau jendela"
                            } else {
                                "Seret furniture, pintu & jendela · Ketuk atur cm"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = !hasSelection,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                ExtendedFloatingActionButton(
                                    onClick = onOpenCatalog,
                                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                    text = { Text("Tambah") },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("studio_add_fab")
                                )
                            }
                            SpaceMetricsCard(stats = stats, itemCount = state.activeRoom.items.size)
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = selected != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        if (selected != null) {
                            FurnitureInspectorSheet(
                                item = selected,
                                room = state.activeRoom,
                                stats = stats,
                                onSizeChange = { w, d, h -> onSizeChange(selected.id, w, d, h) },
                                onRotate90 = onRotateSelected90,
                                onNudge = onNudgeSelected,
                                onColorSelect = { sw -> onColorSelect(selected.id, sw) },
                                onDuplicate = onDuplicateSelected,
                                onDelete = onDeleteSelected,
                                onClose = { onSelectItem(null) },
                                modifier = Modifier.heightIn(max = 365.dp)
                            )
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = selectedFixture != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        if (selectedFixture != null) {
                            FixtureInspectorSheet(
                                fixture = selectedFixture,
                                room = state.activeRoom,
                                onWallChange = { w -> onUpdateFixture(selectedFixture.id, w, null, null, null, null) },
                                onPositionChange = { r -> onUpdateFixture(selectedFixture.id, null, r, null, null, null) },
                                onSizeChange = { w, h, sill -> onUpdateFixture(selectedFixture.id, null, null, w, h, sill) },
                                onDelete = { onDeleteFixture(selectedFixture.id) },
                                onClose = { onSelectFixture(null) },
                                modifier = Modifier.heightIn(max = 345.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioHeader(
    state: RuangPasUiState,
    onEditRoom: () -> Unit,
    onUndo: () -> Unit,
    onResetCamera: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onEditRoom)
                .testTag("room_header_edit_button"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.SquareFoot,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.activeRoom.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.activeRoom.widthCm.toInt()}×${state.activeRoom.depthCm.toInt()}×${state.activeRoom.heightCm.toInt()} cm",
                        style = MeasurementTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Ubah ukuran ruangan, pintu & jendela",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        IconButton(
            onClick = onUndo,
            enabled = state.canUndo,
            modifier = Modifier.testTag("studio_undo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Batalkan perubahan terakhir"
            )
        }

        if (state.viewMode == ViewMode.VIEW_3D) {
            IconButton(
                onClick = onResetCamera,
                modifier = Modifier.testTag("studio_reset_camera_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "Reset sudut kamera 3D"
                )
            }
        }
    }
}

@Composable
private fun StudioToolbar(
    state: RuangPasUiState,
    onViewModeChange: (ViewMode) -> Unit,
    onToggleGrid: () -> Unit,
    onToggleDimensions: () -> Unit,
    onToggleHumanScale: () -> Unit,
    onAddFixture: (FixtureType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(modifier = Modifier.padding(3.dp)) {
                ModePillButton(
                    label = "2D",
                    icon = Icons.Rounded.Layers,
                    selected = state.viewMode == ViewMode.PLAN_2D,
                    onClick = { onViewModeChange(ViewMode.PLAN_2D) },
                    modifier = Modifier.testTag("mode_2d_button")
                )
                ModePillButton(
                    label = "3D",
                    icon = Icons.Rounded.ViewInAr,
                    selected = state.viewMode == ViewMode.VIEW_3D,
                    onClick = { onViewModeChange(ViewMode.VIEW_3D) },
                    modifier = Modifier.testTag("mode_3d_button")
                )
            }
        }

        FilterChip(
            selected = state.showDimensions,
            onClick = onToggleDimensions,
            label = { Text("Ukuran") },
            leadingIcon = { Icon(Icons.Rounded.Straighten, contentDescription = null, modifier = Modifier.size(16.dp)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )

        FilterChip(
            selected = state.showGrid,
            onClick = onToggleGrid,
            label = { Text("Kisi 50cm") },
            leadingIcon = { Icon(Icons.Rounded.Grid4x4, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )

        if (state.viewMode == ViewMode.VIEW_3D) {
            FilterChip(
                selected = state.showHumanScale,
                onClick = onToggleHumanScale,
                label = { Text("170cm") },
                leadingIcon = { Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        AssistChip(
            onClick = { onAddFixture(FixtureType.DOOR) },
            label = { Text("+ Pintu") },
            leadingIcon = { Icon(Icons.Rounded.DoorFront, contentDescription = null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("add_door_chip")
        )

        AssistChip(
            onClick = { onAddFixture(FixtureType.WINDOW) },
            label = { Text("+ Jendela") },
            leadingIcon = { Icon(Icons.Rounded.Window, contentDescription = null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("add_window_chip")
        )
    }
}

@Composable
private fun ModePillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
private fun ViewportContent(
    state: RuangPasUiState,
    cameraResetToken: Int,
    onSelectItem: (String?) -> Unit,
    onSelectFixture: (String?) -> Unit,
    onMoveItem: (String, Float, Float, Boolean) -> Unit,
    onMoveFixture: (String, WallSide, Float, Boolean) -> Unit
) {
    AnimatedContent(
        targetState = state.viewMode,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "viewport_mode_transition"
    ) { mode ->
        when (mode) {
            ViewMode.VIEW_3D -> RoomCanvas3D(
                room = state.activeRoom,
                stats = state.stats,
                selectedItemId = state.selectedItemId,
                selectedFixtureId = state.selectedFixtureId,
                showGrid = state.showGrid,
                showDimensions = state.showDimensions,
                showHumanScale = state.showHumanScale,
                cameraResetToken = cameraResetToken,
                onSelectItem = onSelectItem,
                onSelectFixture = onSelectFixture
            )
            ViewMode.PLAN_2D -> RoomCanvas2D(
                room = state.activeRoom,
                stats = state.stats,
                selectedItemId = state.selectedItemId,
                selectedFixtureId = state.selectedFixtureId,
                showGrid = state.showGrid,
                showDimensions = state.showDimensions,
                onSelectItem = onSelectItem,
                onSelectFixture = onSelectFixture,
                onMoveItem = onMoveItem,
                onMoveFixture = onMoveFixture
            )
        }
    }
}
