package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SetType
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.ui.components.HevyIcons
import com.example.ui.theme.PrGold
import com.example.ui.theme.SetCompletedGreen
import com.example.ui.theme.WarmupAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    profile: UserProfile?,
    workoutsState: UiState<List<WorkoutLog>>,
    weightUnit: WeightUnit,
    onJumpToWorkoutTab: () -> Unit,
    onOpenCalendar: () -> Unit,
    onRepeatWorkout: (WorkoutLog) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onRetrySync: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 24.dp),
) {
    var inspectingWorkout by remember { mutableStateOf<WorkoutLog?>(null) }
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val thisWeek = remember(workouts) { AnalyticsEngine.workoutsThisWeek(workouts) }
    val weeklyStreak = remember(workouts) { AnalyticsEngine.computeWeeklyStreak(workouts) }
    val weeklyVolumeKg = remember(thisWeek) { thisWeek.sumOf { it.totalVolumeKg } }
    val displayName = profile?.displayName?.ifBlank { "Athlete" } ?: "Athlete"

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
                top = 12.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item(key = "home_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.testTag("home_open_calendar_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Open training calendar",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Weekly Snapshot Card
            item(key = "weekly_snapshot") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "This Week",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Surface(
                                color = WarmupAmber.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = WarmupAmber,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "$weeklyStreak wk streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmupAmber,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SummaryStat("Workouts", "${thisWeek.size}", MaterialTheme.colorScheme.primary)
                            SummaryStat("Volume", AnalyticsEngine.formatVolume(weeklyVolumeKg, weightUnit), MaterialTheme.colorScheme.onSurface)
                            SummaryStat("Sets", "${thisWeek.sumOf { it.totalSets }}", SetCompletedGreen)
                            SummaryStat("All-Time", "${workouts.size}", MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Feed content
            when (workoutsState) {
                is UiState.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "error") {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = if (workoutsState.message.contains("PERMISSION_DENIED", ignoreCase = true)) {
                                        "Cloud access was denied while loading your workouts. Tap Retry to refresh your session."
                                    } else {
                                        workoutsState.message
                                    },
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Button(
                                    onClick = onRetrySync,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_retry_sync_button"),
                                ) {
                                    Text("Retry", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    if (workouts.isEmpty()) {
                        item(key = "empty_feed") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = HevyIcons.Dumbbell,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                    Text(
                                        text = "No workouts logged yet",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = "Your 6-Day Push / Pull / Legs split is ready in the Workout tab. Complete your first session to unlock PR tracking and all-time charts.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = onJumpToWorkoutTab,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("home_go_to_routines_button"),
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open 6-Day Routines", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "history_label") {
                            Text(
                                text = "Recent Workouts (${workouts.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        items(workouts, key = { it.id }) { log ->
                            WorkoutFeedCard(
                                displayName = displayName,
                                log = log,
                                weightUnit = weightUnit,
                                onClick = { inspectingWorkout = log },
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
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WorkoutFeedCard(
    displayName: String,
    log: WorkoutLog,
    weightUnit: WeightUnit,
    onClick: () -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("EEE, MMM d · h:mm a", Locale.US) }
    val initials = remember(displayName) {
        displayName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "IL" }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("workout_log_card_${log.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Athlete Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = dateFmt.format(Date(log.startedAtEpochMs)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (log.prCount > 0) {
                    Surface(
                        color = PrGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = PrGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${log.prCount} PR",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Workout Title & Notes
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = log.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (log.notes.isNotBlank()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Metrics Row (Hevy Time · Volume · Records)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SummaryStat("Time", AnalyticsEngine.formatDuration(log.durationSeconds), MaterialTheme.colorScheme.onSurface)
                SummaryStat("Volume", AnalyticsEngine.formatVolume(log.totalVolumeKg, weightUnit), MaterialTheme.colorScheme.onSurface)
                SummaryStat("Sets", log.totalSets.toString(), MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Exercise Preview List (first 3 exercises + overflow count)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                log.exercises.take(4).forEach { ex ->
                    val completedSets = ex.sets.filter { it.completed }
                    val bestSet = completedSets.maxByOrNull { it.weightKg * it.reps }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${completedSets.size} sets · ${ex.exerciseName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (bestSet != null && (bestSet.weightKg > 0.0 || bestSet.reps > 0L)) {
                            Text(
                                text = "${AnalyticsEngine.formatWeight(bestSet.weightKg, weightUnit)} × ${bestSet.reps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (log.exercises.size > 4) {
                    Text(
                        text = "See ${log.exercises.size - 4} more exercise${if (log.exercises.size - 4 > 1) "s" else ""}...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailBottomSheet(
    workout: WorkoutLog,
    weightUnit: WeightUnit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("EEEE, MMM d yyyy · h:mm a", Locale.US) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(workout.title, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = dateFmt.format(Date(workout.startedAtEpochMs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete workout", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            item(key = "stats") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryStat("Duration", AnalyticsEngine.formatDuration(workout.durationSeconds), MaterialTheme.colorScheme.primary)
                        SummaryStat("Volume", AnalyticsEngine.formatVolume(workout.totalVolumeKg, weightUnit), MaterialTheme.colorScheme.onSurface)
                        SummaryStat("Sets", workout.totalSets.toString(), SetCompletedGreen)
                        SummaryStat("PRs", workout.prCount.toString(), PrGold)
                    }
                }
            }

            if (workout.notes.isNotBlank()) {
                item(key = "notes") {
                    Text(
                        text = workout.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(workout.exercises) { ex ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = ex.exerciseName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        ex.sets.forEachIndexed { idx, s ->
                            val badge = when (s.setTypeEnum) {
                                SetType.NORMAL -> "${idx + 1}"
                                SetType.WARMUP -> "W"
                                SetType.FAILURE -> "F"
                                SetType.DROP -> "D"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Set $badge · ${AnalyticsEngine.formatWeight(s.weightKg, weightUnit)} × ${s.reps} reps" +
                                        if (s.rpe > 0.0) " @ RPE ${AnalyticsEngine.formatNumber(s.rpe)}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (s.anyPr) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(Icons.Filled.EmojiEvents, null, tint = PrGold, modifier = Modifier.size(14.dp))
                                        Text("PR", style = MaterialTheme.typography.labelSmall, color = PrGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "repeat_btn") {
                FilledTonalButton(
                    onClick = onRepeat,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Repeat This Workout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
