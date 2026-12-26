package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.domain.ChartMetric
import com.example.ui.components.HevyActionBottomSheet
import com.example.ui.components.HevyConfirmDialog
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.HevySheetAction
import com.example.ui.components.PlateCalculatorDialog
import com.example.ui.components.WeeklyBarChart
import com.example.ui.components.supersetAccentColor
import com.example.ui.theme.DropSetViolet
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.ObsidianRowAlt
import com.example.ui.theme.WarmupAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authentic Hevy Routine Detail Screen matching recording 00:16–00:32:
 * Top bar ("Routine"), Title + Created by subtitle, blue "Start Routine" CTA,
 * routine chart with Volume/Reps/Duration pill toggles, "Exercises" + "Edit Routine",
 * and alternating-row exercise tables with Rep Range & Rest Timer cues.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    routine: Routine,
    creatorName: String,
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    allExercises: List<ExerciseCatalogItem> = emptyList(),
    onStartRoutine: () -> Unit,
    onEditRoutine: () -> Unit,
    onDuplicateRoutine: () -> Unit,
    onDeleteRoutine: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedMetric by remember { mutableStateOf(ChartMetric.VOLUME) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPlateCalc by remember { mutableStateOf(false) }
    var inspectingExercise by remember { mutableStateOf<ExerciseCatalogItem?>(null) }

    inspectingExercise?.let { catalogItem ->
        ExerciseDetailScreen(
            exercise = catalogItem,
            workouts = workouts,
            weightUnit = weightUnit,
            showAddButton = false,
            onBack = { inspectingExercise = null },
        )
        return
    }

    val shareRoutineText = {
        val text = buildString {
            appendLine(routine.title)
            if (routine.notes.isNotBlank()) appendLine(routine.notes)
            appendLine()
            routine.exercises.forEachIndexed { idx, ex ->
                appendLine("${idx + 1}. ${ex.exerciseName} (${ex.sets.size} sets)")
                ex.sets.forEachIndexed { sIdx, s ->
                    val range = if (s.targetRepsMax > s.targetReps) "${s.targetReps}-${s.targetRepsMax}" else "${s.targetReps}"
                    val w = if (s.targetWeightKg > 0.0) "${AnalyticsEngine.formatWeight(s.targetWeightKg, weightUnit)} × " else ""
                    appendLine("   Set ${sIdx + 1} (${s.setTypeEnum.name}): $w$range reps")
                }
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, routine.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Routine"))
    }

    val routineWorkouts = remember(workouts, routine.id, routine.title) {
        workouts.filter {
            (routine.id.isNotBlank() && it.routineId == routine.id) ||
                it.title.equals(routine.title, ignoreCase = true)
        }.sortedBy { it.startedAtEpochMs }.takeLast(8)
    }

    val dateFmt = remember { SimpleDateFormat("M/d", Locale.US) }
    val chartBars = remember(routineWorkouts, selectedMetric, weightUnit) {
        routineWorkouts.map { wk ->
            val v = when (selectedMetric) {
                ChartMetric.VOLUME -> AnalyticsEngine.kgToDisplay(wk.totalVolumeKg, weightUnit)
                ChartMetric.REPS -> wk.totalReps.toDouble()
                ChartMetric.DURATION -> wk.durationSeconds / 60.0
            }
            dateFmt.format(Date(wk.startedAtEpochMs)) to v
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Routine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("routine_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = shareRoutineText,
                        modifier = Modifier.testTag("routine_detail_share"),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share routine")
                    }
                    IconButton(
                        onClick = { showMenuSheet = true },
                        modifier = Modifier.testTag("routine_detail_more"),
                    ) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = "Routine options")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 36.dp),
            ) {
                // Routine Title, Subtitle, Start Routine CTA
                item(key = "detail_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = routine.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Created by $creatorName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Button(
                            onClick = onStartRoutine,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("routine_detail_start_button"),
                        ) {
                            Text(
                                text = "Start Routine",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        // Chart Card (Volume / Reps / Duration)
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (chartBars.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BarChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Text(
                                        text = "No data yet",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.padding(14.dp)) {
                                    WeeklyBarChart(bars = chartBars)
                                }
                            }
                        }

                        // Metric Pill Toggles (Volume | Reps | Duration)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(ChartMetric.VOLUME, ChartMetric.REPS, ChartMetric.DURATION).forEach { metric ->
                                val active = selectedMetric == metric
                                Surface(
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.clickable { selectedMetric = metric },
                                ) {
                                    Text(
                                        text = metric.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Exercises Header + Edit Routine link
                item(key = "exercises_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Exercises",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "Edit Routine",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable { onEditRoutine() }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag("routine_detail_edit_link"),
                        )
                    }
                }

                itemsIndexed(routine.exercises, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { _, ex ->
                    RoutineDetailExerciseBlock(
                        exercise = ex,
                        weightUnit = weightUnit,
                        onOpenExercise = {
                            val matched = allExercises.firstOrNull {
                                it.id == ex.exerciseId || it.name.equals(ex.exerciseName, ignoreCase = true)
                            } ?: ExerciseCatalogItem(
                                id = ex.exerciseId.ifBlank { "ex_${ex.exerciseName.lowercase().replace(" ", "_")}" },
                                name = ex.exerciseName,
                                muscleGroup = ex.muscleGroup.ifBlank { "Full Body" },
                                equipment = ex.equipment.ifBlank { "None" },
                                exerciseType = if (
                                    ex.exerciseId.contains("warm_up") ||
                                    ex.exerciseId.contains("plank") ||
                                    ex.muscleGroup.equals("Cardio", ignoreCase = true)
                                ) ExerciseType.DURATION else ExerciseType.WEIGHT_REPS,
                            )
                            inspectingExercise = matched
                        },
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }

    if (showMenuSheet) {
        HevyActionBottomSheet(
            actions = listOf(
                HevySheetAction(
                    label = "Barbell Plate Calculator",
                    icon = Icons.Filled.Calculate,
                    onClick = { showPlateCalc = true },
                ),
                HevySheetAction(
                    label = "Duplicate Routine",
                    icon = Icons.Filled.ContentCopy,
                    onClick = onDuplicateRoutine,
                ),
                HevySheetAction(
                    label = "Edit Routine",
                    icon = Icons.Filled.Edit,
                    onClick = onEditRoutine,
                ),
                HevySheetAction(
                    label = "Delete Routine",
                    icon = Icons.Filled.Delete,
                    destructive = true,
                    onClick = { showDeleteConfirm = true },
                ),
            ),
            onDismiss = { showMenuSheet = false },
        )
    }

    if (showPlateCalc) {
        PlateCalculatorDialog(
            initialWeightDisplay = if (weightUnit == WeightUnit.KG) 100.0 else 225.0,
            weightUnit = weightUnit,
            onDismiss = { showPlateCalc = false },
        )
    }

    if (showDeleteConfirm) {
        HevyConfirmDialog(
            message = "Are you sure you want to delete this routine?",
            confirmLabel = "Delete Routine",
            destructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDeleteRoutine()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@Composable
private fun RoutineDetailExerciseBlock(
    exercise: RoutineExercise,
    weightUnit: WeightUnit,
    onOpenExercise: () -> Unit,
) {
    val supersetColor = supersetAccentColor(exercise.supersetId)
    val isDuration = exercise.exerciseId.contains("warm_up") ||
        exercise.exerciseId.contains("plank") ||
        exercise.muscleGroup.equals("Cardio", ignoreCase = true)
    val showRange = exercise.useRepRange || exercise.sets.any { it.targetRepsMax > it.targetReps }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Exercise Title Row (tappable to inspect animated Exercise Detail)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenExercise)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("routine_detail_exercise_${exercise.exerciseId}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (supersetColor != null) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(38.dp)
                        .background(supersetColor, RoundedCornerShape(2.dp)),
                )
            }
            HevyExerciseAvatar(
                muscleGroup = exercise.muscleGroup,
                equipment = exercise.equipment,
                size = 42.dp,
                exerciseName = exercise.exerciseName,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                if (supersetColor != null) {
                    Text(
                        text = "Superset ${exercise.supersetId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = supersetColor,
                    )
                }
            }
        }

        // Rest Timer line
        if (exercise.restSeconds > 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Rest Timer: ${AnalyticsEngine.formatDuration(exercise.restSeconds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Pinned exercise notes (matching Hevy recording 00:14–00:30)
        if (exercise.notes.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.StickyNote2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(15.dp),
                )
                Text(
                    text = exercise.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "SET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(56.dp),
            )
            if (isDuration) {
                Text(
                    text = "TIME",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = weightUnit.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (showRange) "REP RANGE" else "REPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Alternating Set Rows
        var normalIdx = 0
        exercise.sets.forEachIndexed { rowIdx, set ->
            if (set.setTypeEnum == SetType.NORMAL) normalIdx++
            val badge = when (set.setTypeEnum) {
                SetType.NORMAL -> normalIdx.toString()
                SetType.WARMUP -> "W"
                SetType.FAILURE -> "F"
                SetType.DROP -> "D"
            }
            val badgeColor = when (set.setTypeEnum) {
                SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
                SetType.WARMUP -> WarmupAmber
                SetType.FAILURE -> FailureCrimson
                SetType.DROP -> DropSetViolet
            }
            val rowBg = if (rowIdx % 2 == 1) ObsidianRowAlt else Color.Transparent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg)
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(56.dp),
                )
                if (isDuration) {
                    Text(
                        text = AnalyticsEngine.formatTimerClock(set.targetReps.coerceAtLeast(30L)),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                } else {
                    val weightText = if (set.targetWeightKg > 0.0) {
                        AnalyticsEngine.formatNumber(AnalyticsEngine.kgToDisplay(set.targetWeightKg, weightUnit))
                    } else "-"
                    val repsText = if (showRange && set.targetRepsMax > set.targetReps) {
                        "${set.targetReps}-${set.targetRepsMax}"
                    } else if (set.targetReps > 0L) {
                        set.targetReps.toString()
                    } else "-"

                    Text(
                        text = weightText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = repsText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
