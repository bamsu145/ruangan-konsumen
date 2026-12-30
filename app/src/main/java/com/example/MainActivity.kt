package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.ui.components.CustomFurnitureDialog
import com.example.ui.components.RoomEditorDialog
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.RuangPasTheme
import com.example.viewmodel.RuangPasViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: RuangPasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RuangPasTheme {
                RuangPasApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun RuangPasApp(viewModel: RuangPasViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    // Return to Studio tab on Back press when on Catalog or Rooms tab
    if (state.activeTab != AppTab.STUDIO) {
        BackHandler { viewModel.selectTab(AppTab.STUDIO) }
    } else if (state.selectedItemId != null) {
        BackHandler { viewModel.selectItem(null) }
    } else if (state.selectedFixtureId != null) {
        BackHandler { viewModel.selectFixture(null) }
    }

    val navItems = remember {
        listOf(
            Triple(AppTab.STUDIO, "Studio", Icons.Rounded.ViewInAr to Icons.Outlined.ViewInAr),
            Triple(AppTab.CATALOG, "Katalog", Icons.Rounded.Chair to Icons.Outlined.Chair),
            Triple(AppTab.ROOMS, "Ruangan", Icons.Rounded.MeetingRoom to Icons.Outlined.MeetingRoom)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = state.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                when (state.activeTab) {
                    AppTab.STUDIO -> StudioScreen(
                        state = state,
                        onViewModeChange = viewModel::setViewMode,
                        onSelectItem = viewModel::selectItem,
                        onSelectFixture = viewModel::selectFixture,
                        onMoveItem = viewModel::updateItemPosition,
                        onMoveFixture = { id, wall, ratio, recUndo ->
                            viewModel.updateFixture(id = id, wall = wall, offsetRatio = ratio, recordUndo = recUndo)
                        },
                        onSizeChange = viewModel::updateItemSize,
                        onUpdateFixture = { id, wall, ratio, w, h, sill ->
                            viewModel.updateFixture(
                                id = id,
                                wall = wall,
                                offsetRatio = ratio,
                                widthCm = w,
                                heightCm = h,
                                sillHeightCm = sill,
                                recordUndo = false
                            )
                        },
                        onAddFixture = { type -> viewModel.addFixture(type) },
                        onDeleteFixture = viewModel::deleteFixture,
                        onRotateSelected90 = viewModel::rotateSelected90,
                        onNudgeSelected = viewModel::nudgeSelectedItem,
                        onColorSelect = viewModel::updateItemColor,
                        onDuplicateSelected = viewModel::duplicateSelected,
                        onDeleteSelected = viewModel::deleteSelected,
                        onUndo = viewModel::undo,
                        onToggleGrid = viewModel::toggleGrid,
                        onToggleDimensions = viewModel::toggleDimensions,
                        onToggleHumanScale = viewModel::toggleHumanScale,
                        onEditRoom = viewModel::openEditCurrentRoom,
                        onOpenCatalog = { viewModel.selectTab(AppTab.CATALOG) }
                    )

                    AppTab.CATALOG -> CatalogScreen(
                        state = state,
                        onAddPreset = viewModel::addFurnitureFromPreset,
                        onOpenCustomDialog = viewModel::openCustomFurnitureDialog
                    )

                    AppTab.ROOMS -> RoomsScreen(
                        state = state,
                        onNewRoom = viewModel::openNewRoomDialog,
                        onOpenRoom = viewModel::openSavedRoom,
                        onApplyTemplate = viewModel::applyTemplate,
                        onDeleteRoom = viewModel::deleteSavedRoom,
                        buildShareText = viewModel::buildShareSummaryText
                    )
                }
            }
        }
    }

    if (state.showRoomEditor) {
        RoomEditorDialog(
            initialRoom = state.activeRoom,
            isNew = state.isCreatingNewRoom,
            onDismiss = viewModel::dismissRoomEditor,
            onSave = { name, w, d, h, fixtures ->
                viewModel.saveRoomConfig(
                    name = name,
                    widthCm = w,
                    depthCm = d,
                    heightCm = h,
                    fixtures = fixtures,
                    isNew = state.isCreatingNewRoom
                )
            }
        )
    }

    if (state.showCustomFurnitureDialog) {
        CustomFurnitureDialog(
            onDismiss = viewModel::dismissCustomFurnitureDialog,
            onCreate = viewModel::addCustomFurniture
        )
    }
}
