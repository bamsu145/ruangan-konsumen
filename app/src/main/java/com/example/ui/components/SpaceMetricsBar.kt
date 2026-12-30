package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FitStatus
import com.example.model.RoomStats
import com.example.ui.canvas.GeometryMath
import com.example.ui.theme.CollisionCoral
import com.example.ui.theme.CollisionCoralContainer
import com.example.ui.theme.FitGreen
import com.example.ui.theme.FitGreenContainer
import com.example.ui.theme.MeasurementLargeStyle
import com.example.ui.theme.MeasurementTextStyle
import com.example.ui.theme.TightAmber
import com.example.ui.theme.TightAmberContainer

@Composable
fun fitStatusColors(status: FitStatus): Pair<Color, Color> = when (status) {
    FitStatus.SPACIOUS, FitStatus.COMFORTABLE -> FitGreenContainer to FitGreen
    FitStatus.TIGHT -> TightAmberContainer to TightAmber
    FitStatus.COLLISION, FitStatus.OUT_OF_BOUNDS -> CollisionCoralContainer to CollisionCoral
}

@Composable
fun FitStatusPill(
    status: FitStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = fitStatusColors(status)
    val icon = when (status) {
        FitStatus.SPACIOUS, FitStatus.COMFORTABLE -> Icons.Rounded.CheckCircle
        FitStatus.TIGHT -> Icons.Rounded.WarningAmber
        FitStatus.COLLISION, FitStatus.OUT_OF_BOUNDS -> Icons.Rounded.ErrorOutline
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.label,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg
            )
        }
    }
}

@Composable
fun SpaceMetricsCard(
    stats: RoomStats,
    itemCount: Int,
    modifier: Modifier = Modifier
) {
    val (_, accentColor) = fitStatusColors(stats.fitStatus)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 3.dp,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricCol(
                    label = "Luas Total",
                    value = GeometryMath.formatM2(stats.roomAreaM2),
                    valueColor = MaterialTheme.colorScheme.onSurface
                )
                MetricCol(
                    label = "Terpakai (${(stats.usedRatio * 100).toInt()}%)",
                    value = GeometryMath.formatM2(stats.usedAreaM2),
                    valueColor = MaterialTheme.colorScheme.primary
                )
                MetricCol(
                    label = "Sisa Ruang (${(stats.freeRatio * 100).toInt()}%)",
                    value = GeometryMath.formatM2(stats.freeAreaM2),
                    valueColor = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Visual proportion bar: Used vs Free
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stats.usedRatio.coerceIn(0f, 1f))
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    FitStatusPill(status = stats.fitStatus)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$itemCount item diletakkan",
                        style = MeasurementTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCol(
    label: String,
    value: String,
    valueColor: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MeasurementLargeStyle,
            color = valueColor
        )
    }
}
