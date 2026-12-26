package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class WeightUnit(val label: String) {
    KG("kg"),
    LBS("lbs");

    companion object {
        fun fromRaw(raw: String?): WeightUnit =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: KG
    }
}

enum class MeasurementUnit(val label: String) {
    CM("cm"),
    IN("in");

    companion object {
        fun fromRaw(raw: String?): MeasurementUnit =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CM
    }
}

enum class SetType(val badge: String, val displayName: String) {
    NORMAL("1", "Normal Set"),
    WARMUP("W", "Warm Up Set"),
    FAILURE("F", "Failure Set"),
    DROP("D", "Drop Set");

    companion object {
        fun fromRaw(raw: String?): SetType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

enum class ExerciseType(val displayName: String) {
    WEIGHT_REPS("Weight & Reps"),
    BODYWEIGHT_REPS("Bodyweight Reps"),
    DURATION("Duration"),
    DISTANCE_DURATION("Distance & Duration");

    companion object {
        fun fromRaw(raw: String?): ExerciseType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WEIGHT_REPS
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Lifter",
    val weightUnit: String = WeightUnit.KG.name,
    val distanceUnit: String = "KM",
    val measurementUnit: String = MeasurementUnit.CM.name,
    val defaultRestSeconds: Long = 90L,
    val rpeEnabled: Boolean = true,
    val seededDefaults: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val weightUnitEnum: WeightUnit get() = WeightUnit.fromRaw(weightUnit)
    val measurementUnitEnum: MeasurementUnit get() = MeasurementUnit.fromRaw(measurementUnit)
}

@Keep
@IgnoreExtraProperties
data class RoutineFolder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoutineSet(
    val setType: String = SetType.NORMAL.name,
    val targetWeightKg: Double = 0.0,
    val targetReps: Long = 10L,
    val targetRepsMax: Long = 0L,
    val targetRpe: Double = 0.0,
) {
    val setTypeEnum: SetType get() = SetType.fromRaw(setType)

    fun toMap(): Map<String, Any> = mapOf(
        "setType" to setTypeEnum.name,
        "targetWeightKg" to targetWeightKg.coerceIn(0.0, 2000.0),
        "targetReps" to targetReps.coerceIn(0L, 1000L),
        "targetRepsMax" to targetRepsMax.coerceIn(0L, 1000L),
        "targetRpe" to targetRpe.coerceIn(0.0, 10.0),
    )
}

@Keep
@IgnoreExtraProperties
data class RoutineExercise(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = "Chest",
    val equipment: String = "Barbell",
    val notes: String = "",
    val restSeconds: Long = 90L,
    val supersetId: String = "",
    val useRepRange: Boolean = false,
    val sets: List<RoutineSet> = emptyList(),
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId.take(100),
        "exerciseName" to exerciseName.take(80),
        "muscleGroup" to muscleGroup.take(40),
        "equipment" to equipment.take(40),
        "notes" to notes.take(300),
        "restSeconds" to restSeconds.coerceIn(0L, 600L),
        "supersetId" to supersetId.take(16),
        "useRepRange" to useRepRange,
        "sets" to sets.take(30).map { it.toMap() },
    )
}

@Keep
@IgnoreExtraProperties
data class Routine(
    @DocumentId val id: String = "",
    val userId: String = "",
    val folderId: String = "",
    val title: String = "",
    val notes: String = "",
    val dayTag: String = "",
    val sortOrder: Long = 0L,
    val exercises: List<RoutineExercise> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LoggedSet(
    val setType: String = SetType.NORMAL.name,
    val weightKg: Double = 0.0,
    val reps: Long = 0L,
    val rpe: Double = 0.0,
    val completed: Boolean = false,
    val prWeight: Boolean = false,
    val prVolume: Boolean = false,
    val prOneRm: Boolean = false,
) {
    val setTypeEnum: SetType get() = SetType.fromRaw(setType)
    val anyPr: Boolean get() = prWeight || prVolume || prOneRm

    fun toMap(): Map<String, Any> = mapOf(
        "setType" to setTypeEnum.name,
        "weightKg" to weightKg.coerceIn(0.0, 2000.0),
        "reps" to reps.coerceIn(0L, 1000L),
        "rpe" to rpe.coerceIn(0.0, 10.0),
        "completed" to completed,
        "prWeight" to prWeight,
        "prVolume" to prVolume,
        "prOneRm" to prOneRm,
    )
}

@Keep
@IgnoreExtraProperties
data class LoggedExercise(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = "Chest",
    val equipment: String = "Barbell",
    val notes: String = "",
    val supersetId: String = "",
    val sets: List<LoggedSet> = emptyList(),
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId.take(100),
        "exerciseName" to exerciseName.take(80),
        "muscleGroup" to muscleGroup.take(40),
        "equipment" to equipment.take(40),
        "notes" to notes.take(300),
        "supersetId" to supersetId.take(16),
        "sets" to sets.take(30).map { it.toMap() },
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val routineId: String = "",
    val notes: String = "",
    val startedAtEpochMs: Long = 0L,
    val durationSeconds: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Long = 0L,
    val totalReps: Long = 0L,
    val prCount: Long = 0L,
    val muscleGroups: List<String> = emptyList(),
    val exercises: List<LoggedExercise> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomExercise(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val muscleGroup: String = "Chest",
    val secondaryMuscles: List<String> = emptyList(),
    val equipment: String = "Barbell",
    val exerciseType: String = ExerciseType.WEIGHT_REPS.name,
    val instructions: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BodyMeasurement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recordedAtEpochMs: Long = 0L,
    val bodyWeightKg: Double? = null,
    val bodyFatPercent: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val hipsCm: Double? = null,
    val leftArmCm: Double? = null,
    val rightArmCm: Double? = null,
    val leftThighCm: Double? = null,
    val rightThighCm: Double? = null,
    val shouldersCm: Double? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class ExerciseCatalogItem(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val secondaryMuscles: List<String> = emptyList(),
    val equipment: String,
    val exerciseType: ExerciseType = ExerciseType.WEIGHT_REPS,
    val instructions: String = "",
    val custom: Boolean = false,
)

// In-memory state for live workout logging
data class ActiveSetUi(
    val uid: String,
    val setType: SetType = SetType.NORMAL,
    val weightText: String = "",
    val repsText: String = "",
    val repsMaxText: String = "",
    val rpeText: String = "",
    val completed: Boolean = false,
    val prWeight: Boolean = false,
    val prVolume: Boolean = false,
    val prOneRm: Boolean = false,
)

data class ActiveExerciseUi(
    val uid: String,
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val notes: String = "",
    val restSeconds: Int = 90,
    val supersetId: String = "",
    val useRepRange: Boolean = false,
    val sets: List<ActiveSetUi> = emptyList(),
)

data class RestTimerState(
    val running: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 0,
    val exerciseName: String = "",
)

data class ActiveWorkoutState(
    val title: String = "Evening Workout",
    val routineId: String = "",
    val notes: String = "",
    val startedAtEpochMs: Long = System.currentTimeMillis(),
    val elapsedSeconds: Long = 0L,
    val exercises: List<ActiveExerciseUi> = emptyList(),
    val minimized: Boolean = false,
)
