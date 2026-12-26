package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Built-in Hevy-style anatomical exercise pose catalog.
 * Renders a dark-charcoal athlete + gym equipment with Hevy's signature coral-red active muscle
 * highlight on a crisp white circular background so every exercise is immediately recognizable
 * offline and while remote illustrations load.
 */
enum class ExercisePose {
    WARM_UP,
    BENCH_PRESS_FLAT,
    BENCH_PRESS_INCLINE,
    CABLE_FLY,
    CHEST_PRESS_MACHINE,
    PUSH_UP,
    DIP,
    SHOULDER_PRESS,
    LATERAL_RAISE,
    FACE_PULL_REAR_DELT,
    TRICEPS_PUSHDOWN,
    OVERHEAD_TRICEPS,
    SKULLCRUSHER,
    BENT_OVER_ROW,
    PULL_UP,
    LAT_PULLDOWN,
    SEATED_ROW,
    SHRUG,
    BICEP_CURL,
    PREACHER_CURL,
    SQUAT,
    LEG_PRESS,
    LEG_EXTENSION,
    LEG_CURL,
    DEADLIFT_RDL,
    HIP_THRUST,
    LUNGE,
    CALF_RAISE,
    HANGING_LEG_RAISE,
    PLANK_CORE,
    CARDIO_RUN,
}

fun resolveExercisePose(
    exerciseName: String,
    muscleGroup: String,
    equipment: String,
): ExercisePose {
    val name = exerciseName.lowercase()
    val muscle = muscleGroup.lowercase()
    val equip = equipment.lowercase()

    return when {
        name.contains("warm up") || name.contains("warmup") || name.contains("stretch") || name.contains("jumping") ->
            ExercisePose.WARM_UP
        name.contains("incline") && (name.contains("bench") || name.contains("press") || name.contains("chest")) ->
            ExercisePose.BENCH_PRESS_INCLINE
        name.contains("bench press") || name.contains("floor press") ->
            ExercisePose.BENCH_PRESS_FLAT
        name.contains("fly") || name.contains("crossover") || name.contains("pec deck") || name.contains("butterfly") ->
            if (name.contains("rear delt") || name.contains("reverse")) ExercisePose.FACE_PULL_REAR_DELT else ExercisePose.CABLE_FLY
        name.contains("chest press") -> ExercisePose.CHEST_PRESS_MACHINE
        name.contains("push up") || name.contains("push-up") || name.contains("pushup") -> ExercisePose.PUSH_UP
        name.contains("dip") -> ExercisePose.DIP
        name.contains("overhead press") || name.contains("shoulder press") || name.contains("arnold press") || name.contains("military press") ->
            ExercisePose.SHOULDER_PRESS
        name.contains("lateral raise") || name.contains("front raise") -> ExercisePose.LATERAL_RAISE
        name.contains("face pull") || name.contains("rear delt") || name.contains("reverse fly") ->
            ExercisePose.FACE_PULL_REAR_DELT
        name.contains("pushdown") || name.contains("push down") -> ExercisePose.TRICEPS_PUSHDOWN
        name.contains("overhead triceps") || name.contains("overhead tricep") || name.contains("tricep extension") || name.contains("triceps extension") ->
            ExercisePose.OVERHEAD_TRICEPS
        name.contains("skullcrusher") || name.contains("skull crusher") || name.contains("kickback") ->
            if (muscle.contains("glute")) ExercisePose.LUNGE else ExercisePose.SKULLCRUSHER
        name.contains("pull up") || name.contains("pull-up") || name.contains("chin up") || name.contains("chin-up") ->
            ExercisePose.PULL_UP
        name.contains("pulldown") || name.contains("pull down") -> ExercisePose.LAT_PULLDOWN
        name.contains("seated") && name.contains("row") -> ExercisePose.SEATED_ROW
        name.contains("iso-lateral row") || name.contains("chest supported") || name.contains("t-bar") ->
            ExercisePose.SEATED_ROW
        name.contains("row") -> ExercisePose.BENT_OVER_ROW
        name.contains("shrug") || name.contains("farmers") -> ExercisePose.SHRUG
        name.contains("preacher") || name.contains("spider curl") || name.contains("concentration") ->
            ExercisePose.PREACHER_CURL
        name.contains("leg curl") || name.contains("nordic") -> ExercisePose.LEG_CURL
        name.contains("curl") -> ExercisePose.BICEP_CURL
        name.contains("leg extension") -> ExercisePose.LEG_EXTENSION
        name.contains("leg press") -> ExercisePose.LEG_PRESS
        name.contains("hip thrust") || name.contains("glute bridge") || name.contains("hip abduction") || name.contains("hip adduction") ->
            ExercisePose.HIP_THRUST
        name.contains("deadlift") || name.contains("rdl") || name.contains("good morning") || name.contains("back extension") || name.contains("swing") ->
            ExercisePose.DEADLIFT_RDL
        name.contains("lunge") || name.contains("split squat") -> ExercisePose.LUNGE
        name.contains("squat") || name.contains("clean") -> ExercisePose.SQUAT
        name.contains("calf") -> ExercisePose.CALF_RAISE
        name.contains("hanging") || name.contains("leg raise") -> ExercisePose.HANGING_LEG_RAISE
        name.contains("plank") || name.contains("crunch") || name.contains("ab wheel") || name.contains("twist") || name.contains("dead bug") || name.contains("v up") || name.contains("pallof") ->
            ExercisePose.PLANK_CORE
        name.contains("run") || name.contains("treadmill") || name.contains("stair") || name.contains("jump rope") || name.contains("burpee") || name.contains("hiit") || name.contains("battle rope") || name.contains("rowing machine") ->
            ExercisePose.CARDIO_RUN
        // Fallback by muscle group & equipment
        muscle.contains("chest") -> if (equip.contains("cable")) ExercisePose.CABLE_FLY else ExercisePose.BENCH_PRESS_FLAT
        muscle.contains("back") -> if (equip.contains("cable")) ExercisePose.LAT_PULLDOWN else ExercisePose.BENT_OVER_ROW
        muscle.contains("shoulder") -> ExercisePose.SHOULDER_PRESS
        muscle.contains("bicep") || muscle.contains("forearm") -> ExercisePose.BICEP_CURL
        muscle.contains("tricep") -> ExercisePose.TRICEPS_PUSHDOWN
        muscle.contains("quad") -> if (equip.contains("machine")) ExercisePose.LEG_EXTENSION else ExercisePose.SQUAT
        muscle.contains("hamstring") -> ExercisePose.DEADLIFT_RDL
        muscle.contains("glute") -> ExercisePose.HIP_THRUST
        muscle.contains("calf") || muscle.contains("calves") -> ExercisePose.CALF_RAISE
        muscle.contains("core") || muscle.contains("ab") -> ExercisePose.PLANK_CORE
        muscle.contains("cardio") -> ExercisePose.CARDIO_RUN
        else -> ExercisePose.WARM_UP
    }
}

@Composable
fun HevyExercisePoseCanvas(
    pose: ExercisePose,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bodyInk = if (highlighted) Color.White else Color(0xFF23262B)
    val equipInk = if (highlighted) Color.White.copy(alpha = 0.78f) else Color(0xFF4B5058)
    val plateInk = if (highlighted) Color.White else Color(0xFF15171A)
    val muscleRed = if (highlighted) Color(0xFFFFD166) else Color(0xFFE5484D)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w, h) / 100f

        fun p(x: Float, y: Float) = Offset(x * u, y * u)

        fun limb(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Color = bodyInk) {
            drawLine(
                color = color,
                start = p(x1, y1),
                end = p(x2, y2),
                strokeWidth = stroke * u,
                cap = StrokeCap.Round,
            )
        }

        fun head(cx: Float, cy: Float, r: Float = 6.2f) {
            drawCircle(color = bodyInk, radius = r * u, center = p(cx, cy))
        }

        fun barWithPlates(x1: Float, y1: Float, x2: Float, y2: Float, plateR: Float = 6.5f) {
            limb(x1, y1, x2, y2, 2.4f, equipInk)
            drawCircle(color = plateInk, radius = plateR * u, center = p(x1 + 2f, y1))
            drawCircle(color = plateInk, radius = plateR * u, center = p(x2 - 2f, y2))
        }

        when (pose) {
            ExercisePose.WARM_UP -> {
                // Dynamic warm-up athlete (arms raised wide overhead, jumping jack / mobility stance)
                head(50f, 19f, 6.8f)
                // Torso + subtle red active core/shoulders
                limb(50f, 27f, 50f, 56f, 10.5f, bodyInk)
                drawOval(
                    color = muscleRed,
                    topLeft = p(43.5f, 29f),
                    size = Size(13f * u, 16f * u),
                )
                // Raised dynamic arms
                limb(44f, 32f, 26f, 18f, 5.2f, bodyInk)
                limb(56f, 32f, 74f, 18f, 5.2f, bodyInk)
                drawCircle(color = muscleRed, radius = 3.5f * u, center = p(43f, 31f))
                drawCircle(color = muscleRed, radius = 3.5f * u, center = p(57f, 31f))
                // Wide athletic legs
                limb(46f, 55f, 33f, 84f, 6.4f, bodyInk)
                limb(54f, 55f, 67f, 84f, 6.4f, bodyInk)
                // Subtle motion arcs around hands
                drawArc(
                    color = equipInk.copy(alpha = 0.55f),
                    startAngle = 195f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = p(16f, 13f),
                    size = Size(20f * u, 20f * u),
                    style = Stroke(width = 2f * u, cap = StrokeCap.Round),
                )
                drawArc(
                    color = equipInk.copy(alpha = 0.55f),
                    startAngle = -70f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = p(64f, 13f),
                    size = Size(20f * u, 20f * u),
                    style = Stroke(width = 2f * u, cap = StrokeCap.Round),
                )
            }

            ExercisePose.BENCH_PRESS_FLAT -> {
                // Bench rack upright + flat padded bench
                limb(26f, 22f, 26f, 80f, 3.2f, equipInk)
                limb(20f, 62f, 70f, 62f, 5.5f, equipInk)
                limb(30f, 64f, 30f, 80f, 3.2f, equipInk)
                limb(64f, 64f, 64f, 80f, 3.2f, equipInk)
                // Lifter lying supine on flat bench
                head(22f, 53f, 5.8f)
                limb(28f, 55f, 58f, 55f, 8.8f, bodyInk)
                // Highlighted chest pecs
                drawOval(
                    color = muscleRed,
                    topLeft = p(33f, 48.5f),
                    size = Size(13f * u, 7.5f * u),
                )
                // Legs bent over end of bench to floor
                limb(58f, 56f, 74f, 58f, 6.2f, bodyInk)
                limb(74f, 58f, 78f, 80f, 5.4f, bodyInk)
                // Arms pressing barbell vertically
                limb(38f, 52f, 38f, 26f, 5.0f, bodyInk)
                // Barbell + loaded Olympic plate
                limb(24f, 26f, 52f, 26f, 2.6f, plateInk)
                drawCircle(color = plateInk, radius = 10.5f * u, center = p(38f, 26f))
                drawCircle(color = if (highlighted) Color(0xFF1A73E8) else Color.White, radius = 3.2f * u, center = p(38f, 26f))
            }

            ExercisePose.BENCH_PRESS_INCLINE -> {
                // 35° Incline bench frame
                limb(24f, 78f, 74f, 78f, 3.0f, equipInk)
                limb(28f, 44f, 54f, 64f, 5.5f, equipInk) // backrest
                limb(54f, 64f, 70f, 64f, 5.0f, equipInk) // seat
                limb(38f, 54f, 38f, 78f, 3.2f, equipInk)
                limb(64f, 64f, 64f, 78f, 3.2f, equipInk)
                // Reclining lifter
                head(30f, 35f, 5.6f)
                limb(35f, 42f, 55f, 58f, 8.6f, bodyInk)
                // Highlighted upper chest
                drawOval(
                    color = muscleRed,
                    topLeft = p(37f, 40f),
                    size = Size(11f * u, 8.5f * u),
                )
                // Legs planted
                limb(56f, 59f, 71f, 62f, 6.0f, bodyInk)
                limb(71f, 62f, 74f, 78f, 5.2f, bodyInk)
                // Pressing dumbbells upward
                limb(42f, 45f, 46f, 22f, 4.8f, bodyInk)
                limb(38f, 21f, 54f, 21f, 4.8f, plateInk)
                drawCircle(color = plateInk, radius = 4.5f * u, center = p(38f, 21f))
                drawCircle(color = plateInk, radius = 4.5f * u, center = p(54f, 21f))
            }

            ExercisePose.CABLE_FLY -> {
                // Left & right cable tower uprights
                limb(14f, 16f, 14f, 84f, 3.5f, equipInk)
                limb(86f, 16f, 86f, 84f, 3.5f, equipInk)
                limb(14f, 18f, 86f, 18f, 2.5f, equipInk)
                // Cables from pulleys to athlete's hands
                limb(15f, 30f, 31f, 45f, 1.8f, equipInk)
                limb(85f, 30f, 69f, 45f, 1.8f, equipInk)
                // Standing athlete sweeping arms inward
                head(50f, 26f, 5.8f)
                limb(50f, 33f, 50f, 58f, 10f, bodyInk)
                // Highlighted chest pecs
                drawOval(
                    color = muscleRed,
                    topLeft = p(43.5f, 34.5f),
                    size = Size(13f * u, 9f * u),
                )
                // Sweeping arms
                limb(43f, 37f, 31f, 45f, 4.8f, bodyInk)
                limb(57f, 37f, 69f, 45f, 4.8f, bodyInk)
                // Staggered stance legs
                limb(46f, 58f, 40f, 83f, 5.8f, bodyInk)
                limb(54f, 58f, 62f, 83f, 5.8f, bodyInk)
            }

            ExercisePose.CHEST_PRESS_MACHINE -> {
                // Machine seat + vertical weight stack
                limb(22f, 20f, 22f, 80f, 4.5f, equipInk)
                limb(34f, 36f, 34f, 64f, 5.0f, equipInk)
                limb(34f, 64f, 54f, 64f, 5.0f, equipInk)
                limb(44f, 64f, 44f, 80f, 3.4f, equipInk)
                // Seated athlete pressing forward
                head(41f, 28f, 5.8f)
                limb(41f, 35f, 43f, 58f, 9.2f, bodyInk)
                drawOval(color = muscleRed, topLeft = p(41f, 36f), size = Size(10f * u, 9f * u))
                limb(44f, 59f, 62f, 61f, 6.0f, bodyInk)
                limb(62f, 61f, 64f, 80f, 5.4f, bodyInk)
                // Press arm + machine lever
                limb(46f, 40f, 72f, 40f, 5.0f, bodyInk)
                limb(72f, 28f, 72f, 48f, 3.6f, plateInk)
            }

            ExercisePose.PUSH_UP -> {
                // Floor line
                limb(12f, 76f, 88f, 76f, 2.4f, equipInk)
                // Rigid diagonal plank body
                head(22f, 42f, 5.8f)
                limb(28f, 48f, 60f, 60f, 9.2f, bodyInk)
                limb(60f, 60f, 82f, 73f, 5.8f, bodyInk)
                // Active chest & triceps
                drawOval(color = muscleRed, topLeft = p(31f, 49f), size = Size(12f * u, 7f * u))
                // Pressing arms to floor
                limb(33f, 52f, 30f, 74f, 5.0f, bodyInk)
            }

            ExercisePose.DIP -> {
                // Parallel dip bars
                limb(26f, 44f, 74f, 44f, 3.6f, equipInk)
                limb(28f, 44f, 28f, 84f, 3.4f, equipInk)
                limb(72f, 44f, 72f, 84f, 3.4f, equipInk)
                // Athlete suspended on bars
                head(50f, 22f, 5.8f)
                limb(50f, 29f, 50f, 56f, 9.8f, bodyInk)
                drawOval(color = muscleRed, topLeft = p(44f, 30f), size = Size(12f * u, 9f * u))
                // Elbows bent on parallel bars
                limb(43f, 33f, 34f, 44f, 4.8f, bodyInk)
                limb(57f, 33f, 66f, 44f, 4.8f, bodyInk)
                // Bent knees hanging below
                limb(47f, 56f, 45f, 73f, 5.6f, bodyInk)
                limb(53f, 56f, 55f, 73f, 5.6f, bodyInk)
            }

            ExercisePose.SHOULDER_PRESS -> {
                // Upright seated bench
                limb(40f, 44f, 60f, 44f, 4.5f, equipInk)
                limb(50f, 66f, 50f, 84f, 3.6f, equipInk)
                // Seated athlete pressing overhead
                head(50f, 34f, 6.0f)
                limb(50f, 41f, 50f, 65f, 10.5f, bodyInk)
                // Highlighted deltoids
                drawCircle(color = muscleRed, radius = 4.8f * u, center = p(42f, 43f))
                drawCircle(color = muscleRed, radius = 4.8f * u, center = p(58f, 43f))
                // Arms pressing upward
                limb(42f, 43f, 32f, 20f, 5.0f, bodyInk)
                limb(58f, 43f, 68f, 20f, 5.0f, bodyInk)
                // Dumbbells overhead
                limb(25f, 18f, 38f, 18f, 5.2f, plateInk)
                limb(62f, 18f, 75f, 18f, 5.2f, plateInk)
                // Seated legs
                limb(46f, 65f, 38f, 83f, 5.8f, bodyInk)
                limb(54f, 65f, 62f, 83f, 5.8f, bodyInk)
            }

            ExercisePose.LATERAL_RAISE -> {
                // Standing athlete in wide T-pose raising dumbbells
                head(50f, 22f, 6.2f)
                limb(50f, 29f, 50f, 58f, 10.5f, bodyInk)
                // Highlighted side delts
                drawCircle(color = muscleRed, radius = 4.8f * u, center = p(42f, 33f))
                drawCircle(color = muscleRed, radius = 4.8f * u, center = p(58f, 33f))
                // Outstretched lateral arms
                limb(42f, 34f, 18f, 36f, 4.8f, bodyInk)
                limb(58f, 34f, 82f, 36f, 4.8f, bodyInk)
                // Dumbbells in hands
                limb(15f, 31f, 15f, 41f, 5.0f, plateInk)
                limb(85f, 31f, 85f, 41f, 5.0f, plateInk)
                // Standing legs
                limb(46f, 58f, 42f, 84f, 6.0f, bodyInk)
                limb(54f, 58f, 58f, 84f, 6.0f, bodyInk)
            }

            ExercisePose.FACE_PULL_REAR_DELT -> {
                // High cable tower on left
                limb(18f, 16f, 18f, 84f, 4.0f, equipInk)
                // Cable line to hands near face
                limb(20f, 34f, 46f, 32f, 2.0f, equipInk)
                // Standing athlete leaning back slightly pulling rope to face
                head(62f, 26f, 5.8f)
                limb(61f, 33f, 64f, 58f, 9.6f, bodyInk)
                // Highlighted rear delt / upper back
                drawCircle(color = muscleRed, radius = 5.0f * u, center = p(63f, 36f))
                // Elbows high pulling rope
                limb(60f, 36f, 46f, 32f, 4.8f, bodyInk)
                limb(64f, 58f, 54f, 83f, 5.8f, bodyInk)
                limb(64f, 58f, 74f, 83f, 5.8f, bodyInk)
            }

            ExercisePose.TRICEPS_PUSHDOWN -> {
                // Cable column on left + high pulley bar
                limb(22f, 16f, 22f, 84f, 4.2f, equipInk)
                limb(22f, 18f, 40f, 18f, 3.0f, equipInk)
                // Cable + rope down to hands
                limb(38f, 18f, 38f, 55f, 2.0f, equipInk)
                limb(34f, 55f, 42f, 55f, 3.8f, plateInk)
                // Standing athlete facing tower
                head(60f, 24f, 5.8f)
                limb(60f, 31f, 60f, 58f, 9.5f, bodyInk)
                // Upper arm pinned + highlighted triceps
                limb(56f, 35f, 54f, 50f, 5.4f, muscleRed)
                // Forearm pushing rope down
                limb(54f, 50f, 39f, 55f, 4.6f, bodyInk)
                // Legs
                limb(58f, 58f, 54f, 83f, 5.8f, bodyInk)
                limb(62f, 58f, 68f, 83f, 5.8f, bodyInk)
            }

            ExercisePose.OVERHEAD_TRICEPS -> {
                // Cable column behind athlete on left
                limb(18f, 16f, 18f, 84f, 4.0f, equipInk)
                limb(20f, 44f, 48f, 24f, 2.0f, equipInk)
                // Athlete leaning forward extending arms overhead
                head(58f, 32f, 5.8f)
                limb(56f, 39f, 48f, 60f, 9.5f, bodyInk)
                // Highlighted triceps behind head extending forward
                limb(55f, 38f, 49f, 24f, 5.2f, muscleRed)
                limb(49f, 24f, 70f, 18f, 4.6f, bodyInk)
                // Staggered legs
                limb(48f, 60f, 38f, 83f, 5.8f, bodyInk)
                limb(48f, 60f, 62f, 83f, 5.8f, bodyInk)
            }

            ExercisePose.SKULLCRUSHER -> {
                // Flat bench
                limb(20f, 62f, 72f, 62f, 5.4f, equipInk)
                limb(28f, 64f, 28f, 80f, 3.2f, equipInk)
                limb(64f, 64f, 64f, 80f, 3.2f, equipInk)
                // Athlete lying flat
                head(24f, 53f, 5.6f)
                limb(30f, 55f, 58f, 55f, 8.8f, bodyInk)
                limb(58f, 56f, 73f, 58f, 5.8f, bodyInk)
                limb(73f, 58f, 76f, 80f, 5.2f, bodyInk)
                // Upper arm vertical + forearm hinged over forehead
                limb(38f, 53f, 34f, 34f, 5.2f, muscleRed)
                limb(34f, 34f, 21f, 38f, 4.4f, bodyInk)
                drawCircle(color = plateInk, radius = 6.5f * u, center = p(20f, 38f))
            }

            ExercisePose.BENT_OVER_ROW -> {
                // Hinged-over lifter rowing barbell
                head(24f, 36f, 5.8f)
                limb(30f, 42f, 60f, 50f, 9.8f, bodyInk)
                // Highlighted upper back / lats
                drawOval(color = muscleRed, topLeft = p(33f, 36f), size = Size(16f * u, 9f * u))
                // Slightly bent knees
                limb(60f, 50f, 54f, 67f, 6.2f, bodyInk)
                limb(54f, 67f, 60f, 83f, 5.4f, bodyInk)
                // Arms pulling barbell toward waist
                limb(38f, 45f, 38f, 68f, 4.8f, bodyInk)
                drawCircle(color = plateInk, radius = 9.5f * u, center = p(38f, 70f))
                drawCircle(color = if (highlighted) Color(0xFF1A73E8) else Color.White, radius = 3.0f * u, center = p(38f, 70f))
            }

            ExercisePose.PULL_UP -> {
                // Overhead pull-up bar
                limb(16f, 18f, 84f, 18f, 3.8f, equipInk)
                // Hanging/pulling athlete
                head(50f, 29f, 5.8f)
                limb(50f, 36f, 50f, 62f, 10.2f, bodyInk)
                // Highlighted V-taper lats
                val lats = Path().apply {
                    moveTo(41f * u, 37f * u)
                    lineTo(59f * u, 37f * u)
                    lineTo(55f * u, 52f * u)
                    lineTo(45f * u, 52f * u)
                    close()
                }
                drawPath(lats, color = muscleRed)
                // Arms gripping wide bar
                limb(42f, 38f, 30f, 19f, 4.8f, bodyInk)
                limb(58f, 38f, 70f, 19f, 4.8f, bodyInk)
                // Legs crossed slightly
                limb(47f, 62f, 45f, 83f, 5.6f, bodyInk)
                limb(53f, 62f, 55f, 83f, 5.6f, bodyInk)
            }

            ExercisePose.LAT_PULLDOWN -> {
                // Pulldown tower + lat bar
                limb(50f, 14f, 50f, 24f, 2.2f, equipInk)
                limb(22f, 24f, 78f, 24f, 3.4f, plateInk)
                // Seat pad
                limb(38f, 68f, 62f, 68f, 4.8f, equipInk)
                // Athlete seated pulling bar to upper chest
                head(50f, 36f, 5.8f)
                limb(50f, 43f, 50f, 66f, 10.2f, bodyInk)
                drawOval(color = muscleRed, topLeft = p(43f, 43f), size = Size(14f * u, 13f * u))
                limb(42f, 44f, 26f, 25f, 4.8f, bodyInk)
                limb(58f, 44f, 74f, 25f, 4.8f, bodyInk)
                limb(45f, 68f, 42f, 84f, 5.6f, bodyInk)
                limb(55f, 68f, 58f, 84f, 5.6f, bodyInk)
            }

            ExercisePose.SEATED_ROW -> {
                // Cable pulley on left + seated bench
                limb(18f, 20f, 18f, 80f, 4.0f, equipInk)
                limb(20f, 52f, 46f, 52f, 2.2f, equipInk)
                limb(48f, 68f, 76f, 68f, 5.0f, equipInk)
                // Seated athlete pulling handle to lower ribs
                head(62f, 29f, 5.8f)
                limb(62f, 36f, 62f, 62f, 9.8f, bodyInk)
                drawOval(color = muscleRed, topLeft = p(59f, 38f), size = Size(9f * u, 14f * u))
                // Rowing arm
                limb(59f, 42f, 45f, 52f, 4.8f, bodyInk)
                // Legs braced toward footplate
                limb(60f, 64f, 24f, 66f, 6.2f, bodyInk)
            }

            ExercisePose.SHRUG -> {
                head(50f, 21f, 6.2f)
                // Elevated traps highlight
                val traps = Path().apply {
                    moveTo(40f * u, 33f * u)
                    lineTo(50f * u, 25f * u)
                    lineTo(60f * u, 33f * u)
                    close()
                }
                drawPath(traps, color = muscleRed)
                limb(50f, 30f, 50f, 58f, 10.6f, bodyInk)
                // Arms straight holding heavy dumbbells at sides
                limb(41f, 33f, 35f, 58f, 4.8f, bodyInk)
                limb(59f, 33f, 65f, 58f, 4.8f, bodyInk)
                limb(29f, 60f, 41f, 60f, 5.2f, plateInk)
                limb(59f, 60f, 71f, 60f, 5.2f, plateInk)
                limb(46f, 58f, 44f, 84f, 6.0f, bodyInk)
                limb(54f, 58f, 56f, 84f, 6.0f, bodyInk)
            }

            ExercisePose.BICEP_CURL -> {
                // Standing profile athlete curling barbell/dumbbell
                head(48f, 21f, 6.0f)
                limb(48f, 28f, 48f, 58f, 10f, bodyInk)
                // Upper arm + highlighted bicep peak
                limb(49f, 33f, 49f, 49f, 5.4f, muscleRed)
                // Forearm curled upward with weight
                limb(49f, 49f, 66f, 38f, 4.6f, bodyInk)
                drawCircle(color = plateInk, radius = 6.2f * u, center = p(69f, 36f))
                // Standing legs
                limb(47f, 58f, 44f, 84f, 6.0f, bodyInk)
                limb(50f, 58f, 56f, 84f, 6.0f, bodyInk)
            }

            ExercisePose.PREACHER_CURL -> {
                // Preacher pad angled bench
                limb(42f, 40f, 58f, 60f, 5.5f, equipInk)
                limb(48f, 52f, 48f, 80f, 3.4f, equipInk)
                limb(24f, 64f, 46f, 64f, 5.0f, equipInk)
                // Seated athlete resting arm over preacher pad
                head(34f, 28f, 5.6f)
                limb(34f, 35f, 34f, 60f, 9.0f, bodyInk)
                limb(36f, 38f, 54f, 52f, 5.4f, muscleRed)
                limb(54f, 52f, 68f, 38f, 4.6f, bodyInk)
                drawCircle(color = plateInk, radius = 6.0f * u, center = p(70f, 36f))
                limb(34f, 62f, 28f, 80f, 5.6f, bodyInk)
            }

            ExercisePose.SQUAT -> {
                // Deep barbell squat profile
                head(42f, 26f, 5.8f)
                // Loaded barbell across upper back
                drawCircle(color = plateInk, radius = 9.5f * u, center = p(48f, 35f))
                drawCircle(color = if (highlighted) Color(0xFF1A73E8) else Color.White, radius = 3.0f * u, center = p(48f, 35f))
                // Forward-angled torso
                limb(45f, 34f, 60f, 56f, 9.8f, bodyInk)
                // Thigh parallel (highlighted quads!)
                limb(60f, 56f, 34f, 58f, 7.6f, muscleRed)
                // Shin planted
                limb(34f, 58f, 42f, 83f, 5.6f, bodyInk)
                limb(42f, 83f, 32f, 83f, 4.0f, bodyInk)
            }

            ExercisePose.LEG_PRESS -> {
                // 45° angled leg press rail & sled
                limb(26f, 74f, 76f, 24f, 3.6f, equipInk)
                limb(68f, 18f, 82f, 32f, 6.0f, plateInk) // footplate
                limb(22f, 58f, 42f, 74f, 5.2f, equipInk) // backrest
                // Seated athlete pressing sled
                head(26f, 49f, 5.6f)
                limb(31f, 55f, 46f, 68f, 9.0f, bodyInk)
                // Legs pressing footplate (highlighted quads!)
                limb(46f, 68f, 57f, 49f, 7.2f, muscleRed)
                limb(57f, 49f, 72f, 29f, 5.6f, bodyInk)
            }

            ExercisePose.LEG_EXTENSION -> {
                // Leg extension machine frame & seat
                limb(28f, 36f, 28f, 62f, 5.0f, equipInk)
                limb(28f, 62f, 54f, 62f, 5.0f, equipInk)
                limb(40f, 62f, 40f, 82f, 3.6f, equipInk)
                // Seated athlete extending lower leg forward
                head(36f, 27f, 5.8f)
                limb(36f, 34f, 38f, 58f, 9.2f, bodyInk)
                // Highlighted quads on seat
                limb(38f, 58f, 58f, 58f, 7.2f, muscleRed)
                // Extended shin + padded ankle roller
                limb(58f, 58f, 78f, 52f, 5.6f, bodyInk)
                drawCircle(color = plateInk, radius = 5.0f * u, center = p(76f, 57f))
            }

            ExercisePose.LEG_CURL -> {
                // Lying leg curl bench
                limb(18f, 62f, 76f, 62f, 5.4f, equipInk)
                limb(26f, 64f, 26f, 82f, 3.4f, equipInk)
                limb(68f, 64f, 68f, 82f, 3.4f, equipInk)
                // Prone athlete curling heels toward glutes
                head(22f, 52f, 5.6f)
                limb(28f, 55f, 54f, 56f, 8.8f, bodyInk)
                // Highlighted hamstrings
                limb(54f, 56f, 74f, 56f, 7.0f, muscleRed)
                // Curled shin + roller pad
                limb(74f, 56f, 64f, 36f, 5.4f, bodyInk)
                drawCircle(color = plateInk, radius = 5.0f * u, center = p(60f, 36f))
            }

            ExercisePose.DEADLIFT_RDL -> {
                // Hinged athlete gripping floor barbell
                head(28f, 32f, 5.8f)
                limb(34f, 38f, 60f, 48f, 9.8f, bodyInk)
                // Highlighted hamstrings & glutes
                limb(60f, 48f, 52f, 70f, 7.2f, muscleRed)
                limb(52f, 70f, 56f, 84f, 5.4f, bodyInk)
                // Straight arms gripping barbell with big 20kg plate
                limb(38f, 41f, 36f, 70f, 4.8f, bodyInk)
                drawCircle(color = plateInk, radius = 12.5f * u, center = p(36f, 71f))
                drawCircle(color = if (highlighted) Color(0xFF1A73E8) else Color.White, radius = 3.5f * u, center = p(36f, 71f))
            }

            ExercisePose.HIP_THRUST -> {
                // Bench behind upper back
                limb(14f, 52f, 34f, 52f, 5.5f, equipInk)
                limb(18f, 54f, 18f, 80f, 3.4f, equipInk)
                limb(30f, 54f, 30f, 80f, 3.4f, equipInk)
                // Athlete bridged horizontally with barbell on hips
                head(22f, 41f, 5.6f)
                limb(28f, 47f, 56f, 48f, 9.0f, bodyInk)
                // Highlighted glutes + barbell across hips
                drawCircle(color = muscleRed, radius = 6.5f * u, center = p(53f, 51f))
                drawCircle(color = plateInk, radius = 9.5f * u, center = p(54f, 45f))
                drawCircle(color = if (highlighted) Color(0xFF1A73E8) else Color.White, radius = 2.8f * u, center = p(54f, 45f))
                // Vertical shins
                limb(56f, 49f, 74f, 51f, 6.2f, bodyInk)
                limb(74f, 51f, 74f, 80f, 5.4f, bodyInk)
            }

            ExercisePose.LUNGE -> {
                // Split-stance lunge athlete
                head(48f, 20f, 5.8f)
                limb(48f, 27f, 48f, 54f, 9.6f, bodyInk)
                // Arms holding dumbbells at sides
                limb(46f, 34f, 44f, 56f, 4.4f, bodyInk)
                drawCircle(color = plateInk, radius = 4.2f * u, center = p(44f, 59f))
                // Front leg 90/90 (highlighted quad & glute)
                limb(48f, 54f, 68f, 58f, 6.8f, muscleRed)
                limb(68f, 58f, 68f, 83f, 5.4f, bodyInk)
                // Back knee dropped
                limb(48f, 54f, 34f, 74f, 6.2f, bodyInk)
                limb(34f, 74f, 22f, 81f, 5.2f, bodyInk)
            }

            ExercisePose.CALF_RAISE -> {
                // Raised calf block on floor
                drawRoundRect(
                    color = equipInk,
                    topLeft = p(36f, 77f),
                    size = Size(28f * u, 8f * u),
                    cornerRadius = CornerRadius(2f * u, 2f * u),
                )
                // Standing tall on toes
                head(50f, 18f, 6.0f)
                limb(50f, 25f, 50f, 52f, 10f, bodyInk)
                limb(46f, 52f, 45f, 65f, 6.4f, bodyInk)
                limb(54f, 52f, 55f, 65f, 6.4f, bodyInk)
                // Highlighted calves!
                limb(45f, 65f, 45f, 77f, 6.0f, muscleRed)
                limb(55f, 65f, 55f, 77f, 6.0f, muscleRed)
            }

            ExercisePose.HANGING_LEG_RAISE -> {
                // High bar
                limb(22f, 16f, 78f, 16f, 3.6f, equipInk)
                // Arms hanging
                limb(44f, 17f, 42f, 34f, 4.6f, bodyInk)
                limb(56f, 17f, 50f, 34f, 4.6f, bodyInk)
                head(46f, 27f, 5.4f)
                // Torso + highlighted abs
                limb(46f, 34f, 44f, 58f, 9.2f, bodyInk)
                drawOval(color = muscleRed, topLeft = p(41f, 42f), size = Size(9f * u, 13f * u))
                // Legs raised to L-sit
                limb(44f, 58f, 76f, 56f, 6.0f, bodyInk)
            }

            ExercisePose.PLANK_CORE -> {
                // Floor line
                limb(12f, 74f, 88f, 74f, 2.4f, equipInk)
                // Forearm plank body
                head(22f, 52f, 5.6f)
                limb(28f, 56f, 62f, 58f, 9.0f, bodyInk)
                // Highlighted core/abs
                drawOval(color = muscleRed, topLeft = p(38f, 54f), size = Size(16f * u, 7.5f * u))
                // Forearm support + straight legs
                limb(30f, 58f, 28f, 71f, 4.8f, bodyInk)
                limb(28f, 71f, 18f, 71f, 4.4f, bodyInk)
                limb(62f, 58f, 82f, 72f, 5.8f, bodyInk)
            }

            ExercisePose.CARDIO_RUN -> {
                // Dynamic running stride
                head(54f, 20f, 5.8f)
                limb(52f, 27f, 44f, 54f, 9.2f, bodyInk)
                // Pumping arms
                limb(49f, 33f, 68f, 38f, 4.6f, bodyInk)
                limb(49f, 33f, 30f, 42f, 4.6f, bodyInk)
                // Driving legs (highlighted quads/calves)
                limb(44f, 54f, 66f, 64f, 6.4f, muscleRed)
                limb(66f, 64f, 60f, 83f, 5.2f, bodyInk)
                limb(44f, 54f, 28f, 68f, 6.2f, bodyInk)
                limb(28f, 68f, 18f, 60f, 5.0f, muscleRed)
            }
        }
    }
}
