package com.example.data.repository

import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.ExerciseType
import com.example.data.model.MeasurementUnit
import com.example.data.model.Routine
import com.example.data.model.RoutineFolder
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import kotlinx.coroutines.flow.Flow

interface IronLogDataSource {
    fun observeProfile(userId: String): Flow<UserProfile?>
    fun observeRoutineFolders(userId: String): Flow<List<RoutineFolder>>
    fun observeRoutines(userId: String): Flow<List<Routine>>
    fun observeWorkouts(userId: String): Flow<List<WorkoutLog>>
    fun observeCustomExercises(userId: String): Flow<List<CustomExercise>>
    fun observeMeasurements(userId: String): Flow<List<BodyMeasurement>>

    suspend fun refreshAuthToken(userId: String): Result<Unit> = Result.success(Unit)
    suspend fun ensureProfileAndSeedSixDaySplit(userId: String, googleDisplayName: String?): Result<Unit>
    suspend fun installSixDayPplTemplate(userId: String): Result<Unit>

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        weightUnit: WeightUnit? = null,
        measurementUnit: MeasurementUnit? = null,
        defaultRestSeconds: Int? = null,
        rpeEnabled: Boolean? = null,
    ): Result<Unit>

    suspend fun createRoutineFolder(userId: String, name: String, sortOrder: Int): Result<String>
    suspend fun renameRoutineFolder(userId: String, folderId: String, newName: String): Result<Unit>
    suspend fun deleteRoutineFolder(userId: String, folderId: String, routinesInFolder: List<Routine>): Result<Unit>

    suspend fun saveRoutine(userId: String, routine: Routine): Result<String>
    suspend fun deleteRoutine(userId: String, routineId: String): Result<Unit>

    suspend fun saveWorkoutLog(userId: String, workout: WorkoutLog): Result<String>
    suspend fun deleteWorkoutLog(userId: String, workoutId: String): Result<Unit>

    suspend fun createCustomExercise(
        userId: String,
        name: String,
        muscleGroup: String,
        secondaryMuscles: List<String>,
        equipment: String,
        exerciseType: ExerciseType,
        instructions: String,
    ): Result<String>

    suspend fun deleteCustomExercise(userId: String, exerciseId: String): Result<Unit>

    suspend fun addBodyMeasurement(userId: String, measurement: BodyMeasurement): Result<String>
    suspend fun deleteBodyMeasurement(userId: String, measurementId: String): Result<Unit>
}
