package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.BuildConfig
import com.example.data.health.HealthConnectAvailability
import com.example.data.health.HealthConnectManager
import com.example.data.model.MeasurementUnit
import com.example.data.model.Routine
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.updates.GitHubReleaseChecker
import com.example.data.updates.UpdateCheckResult
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyIcons
import com.example.ui.theme.PrGold
import com.example.ui.theme.SetCompletedGreen
import kotlinx.coroutines.launch

data class WorkoutSettingsPrefs(
    val restTimerVibration: Boolean = true,
    val firstDaySunday: Boolean = true,
    val previousValuesSameRoutine: Boolean = false,
    val keepAwakeDuringWorkout: Boolean = true,
    val plateCalculatorEnabled: Boolean = true,
    val smartSupersetScrolling: Boolean = true,
    val inlineTimerEnabled: Boolean = true,
    val livePrNotifications: Boolean = true,
)

private enum class SettingsSubPage {
    MAIN,
    PROFILE,
    WORKOUTS,
    UNITS,
    EXPORT,
    GETTING_STARTED,
    ROUTINE_HELP,
    UPDATES,
}

/**
 * Full-Screen Categorized Hevy Settings matching recording 04:17–04:46:
 * - Account (Profile, Cloud Sync)
 * - Preferences (Workouts -> all Workout Settings toggles, Units, Dark Theme, Export Data)
 * - Guides (Getting Started Guide, Routine Help)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevySettingsScreen(
    displayName: String,
    weightUnit: WeightUnit,
    measurementUnit: MeasurementUnit,
    defaultRestSeconds: Int,
    rpeEnabled: Boolean,
    darkThemeEnabled: Boolean,
    workoutPrefs: WorkoutSettingsPrefs,
    isSignedIn: Boolean,
    cloudSyncStatusLabel: String? = null,
    workouts: List<WorkoutLog>,
    routines: List<Routine>,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateWeightUnit: (WeightUnit) -> Unit,
    onUpdateMeasurementUnit: (MeasurementUnit) -> Unit,
    onUpdateDefaultRest: (Int) -> Unit,
    onUpdateRpeEnabled: (Boolean) -> Unit,
    onUpdateWorkoutPrefs: (WorkoutSettingsPrefs) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onRetrySync: () -> Unit = {},
    onSignOut: () -> Unit,
    onBack: () -> Unit,
) {
    var subPage by remember { mutableStateOf(SettingsSubPage.MAIN) }
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val settingsScope = rememberCoroutineScope()
    val hcAvailability = remember(context) { HealthConnectManager.getAvailability(context) }
    var hcGrantedCount by remember { mutableStateOf(0) }
    val hcTotalCount = remember { HealthConnectManager.REQUIRED_PERMISSIONS.size }

    fun refreshHealthConnectStatus() {
        if (hcAvailability != HealthConnectAvailability.AVAILABLE) return
        settingsScope.launch {
            val granted = HealthConnectManager.getGrantedPermissions(context)
            hcGrantedCount = granted.intersect(HealthConnectManager.REQUIRED_PERMISSIONS).size
        }
    }

    DisposableEffect(lifecycleOwner, hcAvailability) {
        refreshHealthConnectStatus()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshHealthConnectStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hcPermissionLauncher = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        rememberLauncherForActivityResult(
            contract = PermissionController.createRequestPermissionResultContract(),
        ) { granted ->
            hcGrantedCount = granted.intersect(HealthConnectManager.REQUIRED_PERMISSIONS).size
        }
    } else {
        null
    }

    BackHandler {
        if (subPage == SettingsSubPage.MAIN) onBack() else subPage = SettingsSubPage.MAIN
    }

    val topTitle = when (subPage) {
        SettingsSubPage.MAIN -> "Settings"
        SettingsSubPage.PROFILE -> "Profile"
        SettingsSubPage.WORKOUTS -> "Workout Settings"
        SettingsSubPage.UNITS -> "Units"
        SettingsSubPage.EXPORT -> "Export Data"
        SettingsSubPage.GETTING_STARTED -> "How to get started"
        SettingsSubPage.ROUTINE_HELP -> "Routine Help"
        SettingsSubPage.UPDATES -> "App Updates"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(topTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(
                        onClick = { if (subPage == SettingsSubPage.MAIN) onBack() else subPage = SettingsSubPage.MAIN },
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (subPage) {
                    SettingsSubPage.MAIN -> {
                        // Top IRONLOG PRO · Unlocked header matching Hevy Settings 04:17 (no paywall)
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "IRONLOG",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Surface(
                                        color = PrGold,
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "PRO",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Surface(
                                    color = SetCompletedGreen.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SetCompletedGreen,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Unlocked",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SetCompletedGreen,
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text("Account", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            Column {
                                SettingsRow(
                                    icon = Icons.Filled.Person,
                                    label = "Profile",
                                    trailingText = displayName,
                                    onClick = { subPage = SettingsSubPage.PROFILE },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.Filled.CloudSync,
                                    label = "Cloud Sync (Google)",
                                    trailingText = cloudSyncStatusLabel ?: if (isSignedIn) "Synced" else "Sign in",
                                    onClick = {
                                        if (!isSignedIn) {
                                            onSignInWithGoogle()
                                        } else if (cloudSyncStatusLabel != null && cloudSyncStatusLabel != "Synced") {
                                            onRetrySync()
                                        }
                                    },
                                    modifier = Modifier.testTag("settings_cloud_sync_row"),
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("Preferences", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            Column {
                                SettingsRow(
                                    icon = HevyIcons.Dumbbell,
                                    label = "Workouts",
                                    trailingText = if (defaultRestSeconds > 0) AnalyticsEngine.formatDuration(defaultRestSeconds.toLong()) else "Off",
                                    onClick = { subPage = SettingsSubPage.WORKOUTS },
                                    modifier = Modifier.testTag("settings_workouts_row"),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.Filled.Straighten,
                                    label = "Units",
                                    trailingText = "${weightUnit.label} · ${measurementUnit.label}",
                                    onClick = { subPage = SettingsSubPage.UNITS },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        Icon(Icons.Filled.DarkMode, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                                        Text("Dark Theme", style = MaterialTheme.typography.bodyLarge)
                                    }
                                    Switch(checked = darkThemeEnabled, onCheckedChange = onToggleDarkTheme)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.Filled.Favorite,
                                    label = "Health Connect",
                                    trailingText = when {
                                        hcAvailability == HealthConnectAvailability.UPDATE_REQUIRED -> "Install"
                                        hcAvailability == HealthConnectAvailability.UNAVAILABLE -> "Unavailable"
                                        hcTotalCount > 0 && hcGrantedCount >= hcTotalCount -> "Connected"
                                        hcGrantedCount > 0 -> "Partial"
                                        else -> "Connect"
                                    },
                                    onClick = {
                                        when (hcAvailability) {
                                            HealthConnectAvailability.AVAILABLE -> {
                                                if (hcGrantedCount > 0 && hcGrantedCount >= hcTotalCount) {
                                                    HealthConnectManager.openHealthConnectSettings(context)
                                                } else if (hcPermissionLauncher != null) {
                                                    runCatching {
                                                        hcPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                                                    }.onFailure {
                                                        HealthConnectManager.openHealthConnectSettings(context)
                                                    }
                                                } else {
                                                    HealthConnectManager.openHealthConnectSettings(context)
                                                }
                                            }
                                            HealthConnectAvailability.UPDATE_REQUIRED -> {
                                                HealthConnectManager.openPlayStoreForHealthConnect(context)
                                            }
                                            HealthConnectAvailability.UNAVAILABLE -> Unit
                                        }
                                    },
                                    modifier = Modifier.testTag("settings_health_connect_row"),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.Filled.Download,
                                    label = "Export Data",
                                    trailingText = "${workouts.size} logs",
                                    onClick = { subPage = SettingsSubPage.EXPORT },
                                    modifier = Modifier.testTag("export_data_row"),
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("Guides", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            Column {
                                SettingsRow(
                                    icon = Icons.Filled.Info,
                                    label = "Getting Started Guide",
                                    onClick = { subPage = SettingsSubPage.GETTING_STARTED },
                                    modifier = Modifier.testTag("settings_getting_started_row"),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                                    label = "Routine Help",
                                    onClick = { subPage = SettingsSubPage.ROUTINE_HELP },
                                    modifier = Modifier.testTag("settings_routine_help_row"),
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SettingsRow(
                                    icon = Icons.Filled.SystemUpdate,
                                    label = "App Updates (GitHub)",
                                    trailingText = "v${BuildConfig.VERSION_NAME}",
                                    onClick = { subPage = SettingsSubPage.UPDATES },
                                    modifier = Modifier.testTag("settings_updates_row"),
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sign_out_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Logout", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    SettingsSubPage.PROFILE -> {
                        item {
                            var nameInput by remember(displayName) { mutableStateOf(displayName) }
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it.take(60) },
                                    label = { Text("Display Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        onUpdateDisplayName(nameInput)
                                        subPage = SettingsSubPage.MAIN
                                    },
                                    enabled = nameInput.trim().isNotEmpty(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Text("Save Profile", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Full Hevy Workout Settings matching recording 04:21–04:22
                    SettingsSubPage.WORKOUTS -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Default Rest Timer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        listOf(0, 30, 60, 90, 120, 150, 180).forEach { sec ->
                                            FilterChip(
                                                selected = defaultRestSeconds == sec,
                                                onClick = { onUpdateDefaultRest(sec) },
                                                label = { Text(if (sec == 0) "Off" else AnalyticsEngine.formatDuration(sec.toLong())) },
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("First day of the week", style = MaterialTheme.typography.titleSmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = workoutPrefs.firstDaySunday,
                                            onClick = { onUpdateWorkoutPrefs(workoutPrefs.copy(firstDaySunday = true)) },
                                            label = { Text("Sunday") },
                                        )
                                        FilterChip(
                                            selected = !workoutPrefs.firstDaySunday,
                                            onClick = { onUpdateWorkoutPrefs(workoutPrefs.copy(firstDaySunday = false)) },
                                            label = { Text("Monday") },
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Previous Workout Values", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (workoutPrefs.previousValuesSameRoutine) "Match same routine" else "Default (any workout)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = !workoutPrefs.previousValuesSameRoutine,
                                            onClick = { onUpdateWorkoutPrefs(workoutPrefs.copy(previousValuesSameRoutine = false)) },
                                            label = { Text("Default") },
                                        )
                                        FilterChip(
                                            selected = workoutPrefs.previousValuesSameRoutine,
                                            onClick = { onUpdateWorkoutPrefs(workoutPrefs.copy(previousValuesSameRoutine = true)) },
                                            label = { Text("Routine") },
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Rest Timer Haptics",
                                    description = "Vibrate when your automatic rest countdown finishes between sets.",
                                    checked = workoutPrefs.restTimerVibration,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(restTimerVibration = it)) },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Keep Awake During Workout",
                                    description = "Enable this if you don't want your phone to sleep while you're in a workout.",
                                    checked = workoutPrefs.keepAwakeDuringWorkout,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(keepAwakeDuringWorkout = it)) },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Plate Calculator",
                                    description = "A plate calculator calculates the plates needed on a bar to achieve a specific weight. When enabled, a Calculator button will appear when inputting weight for barbell exercises.",
                                    checked = workoutPrefs.plateCalculatorEnabled,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(plateCalculatorEnabled = it)) },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "RPE Tracking",
                                    description = "RPE (Rated Perceived Exertion) is a measure of the intensity of an exercise. Enabling RPE tracking will allow you to log it for each set in your workouts.",
                                    checked = rpeEnabled,
                                    onCheckedChange = onUpdateRpeEnabled,
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Smart Superset Scrolling",
                                    description = "When you complete a set, it will highlight and guide you to the next exercise in the superset.",
                                    checked = workoutPrefs.smartSupersetScrolling,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(smartSupersetScrolling = it)) },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Inline Timer",
                                    description = "Duration exercises have a built-in stopwatch for tracking time for each set.",
                                    checked = workoutPrefs.inlineTimerEnabled,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(inlineTimerEnabled = it)) },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                WorkoutToggleRow(
                                    title = "Live Personal Record Notification",
                                    description = "When enabled, it'll notify you when you achieve a Personal Record upon checking the set.",
                                    checked = workoutPrefs.livePrNotifications,
                                    onCheckedChange = { onUpdateWorkoutPrefs(workoutPrefs.copy(livePrNotifications = it)) },
                                )
                            }
                        }
                    }

                    SettingsSubPage.UNITS -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Weight Unit", style = MaterialTheme.typography.titleSmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        WeightUnit.entries.forEach { u ->
                                            FilterChip(
                                                selected = weightUnit == u,
                                                onClick = { onUpdateWeightUnit(u) },
                                                label = { Text(u.name) },
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Body Measurement Unit", style = MaterialTheme.typography.titleSmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MeasurementUnit.entries.forEach { u ->
                                            FilterChip(
                                                selected = measurementUnit == u,
                                                onClick = { onUpdateMeasurementUnit(u) },
                                                label = { Text(u.name) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSubPage.EXPORT -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                GuideCard(
                                    title = "Export Workouts as CSV",
                                    body = "Exports all ${workouts.size} logged workouts including exercises, weights, reps, RPE, and set types for spreadsheets or backups.",
                                )
                                Button(
                                    onClick = {
                                        val csv = AnalyticsEngine.buildWorkoutsCsv(workouts, weightUnit)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_SUBJECT, "IronLog Workout Export")
                                            putExtra(Intent.EXTRA_TEXT, csv)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Export Workouts CSV"))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("export_csv_button"),
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Export Workouts CSV", fontWeight = FontWeight.SemiBold)
                                }

                                Spacer(Modifier.height(6.dp))

                                GuideCard(
                                    title = "Share All Routines Summary",
                                    body = "Exports your ${routines.size} saved routines with exercises, rep ranges, and rest timers as formatted text.",
                                )
                                Button(
                                    onClick = {
                                        val text = buildString {
                                            appendLine("IronLog Training Routines (${routines.size})")
                                            appendLine()
                                            routines.forEach { r ->
                                                appendLine("=== ${r.title} ===")
                                                r.exercises.forEach { ex ->
                                                    appendLine("• ${ex.exerciseName} (${ex.sets.size} sets)")
                                                }
                                                appendLine()
                                            }
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "IronLog Routines")
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Routines"))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Share Routines Plan", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Getting Started Guide matching recording 04:37–04:40
                    SettingsSubPage.GETTING_STARTED -> {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                GuideCard(
                                    title = "1. Getting Started",
                                    body = "Starting a workout is easy! Just tap \"Start Empty Workout\" or pick any routine from your 6-day Push / Pull / Legs split and start tracking your sets.",
                                )
                                GuideCard(
                                    title = "2. Log Sets & Track Rest",
                                    body = "Add an exercise to your workout, input the weight and reps for each set, and tap the checkmark as you complete it. Your automatic rest timer starts immediately.",
                                )
                                GuideCard(
                                    title = "3. Creating Unlimited Routines",
                                    body = "Routines are reusable and save you time by letting you plan your workout before going to the gym. There is zero 4-routine limit—build 6-day, 7-day, or custom folder splits freely.",
                                )
                                GuideCard(
                                    title = "4. Barbell Plate & Warm-Up Calculators",
                                    body = "Tap Plate Calc or Warm-Up on any exercise to see exact barbell plates per side or auto-generate progressive warm-up sets.",
                                )
                                Spacer(Modifier.height(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SetCompletedGreen,
                                    modifier = Modifier.size(40.dp),
                                )
                                Text(
                                    text = "Now get started!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Button(
                                    onClick = { subPage = SettingsSubPage.MAIN },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Text("Back", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Routine Help matching recording 04:42
                    SettingsSubPage.ROUTINE_HELP -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                GuideCard(
                                    title = "Reusable Routines",
                                    body = "Routines are reusable and save you time by letting you plan your workout before going to the gym. Save as many routines and folders as you need.",
                                )
                                GuideCard(
                                    title = "Planned Weight, Reps & Rep Ranges",
                                    body = "Input your planned weight & reps for your routine ahead of time, or leave them blank to log on the go. Tap the REPS / REP RANGE header to switch between fixed reps and min-to-max ranges.",
                                )
                                GuideCard(
                                    title = "Warm-Up, Failure & Drop Sets",
                                    body = "Tap any set badge (W, 1, F, D) or open the 3-dot exercise menu -> Modify Sets to switch between Warm-Up, Normal/Main, Failure, and Drop sets.",
                                )
                                GuideCard(
                                    title = "Pinned Exercise Notes",
                                    body = "Add form cues and seat settings as notes on any exercise so they are always handy when you start the routine.",
                                )
                                Button(
                                    onClick = { subPage = SettingsSubPage.MAIN },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Text("Back", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    SettingsSubPage.UPDATES -> {
                        item {
                            val scope = rememberCoroutineScope()
                            var isChecking by remember { mutableStateOf(false) }
                            var checkResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

                            fun runUpdateCheck() {
                                if (!isChecking) {
                                    isChecking = true
                                    scope.launch {
                                        checkResult = GitHubReleaseChecker.checkLatestRelease()
                                        isChecking = false
                                    }
                                }
                            }

                            LaunchedEffect(Unit) {
                                runUpdateCheck()
                            }

                            fun openUrl(url: String) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                GuideCard(
                                    title = "Installed Version: v${BuildConfig.VERSION_NAME}",
                                    body = "IronLog checks GitHub Releases (${GitHubReleaseChecker.REPO_OWNER}/${GitHubReleaseChecker.REPO_NAME}) automatically to tell you if you're on the latest version.",
                                )

                                Button(
                                    onClick = { runUpdateCheck() },
                                    enabled = !isChecking,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("check_updates_button"),
                                ) {
                                    if (isChecking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text("Checking GitHub Releases…", fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Check for Updates", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                when (val result = checkResult) {
                                    is UpdateCheckResult.UpdateAvailable -> {
                                        val cleanNotes = remember(result.release.releaseNotes) {
                                            GitHubReleaseChecker.formatReleaseNotes(result.release.releaseNotes)
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = "New version available: ${result.release.tagName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = "Installed: v${result.currentVersion}  →  Latest: ${result.release.tagName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                if (cleanNotes.isNotBlank()) {
                                                    Text(
                                                        text = cleanNotes,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                                Button(
                                                    onClick = { openUrl(result.release.htmlUrl) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .testTag("download_update_button"),
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(8.dp))
                                                    Text("Download ${result.release.tagName} on GitHub", fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }

                                    is UpdateCheckResult.UpToDate -> {
                                        Surface(
                                            color = SetCompletedGreen.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = SetCompletedGreen,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                                Column {
                                                    Text(
                                                        text = "You're on the latest version (v${result.currentVersion})",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = SetCompletedGreen,
                                                    )
                                                    Text(
                                                        text = "Latest GitHub release: ${result.latestTag}.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    is UpdateCheckResult.NoReleasesYet -> {
                                        GuideCard(
                                            title = "No GitHub Releases Published Yet",
                                            body = "Push a version tag (like v1.0.7) or run the Build & Release workflow on GitHub to publish an APK.",
                                        )
                                    }

                                    is UpdateCheckResult.Error -> {
                                        GuideCard(
                                            title = "Update Check Failed",
                                            body = result.message,
                                        )
                                    }

                                    null -> Unit
                                }

                                Button(
                                    onClick = { openUrl(GitHubReleaseChecker.RELEASES_PAGE_URL) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("open_github_releases_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open GitHub Releases Page", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (!trailingText.isNullOrBlank()) {
            Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun GuideCard(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
