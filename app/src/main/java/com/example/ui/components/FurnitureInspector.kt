package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogData
import com.example.model.FurnitureSwatch
import com.example.model.PlacedFurniture
import com.example.model.RoomConfig
import com.example.model.RoomStats
import com.example.ui.canvas.GeometryMath
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.CollisionCoralContainer
import com.example.ui.theme.MeasurementTextStyle
import kotlin.math.roundToInt

@Composable
fun FurnitureInspectorSheet(
    item: PlacedFurniture,
    room: RoomConfig,
    stats: RoomStats,
    onSizeChange: (widthCm: Float, depthCm: Float, heightCm: Float) -> Unit,
    onRotate90: () -> Unit,
    onNudge: (dxCm: Float, dzCm: Float) -> Unit,
    onColorSelect: (FurnitureSwatch) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isColliding = stats.collidingIds.contains(item.id)
    val isOut = stats.outOfBoundsIds.contains(item.id)
    val clearance = GeometryMath.computeClearance(item, room.widthCm, room.depthCm)
    val matchingPreset = CatalogData.presets.firstOrNull { it.type == item.type }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Drag handle indicator
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Header row: Name, Footprint & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.widthCm.roundToInt()}×${item.depthCm.roundToInt()}×${item.heightCm.roundToInt()} cm · ${GeometryMath.formatM2(item.footprintM2)}",
                        style = MeasurementTextStyle,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(
                    onClick = onRotate90,
                    modifier = Modifier.testTag("inspector_rotate_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                        contentDescription = "Putar 90 derajat",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDuplicate,
                    modifier = Modifier.testTag("inspector_duplicate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Duplikat furniture"
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("inspector_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus furniture",
                        tint = CollisionCoral
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("inspector_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup panel ukuran"
                    )
                }
            }

            if (isOut || isColliding) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CollisionCoralContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = CollisionCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isOut) {
                                "Ukuran/posisi melewati dinding ruangan! Perkecil atau geser ke dalam."
                            } else {
                                "Bertumpuk dengan furniture lain. Geser posisi atau sesuaikan ukuran."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CollisionCoral
                        )
                    }
                }
            }

            // Quick size presets
            if (matchingPreset != null && matchingPreset.quickSizes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matchingPreset.quickSizes.forEach { preset ->
                        val selected = (item.widthCm - preset.widthCm).let { kotlin.math.abs(it) < 2f } &&
                            (item.depthCm - preset.depthCm).let { kotlin.math.abs(it) < 2f }
                        FilterChip(
                            selected = selected,
                            onClick = { onSizeChange(preset.widthCm, preset.depthCm, preset.heightCm) },
                            label = {
                                Text(
                                    text = "${preset.label} (${preset.widthCm.toInt()}×${preset.depthCm.toInt()})",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Dimension Sliders with exact -5 / +5 cm buttons
            DimensionSliderRow(
                label = "Panjang (P)",
                valueCm = item.widthCm,
                minCm = 25f,
                maxCm = room.widthCm.coerceAtLeast(180f),
                onChange = { onSizeChange(it, item.depthCm, item.heightCm) }
            )
            DimensionSliderRow(
                label = "Lebar (L)",
                valueCm = item.depthCm,
                minCm = if (item.type == com.example.model.FurnitureType.PARTITION) 10f else 25f,
                maxCm = room.depthCm.coerceAtLeast(180f),
                onChange = { onSizeChange(item.widthCm, it, item.heightCm) }
            )
            if (!item.isRug) {
                DimensionSliderRow(
                    label = "Tinggi (T)",
                    valueCm = item.heightCm,
                    minCm = 20f,
                    maxCm = (room.heightCm - 10f).coerceAtLeast(150f),
                    onChange = { onSizeChange(item.widthCm, item.depthCm, it) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Position Nudge Controls (works seamlessly in BOTH 2D & 3D!) + Clearance readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jarak ke Dinding",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kiri ${clearance.leftCm.roundToInt()} · Kanan ${clearance.rightCm.roundToInt()} cm",
                        style = MeasurementTextStyle,
                        color = if (clearance.leftCm < 0 || clearance.rightCm < 0) CollisionCoral else MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Blkg ${clearance.backCm.roundToInt()} · Depan ${clearance.frontCm.roundToInt()} cm",
                        style = MeasurementTextStyle,
                        color = if (clearance.backCm < 0 || clearance.frontCm < 0) CollisionCoral else MaterialTheme.colorScheme.secondary
                    )
                }

                // Compact 4-way nudge buttons (15 cm step)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { onNudge(-15f, 0f) },
                        modifier = Modifier.testTag("nudge_left_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geser kiri")
                    }
                    IconButton(
                        onClick = { onNudge(0f, -15f) },
                        modifier = Modifier.testTag("nudge_back_button")
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Geser ke belakang")
                    }
                    IconButton(
                        onClick = { onNudge(0f, 15f) },
                        modifier = Modifier.testTag("nudge_front_button")
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Geser ke depan")
                    }
                    IconButton(
                        onClick = { onNudge(15f, 0f) },
                        modifier = Modifier.testTag("nudge_right_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Geser kanan")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Color & Material swatch selector
            Text(
                text = "Warna & Bahan",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FurnitureSwatch.entries.forEach { swatch ->
                    val isSelected = item.colorLong == swatch.colorLong
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch.color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                            .clickable { onColorSelect(swatch) },
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun DimensionSliderRow(
    label: String,
    valueCm: Float,
    minCm: Float,
    maxCm: Float,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(74.dp)
        )
        IconButton(
            onClick = { onChange((valueCm - 5f).coerceIn(minCm, maxCm)) }
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Kurangi $label 5 cm",
                modifier = Modifier.size(18.dp)
            )
        }
        Slider(
            value = valueCm.coerceIn(minCm, maxCm),
            onValueChange = { onChange((it / 2f).roundToInt() * 2f) },
            valueRange = minCm..maxCm,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
        IconButton(
            onClick = { onChange((valueCm + 5f).coerceIn(minCm, maxCm)) }
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah $label 5 cm",
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = "${valueCm.roundToInt()} cm",
            style = MeasurementTextStyle.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(52.dp)
        )
    }
}
