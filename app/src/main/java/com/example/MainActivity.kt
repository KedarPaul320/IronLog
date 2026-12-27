package com.example

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.getFirebaseAuthOrNull
import com.example.data.firebase.getFirebaseStringOrNull
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.health.HealthConnectManager
import com.example.data.local.LocalRoomIronLogRepository
import kotlinx.coroutines.Dispatchers
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.RestTimerState
import com.example.data.model.Routine
import com.example.data.model.UiState
import com.example.data.repository.IronLogRepository
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyIcons
import com.example.ui.components.PlateCalculatorDialog
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BodyMeasurementsScreen
import com.example.ui.screens.ExerciseLibraryScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HevySettingsScreen
import com.example.ui.screens.HevyStatisticsHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingResult
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.RoutineDetailScreen
import com.example.ui.screens.RoutineEditorScreen
import com.example.ui.screens.TrainingCalendarScreen
import com.example.ui.screens.WorkoutSettingsPrefs
import com.example.ui.screens.WorkoutTabScreen
import com.example.ui.theme.IronLogTheme
import com.example.ui.theme.SetCompletedGreen
import com.example.viewmodel.IronLogViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.themeDataStore by preferencesDataStore(name = "ironlog_ui_prefs")
private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed_v3")
private val REST_VIBRATION_KEY = booleanPreferencesKey("rest_timer_vibration")
private val FIRST_DAY_SUNDAY_KEY = booleanPreferencesKey("first_day_sunday")
private val PREV_SAME_ROUTINE_KEY = booleanPreferencesKey("prev_values_same_routine")
private val KEEP_AWAKE_KEY = booleanPreferencesKey("keep_awake_workout")
private val PLATE_CALC_ENABLED_KEY = booleanPreferencesKey("plate_calc_enabled")
private val SMART_SUPERSET_KEY = booleanPreferencesKey("smart_superset_scrolling")
private val INLINE_TIMER_KEY = booleanPreferencesKey("inline_timer_enabled")
private val LIVE_PR_NOTIFY_KEY = booleanPreferencesKey("live_pr_notifications")

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    WORKOUT("Workout", HevyIcons.WorkoutTabSelected, HevyIcons.WorkoutTab, "nav_tab_workout"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_profile"),
}

private sealed interface SubDestination {
    data object None : SubDestination
    data class RoutineDetail(val routineId: String) : SubDestination
    data class RoutineEditor(val routine: Routine, val returnToDetailId: String? = null) : SubDestination
    data object Explore : SubDestination
    data object ExerciseLibrary : SubDestination
    data object Statistics : SubDestination
    data object BodyMeasurements : SubDestination
    data object Calendar : SubDestination
    data object Settings : SubDestination
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val darkTheme by remember(context) {
                context.themeDataStore.data.map { prefs -> prefs[DARK_THEME_KEY] ?: true }
            }.collectAsStateWithLifecycle(initialValue = true)

            val workoutPrefs by remember(context) {
                context.themeDataStore.data.map { prefs ->
                    WorkoutSettingsPrefs(
                        restTimerVibration = prefs[REST_VIBRATION_KEY] ?: true,
                        firstDaySunday = prefs[FIRST_DAY_SUNDAY_KEY] ?: true,
                        previousValuesSameRoutine = prefs[PREV_SAME_ROUTINE_KEY] ?: false,
                        keepAwakeDuringWorkout = prefs[KEEP_AWAKE_KEY] ?: true,
                        plateCalculatorEnabled = prefs[PLATE_CALC_ENABLED_KEY] ?: true,
                        smartSupersetScrolling = prefs[SMART_SUPERSET_KEY] ?: true,
                        inlineTimerEnabled = prefs[INLINE_TIMER_KEY] ?: true,
                        livePrNotifications = prefs[LIVE_PR_NOTIFY_KEY] ?: true,
                    )
                }
            }.collectAsStateWithLifecycle(initialValue = WorkoutSettingsPrefs())

            val onboardingCompleted by remember(context) {
                context.themeDataStore.data.map<_, Boolean?> { prefs ->
                    prefs[ONBOARDING_COMPLETED_KEY] ?: false
                }
            }.collectAsStateWithLifecycle(initialValue = null)

            IronLogTheme(darkTheme = darkTheme) {
                if (onboardingCompleted != null) {
                    AppContent(
                        onboardingCompleted = onboardingCompleted == true,
                        onSetOnboardingCompleted = { completed ->
                            scope.launch {
                                context.themeDataStore.edit { it[ONBOARDING_COMPLETED_KEY] = completed }
                            }
                        },
                        darkThemeEnabled = darkTheme,
                        workoutPrefs = workoutPrefs,
                        onUpdateWorkoutPrefs = { updated ->
                            scope.launch {
                                context.themeDataStore.edit { p ->
                                    p[REST_VIBRATION_KEY] = updated.restTimerVibration
                                    p[FIRST_DAY_SUNDAY_KEY] = updated.firstDaySunday
                                    p[PREV_SAME_ROUTINE_KEY] = updated.previousValuesSameRoutine
                                    p[KEEP_AWAKE_KEY] = updated.keepAwakeDuringWorkout
                                    p[PLATE_CALC_ENABLED_KEY] = updated.plateCalculatorEnabled
                                    p[SMART_SUPERSET_KEY] = updated.smartSupersetScrolling
                                    p[INLINE_TIMER_KEY] = updated.inlineTimerEnabled
                                    p[LIVE_PR_NOTIFY_KEY] = updated.livePrNotifications
                                }
                            }
                        },
                        onToggleDarkTheme = { enabled ->
                            scope.launch {
                                context.themeDataStore.edit { it[DARK_THEME_KEY] = enabled }
                            }
                        },
                    )
                }
            }
        }
    }
}

private enum class AuthFlowStage {
    WELCOME,
    ONBOARDING,
}

@Composable
private fun AppContent(
    onboardingCompleted: Boolean,
    onSetOnboardingCompleted: (Boolean) -> Unit,
    darkThemeEnabled: Boolean,
    workoutPrefs: WorkoutSettingsPrefs,
    onUpdateWorkoutPrefs: (WorkoutSettingsPrefs) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val auth = remember(context) { getFirebaseAuthOrNull(context) }
    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    val user = currentUser
    val isSignedIn = user != null
    val sessionKey = user?.uid ?: LOCAL_USER_ID

    var showWelcomeAfterLogout by remember { mutableStateOf(false) }
    var authStage by remember { mutableStateOf(AuthFlowStage.WELCOME) }
    var suggestedUsername by remember { mutableStateOf("") }
    var pendingOnboardingResult by remember { mutableStateOf<OnboardingResult?>(null) }

    if (!onboardingCompleted || showWelcomeAfterLogout) {
        when (authStage) {
            AuthFlowStage.WELCOME -> {
                AuthScreen(
                    hasCompletedOnboardingBefore = onboardingCompleted,
                    onStartOnboarding = { suggested ->
                        suggestedUsername = suggested
                        authStage = AuthFlowStage.ONBOARDING
                    },
                    onLoginCompletedDirect = { _ ->
                        // Returning user: preserve their saved units, weight, and profile name
                        showWelcomeAfterLogout = false
                        onSetOnboardingCompleted(true)
                    },
                )
            }

            AuthFlowStage.ONBOARDING -> {
                OnboardingWizardScreen(
                    initialSuggestedUsername = suggestedUsername,
                    onBackToWelcome = { authStage = AuthFlowStage.WELCOME },
                    onFinishOnboarding = { result ->
                        pendingOnboardingResult = result
                        authStage = AuthFlowStage.WELCOME
                        showWelcomeAfterLogout = false
                        onSetOnboardingCompleted(true)
                    },
                )
            }
        }
        return
    }

    key(sessionKey) {
        IronLogAppShell(
            currentUserId = sessionKey,
            isSignedIn = isSignedIn,
            googleDisplayName = user?.displayName,
            pendingOnboardingResult = pendingOnboardingResult,
            onConsumeOnboardingResult = { pendingOnboardingResult = null },
            onLogoutToLoginScreen = {
                authStage = AuthFlowStage.WELCOME
                showWelcomeAfterLogout = true
            },
            darkThemeEnabled = darkThemeEnabled,
            workoutPrefs = workoutPrefs,
            onUpdateWorkoutPrefs = onUpdateWorkoutPrefs,
            onToggleDarkTheme = onToggleDarkTheme,
        )
    }
}

private const val LOCAL_USER_ID = "local_device"

@Composable
private fun IronLogAppShell(
    currentUserId: String,
    isSignedIn: Boolean,
    googleDisplayName: String?,
    pendingOnboardingResult: OnboardingResult?,
    onConsumeOnboardingResult: () -> Unit,
    onLogoutToLoginScreen: () -> Unit,
    darkThemeEnabled: Boolean,
    workoutPrefs: WorkoutSettingsPrefs,
    onUpdateWorkoutPrefs: (WorkoutSettingsPrefs) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: IronLogViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = getFirebaseStringOrNull(app, "firestore_database_id")
                val dataSource = if (isSignedIn && databaseId != null) {
                    val db = FirebaseFirestore.getInstance(databaseId)
                    IronLogRepository(db)
                } else {
                    LocalRoomIronLogRepository(app)
                }
                IronLogViewModel(
                    repository = dataSource,
                    currentUserId = currentUserId,
                    googleDisplayName = googleDisplayName,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val foldersState by viewModel.foldersState.collectAsStateWithLifecycle()
    val routinesState by viewModel.routinesState.collectAsStateWithLifecycle()
    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val measurementsState by viewModel.measurementsState.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val weightUnit by viewModel.weightUnit.collectAsStateWithLifecycle()
    val measurementUnit by viewModel.measurementUnit.collectAsStateWithLifecycle()
    val rpeEnabled by viewModel.rpeEnabled.collectAsStateWithLifecycle()
    val defaultRestSeconds by viewModel.defaultRestSeconds.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, pendingOnboardingResult) {
        val result = pendingOnboardingResult ?: return@LaunchedEffect
        viewModel.applyOnboardingProfile(
            username = result.username,
            weightUnit = result.weightUnit,
            measurementUnit = result.measurementUnit,
            initialWeightKg = result.initialWeightKg,
        )
        onConsumeOnboardingResult()
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(viewModel, workoutPrefs.restTimerVibration) {
        viewModel.restFinishedEvents.collect {
            if (workoutPrefs.restTimerVibration) {
                triggerRestFinishedHaptic(context)
            }
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.WORKOUT) }
    var subDestination by remember { mutableStateOf<SubDestination>(SubDestination.None) }
    var showStandalonePlateCalc by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val folders = (foldersState as? UiState.Success)?.data.orEmpty()
    val routines = (routinesState as? UiState.Success)?.data.orEmpty()
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()

    // Apply Keep Screen Awake flag while an active workout is running
    val currentActive = activeWorkout
    val keepScreenAwakeNow = currentActive != null && !currentActive.minimized && workoutPrefs.keepAwakeDuringWorkout
    DisposableEffect(context, keepScreenAwakeNow) {
        val window = (context as? Activity)?.window
        if (keepScreenAwakeNow) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Fullscreen Active Workout Overlay (when running and not minimized)
    if (currentActive != null && !currentActive.minimized) {
        ActiveWorkoutScreen(
            workout = currentActive,
            restTimer = restTimer,
            workoutsHistory = workouts,
            allExercises = allExercises,
            weightUnit = weightUnit,
            rpeEnabled = rpeEnabled,
            workoutPrefs = workoutPrefs,
            onMinimize = { viewModel.setWorkoutMinimized(true) },
            onAddExercises = { viewModel.addExercisesToActiveWorkout(it) },
            onReplaceExercise = { uid, item -> viewModel.replaceActiveExercise(uid, item) },
            onRemoveExercise = { viewModel.removeActiveExercise(it) },
            onUpdateExerciseNotes = { uid, notes -> viewModel.updateActiveExerciseNotes(uid, notes) },
            onUpdateExerciseRest = { uid, sec -> viewModel.updateActiveExerciseRestSeconds(uid, sec) },
            onSetSuperset = { uid, group -> viewModel.setActiveExerciseSuperset(uid, group) },
            onSetExerciseUseRepRange = { uid, useRange -> viewModel.setActiveExerciseUseRepRange(uid, useRange) },
            onAddSet = { uid, setType -> viewModel.addSetToActiveExercise(uid, setType) },
            onInsertWarmUps = { uid, warmUps -> viewModel.insertWarmUpSetsIntoActiveExercise(uid, warmUps) },
            onUpdateSet = { exUid, setUid, w, r, rpe, type, rMax ->
                viewModel.updateActiveSet(exUid, setUid, w, r, rpe, type, rMax)
            },
            onRemoveSet = { exUid, setUid -> viewModel.removeSetFromActiveExercise(exUid, setUid) },
            onToggleSetCompleted = { exUid, setUid -> viewModel.toggleSetCompleted(exUid, setUid) },
            onStartManualRestTimer = { sec -> viewModel.startRestTimer(sec, "Manual Rest") },
            onAdjustRestTimer = { viewModel.adjustRestTimer(it) },
            onSkipRestTimer = { viewModel.skipRestTimer() },
            onFinishWorkout = { title, notes, updateRoutine ->
                viewModel.finishActiveWorkout(title, notes, updateRoutine) { savedWorkout ->
                    scope.launch(Dispatchers.IO) {
                        HealthConnectManager.syncWorkout(context, savedWorkout)
                    }
                    selectedTab = MainTab.HOME
                }
            },
            onDiscardWorkout = { viewModel.discardActiveWorkout() },
            onCreateCustomExercise = { name, muscle, sec, eq, type, inst, cb ->
                viewModel.createCustomExercise(name, muscle, sec, eq, type, inst, cb)
            },
        )
        return
    }

    // Secondary Fullscreen Sub-Destinations
    val displayName = profile?.displayName?.ifBlank { "Athlete" } ?: "Athlete"
    when (val dest = subDestination) {
        is SubDestination.RoutineDetail -> {
            val routine = routines.find { it.id == dest.routineId }
            if (routine == null) {
                subDestination = SubDestination.None
            } else {
                RoutineDetailScreen(
                    routine = routine,
                    creatorName = displayName,
                    workouts = workouts,
                    weightUnit = weightUnit,
                    allExercises = allExercises,
                    onStartRoutine = {
                        subDestination = SubDestination.None
                        viewModel.startRoutine(routine)
                    },
                    onEditRoutine = {
                        subDestination = SubDestination.RoutineEditor(
                            routine = routine,
                            returnToDetailId = routine.id,
                        )
                    },
                    onDuplicateRoutine = { viewModel.duplicateRoutine(routine) },
                    onDeleteRoutine = {
                        viewModel.deleteRoutine(routine.id)
                        subDestination = SubDestination.None
                    },
                    onBack = { subDestination = SubDestination.None },
                )
                return
            }
        }

        is SubDestination.RoutineEditor -> {
            RoutineEditorScreen(
                initialRoutine = dest.routine,
                folders = folders,
                allExercises = allExercises,
                weightUnit = weightUnit,
                defaultRestSeconds = defaultRestSeconds,
                onSave = { updated ->
                    viewModel.saveRoutine(updated) {
                        subDestination = dest.returnToDetailId?.let { SubDestination.RoutineDetail(it) }
                            ?: SubDestination.None
                    }
                },
                onCreateCustomExercise = { name, muscle, sec, eq, type, inst, cb ->
                    viewModel.createCustomExercise(name, muscle, sec, eq, type, inst, cb)
                },
                onBack = {
                    subDestination = dest.returnToDetailId?.let { SubDestination.RoutineDetail(it) }
                        ?: SubDestination.None
                },
            )
            return
        }

        SubDestination.Explore -> {
            ExploreScreen(
                onSaveProgram = { folderName, templateRoutines ->
                    viewModel.installExploreProgram(folderName, templateRoutines)
                    subDestination = SubDestination.None
                },
                onSaveRoutine = { routine ->
                    viewModel.saveRoutine(
                        routine.copy(
                            id = "",
                            userId = viewModel.currentUserId,
                            sortOrder = routines.size.toLong(),
                        )
                    )
                },
                onStartRoutine = { routine ->
                    subDestination = SubDestination.None
                    viewModel.startRoutine(routine)
                },
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.ExerciseLibrary -> {
            ExerciseLibraryScreen(
                allExercises = allExercises,
                workouts = workouts,
                weightUnit = weightUnit,
                pickerMode = false,
                onCreateCustomExercise = { name, muscle, sec, eq, type, inst, cb ->
                    viewModel.createCustomExercise(name, muscle, sec, eq, type, inst, cb)
                },
                onDeleteCustomExercise = { viewModel.deleteCustomExercise(it) },
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.Statistics -> {
            HevyStatisticsHubScreen(
                workouts = workouts,
                weightUnit = weightUnit,
                firstDaySunday = workoutPrefs.firstDaySunday,
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.BodyMeasurements -> {
            BodyMeasurementsScreen(
                measurements = measurements,
                weightUnit = weightUnit,
                measurementUnit = measurementUnit,
                onAddMeasurement = { measurement ->
                    viewModel.saveBodyMeasurement(measurement) {
                        scope.launch(Dispatchers.IO) {
                            HealthConnectManager.syncMeasurement(context, measurement)
                        }
                    }
                },
                onDeleteMeasurement = { viewModel.deleteBodyMeasurement(it) },
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.Calendar -> {
            TrainingCalendarScreen(
                workouts = workouts,
                weightUnit = weightUnit,
                firstDaySunday = workoutPrefs.firstDaySunday,
                onRepeatWorkout = { log ->
                    subDestination = SubDestination.None
                    viewModel.startWorkoutFromLog(log)
                },
                onDeleteWorkout = { viewModel.deleteWorkout(it) },
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.Settings -> {
            val allStreams = listOf(profileState, foldersState, routinesState, workoutsState)
            val syncStatusLabel = when {
                !isSignedIn -> "Sign in"
                allStreams.any { it is UiState.Error && it.message.contains("PERMISSION_DENIED", ignoreCase = true) } ->
                    "Denied · Tap to retry"
                allStreams.any { it is UiState.Error } -> "Error · Tap to retry"
                allStreams.any { it is UiState.Loading } -> "Syncing…"
                else -> "Synced"
            }
            HevySettingsScreen(
                displayName = displayName,
                weightUnit = weightUnit,
                measurementUnit = measurementUnit,
                defaultRestSeconds = defaultRestSeconds,
                rpeEnabled = rpeEnabled,
                darkThemeEnabled = darkThemeEnabled,
                workoutPrefs = workoutPrefs,
                isSignedIn = isSignedIn,
                cloudSyncStatusLabel = syncStatusLabel,
                workouts = workouts,
                routines = routines,
                onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                onUpdateWeightUnit = { viewModel.updateWeightUnit(it) },
                onUpdateMeasurementUnit = { viewModel.updateMeasurementUnit(it) },
                onUpdateDefaultRest = { viewModel.updateDefaultRestSeconds(it) },
                onUpdateRpeEnabled = { viewModel.updateRpeEnabled(it) },
                onUpdateWorkoutPrefs = onUpdateWorkoutPrefs,
                onToggleDarkTheme = onToggleDarkTheme,
                onSignInWithGoogle = {
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Signed in with Google — Cloud Sync enabled")
                            }
                        },
                        onAuthError = { msg ->
                            scope.launch {
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                        scope = scope,
                    )
                },
                onRetrySync = {
                    viewModel.retrySync()
                    scope.launch {
                        snackbarHostState.showSnackbar("Refreshing Cloud Sync session…")
                    }
                },
                onSignOut = {
                    subDestination = SubDestination.None
                    signOutUser(credentialManager, scope) {
                        onLogoutToLoginScreen()
                    }
                },
                onBack = { subDestination = SubDestination.None },
            )
            return
        }

        SubDestination.None -> Unit
    }

    // Adaptive Layout: Bottom NavigationBar on Compact, Side NavigationRail on Medium/Expanded
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Spacer(Modifier.weight(0.2f))
                    MainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier.testTag(tab.tag),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        AnimatedVisibility(visible = currentActive != null && currentActive.minimized) {
                            currentActive?.let { wk ->
                                MinimizedWorkoutBanner(
                                    workout = wk,
                                    restTimer = restTimer,
                                    onResume = { viewModel.setWorkoutMinimized(false) },
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    MainTabBody(
                        selectedTab = selectedTab,
                        profile = profile,
                        foldersState = foldersState,
                        routinesState = routinesState,
                        workoutsState = workoutsState,
                        workouts = workouts,
                        measurements = measurements,
                        weightUnit = weightUnit,
                        isSignedIn = isSignedIn,
                        googlePhotoUrl = remember(currentUserId, isSignedIn) {
                            getFirebaseAuthOrNull(context)?.currentUser?.photoUrl?.toString()
                                ?.replace("=s96-c", "=s256-c")
                        },
                        routinesCount = routines.size,
                        contentBottomPadding = innerPadding,
                        onSelectTab = { selectedTab = it },
                        onOpenSubDestination = { subDestination = it },
                        onOpenPlateCalculator = { showStandalonePlateCalc = true },
                        viewModel = viewModel,
                    )
                }
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Column {
                        AnimatedVisibility(visible = currentActive != null && currentActive.minimized) {
                            currentActive?.let { wk ->
                                MinimizedWorkoutBanner(
                                    workout = wk,
                                    restTimer = restTimer,
                                    onResume = { viewModel.setWorkoutMinimized(false) },
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(top = 4.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    val contentColor = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedTab = tab }
                                            .padding(vertical = 6.dp)
                                            .testTag(tab.tag),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = contentColor,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = contentColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding()),
                ) {
                    MainTabBody(
                        selectedTab = selectedTab,
                        profile = profile,
                        foldersState = foldersState,
                        routinesState = routinesState,
                        workoutsState = workoutsState,
                        workouts = workouts,
                        measurements = measurements,
                        weightUnit = weightUnit,
                        isSignedIn = isSignedIn,
                        googlePhotoUrl = remember(currentUserId, isSignedIn) {
                            getFirebaseAuthOrNull(context)?.currentUser?.photoUrl?.toString()
                                ?.replace("=s96-c", "=s256-c")
                        },
                        routinesCount = routines.size,
                        contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        onSelectTab = { selectedTab = it },
                        onOpenSubDestination = { subDestination = it },
                        onOpenPlateCalculator = { showStandalonePlateCalc = true },
                        viewModel = viewModel,
                    )
                }
            }
        }
    }

    if (showStandalonePlateCalc) {
        PlateCalculatorDialog(
            initialWeightDisplay = if (weightUnit == com.example.data.model.WeightUnit.KG) 100.0 else 225.0,
            weightUnit = weightUnit,
            onDismiss = { showStandalonePlateCalc = false },
        )
    }
}

@Composable
private fun MainTabBody(
    selectedTab: MainTab,
    profile: com.example.data.model.UserProfile?,
    foldersState: UiState<List<com.example.data.model.RoutineFolder>>,
    routinesState: UiState<List<Routine>>,
    workoutsState: UiState<List<com.example.data.model.WorkoutLog>>,
    workouts: List<com.example.data.model.WorkoutLog>,
    measurements: List<com.example.data.model.BodyMeasurement>,
    weightUnit: com.example.data.model.WeightUnit,
    isSignedIn: Boolean,
    googlePhotoUrl: String? = null,
    routinesCount: Int,
    contentBottomPadding: PaddingValues,
    onSelectTab: (MainTab) -> Unit,
    onOpenSubDestination: (SubDestination) -> Unit,
    onOpenPlateCalculator: () -> Unit,
    viewModel: IronLogViewModel,
) {
    when (selectedTab) {
        MainTab.HOME -> {
            HomeScreen(
                profile = profile,
                workoutsState = workoutsState,
                weightUnit = weightUnit,
                onJumpToWorkoutTab = { onSelectTab(MainTab.WORKOUT) },
                onOpenCalendar = { onOpenSubDestination(SubDestination.Calendar) },
                onRepeatWorkout = { viewModel.startWorkoutFromLog(it) },
                onDeleteWorkout = { viewModel.deleteWorkout(it) },
                onRetrySync = { viewModel.retrySync() },
                contentBottomPadding = contentBottomPadding,
            )
        }

        MainTab.WORKOUT -> {
            WorkoutTabScreen(
                foldersState = foldersState,
                routinesState = routinesState,
                onStartEmptyWorkout = { viewModel.startEmptyWorkout() },
                onStartRoutine = { viewModel.startRoutine(it) },
                onOpenRoutineDetail = { onOpenSubDestination(SubDestination.RoutineDetail(it.id)) },
                onCreateNewRoutine = { folderId ->
                    onOpenSubDestination(
                        SubDestination.RoutineEditor(
                            Routine(
                                userId = viewModel.currentUserId,
                                folderId = folderId,
                                sortOrder = routinesCount.toLong(),
                            )
                        )
                    )
                },
                onEditRoutine = { onOpenSubDestination(SubDestination.RoutineEditor(it)) },
                onDuplicateRoutine = { viewModel.duplicateRoutine(it) },
                onDeleteRoutine = { viewModel.deleteRoutine(it) },
                onMoveRoutine = { r, fId -> viewModel.moveRoutineToFolder(r, fId) },
                onCreateFolder = { viewModel.createFolder(it) },
                onRenameFolder = { fId, name -> viewModel.renameFolder(fId, name) },
                onDeleteFolder = { viewModel.deleteFolder(it) },
                onInstallSixDaySplit = { viewModel.installSixDayPplSplit() },
                onOpenExploreExercises = { onOpenSubDestination(SubDestination.Explore) },
                onOpenPlateCalculator = onOpenPlateCalculator,
                onRetrySync = { viewModel.retrySync() },
                contentBottomPadding = contentBottomPadding,
            )
        }

        MainTab.PROFILE -> {
            ProfileTabScreen(
                profile = profile,
                workouts = workouts,
                measurements = measurements,
                weightUnit = weightUnit,
                isSignedIn = isSignedIn,
                photoUrl = googlePhotoUrl,
                onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                onOpenSettings = { onOpenSubDestination(SubDestination.Settings) },
                onOpenStatistics = { onOpenSubDestination(SubDestination.Statistics) },
                onOpenExercises = { onOpenSubDestination(SubDestination.ExerciseLibrary) },
                onOpenMeasures = { onOpenSubDestination(SubDestination.BodyMeasurements) },
                onOpenCalendar = { onOpenSubDestination(SubDestination.Calendar) },
                onStartTracking = { onSelectTab(MainTab.WORKOUT) },
                onRepeatWorkout = { viewModel.startWorkoutFromLog(it) },
                onDeleteWorkout = { viewModel.deleteWorkout(it) },
                contentBottomPadding = contentBottomPadding,
            )
        }
    }
}

@Composable
private fun MinimizedWorkoutBanner(
    workout: ActiveWorkoutState,
    restTimer: RestTimerState,
    onResume: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onResume() }
            .testTag("resume_active_workout_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(SetCompletedGreen),
                )
                Column {
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val subtitle = buildString {
                        append("Workout in progress · ")
                        append(AnalyticsEngine.formatTimerClock(workout.elapsedSeconds))
                        if (restTimer.running) {
                            append(" · Rest ")
                            append(AnalyticsEngine.formatTimerClock(restTimer.remainingSeconds.toLong()))
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(10.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Resume", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun triggerRestFinishedHaptic(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(250L)
            }
        }
    } catch (_: Exception) {
        // Ignore on devices without vibrator hardware
    }
}
