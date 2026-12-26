package com.example.domain

import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.MeasurementUnit
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class AnalyticsRange(val label: String, val daysBack: Int?) {
    DAYS_7("7D", 7),
    DAYS_30("30D", 30),
    MONTHS_3("3M", 90),
    YEAR_1("1Y", 365),
    ALL_TIME("All Time", null),
}

enum class ChartMetric(val label: String) {
    VOLUME("Volume"),
    DURATION("Duration"),
    REPS("Reps"),
}

data class ExerciseSessionPoint(
    val epochMs: Long,
    val maxWeightKg: Double,
    val bestOneRmKg: Double,
    val sessionVolumeKg: Double,
    val bestReps: Int,
)

data class ExerciseRecordSummary(
    val heavierWeightKg: Double = 0.0,
    val bestOneRmKg: Double = 0.0,
    val bestSetVolumeKg: Double = 0.0,
    val bestSessionVolumeKg: Double = 0.0,
    val totalSessions: Int = 0,
)

data class PlateSpec(
    val weight: Double,
    val colorHex: Long,
    val heightFraction: Float,
    val widthDp: Float,
)

data class PlateLoadout(
    val perSide: List<PlateSpec>,
    val achievedTotal: Double,
    val remainder: Double,
)

data class WarmUpStep(
    val label: String,
    val weightDisplay: Double,
    val weightKg: Double,
    val reps: Int,
    val percentageLabel: String,
)

object AnalyticsEngine {

    private const val KG_TO_LBS = 2.20462262
    private const val CM_TO_IN = 0.39370079

    fun kgToDisplay(weightKg: Double, unit: WeightUnit): Double =
        if (unit == WeightUnit.KG) weightKg else weightKg * KG_TO_LBS

    fun displayToKg(displayWeight: Double, unit: WeightUnit): Double =
        if (unit == WeightUnit.KG) displayWeight else displayWeight / KG_TO_LBS

    fun cmToDisplay(cm: Double, unit: MeasurementUnit): Double =
        if (unit == MeasurementUnit.CM) cm else cm * CM_TO_IN

    fun displayToCm(displayVal: Double, unit: MeasurementUnit): Double =
        if (unit == MeasurementUnit.CM) displayVal else displayVal / CM_TO_IN

    fun formatNumber(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun formatWeight(weightKg: Double, unit: WeightUnit): String =
        "${formatNumber(kgToDisplay(weightKg, unit))} ${unit.label}"

    fun formatVolume(volumeKg: Double, unit: WeightUnit): String {
        val display = kgToDisplay(volumeKg, unit)
        return if (display >= 10000.0) {
            String.format(Locale.US, "%.1fk %s", display / 1000.0, unit.label)
        } else {
            "${display.roundToInt()} ${unit.label}"
        }
    }

    fun formatDuration(seconds: Long): String {
        val clamped = seconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val mins = (clamped % 3600) / 60
        val secs = clamped % 60
        return when {
            hours > 0 -> "${hours}h ${mins}m"
            mins > 0 -> "${mins}m ${secs}s"
            else -> "${secs}s"
        }
    }

    fun formatTimerClock(seconds: Long): String {
        val clamped = seconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val mins = (clamped % 3600) / 60
        val secs = clamped % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun estimateOneRmKg(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    fun filterWorkoutsByRange(workouts: List<WorkoutLog>, range: AnalyticsRange): List<WorkoutLog> {
        val days = range.daysBack ?: return workouts
        val cutoff = System.currentTimeMillis() - days.toLong() * 24L * 3600L * 1000L
        return workouts.filter { it.startedAtEpochMs >= cutoff }
    }

    fun findPreviousSets(exerciseId: String, workouts: List<WorkoutLog>): List<LoggedSet> {
        val latestWorkout = workouts
            .sortedByDescending { it.startedAtEpochMs }
            .firstOrNull { wk -> wk.exercises.any { it.exerciseId == exerciseId } }
            ?: return emptyList()
        return latestWorkout.exercises
            .firstOrNull { it.exerciseId == exerciseId }
            ?.sets
            ?.filter { it.completed }
            ?: emptyList()
    }

    fun computeExerciseRecords(exerciseId: String, workouts: List<WorkoutLog>): ExerciseRecordSummary {
        var maxWeight = 0.0
        var maxOneRm = 0.0
        var maxSetVol = 0.0
        var maxSessionVol = 0.0
        var sessions = 0

        for (workout in workouts) {
            val matching = workout.exercises.filter { it.exerciseId == exerciseId }
            if (matching.isEmpty()) continue
            sessions++
            var sessionVol = 0.0
            for (ex in matching) {
                for (set in ex.sets) {
                    if (!set.completed) continue
                    val vol = set.weightKg * set.reps
                    sessionVol += vol
                    if (set.weightKg > maxWeight) maxWeight = set.weightKg
                    if (vol > maxSetVol) maxSetVol = vol
                    val oneRm = estimateOneRmKg(set.weightKg, set.reps.toInt())
                    if (oneRm > maxOneRm) maxOneRm = oneRm
                }
            }
            if (sessionVol > maxSessionVol) maxSessionVol = sessionVol
        }

        return ExerciseRecordSummary(
            heavierWeightKg = maxWeight,
            bestOneRmKg = maxOneRm,
            bestSetVolumeKg = maxSetVol,
            bestSessionVolumeKg = maxSessionVol,
            totalSessions = sessions,
        )
    }

    fun annotatePrsForLoggedExercises(
        exercises: List<LoggedExercise>,
        history: List<WorkoutLog>,
    ): Pair<List<LoggedExercise>, Int> {
        var totalPrs = 0
        val updated = exercises.map { ex ->
            val prior = computeExerciseRecords(ex.exerciseId, history)
            var runningMaxWeight = prior.heavierWeightKg
            var runningMaxVol = prior.bestSetVolumeKg
            var runningMaxOneRm = prior.bestOneRmKg

            val newSets = ex.sets.map { set ->
                if (!set.completed || set.setTypeEnum == SetType.WARMUP || set.reps <= 0L) {
                    set.copy(prWeight = false, prVolume = false, prOneRm = false)
                } else {
                    val vol = set.weightKg * set.reps
                    val oneRm = estimateOneRmKg(set.weightKg, set.reps.toInt())
                    val isWeightPr = set.weightKg > 0.0 && set.weightKg > runningMaxWeight
                    val isVolPr = vol > 0.0 && vol > runningMaxVol
                    val isOneRmPr = oneRm > 0.0 && oneRm > runningMaxOneRm
                    if (isWeightPr) runningMaxWeight = set.weightKg
                    if (isVolPr) runningMaxVol = vol
                    if (isOneRmPr) runningMaxOneRm = oneRm
                    if (isWeightPr || isVolPr || isOneRmPr) totalPrs++
                    set.copy(prWeight = isWeightPr, prVolume = isVolPr, prOneRm = isOneRmPr)
                }
            }
            ex.copy(sets = newSets)
        }
        return updated to totalPrs
    }

    fun computeExerciseProgression(
        exerciseId: String,
        workouts: List<WorkoutLog>,
    ): List<ExerciseSessionPoint> {
        return workouts
            .sortedBy { it.startedAtEpochMs }
            .mapNotNull { wk ->
                val sets = wk.exercises
                    .filter { it.exerciseId == exerciseId }
                    .flatMap { it.sets }
                    .filter { it.completed && it.setTypeEnum != SetType.WARMUP }
                if (sets.isEmpty()) return@mapNotNull null
                val maxW = sets.maxOf { it.weightKg }
                val bestRm = sets.maxOf { estimateOneRmKg(it.weightKg, it.reps.toInt()) }
                val vol = sets.sumOf { it.weightKg * it.reps }
                val bestReps = sets.maxOf { it.reps.toInt() }
                ExerciseSessionPoint(
                    epochMs = wk.startedAtEpochMs,
                    maxWeightKg = maxW,
                    bestOneRmKg = bestRm,
                    sessionVolumeKg = vol,
                    bestReps = bestReps,
                )
            }
    }

    fun computeMuscleSetDistribution(
        workouts: List<WorkoutLog>,
        range: AnalyticsRange,
    ): Map<String, Int> {
        val filtered = filterWorkoutsByRange(workouts, range)
        val counts = linkedMapOf<String, Int>()
        for (wk in filtered) {
            for (ex in wk.exercises) {
                val workingSets = ex.sets.count { it.completed && it.setTypeEnum != SetType.WARMUP }
                if (workingSets > 0) {
                    counts[ex.muscleGroup] = (counts[ex.muscleGroup] ?: 0) + workingSets
                }
            }
        }
        return counts.entries.sortedByDescending { it.value }.associate { it.key to it.value }
    }

    fun computeWeeklyStreak(workouts: List<WorkoutLog>): Int {
        if (workouts.isEmpty()) return 0
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY

        fun weekKey(epochMs: Long): Long {
            cal.timeInMillis = epochMs
            val year = cal.get(Calendar.YEAR)
            val week = cal.get(Calendar.WEEK_OF_YEAR)
            return year * 100L + week
        }

        val activeWeeks = workouts.map { weekKey(it.startedAtEpochMs) }.toSet()
        var streak = 0
        val cursor = Calendar.getInstance()
        cursor.firstDayOfWeek = Calendar.MONDAY
        // Allow current week or previous week to start streak
        var key = weekKey(cursor.timeInMillis)
        if (!activeWeeks.contains(key)) {
            cursor.add(Calendar.WEEK_OF_YEAR, -1)
            key = weekKey(cursor.timeInMillis)
        }
        while (activeWeeks.contains(key)) {
            streak++
            cursor.add(Calendar.WEEK_OF_YEAR, -1)
            key = weekKey(cursor.timeInMillis)
        }
        return streak
    }

    fun workoutsThisWeek(workouts: List<WorkoutLog>): List<WorkoutLog> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfWeek = cal.timeInMillis
        return workouts.filter { it.startedAtEpochMs >= startOfWeek }
    }

    fun calculateBarbellPlates(
        targetWeight: Double,
        barWeight: Double,
        unit: WeightUnit,
    ): PlateLoadout {
        val available = if (unit == WeightUnit.KG) {
            listOf(
                PlateSpec(25.0, 0xFFDC2626, 1.0f, 16f),
                PlateSpec(20.0, 0xFF2563EB, 0.96f, 15f),
                PlateSpec(15.0, 0xFFEAB308, 0.88f, 13f),
                PlateSpec(10.0, 0xFF16A34A, 0.78f, 12f),
                PlateSpec(5.0, 0xFFE2E8F0, 0.65f, 10f),
                PlateSpec(2.5, 0xFF475569, 0.54f, 9f),
                PlateSpec(1.25, 0xFF94A3B8, 0.44f, 8f),
            )
        } else {
            listOf(
                PlateSpec(45.0, 0xFF2563EB, 1.0f, 16f),
                PlateSpec(35.0, 0xFFEAB308, 0.90f, 14f),
                PlateSpec(25.0, 0xFF16A34A, 0.80f, 13f),
                PlateSpec(10.0, 0xFFE2E8F0, 0.68f, 11f),
                PlateSpec(5.0, 0xFF475569, 0.56f, 9f),
                PlateSpec(2.5, 0xFF94A3B8, 0.45f, 8f),
            )
        }

        if (targetWeight <= barWeight) {
            return PlateLoadout(emptyList(), barWeight, 0.0)
        }
        var perSideRemaining = (targetWeight - barWeight) / 2.0
        val plates = mutableListOf<PlateSpec>()
        for (plate in available) {
            while (perSideRemaining + 0.001 >= plate.weight && plates.size < 12) {
                plates.add(plate)
                perSideRemaining -= plate.weight
            }
        }
        val achieved = barWeight + plates.sumOf { it.weight } * 2.0
        return PlateLoadout(
            perSide = plates,
            achievedTotal = achieved,
            remainder = (targetWeight - achieved).coerceAtLeast(0.0),
        )
    }

    fun calculateWarmUpSets(
        workingWeightDisplay: Double,
        workingReps: Int,
        unit: WeightUnit,
    ): List<WarmUpStep> {
        val bar = if (unit == WeightUnit.KG) 20.0 else 45.0
        val step = if (unit == WeightUnit.KG) 2.5 else 5.0
        fun roundToPlate(v: Double): Double = ((v / step).roundToInt() * step).coerceAtLeast(bar)

        if (workingWeightDisplay <= bar) {
            return listOf(
                WarmUpStep("Empty Bar", bar, displayToKg(bar, unit), 10, "Bar")
            )
        }
        val raw = listOf(
            Triple("Empty Bar", bar, 10 to "Bar"),
            Triple("Warm-Up 1", roundToPlate(workingWeightDisplay * 0.50), 6 to "50%"),
            Triple("Warm-Up 2", roundToPlate(workingWeightDisplay * 0.70), 4 to "70%"),
            Triple("Potentiation", roundToPlate(workingWeightDisplay * 0.85), (workingReps.coerceAtMost(2).coerceAtLeast(1)) to "85%"),
        )
        return raw.distinctBy { it.second }.map { (label, w, repsPct) ->
            WarmUpStep(
                label = label,
                weightDisplay = w,
                weightKg = displayToKg(w, unit),
                reps = repsPct.first,
                percentageLabel = repsPct.second,
            )
        }
    }

    fun buildWorkoutsCsv(workouts: List<WorkoutLog>, unit: WeightUnit): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("title,start_time,duration_seconds,exercise_title,muscle_group,set_index,set_type,weight_${unit.label},reps,rpe,pr")
        for (wk in workouts.sortedByDescending { it.startedAtEpochMs }) {
            val dateStr = df.format(Date(wk.startedAtEpochMs))
            val safeTitle = wk.title.replace("\"", "\"\"")
            for (ex in wk.exercises) {
                val safeEx = ex.exerciseName.replace("\"", "\"\"")
                ex.sets.forEachIndexed { idx, set ->
                    val displayW = formatNumber(kgToDisplay(set.weightKg, unit))
                    sb.appendLine(
                        "\"$safeTitle\",\"$dateStr\",${wk.durationSeconds},\"$safeEx\",\"${ex.muscleGroup}\",${idx + 1},${set.setType},$displayW,${set.reps},${set.rpe},${set.anyPr}"
                    )
                }
            }
        }
        return sb.toString()
    }
}
