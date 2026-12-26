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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.RoutineSet
import com.example.data.model.SetType
import com.example.ui.theme.DropSetViolet
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.SetCompletedGreen
import com.example.ui.theme.WarmupAmber

private data class ExploreProgram(
    val id: String,
    val title: String,
    val badgeTop: String,
    val badgeBottom: String,
    val badgeAccent: Color,
    val level: String,
    val goal: String,
    val equipment: String,
    val description: String,
    val routines: List<Routine>,
)

private data class ExploreRoutineCategory(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val routines: List<Routine>,
)

private enum class FilterSheetType {
    LEVEL,
    GOAL,
    EQUIPMENT,
}

private fun exTemplate(
    id: String,
    sets: Int,
    repsMin: Long,
    repsMax: Long = 0L,
    restSec: Long = 90L,
    warmUps: Int = 0,
): RoutineExercise {
    val item = ExerciseCatalog.findBuiltIn(id)
    val useRange = repsMax > repsMin
    val setList = buildList {
        repeat(warmUps) { idx ->
            add(RoutineSet(SetType.WARMUP.name, 0.0, if (idx == 0) 10L else 5L, if (useRange) 12L else 0L, 0.0))
        }
        repeat(sets) {
            add(RoutineSet(SetType.NORMAL.name, 0.0, repsMin, repsMax, 8.0))
        }
    }
    return RoutineExercise(
        exerciseId = id,
        exerciseName = item?.name ?: id,
        muscleGroup = item?.muscleGroup ?: "Full Body",
        equipment = item?.equipment ?: "Barbell",
        restSeconds = restSec,
        useRepRange = useRange,
        sets = setList,
    )
}

private fun buildExplorePrograms(): List<ExploreProgram> = listOf(
    ExploreProgram(
        id = "beg_ppl",
        title = "Beginner Push/Pull/Legs (Gym Equipment)",
        badgeTop = "PUSH\nPULL",
        badgeBottom = "LEGS",
        badgeAccent = HevyBlue,
        level = "Beginner",
        goal = "Hypertrophy",
        equipment = "Gym Equipment",
        description = "Classic 3-day Push, Pull, and Legs foundation focusing on safe compound progressions.",
        routines = listOf(
            Routine(
                title = "Push Day (Beginner)",
                notes = "Chest, shoulders, and triceps focus.",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("bench_press_barbell", 3, 8L, 10L, 120L, warmUps = 1),
                    exTemplate("incline_press_dumbbell", 3, 10L, 12L, 90L),
                    exTemplate("ohp_dumbbell", 3, 10L, 12L, 90L),
                    exTemplate("lateral_raise_db", 3, 12L, 15L, 75L),
                    exTemplate("triceps_rope_pushdown", 3, 12L, 15L, 75L),
                ),
            ),
            Routine(
                title = "Pull Day (Beginner)",
                notes = "Back width, rowing thickness, and biceps.",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("lat_pulldown_cable", 3, 10L, 12L, 90L, warmUps = 1),
                    exTemplate("seated_cable_row", 3, 10L, 12L, 90L),
                    exTemplate("single_arm_row_db", 3, 10L, 12L, 90L),
                    exTemplate("face_pull", 3, 15L, 20L, 60L),
                    exTemplate("dumbbell_curl", 3, 10L, 12L, 60L),
                ),
            ),
            Routine(
                title = "Leg Day (Beginner)",
                notes = "Quads, hamstrings, glutes, and calves.",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("squat_barbell", 3, 8L, 10L, 150L, warmUps = 1),
                    exTemplate("leg_press_machine", 3, 10L, 12L, 120L),
                    exTemplate("lying_leg_curl", 3, 10L, 12L, 90L),
                    exTemplate("leg_extension_machine", 3, 12L, 15L, 75L),
                    exTemplate("standing_calf_raise", 3, 12L, 15L, 60L),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "int_full_body",
        title = "Intermediate Full-Body (Gym Equipment)",
        badgeTop = "FULL",
        badgeBottom = "BODY",
        badgeAccent = HevyBlue,
        level = "Intermediate",
        goal = "General Fitness",
        equipment = "Gym Equipment",
        description = "3 balanced full-body sessions hitting every major muscle group with high frequency.",
        routines = listOf(
            Routine(
                title = "Full Body A",
                exercises = listOf(
                    exTemplate("squat_barbell", 3, 6L, 8L, 150L, warmUps = 2),
                    exTemplate("bench_press_barbell", 3, 6L, 10L, 120L, warmUps = 1),
                    exTemplate("bent_over_row_barbell", 3, 8L, 10L, 120L),
                    exTemplate("lateral_raise_db", 3, 12L, 15L, 75L),
                    exTemplate("plank", 3, 60L, restSec = 60L),
                ),
            ),
            Routine(
                title = "Full Body B",
                exercises = listOf(
                    exTemplate("deadlift_barbell", 3, 5L, 8L, 180L, warmUps = 2),
                    exTemplate("ohp_barbell", 3, 6L, 10L, 120L, warmUps = 1),
                    exTemplate("pull_up", 3, 8L, 12L, 120L),
                    exTemplate("bulgarian_split_squat", 3, 10L, 12L, 90L),
                    exTemplate("triceps_rope_pushdown", 3, 12L, 15L, 60L),
                ),
            ),
            Routine(
                title = "Full Body C",
                exercises = listOf(
                    exTemplate("leg_press_machine", 3, 10L, 12L, 120L),
                    exTemplate("incline_press_dumbbell", 3, 8L, 12L, 90L),
                    exTemplate("seated_cable_row", 3, 10L, 12L, 90L),
                    exTemplate("rdl_dumbbell", 3, 8L, 12L, 120L),
                    exTemplate("hammer_curl_db", 3, 10L, 14L, 60L),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "int_ppl",
        title = "Intermediate Push/Pull/Legs (Gym Equipment)",
        badgeTop = "PUSH\nPULL",
        badgeBottom = "LEGS",
        badgeAccent = HevyBlue,
        level = "Intermediate",
        goal = "Hypertrophy",
        equipment = "Gym Equipment",
        description = "Higher-volume 3-day hypertrophy Push/Pull/Legs template with dedicated isolation work.",
        routines = listOf(
            Routine(
                title = "Intermediate Push",
                exercises = listOf(
                    exTemplate("bench_press_barbell", 4, 6L, 8L, 150L, warmUps = 2),
                    exTemplate("incline_press_dumbbell", 3, 8L, 12L, 120L),
                    exTemplate("cable_crossover", 3, 12L, 15L, 90L),
                    exTemplate("ohp_dumbbell", 3, 8L, 10L, 120L),
                    exTemplate("lateral_raise_cable", 4, 12L, 15L, 75L),
                    exTemplate("overhead_triceps_cable", 3, 12L, 15L, 75L),
                ),
            ),
            Routine(
                title = "Intermediate Pull",
                exercises = listOf(
                    exTemplate("bent_over_row_barbell", 4, 6L, 10L, 150L, warmUps = 1),
                    exTemplate("pull_up", 3, 8L, 12L, 120L),
                    exTemplate("chest_supported_row", 3, 10L, 12L, 90L),
                    exTemplate("rear_delt_fly_machine", 3, 12L, 15L, 75L),
                    exTemplate("barbell_curl", 3, 8L, 12L, 75L),
                    exTemplate("incline_db_curl", 3, 10L, 12L, 60L),
                ),
            ),
            Routine(
                title = "Intermediate Legs",
                exercises = listOf(
                    exTemplate("squat_barbell", 4, 6L, 8L, 180L, warmUps = 2),
                    exTemplate("rdl_barbell", 3, 8L, 10L, 120L),
                    exTemplate("hack_squat_machine", 3, 10L, 12L, 120L),
                    exTemplate("seated_leg_curl", 3, 10L, 12L, 90L),
                    exTemplate("standing_calf_raise", 4, 12L, 15L, 60L),
                    exTemplate("cable_crunch", 3, 12L, 15L, 60L),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "ppl_6day_pro",
        title = "6-Day Push/Pull/Legs Hypertrophy (Gym Equipment)",
        badgeTop = "6-DAY",
        badgeBottom = "PPL",
        badgeAccent = SetCompletedGreen,
        level = "Advanced",
        goal = "Hypertrophy",
        equipment = "Gym Equipment",
        description = "Complete Monday–Saturday 6-day Push/Pull/Legs split hitting every muscle twice weekly.",
        routines = ExerciseCatalog.buildDefaultSixDayPplRoutines("", ""),
    ),
    ExploreProgram(
        id = "upper_lower_4d",
        title = "Upper / Lower 4-Day Split (Gym Equipment)",
        badgeTop = "UPPER",
        badgeBottom = "LOWER",
        badgeAccent = WarmupAmber,
        level = "Intermediate",
        goal = "Strength",
        equipment = "Gym Equipment",
        description = "Four focused days balancing heavy compound lifts and targeted hypertrophy work.",
        routines = listOf(
            Routine(
                title = "Upper Power",
                exercises = listOf(
                    exTemplate("bench_press_barbell", 4, 5L, 6L, 180L, warmUps = 2),
                    exTemplate("bent_over_row_barbell", 4, 6L, 8L, 150L),
                    exTemplate("ohp_barbell", 3, 6L, 8L, 120L),
                    exTemplate("pull_up", 3, 6L, 10L, 120L),
                    exTemplate("skullcrusher_ez", 3, 8L, 12L, 75L),
                    exTemplate("barbell_curl", 3, 8L, 12L, 75L),
                ),
            ),
            Routine(
                title = "Lower Power",
                exercises = listOf(
                    exTemplate("squat_barbell", 4, 5L, 6L, 180L, warmUps = 2),
                    exTemplate("rdl_barbell", 4, 6L, 8L, 150L),
                    exTemplate("leg_press_machine", 3, 8L, 12L, 120L),
                    exTemplate("lying_leg_curl", 3, 8L, 12L, 90L),
                    exTemplate("standing_calf_raise", 4, 10L, 15L, 60L),
                ),
            ),
            Routine(
                title = "Upper Hypertrophy",
                exercises = listOf(
                    exTemplate("incline_press_dumbbell", 3, 8L, 12L, 120L),
                    exTemplate("lat_pulldown_cable", 3, 10L, 12L, 90L),
                    exTemplate("cable_crossover", 3, 12L, 15L, 75L),
                    exTemplate("seated_cable_row", 3, 10L, 12L, 90L),
                    exTemplate("lateral_raise_db", 4, 12L, 15L, 60L),
                    exTemplate("hammer_curl_db", 3, 10L, 14L, 60L),
                ),
            ),
            Routine(
                title = "Lower Hypertrophy",
                exercises = listOf(
                    exTemplate("hack_squat_machine", 3, 10L, 12L, 120L),
                    exTemplate("hip_thrust_barbell", 3, 8L, 12L, 120L),
                    exTemplate("bulgarian_split_squat", 3, 10L, 12L, 90L),
                    exTemplate("seated_leg_curl", 3, 12L, 15L, 75L),
                    exTemplate("seated_calf_raise", 4, 12L, 15L, 60L),
                    exTemplate("hanging_leg_raise", 3, 10L, 15L, 60L),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "strength_5x5",
        title = "Classic 5×5 Strength Program (Gym Equipment)",
        badgeTop = "5×5",
        badgeBottom = "POWER",
        badgeAccent = FailureCrimson,
        level = "Beginner",
        goal = "Strength",
        equipment = "Gym Equipment",
        description = "Alternating A/B barbell linear progression built around Squat, Bench, Row, OHP, and Deadlift.",
        routines = listOf(
            Routine(
                title = "5×5 Workout A",
                exercises = listOf(
                    exTemplate("squat_barbell", 5, 5L, restSec = 180L, warmUps = 2),
                    exTemplate("bench_press_barbell", 5, 5L, restSec = 180L, warmUps = 2),
                    exTemplate("bent_over_row_barbell", 5, 5L, restSec = 150L, warmUps = 1),
                ),
            ),
            Routine(
                title = "5×5 Workout B",
                exercises = listOf(
                    exTemplate("squat_barbell", 5, 5L, restSec = 180L, warmUps = 2),
                    exTemplate("ohp_barbell", 5, 5L, restSec = 180L, warmUps = 2),
                    exTemplate("deadlift_barbell", 1, 5L, restSec = 180L, warmUps = 2),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "db_only_split",
        title = "Dumbbells Only 4-Day Split (Dumbbells Only)",
        badgeTop = "DB",
        badgeBottom = "ONLY",
        badgeAccent = DropSetViolet,
        level = "Beginner",
        goal = "Hypertrophy",
        equipment = "Dumbbells Only",
        description = "Build muscle at home or in a busy gym using nothing but a pair of dumbbells and a bench.",
        routines = listOf(
            Routine(
                title = "DB Upper Push",
                exercises = listOf(
                    exTemplate("bench_press_dumbbell", 4, 8L, 12L, 90L),
                    exTemplate("incline_press_dumbbell", 3, 10L, 12L, 90L),
                    exTemplate("ohp_dumbbell", 3, 8L, 12L, 90L),
                    exTemplate("lateral_raise_db", 4, 12L, 15L, 60L),
                    exTemplate("skullcrusher_db", 3, 10L, 12L, 75L),
                ),
            ),
            Routine(
                title = "DB Upper Pull",
                exercises = listOf(
                    exTemplate("single_arm_row_db", 4, 8L, 12L, 90L),
                    exTemplate("shrug_dumbbell", 3, 12L, 15L, 60L),
                    exTemplate("dumbbell_curl", 3, 10L, 12L, 60L),
                    exTemplate("hammer_curl_db", 3, 10L, 14L, 60L),
                    exTemplate("concentration_curl", 3, 12L, 15L, 60L),
                ),
            ),
            Routine(
                title = "DB Lower Body",
                exercises = listOf(
                    exTemplate("bulgarian_split_squat", 4, 8L, 12L, 90L),
                    exTemplate("rdl_dumbbell", 4, 8L, 12L, 90L),
                    exTemplate("walking_lunge_db", 3, 12L, 16L, 90L),
                    exTemplate("reverse_lunge_db", 3, 10L, 12L, 75L),
                ),
            ),
        ),
    ),
    ExploreProgram(
        id = "bodyweight_at_home",
        title = "Bodyweight Home Shred (Bodyweight)",
        badgeTop = "HOME",
        badgeBottom = "FIT",
        badgeAccent = SetCompletedGreen,
        level = "Beginner",
        goal = "General Fitness",
        equipment = "Bodyweight",
        description = "Zero equipment needed—strength, core stability, and conditioning anywhere.",
        routines = listOf(
            Routine(
                title = "Bodyweight Upper & Core",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("push_up", 4, 12L, 20L, 75L),
                    exTemplate("pull_up", 3, 6L, 12L, 90L),
                    exTemplate("triceps_dip", 3, 10L, 15L, 75L),
                    exTemplate("plank", 3, 60L, restSec = 60L),
                    exTemplate("bicycle_crunch", 3, 20L, 30L, 45L),
                ),
            ),
            Routine(
                title = "Bodyweight Lower & Conditioning",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("sissy_squat", 3, 12L, 15L, 75L),
                    exTemplate("nordic_curl", 3, 6L, 10L, 90L),
                    exTemplate("burpee", 4, 12L, 15L, 60L),
                    exTemplate("v_up", 3, 12L, 18L, 60L),
                ),
            ),
        ),
    ),
)

private fun buildExploreCategories(): List<ExploreRoutineCategory> = listOf(
    ExploreRoutineCategory(
        id = "at_home",
        title = "At home",
        icon = Icons.Filled.Home,
        accent = HevyBlue,
        routines = listOf(
            Routine(
                title = "20-Min Home Full Body",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 180L, restSec = 0L),
                    exTemplate("push_up", 3, 12L, 20L, 60L),
                    exTemplate("goblet_squat_kb", 3, 12L, 15L, 75L),
                    exTemplate("plank", 3, 60L, restSec = 45L),
                    exTemplate("dead_bug", 3, 12L, 16L, 45L),
                ),
            ),
            Routine(
                title = "Home Core & Glutes",
                exercises = listOf(
                    exTemplate("glute_bridge_barbell", 4, 12L, 15L, 60L),
                    exTemplate("side_plank", 3, 45L, restSec = 45L),
                    exTemplate("bicycle_crunch", 3, 20L, 25L, 45L),
                    exTemplate("v_up", 3, 12L, 15L, 45L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "travel",
        title = "Travel",
        icon = Icons.Filled.Luggage,
        accent = Color(0xFF64B5F6),
        routines = listOf(
            Routine(
                title = "Hotel Room Express",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 180L, restSec = 0L),
                    exTemplate("push_up", 4, 15L, 25L, 60L),
                    exTemplate("burpee", 3, 12L, 15L, 60L),
                    exTemplate("plank", 3, 60L, restSec = 45L),
                    exTemplate("stretching", 1, 300L, restSec = 0L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "dumbbells_only",
        title = "Dumbbells Only",
        icon = Icons.Filled.FitnessCenter,
        accent = Color(0xFFB0BEC5),
        routines = listOf(
            Routine(
                title = "Dumbbell Full-Body Blast",
                exercises = listOf(
                    exTemplate("bench_press_dumbbell", 3, 8L, 12L, 90L),
                    exTemplate("single_arm_row_db", 3, 10L, 12L, 90L),
                    exTemplate("ohp_dumbbell", 3, 8L, 12L, 90L),
                    exTemplate("rdl_dumbbell", 3, 10L, 12L, 90L),
                    exTemplate("walking_lunge_db", 3, 12L, 16L, 90L),
                    exTemplate("hammer_curl_db", 3, 10L, 14L, 60L),
                ),
            ),
            Routine(
                title = "Dumbbell Arms & Shoulders",
                exercises = listOf(
                    exTemplate("arnold_press_db", 3, 10L, 12L, 90L),
                    exTemplate("lateral_raise_db", 4, 12L, 15L, 60L),
                    exTemplate("incline_db_curl", 3, 10L, 12L, 60L),
                    exTemplate("skullcrusher_db", 3, 10L, 12L, 60L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "band",
        title = "Band",
        icon = Icons.Filled.LinearScale,
        accent = HevyBlue,
        routines = listOf(
            Routine(
                title = "Mobility & Pump Session",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 300L, restSec = 0L),
                    exTemplate("face_pull", 3, 15L, 20L, 60L),
                    exTemplate("pallof_press", 3, 12L, 15L, 60L),
                    exTemplate("lateral_raise_cable", 3, 15L, 20L, 60L),
                    exTemplate("stretching", 1, 300L, restSec = 0L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "cardio_hiit",
        title = "Cardio & HIIT",
        icon = Icons.Filled.DirectionsRun,
        accent = FailureCrimson,
        routines = listOf(
            Routine(
                title = "HIIT Conditioning Circuit",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 240L, restSec = 0L),
                    exTemplate("kettlebell_swing", 4, 15L, 20L, 60L),
                    exTemplate("battle_ropes", 4, 45L, restSec = 45L),
                    exTemplate("burpee", 4, 12L, 15L, 60L),
                    exTemplate("jump_rope", 4, 90L, restSec = 45L),
                ),
            ),
            Routine(
                title = "Zone 2 Endurance",
                exercises = listOf(
                    exTemplate("treadmill", 1, 1200L, restSec = 0L),
                    exTemplate("rowing_machine", 1, 900L, restSec = 0L),
                    exTemplate("stair_machine", 1, 600L, restSec = 0L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "gym",
        title = "Gym",
        icon = Icons.Filled.FitnessCenter,
        accent = WarmupAmber,
        routines = listOf(
            Routine(
                title = "Chest & Back Arnold Split",
                exercises = listOf(
                    exTemplate("bench_press_barbell", 4, 6L, 10L, 150L, warmUps = 2),
                    exTemplate("pull_up", 4, 8L, 12L, 120L),
                    exTemplate("incline_press_dumbbell", 3, 10L, 12L, 90L),
                    exTemplate("seated_cable_row", 3, 10L, 12L, 90L),
                    exTemplate("pec_deck_machine", 3, 12L, 15L, 75L),
                    exTemplate("straight_arm_pulldown", 3, 12L, 15L, 75L),
                ),
            ),
            Routine(
                title = "Arm Day Finisher",
                exercises = listOf(
                    exTemplate("close_grip_bench", 3, 8L, 10L, 120L),
                    exTemplate("ez_bar_curl", 3, 8L, 12L, 75L),
                    exTemplate("triceps_rope_pushdown", 3, 12L, 15L, 60L),
                    exTemplate("hammer_curl_db", 3, 10L, 14L, 60L),
                    exTemplate("overhead_triceps_cable", 3, 12L, 15L, 60L),
                    exTemplate("preacher_curl", 3, 10L, 12L, 60L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "bodyweight",
        title = "Bodyweight",
        icon = Icons.Filled.AccessibilityNew,
        accent = SetCompletedGreen,
        routines = listOf(
            Routine(
                title = "Calisthenics Strength",
                exercises = listOf(
                    exTemplate("pull_up", 4, 6L, 12L, 120L),
                    exTemplate("chest_dip", 4, 8L, 14L, 90L),
                    exTemplate("push_up", 3, 15L, 25L, 75L),
                    exTemplate("hanging_leg_raise", 3, 10L, 15L, 60L),
                    exTemplate("ab_wheel_rollout", 3, 10L, 15L, 60L),
                ),
            ),
        ),
    ),
    ExploreRoutineCategory(
        id = "suspension",
        title = "Suspension Band",
        icon = Icons.Filled.SportsGymnastics,
        accent = DropSetViolet,
        routines = listOf(
            Routine(
                title = "Suspension Full Body",
                exercises = listOf(
                    exTemplate("ex_warm_up", 1, 240L, restSec = 0L),
                    exTemplate("push_up", 3, 12L, 15L, 75L),
                    exTemplate("chin_up", 3, 8L, 12L, 90L),
                    exTemplate("bulgarian_split_squat", 3, 10L, 12L, 75L),
                    exTemplate("plank", 3, 60L, restSec = 45L),
                ),
            ),
        ),
    ),
)

/**
 * Hevy Explore Screen matching recording 00:12–00:14:
 * - Programs with Level / Goal / Equipment filter chips + "Show all X programs"
 * - Routines 2-column category grid (At home, Travel, Dumbbells Only, Band, Cardio & HIIT, Gym, Bodyweight, Suspension Band)
 * - Program detail preview with 1-tap "Save Program" (unlimited folders & routines!)
 * - Category routines list with "Save Routine" & "Start Routine"
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onSaveProgram: (String, List<Routine>) -> Unit,
    onSaveRoutine: (Routine) -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onBack: () -> Unit,
) {
    val allPrograms = remember { buildExplorePrograms() }
    val allCategories = remember { buildExploreCategories() }

    var selectedLevel by remember { mutableStateOf("All") }
    var selectedGoal by remember { mutableStateOf("All") }
    var selectedEquipment by remember { mutableStateOf("All") }
    var showAllPrograms by remember { mutableStateOf(false) }
    var activeFilterSheet by remember { mutableStateOf<FilterSheetType?>(null) }

    var inspectingProgram by remember { mutableStateOf<ExploreProgram?>(null) }
    var inspectingCategory by remember { mutableStateOf<ExploreRoutineCategory?>(null) }

    BackHandler {
        when {
            inspectingProgram != null -> inspectingProgram = null
            inspectingCategory != null -> inspectingCategory = null
            else -> onBack()
        }
    }

    // Program Detail Preview Sub-Screen
    inspectingProgram?.let { program ->
        ExploreProgramDetailView(
            program = program,
            onSaveProgram = {
                onSaveProgram(program.title, program.routines)
                inspectingProgram = null
            },
            onStartRoutine = { routine ->
                inspectingProgram = null
                onStartRoutine(routine)
            },
            onBack = { inspectingProgram = null },
        )
        return
    }

    // Category Routines Sub-Screen
    inspectingCategory?.let { category ->
        ExploreCategoryRoutinesView(
            category = category,
            onSaveRoutine = onSaveRoutine,
            onStartRoutine = { routine ->
                inspectingCategory = null
                onStartRoutine(routine)
            },
            onBack = { inspectingCategory = null },
        )
        return
    }

    val filteredPrograms = remember(allPrograms, selectedLevel, selectedGoal, selectedEquipment) {
        allPrograms.filter { p ->
            (selectedLevel == "All" || p.level == selectedLevel) &&
                (selectedGoal == "All" || p.goal == selectedGoal) &&
                (selectedEquipment == "All" || p.equipment == selectedEquipment)
        }
    }
    val visiblePrograms = if (showAllPrograms) filteredPrograms else filteredPrograms.take(3)
    val activeFilterCount = listOf(selectedLevel, selectedGoal, selectedEquipment).count { it != "All" }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("explore_back")) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "programs_header") {
                    Text(
                        text = "Programs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                // Filter Chip Row: Filters | Level ▾ | Goal ▾ | Equipment ▾ (recording 00:12)
                item(key = "program_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .clickable {
                                    selectedLevel = "All"
                                    selectedGoal = "All"
                                    selectedEquipment = "All"
                                }
                                .testTag("explore_clear_filters"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Reset filters",
                                    tint = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "Filters",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        ExploreDropdownChip(
                            label = if (selectedLevel == "All") "Level" else selectedLevel,
                            active = selectedLevel != "All",
                            onClick = { activeFilterSheet = FilterSheetType.LEVEL },
                            modifier = Modifier.testTag("explore_filter_level"),
                        )
                        ExploreDropdownChip(
                            label = if (selectedGoal == "All") "Goal" else selectedGoal,
                            active = selectedGoal != "All",
                            onClick = { activeFilterSheet = FilterSheetType.GOAL },
                            modifier = Modifier.testTag("explore_filter_goal"),
                        )
                        ExploreDropdownChip(
                            label = if (selectedEquipment == "All") "Equipment" else selectedEquipment,
                            active = selectedEquipment != "All",
                            onClick = { activeFilterSheet = FilterSheetType.EQUIPMENT },
                            modifier = Modifier.testTag("explore_filter_equipment"),
                        )
                    }
                }

                if (visiblePrograms.isEmpty()) {
                    item(key = "no_programs_match") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No programs match those filters. Tap Filters to reset.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(visiblePrograms, key = { it.id }) { program ->
                        ExploreProgramCard(
                            program = program,
                            onClick = { inspectingProgram = program },
                        )
                    }
                }

                // "Show all X programs" full-width dark button (recording 00:12)
                if (filteredPrograms.size > 3) {
                    item(key = "show_all_programs_btn") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clickable { showAllPrograms = !showAllPrograms }
                                .testTag("explore_show_all_programs"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (showAllPrograms) "Show fewer programs" else "Show all ${filteredPrograms.size} programs",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Routines 2-column category grid (recording 00:13–00:14)
                item(key = "routines_section_header") {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Routines",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                val categoryRows = allCategories.chunked(2)
                items(categoryRows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { cat ->
                            ExploreCategoryTile(
                                category = cat,
                                onClick = { inspectingCategory = cat },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    // Filter Picker Sheet
    activeFilterSheet?.let { sheetType ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val (sheetTitle, options, current) = when (sheetType) {
            FilterSheetType.LEVEL -> Triple("Select Level", listOf("All", "Beginner", "Intermediate", "Advanced"), selectedLevel)
            FilterSheetType.GOAL -> Triple("Select Goal", listOf("All", "Hypertrophy", "Strength", "General Fitness"), selectedGoal)
            FilterSheetType.EQUIPMENT -> Triple("Select Equipment", listOf("All", "Gym Equipment", "Dumbbells Only", "Bodyweight"), selectedEquipment)
        }
        ModalBottomSheet(
            onDismissRequest = { activeFilterSheet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = sheetTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
                options.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (sheetType) {
                                    FilterSheetType.LEVEL -> selectedLevel = opt
                                    FilterSheetType.GOAL -> selectedGoal = opt
                                    FilterSheetType.EQUIPMENT -> selectedEquipment = opt
                                }
                                activeFilterSheet = null
                            }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (opt == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (opt == current) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        if (opt == current) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ExploreDropdownChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(38.dp)
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ExploreProgramCard(
    program: ExploreProgram,
    onClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("explore_program_${program.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Iconic Hevy white graphic tile on left (recording 00:12)
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = program.badgeTop,
                        color = program.badgeAccent,
                        fontSize = 13.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = program.badgeBottom,
                        color = Color(0xFF101012),
                        fontSize = 15.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = program.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${program.routines.size} routines · ${program.level}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExploreCategoryTile(
    category: ExploreRoutineCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(82.dp)
            .clickable { onClick() }
            .testTag("explore_category_${category.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(category.accent.copy(alpha = 0.18f))
                    .align(Alignment.BottomEnd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = category.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreProgramDetailView(
    program: ExploreProgram,
    onSaveProgram: () -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Program", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(program.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${program.level} · ${program.goal} · ${program.equipment}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = program.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onSaveProgram,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("explore_save_program_button"),
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Program (${program.routines.size} Routines)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                items(program.routines, key = { it.title }) { routine ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(routine.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = routine.exercises.joinToString(", ") { it.exerciseName },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            OutlinedButton(
                                onClick = { onStartRoutine(routine) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                            ) {
                                Text("Start Routine Now", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreCategoryRoutinesView(
    category: ExploreRoutineCategory,
    onSaveRoutine: (Routine) -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(category.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(category.routines, key = { it.title }) { routine ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(routine.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = routine.exercises.joinToString(", ") { it.exerciseName },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onSaveRoutine(routine) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Save Routine")
                                }
                                Button(
                                    onClick = { onStartRoutine(routine) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                ) {
                                    Text("Start Routine", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
