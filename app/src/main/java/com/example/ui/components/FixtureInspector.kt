package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FixtureType
import com.example.model.RoomConfig
import com.example.model.RoomFixture
import com.example.model.WallSide
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.MeasurementTextStyle
import kotlin.math.roundToInt

@Composable
fun FixtureInspectorSheet(
    fixture: RoomFixture,
    room: RoomConfig,
    onWallChange: (WallSide) -> Unit,
    onPositionChange: (Float) -> Unit,
    onSizeChange: (widthCm: Float, heightCm: Float, sillHeightCm: Float) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wallLength = if (fixture.wall == WallSide.BACK || fixture.wall == WallSide.FRONT) {
        room.widthCm
    } else {
        room.depthCm
    }
    val safeRatio = fixture.clampedOffsetRatio(wallLength)
    val startGap = fixture.startGapCm(wallLength)
    val endGap = fixture.endGapCm(wallLength)
    val isDoor = fixture.type == FixtureType.DOOR
    val maxWidth = (wallLength - 16f).coerceAtLeast(60f)
    val minPosRatio = ((fixture.widthCm / 2f) + 6f) / wallLength.coerceAtLeast(100f)
    val safeMinPos = minPosRatio.coerceAtMost(0.49f)
    val safeMaxPos = (1f - minPosRatio).coerceAtLeast(0.51f)
    val maxSill = (room.heightCm - 70f).coerceAtLeast(40f)
    val maxHeight = (room.heightCm - (if (isDoor) 0f else fixture.sillHeightCm) - 10f).coerceAtLeast(60f)
    val minHeight = if (isDoor) 160f.coerceAtMost(maxHeight) else 50f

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
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDoor) Icons.Rounded.DoorFront else Icons.Rounded.Window,
                            contentDescription = fixture.type.label,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${fixture.type.label} · Dinding ${fixture.wall.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${fixture.widthCm.roundToInt()}×${fixture.heightCm.roundToInt()} cm" +
                            if (!isDoor) " · Tinggi bawah ${fixture.sillHeightCm.roundToInt()} cm" else "",
                        style = MeasurementTextStyle,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("fixture_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus ${fixture.type.label}",
                        tint = CollisionCoral
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("fixture_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup panel ${fixture.type.label}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Posisi Dinding",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallSide.entries.forEach { side ->
                    FilterChip(
                        selected = fixture.wall == side,
                        onClick = { onWallChange(side) },
                        label = { Text(side.label) },
                        modifier = Modifier.testTag("fixture_wall_${side.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Slide position along wall
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Geser Sepanjang Dinding",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "${startGap.roundToInt()} cm ↔ ${endGap.roundToInt()} cm",
                        style = MeasurementTextStyle,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepRatio = 10f / wallLength.coerceAtLeast(100f)
                    IconButton(onClick = { onPositionChange((safeRatio - stepRatio).coerceIn(safeMinPos, safeMaxPos)) }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Geser mundur", modifier = Modifier.size(18.dp))
                    }
                    Slider(
                        value = safeRatio.coerceIn(safeMinPos, safeMaxPos),
                        onValueChange = { onPositionChange(it) },
                        valueRange = safeMinPos..safeMaxPos,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.secondary,
                            activeTrackColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                    IconButton(onClick = { onPositionChange((safeRatio + stepRatio).coerceIn(safeMinPos, safeMaxPos)) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Geser maju", modifier = Modifier.size(18.dp))
                    }
                }
            }

            FixtureSliderRow(
                label = "Lebar",
                valueCm = fixture.widthCm,
                minCm = 55f,
                maxCm = maxWidth,
                onChange = { onSizeChange(it, fixture.heightCm, fixture.sillHeightCm) }
            )
            FixtureSliderRow(
                label = "Tinggi",
                valueCm = fixture.heightCm,
                minCm = minHeight,
                maxCm = maxHeight,
                onChange = { onSizeChange(fixture.widthCm, it, fixture.sillHeightCm) }
            )
            if (!isDoor) {
                FixtureSliderRow(
                    label = "Dari Lantai",
                    valueCm = fixture.sillHeightCm,
                    minCm = 20f,
                    maxCm = maxSill,
                    onChange = { onSizeChange(fixture.widthCm, fixture.heightCm, it) }
                )
            }
        }
    }
}

@Composable
private fun FixtureSliderRow(
    label: String,
    valueCm: Float,
    minCm: Float,
    maxCm: Float,
    onChange: (Float) -> Unit
) {
    val safeMax = maxCm.coerceAtLeast(minCm + 1f)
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
        IconButton(onClick = { onChange((valueCm - 5f).coerceIn(minCm, safeMax)) }) {
            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi $label", modifier = Modifier.size(18.dp))
        }
        Slider(
            value = valueCm.coerceIn(minCm, safeMax),
            onValueChange = { onChange((it / 5f).roundToInt() * 5f) },
            valueRange = minCm..safeMax,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
        IconButton(onClick = { onChange((valueCm + 5f).coerceIn(minCm, safeMax)) }) {
            Icon(Icons.Rounded.Add, contentDescription = "Tambah $label", modifier = Modifier.size(18.dp))
        }
        Text(
            text = "${valueCm.roundToInt()} cm",
            style = MeasurementTextStyle.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(52.dp)
        )
    }
}
