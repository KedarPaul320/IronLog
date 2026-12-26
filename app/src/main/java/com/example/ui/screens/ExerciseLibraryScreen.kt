package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyActionBottomSheet
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.HevyExerciseMotionPlayer
import com.example.ui.components.HevySheetAction
import com.example.ui.components.PlateCalculatorDialog
import com.example.ui.components.TrendLineChart
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.PrGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authentic Hevy Exercise Library matching recording 01:30–03:25:
 * Search bar + [All Equipment] / [All Muscles] bottom-sheet filters,
 * Popular Exercises + All Exercises sections, trailing (i) info button opening
 * the 3-tab Exercise Detail screen (Summary | History | How to).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    allExercises: List<ExerciseCatalogItem>,
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    pickerMode: Boolean,
    singleSelect: Boolean = false,
    onPickExercises: (List<ExerciseCatalogItem>) -> Unit = {},
    onCreateCustomExercise: (String, String, List<String>, String, ExerciseType, String, (ExerciseCatalogItem) -> Unit) -> Unit,
    onDeleteCustomExercise: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All Muscles") }
    var selectedEquipment by remember { mutableStateOf("All Equipment") }
    var showMuscleSheet by remember { mutableStateOf(false) }
    var showEquipmentSheet by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var inspectingExercise by remember { mutableStateOf<ExerciseCatalogItem?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    // Full-screen Create Exercise flow (matching Hevy recording 01:39–01:46)
    if (showCustomDialog) {
        CreateExerciseScreen(
            onBack = { showCustomDialog = false },
            onSave = { name, primaryMuscle, secondaryMuscles, equipment, type, instructions ->
                onCreateCustomExercise(name, primaryMuscle, secondaryMuscles, equipment, type, instructions) { created ->
                    if (pickerMode) {
                        if (singleSelect) {
                            onPickExercises(listOf(created))
                        } else {
                            selectedIds.add(created.id)
                        }
                    }
                }
                showCustomDialog = false
            },
        )
        return
    }

    // Full-screen Exercise Detail (recording 00:39–01:24)
    inspectingExercise?.let { ex ->
        ExerciseDetailScreen(
            exercise = ex,
            workouts = workouts,
            weightUnit = weightUnit,
            showAddButton = pickerMode,
            onAddExercise = {
                if (singleSelect) {
                    onPickExercises(listOf(ex))
                } else {
                    if (!selectedIds.contains(ex.id)) selectedIds.add(ex.id)
                }
                inspectingExercise = null
            },
            onDeleteCustom = if (ex.custom) {
                {
                    onDeleteCustomExercise(ex.id)
                    inspectingExercise = null
                }
            } else null,
            onBack = { inspectingExercise = null },
        )
        return
    }

    val isFiltered = searchQuery.isNotBlank() ||
        selectedMuscle != "All Muscles" ||
        selectedEquipment != "All Equipment"

    val filtered = remember(allExercises, searchQuery, selectedMuscle, selectedEquipment) {
        allExercises.filter { ex ->
            val matchesQuery = searchQuery.isBlank() ||
                ex.name.contains(searchQuery, ignoreCase = true) ||
                ex.muscleGroup.contains(searchQuery, ignoreCase = true) ||
                ex.equipment.contains(searchQuery, ignoreCase = true)
            val matchesMuscle = selectedMuscle == "All Muscles" ||
                ex.muscleGroup.equals(selectedMuscle, ignoreCase = true) ||
                (selectedMuscle == "Custom" && ex.custom)
            val matchesEquip = selectedEquipment == "All Equipment" ||
                ex.equipment.equals(selectedEquipment, ignoreCase = true)
            matchesQuery && matchesMuscle && matchesEquip
        }
    }

    val popularExercises = remember(filtered) {
        filtered.filter { it.id in ExerciseCatalog.popularExerciseIds }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (pickerMode) {
                            if (singleSelect) "Replace Exercise" else "Add Exercise"
                        } else "Exercises",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (pickerMode) {
                        TextButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("exercise_library_back"),
                        ) {
                            Text("Cancel", color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("exercise_library_back"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showCustomDialog = true },
                        modifier = Modifier.testTag("create_custom_exercise_button"),
                    ) {
                        Text(
                            text = "Create",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            if (pickerMode && !singleSelect && selectedIds.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = {
                            val chosen = selectedIds.mapNotNull { id ->
                                allExercises.firstOrNull { it.id == id }
                            }
                            onPickExercises(chosen)
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_pick_exercises_button"),
                    ) {
                        Text(
                            text = "Add ${selectedIds.size} exercise${if (selectedIds.size > 1) "s" else ""}",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
            ) {
                // Dark rounded Search Bar (matching recording 01:31)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .height(44.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search exercise",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("exercise_search_input"),
                            )
                        }
                    }
                }

                // 2-Column Filter Pills: [All Equipment] [All Muscles] (recording 01:31)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val equipActive = selectedEquipment != "All Equipment"
                    Surface(
                        color = if (equipActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .clickable { showEquipmentSheet = true },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = selectedEquipment,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (equipActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    val muscleActive = selectedMuscle != "All Muscles"
                    Surface(
                        color = if (muscleActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .clickable { showMuscleSheet = true },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = selectedMuscle,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (muscleActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Exercise List with Popular Exercises + All Exercises sections
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (!isFiltered && popularExercises.isNotEmpty()) {
                        item(key = "popular_header") {
                            Text(
                                text = "Popular Exercises",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                        items(popularExercises, key = { "pop_${it.id}" }) { item ->
                            HevyExerciseRow(
                                item = item,
                                selected = selectedIds.contains(item.id),
                                pickerMode = pickerMode,
                                onRowClick = {
                                    if (pickerMode) {
                                        if (singleSelect) onPickExercises(listOf(item))
                                        else if (selectedIds.contains(item.id)) selectedIds.remove(item.id)
                                        else selectedIds.add(item.id)
                                    } else {
                                        inspectingExercise = item
                                    }
                                },
                                onInfoClick = { inspectingExercise = item },
                            )
                        }
                    }

                    item(key = "all_header") {
                        Text(
                            text = if (isFiltered) "Results (${filtered.size})" else "All Exercises",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }

                    items(filtered, key = { "all_${it.id}" }) { item ->
                        HevyExerciseRow(
                            item = item,
                            selected = selectedIds.contains(item.id),
                            pickerMode = pickerMode,
                            onRowClick = {
                                if (pickerMode) {
                                    if (singleSelect) onPickExercises(listOf(item))
                                    else if (selectedIds.contains(item.id)) selectedIds.remove(item.id)
                                    else selectedIds.add(item.id)
                                } else {
                                    inspectingExercise = item
                                }
                            },
                            onInfoClick = { inspectingExercise = item },
                        )
                    }
                }
            }
        }
    }

    if (showEquipmentSheet) {
        HevyFilterOptionSheet(
            title = "Equipment",
            options = listOf("All Equipment") + ExerciseCatalog.equipmentTypes,
            selected = selectedEquipment,
            onSelect = {
                selectedEquipment = it
                showEquipmentSheet = false
            },
            onDismiss = { showEquipmentSheet = false },
        )
    }

    if (showMuscleSheet) {
        HevyFilterOptionSheet(
            title = "Muscle Group",
            options = listOf("All Muscles", "Custom") + ExerciseCatalog.muscleGroups,
            selected = selectedMuscle,
            onSelect = {
                selectedMuscle = it
                showMuscleSheet = false
            },
            onDismiss = { showMuscleSheet = false },
        )
    }
}

@Composable
private fun HevyExerciseRow(
    item: ExerciseCatalogItem,
    selected: Boolean,
    pickerMode: Boolean,
    onRowClick: () -> Unit,
    onInfoClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent)
                .clickable { onRowClick() }
                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(42.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
                )
            }
            HevyExerciseAvatar(
                muscleGroup = item.muscleGroup,
                equipment = item.equipment,
                size = 46.dp,
                highlighted = selected,
                exerciseName = item.name,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.custom) "${item.muscleGroup} · Custom" else item.muscleGroup,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (pickerMode) {
                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Exercise details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open exercise details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            modifier = Modifier.padding(start = 74.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HevyFilterOptionSheet(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LazyColumn {
                items(options) { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(opt) }
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(opt, style = MaterialTheme.typography.bodyLarge)
                        if (selected == opt) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-Screen Hevy Exercise Detail Screen matching recording 00:39–01:24:
 * - Full-width pure-white animated exercise demonstration video/stage with Pause/Play toggle
 * - Dynamic tabs: Summary | History | How to (duration) or Summary | History | How to | Leaderboard (strength)
 * - Clickable "How to log barbell exercises" tip row + Plate Calculator
 * - Personal Records table with ? definitions dialog
 * - Strength Level card with ? dialog and 4-tier Beginner/Intermediate/Advanced/Elite progress bar
 * - How to tab with numbered steps and persistent Pinned exercise notes
 * - Leaderboard tab with podium graphic and Invite a Friend share CTA
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: ExerciseCatalogItem,
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    showAddButton: Boolean = false,
    onAddExercise: () -> Unit = {},
    onDeleteCustom: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDuration = remember(exercise) {
        exercise.exerciseType == ExerciseType.DURATION ||
            exercise.id == "ex_warm_up" ||
            exercise.id.contains("plank") ||
            exercise.muscleGroup.equals("Cardio", ignoreCase = true)
    }
    val isBarbell = remember(exercise) {
        exercise.equipment.equals("Barbell", ignoreCase = true) ||
            exercise.name.contains("Barbell", ignoreCase = true)
    }
    val tabLabels = remember(isDuration) {
        if (isDuration) {
            listOf("Summary", "History", "How to")
        } else {
            listOf("Summary", "History", "How to", "Leaderboard")
        }
    }

    var selectedTab by remember(exercise.id) { mutableStateOf(0) }
    var selectedChartMetric by remember(exercise.id) { mutableStateOf(0) }
    var showPrHelpDialog by remember { mutableStateOf(false) }
    var showStrengthLevelHelp by remember { mutableStateOf(false) }
    var showBarbellTipDialog by remember { mutableStateOf(false) }
    var showPlateCalc by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showPinnedNoteDialog by remember { mutableStateOf(false) }

    val notePrefs = remember(context) {
        context.getSharedPreferences("ironlog_pinned_exercise_notes", Context.MODE_PRIVATE)
    }
    var pinnedNote by remember(exercise.id) {
        mutableStateOf(notePrefs.getString(exercise.id, "") ?: "")
    }

    val records = remember(exercise.id, workouts) {
        AnalyticsEngine.computeExerciseRecords(exercise.id, workouts)
    }
    val progression = remember(exercise.id, workouts) {
        AnalyticsEngine.computeExerciseProgression(exercise.id, workouts)
    }
    val historyEntries = remember(exercise.id, workouts) {
        workouts.mapNotNull { wk ->
            val matched = wk.exercises.firstOrNull {
                it.exerciseId == exercise.id || it.exerciseName.equals(exercise.name, ignoreCase = true)
            } ?: return@mapNotNull null
            wk to matched
        }.sortedByDescending { it.first.startedAtEpochMs }
    }

    val durationStats = remember(historyEntries) {
        val chronological = historyEntries.sortedBy { it.first.startedAtEpochMs }
        var bestSetSec = 0L
        val bestPoints = mutableListOf<Pair<Long, Double>>()
        val totalPoints = mutableListOf<Pair<Long, Double>>()
        chronological.forEach { (wk, ex) ->
            val completedSecs = ex.sets.filter { it.completed }.map { it.reps.coerceAtLeast(0L) }
            if (completedSecs.isNotEmpty()) {
                val maxSet = completedSecs.maxOrNull() ?: 0L
                val sumSet = completedSecs.sum()
                if (maxSet > bestSetSec) bestSetSec = maxSet
                bestPoints.add(wk.startedAtEpochMs to maxSet.toDouble())
                totalPoints.add(wk.startedAtEpochMs to sumSet.toDouble())
            }
        }
        Triple(bestSetSec, bestPoints, totalPoints)
    }

    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.US) }
    val fullDateFmt = remember { SimpleDateFormat("EEE, MMM d yyyy", Locale.US) }

    val shareExercise = {
        val summaryLine = if (isDuration) {
            val best = durationStats.first
            if (best > 0L) "Best Time: ${AnalyticsEngine.formatTimerClock(best)}" else "Track this exercise in IronLog"
        } else {
            if (records.bestOneRmKg > 0.0) {
                "Heaviest: ${AnalyticsEngine.formatWeight(records.heavierWeightKg, weightUnit)} · Est. 1RM: ${AnalyticsEngine.formatWeight(records.bestOneRmKg, weightUnit)}"
            } else {
                "Primary: ${exercise.muscleGroup} · Equipment: ${exercise.equipment}"
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, exercise.name)
            putExtra(Intent.EXTRA_TEXT, "${exercise.name}\n$summaryLine\n\nLogged with IronLog")
        }
        context.startActivity(Intent.createChooser(intent, "Share Exercise"))
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("exercise_detail_back"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = shareExercise,
                            modifier = Modifier.testTag("exercise_detail_share"),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share exercise")
                        }
                        IconButton(
                            onClick = { showMoreSheet = true },
                            modifier = Modifier.testTag("exercise_detail_more"),
                        ) {
                            Icon(Icons.Filled.MoreHoriz, contentDescription = "Exercise options")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )

                val safeTabIndex = selectedTab.coerceIn(0, tabLabels.lastIndex)
                TabRow(
                    selectedTabIndex = safeTabIndex,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    divider = {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    },
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[safeTabIndex]),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                ) {
                    tabLabels.forEachIndexed { idx, label ->
                        Tab(
                            selected = safeTabIndex == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (safeTabIndex == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (safeTabIndex == idx) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            },
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (showAddButton) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = onAddExercise,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("exercise_detail_add_button"),
                    ) {
                        Text("Add exercise", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (selectedTab.coerceIn(0, tabLabels.lastIndex)) {
                0 -> {
                    // SUMMARY TAB (recording 00:39–00:57, 01:08–01:20)
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                    ) {
                        // Edge-to-edge animated white exercise demo stage
                        item(key = "animated_demo") {
                            HevyExerciseMotionPlayer(
                                exerciseName = exercise.name,
                                muscleGroup = exercise.muscleGroup,
                                equipment = exercise.equipment,
                                height = 228.dp,
                            )
                        }

                        // Exercise Name + Primary / Secondary + Barbell Logging Tip
                        item(key = "exercise_meta") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Primary: ${exercise.muscleGroup}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (exercise.secondaryMuscles.isNotEmpty()) {
                                    Text(
                                        text = "Secondary: ${exercise.secondaryMuscles.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (isBarbell) {
                                    Row(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .minimumInteractiveComponentSize()
                                            .clickable { showBarbellTipDialog = true }
                                            .padding(vertical = 4.dp)
                                            .testTag("barbell_logging_tip_row"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lightbulb,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "How to log barbell exercises",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "meta_divider") {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                modifier = Modifier.padding(bottom = 14.dp),
                            )
                        }

                        // Chart Card + Metric Pills
                        item(key = "progress_chart") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                val metricLabels = if (isDuration) {
                                    listOf("Best Time", "Total Time")
                                } else {
                                    listOf("Heaviest Weight", "One Rep Max", "Best Set Volume")
                                }
                                val activeMetric = selectedChartMetric.coerceIn(0, metricLabels.lastIndex)

                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    val chartPoints: List<Pair<String, Double>> = if (isDuration) {
                                        val src = if (activeMetric == 0) durationStats.second else durationStats.third
                                        src.map { (epoch, secs) -> dateFmt.format(Date(epoch)) to (secs / 60.0) }
                                    } else {
                                        progression.map { pt ->
                                            val y = when (activeMetric) {
                                                0 -> AnalyticsEngine.kgToDisplay(pt.maxWeightKg, weightUnit)
                                                1 -> AnalyticsEngine.kgToDisplay(pt.bestOneRmKg, weightUnit)
                                                else -> AnalyticsEngine.kgToDisplay(pt.sessionVolumeKg, weightUnit)
                                            }
                                            dateFmt.format(Date(pt.epochMs)) to y
                                        }
                                    }

                                    if (chartPoints.isEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 34.dp),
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
                                            TrendLineChart(points = chartPoints)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    metricLabels.forEachIndexed { idx, label ->
                                        val active = activeMetric == idx
                                        Surface(
                                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { selectedChartMetric = idx },
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Personal Records Table (recording 00:40, 01:09, 01:18)
                        item(key = "pr_table") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = PrGold,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Personal Records",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    IconButton(
                                        onClick = { showPrHelpDialog = true },
                                        modifier = Modifier.testTag("pr_definitions_help_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.HelpOutline,
                                            contentDescription = "PR definitions",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                        if (isDuration) {
                                            PrTableRow(
                                                label = "Best Time",
                                                value = if (durationStats.first > 0L) {
                                                    AnalyticsEngine.formatTimerClock(durationStats.first)
                                                } else "-",
                                            )
                                        } else {
                                            PrTableRow(
                                                label = "Heaviest Weight",
                                                value = if (records.heavierWeightKg > 0) AnalyticsEngine.formatWeight(records.heavierWeightKg, weightUnit) else "-",
                                            )
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            PrTableRow(
                                                label = "Best 1RM",
                                                value = if (records.bestOneRmKg > 0) AnalyticsEngine.formatWeight(records.bestOneRmKg, weightUnit) else "-",
                                            )
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            PrTableRow(
                                                label = "Best Set Volume",
                                                value = if (records.bestSetVolumeKg > 0) AnalyticsEngine.formatVolume(records.bestSetVolumeKg, weightUnit) else "-",
                                            )
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            PrTableRow(
                                                label = "Best Session Volume",
                                                value = if (records.bestSessionVolumeKg > 0) AnalyticsEngine.formatVolume(records.bestSessionVolumeKg, weightUnit) else "-",
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Strength Level Card (recording 01:11–01:15)
                        if (!isDuration) {
                            item(key = "strength_level") {
                                StrengthLevelSection(
                                    exercise = exercise,
                                    bestOneRmKg = records.bestOneRmKg,
                                    weightUnit = weightUnit,
                                    onHelpClick = { showStrengthLevelHelp = true },
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // HISTORY TAB (recording 00:45, 00:58)
                    if (historyEntries.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "No exercise history",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "When you log a workout with this exercise, your history will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(historyEntries, key = { it.first.id }) { (wk, loggedEx) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(wk.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = fullDateFmt.format(Date(wk.startedAtEpochMs)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        loggedEx.sets.filter { it.completed }.forEachIndexed { idx, s ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "Set ${idx + 1}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = if (isDuration) {
                                                        AnalyticsEngine.formatTimerClock(s.reps.coerceAtLeast(0L))
                                                    } else {
                                                        "${AnalyticsEngine.formatWeight(s.weightKg, weightUnit)} × ${s.reps}"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // HOW TO TAB (recording 00:47, 00:59–01:01)
                    val formattedSteps = remember(exercise) { buildNumberedHowToSteps(exercise) }
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                    ) {
                        item(key = "howto_animated_demo") {
                            HevyExerciseMotionPlayer(
                                exerciseName = exercise.name,
                                muscleGroup = exercise.muscleGroup,
                                equipment = exercise.equipment,
                                height = 228.dp,
                            )
                        }

                        item(key = "howto_steps") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                formattedSteps.forEachIndexed { index, stepText ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "${index + 1}.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = stepText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        // Pinned exercise notes section (recording 00:47, 00:59)
                        item(key = "pinned_notes_section") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Pinned exercise notes",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    TextButton(
                                        onClick = { showPinnedNoteDialog = true },
                                        modifier = Modifier.testTag("pinned_note_add_button"),
                                    ) {
                                        Text(
                                            text = if (pinnedNote.isBlank()) "Add Note" else "Edit Note",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showPinnedNoteDialog = true },
                                ) {
                                    if (pinnedNote.isBlank()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 24.dp, horizontal = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.StickyNote2,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(28.dp),
                                            )
                                            Text(
                                                text = "Pin form cues, seat height, or grip width for this exercise.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.StickyNote2,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = pinnedNote,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // LEADERBOARD TAB (recording 01:02–01:04)
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item(key = "podium_hero") {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                LeaderboardPodiumAvatar(rank = 2, sizeDp = 58, accent = Color(0xFF94A3B8))
                                LeaderboardPodiumAvatar(rank = 1, sizeDp = 76, accent = PrGold)
                                LeaderboardPodiumAvatar(rank = 3, sizeDp = 54, accent = Color(0xFFB45309))
                            }
                        }

                        item(key = "podium_copy") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Compete with your friends",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Share your ${exercise.name} personal records and challenge friends to beat your best lift.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        item(key = "invite_cta") {
                            Button(
                                onClick = shareExercise,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("leaderboard_invite_friend_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Invite a Friend", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        item(key = "your_best_card") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "Your Personal Best",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "#1",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                            Text(
                                                text = "You",
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                        Text(
                                            text = if (records.bestOneRmKg > 0.0) {
                                                "${AnalyticsEngine.formatWeight(records.bestOneRmKg, weightUnit)} 1RM"
                                            } else "No lifts yet",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (records.bestOneRmKg > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // More options sheet
    if (showMoreSheet) {
        val actions = buildList {
            if (!isDuration) {
                add(
                    HevySheetAction(
                        label = "Barbell Plate Calculator",
                        icon = Icons.Filled.Calculate,
                        onClick = { showPlateCalc = true },
                    )
                )
            }
            add(
                HevySheetAction(
                    label = "Share Exercise",
                    icon = Icons.Filled.Share,
                    onClick = shareExercise,
                )
            )
            if (onDeleteCustom != null) {
                add(
                    HevySheetAction(
                        label = "Delete Custom Exercise",
                        icon = Icons.Filled.Delete,
                        destructive = true,
                        onClick = onDeleteCustom,
                    )
                )
            }
        }
        HevyActionBottomSheet(
            title = exercise.name,
            actions = actions,
            onDismiss = { showMoreSheet = false },
        )
    }

    // PR Definitions Dialog (recording 01:18)
    if (showPrHelpDialog) {
        Dialog(onDismissRequest = { showPrHelpDialog = false }) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (isDuration) {
                        PrHelpItem("Best Time", "The longest single set duration you've completed for this exercise.")
                    } else {
                        PrHelpItem("Heaviest Weight", "The heaviest weight you've ever lifted.")
                        PrHelpItem("Best 1RM", "1RM (One Rep Max) uses reps and weight from a set to estimate the max weight you could lift for a single rep.")
                        PrHelpItem("Best Set Volume", "The set in which you lifted the most volume (weight x reps).")
                        PrHelpItem("Best Session Volume", "Max Session Volume is the session you lifted the most weight in total over all your sets in this exercise.")
                    }
                    Button(
                        onClick = { showPrHelpDialog = false },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    ) {
                        Text("Ok", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Strength Level Help Dialog (exact copy from recording 01:14–01:15)
    if (showStrengthLevelHelp) {
        Dialog(onDismissRequest = { showStrengthLevelHelp = false }) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text(
                        text = "Strength Level measures your strength in this exercise compared to lifters in the same age, weight, and sex group as you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = { showStrengthLevelHelp = false },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    ) {
                        Text("Ok", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // How to log barbell exercises dialog (recording 00:54)
    if (showBarbellTipDialog) {
        Dialog(onDismissRequest = { showBarbellTipDialog = false }) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = "How to log barbell exercises",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Always log the total weight lifted: the barbell itself (standard Olympic bar is 20 kg / 45 lbs) plus the plates loaded on both sides.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = {
                            showBarbellTipDialog = false
                            showPlateCalc = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    ) {
                        Text("Open Plate Calculator", fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = { showBarbellTipDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Got it", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showPlateCalc) {
        val defaultW = if (records.heavierWeightKg > 0.0) {
            AnalyticsEngine.kgToDisplay(records.heavierWeightKg, weightUnit)
        } else if (weightUnit == WeightUnit.KG) 60.0 else 135.0
        PlateCalculatorDialog(
            initialWeightDisplay = defaultW,
            weightUnit = weightUnit,
            onDismiss = { showPlateCalc = false },
        )
    }

    // Pinned Exercise Note Editor Dialog
    if (showPinnedNoteDialog) {
        var draftNote by remember(pinnedNote) { mutableStateOf(pinnedNote) }
        AlertDialog(
            onDismissRequest = { showPinnedNoteDialog = false },
            title = { Text("Pinned Exercise Note") },
            text = {
                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it.take(400) },
                    placeholder = { Text("e.g. Seat position 4, pause 1s at bottom") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = draftNote.trim()
                        pinnedNote = cleaned
                        notePrefs.edit().putString(exercise.id, cleaned).apply()
                        showPinnedNoteDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinnedNoteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun StrengthLevelSection(
    exercise: ExerciseCatalogItem,
    bestOneRmKg: Double,
    weightUnit: WeightUnit,
    onHelpClick: () -> Unit,
) {
    // Reference 1RM thresholds (kg) scaled cleanly by lift category
    val lowerName = exercise.name.lowercase()
    val thresholds = remember(lowerName, exercise.muscleGroup) {
        when {
            lowerName.contains("deadlift") -> listOf(80.0, 125.0, 175.0, 225.0)
            lowerName.contains("squat") || lowerName.contains("leg press") -> listOf(65.0, 105.0, 145.0, 190.0)
            lowerName.contains("bench") || lowerName.contains("chest press") -> listOf(50.0, 80.0, 110.0, 145.0)
            lowerName.contains("row") || lowerName.contains("pulldown") -> listOf(45.0, 70.0, 95.0, 125.0)
            lowerName.contains("overhead") || lowerName.contains("shoulder press") -> listOf(32.5, 52.5, 72.5, 95.0)
            else -> listOf(20.0, 35.0, 55.0, 75.0)
        }
    }
    val levelIndex = when {
        bestOneRmKg <= 0.0 -> -1
        bestOneRmKg < thresholds[1] -> 0
        bestOneRmKg < thresholds[2] -> 1
        bestOneRmKg < thresholds[3] -> 2
        else -> 3
    }
    val tierLabels = listOf("Beginner", "Intermediate", "Advanced", "Elite")
    val levelLabel = if (levelIndex in tierLabels.indices) tierLabels[levelIndex] else "-"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Strength Level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(
                onClick = onHelpClick,
                modifier = Modifier.testTag("strength_level_help_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = "About Strength Level",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Best 1RM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (bestOneRmKg > 0.0) AnalyticsEngine.formatWeight(bestOneRmKg, weightUnit) else "-",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Level",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = levelLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (levelIndex >= 0) HevyBlue else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // 4-Tier Beginner / Intermediate / Advanced / Elite track
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tierLabels.forEachIndexed { idx, tier ->
                        val active = idx <= levelIndex
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (active) HevyBlue else MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                            )
                            Text(
                                text = tier,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == levelIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (idx == levelIndex) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardPodiumAvatar(
    rank: Int,
    sizeDp: Int,
    accent: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                border = BorderStroke(2.dp, accent),
                modifier = Modifier.size(sizeDp.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size((sizeDp * 0.52f).dp),
                    )
                }
            }
            Surface(
                color = accent,
                shape = CircleShape,
                modifier = Modifier.size(22.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$rank",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private fun buildNumberedHowToSteps(exercise: ExerciseCatalogItem): List<String> {
    val rawLines = exercise.instructions
        .split("\n")
        .map { it.trim().replace(Regex("^\\d+[.)]\\s*"), "") }
        .filter { it.isNotEmpty() }
    if (rawLines.size >= 3) return rawLines

    val lower = exercise.name.lowercase()
    return when {
        lower.contains("bench press") -> listOf(
            "Lie flat on a bench with your eyes positioned directly underneath the barbell and feet planted firmly on the floor.",
            "Retract and depress your shoulder blades into the bench to create a stable upper-back arch.",
            "Grip the bar slightly wider than shoulder-width with wrists stacked directly over your forearms.",
            "Unrack the bar and hold it steadily over your mid-chest with arms locked out.",
            "Take a deep breath, brace your core, and lower the bar under control to your lower chest with elbows tucked ~45°.",
            "Pause briefly as the bar lightly touches your chest without bouncing.",
            "Drive through your feet and press the bar smoothly back up to full lockout, exhaling near the top.",
        )
        lower.contains("warm up") -> listOf(
            "Stand tall with feet shoulder-width apart and relax your neck and shoulders.",
            "Begin with gentle arm circles and shoulder rolls for 30–60 seconds to lubricate the joints.",
            "Progress to dynamic torso rotations, leg swings, and bodyweight squats to raise core body temperature.",
            "Keep breathing rhythmically and gradually increase range of motion without straining.",
            "Finish with 1–2 light rehearsal sets of your first working exercise before loading working weight.",
        )
        lower.contains("squat") -> listOf(
            "Set the barbell at mid-chest height in the rack and step underneath, resting it across your upper traps.",
            "Brace your core, unrack cleanly, and take two controlled steps back with feet shoulder-width apart.",
            "Point your toes slightly outward and keep your chest proud with a neutral spine.",
            "Inhale deeply and break at both hips and knees simultaneously, tracking knees over toes.",
            "Descend until your hip crease passes parallel while keeping your whole foot planted.",
            "Drive powerfully through the mid-foot to stand back upright and exhale near lockout.",
        )
        lower.contains("deadlift") -> listOf(
            "Stand with feet hip-width apart and the barbell positioned over the middle of your foot.",
            "Hinge at the hips and grip the bar just outside your shins with arms completely straight.",
            "Pull your lats down and lift your chest to pull the slack out of the barbell before lifting.",
            "Brace your core tightly and push the floor away with your legs as the bar glides up your shins.",
            "Once the bar clears your knees, drive your hips forward to lock out tall without hyperextending.",
            "Reverse the movement by hinging the hips back first and lowering the bar cleanly to the floor.",
        )
        else -> {
            val base = rawLines.ifEmpty {
                listOf("Set up with a stable base, neutral spine, and full control of the ${exercise.equipment.lowercase()}.")
            }
            base + listOf(
                "Brace your core and initiate the movement smoothly while targeting your ${exercise.muscleGroup.lowercase()}.",
                "Move through a full, controlled range of motion and pause briefly at peak contraction.",
                "Lower the resistance slowly on the eccentric phase to maximize muscle tension.",
                "Maintain steady breathing and consistent technique across every repetition.",
            )
        }
    }
}

@Composable
private fun PrTableRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PrHelpItem(title: String, body: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
