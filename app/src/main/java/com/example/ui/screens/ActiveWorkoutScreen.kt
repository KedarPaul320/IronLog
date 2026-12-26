package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveExerciseUi
import com.example.data.model.ActiveSetUi
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.LoggedSet
import com.example.data.model.RestTimerState
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyActionBottomSheet
import com.example.ui.components.HevyBodyHeatmap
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
import com.example.ui.theme.PrGold
import com.example.ui.theme.SetCompletedGreen
import com.example.ui.theme.WarmupAmber
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    workout: ActiveWorkoutState,
    restTimer: RestTimerState,
    workoutsHistory: List<WorkoutLog>,
    allExercises: List<ExerciseCatalogItem>,
    weightUnit: WeightUnit,
    rpeEnabled: Boolean,
    workoutPrefs: WorkoutSettingsPrefs = WorkoutSettingsPrefs(),
    onMinimize: () -> Unit,
    onAddExercises: (List<ExerciseCatalogItem>) -> Unit,
    onReplaceExercise: (String, ExerciseCatalogItem) -> Unit,
    onRemoveExercise: (String) -> Unit,
    onUpdateExerciseNotes: (String, String) -> Unit,
    onUpdateExerciseRest: (String, Int) -> Unit,
    onSetSuperset: (String, String) -> Unit,
    onSetExerciseUseRepRange: (String, Boolean) -> Unit,
    onAddSet: (String, SetType) -> Unit,
    onInsertWarmUps: (String, List<ActiveSetUi>) -> Unit,
    onUpdateSet: (String, String, String?, String?, String?, SetType?, String?) -> Unit,
    onRemoveSet: (String, String) -> Unit,
    onToggleSetCompleted: (String, String) -> Unit,
    onStartManualRestTimer: (Int) -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    onFinishWorkout: (String, String, Boolean) -> Unit,
    onDiscardWorkout: () -> Unit,
    onCreateCustomExercise: (String, String, List<String>, String, ExerciseType, String, (ExerciseCatalogItem) -> Unit) -> Unit,
) {
    BackHandler(onBack = onMinimize)

    var showAddExercisePicker by remember { mutableStateOf(false) }
    var replacingExerciseUid by remember { mutableStateOf<String?>(null) }
    var exerciseMenuUid by remember { mutableStateOf<String?>(null) }
    var manageSetsUid by remember { mutableStateOf<String?>(null) }
    var restTimerTargetUid by remember { mutableStateOf<String?>(null) }
    var repOptionTargetUid by remember { mutableStateOf<String?>(null) }
    var setTypeTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var supersetTargetUid by remember { mutableStateOf<String?>(null) }
    var plateCalcWeight by remember { mutableStateOf<Double?>(null) }
    var warmUpTarget by remember { mutableStateOf<Pair<String, Double>?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    // Live totals
    val liveStats = remember(workout.exercises, weightUnit) {
        var volDisplay = 0.0
        var setsDone = 0
        workout.exercises.forEach { ex ->
            ex.sets.forEach { s ->
                if (s.completed) {
                    setsDone++
                    val w = s.weightText.toDoubleOrNull() ?: 0.0
                    val r = s.repsText.toIntOrNull() ?: 0
                    volDisplay += w * r
                }
            }
        }
        volDisplay to setsDone
    }

    if (showAddExercisePicker || replacingExerciseUid != null) {
        val isReplacing = replacingExerciseUid != null
        ExerciseLibraryScreen(
            allExercises = allExercises,
            workouts = workoutsHistory,
            weightUnit = weightUnit,
            pickerMode = true,
            singleSelect = isReplacing,
            onPickExercises = { picked ->
                if (isReplacing) {
                    val target = replacingExerciseUid
                    val first = picked.firstOrNull()
                    if (target != null && first != null) {
                        onReplaceExercise(target, first)
                    }
                    replacingExerciseUid = null
                } else {
                    onAddExercises(picked)
                    showAddExercisePicker = false
                }
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onDeleteCustomExercise = {},
            onBack = {
                showAddExercisePicker = false
                replacingExerciseUid = null
            },
        )
        return
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    title = {
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onMinimize, modifier = Modifier.testTag("minimize_workout_button")) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Minimize workout")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { onStartManualRestTimer(90) },
                            modifier = Modifier.testTag("manual_rest_timer_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = "Start rest timer",
                                tint = if (restTimer.running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Button(
                            onClick = { showFinishDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .height(36.dp)
                                .testTag("finish_workout_button"),
                        ) {
                            Text("Finish", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )

                // Hevy Iconic Header Bar: Duration · Volume · Sets · Mini Body Muscle Graph (recording 00:05)
                val workedMuscles = remember(workout.exercises) {
                    workout.exercises
                        .filter { ex -> ex.sets.any { it.completed } }
                        .associate { it.muscleGroup.lowercase() to 1f }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WorkoutMetricCell(
                        label = "Duration",
                        value = AnalyticsEngine.formatDuration(workout.elapsedSeconds),
                        accent = MaterialTheme.colorScheme.primary,
                    )
                    WorkoutMetricCell(
                        label = "Volume",
                        value = "${AnalyticsEngine.formatNumber(liveStats.first)} ${weightUnit.label}",
                        accent = MaterialTheme.colorScheme.onSurface,
                    )
                    WorkoutMetricCell(
                        label = "Sets",
                        value = liveStats.second.toString(),
                        accent = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(modifier = Modifier.width(60.dp)) {
                        HevyBodyHeatmap(
                            muscleIntensity = workedMuscles,
                            height = 38.dp,
                        )
                    }
                }

                // Live Automatic Rest Timer Bar
                AnimatedVisibility(visible = restTimer.running) {
                    RestTimerStickyBar(
                        restTimer = restTimer,
                        onAdjust = onAdjustRestTimer,
                        onSkip = onSkipRestTimer,
                    )
                }
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (workout.exercises.isEmpty()) {
                    item(key = "empty_active") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = HevyIcons.Dumbbell,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp),
                            )
                            Text(
                                text = "Get started",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Add an exercise to start your workout",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                items(workout.exercises, key = { it.uid }) { exercise ->
                    val prevSets = remember(exercise.exerciseId, workoutsHistory) {
                        AnalyticsEngine.findPreviousSets(exercise.exerciseId, workoutsHistory)
                    }
                    ActiveExerciseBlock(
                        exercise = exercise,
                        previousSets = prevSets,
                        weightUnit = weightUnit,
                        rpeEnabled = rpeEnabled,
                        plateCalculatorEnabled = workoutPrefs.plateCalculatorEnabled,
                        inlineTimerEnabled = workoutPrefs.inlineTimerEnabled,
                        livePrNotifications = workoutPrefs.livePrNotifications,
                        onOpenMenu = { exerciseMenuUid = exercise.uid },
                        onUpdateNotes = { onUpdateExerciseNotes(exercise.uid, it) },
                        onOpenRestPicker = { restTimerTargetUid = exercise.uid },
                        onOpenPlates = {
                            val workingW = exercise.sets
                                .mapNotNull { it.weightText.toDoubleOrNull() }
                                .maxOrNull() ?: if (weightUnit == WeightUnit.KG) 60.0 else 135.0
                            plateCalcWeight = workingW
                        },
                        onOpenWarmUp = {
                            val workingW = exercise.sets
                                .filter { it.setType != SetType.WARMUP }
                                .mapNotNull { it.weightText.toDoubleOrNull() }
                                .maxOrNull() ?: if (weightUnit == WeightUnit.KG) 80.0 else 185.0
                            warmUpTarget = exercise.uid to workingW
                        },
                        onOpenRepOptions = { repOptionTargetUid = exercise.uid },
                        onTapSetBadge = { setUid -> setTypeTarget = exercise.uid to setUid },
                        onUpdateSet = { setUid, w, r, rpe, rMax ->
                            onUpdateSet(exercise.uid, setUid, w, r, rpe, null, rMax)
                        },
                        onToggleComplete = { setUid -> onToggleSetCompleted(exercise.uid, setUid) },
                        onAddSet = { onAddSet(exercise.uid, SetType.NORMAL) },
                    )
                }

                item(key = "footer_actions") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        Button(
                            onClick = { showAddExercisePicker = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("active_add_exercise_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Exercise", fontWeight = FontWeight.SemiBold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (workoutPrefs.plateCalculatorEnabled) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable {
                                            plateCalcWeight = if (weightUnit == WeightUnit.KG) 100.0 else 225.0
                                        }
                                        .testTag("active_plate_calc_button"),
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
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Plate Calc",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { showDiscardDialog = true }
                                    .testTag("discard_workout_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Discard Workout",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = FailureCrimson,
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

    // Exercise 3-dot Action Sheet (Add Set, Modify Sets, Rep Range, Barbell Plate Calc, Warm-Up Calc, Rest Timer, Superset, Replace, Remove)
    exerciseMenuUid?.let { uid ->
        val ex = workout.exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyActionBottomSheet(
                title = ex.exerciseName,
                actions = listOf(
                    HevySheetAction(
                        label = "Add Set",
                        icon = Icons.Filled.Add,
                        onClick = { onAddSet(uid, SetType.NORMAL) },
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
                        label = "Rest Timer (${if (ex.restSeconds > 0) AnalyticsEngine.formatDuration(ex.restSeconds.toLong()) else "OFF"})",
                        icon = Icons.Filled.Timer,
                        onClick = { restTimerTargetUid = uid },
                    ),
                    HevySheetAction(
                        label = "Add To Superset",
                        icon = Icons.Filled.Link,
                        onClick = { supersetTargetUid = uid },
                    ),
                    HevySheetAction(
                        label = "Replace Exercise",
                        icon = Icons.Filled.SwapHoriz,
                        onClick = { replacingExerciseUid = uid },
                    ),
                    HevySheetAction(
                        label = "Remove Exercise",
                        icon = Icons.Filled.Close,
                        destructive = true,
                        onClick = { onRemoveExercise(uid) },
                    ),
                ),
                onDismiss = { exerciseMenuUid = null },
            )
        }
    }

    // Manage Sets Sheet (opened from 3-dot menu)
    manageSetsUid?.let { uid ->
        val ex = workout.exercises.firstOrNull { it.uid == uid }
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
                    "${s.repsText.ifBlank { "-" }}-${s.repsMaxText} reps"
                } else {
                    "${s.repsText.ifBlank { "-" }} reps"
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
                    ex.sets.getOrNull(setIdx)?.let { targetSet ->
                        onUpdateSet(uid, targetSet.uid, null, null, null, newType, null)
                    }
                },
                onDeleteSet = { setIdx ->
                    ex.sets.getOrNull(setIdx)?.let { targetSet ->
                        onRemoveSet(uid, targetSet.uid)
                    }
                },
                onAddWarmUpSet = { onAddSet(uid, SetType.WARMUP) },
                onAddWorkingSet = { onAddSet(uid, SetType.NORMAL) },
                onDismiss = { manageSetsUid = null },
            )
        }
    }

    // Rest Timer Picker Sheet
    restTimerTargetUid?.let { uid ->
        val ex = workout.exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyRestTimerBottomSheet(
                exerciseName = ex.exerciseName,
                currentSeconds = ex.restSeconds,
                onConfirm = { sec ->
                    onUpdateExerciseRest(uid, sec)
                    restTimerTargetUid = null
                },
                onDismiss = { restTimerTargetUid = null },
            )
        }
    }

    // Repetition Options Sheet (Reps vs Rep Range)
    repOptionTargetUid?.let { uid ->
        val ex = workout.exercises.firstOrNull { it.uid == uid }
        if (ex != null) {
            HevyRepetitionOptionsBottomSheet(
                useRepRange = ex.useRepRange,
                onSelectUseRepRange = { rangeMode ->
                    onSetExerciseUseRepRange(uid, rangeMode)
                },
                onDismiss = { repOptionTargetUid = null },
            )
        }
    }

    // Set Type Picker (Hevy Bottom Sheet)
    setTypeTarget?.let { (exUid, setUid) ->
        val setObj = workout.exercises
            .firstOrNull { it.uid == exUid }
            ?.sets
            ?.firstOrNull { it.uid == setUid }
        if (setObj != null) {
            HevySetTypeBottomSheet(
                currentType = setObj.setType,
                onSelectType = { newType ->
                    onUpdateSet(exUid, setUid, null, null, null, newType, null)
                    setTypeTarget = null
                },
                onDeleteSet = {
                    onRemoveSet(exUid, setUid)
                    setTypeTarget = null
                },
                onDismiss = { setTypeTarget = null },
            )
        }
    }

    // Superset Picker
    supersetTargetUid?.let { exUid ->
        val ex = workout.exercises.firstOrNull { it.uid == exUid }
        if (ex != null) {
            SupersetPickerDialog(
                currentSupersetId = ex.supersetId,
                onSelect = { group ->
                    onSetSuperset(exUid, group)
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
                val activeWarmUps = steps.map { st ->
                    ActiveSetUi(
                        uid = UUID.randomUUID().toString(),
                        setType = SetType.WARMUP,
                        weightText = AnalyticsEngine.formatNumber(st.weightDisplay),
                        repsText = st.reps.toString(),
                        repsMaxText = (st.reps + 2).toString(),
                        completed = false,
                    )
                }
                onInsertWarmUps(exUid, activeWarmUps)
                warmUpTarget = null
            },
            onDismiss = { warmUpTarget = null },
        )
    }

    // Finish Workout Dialog (with Update Routine option!)
    if (showFinishDialog) {
        var finalTitle by remember { mutableStateOf(workout.title) }
        var finalNotes by remember { mutableStateOf(workout.notes) }
        var updateRoutine by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Save Workout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                        ) {
                            WorkoutMetricCell("Time", AnalyticsEngine.formatDuration(workout.elapsedSeconds), MaterialTheme.colorScheme.primary)
                            WorkoutMetricCell("Volume", "${AnalyticsEngine.formatNumber(liveStats.first)} ${weightUnit.label}", MaterialTheme.colorScheme.onSurface)
                            WorkoutMetricCell("Sets", liveStats.second.toString(), SetCompletedGreen)
                        }
                    }

                    OutlinedTextField(
                        value = finalTitle,
                        onValueChange = { finalTitle = it.take(80) },
                        label = { Text("Workout Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = finalNotes,
                        onValueChange = { finalNotes = it.take(1000) },
                        label = { Text("Workout Notes") },
                        placeholder = { Text("How did the session feel?") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (workout.routineId.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { updateRoutine = !updateRoutine },
                        ) {
                            Checkbox(
                                checked = updateRoutine,
                                onCheckedChange = { updateRoutine = it },
                            )
                            Text(
                                text = "Update routine values & exercises",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishWorkout(finalTitle, finalNotes, updateRoutine)
                    },
                    modifier = Modifier.testTag("confirm_save_workout_button"),
                ) {
                    Text("Save Workout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Keep Lifting") }
            },
        )
    }

    if (showDiscardDialog) {
        HevyConfirmDialog(
            message = "Are you sure you want to discard this workout?",
            confirmLabel = "Discard Workout",
            destructive = true,
            onConfirm = {
                showDiscardDialog = false
                onDiscardWorkout()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }
}

@Composable
private fun WorkoutMetricCell(
    label: String,
    value: String,
    accent: Color,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun RestTimerStickyBar(
    restTimer: RestTimerState,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit,
) {
    val progress = if (restTimer.totalSeconds > 0) {
        (restTimer.remainingSeconds.toFloat() / restTimer.totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = AnalyticsEngine.formatTimerClock(restTimer.remainingSeconds.toLong()),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        if (restTimer.exerciseName.isNotBlank()) {
                            Text(
                                text = "Rest · ${restTimer.exerciseName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = { onAdjust(-15) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) { Text("-15s") }
                    FilledTonalButton(
                        onClick = { onAdjust(15) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) { Text("+15s") }
                    Button(
                        onClick = onSkip,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) { Text("Skip") }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

@Composable
private fun ActiveExerciseBlock(
    exercise: ActiveExerciseUi,
    previousSets: List<LoggedSet>,
    weightUnit: WeightUnit,
    rpeEnabled: Boolean,
    plateCalculatorEnabled: Boolean,
    inlineTimerEnabled: Boolean,
    livePrNotifications: Boolean,
    onOpenMenu: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    onOpenRestPicker: () -> Unit,
    onOpenPlates: () -> Unit,
    onOpenWarmUp: () -> Unit,
    onOpenRepOptions: () -> Unit,
    onTapSetBadge: (String) -> Unit,
    onUpdateSet: (String, String?, String?, String?, String?) -> Unit,
    onToggleComplete: (String) -> Unit,
    onAddSet: () -> Unit,
) {
    val supersetColor = supersetAccentColor(exercise.supersetId)
    val isDurationExercise = exercise.exerciseId.contains("warm_up") ||
        exercise.exerciseId.contains("plank") ||
        exercise.exerciseId.contains("stretching") ||
        exercise.muscleGroup.equals("Cardio", ignoreCase = true)
    var inlineTimerRunning by remember(exercise.uid) { mutableStateOf(false) }
    var inlineTimerSeconds by remember(exercise.uid) { mutableIntStateOf(0) }

    LaunchedEffect(inlineTimerRunning) {
        while (inlineTimerRunning) {
            delay(1000L)
            inlineTimerSeconds++
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Hevy Edge-to-Edge Header: Avatar + Blue Exercise Name + Vertical 3-Dot Menu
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (supersetColor != null) {
                    Text(
                        text = "Superset ${exercise.supersetId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = supersetColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("active_exercise_menu_${exercise.exerciseId}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Exercise options",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Inline Notes Input
        BasicTextField(
            value = exercise.notes,
            onValueChange = onUpdateNotes,
            textStyle = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            decorationBox = { inner ->
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    if (exercise.notes.isEmpty()) {
                        Text(
                            text = "Add notes here...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    inner()
                }
            },
        )

        // Rest Timer, Warm-Up & Plate Calc Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onOpenRestPicker() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (exercise.restSeconds > 0) "Rest Timer: ${AnalyticsEngine.formatDuration(exercise.restSeconds.toLong())}" else "Rest Timer: OFF",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onOpenWarmUp() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        Icons.Filled.Whatshot,
                        contentDescription = null,
                        tint = WarmupAmber,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Warm-Up",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (plateCalculatorEnabled) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenPlates() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Plates",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (inlineTimerEnabled && isDurationExercise) {
                Surface(
                    color = if (inlineTimerRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            if (inlineTimerRunning) {
                                inlineTimerRunning = false
                                val targetSet = exercise.sets.firstOrNull { !it.completed } ?: exercise.sets.lastOrNull()
                                if (targetSet != null && inlineTimerSeconds > 0) {
                                    onUpdateSet(targetSet.uid, null, inlineTimerSeconds.toString(), null, null)
                                }
                            } else {
                                inlineTimerRunning = true
                            }
                        }
                        .testTag("inline_stopwatch_${exercise.exerciseId}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (inlineTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (inlineTimerRunning) "Pause inline timer" else "Start inline timer",
                            tint = if (inlineTimerRunning) MaterialTheme.colorScheme.primary else SetCompletedGreen,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (inlineTimerSeconds > 0) AnalyticsEngine.formatTimerClock(inlineTimerSeconds.toLong()) else "Stopwatch",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (inlineTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Hevy Table Header: SET | PREVIOUS | KG/LBS | REPS ▾ (or REP RANGE ▾) | (RPE) | ✓
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "SET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(42.dp),
                textAlign = TextAlign.Center,
            )
            Text(
                text = "PREVIOUS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.95f),
                textAlign = TextAlign.Center,
            )
            Text(
                text = weightUnit.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.9f),
                textAlign = TextAlign.Center,
            )
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(if (exercise.useRepRange) 1.35f else 0.9f)
                    .height(28.dp)
                    .clickable { onOpenRepOptions() },
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (exercise.useRepRange) "RANGE" else "REPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "Repetition options",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            if (rpeEnabled) {
                Text(
                    text = "RPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.6f),
                    textAlign = TextAlign.Center,
                )
            }
            Box(modifier = Modifier.width(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Alternating Set Rows
        var normalIndex = 0
        exercise.sets.forEachIndexed { idx, set ->
            if (set.setType == SetType.NORMAL) normalIndex++
            val badge = when (set.setType) {
                SetType.NORMAL -> normalIndex.toString()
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
            val prev = previousSets.getOrNull(idx)
            val prevDisplay = if (prev != null && (prev.weightKg > 0.0 || prev.reps > 0L)) {
                "${AnalyticsEngine.formatNumber(AnalyticsEngine.kgToDisplay(prev.weightKg, weightUnit))}×${prev.reps}"
            } else "—"

            val rowBg = when {
                set.completed -> SetCompletedGreen.copy(alpha = 0.2f)
                idx % 2 == 1 -> ObsidianRowAlt
                else -> Color.Transparent
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Tappable Set Type Badge (opens Warm Up / Normal / Failure / Drop / Remove)
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onTapSetBadge(set.uid) }
                            .testTag("active_set_badge_${exercise.exerciseId}_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.titleSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Previous Value (tap to autofill!)
                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = prev != null) {
                                if (prev != null) {
                                    onUpdateSet(
                                        set.uid,
                                        AnalyticsEngine.formatNumber(AnalyticsEngine.kgToDisplay(prev.weightKg, weightUnit)),
                                        prev.reps.toString(),
                                        null,
                                        null,
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = prevDisplay,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Weight Input
                    CompactSetNumberField(
                        value = set.weightText,
                        placeholder = "-",
                        decimal = true,
                        onValueChange = { onUpdateSet(set.uid, it, null, null, null) },
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("active_weight_input_${exercise.exerciseId}_$idx"),
                    )

                    // Reps or Rep Range Input
                    if (exercise.useRepRange) {
                        Row(
                            modifier = Modifier.weight(1.35f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            CompactSetNumberField(
                                value = set.repsText,
                                placeholder = "6",
                                decimal = false,
                                onValueChange = { onUpdateSet(set.uid, null, it, null, null) },
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "-",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            CompactSetNumberField(
                                value = set.repsMaxText,
                                placeholder = "10",
                                decimal = false,
                                onValueChange = { onUpdateSet(set.uid, null, null, null, it) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        CompactSetNumberField(
                            value = set.repsText,
                            placeholder = "0",
                            decimal = false,
                            onValueChange = { onUpdateSet(set.uid, null, it, null, null) },
                            modifier = Modifier.weight(0.9f),
                        )
                    }

                    if (rpeEnabled) {
                        CompactSetNumberField(
                            value = set.rpeText,
                            placeholder = "—",
                            decimal = true,
                            onValueChange = { onUpdateSet(set.uid, null, null, it, null) },
                            modifier = Modifier.weight(0.6f),
                        )
                    }

                    // Checkmark button
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (set.completed) SetCompletedGreen else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onToggleComplete(set.uid) }
                            .testTag("set_complete_${exercise.exerciseId}_$idx"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = if (set.completed) "Set completed" else "Mark set complete",
                            tint = if (set.completed) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Instant PR Trophy Row
                if (livePrNotifications && set.completed && (set.prWeight || set.prOneRm || set.prVolume)) {
                    val tags = buildList {
                        if (set.prWeight) add("Heaviest Weight PR")
                        if (set.prOneRm) add("Est. 1RM PR")
                        if (set.prVolume) add("Best Volume PR")
                    }
                    Row(
                        modifier = Modifier.padding(start = 48.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = "Personal Record",
                            tint = PrGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = tags.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = PrGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(2.dp))

        // Full-width dark "+ Add Set" button matching Hevy
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .clickable { onAddSet() }
                .testTag("active_add_set_${exercise.exerciseId}"),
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
private fun CompactSetNumberField(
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
        modifier = modifier.height(40.dp),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
                inner()
            }
        },
    )
}
