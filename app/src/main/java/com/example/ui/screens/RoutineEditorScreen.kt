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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.RoutineFolder
import com.example.data.model.RoutineSet
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyActionBottomSheet
import com.example.ui.components.HevyConfirmDialog
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.HevyIcons
import com.example.ui.components.HevyManageSetsBottomSheet
import com.example.ui.components.HevyRepetitionOptionsBottomSheet
import com.example.ui.components.HevyRestTimerBottomSheet
import com.example.ui.components.HevySetTypeBottomSheet
import com.example.ui.components.HevySheetAction
import com.example.ui.components.ManageSetRowUi
import com.example.ui.components.PlateCalculatorDialog
import com.example.ui.components.SupersetPickerDialog
import com.example.ui.components.WarmUpCalculatorDialog
import com.example.ui.components.supersetAccentColor
import com.example.ui.theme.DropSetViolet
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.ObsidianRowAlt
import com.example.ui.theme.WarmupAmber
import java.util.UUID

private data class EditableRoutineSet(
    val uid: String = UUID.randomUUID().toString(),
    val setType: SetType = SetType.NORMAL,
    val weightText: String = "",
    val repsMinText: String = "8",
    val repsMaxText: String = "12",
    val targetRpe: Double = 0.0,
)

private data class EditableRoutineExercise(
    val uid: String = UUID.randomUUID().toString(),
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val notes: String = "",
    val restSeconds: Long = 90L,
    val supersetId: String = "",
    val useRepRange: Boolean = true,
    val sets: List<EditableRoutineSet> = emptyList(),
)

private fun RoutineExercise.toEditable(weightUnit: WeightUnit): EditableRoutineExercise {
    val isDuration = exerciseId == "ex_warm_up" ||
        exerciseId.contains("plank") ||
        muscleGroup.equals("Cardio", ignoreCase = true)
    val inferredRange = !isDuration && (useRepRange || sets.any { it.targetRepsMax > it.targetReps })
    return EditableRoutineExercise(
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        muscleGroup = muscleGroup,
        equipment = equipment,
        notes = notes,
        restSeconds = restSeconds,
        supersetId = supersetId,
        useRepRange = inferredRange,
        sets = sets.map { s ->
            EditableRoutineSet(
                setType = s.setTypeEnum,
                weightText = if (s.targetWeightKg > 0.0) {
                    AnalyticsEngine.formatNumber(AnalyticsEngine.kgToDisplay(s.targetWeightKg, weightUnit))
                } else "",
                repsMinText = if (s.targetReps > 0L) s.targetReps.toString() else "",
                repsMaxText = if (s.targetRepsMax > 0L) s.targetRepsMax.toString() else "",
                targetRpe = s.targetRpe,
            )
        }.ifEmpty {
            listOf(
                EditableRoutineSet(
                    setType = SetType.NORMAL,
                    weightText = "",
                    repsMinText = if (isDuration) "300" else "8",
                    repsMaxText = if (isDuration) "" else "12",
                )
            )
        },
    )
}

private fun EditableRoutineExercise.toRoutineExercise(weightUnit: WeightUnit): RoutineExercise =
    RoutineExercise(
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        muscleGroup = muscleGroup,
        equipment = equipment,
        notes = notes.trim(),
        restSeconds = restSeconds,
        supersetId = supersetId,
        useRepRange = useRepRange,
        sets = sets.map { s ->
            val displayWeight = s.weightText.toDoubleOrNull() ?: 0.0
            val repsMin = s.repsMinText.toLongOrNull() ?: 0L
            val repsMax = if (useRepRange) (s.repsMaxText.toLongOrNull() ?: 0L) else 0L
            RoutineSet(
                setType = s.setType.name,
                targetWeightKg = AnalyticsEngine.displayToKg(displayWeight, weightUnit),
                targetReps = repsMin,
                targetRepsMax = repsMax,
                targetRpe = s.targetRpe,
            )
        },
    )

/**
 * Authentic Hevy Edit / Create Routine Screen matching recording 00:34–01:50:
 * - Cancel / Edit Routine / Update top bar
 * - Borderless title with clear X
 * - Reliable direct weight (KG/LBS), Reps, and Rep Range (min to max) inputs
 * - Tappable Rep Range / Reps header opening "Repetition Options" sheet
 * - Tappable Set Type badges (W / 1 / F / D) opening "Select Set Type" sheet
 * - Vertical 3-dot exercise menu with Add Set, Modify Sets, Repetition Options,
 *   Barbell Plate Calculator, Warm-Up Calculator, Reorder, Replace, Superset, and Remove
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    initialRoutine: Routine,
    folders: List<RoutineFolder>,
    allExercises: List<ExerciseCatalogItem>,
    weightUnit: WeightUnit,
    defaultRestSeconds: Int,
    onSave: (Routine) -> Unit,
    onCreateCustomExercise: (String, String, List<String>, String, ExerciseType, String, (ExerciseCatalogItem) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val isEditing = initialRoutine.id.isNotBlank()
    var title by remember(initialRoutine.id) { mutableStateOf(initialRoutine.title) }
    var folderId by remember(initialRoutine.id) { mutableStateOf(initialRoutine.folderId) }
    var exercises by remember(initialRoutine.id, weightUnit) {
        mutableStateOf(initialRoutine.exercises.map { it.toEditable(weightUnit) })
    }
    val expandedNoteUids = remember { mutableStateMapOf<String, Boolean>() }

    var showExercisePicker by remember { mutableStateOf(false) }
    var replacingExerciseUid by remember { mutableStateOf<String?>(null) }
    var showReorderScreen by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }

    var exerciseMenuUid by remember { mutableStateOf<String?>(null) }
    var manageSetsUid by remember { mutableStateOf<String?>(null) }
    var restTimerTargetUid by remember { mutableStateOf<String?>(null) }
    var repOptionTargetUid by remember { mutableStateOf<String?>(null) }
    var setTypeTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var supersetTargetUid by remember { mutableStateOf<String?>(null) }
    var plateCalcWeight by remember { mutableStateOf<Double?>(null) }
    var warmUpTarget by remember { mutableStateOf<Pair<String, Double>?>(null) }

    val hasUnsavedChanges = remember(title, folderId, exercises, initialRoutine) {
        title != initialRoutine.title ||
            folderId != initialRoutine.folderId ||
            exercises.size != initialRoutine.exercises.size ||
            exercises.zip(initialRoutine.exercises).any { (ed, orig) ->
                ed.exerciseId != orig.exerciseId ||
                    ed.notes.trim() != orig.notes.trim() ||
                    ed.restSeconds != orig.restSeconds ||
                    ed.supersetId != orig.supersetId ||
                    ed.sets.size != orig.sets.size
            }
    }

    val handleCancel: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardConfirm = true
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleCancel)

    fun updateExercise(uid: String, transform: (EditableRoutineExercise) -> EditableRoutineExercise) {
        exercises = exercises.map { if (it.uid == uid) transform(it) else it }
    }

    if (showReorderScreen) {
        ReorderExercisesScreen(
            exercises = exercises,
            onMoveUp = { idx ->
                if (idx > 0) {
                    val list = exercises.toMutableList()
                    val item = list.removeAt(idx)
                    list.add(idx - 1, item)
                    exercises = list
                }
            },
            onMoveDown = { idx ->
                if (idx < exercises.lastIndex) {
                    val list = exercises.toMutableList()
                    val item = list.removeAt(idx)
                    list.add(idx + 1, item)
                    exercises = list
                }
            },
            onRemove = { idx ->
                exercises = exercises.toMutableList().also { it.removeAt(idx) }
            },
            onDone = { showReorderScreen = false },
        )
        return
    }

    if (showExercisePicker || replacingExerciseUid != null) {
        val replacingUid = replacingExerciseUid
        ExerciseLibraryScreen(
            allExercises = allExercises,
            workouts = emptyList(),
            weightUnit = weightUnit,
            pickerMode = true,
            singleSelect = replacingUid != null,
            onPickExercises = { picked ->
                if (replacingUid != null) {
                    val first = picked.firstOrNull()
                    if (first != null) {
                        updateExercise(replacingUid) { old ->
                            old.copy(
                                exerciseId = first.id,
                                exerciseName = first.name,
                                muscleGroup = first.muscleGroup,
                                equipment = first.equipment,
                            )
                        }
                    }
                    replacingExerciseUid = null
                } else {
                    val newEntries = picked.map { item ->
                        val isWarmUp = item.id == "ex_warm_up" || item.exerciseType == ExerciseType.DURATION
                        EditableRoutineExercise(
                            exerciseId = item.id,
                            exerciseName = item.name,
                            muscleGroup = item.muscleGroup,
                            equipment = item.equipment,
                            notes = "",
                            restSeconds = if (isWarmUp) 0L else defaultRestSeconds.toLong(),
                            supersetId = "",
                            useRepRange = !isWarmUp,
                            sets = if (isWarmUp) {
                                listOf(
                                    EditableRoutineSet(
                                        setType = SetType.NORMAL,
                                        weightText = "",
                                        repsMinText = "300",
                                        repsMaxText = "",
                                    )
                                )
                            } else {
                                List(3) {
                                    EditableRoutineSet(
                                        setType = SetType.NORMAL,
                                        weightText = "",
                                        repsMinText = "8",
                                        repsMaxText = "12",
                                    )
                                }
                            },
                        )
                    }
                    exercises = exercises + newEntries
                    showExercisePicker = false
                }
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onDeleteCustomExercise = {},
            onBack = {
                showExercisePicker = false
                replacingExerciseUid = null
            },
        )
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Routine" else "Create Routine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = handleCancel,
                        modifier = Modifier.testTag("routine_editor_back"),
                    ) {
                        Text(
                            text = "Cancel",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSave(
                                initialRoutine.copy(
                                    title = title.trim().ifEmpty { "Untitled Routine" },
                                    folderId = folderId,
                                    exercises = exercises.map { it.toRoutineExercise(weightUnit) },
                                )
                            )
                        },
                        enabled = title.trim().isNotEmpty(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .height(38.dp)
                            .testTag("save_routine_button"),
                    ) {
                        Text(
                            text = if (isEditing) "Update" else "Save",
                            fontWeight = FontWeight.SemiBold,
                        )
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
                contentPadding = PaddingValues(bottom = 48.dp),
            ) {
                // Routine Title Borderless Field with Clear X (recording 00:34 / 01:27)
                item(key = "title_input") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (title.isEmpty()) {
                                    Text(
                                        text = "Routine title",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                BasicTextField(
                                    value = title,
                                    onValueChange = { title = it.take(80) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("routine_title_input"),
                                )
                            }
                            if (title.isNotEmpty()) {
                                IconButton(onClick = { title = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear title",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        if (folders.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = folderId.isBlank(),
                                    onClick = { folderId = "" },
                                    label = { Text("My Routines") },
                                )
                                folders.forEach { folder ->
                                    FilterChip(
                                        selected = folderId == folder.id,
                                        onClick = { folderId = folder.id },
                                        label = { Text(folder.name) },
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }

                // Empty State matching recording 01:27
                if (exercises.isEmpty()) {
                    item(key = "empty_exercises") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 56.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(
                                imageVector = HevyIcons.Dumbbell,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "Get started by adding an exercise to your routine.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = { showExercisePicker = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("routine_add_exercise_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add exercise", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    itemsIndexed(exercises, key = { _, ex -> ex.uid }) { _, ex ->
                        HevyRoutineExerciseEditorBlock(
                            exercise = ex,
                            weightUnit = weightUnit,
                            showNoteInput = ex.notes.isNotBlank() || expandedNoteUids[ex.uid] == true,
                            onOpenMenu = { exerciseMenuUid = ex.uid },
                            onOpenRestPicker = { restTimerTargetUid = ex.uid },
                            onToggleNote = {
                                expandedNoteUids[ex.uid] = !(expandedNoteUids[ex.uid] ?: ex.notes.isNotBlank())
                            },
                            onOpenPlateCalc = {
                                val workingW = ex.sets
                                    .mapNotNull { it.weightText.toDoubleOrNull() }
                                    .maxOrNull() ?: if (weightUnit == WeightUnit.KG) 60.0 else 135.0
                                plateCalcWeight = workingW
                            },
                            onUpdateNote = { newNote ->
                                updateExercise(ex.uid) { it.copy(notes = newNote.take(300)) }
                            },
                            onOpenRepOptions = { repOptionTargetUid = ex.uid },
                            onTapSetBadge = { setUid -> setTypeTarget = ex.uid to setUid },
                            onUpdateSet = { setUid, transform ->
                                updateExercise(ex.uid) { current ->
                                    current.copy(
                                        sets = current.sets.map { s ->
                                            if (s.uid == setUid) transform(s) else s
                                        }
                                    )
                                }
                            },
                            onAddSet = {
                                updateExercise(ex.uid) { current ->
                                    val last = current.sets.lastOrNull()
                                    current.copy(
                                        sets = current.sets + EditableRoutineSet(
                                            setType = SetType.NORMAL,
                                            weightText = last?.weightText.orEmpty(),
                                            repsMinText = last?.repsMinText ?: "8",
                                            repsMaxText = last?.repsMaxText ?: "12",
                                        )
                                    )
                                }
                            },
                        )
                        Spacer(Modifier.height(22.dp))
                    }

                    item(key = "add_exercise_bottom") {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { showExercisePicker = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("routine_add_exercise_button"),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add exercise", fontWeight = FontWeight.SemiBold)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clickable {
                                        plateCalcWeight = if (weightUnit == WeightUnit.KG) 100.0 else 225.0
                                    }
                                    .testTag("routine_plate_calc_button"),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Calculate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Barbell Plate Calculator",
                                        style = MaterialTheme.typography.titleSmall,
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

    // Exercise Options 3-Dot Bottom Sheet (includes Set Add/Modify, Rep Range, Plate Calc, Reorder, Replace, Superset, Remove)
    exerciseMenuUid?.let { uid ->
        val ex = exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyActionBottomSheet(
                title = ex.exerciseName,
                actions = listOf(
                    HevySheetAction(
                        label = "Add Set",
                        icon = Icons.Filled.Add,
                        onClick = {
                            updateExercise(uid) { current ->
                                val last = current.sets.lastOrNull()
                                current.copy(
                                    sets = current.sets + EditableRoutineSet(
                                        setType = SetType.NORMAL,
                                        weightText = last?.weightText.orEmpty(),
                                        repsMinText = last?.repsMinText ?: "8",
                                        repsMaxText = last?.repsMaxText ?: "12",
                                    )
                                )
                            }
                        },
                    ),
                    HevySheetAction(
                        label = "Modify Sets (Warm-Up / Main / Drop)",
                        icon = Icons.Filled.Tune,
                        onClick = { manageSetsUid = uid },
                    ),
                    HevySheetAction(
                        label = "Repetition Options (${if (ex.useRepRange) "Rep Range" else "Reps"})",
                        icon = Icons.Filled.FormatListNumbered,
                        onClick = { repOptionTargetUid = uid },
                    ),
                    HevySheetAction(
                        label = "Barbell Plate Calculator",
                        icon = Icons.Filled.Calculate,
                        onClick = {
                            val workingW = ex.sets
                                .mapNotNull { it.weightText.toDoubleOrNull() }
                                .maxOrNull() ?: if (weightUnit == WeightUnit.KG) 60.0 else 135.0
                            plateCalcWeight = workingW
                        },
                    ),
                    HevySheetAction(
                        label = "Warm-Up Set Calculator",
                        icon = Icons.Filled.Whatshot,
                        onClick = {
                            val workingW = ex.sets
                                .filter { it.setType != SetType.WARMUP }
                                .mapNotNull { it.weightText.toDoubleOrNull() }
                                .maxOrNull() ?: if (weightUnit == WeightUnit.KG) 80.0 else 185.0
                            warmUpTarget = uid to workingW
                        },
                    ),
                    HevySheetAction(
                        label = "Reorder Exercises",
                        icon = Icons.Filled.SwapVert,
                        onClick = { showReorderScreen = true },
                    ),
                    HevySheetAction(
                        label = "Replace Exercise",
                        icon = Icons.Filled.SwapHoriz,
                        onClick = { replacingExerciseUid = uid },
                    ),
                    HevySheetAction(
                        label = "Add To Superset",
                        icon = Icons.Filled.Add,
                        onClick = { supersetTargetUid = uid },
                    ),
                    HevySheetAction(
                        label = "Remove Exercise",
                        icon = Icons.Filled.Close,
                        destructive = true,
                        onClick = {
                            exercises = exercises.filterNot { it.uid == uid }
                        },
                    ),
                ),
                onDismiss = { exerciseMenuUid = null },
            )
        }
    }

    // Manage Sets Sheet (opened from 3-dot menu)
    manageSetsUid?.let { uid ->
        val ex = exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            var normalNum = 0
            val rows = ex.sets.map { s ->
                if (s.setType == SetType.NORMAL) normalNum++
                val badge = when (s.setType) {
                    SetType.NORMAL -> normalNum.toString()
                    SetType.WARMUP -> "W"
                    SetType.FAILURE -> "F"
                    SetType.DROP -> "D"
                }
                val wDisp = s.weightText.ifBlank { "-" }
                val rDisp = if (ex.useRepRange && s.repsMaxText.isNotBlank()) {
                    "${s.repsMinText.ifBlank { "-" }}-${s.repsMaxText} reps"
                } else {
                    "${s.repsMinText.ifBlank { "-" }} reps"
                }
                ManageSetRowUi(
                    id = s.uid,
                    badgeLabel = badge,
                    setType = s.setType,
                    summary = "$wDisp ${weightUnit.label} · $rDisp",
                )
            }
            HevyManageSetsBottomSheet(
                exerciseName = ex.exerciseName,
                sets = rows,
                onChangeSetType = { setIdx, newType ->
                    updateExercise(uid) { current ->
                        val updated = current.sets.toMutableList()
                        if (setIdx in updated.indices) {
                            updated[setIdx] = updated[setIdx].copy(setType = newType)
                        }
                        current.copy(sets = updated)
                    }
                },
                onDeleteSet = { setIdx ->
                    updateExercise(uid) { current ->
                        val remaining = current.sets.toMutableList().also {
                            if (setIdx in it.indices) it.removeAt(setIdx)
                        }
                        current.copy(sets = remaining.ifEmpty { listOf(EditableRoutineSet()) })
                    }
                },
                onAddWarmUpSet = {
                    updateExercise(uid) { current ->
                        val insertIdx = current.sets.indexOfFirst { it.setType != SetType.WARMUP }
                            .let { if (it < 0) current.sets.size else it }
                        val wu = EditableRoutineSet(
                            setType = SetType.WARMUP,
                            weightText = "",
                            repsMinText = "10",
                            repsMaxText = if (current.useRepRange) "15" else "",
                        )
                        current.copy(sets = current.sets.toMutableList().also { it.add(insertIdx, wu) })
                    }
                },
                onAddWorkingSet = {
                    updateExercise(uid) { current ->
                        val last = current.sets.lastOrNull()
                        current.copy(
                            sets = current.sets + EditableRoutineSet(
                                setType = SetType.NORMAL,
                                weightText = last?.weightText.orEmpty(),
                                repsMinText = last?.repsMinText ?: "8",
                                repsMaxText = last?.repsMaxText ?: "12",
                            )
                        )
                    }
                },
                onDismiss = { manageSetsUid = null },
            )
        }
    }

    // Rest Timer Picker Sheet (matching Hevy recording 00:45)
    restTimerTargetUid?.let { uid ->
        val ex = exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyRestTimerBottomSheet(
                exerciseName = ex.exerciseName,
                currentSeconds = ex.restSeconds.toInt(),
                onConfirm = { newSec ->
                    updateExercise(uid) { it.copy(restSeconds = newSec.toLong()) }
                    restTimerTargetUid = null
                },
                onDismiss = { restTimerTargetUid = null },
            )
        }
    }

    // Repetition Options Sheet (Reps vs Rep Range — matching recording 00:40)
    repOptionTargetUid?.let { uid ->
        val ex = exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyRepetitionOptionsBottomSheet(
                useRepRange = ex.useRepRange,
                onSelectUseRepRange = { rangeMode ->
                    updateExercise(uid) { current ->
                        val updatedSets = if (rangeMode) {
                            current.sets.map { s ->
                                val minVal = s.repsMinText.toIntOrNull() ?: 8
                                val maxVal = s.repsMaxText.toIntOrNull() ?: 0
                                if (maxVal <= minVal) {
                                    s.copy(repsMaxText = (minVal + 2).coerceAtLeast(10).toString())
                                } else s
                            }
                        } else current.sets
                        current.copy(useRepRange = rangeMode, sets = updatedSets)
                    }
                },
                onDismiss = { repOptionTargetUid = null },
            )
        }
    }

    // Set Type Bottom Sheet (matching Hevy recording 00:50)
    setTypeTarget?.let { (exUid, setUid) ->
        val currentSet = exercises.firstOrNull { it.uid == exUid }
            ?.sets
            ?.firstOrNull { it.uid == setUid }
        if (currentSet != null) {
            HevySetTypeBottomSheet(
                currentType = currentSet.setType,
                onSelectType = { newType ->
                    updateExercise(exUid) { current ->
                        current.copy(
                            sets = current.sets.map { s ->
                                if (s.uid == setUid) s.copy(setType = newType) else s
                            }
                        )
                    }
                    setTypeTarget = null
                },
                onDeleteSet = {
                    updateExercise(exUid) { current ->
                        val remaining = current.sets.filterNot { it.uid == setUid }
                        current.copy(sets = remaining.ifEmpty { listOf(EditableRoutineSet()) })
                    }
                    setTypeTarget = null
                },
                onDismiss = { setTypeTarget = null },
            )
        }
    }

    // Superset Picker Dialog
    supersetTargetUid?.let { uid ->
        val ex = exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            SupersetPickerDialog(
                currentSupersetId = ex.supersetId,
                onSelect = { group ->
                    updateExercise(uid) { it.copy(supersetId = group) }
                    supersetTargetUid = null
                },
                onDismiss = { supersetTargetUid = null },
            )
        }
    }

    // Barbell Plate Calculator
    plateCalcWeight?.let { targetW ->
        PlateCalculatorDialog(
            initialWeightDisplay = targetW,
            weightUnit = weightUnit,
            onDismiss = { plateCalcWeight = null },
        )
    }

    // Warm-Up Calculator
    warmUpTarget?.let { (exUid, workingW) ->
        WarmUpCalculatorDialog(
            initialWorkingWeightDisplay = workingW,
            weightUnit = weightUnit,
            onInsertWarmUps = { steps ->
                val warmSets = steps.map { st ->
                    EditableRoutineSet(
                        setType = SetType.WARMUP,
                        weightText = AnalyticsEngine.formatNumber(st.weightDisplay),
                        repsMinText = st.reps.toString(),
                        repsMaxText = (st.reps + 2).toString(),
                    )
                }
                updateExercise(exUid) { current ->
                    val working = current.sets.filter { it.setType != SetType.WARMUP }
                    current.copy(sets = warmSets + working)
                }
                warmUpTarget = null
            },
            onDismiss = { warmUpTarget = null },
        )
    }

    if (showDiscardConfirm) {
        HevyConfirmDialog(
            message = "Are you sure you want to discard the routine?",
            confirmLabel = "Discard routine",
            destructive = true,
            onConfirm = {
                showDiscardConfirm = false
                onBack()
            },
            onDismiss = { showDiscardConfirm = false },
        )
    }
}

@Composable
private fun HevyRoutineExerciseEditorBlock(
    exercise: EditableRoutineExercise,
    weightUnit: WeightUnit,
    showNoteInput: Boolean,
    onOpenMenu: () -> Unit,
    onOpenRestPicker: () -> Unit,
    onToggleNote: () -> Unit,
    onOpenPlateCalc: () -> Unit,
    onUpdateNote: (String) -> Unit,
    onOpenRepOptions: () -> Unit,
    onTapSetBadge: (String) -> Unit,
    onUpdateSet: (String, (EditableRoutineSet) -> EditableRoutineSet) -> Unit,
    onAddSet: () -> Unit,
) {
    val supersetColor = supersetAccentColor(exercise.supersetId)
    val isDuration = exercise.exerciseId == "ex_warm_up" ||
        exercise.exerciseId.contains("plank") ||
        exercise.muscleGroup.equals("Cardio", ignoreCase = true)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header row: Avatar + Blue Exercise Name + Vertical 3-dot Menu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp),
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
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("routine_exercise_menu_${exercise.exerciseId}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Exercise options",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Rest, Note & Plate Calc Action Chips (matching recording 00:34)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onOpenRestPicker() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (exercise.restSeconds > 0L) "Rest: ${AnalyticsEngine.formatDuration(exercise.restSeconds)}" else "Rest: OFF",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onToggleNote() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.StickyNote2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Note",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (!isDuration) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenPlateCalc() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Plates",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        if (showNoteInput) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.StickyNote2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                BasicTextField(
                    value = exercise.notes,
                    onValueChange = onUpdateNote,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            if (exercise.notes.isEmpty()) {
                                Text(
                                    text = "Add a note pinned to the routine",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            inner()
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Table Header: SET | KG | REP RANGE ▾ (or REPS ▾ / TIME)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "SET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(48.dp),
                textAlign = TextAlign.Center,
            )
            if (isDuration) {
                Text(
                    text = "TIME (SEC)",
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
                    modifier = Modifier.weight(0.9f),
                    textAlign = TextAlign.Center,
                )
                Row(
                    modifier = Modifier
                        .weight(1.35f)
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenRepOptions() }
                        .testTag("rep_options_header_${exercise.exerciseId}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (exercise.useRepRange) "REP RANGE" else "REPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "Repetition options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Alternating Set Rows
        var normalCounter = 0
        exercise.sets.forEachIndexed { idx, set ->
            if (set.setType == SetType.NORMAL) normalCounter++
            val badgeText = when (set.setType) {
                SetType.NORMAL -> normalCounter.toString()
                SetType.WARMUP -> "W"
                SetType.FAILURE -> "F"
                SetType.DROP -> "D"
            }
            val badgeColor = when (set.setType) {
                SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
                SetType.WARMUP -> WarmupAmber
                SetType.FAILURE -> FailureCrimson
                SetType.DROP -> DropSetViolet
            }

            val rowBg = if (idx % 2 == 1) ObsidianRowAlt else Color.Transparent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Full 48dp touch-target Set Type Badge (tap to switch W / Main / F / D / Remove)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 44.dp, height = 38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onTapSetBadge(set.uid) }
                        .testTag("routine_set_badge_${exercise.exerciseId}_$idx"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.titleSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (isDuration) {
                    HevyPillInput(
                        value = set.repsMinText,
                        placeholder = "300",
                        decimal = false,
                        onValueChange = { clean ->
                            onUpdateSet(set.uid) { it.copy(repsMinText = clean) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    HevyPillInput(
                        value = set.weightText,
                        placeholder = "-",
                        decimal = true,
                        onValueChange = { clean ->
                            onUpdateSet(set.uid) { it.copy(weightText = clean) }
                        },
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("routine_weight_input_${exercise.exerciseId}_$idx"),
                    )

                    if (exercise.useRepRange) {
                        Row(
                            modifier = Modifier.weight(1.35f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            HevyPillInput(
                                value = set.repsMinText,
                                placeholder = "8",
                                decimal = false,
                                onValueChange = { clean ->
                                    onUpdateSet(set.uid) { it.copy(repsMinText = clean) }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "to",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            HevyPillInput(
                                value = set.repsMaxText,
                                placeholder = "12",
                                decimal = false,
                                onValueChange = { clean ->
                                    onUpdateSet(set.uid) { it.copy(repsMaxText = clean) }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        HevyPillInput(
                            value = set.repsMinText,
                            placeholder = "10",
                            decimal = false,
                            onValueChange = { clean ->
                                onUpdateSet(set.uid) { it.copy(repsMinText = clean) }
                            },
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Full-width dark "+ Add Set" button (recording 00:34)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .clickable { onAddSet() }
                .testTag("routine_add_set_${exercise.exerciseId}"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "+ Add Set",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun HevyPillInput(
    value: String,
    placeholder: String,
    decimal: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = value,
        onValueChange = { raw ->
            val clean = if (decimal) {
                var dotSeen = false
                raw.filter { ch ->
                    when {
                        ch.isDigit() -> true
                        ch == '.' && !dotSeen -> {
                            dotSeen = true
                            true
                        }
                        else -> false
                    }
                }.take(6)
            } else {
                raw.filter { it.isDigit() }.take(4)
            }
            onValueChange(clean)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
        ),
        textStyle = MaterialTheme.typography.titleSmall.copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier.height(42.dp),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                inner()
            }
        },
    )
}

/**
 * Hevy Reorder Exercises Screen matching recording 01:02.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReorderExercisesScreen(
    exercises: List<EditableRoutineExercise>,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onDone: () -> Unit,
) {
    BackHandler(onBack = onDone)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Reorder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onDone,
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
                    Text("Done", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            itemsIndexed(exercises, key = { _, ex -> "${ex.uid}_reorder" }) { idx, ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconButton(onClick = { onRemove(idx) }) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(FailureCrimson),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "Remove exercise",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    HevyExerciseAvatar(
                        muscleGroup = ex.muscleGroup,
                        equipment = ex.equipment,
                        size = 42.dp,
                        exerciseName = ex.exerciseName,
                    )

                    Text(
                        text = ex.exerciseName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )

                    Row {
                        IconButton(onClick = { onMoveUp(idx) }, enabled = idx > 0) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "Move up",
                                tint = if (idx > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                            )
                        }
                        IconButton(onClick = { onMoveDown(idx) }, enabled = idx < exercises.lastIndex) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "Move down",
                                tint = if (idx < exercises.lastIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}
