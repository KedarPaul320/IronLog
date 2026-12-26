package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.ui.components.HevyBodyHeatmap
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.TrendLineChart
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

    // Full-screen 3-tab Exercise Detail (recording 03:07–03:24)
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

    if (showCustomDialog) {
        CreateCustomExerciseDialog(
            onDismiss = { showCustomDialog = false },
            onCreate = { name, muscle, equipment, type, instructions ->
                onCreateCustomExercise(name, muscle, emptyList(), equipment, type, instructions) { created ->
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
 * Full-Screen 3-Tab Hevy Exercise Detail Screen (Summary | History | How to)
 * matching recording 03:07–03:24.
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

    var selectedTab by remember { mutableStateOf(0) } // 0=Summary, 1=History, 2=How to
    var selectedChartMetric by remember { mutableStateOf(0) } // 0=Heaviest Weight, 1=One Rep Max, 2=Best Set Volume
    var showPrHelpDialog by remember { mutableStateOf(false) }

    val records = remember(exercise.id, workouts) {
        AnalyticsEngine.computeExerciseRecords(exercise.id, workouts)
    }
    val progression = remember(exercise.id, workouts) {
        AnalyticsEngine.computeExerciseProgression(exercise.id, workouts)
    }
    val historyEntries = remember(exercise.id, workouts) {
        workouts.mapNotNull { wk ->
            val matched = wk.exercises.firstOrNull { it.exerciseId == exercise.id } ?: return@mapNotNull null
            wk to matched
        }.sortedByDescending { it.first.startedAtEpochMs }
    }
    val muscleMap = remember(exercise) {
        buildMap {
            put(exercise.muscleGroup.lowercase(), 1.0f)
            exercise.secondaryMuscles.forEach { put(it.lowercase(), 0.5f) }
        }
    }
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.US) }
    val fullDateFmt = remember { SimpleDateFormat("EEE, MMM d yyyy", Locale.US) }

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
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (onDeleteCustom != null) {
                            IconButton(onClick = onDeleteCustom) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete custom exercise", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )

                // 3 Hevy Tabs: Summary | History | How to
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                ) {
                    listOf("Summary", "History", "How to").forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    color = if (selectedTab == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal,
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
                            .height(48.dp),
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
            when (selectedTab) {
                0 -> {
                    // SUMMARY TAB (recording 03:07–03:22)
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "muscle_diagram") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                HevyBodyHeatmap(
                                    muscleIntensity = muscleMap,
                                    height = 175.dp,
                                    modifier = Modifier.padding(vertical = 12.dp),
                                )
                            }
                        }

                        item(key = "exercise_meta") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                HevyExerciseAvatar(
                                    muscleGroup = exercise.muscleGroup,
                                    equipment = exercise.equipment,
                                    size = 56.dp,
                                    exerciseName = exercise.name,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = exercise.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Primary: ${exercise.muscleGroup}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (exercise.secondaryMuscles.isNotEmpty()) {
                                        Text(
                                            text = "Secondary: ${exercise.secondaryMuscles.joinToString()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        // Chart Card + 3 Blue Pills (Heaviest Weight | One Rep Max | Best Set Volume)
                        item(key = "progress_chart") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    if (progression.isEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 32.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(Icons.Filled.BarChart, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                                            Text("No data yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    } else {
                                        val pts = progression.map { pt ->
                                            val y = when (selectedChartMetric) {
                                                0 -> AnalyticsEngine.kgToDisplay(pt.maxWeightKg, weightUnit)
                                                1 -> AnalyticsEngine.kgToDisplay(pt.bestOneRmKg, weightUnit)
                                                else -> AnalyticsEngine.kgToDisplay(pt.sessionVolumeKg, weightUnit)
                                            }
                                            dateFmt.format(Date(pt.epochMs)) to y
                                        }
                                        Box(modifier = Modifier.padding(14.dp)) {
                                            TrendLineChart(points = pts)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf("Heaviest Weight", "One Rep Max", "Best Set Volume").forEachIndexed { idx, label ->
                                        val active = selectedChartMetric == idx
                                        Surface(
                                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier.clickable { selectedChartMetric = idx },
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Personal Records Table (recording 03:08 & 03:21)
                        item(key = "pr_table") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Personal Records", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { showPrHelpDialog = true }) {
                                        Icon(Icons.Outlined.HelpOutline, contentDescription = "PR definitions", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(vertical = 8.dp),
                                        ) {
                                            Icon(Icons.Filled.EmojiEvents, null, tint = PrGold, modifier = Modifier.size(16.dp))
                                            Text("All time", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        PrTableRow("Heaviest Weight", if (records.heavierWeightKg > 0) AnalyticsEngine.formatWeight(records.heavierWeightKg, weightUnit) else "-")
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        PrTableRow("Best 1RM", if (records.bestOneRmKg > 0) AnalyticsEngine.formatWeight(records.bestOneRmKg, weightUnit) else "-")
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        PrTableRow("Best Set Volume", if (records.bestSetVolumeKg > 0) AnalyticsEngine.formatVolume(records.bestSetVolumeKg, weightUnit) else "-")
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        PrTableRow("Best Session Volume", if (records.bestSessionVolumeKg > 0) AnalyticsEngine.formatVolume(records.bestSessionVolumeKg, weightUnit) else "-")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // HISTORY TAB (recording 03:15)
                    if (historyEntries.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No exercise history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                                                Text("Set ${idx + 1}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = "${AnalyticsEngine.formatWeight(s.weightKg, weightUnit)} × ${s.reps}",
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

                else -> {
                    // HOW TO TAB (recording 03:12)
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "howto_visual") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    HevyExerciseAvatar(
                                        muscleGroup = exercise.muscleGroup,
                                        equipment = exercise.equipment,
                                        size = 112.dp,
                                        exerciseName = exercise.name,
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        HevyBodyHeatmap(
                                            muscleIntensity = muscleMap,
                                            height = 160.dp,
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "howto_steps") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(exercise.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                val steps = exercise.instructions
                                    .split("\n")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                if (steps.isEmpty()) {
                                    Text(
                                        text = "Focus on controlled eccentric tempo, full range of motion, and consistent progressive overload.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    steps.forEach { line ->
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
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

    // PR Definitions Dialog (exact Hevy copy from recording 03:21)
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
                    PrHelpItem("Heaviest Weight", "The heaviest weight you've ever lifted.")
                    PrHelpItem("Best 1RM", "1RM (One Rep Max) uses reps and weight from a set to estimate the max weight you could lift for a single rep.")
                    PrHelpItem("Best Set Volume", "The set in which you lifted the most volume (weight x reps).")
                    PrHelpItem("Best Session Volume", "Max Session Volume is the session you lifted the most weight in total over all your sets in this exercise.")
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

@Composable
private fun CreateCustomExerciseDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, ExerciseType, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("Chest") }
    var equipment by remember { mutableStateOf("Barbell") }
    var exerciseType by remember { mutableStateOf(ExerciseType.WEIGHT_REPS) }
    var instructions by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Unlimited custom exercises unlocked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Exercise Name") },
                    placeholder = { Text("e.g. Weighted Ring Dip") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Primary Muscle", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExerciseCatalog.muscleGroups.forEach { m ->
                        FilterChip(
                            selected = muscle == m,
                            onClick = { muscle = m },
                            label = { Text(m) },
                        )
                    }
                }
                Text("Equipment", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExerciseCatalog.equipmentTypes.forEach { eq ->
                        FilterChip(
                            selected = equipment == eq,
                            onClick = { equipment = eq },
                            label = { Text(eq) },
                        )
                    }
                }
                Text("Tracking Type", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExerciseType.entries.forEach { t ->
                        FilterChip(
                            selected = exerciseType == t,
                            onClick = { exerciseType = t },
                            label = { Text(t.displayName) },
                        )
                    }
                }
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it.take(500) },
                    label = { Text("Form Cues / Steps (optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.trim(), muscle, equipment, exerciseType, instructions.trim()) },
                enabled = name.trim().isNotEmpty(),
            ) {
                Text("Save Exercise")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
