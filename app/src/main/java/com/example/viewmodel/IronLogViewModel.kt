package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.ActiveExerciseUi
import com.example.data.model.ActiveSetUi
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.MeasurementUnit
import com.example.data.model.RestTimerState
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.RoutineFolder
import com.example.data.model.RoutineSet
import com.example.data.model.SetType
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.repository.IronLogDataSource
import com.example.domain.AnalyticsEngine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class IronLogViewModel(
    private val repository: IronLogDataSource,
    val currentUserId: String,
    private val googleDisplayName: String?,
) : ViewModel() {

    private val syncRetryTrigger = MutableStateFlow(0)

    private fun <T> observeWithRetry(
        label: String,
        source: () -> Flow<T>,
    ): StateFlow<UiState<T>> =
        syncRetryTrigger
            .flatMapLatest {
                source()
                    .map<T, UiState<T>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing $label", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load $label"))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        observeWithRetry("profile") { repository.observeProfile(currentUserId) }

    val foldersState: StateFlow<UiState<List<RoutineFolder>>> =
        observeWithRetry("routine folders") { repository.observeRoutineFolders(currentUserId) }

    val routinesState: StateFlow<UiState<List<Routine>>> =
        observeWithRetry("routines") { repository.observeRoutines(currentUserId) }

    val workoutsState: StateFlow<UiState<List<WorkoutLog>>> =
        observeWithRetry("workouts") { repository.observeWorkouts(currentUserId) }

    val customExercisesState: StateFlow<UiState<List<CustomExercise>>> =
        observeWithRetry("custom exercises") { repository.observeCustomExercises(currentUserId) }

    val measurementsState: StateFlow<UiState<List<BodyMeasurement>>> =
        observeWithRetry("measurements") { repository.observeMeasurements(currentUserId) }

    val allExercises: StateFlow<List<ExerciseCatalogItem>> = customExercisesState
        .map { state ->
            val customItems = (state as? UiState.Success)?.data.orEmpty().map { ce ->
                ExerciseCatalogItem(
                    id = ce.id,
                    name = ce.name,
                    muscleGroup = ce.muscleGroup,
                    secondaryMuscles = ce.secondaryMuscles,
                    equipment = ce.equipment,
                    exerciseType = ExerciseType.fromRaw(ce.exerciseType),
                    instructions = ce.instructions,
                    custom = true,
                )
            }
            (customItems + ExerciseCatalog.builtInExercises).sortedBy { it.name.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ExerciseCatalog.builtInExercises)

    val weightUnit: StateFlow<WeightUnit> = profileState
        .map { (it as? UiState.Success)?.data?.weightUnitEnum ?: WeightUnit.KG }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), WeightUnit.KG)

    val measurementUnit: StateFlow<MeasurementUnit> = profileState
        .map { (it as? UiState.Success)?.data?.measurementUnitEnum ?: MeasurementUnit.CM }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), MeasurementUnit.CM)

    val rpeEnabled: StateFlow<Boolean> = profileState
        .map { (it as? UiState.Success)?.data?.rpeEnabled ?: true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val defaultRestSeconds: StateFlow<Int> = profileState
        .map { ((it as? UiState.Success)?.data?.defaultRestSeconds ?: 90L).toInt() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 90)

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _restFinishedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val restFinishedEvents: SharedFlow<Unit> = _restFinishedEvents.asSharedFlow()

    private var workoutTickerJob: Job? = null
    private var restTimerJob: Job? = null

    init {
        viewModelScope.launch {
            val res = repository.ensureProfileAndSeedSixDaySplit(currentUserId, googleDisplayName)
            res.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to initialize profile")
            }
        }
    }

    fun retrySync() {
        viewModelScope.launch {
            repository.refreshAuthToken(currentUserId)
            syncRetryTrigger.update { it + 1 }
            val res = repository.ensureProfileAndSeedSixDaySplit(currentUserId, googleDisplayName)
            res.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to sync cloud data")
            }
        }
    }

    private fun currentWorkoutsList(): List<WorkoutLog> =
        (workoutsState.value as? UiState.Success)?.data.orEmpty()

    private fun currentRoutinesList(): List<Routine> =
        (routinesState.value as? UiState.Success)?.data.orEmpty()

    // --- PROFILE & PREFERENCES ---

    fun updateWeightUnit(unit: WeightUnit) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, weightUnit = unit)
                .onFailure { _snackbarEvents.tryEmit("Failed to update weight unit") }
        }
    }

    fun updateMeasurementUnit(unit: MeasurementUnit) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, measurementUnit = unit)
                .onFailure { _snackbarEvents.tryEmit("Failed to update measurement unit") }
        }
    }

    fun updateDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, defaultRestSeconds = seconds)
                .onFailure { _snackbarEvents.tryEmit("Failed to update rest timer") }
        }
    }

    fun updateRpeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, rpeEnabled = enabled)
                .onFailure { _snackbarEvents.tryEmit("Failed to update RPE setting") }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, displayName = name)
                .onSuccess { _snackbarEvents.tryEmit("Profile name updated") }
                .onFailure { _snackbarEvents.tryEmit("Failed to update profile name") }
        }
    }

    fun applyOnboardingProfile(
        username: String,
        weightUnit: WeightUnit,
        measurementUnit: MeasurementUnit,
        initialWeightKg: Double,
    ) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                displayName = username.trim().ifBlank { null },
                weightUnit = weightUnit,
                measurementUnit = measurementUnit,
            )
            if (initialWeightKg > 20.0) {
                repository.addBodyMeasurement(
                    userId = currentUserId,
                    measurement = BodyMeasurement(
                        userId = currentUserId,
                        recordedAtEpochMs = System.currentTimeMillis(),
                        bodyWeightKg = initialWeightKg,
                        notes = "Initial onboarding weight",
                    ),
                )
            }
        }
    }

    // --- FOLDERS & UNLIMITED ROUTINES ---

    fun createFolder(name: String) {
        viewModelScope.launch {
            val count = (foldersState.value as? UiState.Success)?.data?.size ?: 0
            repository.createRoutineFolder(currentUserId, name, count)
                .onSuccess { _snackbarEvents.tryEmit("Folder \"$name\" created") }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to create folder") }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch {
            repository.renameRoutineFolder(currentUserId, folderId, newName)
                .onSuccess { _snackbarEvents.tryEmit("Folder renamed") }
                .onFailure { _snackbarEvents.tryEmit("Failed to rename folder") }
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val routinesInFolder = currentRoutinesList().filter { it.folderId == folderId }
            repository.deleteRoutineFolder(currentUserId, folderId, routinesInFolder)
                .onSuccess { _snackbarEvents.tryEmit("Folder deleted; routines moved to My Routines") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete folder") }
        }
    }

    fun saveRoutine(routine: Routine, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveRoutine(currentUserId, routine)
                .onSuccess {
                    _snackbarEvents.tryEmit("Routine \"${routine.title}\" saved")
                    onSaved()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save routine") }
        }
    }

    fun duplicateRoutine(routine: Routine) {
        viewModelScope.launch {
            val copy = routine.copy(
                id = "",
                title = "${routine.title} (Copy)".take(80),
                sortOrder = (currentRoutinesList().size).toLong(),
            )
            repository.saveRoutine(currentUserId, copy)
                .onSuccess { _snackbarEvents.tryEmit("Routine duplicated") }
                .onFailure { _snackbarEvents.tryEmit("Failed to duplicate routine") }
        }
    }

    fun moveRoutineToFolder(routine: Routine, folderId: String) {
        viewModelScope.launch {
            repository.saveRoutine(currentUserId, routine.copy(folderId = folderId))
                .onSuccess { _snackbarEvents.tryEmit("Routine moved") }
                .onFailure { _snackbarEvents.tryEmit("Failed to move routine") }
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            repository.deleteRoutine(currentUserId, routineId)
                .onSuccess { _snackbarEvents.tryEmit("Routine deleted") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete routine") }
        }
    }

    fun installSixDayPplSplit() {
        viewModelScope.launch {
            repository.installSixDayPplTemplate(currentUserId)
                .onSuccess { _snackbarEvents.tryEmit("6-Day Push / Pull / Legs split added!") }
                .onFailure { _snackbarEvents.tryEmit("Failed to add 6-day split") }
        }
    }

    fun installExploreProgram(folderName: String, templateRoutines: List<Routine>) {
        viewModelScope.launch {
            val existingFoldersCount = (foldersState.value as? UiState.Success)?.data?.size ?: 0
            val folderResult = repository.createRoutineFolder(
                userId = currentUserId,
                name = folderName.take(60),
                sortOrder = existingFoldersCount,
            )
            folderResult.onSuccess { newFolderId ->
                val baseOrder = currentRoutinesList().size
                templateRoutines.forEachIndexed { idx, routine ->
                    repository.saveRoutine(
                        userId = currentUserId,
                        routine = routine.copy(
                            id = "",
                            userId = currentUserId,
                            folderId = newFolderId,
                            sortOrder = (baseOrder + idx).toLong(),
                        ),
                    )
                }
                _snackbarEvents.tryEmit("Saved \"$folderName\" (${templateRoutines.size} routines)")
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save program")
            }
        }
    }

    // --- CUSTOM EXERCISES (UNLIMITED) ---

    fun createCustomExercise(
        name: String,
        muscleGroup: String,
        secondaryMuscles: List<String>,
        equipment: String,
        exerciseType: ExerciseType,
        instructions: String,
        onCreated: (ExerciseCatalogItem) -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.createCustomExercise(
                userId = currentUserId,
                name = name,
                muscleGroup = muscleGroup,
                secondaryMuscles = secondaryMuscles,
                equipment = equipment,
                exerciseType = exerciseType,
                instructions = instructions,
            ).onSuccess { newId ->
                _snackbarEvents.tryEmit("Custom exercise \"$name\" added")
                onCreated(
                    ExerciseCatalogItem(
                        id = newId,
                        name = name.trim(),
                        muscleGroup = muscleGroup,
                        secondaryMuscles = secondaryMuscles,
                        equipment = equipment,
                        exerciseType = exerciseType,
                        instructions = instructions.trim(),
                        custom = true,
                    )
                )
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to create exercise")
            }
        }
    }

    fun deleteCustomExercise(exerciseId: String) {
        viewModelScope.launch {
            repository.deleteCustomExercise(currentUserId, exerciseId)
                .onSuccess { _snackbarEvents.tryEmit("Custom exercise deleted") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete custom exercise") }
        }
    }

    // --- BODY MEASUREMENTS (UNLIMITED) ---

    fun saveBodyMeasurement(measurement: BodyMeasurement, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addBodyMeasurement(currentUserId, measurement)
                .onSuccess {
                    _snackbarEvents.tryEmit("Body measurement logged")
                    onSaved()
                }
                .onFailure { _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save measurement") }
        }
    }

    fun deleteBodyMeasurement(measurementId: String) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(currentUserId, measurementId)
                .onSuccess { _snackbarEvents.tryEmit("Measurement deleted") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete measurement") }
        }
    }

    // --- WORKOUT HISTORY ---

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            repository.deleteWorkoutLog(currentUserId, workoutId)
                .onSuccess { _snackbarEvents.tryEmit("Workout deleted") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete workout") }
        }
    }

    fun startWorkoutFromLog(log: WorkoutLog) {
        val unit = weightUnit.value
        val activeExercises = log.exercises.map { ex ->
            ActiveExerciseUi(
                uid = UUID.randomUUID().toString(),
                exerciseId = ex.exerciseId,
                exerciseName = ex.exerciseName,
                muscleGroup = ex.muscleGroup,
                equipment = ex.equipment,
                notes = ex.notes,
                restSeconds = defaultRestSeconds.value,
                supersetId = ex.supersetId,
                sets = ex.sets.map { s ->
                    ActiveSetUi(
                        uid = UUID.randomUUID().toString(),
                        setType = s.setTypeEnum,
                        weightText = if (s.weightKg > 0.0) AnalyticsEngine.formatNumber(
                            AnalyticsEngine.kgToDisplay(s.weightKg, unit)
                        ) else "",
                        repsText = if (s.reps > 0L) s.reps.toString() else "",
                        rpeText = if (s.rpe > 0.0) AnalyticsEngine.formatNumber(s.rpe) else "",
                        completed = false,
                    )
                }.ifEmpty { listOf(ActiveSetUi(uid = UUID.randomUUID().toString())) },
            )
        }
        launchActiveWorkout(
            title = log.title,
            routineId = log.routineId,
            notes = "",
            exercises = activeExercises,
        )
    }

    // --- LIVE ACTIVE WORKOUT LOGGER ---

    fun startEmptyWorkout() {
        launchActiveWorkout(
            title = "Quick Workout",
            routineId = "",
            notes = "",
            exercises = emptyList(),
        )
    }

    fun startRoutine(routine: Routine) {
        val unit = weightUnit.value
        val history = currentWorkoutsList()
        val activeExercises = routine.exercises.map { ex ->
            val previousSets = AnalyticsEngine.findPreviousSets(ex.exerciseId, history)
            ActiveExerciseUi(
                uid = UUID.randomUUID().toString(),
                exerciseId = ex.exerciseId,
                exerciseName = ex.exerciseName,
                muscleGroup = ex.muscleGroup,
                equipment = ex.equipment,
                notes = ex.notes,
                restSeconds = ex.restSeconds.toInt().coerceAtLeast(0),
                supersetId = ex.supersetId,
                useRepRange = ex.useRepRange || ex.sets.any { it.targetRepsMax > it.targetReps },
                sets = ex.sets.mapIndexed { idx, s ->
                    val prev = previousSets.getOrNull(idx)
                    val seedWeightKg = if (s.targetWeightKg > 0.0) s.targetWeightKg else (prev?.weightKg ?: 0.0)
                    val seedReps = if (s.targetReps > 0L) s.targetReps else (prev?.reps ?: 0L)
                    ActiveSetUi(
                        uid = UUID.randomUUID().toString(),
                        setType = s.setTypeEnum,
                        weightText = if (seedWeightKg > 0.0) AnalyticsEngine.formatNumber(
                            AnalyticsEngine.kgToDisplay(seedWeightKg, unit)
                        ) else "",
                        repsText = if (seedReps > 0L) seedReps.toString() else "",
                        repsMaxText = if (s.targetRepsMax > 0L) s.targetRepsMax.toString() else "",
                        rpeText = if (s.targetRpe > 0.0) AnalyticsEngine.formatNumber(s.targetRpe) else "",
                        completed = false,
                    )
                }.ifEmpty { listOf(ActiveSetUi(uid = UUID.randomUUID().toString())) },
            )
        }
        launchActiveWorkout(
            title = routine.title,
            routineId = routine.id,
            notes = routine.notes,
            exercises = activeExercises,
        )
    }

    private fun launchActiveWorkout(
        title: String,
        routineId: String,
        notes: String,
        exercises: List<ActiveExerciseUi>,
    ) {
        _activeWorkout.value = ActiveWorkoutState(
            title = title,
            routineId = routineId,
            notes = notes,
            startedAtEpochMs = System.currentTimeMillis(),
            elapsedSeconds = 0L,
            exercises = exercises,
            minimized = false,
        )
        startWorkoutTicker()
    }

    private fun startWorkoutTicker() {
        workoutTickerJob?.cancel()
        workoutTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeWorkout.update { current ->
                    current?.copy(elapsedSeconds = current.elapsedSeconds + 1L)
                }
            }
        }
    }

    fun setWorkoutMinimized(minimized: Boolean) {
        _activeWorkout.update { it?.copy(minimized = minimized) }
    }

    fun updateActiveWorkoutMeta(title: String, notes: String) {
        _activeWorkout.update { it?.copy(title = title.take(80), notes = notes.take(1000)) }
    }

    fun addExercisesToActiveWorkout(items: List<ExerciseCatalogItem>) {
        val unit = weightUnit.value
        val history = currentWorkoutsList()
        val defRest = defaultRestSeconds.value
        _activeWorkout.update { wk ->
            if (wk == null) return@update null
            val added = items.map { item ->
                val prev = AnalyticsEngine.findPreviousSets(item.id, history)
                val initialSets = if (prev.isNotEmpty()) {
                    prev.map { p ->
                        ActiveSetUi(
                            uid = UUID.randomUUID().toString(),
                            setType = p.setTypeEnum,
                            weightText = if (p.weightKg > 0.0) AnalyticsEngine.formatNumber(
                                AnalyticsEngine.kgToDisplay(p.weightKg, unit)
                            ) else "",
                            repsText = if (p.reps > 0L) p.reps.toString() else "",
                        )
                    }
                } else {
                    List(3) { ActiveSetUi(uid = UUID.randomUUID().toString()) }
                }
                ActiveExerciseUi(
                    uid = UUID.randomUUID().toString(),
                    exerciseId = item.id,
                    exerciseName = item.name,
                    muscleGroup = item.muscleGroup,
                    equipment = item.equipment,
                    restSeconds = defRest,
                    sets = initialSets,
                )
            }
            wk.copy(exercises = wk.exercises + added)
        }
    }

    fun replaceActiveExercise(exerciseUid: String, replacement: ExerciseCatalogItem) {
        _activeWorkout.update { wk ->
            wk?.copy(
                exercises = wk.exercises.map { ex ->
                    if (ex.uid == exerciseUid) {
                        ex.copy(
                            exerciseId = replacement.id,
                            exerciseName = replacement.name,
                            muscleGroup = replacement.muscleGroup,
                            equipment = replacement.equipment,
                        )
                    } else ex
                }
            )
        }
    }

    fun removeActiveExercise(exerciseUid: String) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.filterNot { it.uid == exerciseUid })
        }
    }

    fun updateActiveExerciseNotes(exerciseUid: String, notes: String) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map {
                if (it.uid == exerciseUid) it.copy(notes = notes.take(300)) else it
            })
        }
    }

    fun updateActiveExerciseRestSeconds(exerciseUid: String, restSeconds: Int) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map {
                if (it.uid == exerciseUid) it.copy(restSeconds = restSeconds.coerceIn(0, 600)) else it
            })
        }
    }

    fun setActiveExerciseSuperset(exerciseUid: String, supersetId: String) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map {
                if (it.uid == exerciseUid) it.copy(supersetId = supersetId) else it
            })
        }
    }

    fun setActiveExerciseUseRepRange(exerciseUid: String, useRepRange: Boolean) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid == exerciseUid) {
                    val updatedSets = if (useRepRange) {
                        ex.sets.map { s ->
                            val minVal = s.repsText.toIntOrNull() ?: 8
                            val maxVal = s.repsMaxText.toIntOrNull() ?: 0
                            if (maxVal <= minVal) {
                                s.copy(repsMaxText = (minVal + 2).coerceAtLeast(10).toString())
                            } else s
                        }
                    } else ex.sets
                    ex.copy(useRepRange = useRepRange, sets = updatedSets)
                } else ex
            })
        }
    }

    fun addSetToActiveExercise(exerciseUid: String, setType: SetType = SetType.NORMAL) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid == exerciseUid) {
                    val last = ex.sets.lastOrNull()
                    val nextSet = ActiveSetUi(
                        uid = UUID.randomUUID().toString(),
                        setType = setType,
                        weightText = if (setType == SetType.WARMUP) "" else last?.weightText.orEmpty(),
                        repsText = last?.repsText.orEmpty(),
                        repsMaxText = last?.repsMaxText.orEmpty(),
                        rpeText = "",
                        completed = false,
                    )
                    val newSets = if (setType == SetType.WARMUP) {
                        val insertIdx = ex.sets.indexOfFirst { it.setType != SetType.WARMUP }
                            .let { if (it < 0) ex.sets.size else it }
                        ex.sets.toMutableList().also { it.add(insertIdx, nextSet) }
                    } else {
                        ex.sets + nextSet
                    }
                    ex.copy(sets = newSets)
                } else ex
            })
        }
    }

    fun insertWarmUpSetsIntoActiveExercise(exerciseUid: String, warmUpSets: List<ActiveSetUi>) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid == exerciseUid) {
                    val workingSets = ex.sets.filter { it.setType != SetType.WARMUP }
                    ex.copy(sets = warmUpSets + workingSets)
                } else ex
            })
        }
    }

    fun updateActiveSet(
        exerciseUid: String,
        setUid: String,
        weightText: String? = null,
        repsText: String? = null,
        rpeText: String? = null,
        setType: SetType? = null,
        repsMaxText: String? = null,
    ) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid == exerciseUid) {
                    ex.copy(sets = ex.sets.map { s ->
                        if (s.uid == setUid) {
                            s.copy(
                                weightText = weightText ?: s.weightText,
                                repsText = repsText ?: s.repsText,
                                repsMaxText = repsMaxText ?: s.repsMaxText,
                                rpeText = rpeText ?: s.rpeText,
                                setType = setType ?: s.setType,
                            )
                        } else s
                    })
                } else ex
            })
        }
    }

    fun removeSetFromActiveExercise(exerciseUid: String, setUid: String) {
        _activeWorkout.update { wk ->
            wk?.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid == exerciseUid) {
                    val remaining = ex.sets.filterNot { it.uid == setUid }
                    ex.copy(sets = remaining.ifEmpty { listOf(ActiveSetUi(uid = UUID.randomUUID().toString())) })
                } else ex
            })
        }
    }

    fun toggleSetCompleted(exerciseUid: String, setUid: String) {
        val unit = weightUnit.value
        val history = currentWorkoutsList()
        var triggerRestSeconds: Int? = null
        var triggerExerciseName = ""

        _activeWorkout.update { wk ->
            if (wk == null) return@update null
            wk.copy(exercises = wk.exercises.map { ex ->
                if (ex.uid != exerciseUid) return@map ex
                val prior = AnalyticsEngine.computeExerciseRecords(ex.exerciseId, history)
                ex.copy(sets = ex.sets.map { s ->
                    if (s.uid != setUid) return@map s
                    val nowCompleted = !s.completed
                    val wDisplay = s.weightText.toDoubleOrNull() ?: 0.0
                    val wKg = AnalyticsEngine.displayToKg(wDisplay, unit)
                    val reps = s.repsText.toIntOrNull() ?: 0
                    val oneRm = AnalyticsEngine.estimateOneRmKg(wKg, reps)
                    val vol = wKg * reps

                    val isPrW = nowCompleted && s.setType != SetType.WARMUP && wKg > 0.0 && prior.totalSessions > 0 && wKg > prior.heavierWeightKg
                    val isPrRm = nowCompleted && s.setType != SetType.WARMUP && oneRm > 0.0 && prior.totalSessions > 0 && oneRm > prior.bestOneRmKg
                    val isPrV = nowCompleted && s.setType != SetType.WARMUP && vol > 0.0 && prior.totalSessions > 0 && vol > prior.bestSetVolumeKg

                    if (nowCompleted && ex.restSeconds > 0) {
                        triggerRestSeconds = ex.restSeconds
                        triggerExerciseName = ex.exerciseName
                    }

                    s.copy(
                        completed = nowCompleted,
                        prWeight = isPrW,
                        prOneRm = isPrRm,
                        prVolume = isPrV,
                    )
                })
            })
        }

        triggerRestSeconds?.let { secs ->
            startRestTimer(secs, triggerExerciseName)
        }
    }

    // --- REST TIMER ---

    fun startRestTimer(seconds: Int, exerciseName: String = "") {
        val safe = seconds.coerceIn(5, 600)
        restTimerJob?.cancel()
        _restTimer.value = RestTimerState(
            running = true,
            totalSeconds = safe,
            remainingSeconds = safe,
            exerciseName = exerciseName,
        )
        restTimerJob = viewModelScope.launch {
            while (_restTimer.value.remainingSeconds > 0 && _restTimer.value.running) {
                delay(1000L)
                _restTimer.update { state ->
                    val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                    state.copy(remainingSeconds = next, running = next > 0)
                }
            }
            if (_restTimer.value.remainingSeconds == 0) {
                _restFinishedEvents.tryEmit(Unit)
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _restTimer.update { state ->
            if (!state.running) return@update state
            val updatedRemaining = (state.remainingSeconds + deltaSeconds).coerceIn(1, 600)
            val updatedTotal = maxOf(state.totalSeconds, updatedRemaining)
            state.copy(remainingSeconds = updatedRemaining, totalSeconds = updatedTotal)
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _restTimer.value = RestTimerState(running = false, remainingSeconds = 0, totalSeconds = 0)
    }

    fun discardActiveWorkout() {
        workoutTickerJob?.cancel()
        skipRestTimer()
        _activeWorkout.value = null
        _snackbarEvents.tryEmit("Workout discarded")
    }

    fun finishActiveWorkout(
        finalTitle: String,
        finalNotes: String,
        updateSourceRoutine: Boolean,
        onFinished: (WorkoutLog) -> Unit = {},
    ) {
        val active = _activeWorkout.value ?: return
        val unit = weightUnit.value
        val history = currentWorkoutsList()

        val rawLoggedExercises = active.exercises.mapNotNull { ex ->
            val sets = ex.sets.mapNotNull { s ->
                val weightDisplay = s.weightText.toDoubleOrNull() ?: 0.0
                val reps = s.repsText.toLongOrNull() ?: 0L
                val rpe = s.rpeText.toDoubleOrNull() ?: 0.0
                if (!s.completed && weightDisplay == 0.0 && reps == 0L) return@mapNotNull null
                LoggedSet(
                    setType = s.setType.name,
                    weightKg = AnalyticsEngine.displayToKg(weightDisplay, unit),
                    reps = reps,
                    rpe = rpe,
                    completed = s.completed,
                )
            }
            if (sets.isEmpty()) return@mapNotNull null
            LoggedExercise(
                exerciseId = ex.exerciseId,
                exerciseName = ex.exerciseName,
                muscleGroup = ex.muscleGroup,
                equipment = ex.equipment,
                notes = ex.notes,
                supersetId = ex.supersetId,
                sets = sets,
            )
        }

        val (prAnnotatedExercises, prCount) = AnalyticsEngine.annotatePrsForLoggedExercises(
            rawLoggedExercises,
            history,
        )

        val completedSets = prAnnotatedExercises.flatMap { it.sets }.filter { it.completed }
        val totalVolumeKg = completedSets.sumOf { it.weightKg * it.reps }
        val totalReps = completedSets.sumOf { it.reps }
        val muscles = prAnnotatedExercises
            .filter { ex -> ex.sets.any { it.completed } }
            .map { it.muscleGroup }
            .distinct()

        val log = WorkoutLog(
            userId = currentUserId,
            title = finalTitle.trim().ifEmpty { "Workout" }.take(80),
            routineId = active.routineId,
            notes = finalNotes.trim().take(1000),
            startedAtEpochMs = active.startedAtEpochMs,
            durationSeconds = active.elapsedSeconds.coerceAtLeast(1L),
            totalVolumeKg = totalVolumeKg,
            totalSets = completedSets.size.toLong(),
            totalReps = totalReps,
            prCount = prCount.toLong(),
            muscleGroups = muscles,
            exercises = prAnnotatedExercises,
        )

        viewModelScope.launch {
            repository.saveWorkoutLog(currentUserId, log)
                .onSuccess { newId ->
                    if (updateSourceRoutine && active.routineId.isNotBlank()) {
                        val existing = currentRoutinesList().firstOrNull { it.id == active.routineId }
                        if (existing != null) {
                            val updatedRoutine = existing.copy(
                                exercises = active.exercises.map { ex ->
                                    RoutineExercise(
                                        exerciseId = ex.exerciseId,
                                        exerciseName = ex.exerciseName,
                                        muscleGroup = ex.muscleGroup,
                                        equipment = ex.equipment,
                                        notes = ex.notes,
                                        restSeconds = ex.restSeconds.toLong(),
                                        supersetId = ex.supersetId,
                                        useRepRange = ex.useRepRange,
                                        sets = ex.sets.map { s ->
                                            RoutineSet(
                                                setType = s.setType.name,
                                                targetWeightKg = AnalyticsEngine.displayToKg(
                                                    s.weightText.toDoubleOrNull() ?: 0.0,
                                                    unit,
                                                ),
                                                targetReps = s.repsText.toLongOrNull() ?: 0L,
                                                targetRepsMax = s.repsMaxText.toLongOrNull() ?: 0L,
                                                targetRpe = s.rpeText.toDoubleOrNull() ?: 0.0,
                                            )
                                        },
                                    )
                                }
                            )
                            repository.saveRoutine(currentUserId, updatedRoutine)
                        }
                    }
                    workoutTickerJob?.cancel()
                    skipRestTimer()
                    _activeWorkout.value = null
                    val prSuffix = if (prCount > 0) " · $prCount PR${if (prCount > 1) "s" else ""}!" else ""
                    _snackbarEvents.tryEmit("Workout saved$prSuffix")
                    onFinished(log.copy(id = newId))
                }
                .onFailure {
                    _snackbarEvents.tryEmit(it.localizedMessage ?: "Failed to save workout")
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        workoutTickerJob?.cancel()
        restTimerJob?.cancel()
    }

    private companion object {
        const val TAG = "IronLogVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
