package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FurnitureSwatch
import com.example.model.FurnitureType
import com.example.ui.theme.MeasurementTextStyle

@Composable
fun CustomFurnitureDialog(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        type: FurnitureType,
        widthCm: Float,
        depthCm: Float,
        heightCm: Float,
        colorLong: Long
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(FurnitureType.SOFA) }
    var widthText by remember { mutableStateOf("180") }
    var depthText by remember { mutableStateOf("85") }
    var heightText by remember { mutableStateOf("80") }
    var selectedSwatch by remember { mutableStateOf(FurnitureSwatch.TERRACOTTA) }

    val shapes = listOf(
        FurnitureType.SOFA_1,
        FurnitureType.SOFA_2,
        FurnitureType.SOFA,
        FurnitureType.SOFA_L,
        FurnitureType.PARTITION,
        FurnitureType.PUFF_STOOL,
        FurnitureType.BED,
        FurnitureType.VANITY_TABLE,
        FurnitureType.DINING_TABLE,
        FurnitureType.WARDROBE,
        FurnitureType.DESK,
        FurnitureType.TV_STAND,
        FurnitureType.CUSTOM_BOX
    )

    val wVal = widthText.toFloatOrNull() ?: 120f
    val dVal = depthText.toFloatOrNull() ?: 60f
    val footprintM2 = (wVal * dVal) / 10_000f

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tambah Furniture Custom",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk (mis. Sofa Oslo)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_furniture_name_input")
                )

                Text("Bentuk Model 3D", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    shapes.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthText,
                        onValueChange = { widthText = it.filter(Char::isDigit).take(3) },
                        label = { Text("P (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = depthText,
                        onValueChange = { depthText = it.filter(Char::isDigit).take(3) },
                        label = { Text("L (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                        label = { Text("T (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Luas Alas: ${String.format(java.util.Locale.US, "%.2f m²", footprintM2)}",
                    style = MeasurementTextStyle,
                    color = MaterialTheme.colorScheme.secondary
                )

                Text("Warna / Bahan", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FurnitureSwatch.entries.forEach { swatch ->
                        val active = selectedSwatch == swatch
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(swatch.color)
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                                .clickable { selectedSwatch = swatch }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = widthText.toFloatOrNull() ?: 120f
                    val d = depthText.toFloatOrNull() ?: 60f
                    val h = heightText.toFloatOrNull() ?: 80f
                    onCreate(name, selectedType, w, d, h, selectedSwatch.colorLong)
                },
                modifier = Modifier.testTag("custom_furniture_create_button")
            ) {
                Text("Letakkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
