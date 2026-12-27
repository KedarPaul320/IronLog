package com.example.ui.components

import android.graphics.drawable.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.request.repeatCount
import com.example.data.catalog.ExerciseArtRegistry
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class MotionTemplate {
    WARM_UP_ARMS,
    BENCH_PRESS,
    INCLINE_PRESS,
    SHOULDER_PRESS,
    CABLE_FLY,
    LATERAL_RAISE,
    SQUAT,
    DEADLIFT,
    LAT_PULLDOWN,
    ROW,
    BICEP_CURL,
    TRICEP_PUSHDOWN,
    LEG_EXTENSION,
    LEG_CURL,
    CALF_RAISE,
    CORE_CRUNCH,
}

private fun resolveMotionTemplate(
    exerciseName: String,
    muscleGroup: String,
    equipment: String,
): MotionTemplate {
    val n = exerciseName.lowercase()
    val m = muscleGroup.lowercase()
    val eq = equipment.lowercase()
    return when {
        n.contains("warm up") || n.contains("warmup") || n.contains("arm circle") || n.contains("stretch") ->
            MotionTemplate.WARM_UP_ARMS
        n.contains("incline") && (n.contains("press") || n.contains("bench")) ->
            MotionTemplate.INCLINE_PRESS
        n.contains("bench") || (n.contains("chest press") && !n.contains("incline")) || n.contains("push up") || n.contains("push-up") ->
            MotionTemplate.BENCH_PRESS
        n.contains("fly") || n.contains("crossover") || n.contains("pec deck") ->
            MotionTemplate.CABLE_FLY
        n.contains("lateral raise") || n.contains("front raise") || n.contains("rear delt") || n.contains("face pull") ->
            MotionTemplate.LATERAL_RAISE
        n.contains("shoulder press") || n.contains("overhead press") || n.contains("arnold") || n.contains("military press") ->
            MotionTemplate.SHOULDER_PRESS
        n.contains("pulldown") || n.contains("pull up") || n.contains("pull-up") || n.contains("chin up") || n.contains("chin-up") ->
            MotionTemplate.LAT_PULLDOWN
        n.contains("row") || n.contains("shrug") ->
            MotionTemplate.ROW
        n.contains("deadlift") || n.contains("rdl") || n.contains("good morning") || n.contains("hip thrust") ->
            MotionTemplate.DEADLIFT
        n.contains("leg extension") ->
            MotionTemplate.LEG_EXTENSION
        n.contains("leg curl") || n.contains("ham raise") || n.contains("glute ham") ->
            MotionTemplate.LEG_CURL
        n.contains("calf") ->
            MotionTemplate.CALF_RAISE
        n.contains("squat") || n.contains("leg press") || n.contains("lunge") || n.contains("split squat") ->
            MotionTemplate.SQUAT
        n.contains("pushdown") || n.contains("tricep") || n.contains("skullcrusher") || n.contains("dip") ->
            MotionTemplate.TRICEP_PUSHDOWN
        n.contains("curl") || n.contains("bicep") ->
            MotionTemplate.BICEP_CURL
        n.contains("crunch") || n.contains("plank") || n.contains("sit up") || n.contains("leg raise") || m.contains("core") || m.contains("abs") ->
            MotionTemplate.CORE_CRUNCH
        m.contains("chest") -> MotionTemplate.BENCH_PRESS
        m.contains("shoulder") -> MotionTemplate.SHOULDER_PRESS
        m.contains("back") || m.contains("lat") -> if (eq.contains("cable")) MotionTemplate.LAT_PULLDOWN else MotionTemplate.ROW
        m.contains("bicep") -> MotionTemplate.BICEP_CURL
        m.contains("tricep") -> MotionTemplate.TRICEP_PUSHDOWN
        m.contains("quad") || m.contains("leg") -> MotionTemplate.SQUAT
        m.contains("hamstring") || m.contains("glute") -> MotionTemplate.DEADLIFT
        m.contains("calf") -> MotionTemplate.CALF_RAISE
        else -> MotionTemplate.WARM_UP_ARMS
    }
}

private val StageBg = Color.White
private val BodyFill = Color(0xFFD5D9E0)
private val BodyOutline = Color(0xFF2B2F36)
private val ShortsFill = Color(0xFF23262B)
private val MuscleCoral = Color(0xFFE5484D)
private val MuscleCoralDeep = Color(0xFFC93238)
private val GearDark = Color(0xFF2A2D33)
private val GearMid = Color(0xFF555B66)
private val GearLight = Color(0xFFA2A8B4)

/**
 * Full-width animated Hevy-style exercise demonstration stage:
 * - Plays looping animated GIF demonstrations from `hasaneyldrm/exercises-dataset`
 *   with instant Pause/Play control (`Animatable` stop/start or static thumbnail fallback).
 * - Seamlessly falls back to the built-in anatomical Canvas rep animation while loading,
 *   offline, or for custom exercises without a matching remote asset.
 */
@Composable
fun HevyExerciseMotionPlayer(
    exerciseName: String,
    muscleGroup: String,
    equipment: String,
    height: Dp = 232.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(context) {
        ExerciseArtRegistry.ensureLoaded(context)
    }
    val mediaIndex by ExerciseArtRegistry.mediaIndex.collectAsStateWithLifecycle()
    val mediaEntry = remember(exerciseName, mediaIndex) {
        ExerciseArtRegistry.resolveEntry(exerciseName, mediaIndex)
    }

    var isPlaying by remember { mutableStateOf(true) }
    var gifAnimatable by remember(mediaEntry?.gifUrl) { mutableStateOf<Animatable?>(null) }
    var gifFailed by remember(mediaEntry?.gifUrl) { mutableStateOf(false) }

    LaunchedEffect(isPlaying, gifAnimatable) {
        val anim = gifAnimatable ?: return@LaunchedEffect
        if (isPlaying) anim.start() else anim.stop()
    }

    val template = remember(exerciseName, muscleGroup, equipment) {
        resolveMotionTemplate(exerciseName, muscleGroup, equipment)
    }

    val imageLoader = remember(context) { IronLogImageLoader.get(context) }
    val activeMediaUrl = remember(mediaEntry, gifFailed) {
        when {
            mediaEntry == null -> null
            !gifFailed && mediaEntry.gifUrl.isNotBlank() -> mediaEntry.gifUrl
            mediaEntry.imageUrl.isNotBlank() -> mediaEntry.imageUrl
            else -> null
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(StageBg),
    ) {
        if (activeMediaUrl != null) {
            androidx.compose.runtime.key(activeMediaUrl) {
                val request = remember(activeMediaUrl, context) {
                    ImageRequest.Builder(context)
                        .data(activeMediaUrl)
                        .repeatCount(-1)
                        .crossfade(false)
                        .build()
                }
                SubcomposeAsyncImage(
                    model = request,
                    imageLoader = imageLoader,
                    contentDescription = "$exerciseName demonstration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    onSuccess = { state ->
                        val anim = state.result.drawable as? Animatable
                        if (activeMediaUrl == mediaEntry?.gifUrl && anim != null) {
                            gifAnimatable = anim
                            if (isPlaying) anim.start() else anim.stop()
                        }
                    },
                    onError = {
                        if (activeMediaUrl == mediaEntry?.gifUrl && !gifFailed) {
                            gifFailed = true
                        }
                    },
                    loading = {
                        LocalExerciseCanvasDemo(
                            template = template,
                            equipment = equipment,
                            isPlaying = isPlaying,
                        )
                    },
                    error = {
                        LocalExerciseCanvasDemo(
                            template = template,
                            equipment = equipment,
                            isPlaying = isPlaying,
                        )
                    },
                )
            }
        } else {
            LocalExerciseCanvasDemo(
                template = template,
                equipment = equipment,
                isPlaying = isPlaying,
            )
        }

        // Top-right translucent circular Pause / Play button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 6.dp, end = 6.dp)
                .minimumInteractiveComponentSize()
                .clickable { isPlaying = !isPlaying }
                .testTag("exercise_demo_play_pause"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = Color(0xFFE0E3E8).copy(alpha = 0.88f),
                shape = CircleShape,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause demonstration" else "Play demonstration",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

/**
 * Isolated built-in biomechanical Canvas animation so its 60fps ticker NEVER triggers
 * recompositions while a remote GitHub GIF demonstration is playing.
 */
@Composable
private fun LocalExerciseCanvasDemo(
    template: MotionTemplate,
    equipment: String,
    isPlaying: Boolean,
) {
    var frozenPhase by remember { mutableFloatStateOf(0.35f) }
    val transition = rememberInfiniteTransition(label = "exercise_motion")
    val animatedPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "rep_phase",
    )
    val phase = if (isPlaying) {
        frozenPhase = animatedPhase
        animatedPhase
    } else {
        frozenPhase
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        when (template) {
            MotionTemplate.WARM_UP_ARMS -> drawWarmUpMotion(phase)
            MotionTemplate.BENCH_PRESS -> drawBenchPressMotion(phase, incline = false, dumbbell = equipment.equals("Dumbbell", true))
            MotionTemplate.INCLINE_PRESS -> drawBenchPressMotion(phase, incline = true, dumbbell = equipment.equals("Dumbbell", true))
            MotionTemplate.SHOULDER_PRESS -> drawShoulderPressMotion(phase)
            MotionTemplate.CABLE_FLY -> drawCableFlyMotion(phase)
            MotionTemplate.LATERAL_RAISE -> drawLateralRaiseMotion(phase)
            MotionTemplate.SQUAT -> drawSquatMotion(phase)
            MotionTemplate.DEADLIFT -> drawDeadliftMotion(phase)
            MotionTemplate.LAT_PULLDOWN -> drawLatPulldownMotion(phase)
            MotionTemplate.ROW -> drawRowMotion(phase)
            MotionTemplate.BICEP_CURL -> drawBicepCurlMotion(phase)
            MotionTemplate.TRICEP_PUSHDOWN -> drawTricepPushdownMotion(phase)
            MotionTemplate.LEG_EXTENSION -> drawLegMachineMotion(phase, isCurl = false)
            MotionTemplate.LEG_CURL -> drawLegMachineMotion(phase, isCurl = true)
            MotionTemplate.CALF_RAISE -> drawCalfRaiseMotion(phase)
            MotionTemplate.CORE_CRUNCH -> drawCoreCrunchMotion(phase)
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun DrawScope.drawLimb(
    start: Offset,
    end: Offset,
    width: Float,
    fill: Color = BodyFill,
    outline: Color = BodyOutline,
) {
    drawLine(outline, start, end, strokeWidth = width + 3.2f, cap = StrokeCap.Round)
    drawLine(fill, start, end, strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawHead(center: Offset, radius: Float) {
    drawCircle(BodyFill, radius = radius, center = center)
    drawCircle(BodyOutline, radius = radius, center = center, style = Stroke(width = 2.4f))
}

private fun DrawScope.drawMusclePatch(center: Offset, rx: Float, ry: Float, phase: Float) {
    val activeColor = Color(
        red = lerp(MuscleCoral.red, MuscleCoralDeep.red, phase * 0.45f),
        green = lerp(MuscleCoral.green, MuscleCoralDeep.green, phase * 0.45f),
        blue = lerp(MuscleCoral.blue, MuscleCoralDeep.blue, phase * 0.45f),
        alpha = lerp(0.86f, 1.0f, phase),
    )
    drawOval(
        color = activeColor,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
    )
}

/** 00:39–00:44 Warm Up dynamic arm circles & overhead reach */
private fun DrawScope.drawWarmUpMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val headY = h * 0.19f
    val shoulderY = h * 0.30f
    val hipY = h * 0.56f
    val kneeY = h * 0.76f
    val footY = h * 0.94f

    // Legs
    drawLimb(Offset(cx - 10f, hipY), Offset(cx - 15f, kneeY), 12f)
    drawLimb(Offset(cx - 15f, kneeY), Offset(cx - 13f, footY), 9.5f)
    drawLimb(Offset(cx + 10f, hipY), Offset(cx + 15f, kneeY), 12f)
    drawLimb(Offset(cx + 15f, kneeY), Offset(cx + 13f, footY), 9.5f)

    // Torso
    val torsoPath = Path().apply {
        moveTo(cx - 22f, shoulderY)
        lineTo(cx + 22f, shoulderY)
        lineTo(cx + 16f, hipY)
        lineTo(cx - 16f, hipY)
        close()
    }
    drawPath(torsoPath, BodyFill)
    drawPath(torsoPath, BodyOutline, style = Stroke(2.4f, join = StrokeJoin.Round))

    // Shorts
    drawRoundRect(
        color = ShortsFill,
        topLeft = Offset(cx - 17f, hipY - 4f),
        size = Size(34f, 22f),
        cornerRadius = CornerRadius(4f, 4f),
    )

    // Glowing Chest + Front Delts
    drawMusclePatch(Offset(cx - 9f, shoulderY + 12f), 10f, 8f, phase)
    drawMusclePatch(Offset(cx + 9f, shoulderY + 12f), 10f, 8f, phase)
    drawMusclePatch(Offset(cx - 21f, shoulderY + 4f), 7f, 6.5f, phase)
    drawMusclePatch(Offset(cx + 21f, shoulderY + 4f), 7f, 6.5f, phase)

    // Animated arms swinging from forward reach (00:41) to overhead stretch (00:40/00:42)
    val leftAngle = lerp(-0.15f, -1.42f, phase) * PI.toFloat() / 2f
    val rightAngle = lerp(-0.08f, -1.52f, 1f - phase * 0.15f) * PI.toFloat() / 2f
    val armLen = h * 0.28f

    val lShoulder = Offset(cx - 20f, shoulderY + 3f)
    val lHand = Offset(
        lShoulder.x - cos(leftAngle) * armLen,
        lShoulder.y + sin(leftAngle) * armLen,
    )
    drawLimb(lShoulder, lHand, 9f)

    val rShoulder = Offset(cx + 20f, shoulderY + 3f)
    val rHand = Offset(
        rShoulder.x + cos(rightAngle) * armLen,
        rShoulder.y + sin(rightAngle) * armLen,
    )
    drawLimb(rShoulder, rHand, 9f)

    drawHead(Offset(cx, headY), h * 0.068f)
}

/** 00:54–01:06 Flat / Incline Bench Press with rack, bench, barbell plates, and glowing pecs */
private fun DrawScope.drawBenchPressMotion(phase: Float, incline: Boolean, dumbbell: Boolean) {
    val cx = size.width * 0.50f
    val h = size.height
    val w = size.width
    val floorY = h * 0.88f
    val benchY = h * 0.62f

    // Bench & Upright Rack
    if (!dumbbell) {
        // Rear rack uprights
        drawLine(GearMid, Offset(cx - 56f, floorY), Offset(cx - 56f, h * 0.16f), 6f, StrokeCap.Round)
        drawLine(GearMid, Offset(cx + 56f, floorY), Offset(cx + 56f, h * 0.16f), 6f, StrokeCap.Round)
        drawLine(GearLight, Offset(cx - 56f, h * 0.34f), Offset(cx + 56f, h * 0.34f), 3f)
    }

    // Bench legs + pad
    drawLine(GearDark, Offset(cx - 48f, benchY + 10f), Offset(cx - 54f, floorY), 6f, StrokeCap.Round)
    drawLine(GearDark, Offset(cx + 54f, benchY + 10f), Offset(cx + 58f, floorY), 6f, StrokeCap.Round)
    if (incline) {
        drawLine(GearDark, Offset(cx - 48f, benchY - 30f), Offset(cx + 12f, benchY + 8f), 14f, StrokeCap.Round)
        drawLine(GearDark, Offset(cx + 12f, benchY + 8f), Offset(cx + 58f, benchY + 8f), 14f, StrokeCap.Round)
    } else {
        drawRoundRect(
            color = GearDark,
            topLeft = Offset(cx - 60f, benchY),
            size = Size(124f, 14f),
            cornerRadius = CornerRadius(6f, 6f),
        )
    }

    // Athlete lying on bench (head left, feet planted right)
    val shoulderPt = if (incline) Offset(cx - 26f, benchY - 22f) else Offset(cx - 28f, benchY - 10f)
    val hipPt = Offset(cx + 22f, benchY - 6f)
    val kneePt = Offset(cx + 58f, benchY + 4f)
    val footPt = Offset(cx + 66f, floorY)

    // Legs planted
    drawLimb(hipPt, kneePt, 12f)
    drawLimb(kneePt, footPt, 10f)
    // Torso
    drawLimb(shoulderPt, hipPt, 20f)
    drawRoundRect(
        color = ShortsFill,
        topLeft = Offset(hipPt.x - 10f, hipPt.y - 10f),
        size = Size(24f, 18f),
        cornerRadius = CornerRadius(4f, 4f),
    )
    // Head
    val headPt = if (incline) Offset(shoulderPt.x - 18f, shoulderPt.y - 14f) else Offset(shoulderPt.x - 22f, shoulderPt.y - 2f)
    drawHead(headPt, h * 0.062f)

    // Target Muscle: Glowing Coral Chest + Front Delts
    val chestPt = Offset(lerp(shoulderPt.x, hipPt.x, 0.25f), lerp(shoulderPt.y, hipPt.y, 0.25f) - 5f)
    drawMusclePatch(chestPt, 14f, 8.5f, phase)
    drawMusclePatch(Offset(shoulderPt.x + 2f, shoulderPt.y - 3f), 7.5f, 6.5f, phase)

    // Pressing Bar Path: phase 0 = bar down at chest, phase 1 = bar locked out overhead
    val barY = lerp(chestPt.y - 12f, h * 0.18f, phase)
    val barX = chestPt.x + 4f
    val elbowPt = Offset(
        lerp(barX + 16f, barX + 4f, phase),
        lerp(benchY + 8f, (shoulderPt.y + barY) * 0.52f, phase),
    )

    // Arm (shoulder -> elbow -> bar)
    drawLimb(shoulderPt, elbowPt, 9.5f)
    drawLimb(elbowPt, Offset(barX, barY), 8.5f)

    // Barbell with plates or Dumbbells
    if (dumbbell) {
        drawCircle(GearDark, radius = 12f, center = Offset(barX, barY))
        drawCircle(GearLight, radius = 4f, center = Offset(barX, barY))
    } else {
        val barLeft = (w * 0.14f).coerceAtLeast(barX - 96f)
        val barRight = (w * 0.86f).coerceAtMost(barX + 96f)
        drawLine(GearMid, Offset(barLeft, barY), Offset(barRight, barY), 4.5f, StrokeCap.Round)
        // Outer plates (perspective-styled circles)
        drawCircle(GearDark, radius = 19f, center = Offset(barLeft + 12f, barY))
        drawCircle(GearLight, radius = 6f, center = Offset(barLeft + 12f, barY))
        drawCircle(GearDark, radius = 19f, center = Offset(barRight - 12f, barY))
        drawCircle(GearLight, radius = 6f, center = Offset(barRight - 12f, barY))
    }
}

private fun DrawScope.drawShoulderPressMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val seatY = h * 0.72f
    val shoulderY = h * 0.44f
    val handY = lerp(shoulderY - 8f, h * 0.14f, phase)
    val elbowY = lerp(shoulderY + 18f, (shoulderY + handY) * 0.54f, phase)
    val elbowSpread = lerp(42f, 28f, phase)

    // Seat back
    drawRoundRect(GearDark, Offset(cx - 18f, h * 0.36f), Size(36f, seatY - h * 0.36f), CornerRadius(6f, 6f))
    drawRoundRect(GearDark, Offset(cx - 28f, seatY), Size(56f, 12f), CornerRadius(5f, 5f))

    // Legs
    drawLimb(Offset(cx - 16f, seatY + 4f), Offset(cx - 24f, h * 0.92f), 11f)
    drawLimb(Offset(cx + 16f, seatY + 4f), Offset(cx + 24f, h * 0.92f), 11f)

    // Torso
    drawRoundRect(BodyFill, Offset(cx - 20f, shoulderY), Size(40f, seatY - shoulderY), CornerRadius(10f, 10f))
    drawRoundRect(BodyOutline, Offset(cx - 20f, shoulderY), Size(40f, seatY - shoulderY), CornerRadius(10f, 10f), style = Stroke(2.4f))
    drawRoundRect(ShortsFill, Offset(cx - 20f, seatY - 14f), Size(40f, 16f), CornerRadius(4f, 4f))

    // Glowing Shoulders
    drawMusclePatch(Offset(cx - 22f, shoulderY + 6f), 9.5f, 8.5f, phase)
    drawMusclePatch(Offset(cx + 22f, shoulderY + 6f), 9.5f, 8.5f, phase)

    // Arms + Dumbbells
    drawLimb(Offset(cx - 20f, shoulderY + 6f), Offset(cx - elbowSpread, elbowY), 9f)
    drawLimb(Offset(cx - elbowSpread, elbowY), Offset(cx - 34f, handY), 8.5f)
    drawLimb(Offset(cx + 20f, shoulderY + 6f), Offset(cx + elbowSpread, elbowY), 9f)
    drawLimb(Offset(cx + elbowSpread, elbowY), Offset(cx + 34f, handY), 8.5f)

    drawRoundRect(GearDark, Offset(cx - 46f, handY - 6f), Size(24f, 12f), CornerRadius(4f, 4f))
    drawRoundRect(GearDark, Offset(cx + 22f, handY - 6f), Size(24f, 12f), CornerRadius(4f, 4f))

    drawHead(Offset(cx, shoulderY - 18f), h * 0.068f)
}

private fun DrawScope.drawCableFlyMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val w = size.width
    val shoulderY = h * 0.34f
    val hipY = h * 0.58f
    val footY = h * 0.92f

    // Cable towers
    drawLine(GearMid, Offset(w * 0.14f, h * 0.10f), Offset(w * 0.14f, footY), 6f, StrokeCap.Round)
    drawLine(GearMid, Offset(w * 0.86f, h * 0.10f), Offset(w * 0.86f, footY), 6f, StrokeCap.Round)

    // Legs + Torso
    drawLimb(Offset(cx - 11f, hipY), Offset(cx - 14f, footY), 11f)
    drawLimb(Offset(cx + 11f, hipY), Offset(cx + 14f, footY), 11f)
    drawRoundRect(BodyFill, Offset(cx - 21f, shoulderY), Size(42f, hipY - shoulderY), CornerRadius(10f, 10f))
    drawRoundRect(BodyOutline, Offset(cx - 21f, shoulderY), Size(42f, hipY - shoulderY), CornerRadius(10f, 10f), style = Stroke(2.4f))
    drawRoundRect(ShortsFill, Offset(cx - 19f, hipY - 6f), Size(38f, 20f), CornerRadius(4f, 4f))

    // Glowing Chest
    drawMusclePatch(Offset(cx - 9f, shoulderY + 14f), 10f, 8f, phase)
    drawMusclePatch(Offset(cx + 9f, shoulderY + 14f), 10f, 8f, phase)

    // Arms sweeping from wide open (phase 0) to crossed in front (phase 1)
    val handSpread = lerp(w * 0.25f, 8f, phase)
    val handY = lerp(shoulderY + 8f, shoulderY + 28f, phase)
    val lHand = Offset(cx - handSpread, handY)
    val rHand = Offset(cx + handSpread, handY)

    // Cables
    drawLine(GearLight, Offset(w * 0.14f, h * 0.20f), lHand, 2.2f)
    drawLine(GearLight, Offset(w * 0.86f, h * 0.20f), rHand, 2.2f)

    drawLimb(Offset(cx - 21f, shoulderY + 6f), lHand, 8.5f)
    drawLimb(Offset(cx + 21f, shoulderY + 6f), rHand, 8.5f)
    drawHead(Offset(cx, shoulderY - 18f), h * 0.068f)
}

private fun DrawScope.drawLateralRaiseMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val shoulderY = h * 0.34f
    val hipY = h * 0.58f
    val footY = h * 0.92f
    val armLen = h * 0.28f

    drawLimb(Offset(cx - 11f, hipY), Offset(cx - 13f, footY), 11f)
    drawLimb(Offset(cx + 11f, hipY), Offset(cx + 13f, footY), 11f)
    drawRoundRect(BodyFill, Offset(cx - 20f, shoulderY), Size(40f, hipY - shoulderY), CornerRadius(10f, 10f))
    drawRoundRect(BodyOutline, Offset(cx - 20f, shoulderY), Size(40f, hipY - shoulderY), CornerRadius(10f, 10f), style = Stroke(2.4f))
    drawRoundRect(ShortsFill, Offset(cx - 18f, hipY - 6f), Size(36f, 20f), CornerRadius(4f, 4f))

    // Glowing Side Delts
    drawMusclePatch(Offset(cx - 22f, shoulderY + 6f), 8.5f, 7.5f, phase)
    drawMusclePatch(Offset(cx + 22f, shoulderY + 6f), 8.5f, 7.5f, phase)

    val angle = lerp(75f, 4f, phase) * (PI.toFloat() / 180f)
    val lHand = Offset(cx - 20f - cos(angle) * armLen, shoulderY + 6f + sin(angle) * armLen)
    val rHand = Offset(cx + 20f + cos(angle) * armLen, shoulderY + 6f + sin(angle) * armLen)

    drawLimb(Offset(cx - 20f, shoulderY + 6f), lHand, 8.5f)
    drawLimb(Offset(cx + 20f, shoulderY + 6f), rHand, 8.5f)
    drawCircle(GearDark, 8f, lHand)
    drawCircle(GearDark, 8f, rHand)
    drawHead(Offset(cx, shoulderY - 18f), h * 0.068f)
}

private fun DrawScope.drawSquatMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val footY = h * 0.92f

    // phase 0 = standing tall, phase 1 = bottom of squat
    val hipY = lerp(h * 0.54f, h * 0.72f, phase)
    val hipX = lerp(cx - 4f, cx - 22f, phase)
    val kneeX = lerp(cx + 2f, cx + 22f, phase)
    val kneeY = lerp(h * 0.74f, h * 0.74f, phase)
    val shoulderX = lerp(cx - 2f, cx + 6f, phase)
    val shoulderY = lerp(h * 0.28f, h * 0.44f, phase)

    // Legs
    drawLimb(Offset(hipX, hipY), Offset(kneeX, kneeY), 14f)
    drawLimb(Offset(kneeX, kneeY), Offset(cx + 2f, footY), 11f)
    // Glowing Quads & Glutes
    drawMusclePatch(Offset((hipX + kneeX) * 0.5f + 2f, (hipY + kneeY) * 0.5f - 2f), 14f, 7.5f, phase)
    drawMusclePatch(Offset(hipX - 4f, hipY + 2f), 10f, 8f, phase)

    // Torso
    drawLimb(Offset(shoulderX, shoulderY), Offset(hipX, hipY), 18f)
    drawRoundRect(ShortsFill, Offset(hipX - 11f, hipY - 9f), Size(22f, 18f), CornerRadius(5f, 5f))

    // Barbell across upper back + plate
    val barPt = Offset(shoulderX - 4f, shoulderY - 2f)
    drawLimb(Offset(shoulderX, shoulderY + 4f), Offset(barPt.x - 10f, barPt.y + 8f), 8f)
    drawCircle(GearDark, radius = 21f, center = barPt)
    drawCircle(GearLight, radius = 6f, center = barPt)

    drawHead(Offset(shoulderX + 8f, shoulderY - 18f), h * 0.065f)
}

private fun DrawScope.drawDeadliftMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val footY = h * 0.90f

    // phase 0 = bar on floor, phase 1 = upright lockout
    val hipX = lerp(cx - 28f, cx - 4f, phase)
    val hipY = lerp(h * 0.56f, h * 0.54f, phase)
    val kneeX = lerp(cx + 6f, cx + 2f, phase)
    val kneeY = h * 0.74f
    val shoulderX = lerp(cx + 16f, cx - 2f, phase)
    val shoulderY = lerp(h * 0.40f, h * 0.28f, phase)
    val barY = lerp(footY - 18f, h * 0.60f, phase)
    val barX = lerp(cx + 18f, cx + 6f, phase)

    drawLimb(Offset(hipX, hipY), Offset(kneeX, kneeY), 13f)
    drawLimb(Offset(kneeX, kneeY), Offset(cx + 2f, footY), 10.5f)
    drawLimb(Offset(shoulderX, shoulderY), Offset(hipX, hipY), 17f)

    // Glowing Hamstrings, Glutes & Lower Back
    drawMusclePatch(Offset((hipX + kneeX) * 0.5f - 4f, (hipY + kneeY) * 0.5f + 4f), 12f, 6.5f, phase)
    drawMusclePatch(Offset(hipX, hipY), 11f, 8.5f, phase)
    drawMusclePatch(Offset((shoulderX + hipX) * 0.5f - 3f, (shoulderY + hipY) * 0.5f - 4f), 11f, 6f, phase)

    drawLimb(Offset(shoulderX, shoulderY + 4f), Offset(barX, barY), 8.5f)
    drawCircle(GearDark, radius = 20f, center = Offset(barX, barY))
    drawCircle(GearLight, radius = 5.5f, center = Offset(barX, barY))
    drawHead(Offset(shoulderX + 12f, shoulderY - 14f), h * 0.064f)
}

private fun DrawScope.drawLatPulldownMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val seatY = h * 0.74f
    val shoulderY = h * 0.44f

    // Cable + Lat bar moving from overhead (phase 0) down to chest (phase 1)
    val barY = lerp(h * 0.14f, shoulderY + 6f, phase)
    drawLine(GearMid, Offset(cx, 0f), Offset(cx, barY), 3f)
    drawLine(GearDark, Offset(cx - 56f, barY), Offset(cx + 56f, barY), 6f, StrokeCap.Round)

    // Seat + Legs
    drawRoundRect(GearDark, Offset(cx - 26f, seatY), Size(52f, 11f), CornerRadius(5f, 5f))
    drawLimb(Offset(cx - 14f, seatY + 4f), Offset(cx - 18f, h * 0.92f), 11f)
    drawLimb(Offset(cx + 14f, seatY + 4f), Offset(cx + 18f, h * 0.92f), 11f)

    // Torso
    drawRoundRect(BodyFill, Offset(cx - 22f, shoulderY), Size(44f, seatY - shoulderY), CornerRadius(10f, 10f))
    drawRoundRect(BodyOutline, Offset(cx - 22f, shoulderY), Size(44f, seatY - shoulderY), CornerRadius(10f, 10f), style = Stroke(2.4f))

    // Glowing Lats
    drawMusclePatch(Offset(cx - 14f, shoulderY + 20f), 8.5f, 14f, phase)
    drawMusclePatch(Offset(cx + 14f, shoulderY + 20f), 8.5f, 14f, phase)

    val elbowY = lerp(shoulderY - 12f, shoulderY + 28f, phase)
    drawLimb(Offset(cx - 22f, shoulderY + 6f), Offset(cx - 46f, elbowY), 9f)
    drawLimb(Offset(cx - 46f, elbowY), Offset(cx - 48f, barY), 8.5f)
    drawLimb(Offset(cx + 22f, shoulderY + 6f), Offset(cx + 46f, elbowY), 9f)
    drawLimb(Offset(cx + 46f, elbowY), Offset(cx + 48f, barY), 8.5f)

    drawHead(Offset(cx, shoulderY - 18f), h * 0.068f)
}

private fun DrawScope.drawRowMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val footY = h * 0.90f
    val hipPt = Offset(cx - 24f, h * 0.52f)
    val kneePt = Offset(cx - 6f, h * 0.72f)
    val shoulderPt = Offset(cx + 24f, h * 0.36f)

    drawLimb(hipPt, kneePt, 13f)
    drawLimb(kneePt, Offset(cx - 10f, footY), 10.5f)
    drawLimb(shoulderPt, hipPt, 18f)

    // Glowing Upper Back & Lats
    drawMusclePatch(Offset(lerp(shoulderPt.x, hipPt.x, 0.32f), lerp(shoulderPt.y, hipPt.y, 0.32f) - 4f), 15f, 8.5f, phase)

    val barY = lerp(h * 0.72f, h * 0.50f, phase)
    val barX = lerp(cx + 24f, cx + 6f, phase)
    val elbowPt = Offset(lerp(cx + 24f, cx + 6f, phase), lerp(h * 0.54f, h * 0.28f, phase))

    drawLimb(shoulderPt, elbowPt, 9f)
    drawLimb(elbowPt, Offset(barX, barY), 8.5f)
    drawCircle(GearDark, radius = 17f, center = Offset(barX, barY))
    drawCircle(GearLight, radius = 5f, center = Offset(barX, barY))
    drawHead(Offset(shoulderPt.x + 15f, shoulderPt.y - 10f), h * 0.064f)
}

private fun DrawScope.drawBicepCurlMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val shoulderPt = Offset(cx - 4f, h * 0.32f)
    val hipPt = Offset(cx - 6f, h * 0.58f)
    val footY = h * 0.92f
    val elbowPt = Offset(cx + 2f, h * 0.50f)

    drawLimb(hipPt, Offset(cx - 4f, footY), 12f)
    drawLimb(shoulderPt, hipPt, 19f)
    drawRoundRect(ShortsFill, Offset(hipPt.x - 12f, hipPt.y - 6f), Size(24f, 20f), CornerRadius(4f, 4f))

    // Glowing Bicep
    drawMusclePatch(Offset(cx + 3f, h * 0.42f), 7f, 11f, phase)

    val forearmLen = h * 0.20f
    val angle = lerp(78f, -55f, phase) * (PI.toFloat() / 180f)
    val handPt = Offset(elbowPt.x + cos(angle) * forearmLen, elbowPt.y + sin(angle) * forearmLen)

    drawLimb(shoulderPt, elbowPt, 10f)
    drawLimb(elbowPt, handPt, 8.5f)
    drawCircle(GearDark, radius = 11f, center = handPt)
    drawCircle(GearLight, radius = 3.5f, center = handPt)
    drawHead(Offset(cx - 2f, h * 0.19f), h * 0.068f)
}

private fun DrawScope.drawTricepPushdownMotion(phase: Float) {
    val cx = size.width * 0.52f
    val h = size.height
    val cableX = size.width * 0.26f
    val shoulderPt = Offset(cx + 4f, h * 0.34f)
    val hipPt = Offset(cx + 8f, h * 0.58f)
    val elbowPt = Offset(cx - 4f, h * 0.50f)

    // Cable column
    drawLine(GearMid, Offset(cableX, h * 0.08f), Offset(cableX, h * 0.92f), 6f, StrokeCap.Round)

    drawLimb(hipPt, Offset(cx + 10f, h * 0.92f), 12f)
    drawLimb(shoulderPt, hipPt, 19f)
    drawRoundRect(ShortsFill, Offset(hipPt.x - 12f, hipPt.y - 6f), Size(24f, 20f), CornerRadius(4f, 4f))

    // Glowing Tricep (back of upper arm)
    drawMusclePatch(Offset(cx + 4f, h * 0.43f), 6.5f, 11f, phase)

    val forearmLen = h * 0.21f
    val angle = lerp(-150f, -255f, phase) * (PI.toFloat() / 180f)
    val handPt = Offset(elbowPt.x + cos(angle) * forearmLen, elbowPt.y + sin(angle) * forearmLen)

    drawLine(GearLight, Offset(cableX, h * 0.12f), handPt, 2.5f)
    drawLimb(shoulderPt, elbowPt, 10f)
    drawLimb(elbowPt, handPt, 8.5f)
    drawCircle(GearDark, radius = 7f, center = handPt)
    drawHead(Offset(cx + 2f, h * 0.20f), h * 0.068f)
}

private fun DrawScope.drawLegMachineMotion(phase: Float, isCurl: Boolean) {
    val cx = size.width * 0.48f
    val h = size.height
    val seatY = h * 0.62f

    // Seat
    drawRoundRect(GearDark, Offset(cx - 42f, h * 0.36f), Size(14f, seatY - h * 0.34f), CornerRadius(6f, 6f))
    drawRoundRect(GearDark, Offset(cx - 40f, seatY), Size(54f, 13f), CornerRadius(5f, 5f))

    val shoulderPt = Offset(cx - 24f, h * 0.38f)
    val hipPt = Offset(cx - 20f, seatY - 6f)
    val kneePt = Offset(cx + 14f, seatY - 6f)

    drawLimb(shoulderPt, hipPt, 18f)
    drawLimb(hipPt, kneePt, 14f)

    // Glowing Quads or Hamstrings
    val muscleY = if (isCurl) seatY + 2f else seatY - 12f
    drawMusclePatch(Offset((hipPt.x + kneePt.x) * 0.5f, muscleY), 15f, 7f, phase)

    val shinLen = h * 0.26f
    val angle = if (isCurl) lerp(12f, 95f, phase) else lerp(88f, 4f, phase)
    val rad = angle * (PI.toFloat() / 180f)
    val anklePt = Offset(kneePt.x + cos(rad) * shinLen, kneePt.y + sin(rad) * shinLen)

    drawLimb(kneePt, anklePt, 11f)
    drawCircle(GearDark, radius = 9.5f, center = anklePt)
    drawHead(Offset(cx - 22f, h * 0.24f), h * 0.065f)
}

private fun DrawScope.drawCalfRaiseMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val lift = lerp(0f, 18f, phase)
    val floorY = h * 0.88f

    // Step block
    drawRoundRect(GearDark, Offset(cx - 32f, floorY), Size(64f, 14f), CornerRadius(4f, 4f))

    val shoulderY = h * 0.30f - lift
    val hipY = h * 0.54f - lift
    val kneeY = h * 0.72f - lift
    val heelY = floorY - lift

    drawLimb(Offset(cx - 10f, hipY), Offset(cx - 10f, kneeY), 12f)
    drawLimb(Offset(cx - 10f, kneeY), Offset(cx - 10f, heelY), 10f)
    drawLimb(Offset(cx + 10f, hipY), Offset(cx + 10f, kneeY), 12f)
    drawLimb(Offset(cx + 10f, kneeY), Offset(cx + 10f, heelY), 10f)

    // Glowing Calves
    drawMusclePatch(Offset(cx - 10f, (kneeY + heelY) * 0.5f), 6.5f, 11f, phase)
    drawMusclePatch(Offset(cx + 10f, (kneeY + heelY) * 0.5f), 6.5f, 11f, phase)

    drawRoundRect(BodyFill, Offset(cx - 19f, shoulderY), Size(38f, hipY - shoulderY), CornerRadius(9f, 9f))
    drawRoundRect(BodyOutline, Offset(cx - 19f, shoulderY), Size(38f, hipY - shoulderY), CornerRadius(9f, 9f), style = Stroke(2.4f))
    drawHead(Offset(cx, shoulderY - 18f), h * 0.066f)
}

private fun DrawScope.drawCoreCrunchMotion(phase: Float) {
    val cx = size.width * 0.50f
    val h = size.height
    val floorY = h * 0.82f

    // Floor mat
    drawLine(GearLight, Offset(cx - 90f, floorY + 8f), Offset(cx + 90f, floorY + 8f), 6f, StrokeCap.Round)

    val hipPt = Offset(cx + 4f, floorY - 4f)
    val kneePt = Offset(cx + 44f, floorY - 34f)
    val footPt = Offset(cx + 68f, floorY)
    val shoulderPt = Offset(lerp(cx - 52f, cx - 26f, phase), lerp(floorY - 10f, floorY - 44f, phase))

    drawLimb(hipPt, kneePt, 12f)
    drawLimb(kneePt, footPt, 10f)
    drawLimb(shoulderPt, hipPt, 17f)

    // Glowing Abs
    drawMusclePatch(Offset((shoulderPt.x + hipPt.x) * 0.5f + 2f, (shoulderPt.y + hipPt.y) * 0.5f - 4f), 14f, 7f, phase)

    drawHead(Offset(shoulderPt.x - 14f, shoulderPt.y - 10f), h * 0.062f)
}
