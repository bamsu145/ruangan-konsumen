package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FixtureType
import com.example.model.RoomConfig
import com.example.model.RoomFixture
import com.example.model.WallSide
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.MeasurementTextStyle
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun RoomEditorDialog(
    initialRoom: RoomConfig?,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        widthCm: Float,
        depthCm: Float,
        heightCm: Float,
        fixtures: List<RoomFixture>
    ) -> Unit
) {
    var name by remember(initialRoom, isNew) {
        mutableStateOf(if (isNew) "Ruangan Pembeli Baru" else initialRoom?.name ?: "Ruangan")
    }
    var widthText by remember(initialRoom, isNew) {
        mutableStateOf((if (isNew) 400f else initialRoom?.widthCm ?: 400f).toInt().toString())
    }
    var depthText by remember(initialRoom, isNew) {
        mutableStateOf((if (isNew) 350f else initialRoom?.depthCm ?: 350f).toInt().toString())
    }
    var heightText by remember(initialRoom, isNew) {
        mutableStateOf((if (isNew) 280f else initialRoom?.heightCm ?: 280f).toInt().toString())
    }
    var fixtures by remember(initialRoom, isNew) {
        mutableStateOf(
            if (isNew) {
                listOf(
                    RoomFixture("door_${UUID.randomUUID().toString().take(5)}", FixtureType.DOOR, WallSide.RIGHT, 0.76f, 90f, 210f, 0f),
                    RoomFixture("win_${UUID.randomUUID().toString().take(5)}", FixtureType.WINDOW, WallSide.BACK, 0.50f, 150f, 125f, 85f)
                )
            } else {
                initialRoom?.fixtures ?: emptyList()
            }
        )
    }

    val widthVal = (widthText.toFloatOrNull() ?: 400f).coerceIn(180f, 1000f)
    val depthVal = (depthText.toFloatOrNull() ?: 350f).coerceIn(180f, 1000f)
    val heightVal = (heightText.toFloatOrNull() ?: 280f).coerceIn(220f, 450f)
    val areaM2 = (widthVal * depthVal) / 10_000f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) "Buat Ruangan Baru" else "Atur Ruangan, Pintu & Jendela",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Ruangan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthText,
                        onValueChange = { widthText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Panjang (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = depthText,
                        onValueChange = { depthText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Lebar (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Tinggi Plafon (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Estimasi Luas Lantai: ${String.format(java.util.Locale.US, "%.1f m²", areaM2)}",
                    style = MeasurementTextStyle,
                    color = MaterialTheme.colorScheme.secondary
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pintu & Jendela (${fixtures.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            fixtures = fixtures + RoomFixture(
                                id = "door_${UUID.randomUUID().toString().take(5)}",
                                type = FixtureType.DOOR,
                                wall = WallSide.LEFT,
                                offsetRatio = 0.50f,
                                widthCm = 90f,
                                heightCm = 210f,
                                sillHeightCm = 0f
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pintu", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            fixtures = fixtures + RoomFixture(
                                id = "win_${UUID.randomUUID().toString().take(5)}",
                                type = FixtureType.WINDOW,
                                wall = WallSide.BACK,
                                offsetRatio = 0.50f,
                                widthCm = 140f,
                                heightCm = 120f,
                                sillHeightCm = 85f
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jendela", style = MaterialTheme.typography.labelMedium)
                    }
                }

                fixtures.forEach { fix ->
                    val wallLen = if (fix.wall == WallSide.BACK || fix.wall == WallSide.FRONT) widthVal else depthVal
                    val maxFixW = (wallLen - 16f).coerceAtLeast(60f)
                    val safeRatio = fix.clampedOffsetRatio(wallLen)
                    val marginRatio = ((fix.widthCm / 2f) + 6f) / wallLen.coerceAtLeast(100f)
                    val minR = marginRatio.coerceAtMost(0.49f)
                    val maxR = (1f - marginRatio).coerceAtLeast(0.51f)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (fix.type == FixtureType.DOOR) Icons.Rounded.DoorFront else Icons.Rounded.Window,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${fix.type.label} (${fix.widthCm.roundToInt()}×${fix.heightCm.roundToInt()} cm)",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { fixtures = fixtures.filterNot { it.id == fix.id } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus ${fix.type.label}",
                                        tint = CollisionCoral,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WallSide.entries.forEach { side ->
                                    FilterChip(
                                        selected = fix.wall == side,
                                        onClick = {
                                            fixtures = fixtures.map {
                                                if (it.id == fix.id) it.copy(wall = side) else it
                                            }
                                        },
                                        label = { Text(side.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Text(
                                text = "Posisi: ${fix.startGapCm(wallLen).roundToInt()} cm dari tepi",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = safeRatio.coerceIn(minR, maxR),
                                onValueChange = { r ->
                                    fixtures = fixtures.map {
                                        if (it.id == fix.id) it.copy(offsetRatio = r) else it
                                    }
                                },
                                valueRange = minR..maxR
                            )
                            Text(
                                text = "Lebar: ${fix.widthCm.roundToInt()} cm · Tinggi: ${fix.heightCm.roundToInt()} cm",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = fix.widthCm.coerceIn(55f, maxFixW),
                                onValueChange = { w ->
                                    val nw = (w / 5f).roundToInt() * 5f
                                    fixtures = fixtures.map {
                                        if (it.id == fix.id) it.copy(widthCm = nw) else it
                                    }
                                },
                                valueRange = 55f..maxFixW
                            )
                            val maxFixH = (heightVal - fix.sillHeightCm - 10f).coerceAtLeast(60f)
                            val minFixH = if (fix.type == FixtureType.DOOR) 160f.coerceAtMost(maxFixH) else 50f
                            Slider(
                                value = fix.heightCm.coerceIn(minFixH, maxFixH),
                                onValueChange = { h ->
                                    val nh = (h / 5f).roundToInt() * 5f
                                    fixtures = fixtures.map {
                                        if (it.id == fix.id) it.copy(heightCm = nh) else it
                                    }
                                },
                                valueRange = minFixH..maxFixH
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = widthText.toFloatOrNull() ?: 400f
                    val d = depthText.toFloatOrNull() ?: 350f
                    val h = heightText.toFloatOrNull() ?: 280f
                    onSave(name, w, d, h, fixtures)
                },
                modifier = Modifier.testTag("room_editor_save_button")
            ) {
                Text(if (isNew) "Buat" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
