package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.domain.AnalyticsEngine
import com.example.domain.PlateSpec
import com.example.domain.WarmUpStep
import com.example.ui.theme.DropSetViolet
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.SupersetColors
import com.example.ui.theme.WarmupAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun supersetAccentColor(supersetId: String): Color? {
    if (supersetId.isBlank()) return null
    val idx = when (supersetId.uppercase()) {
        "A" -> 0
        "B" -> 1
        "C" -> 2
        "D" -> 3
        "E" -> 4
        else -> (supersetId.hashCode().and(0x7fffffff)) % SupersetColors.size
    }
    return SupersetColors[idx]
}

@Composable
fun SetTypePickerDialog(
    currentType: SetType,
    onSelectType: (SetType) -> Unit,
    onDeleteSet: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Set Type") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(
                    Triple(SetType.WARMUP, "W", WarmupAmber),
                    Triple(SetType.NORMAL, "1", MaterialTheme.colorScheme.primary),
                    Triple(SetType.FAILURE, "F", FailureCrimson),
                    Triple(SetType.DROP, "D", DropSetViolet),
                )
                options.forEach { (type, badge, color) ->
                    Surface(
                        color = if (currentType == type) color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectType(type) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(badge, color = color, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            if (currentType == type) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = color)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDeleteSet() },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(
                            text = "Remove Set",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
fun SupersetPickerDialog(
    currentSupersetId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Superset Group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Assign the same letter to two or more exercises to pair them as a superset.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val groups = listOf("" to "No Superset", "A" to "Superset A", "B" to "Superset B", "C" to "Superset C", "D" to "Superset D", "E" to "Superset E")
                groups.forEach { (id, label) ->
                    val accent = supersetAccentColor(id)
                    Surface(
                        color = if (currentSupersetId == id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(accent ?: MaterialTheme.colorScheme.outline)
                            )
                            Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (currentSupersetId == id) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
fun PlateCalculatorDialog(
    initialWeightDisplay: Double,
    weightUnit: WeightUnit,
    onDismiss: () -> Unit,
) {
    var targetText by remember {
        mutableStateOf(
            AnalyticsEngine.formatNumber(
                if (initialWeightDisplay > 0.0) initialWeightDisplay
                else if (weightUnit == WeightUnit.KG) 100.0 else 225.0
            )
        )
    }
    var barWeight by remember(weightUnit) {
        mutableStateOf(if (weightUnit == WeightUnit.KG) 20.0 else 45.0)
    }

    val targetVal = targetText.toDoubleOrNull() ?: barWeight
    val loadout = remember(targetVal, barWeight, weightUnit) {
        AnalyticsEngine.calculateBarbellPlates(targetVal, barWeight, weightUnit)
    }

    val barOptions = if (weightUnit == WeightUnit.KG) listOf(20.0, 15.0, 10.0) else listOf(45.0, 35.0, 25.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Barbell Plate Calculator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw -> targetText = raw.filter { it.isDigit() || it == '.' }.take(6) },
                    label = { Text("Target Total (${weightUnit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    barOptions.forEach { b ->
                        FilterChip(
                            selected = barWeight == b,
                            onClick = { barWeight = b },
                            label = { Text("Bar ${AnalyticsEngine.formatNumber(b)} ${weightUnit.label}") },
                        )
                    }
                }

                // Visual Olympic Barbell Canvas
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BarbellCanvas(platesPerSide = loadout.perSide)

                        Text(
                            text = if (loadout.perSide.isEmpty()) {
                                "Empty bar (${AnalyticsEngine.formatNumber(barWeight)} ${weightUnit.label})"
                            } else {
                                val grouped = loadout.perSide
                                    .groupingBy { it.weight }
                                    .eachCount()
                                    .entries
                                    .joinToString(" + ") { (w, c) -> "${c}×${AnalyticsEngine.formatNumber(w)}" }
                                "Per side: $grouped ${weightUnit.label}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Loaded Total: ${AnalyticsEngine.formatNumber(loadout.achievedTotal)} ${weightUnit.label}" +
                                if (loadout.remainder > 0.05) " (Δ ${AnalyticsEngine.formatNumber(loadout.remainder)})" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        },
    )
}

@Composable
private fun BarbellCanvas(platesPerSide: List<PlateSpec>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val midY = size.height / 2f
        val barThickness = 12f
        val collarX = size.width * 0.24f

        // Steel barbell shaft & sleeve
        drawRoundRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(0f, midY - barThickness / 2f),
            size = Size(size.width, barThickness),
            cornerRadius = CornerRadius(6f, 6f),
        )
        // Collar stop
        drawRoundRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(collarX - 10f, midY - 22f),
            size = Size(14f, 44f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        var cursorX = collarX + 8f
        val maxPlateHeight = size.height * 0.86f
        platesPerSide.forEach { plate ->
            val pW = plate.widthDp.dp.toPx().coerceAtMost(28f)
            val pH = maxPlateHeight * plate.heightFraction
            if (cursorX + pW < size.width - 8f) {
                drawRoundRect(
                    color = Color(plate.colorHex),
                    topLeft = Offset(cursorX, midY - pH / 2f),
                    size = Size(pW, pH),
                    cornerRadius = CornerRadius(5f, 5f),
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = Offset(cursorX, midY - pH / 2f),
                    size = Size(pW, pH),
                    cornerRadius = CornerRadius(5f, 5f),
                    style = Stroke(width = 1.5f),
                )
                cursorX += pW + 3f
            }
        }
    }
}

@Composable
fun WarmUpCalculatorDialog(
    initialWorkingWeightDisplay: Double,
    weightUnit: WeightUnit,
    onInsertWarmUps: ((List<WarmUpStep>) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    var weightText by remember {
        mutableStateOf(
            AnalyticsEngine.formatNumber(
                if (initialWorkingWeightDisplay > 0.0) initialWorkingWeightDisplay
                else if (weightUnit == WeightUnit.KG) 80.0 else 185.0
            )
        )
    }
    var repsText by remember { mutableStateOf("8") }

    val workingW = weightText.toDoubleOrNull() ?: 60.0
    val workingR = repsText.toIntOrNull() ?: 8
    val steps = remember(workingW, workingR, weightUnit) {
        AnalyticsEngine.calculateWarmUpSets(workingW, workingR, weightUnit)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Warm-Up Set Calculator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { raw -> weightText = raw.filter { it.isDigit() || it == '.' }.take(6) },
                        label = { Text("Working (${weightUnit.label})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                    )
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { raw -> repsText = raw.filter { it.isDigit() }.take(3) },
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.9f),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEach { step ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        color = WarmupAmber.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "W",
                                            color = WarmupAmber,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                    Column {
                                        Text(step.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            step.percentageLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = "${AnalyticsEngine.formatNumber(step.weightDisplay)} ${weightUnit.label} × ${step.reps}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (onInsertWarmUps != null) {
                Button(onClick = { onInsertWarmUps(steps) }) {
                    Text("Insert Sets")
                }
            } else {
                Button(onClick = onDismiss) { Text("Done") }
            }
        },
        dismissButton = {
            if (onInsertWarmUps != null) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@Composable
fun TrendLineChart(
    points: List<Pair<String, Double>>,
    lineColor: Color = HevyBlue,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Log sessions to plot your all-time trend",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val minVal = points.minOf { it.second }
    val maxVal = points.maxOf { it.second }
    val range = (maxVal - minVal).takeIf { it > 0.001 } ?: 1.0
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val padY = 14f

            // Horizontal grid lines
            for (i in 0..3) {
                val y = padY + (h - 2 * padY) * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.5f,
                )
            }

            val coords = points.mapIndexed { idx, (_, value) ->
                val x = if (points.size == 1) w / 2f else (idx.toFloat() / (points.size - 1)) * w
                val norm = ((value - minVal) / range).toFloat()
                val y = (h - padY) - norm * (h - 2 * padY)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(coords.first().x, h)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)
                    ),
                )

                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round),
                )
            }

            coords.forEach { c ->
                drawCircle(color = lineColor, radius = 7f, center = c)
                drawCircle(color = Color.White, radius = 3f, center = c)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = points.first().first,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Peak: ${AnalyticsEngine.formatNumber(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = lineColor,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = points.last().first,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun WeeklyBarChart(
    bars: List<Pair<String, Double>>,
    barColor: Color = HevyBlue,
    modifier: Modifier = Modifier,
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            if (bars.isEmpty()) return@Canvas
            val count = bars.size
            val slotW = size.width / count
            val barW = (slotW * 0.56f).coerceIn(10f, 44f)

            bars.forEachIndexed { i, (_, value) ->
                val x = i * slotW + (slotW - barW) / 2f
                val frac = (value / maxVal).toFloat().coerceIn(0f, 1f)
                val barH = (size.height * frac).coerceAtLeast(if (value > 0) 8f else 4f)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                if (value > 0) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            bars.forEach { (label, _) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun MuscleRadarChart(
    distribution: Map<String, Int>,
    modifier: Modifier = Modifier,
) {
    val axes = listOf("Chest", "Back", "Shoulders", "Arms", "Legs", "Core")
    val bucketed = axes.map { axis ->
        val total = when (axis) {
            "Arms" -> (distribution["Biceps"] ?: 0) + (distribution["Triceps"] ?: 0) + (distribution["Forearms"] ?: 0)
            "Legs" -> (distribution["Quads"] ?: 0) + (distribution["Hamstrings"] ?: 0) + (distribution["Glutes"] ?: 0) + (distribution["Calves"] ?: 0)
            else -> distribution[axis] ?: 0
        }
        axis to total
    }
    val maxVal = (bucketed.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val webColor = MaterialTheme.colorScheme.outline
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Canvas(
            modifier = Modifier
                .size(210.dp)
                .padding(12.dp)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = (minOf(size.width, size.height) / 2f) * 0.92f
            val n = bucketed.size

            // Concentric hex webs
            for (ring in 1..4) {
                val r = radius * (ring / 4f)
                val path = Path()
                for (i in 0 until n) {
                    val angle = -PI / 2.0 + i * (2.0 * PI / n)
                    val pt = Offset(
                        center.x + (r * cos(angle)).toFloat(),
                        center.y + (r * sin(angle)).toFloat(),
                    )
                    if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                path.close()
                drawPath(path, color = webColor.copy(alpha = 0.5f), style = Stroke(width = 1.5f))
            }

            // Spokes
            for (i in 0 until n) {
                val angle = -PI / 2.0 + i * (2.0 * PI / n)
                drawLine(
                    color = webColor.copy(alpha = 0.5f),
                    start = center,
                    end = Offset(
                        center.x + (radius * cos(angle)).toFloat(),
                        center.y + (radius * sin(angle)).toFloat(),
                    ),
                    strokeWidth = 1.5f,
                )
            }

            // Data polygon
            val dataPath = Path()
            val dataPts = bucketed.mapIndexed { i, (_, value) ->
                val frac = (value.toFloat() / maxVal.toFloat()).coerceIn(0.12f, 1f)
                val angle = -PI / 2.0 + i * (2.0 * PI / n)
                Offset(
                    center.x + (radius * frac * cos(angle)).toFloat(),
                    center.y + (radius * frac * sin(angle)).toFloat(),
                )
            }
            dataPts.forEachIndexed { idx, pt ->
                if (idx == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
            }
            dataPath.close()
            drawPath(dataPath, color = accent.copy(alpha = 0.28f))
            drawPath(dataPath, color = accent, style = Stroke(width = 4f))
            dataPts.forEach { pt ->
                drawCircle(color = accent, radius = 6f, center = pt)
            }
        }

        // Compact legend grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            bucketed.take(3).forEach { (name, sets) ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "$name: $sets",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            bucketed.drop(3).forEach { (name, sets) ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "$name: $sets",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
