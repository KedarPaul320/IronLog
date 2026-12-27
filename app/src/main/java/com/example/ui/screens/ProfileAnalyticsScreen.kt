package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.BodyMeasurement
import com.example.data.model.MeasurementUnit
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsRange
import com.example.domain.ChartMetric
import com.example.ui.components.HevyIcons
import com.example.ui.components.TrendLineChart
import com.example.ui.components.WeeklyBarChart
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.SetCompletedGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ProfileTabScreen(
    profile: UserProfile?,
    workouts: List<WorkoutLog>,
    measurements: List<BodyMeasurement>,
    weightUnit: WeightUnit,
    isSignedIn: Boolean,
    photoUrl: String? = null,
    onUpdateDisplayName: (String) -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenExercises: () -> Unit,
    onOpenMeasures: () -> Unit,
    onOpenCalendar: () -> Unit,
    onStartTracking: () -> Unit,
    onRepeatWorkout: (WorkoutLog) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 24.dp),
) {
    var selectedRange by remember { mutableStateOf(AnalyticsRange.MONTHS_3) }
    var selectedMetric by remember { mutableStateOf(ChartMetric.DURATION) }
    var inspectingWorkout by remember { mutableStateOf<WorkoutLog?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val displayName = profile?.displayName?.ifBlank { "Athlete" } ?: "Athlete"
    val initials = remember(displayName) {
        displayName.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifEmpty { "IL" }
    }
    val streak = remember(workouts) { AnalyticsEngine.computeWeeklyStreak(workouts) }
    val allTimeVolKg = remember(workouts) { workouts.sumOf { it.totalVolumeKg } }

    val filteredWorkouts = remember(workouts, selectedRange) {
        AnalyticsEngine.filterWorkoutsByRange(workouts, selectedRange)
    }
    val dateFmt = remember { SimpleDateFormat("M/d", Locale.US) }
    val fullDateFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.US) }

    val barData = remember(filteredWorkouts, selectedMetric, weightUnit) {
        val recent = filteredWorkouts.sortedBy { it.startedAtEpochMs }.takeLast(8)
        recent.map { wk ->
            val v = when (selectedMetric) {
                ChartMetric.VOLUME -> AnalyticsEngine.kgToDisplay(wk.totalVolumeKg, weightUnit)
                ChartMetric.DURATION -> wk.durationSeconds / 60.0
                ChartMetric.REPS -> wk.totalReps.toDouble()
            }
            dateFmt.format(Date(wk.startedAtEpochMs)) to v
        }
    }

    val totalSelectedMetricLabel = remember(filteredWorkouts, selectedMetric, weightUnit) {
        when (selectedMetric) {
            ChartMetric.DURATION -> {
                val hrs = filteredWorkouts.sumOf { it.durationSeconds } / 3600.0
                "${AnalyticsEngine.formatNumber(hrs)} hours"
            }
            ChartMetric.VOLUME -> AnalyticsEngine.formatVolume(
                filteredWorkouts.sumOf { it.totalVolumeKg },
                weightUnit,
            )
            ChartMetric.REPS -> "${filteredWorkouts.sumOf { it.totalReps }} reps"
        }
    }

    val context = LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 6.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hevy Top Bar: Username on left + Edit / Share / Settings on right (recording 04:08)
            item(key = "profile_top") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = displayName,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("profile_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit profile",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                val summary = "$displayName on IronLog · ${workouts.size} workouts · ${AnalyticsEngine.formatVolume(allTimeVolKg, weightUnit)} total volume · ${streak}w streak"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "IronLog Training Profile")
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Profile"))
                            },
                            modifier = Modifier.testTag("profile_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share profile",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Hevy Compact Profile Header (Avatar + Name + Workouts / Volume / Streak)
            item(key = "athlete_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showEditProfileDialog = true }
                            .testTag("profile_avatar_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        val avatarInitials: @Composable () -> Unit = {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (!photoUrl.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = remember(photoUrl, context) {
                                    ImageRequest.Builder(context)
                                        .data(photoUrl)
                                        .crossfade(true)
                                        .build()
                                },
                                contentDescription = "$displayName profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = { avatarInitials() },
                                error = { avatarInitials() },
                            )
                        } else {
                            avatarInitials()
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            ProfileMetric("Workouts", "${workouts.size}")
                            ProfileMetric("Volume", AnalyticsEngine.formatVolume(allTimeVolKg, weightUnit))
                            ProfileMetric("Streak", "${streak}w")
                        }
                    }
                }
            }

            // Hevy Chart Block + Electric-Blue Duration / Volume / Reps Pill Row (recording 04:08)
            item(key = "profile_chart") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (barData.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BarChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "No data yet",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = totalSelectedMetricLabel,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                val entries = AnalyticsRange.entries
                                                selectedRange = entries[(entries.indexOf(selectedRange) + 1) % entries.size]
                                            },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = selectedRange.label,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = "Change date range",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                WeeklyBarChart(bars = barData)
                            }
                        }
                    }

                    // Hevy Blue Pill Toggles: Duration | Volume | Reps
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ChartMetric.DURATION, ChartMetric.VOLUME, ChartMetric.REPS).forEach { metric ->
                            val selected = selectedMetric == metric
                            Surface(
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedMetric = metric }
                                    .testTag("profile_metric_${metric.name.lowercase()}"),
                            ) {
                                Text(
                                    text = metric.label,
                                    fontSize = 13.sp,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Hevy Compact 2x2 Horizontal Dashboard Grid (recording 03:28)
            item(key = "dashboard_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DashboardTile(
                            icon = Icons.Filled.AutoGraph,
                            title = "Statistics",
                            onClick = onOpenStatistics,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_statistics_tile"),
                        )
                        DashboardTile(
                            icon = HevyIcons.Dumbbell,
                            title = "Exercises",
                            onClick = onOpenExercises,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_exercises_tile"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DashboardTile(
                            icon = Icons.Filled.MonitorWeight,
                            title = "Measures",
                            onClick = onOpenMeasures,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_measures_tile"),
                        )
                        DashboardTile(
                            icon = Icons.Filled.CalendarMonth,
                            title = "Calendar",
                            onClick = onOpenCalendar,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_calendar_tile"),
                        )
                    }
                }
            }

            // Hevy "Workouts" Section (recording 03:28-03:30)
            item(key = "profile_workouts_header") {
                Text(
                    text = "Workouts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (workouts.isEmpty()) {
                item(key = "profile_no_workouts") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Hevy stacked dark empty-workouts card (recording 04:08)
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .padding(top = 8.dp)
                                    .height(106.dp),
                            ) {}
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = HevyIcons.Dumbbell,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "No workouts",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = onStartTracking,
                            modifier = Modifier.testTag("profile_start_tracking_button"),
                        ) {
                            Text(
                                text = "Start tracking here",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            } else {
                items(workouts.take(5), key = { it.id }) { wk ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inspectingWorkout = wk }
                            .testTag("profile_workout_${wk.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = wk.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = fullDateFmt.format(Date(wk.startedAtEpochMs)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${AnalyticsEngine.formatDuration(wk.durationSeconds)} · ${AnalyticsEngine.formatVolume(wk.totalVolumeKg, weightUnit)} · ${wk.totalSets} sets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    inspectingWorkout?.let { log ->
        WorkoutDetailBottomSheet(
            workout = log,
            weightUnit = weightUnit,
            onRepeat = {
                inspectingWorkout = null
                onRepeatWorkout(log)
            },
            onDelete = {
                onDeleteWorkout(log.id)
                inspectingWorkout = null
            },
            onDismiss = { inspectingWorkout = null },
        )
    }

    if (showEditProfileDialog) {
        var editedName by remember(displayName) { mutableStateOf(displayName) }
        val trimmedName = editedName.trim()
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(
                    text = "Edit Profile",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        val previewInitials: @Composable () -> Unit = {
                            Text(
                                text = trimmedName
                                    .split(" ")
                                    .filter { it.isNotBlank() }
                                    .take(2)
                                    .joinToString("") { it.first().uppercase() }
                                    .ifBlank { initials },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (!photoUrl.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = remember(photoUrl, context) {
                                    ImageRequest.Builder(context)
                                        .data(photoUrl)
                                        .crossfade(true)
                                        .build()
                                },
                                contentDescription = "$displayName profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = { previewInitials() },
                                error = { previewInitials() },
                            )
                        } else {
                            previewInitials()
                        }
                    }
                    if (!photoUrl.isNullOrBlank()) {
                        Text(
                            text = "Photo synced from your Google account",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { if (it.length <= 40) editedName = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_name_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (trimmedName.isNotEmpty()) {
                            onUpdateDisplayName(trimmedName)
                            showEditProfileDialog = false
                        }
                    },
                    enabled = trimmedName.isNotEmpty(),
                    modifier = Modifier.testTag("edit_profile_save_button"),
                ) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditProfileDialog = false },
                    modifier = Modifier.testTag("edit_profile_cancel_button"),
                ) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ProfileMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DashboardTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(56.dp)
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// =========================================================================
// BODY MEASUREMENTS SCREEN (Unlimited Tracking + All-Time Trend Graphs)
// =========================================================================

private enum class MeasureMetric(val label: String) {
    WEIGHT("Weight"),
    BODY_FAT("Body Fat %"),
    CHEST("Chest"),
    WAIST("Waist"),
    ARMS("Arms"),
    THIGHS("Thighs"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyMeasurementsScreen(
    measurements: List<BodyMeasurement>,
    weightUnit: WeightUnit,
    measurementUnit: MeasurementUnit,
    onAddMeasurement: (BodyMeasurement) -> Unit,
    onDeleteMeasurement: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedMetric by remember { mutableStateOf(MeasureMetric.WEIGHT) }
    var selectedRange by remember { mutableStateOf(AnalyticsRange.MONTHS_3) }
    var showLogDialog by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.US) }

    val unitSuffix = when (selectedMetric) {
        MeasureMetric.WEIGHT -> weightUnit.label
        MeasureMetric.BODY_FAT -> "%"
        else -> measurementUnit.label
    }

    val rangeCutoffMs = remember(selectedRange) {
        val days = when (selectedRange) {
            AnalyticsRange.DAYS_7 -> 7L
            AnalyticsRange.DAYS_30 -> 30L
            AnalyticsRange.MONTHS_3 -> 90L
            AnalyticsRange.YEAR_1 -> 365L
            AnalyticsRange.ALL_TIME -> Long.MAX_VALUE / (24L * 3600L * 1000L)
        }
        if (selectedRange == AnalyticsRange.ALL_TIME) 0L else System.currentTimeMillis() - days * 24L * 3600L * 1000L
    }

    val metricEntries = remember(measurements, selectedMetric, weightUnit, measurementUnit, rangeCutoffMs) {
        measurements
            .filter { it.recordedAtEpochMs >= rangeCutoffMs }
            .sortedByDescending { it.recordedAtEpochMs }
            .mapNotNull { m ->
                val raw = when (selectedMetric) {
                    MeasureMetric.WEIGHT -> m.bodyWeightKg?.let { AnalyticsEngine.kgToDisplay(it, weightUnit) }
                    MeasureMetric.BODY_FAT -> m.bodyFatPercent
                    MeasureMetric.CHEST -> m.chestCm?.let { AnalyticsEngine.cmToDisplay(it, measurementUnit) }
                    MeasureMetric.WAIST -> m.waistCm?.let { AnalyticsEngine.cmToDisplay(it, measurementUnit) }
                    MeasureMetric.ARMS -> (m.rightArmCm ?: m.leftArmCm)?.let { AnalyticsEngine.cmToDisplay(it, measurementUnit) }
                    MeasureMetric.THIGHS -> (m.rightThighCm ?: m.leftThighCm)?.let { AnalyticsEngine.cmToDisplay(it, measurementUnit) }
                } ?: return@mapNotNull null
                Triple(m, dateFmt.format(Date(m.recordedAtEpochMs)), raw)
            }
    }

    val chartPoints = remember(metricEntries) {
        metricEntries.reversed().map { (_, label, v) -> label to v }
    }
    val latestEntry = metricEntries.firstOrNull()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Measurements",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("measures_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showLogDialog = true },
                        modifier = Modifier.testTag("log_measurement_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Log measurement")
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Hero latest value + date + range selector (recording 04:12)
                item(key = "hero_value_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (latestEntry != null) {
                                    "${AnalyticsEngine.formatNumber(latestEntry.third)}$unitSuffix"
                                } else {
                                    "— $unitSuffix"
                                },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            if (latestEntry != null) {
                                Text(
                                    text = latestEntry.second,
                                    fontSize = 14.sp,
                                    color = HevyBlue,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    val entries = AnalyticsRange.entries
                                    selectedRange = entries[(entries.indexOf(selectedRange) + 1) % entries.size]
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = selectedRange.label,
                                fontSize = 13.sp,
                                color = HevyBlue,
                                fontWeight = FontWeight.Medium,
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Change time range",
                                tint = HevyBlue,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Clean borderless graph directly on #000000 (recording 04:12)
                item(key = "trend_graph") {
                    TrendLineChart(
                        points = chartPoints,
                        lineColor = HevyBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    )
                }

                // Electric-blue metric pills directly below chart (recording 04:12)
                item(key = "metric_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MeasureMetric.entries.forEach { metric ->
                            val selected = selectedMetric == metric
                            Surface(
                                color = if (selected) HevyBlue else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedMetric = metric },
                            ) {
                                Text(
                                    text = metric.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // History Header ("Weight History", recording 04:12)
                item(key = "history_header") {
                    Text(
                        text = "${selectedMetric.label} History",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                if (metricEntries.isEmpty()) {
                    item(key = "empty_measures") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Filled.MonitorWeight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                                Text("No ${selectedMetric.label.lowercase()} entries yet", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Tap + above to log bodyweight, body fat %, chest, waist, arms, or thighs.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(metricEntries, key = { it.first.id }) { (m, shortDate, value) ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shortDate,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    if (!m.notes.isNullOrBlank()) {
                                        Text(
                                            text = m.notes,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${AnalyticsEngine.formatNumber(value)}$unitSuffix",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    IconButton(onClick = { onDeleteMeasurement(m.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete measurement",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        LogMeasurementDialog(
            weightUnit = weightUnit,
            measurementUnit = measurementUnit,
            onSave = { m ->
                onAddMeasurement(m)
                showLogDialog = false
            },
            onDismiss = { showLogDialog = false },
        )
    }
}

@Composable
private fun LogMeasurementDialog(
    weightUnit: WeightUnit,
    measurementUnit: MeasurementUnit,
    onSave: (BodyMeasurement) -> Unit,
    onDismiss: () -> Unit,
) {
    var weight by remember { mutableStateOf("") }
    var bodyFat by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var thigh by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val hasAnyValue = listOf(weight, bodyFat, chest, waist, arm, thigh).any { it.toDoubleOrNull() != null }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Measurements") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInputField("Weight (${weightUnit.label})", weight, { weight = it }, Modifier.weight(1f))
                    MeasureInputField("Body Fat (%)", bodyFat, { bodyFat = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInputField("Chest (${measurementUnit.label})", chest, { chest = it }, Modifier.weight(1f))
                    MeasureInputField("Waist (${measurementUnit.label})", waist, { waist = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureInputField("Arm (${measurementUnit.label})", arm, { arm = it }, Modifier.weight(1f))
                    MeasureInputField("Thigh (${measurementUnit.label})", thigh, { thigh = it }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = BodyMeasurement(
                        recordedAtEpochMs = System.currentTimeMillis(),
                        bodyWeightKg = weight.toDoubleOrNull()?.let { AnalyticsEngine.displayToKg(it, weightUnit) },
                        bodyFatPercent = bodyFat.toDoubleOrNull(),
                        chestCm = chest.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        waistCm = waist.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        rightArmCm = arm.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        leftArmCm = arm.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        rightThighCm = thigh.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        leftThighCm = thigh.toDoubleOrNull()?.let { AnalyticsEngine.displayToCm(it, measurementUnit) },
                        notes = notes.trim().ifEmpty { null },
                    )
                    onSave(m)
                },
                enabled = hasAnyValue,
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun MeasureInputField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw -> onChange(raw.filter { it.isDigit() || it == '.' }.take(6)) },
        label = { Text(label, maxLines = 1) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}

// =========================================================================
// TRAINING CALENDAR SCREEN (Monthly Workout Heatmap + Streaks)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingCalendarScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    firstDaySunday: Boolean = true,
    onRepeatWorkout: (WorkoutLog) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var monthOffset by remember { mutableStateOf(0) }
    var selectedDateKey by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var inspectingWorkout by remember { mutableStateOf<WorkoutLog?>(null) }

    val todayCal = remember { Calendar.getInstance() }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    val weekdayHeaders = if (firstDaySunday) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    // Show previous month + current offset month just like Hevy recording 04:14
    val visibleMonths = remember(monthOffset) {
        listOf(monthOffset - 1, monthOffset).map { offset ->
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, offset)
            }
        }
    }

    val workoutsByDateKey = remember(workouts) {
        val c = Calendar.getInstance()
        workouts.groupBy {
            c.timeInMillis = it.startedAtEpochMs
            Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        }
    }

    val streak = remember(workouts) { AnalyticsEngine.computeWeeklyStreak(workouts) }
    val restDaysCount = remember(workouts) {
        val latestMs = workouts.maxOfOrNull { it.startedAtEpochMs } ?: return@remember 0
        val diffDays = ((System.currentTimeMillis() - latestMs) / (24L * 3600L * 1000L)).toInt()
        diffDays.coerceAtLeast(0)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { monthOffset = 0; selectedDateKey = null },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Month",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Jump to current month",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { monthOffset--; selectedDateKey = null }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    IconButton(onClick = { monthOffset++; selectedDateKey = null }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hevy Streak & Rest Days Pill Row (recording 04:14)
                item(key = "cal_stats") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = FailureCrimson,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$streak week streak",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DarkMode,
                                    contentDescription = null,
                                    tint = HevyBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$restDaysCount rest days",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Full-width Weekday Strip + Hairline Divider (recording 04:14)
                item(key = "weekday_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdayHeaders.forEach { d ->
                                Text(
                                    text = d,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        )
                    }
                }

                // Borderless Pure-Black Month Grids (recording 04:14)
                items(visibleMonths.size, key = { "cal_month_${monthOffset}_$it" }) { idx ->
                    val cal = visibleMonths[idx]
                    val yr = cal.get(Calendar.YEAR)
                    val mo = cal.get(Calendar.MONTH)
                    val daysCount = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val startOffset = if (firstDaySunday) {
                        cal.get(Calendar.DAY_OF_WEEK) - 1
                    } else {
                        (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
                    }
                    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
                    val totalCells = startOffset + daysCount
                    val rows = (totalCells + 6) / 7

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = monthTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (c in 0 until 7) {
                                    val cellIndex = r * 7 + c
                                    val dayNum = cellIndex - startOffset + 1
                                    if (dayNum in 1..daysCount) {
                                        val dateKey = Triple(yr, mo, dayNum)
                                        val hasWorkout = workoutsByDateKey.containsKey(dateKey)
                                        val isSelected = selectedDateKey == dateKey
                                        val isToday = yr == todayYear && mo == todayMonth && dayNum == todayDay
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.1f)
                                                .clickable(enabled = hasWorkout) { selectedDateKey = dateKey },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected || hasWorkout -> HevyBlue
                                                            else -> Color.Transparent
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    fontSize = 14.sp,
                                                    color = when {
                                                        isSelected || hasWorkout -> Color.White
                                                        isToday -> HevyBlue
                                                        else -> MaterialTheme.colorScheme.onBackground
                                                    },
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                val dayWorkouts = selectedDateKey?.let { workoutsByDateKey[it].orEmpty() }.orEmpty()
                if (dayWorkouts.isNotEmpty()) {
                    item(key = "selected_day_label") {
                        Text(
                            text = "Workouts on Selected Day",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(dayWorkouts, key = { it.id }) { wk ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectingWorkout = wk },
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(wk.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${AnalyticsEngine.formatDuration(wk.durationSeconds)} · ${AnalyticsEngine.formatVolume(wk.totalVolumeKg, weightUnit)} · ${wk.totalSets} sets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text("Details", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingWorkout?.let { log ->
        WorkoutDetailBottomSheet(
            workout = log,
            weightUnit = weightUnit,
            onRepeat = {
                inspectingWorkout = null
                onRepeatWorkout(log)
            },
            onDelete = {
                onDeleteWorkout(log.id)
                inspectingWorkout = null
            },
            onDismiss = { inspectingWorkout = null },
        )
    }
}
