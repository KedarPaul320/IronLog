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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hexagon
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsRange
import com.example.ui.components.HevyBodyHeatmap
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.MuscleRadarChart
import com.example.ui.components.WeeklyBarChart
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.PrGold
import com.example.ui.theme.SetCompletedGreen
import com.example.ui.theme.WarmupAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class StatsSubPage {
    HUB,
    SET_COUNT_PER_MUSCLE,
    MUSCLE_CHART,
    BODY_DISTRIBUTION,
    MAIN_EXERCISES,
    LEADERBOARD_EXERCISES,
    MONTHLY_REPORT,
}

private enum class MonthlyChartMetric(val label: String) {
    WORKOUTS("Workouts"),
    DURATION("Duration"),
    VOLUME("Volume"),
    SETS("Sets"),
}

private data class LeaderboardBenchmark(
    val exerciseId: String,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val noviceKg: Double,
    val intermediateKg: Double,
    val advancedKg: Double,
    val eliteKg: Double,
)

private val LEADERBOARD_BENCHMARKS: List<LeaderboardBenchmark> = listOf(
    LeaderboardBenchmark("bench_press_barbell", "Bench Press (Barbell)", "Chest", "Barbell", 60.0, 90.0, 120.0, 150.0),
    LeaderboardBenchmark("close_grip_bench", "Bench Press - Close Grip (Barbell)", "Triceps", "Barbell", 50.0, 80.0, 105.0, 130.0),
    LeaderboardBenchmark("bent_over_row_barbell", "Bent Over Row (Barbell)", "Back", "Barbell", 60.0, 85.0, 110.0, 135.0),
    LeaderboardBenchmark("barbell_curl", "Bicep Curl (Barbell)", "Biceps", "Barbell", 30.0, 45.0, 60.0, 75.0),
    LeaderboardBenchmark("clean_and_press", "Clean and Press", "Full Body", "Barbell", 50.0, 75.0, 100.0, 125.0),
    LeaderboardBenchmark("deadlift_barbell", "Deadlift (Barbell)", "Back", "Barbell", 100.0, 145.0, 190.0, 235.0),
    LeaderboardBenchmark("front_squat_barbell", "Front Squat (Barbell)", "Quads", "Barbell", 65.0, 95.0, 130.0, 160.0),
    LeaderboardBenchmark("hip_thrust_barbell", "Hip Thrust (Barbell)", "Glutes", "Barbell", 80.0, 125.0, 170.0, 215.0),
    LeaderboardBenchmark("incline_bench_barbell", "Incline Bench Press (Barbell)", "Chest", "Barbell", 55.0, 80.0, 105.0, 130.0),
    LeaderboardBenchmark("kettlebell_swing", "Kettlebell Swing", "Full Body", "Kettlebell", 20.0, 32.0, 44.0, 56.0),
    LeaderboardBenchmark("ohp_barbell", "Overhead Press (Barbell)", "Shoulders", "Barbell", 40.0, 60.0, 80.0, 100.0),
    LeaderboardBenchmark("pendlay_row_barbell", "Pendlay Row (Barbell)", "Back", "Barbell", 55.0, 80.0, 105.0, 130.0),
    LeaderboardBenchmark("pull_up", "Pull Up", "Back", "Bodyweight", 10.0, 25.0, 45.0, 65.0),
    LeaderboardBenchmark("rdl_barbell", "Romanian Deadlift (Barbell)", "Hamstrings", "Barbell", 75.0, 110.0, 145.0, 180.0),
    LeaderboardBenchmark("wrist_curl_barbell", "Seated Wrist Curl (Barbell)", "Forearms", "Barbell", 25.0, 40.0, 55.0, 70.0),
    LeaderboardBenchmark("skullcrusher_ez", "Skullcrusher (Barbell)", "Triceps", "Barbell", 30.0, 45.0, 60.0, 75.0),
    LeaderboardBenchmark("squat_barbell", "Squat (Barbell)", "Quads", "Barbell", 85.0, 125.0, 165.0, 205.0),
    LeaderboardBenchmark("sumo_deadlift", "Sumo Deadlift (Barbell)", "Glutes", "Barbell", 100.0, 145.0, 190.0, 235.0),
    LeaderboardBenchmark("t_bar_row", "T-Bar Row", "Back", "Machine", 55.0, 85.0, 115.0, 145.0),
    LeaderboardBenchmark("zercher_squat", "Zercher Squat", "Quads", "Barbell", 65.0, 95.0, 125.0, 155.0),
)

private val ALL_MUSCLE_ROWS = listOf(
    "Chest",
    "Back",
    "Shoulders",
    "Biceps",
    "Triceps",
    "Forearms",
    "Core",
    "Quads",
    "Hamstrings",
    "Glutes",
    "Calves",
    "Full Body",
    "Cardio",
)

/**
 * Full Hevy Statistics Hub & All 6 Advanced Statistics Sub-Screens (ALL UNLOCKED!),
 * matching recording 03:30–04:07:
 * - Last 7 days body graph + 7-day strip
 * - Set count per muscle group
 * - Muscle distribution (Chart) with 2x2 summary cards
 * - Muscle distribution (Body) weekly heatmap + muscle sets table
 * - Main exercises
 * - Leaderboard Exercises (with search, strength standards, and Est. 1RM tracking)
 * - Monthly Report (with month switcher, metric pills, previous-month deltas, weekday calendar & radar)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevyStatisticsHubScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    firstDaySunday: Boolean = true,
    onBack: () -> Unit,
) {
    var page by remember { mutableStateOf(StatsSubPage.HUB) }

    BackHandler {
        if (page == StatsSubPage.HUB) onBack() else page = StatsSubPage.HUB
    }

    when (page) {
        StatsSubPage.HUB -> StatisticsHubMain(
            workouts = workouts,
            onOpenSubPage = { page = it },
            onBack = onBack,
        )
        StatsSubPage.SET_COUNT_PER_MUSCLE -> SetCountPerMuscleScreen(
            workouts = workouts,
            onBack = { page = StatsSubPage.HUB },
        )
        StatsSubPage.MUSCLE_CHART -> MuscleDistributionChartScreen(
            workouts = workouts,
            weightUnit = weightUnit,
            onBack = { page = StatsSubPage.HUB },
        )
        StatsSubPage.BODY_DISTRIBUTION -> BodyDistributionScreen(
            workouts = workouts,
            onBack = { page = StatsSubPage.HUB },
        )
        StatsSubPage.MAIN_EXERCISES -> MainExercisesScreen(
            workouts = workouts,
            weightUnit = weightUnit,
            onBack = { page = StatsSubPage.HUB },
        )
        StatsSubPage.LEADERBOARD_EXERCISES -> LeaderboardExercisesScreen(
            workouts = workouts,
            weightUnit = weightUnit,
            onBack = { page = StatsSubPage.HUB },
        )
        StatsSubPage.MONTHLY_REPORT -> MonthlyReportScreen(
            workouts = workouts,
            weightUnit = weightUnit,
            firstDaySunday = firstDaySunday,
            onBack = { page = StatsSubPage.HUB },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatisticsHubMain(
    workouts: List<WorkoutLog>,
    onOpenSubPage: (StatsSubPage) -> Unit,
    onBack: () -> Unit,
) {
    val last7Dist = remember(workouts) {
        val cutoff = System.currentTimeMillis() - 7L * 24L * 3600L * 1000L
        val counts = mutableMapOf<String, Int>()
        workouts.filter { it.startedAtEpochMs >= cutoff }.forEach { wk ->
            wk.exercises.forEach { ex ->
                val done = ex.sets.count { it.completed }
                if (done > 0) counts[ex.muscleGroup.lowercase()] = (counts[ex.muscleGroup.lowercase()] ?: 0) + done
            }
        }
        val max = (counts.values.maxOrNull() ?: 1).toFloat()
        counts.mapValues { (_, v) -> (v / max).coerceIn(0.35f, 1f) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("statistics_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Last 7 days body graph (recording 03:31)
                item(key = "body_graph_7d") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Last 7 days body graph",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LastSevenDaysStrip(workouts = workouts)
                        HevyBodyHeatmap(
                            muscleIntensity = last7Dist,
                            height = 200.dp,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }

                // Advanced statistics list (ALL UNLOCKED — no PRO paywall!)
                item(key = "advanced_stats_list") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Advanced statistics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )

                        StatsNavRow(
                            icon = Icons.Filled.ShowChart,
                            title = "Set count per muscle group",
                            subtitle = "Number of sets logged for each muscle group.",
                            onClick = { onOpenSubPage(StatsSubPage.SET_COUNT_PER_MUSCLE) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsNavRow(
                            icon = Icons.Filled.Hexagon,
                            title = "Muscle distribution (Chart)",
                            subtitle = "Compare your current and previous muscle distributions.",
                            onClick = { onOpenSubPage(StatsSubPage.MUSCLE_CHART) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsNavRow(
                            icon = Icons.Filled.AccessibilityNew,
                            title = "Muscle distribution (Body)",
                            subtitle = "Weekly heat map of muscles worked.",
                            onClick = { onOpenSubPage(StatsSubPage.BODY_DISTRIBUTION) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsNavRow(
                            icon = com.example.ui.components.HevyIcons.Dumbbell,
                            title = "Main exercises",
                            subtitle = "List of exercises you do most often.",
                            onClick = { onOpenSubPage(StatsSubPage.MAIN_EXERCISES) },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsNavRow(
                            icon = Icons.Filled.EmojiEvents,
                            title = "Leaderboard Exercises",
                            subtitle = "List of the leaderboard-eligible exercises.",
                            onClick = { onOpenSubPage(StatsSubPage.LEADERBOARD_EXERCISES) },
                            modifier = Modifier.testTag("stats_leaderboard_exercises_row"),
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StatsNavRow(
                            icon = Icons.Filled.CalendarMonth,
                            title = "Monthly Report",
                            subtitle = "Recap of your monthly workouts and statistics.",
                            onClick = { onOpenSubPage(StatsSubPage.MONTHLY_REPORT) },
                            modifier = Modifier.testTag("stats_monthly_report_row"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LastSevenDaysStrip(workouts: List<WorkoutLog>) {
    val days = remember(workouts) {
        val workoutDayKeys = workouts.map {
            val c = Calendar.getInstance().apply { timeInMillis = it.startedAtEpochMs }
            "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
        }.toSet()
        val dowFmt = SimpleDateFormat("EEEEE", Locale.US)
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            Triple(
                dowFmt.format(cal.time),
                cal.get(Calendar.DAY_OF_MONTH).toString(),
                (offset == 0) to (key in workoutDayKeys),
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        days.forEach { (letter, dayNum, flags) ->
            val (isToday, trained) = flags
            Surface(
                color = when {
                    trained -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (trained) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (trained) Color.White else if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Leaderboard Exercises Screen matching recording 03:30–04:00:
 * Searchable list of leaderboard-eligible compound lifts with Est. 1RM, Heaviest Lift,
 * and Strength Standard tier breakdown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaderboardExercisesScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var showHelpDialog by remember { mutableStateOf(false) }
    var inspectingBenchmark by remember { mutableStateOf<LeaderboardBenchmark?>(null) }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) LEADERBOARD_BENCHMARKS
        else LEADERBOARD_BENCHMARKS.filter {
            it.name.lowercase().contains(q) || it.muscleGroup.lowercase().contains(q)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Leaderboard Exercises", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }, modifier = Modifier.testTag("leaderboard_help")) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "About Leaderboard Exercises")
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "leaderboard_search") {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search exercise") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("leaderboard_search_input"),
                    )
                }

                items(filtered, key = { it.exerciseId }) { bench ->
                    val rec = remember(bench.exerciseId, workouts) {
                        AnalyticsEngine.computeExerciseRecords(bench.exerciseId, workouts)
                    }
                    val tier = remember(rec.bestOneRmKg, bench) {
                        when {
                            rec.bestOneRmKg <= 0.0 -> null
                            rec.bestOneRmKg >= bench.eliteKg -> "Elite" to PrGold
                            rec.bestOneRmKg >= bench.advancedKg -> "Advanced" to HevyBlue
                            rec.bestOneRmKg >= bench.intermediateKg -> "Intermediate" to SetCompletedGreen
                            else -> "Novice" to WarmupAmber
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inspectingBenchmark = bench }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HevyExerciseAvatar(
                            muscleGroup = bench.muscleGroup,
                            equipment = bench.equipment,
                            size = 44.dp,
                            exerciseName = bench.name,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = bench.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (rec.bestOneRmKg > 0.0) {
                                    "${bench.muscleGroup} · Est. 1RM ${AnalyticsEngine.formatWeight(rec.bestOneRmKg, weightUnit)}"
                                } else {
                                    bench.muscleGroup
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (tier != null) {
                            Surface(
                                color = tier.second.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = tier.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tier.second,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Leaderboard Exercises") },
            text = {
                Text(
                    "Leaderboard-eligible exercises track your estimated 1-Rep Max (Epley formula) across standard barbell, dumbbell, kettlebell, and bodyweight lifts and rank your strength tier from Novice to Elite.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got it") }
            },
        )
    }

    inspectingBenchmark?.let { bench ->
        val rec = remember(bench.exerciseId, workouts) {
            AnalyticsEngine.computeExerciseRecords(bench.exerciseId, workouts)
        }
        val catalogItem = remember(bench.exerciseId) { ExerciseCatalog.findBuiltIn(bench.exerciseId) }
        AlertDialog(
            onDismissRequest = { inspectingBenchmark = null },
            title = { Text(bench.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (rec.bestOneRmKg > 0.0) {
                            "Your Best Est. 1RM: ${AnalyticsEngine.formatWeight(rec.bestOneRmKg, weightUnit)}\nHeaviest Weight: ${AnalyticsEngine.formatWeight(rec.heavierWeightKg, weightUnit)}"
                        } else {
                            "Log a completed set of ${bench.name} in any workout to unlock your strength tier."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Strength Tiers (Est. 1RM)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    TierRow("Novice", bench.noviceKg, weightUnit, WarmupAmber)
                    TierRow("Intermediate", bench.intermediateKg, weightUnit, SetCompletedGreen)
                    TierRow("Advanced", bench.advancedKg, weightUnit, HevyBlue)
                    TierRow("Elite", bench.eliteKg, weightUnit, PrGold)
                    if (!catalogItem?.instructions.isNullOrBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            text = catalogItem!!.instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingBenchmark = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun TierRow(label: String, kg: Double, weightUnit: WeightUnit, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.SemiBold)
        Text(AnalyticsEngine.formatWeight(kg, weightUnit), style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetCountPerMuscleScreen(
    workouts: List<WorkoutLog>,
    onBack: () -> Unit,
) {
    var selectedRange by remember { mutableStateOf(AnalyticsRange.ALL_TIME) }
    val distribution = remember(workouts, selectedRange) {
        AnalyticsEngine.computeMuscleSetDistribution(workouts, selectedRange)
    }
    val totalSets = distribution.values.sum().coerceAtLeast(1)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Set Count Per Muscle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnalyticsRange.entries.forEach { range ->
                        FilterChip(
                            selected = selectedRange == range,
                            onClick = { selectedRange = range },
                            label = { Text(range.label) },
                        )
                    }
                }
            }
            items(ALL_MUSCLE_ROWS) { muscle ->
                val count = distribution[muscle] ?: 0
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(muscle, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "$count sets",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (distribution.isEmpty()) 0f else (count.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }
    }
}

/**
 * Muscle Distribution (Chart) Screen matching recording 03:43.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MuscleDistributionChartScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    onBack: () -> Unit,
) {
    var selectedRange by remember { mutableStateOf(AnalyticsRange.DAYS_30) }
    val filtered = remember(workouts, selectedRange) {
        AnalyticsEngine.filterWorkoutsByRange(workouts, selectedRange)
    }
    val distribution = remember(workouts, selectedRange) {
        AnalyticsEngine.computeMuscleSetDistribution(workouts, selectedRange)
    }
    val totalDurationMin = remember(filtered) { filtered.sumOf { it.durationSeconds } / 60L }
    val totalVolKg = remember(filtered) { filtered.sumOf { it.totalVolumeKg } }
    val totalSets = remember(filtered) { filtered.sumOf { it.totalSets } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Muscle distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnalyticsRange.entries.forEach { range ->
                        FilterChip(
                            selected = selectedRange == range,
                            onClick = { selectedRange = range },
                            label = { Text(range.label) },
                        )
                    }
                }
            }
            item {
                MuscleRadarChart(distribution = distribution)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SummaryStatCard("Workouts", "${filtered.size}", null, Modifier.weight(1f))
                        SummaryStatCard("Duration", "${totalDurationMin}min", null, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SummaryStatCard("Volume", AnalyticsEngine.formatVolume(totalVolKg, weightUnit), null, Modifier.weight(1f))
                        SummaryStatCard("Sets", "$totalSets", null, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    deltaLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (!deltaLabel.isNullOrBlank()) {
                Text(
                    text = deltaLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        deltaLabel.contains("+") -> SetCompletedGreen
                        deltaLabel.contains("-") -> FailureCrimson
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

/**
 * Muscle Distribution (Body) Screen matching recording 03:48.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BodyDistributionScreen(
    workouts: List<WorkoutLog>,
    onBack: () -> Unit,
) {
    val weekDist = remember(workouts) {
        val cutoff = System.currentTimeMillis() - 7L * 24L * 3600L * 1000L
        val counts = mutableMapOf<String, Int>()
        workouts.filter { it.startedAtEpochMs >= cutoff }.forEach { wk ->
            wk.exercises.forEach { ex ->
                val done = ex.sets.count { it.completed }
                if (done > 0) counts[ex.muscleGroup] = (counts[ex.muscleGroup] ?: 0) + done
            }
        }
        counts
    }
    val totalSets = weekDist.values.sum()
    val heatmap = remember(weekDist) {
        val max = (weekDist.values.maxOrNull() ?: 1).toFloat()
        weekDist.entries.associate { (k, v) -> k.lowercase() to (v / max).coerceIn(0.35f, 1f) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Body distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                LastSevenDaysStrip(workouts = workouts)
                Spacer(Modifier.height(14.dp))
                HevyBodyHeatmap(muscleIntensity = heatmap, height = 195.dp)
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Muscle", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Sets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("$totalSets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            items(ALL_MUSCLE_ROWS) { muscle ->
                val count = weekDist[muscle] ?: 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(muscle, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainExercisesScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    onBack: () -> Unit,
) {
    val ranked = remember(workouts) {
        val map = mutableMapOf<String, Triple<String, Int, Double>>()
        workouts.forEach { wk ->
            wk.exercises.forEach { ex ->
                val doneSets = ex.sets.filter { it.completed }
                if (doneSets.isNotEmpty()) {
                    val prev = map[ex.exerciseId]
                    val vol = doneSets.sumOf { it.weightKg * it.reps }
                    map[ex.exerciseId] = Triple(
                        ex.exerciseName,
                        (prev?.second ?: 0) + 1,
                        (prev?.third ?: 0.0) + vol,
                    )
                }
            }
        }
        map.values.sortedByDescending { it.second }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Main exercises", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (ranked.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("No data yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(ranked) { (name, sessions, totalVol) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Total volume: ${AnalyticsEngine.formatVolume(totalVol, weightUnit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "$sessions×",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Monthly Report Screen matching recording 04:03–04:06:
 * - < > Month switcher + top title ("November Report")
 * - Interactive blue metric pills (Workouts | Duration | Volume | Sets) driving the chart
 * - 4 Summary cards with previous-month deltas (→ +N)
 * - Workout Days Log with flame streak icon + accurate weekday-aligned calendar grid
 * - Muscle Distribution radar chart with month-over-month legend
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthlyReportScreen(
    workouts: List<WorkoutLog>,
    weightUnit: WeightUnit,
    firstDaySunday: Boolean,
    onBack: () -> Unit,
) {
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedMetric by remember { mutableStateOf(MonthlyChartMetric.WORKOUTS) }

    val targetCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val prevCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset - 1)
        }
    }

    val monthOnlyName = remember(monthOffset) { SimpleDateFormat("MMMM", Locale.US).format(targetCal.time) }
    val monthYearTitle = remember(monthOffset) { SimpleDateFormat("MMMM yyyy", Locale.US).format(targetCal.time) }
    val prevMonthYearTitle = remember(monthOffset) { SimpleDateFormat("MMMM yyyy", Locale.US).format(prevCal.time) }

    val year = targetCal.get(Calendar.YEAR)
    val month = targetCal.get(Calendar.MONTH)
    val daysInMonth = targetCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = if (firstDaySunday) {
        targetCal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
    } else {
        (targetCal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Monday = 0
    }
    val weekdayLabels = if (firstDaySunday) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    val prevYear = prevCal.get(Calendar.YEAR)
    val prevMonth = prevCal.get(Calendar.MONTH)

    val monthWorkouts = remember(workouts, year, month) {
        val c = Calendar.getInstance()
        workouts.filter {
            c.timeInMillis = it.startedAtEpochMs
            c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
        }
    }
    val prevMonthWorkouts = remember(workouts, prevYear, prevMonth) {
        val c = Calendar.getInstance()
        workouts.filter {
            c.timeInMillis = it.startedAtEpochMs
            c.get(Calendar.YEAR) == prevYear && c.get(Calendar.MONTH) == prevMonth
        }
    }

    val trainedDays = remember(monthWorkouts) {
        val c = Calendar.getInstance()
        monthWorkouts.map {
            c.timeInMillis = it.startedAtEpochMs
            c.get(Calendar.DAY_OF_MONTH)
        }.toSet()
    }
    val streak = remember(workouts) { AnalyticsEngine.computeWeeklyStreak(workouts) }
    val distribution = remember(monthWorkouts) {
        val counts = mutableMapOf<String, Int>()
        monthWorkouts.forEach { wk ->
            wk.exercises.forEach { ex ->
                val done = ex.sets.count { it.completed }
                if (done > 0) counts[ex.muscleGroup] = (counts[ex.muscleGroup] ?: 0) + done
            }
        }
        counts
    }

    val curWorkouts = monthWorkouts.size
    val prevWorkouts = prevMonthWorkouts.size
    val curDurationMin = monthWorkouts.sumOf { it.durationSeconds } / 60L
    val prevDurationMin = prevMonthWorkouts.sumOf { it.durationSeconds } / 60L
    val curVolKg = monthWorkouts.sumOf { it.totalVolumeKg }
    val prevVolKg = prevMonthWorkouts.sumOf { it.totalVolumeKg }
    val curSets = monthWorkouts.sumOf { it.totalSets }
    val prevSets = prevMonthWorkouts.sumOf { it.totalSets }

    fun formatSignedDelta(diff: Long, suffix: String = ""): String = when {
        diff > 0L -> "→ +$diff$suffix"
        diff < 0L -> "→ $diff$suffix"
        else -> "→ 0$suffix"
    }

    val volDiffDisplay = AnalyticsEngine.kgToDisplay(curVolKg - prevVolKg, weightUnit)
    val volDeltaStr = when {
        volDiffDisplay > 0.05 -> "→ +${AnalyticsEngine.formatNumber(volDiffDisplay)} ${weightUnit.label}"
        volDiffDisplay < -0.05 -> "→ ${AnalyticsEngine.formatNumber(volDiffDisplay)} ${weightUnit.label}"
        else -> "→ 0 ${weightUnit.label}"
    }

    val weeklyBars = remember(monthWorkouts, selectedMetric, weightUnit) {
        val c = Calendar.getInstance()
        (1..5).map { wkNum ->
            val wkLogs = monthWorkouts.filter {
                c.timeInMillis = it.startedAtEpochMs
                (((c.get(Calendar.DAY_OF_MONTH) - 1) / 7) + 1).coerceAtMost(5) == wkNum
            }
            val value = when (selectedMetric) {
                MonthlyChartMetric.WORKOUTS -> wkLogs.size.toDouble()
                MonthlyChartMetric.DURATION -> wkLogs.sumOf { it.durationSeconds } / 60.0
                MonthlyChartMetric.VOLUME -> AnalyticsEngine.kgToDisplay(wkLogs.sumOf { it.totalVolumeKg }, weightUnit)
                MonthlyChartMetric.SETS -> wkLogs.sumOf { it.totalSets }.toDouble()
            }
            "W$wkNum" to value
        }
    }

    val heroMetricSummary = when (selectedMetric) {
        MonthlyChartMetric.WORKOUTS -> "$curWorkouts  ${formatSignedDelta((curWorkouts - prevWorkouts).toLong())}"
        MonthlyChartMetric.DURATION -> "${curDurationMin}min  ${formatSignedDelta(curDurationMin - prevDurationMin, "min")}"
        MonthlyChartMetric.VOLUME -> "${AnalyticsEngine.formatVolume(curVolKg, weightUnit)}  $volDeltaStr"
        MonthlyChartMetric.SETS -> "$curSets sets  ${formatSignedDelta(curSets - prevSets)}"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("$monthOnlyName Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Month Switcher + Hero Metric + Bar Chart + 4 Blue Pills (recording 04:03)
                item(key = "monthly_chart_block") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(monthYearTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = heroMetricSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { monthOffset-- },
                                    modifier = Modifier.testTag("monthly_report_prev"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                                }
                                IconButton(
                                    onClick = { if (monthOffset < 0) monthOffset++ },
                                    enabled = monthOffset < 0,
                                    modifier = Modifier.testTag("monthly_report_next"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                                }
                            }
                        }

                        WeeklyBarChart(bars = weeklyBars)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MonthlyChartMetric.entries.forEach { m ->
                                val selected = selectedMetric == m
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .clickable { selectedMetric = m }
                                        .testTag("monthly_metric_${m.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = m.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // 2x2 Summary Cards with Previous-Month Deltas (recording 04:03)
                item(key = "monthly_summary_cards") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SummaryStatCard(
                                label = "Workouts",
                                value = "$curWorkouts",
                                deltaLabel = formatSignedDelta((curWorkouts - prevWorkouts).toLong()),
                                modifier = Modifier.weight(1f),
                            )
                            SummaryStatCard(
                                label = "Duration",
                                value = "${curDurationMin}min",
                                deltaLabel = formatSignedDelta(curDurationMin - prevDurationMin, "min"),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SummaryStatCard(
                                label = "Volume",
                                value = AnalyticsEngine.formatVolume(curVolKg, weightUnit),
                                deltaLabel = volDeltaStr,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryStatCard(
                                label = "Sets",
                                value = "$curSets",
                                deltaLabel = formatSignedDelta(curSets - prevSets),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Workout Days Log with Weekday Headers & Proper Alignment (recording 04:04)
                item(key = "monthly_days_log") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Workout Days Log",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Icon(Icons.Filled.LocalFireDepartment, null, tint = FailureCrimson, modifier = Modifier.size(30.dp))
                        Text("$streak Week Streak", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdayLabels.forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        val totalCells = firstDayOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                for (c in 0 until 7) {
                                    val dayNum = r * 7 + c - firstDayOffset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val trained = dayNum in trainedDays
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.15f)
                                                .clip(CircleShape)
                                                .background(if (trained) MaterialTheme.colorScheme.primary else Color.Transparent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (trained) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (trained) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Muscle Distribution Radar + Month Legend (recording 04:04)
                item(key = "monthly_radar") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Muscle Distribution",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        MuscleRadarChart(distribution = distribution)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
                                Text(prevMonthYearTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                Text(monthYearTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}
