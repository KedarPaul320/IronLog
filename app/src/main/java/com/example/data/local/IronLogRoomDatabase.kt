package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.ExerciseType
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.MeasurementUnit
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.RoutineFolder
import com.example.data.model.RoutineSet
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.repository.IronLogDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@Entity(tableName = "local_profile")
data class LocalProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val weightUnit: String,
    val distanceUnit: String,
    val measurementUnit: String,
    val defaultRestSeconds: Long,
    val rpeEnabled: Boolean,
    val seededDefaults: Boolean,
)

@Entity(tableName = "local_routine_folders")
data class LocalFolderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val sortOrder: Long,
)

@Entity(tableName = "local_routines")
data class LocalRoutineEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val folderId: String,
    val title: String,
    val notes: String,
    val dayTag: String,
    val sortOrder: Long,
    val exercisesJson: String,
)

@Entity(tableName = "local_workouts")
data class LocalWorkoutEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val routineId: String,
    val notes: String,
    val startedAtEpochMs: Long,
    val durationSeconds: Long,
    val totalVolumeKg: Double,
    val totalSets: Long,
    val totalReps: Long,
    val prCount: Long,
    val muscleGroupsJson: String,
    val exercisesJson: String,
)

@Entity(tableName = "local_custom_exercises")
data class LocalCustomExerciseEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val muscleGroup: String,
    val secondaryMusclesJson: String,
    val equipment: String,
    val exerciseType: String,
    val instructions: String,
)

@Entity(tableName = "local_measurements")
data class LocalMeasurementEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val recordedAtEpochMs: Long,
    val bodyWeightKg: Double?,
    val bodyFatPercent: Double?,
    val chestCm: Double?,
    val waistCm: Double?,
    val hipsCm: Double?,
    val leftArmCm: Double?,
    val rightArmCm: Double?,
    val leftThighCm: Double?,
    val rightThighCm: Double?,
    val shouldersCm: Double?,
    val notes: String?,
)

@Dao
interface IronLogDao {
    @Query("SELECT * FROM local_profile WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profile WHERE userId = :userId LIMIT 1")
    suspend fun getProfileOnce(userId: String): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: LocalProfileEntity)

    @Query("SELECT * FROM local_routine_folders WHERE userId = :userId ORDER BY sortOrder ASC")
    fun observeFolders(userId: String): Flow<List<LocalFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(entity: LocalFolderEntity)

    @Query("UPDATE local_routine_folders SET name = :newName WHERE id = :folderId AND userId = :userId")
    suspend fun renameFolder(userId: String, folderId: String, newName: String)

    @Query("DELETE FROM local_routine_folders WHERE id = :folderId AND userId = :userId")
    suspend fun deleteFolder(userId: String, folderId: String)

    @Query("UPDATE local_routines SET folderId = '' WHERE folderId = :folderId AND userId = :userId")
    suspend fun clearFolderOnRoutines(userId: String, folderId: String)

    @Query("SELECT * FROM local_routines WHERE userId = :userId ORDER BY sortOrder ASC")
    fun observeRoutines(userId: String): Flow<List<LocalRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(entity: LocalRoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutines(entities: List<LocalRoutineEntity>)

    @Query("DELETE FROM local_routines WHERE id = :routineId AND userId = :userId")
    suspend fun deleteRoutine(userId: String, routineId: String)

    @Query("SELECT * FROM local_workouts WHERE userId = :userId ORDER BY startedAtEpochMs DESC")
    fun observeWorkouts(userId: String): Flow<List<LocalWorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(entity: LocalWorkoutEntity)

    @Query("DELETE FROM local_workouts WHERE id = :workoutId AND userId = :userId")
    suspend fun deleteWorkout(userId: String, workoutId: String)

    @Query("SELECT * FROM local_custom_exercises WHERE userId = :userId ORDER BY LOWER(name) ASC")
    fun observeCustomExercises(userId: String): Flow<List<LocalCustomExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomExercise(entity: LocalCustomExerciseEntity)

    @Query("DELETE FROM local_custom_exercises WHERE id = :exerciseId AND userId = :userId")
    suspend fun deleteCustomExercise(userId: String, exerciseId: String)

    @Query("SELECT * FROM local_measurements WHERE userId = :userId ORDER BY recordedAtEpochMs DESC")
    fun observeMeasurements(userId: String): Flow<List<LocalMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(entity: LocalMeasurementEntity)

    @Query("DELETE FROM local_measurements WHERE id = :measurementId AND userId = :userId")
    suspend fun deleteMeasurement(userId: String, measurementId: String)
}

@Database(
    entities = [
        LocalProfileEntity::class,
        LocalFolderEntity::class,
        LocalRoutineEntity::class,
        LocalWorkoutEntity::class,
        LocalCustomExerciseEntity::class,
        LocalMeasurementEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class IronLogDatabase : RoomDatabase() {
    abstract fun dao(): IronLogDao

    companion object {
        @Volatile
        private var INSTANCE: IronLogDatabase? = null

        fun getInstance(context: Context): IronLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IronLogDatabase::class.java,
                    "ironlog_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class LocalRoomIronLogRepository(
    private val dao: IronLogDao,
) : IronLogDataSource {

    constructor(context: Context) : this(IronLogDatabase.getInstance(context).dao())

    override fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId).map { entity ->
            entity?.let {
                UserProfile(
                    id = it.userId,
                    userId = it.userId,
                    displayName = it.displayName,
                    weightUnit = it.weightUnit,
                    distanceUnit = it.distanceUnit,
                    measurementUnit = it.measurementUnit,
                    defaultRestSeconds = it.defaultRestSeconds,
                    rpeEnabled = it.rpeEnabled,
                    seededDefaults = it.seededDefaults,
                )
            }
        }

    override fun observeRoutineFolders(userId: String): Flow<List<RoutineFolder>> =
        dao.observeFolders(userId).map { list ->
            list.map {
                RoutineFolder(
                    id = it.id,
                    userId = it.userId,
                    name = it.name,
                    sortOrder = it.sortOrder,
                )
            }
        }

    override fun observeRoutines(userId: String): Flow<List<Routine>> =
        dao.observeRoutines(userId).map { list ->
            list.map {
                Routine(
                    id = it.id,
                    userId = it.userId,
                    folderId = it.folderId,
                    title = it.title,
                    notes = it.notes,
                    dayTag = it.dayTag,
                    sortOrder = it.sortOrder,
                    exercises = decodeRoutineExercises(it.exercisesJson),
                )
            }
        }

    override fun observeWorkouts(userId: String): Flow<List<WorkoutLog>> =
        dao.observeWorkouts(userId).map { list ->
            list.map {
                WorkoutLog(
                    id = it.id,
                    userId = it.userId,
                    title = it.title,
                    routineId = it.routineId,
                    notes = it.notes,
                    startedAtEpochMs = it.startedAtEpochMs,
                    durationSeconds = it.durationSeconds,
                    totalVolumeKg = it.totalVolumeKg,
                    totalSets = it.totalSets,
                    totalReps = it.totalReps,
                    prCount = it.prCount,
                    muscleGroups = decodeStringList(it.muscleGroupsJson),
                    exercises = decodeLoggedExercises(it.exercisesJson),
                )
            }
        }

    override fun observeCustomExercises(userId: String): Flow<List<CustomExercise>> =
        dao.observeCustomExercises(userId).map { list ->
            list.map {
                CustomExercise(
                    id = it.id,
                    userId = it.userId,
                    name = it.name,
                    muscleGroup = it.muscleGroup,
                    secondaryMuscles = decodeStringList(it.secondaryMusclesJson),
                    equipment = it.equipment,
                    exerciseType = it.exerciseType,
                    instructions = it.instructions,
                )
            }
        }

    override fun observeMeasurements(userId: String): Flow<List<BodyMeasurement>> =
        dao.observeMeasurements(userId).map { list ->
            list.map {
                BodyMeasurement(
                    id = it.id,
                    userId = it.userId,
                    recordedAtEpochMs = it.recordedAtEpochMs,
                    bodyWeightKg = it.bodyWeightKg,
                    bodyFatPercent = it.bodyFatPercent,
                    chestCm = it.chestCm,
                    waistCm = it.waistCm,
                    hipsCm = it.hipsCm,
                    leftArmCm = it.leftArmCm,
                    rightArmCm = it.rightArmCm,
                    leftThighCm = it.leftThighCm,
                    rightThighCm = it.rightThighCm,
                    shouldersCm = it.shouldersCm,
                    notes = it.notes,
                )
            }
        }

    override suspend fun ensureProfileAndSeedSixDaySplit(
        userId: String,
        googleDisplayName: String?,
    ): Result<Unit> = runCatchingSafe {
        val existing = dao.getProfileOnce(userId)
        if (existing == null) {
            val safeName = (googleDisplayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Athlete").take(60)
            dao.upsertProfile(
                LocalProfileEntity(
                    userId = userId,
                    displayName = safeName,
                    weightUnit = WeightUnit.KG.name,
                    distanceUnit = "KM",
                    measurementUnit = MeasurementUnit.CM.name,
                    defaultRestSeconds = 90L,
                    rpeEnabled = true,
                    seededDefaults = true,
                )
            )
            val folderId = "folder_6day_ppl"
            dao.upsertFolder(
                LocalFolderEntity(
                    id = folderId,
                    userId = userId,
                    name = "6-Day Push / Pull / Legs",
                    sortOrder = 0L,
                )
            )
            val starterEntities = ExerciseCatalog.buildDefaultSixDayPplRoutines(userId, folderId)
                .mapIndexed { idx, r ->
                    LocalRoutineEntity(
                        id = "starter_ppl_day_${idx + 1}",
                        userId = userId,
                        folderId = r.folderId,
                        title = r.title,
                        notes = r.notes,
                        dayTag = r.dayTag,
                        sortOrder = r.sortOrder,
                        exercisesJson = encodeRoutineExercises(r.exercises),
                    )
                }
            dao.upsertRoutines(starterEntities)
        }
    }

    override suspend fun installSixDayPplTemplate(userId: String): Result<Unit> = runCatchingSafe {
        val folderId = "folder_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        dao.upsertFolder(
            LocalFolderEntity(
                id = folderId,
                userId = userId,
                name = "6-Day Push / Pull / Legs",
                sortOrder = 0L,
            )
        )
        val entities = ExerciseCatalog.buildDefaultSixDayPplRoutines(userId, folderId).map { r ->
            LocalRoutineEntity(
                id = "rtn_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                userId = userId,
                folderId = folderId,
                title = r.title,
                notes = r.notes,
                dayTag = r.dayTag,
                sortOrder = r.sortOrder,
                exercisesJson = encodeRoutineExercises(r.exercises),
            )
        }
        dao.upsertRoutines(entities)
    }

    override suspend fun updateProfilePreferences(
        userId: String,
        displayName: String?,
        weightUnit: WeightUnit?,
        measurementUnit: MeasurementUnit?,
        defaultRestSeconds: Int?,
        rpeEnabled: Boolean?,
    ): Result<Unit> = runCatchingSafe {
        val current = dao.getProfileOnce(userId) ?: LocalProfileEntity(
            userId = userId,
            displayName = "Athlete",
            weightUnit = WeightUnit.KG.name,
            distanceUnit = "KM",
            measurementUnit = MeasurementUnit.CM.name,
            defaultRestSeconds = 90L,
            rpeEnabled = true,
            seededDefaults = true,
        )
        dao.upsertProfile(
            current.copy(
                displayName = displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(60) ?: current.displayName,
                weightUnit = weightUnit?.name ?: current.weightUnit,
                measurementUnit = measurementUnit?.name ?: current.measurementUnit,
                defaultRestSeconds = defaultRestSeconds?.coerceIn(15, 600)?.toLong() ?: current.defaultRestSeconds,
                rpeEnabled = rpeEnabled ?: current.rpeEnabled,
            )
        )
    }

    override suspend fun createRoutineFolder(userId: String, name: String, sortOrder: Int): Result<String> =
        runCatchingSafe {
            val clean = name.trim().take(60)
            require(clean.isNotEmpty()) { "Folder name cannot be empty" }
            val id = "fld_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            dao.upsertFolder(LocalFolderEntity(id, userId, clean, sortOrder.coerceIn(0, 1000).toLong()))
            id
        }

    override suspend fun renameRoutineFolder(userId: String, folderId: String, newName: String): Result<Unit> =
        runCatchingSafe {
            val clean = newName.trim().take(60)
            require(clean.isNotEmpty())
            dao.renameFolder(userId, folderId, clean)
        }

    override suspend fun deleteRoutineFolder(
        userId: String,
        folderId: String,
        routinesInFolder: List<Routine>,
    ): Result<Unit> = runCatchingSafe {
        dao.clearFolderOnRoutines(userId, folderId)
        dao.deleteFolder(userId, folderId)
    }

    override suspend fun saveRoutine(userId: String, routine: Routine): Result<String> = runCatchingSafe {
        val cleanTitle = routine.title.trim().take(80)
        require(cleanTitle.isNotEmpty()) { "Routine title cannot be empty" }
        val id = routine.id.ifBlank { "rtn_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        dao.upsertRoutine(
            LocalRoutineEntity(
                id = id,
                userId = userId,
                folderId = routine.folderId.take(128),
                title = cleanTitle,
                notes = routine.notes.trim().take(500),
                dayTag = routine.dayTag.trim().take(24),
                sortOrder = routine.sortOrder.coerceIn(0L, 1000L),
                exercisesJson = encodeRoutineExercises(routine.exercises.take(40)),
            )
        )
        id
    }

    override suspend fun deleteRoutine(userId: String, routineId: String): Result<Unit> = runCatchingSafe {
        dao.deleteRoutine(userId, routineId)
    }

    override suspend fun saveWorkoutLog(userId: String, workout: WorkoutLog): Result<String> = runCatchingSafe {
        val id = workout.id.ifBlank { "wk_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        dao.upsertWorkout(
            LocalWorkoutEntity(
                id = id,
                userId = userId,
                title = workout.title.trim().ifEmpty { "Workout" }.take(80),
                routineId = workout.routineId.take(128),
                notes = workout.notes.trim().take(1000),
                startedAtEpochMs = workout.startedAtEpochMs.coerceAtLeast(0L),
                durationSeconds = workout.durationSeconds.coerceIn(0L, 86400L),
                totalVolumeKg = workout.totalVolumeKg.coerceIn(0.0, 10000000.0),
                totalSets = workout.totalSets.coerceIn(0L, 500L),
                totalReps = workout.totalReps.coerceIn(0L, 10000L),
                prCount = workout.prCount.coerceIn(0L, 100L),
                muscleGroupsJson = encodeStringList(workout.muscleGroups.distinct().take(20)),
                exercisesJson = encodeLoggedExercises(workout.exercises.take(40)),
            )
        )
        id
    }

    override suspend fun deleteWorkoutLog(userId: String, workoutId: String): Result<Unit> = runCatchingSafe {
        dao.deleteWorkout(userId, workoutId)
    }

    override suspend fun createCustomExercise(
        userId: String,
        name: String,
        muscleGroup: String,
        secondaryMuscles: List<String>,
        equipment: String,
        exerciseType: ExerciseType,
        instructions: String,
    ): Result<String> = runCatchingSafe {
        val clean = name.trim().take(80)
        require(clean.isNotEmpty()) { "Exercise name cannot be empty" }
        val id = "ex_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        dao.upsertCustomExercise(
            LocalCustomExerciseEntity(
                id = id,
                userId = userId,
                name = clean,
                muscleGroup = muscleGroup.trim().ifEmpty { "Other" }.take(40),
                secondaryMusclesJson = encodeStringList(secondaryMuscles.filter { it.isNotBlank() }.distinct().take(6)),
                equipment = equipment.trim().ifEmpty { "Other" }.take(40),
                exerciseType = exerciseType.name,
                instructions = instructions.trim().take(500),
            )
        )
        id
    }

    override suspend fun deleteCustomExercise(userId: String, exerciseId: String): Result<Unit> =
        runCatchingSafe {
            dao.deleteCustomExercise(userId, exerciseId)
        }

    override suspend fun addBodyMeasurement(userId: String, measurement: BodyMeasurement): Result<String> =
        runCatchingSafe {
            val id = measurement.id.ifBlank { "ms_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
            dao.upsertMeasurement(
                LocalMeasurementEntity(
                    id = id,
                    userId = userId,
                    recordedAtEpochMs = measurement.recordedAtEpochMs.coerceAtLeast(0L),
                    bodyWeightKg = measurement.bodyWeightKg?.coerceIn(0.0, 500.0),
                    bodyFatPercent = measurement.bodyFatPercent?.coerceIn(0.0, 100.0),
                    chestCm = measurement.chestCm?.coerceIn(0.0, 300.0),
                    waistCm = measurement.waistCm?.coerceIn(0.0, 300.0),
                    hipsCm = measurement.hipsCm?.coerceIn(0.0, 300.0),
                    leftArmCm = measurement.leftArmCm?.coerceIn(0.0, 150.0),
                    rightArmCm = measurement.rightArmCm?.coerceIn(0.0, 150.0),
                    leftThighCm = measurement.leftThighCm?.coerceIn(0.0, 150.0),
                    rightThighCm = measurement.rightThighCm?.coerceIn(0.0, 150.0),
                    shouldersCm = measurement.shouldersCm?.coerceIn(0.0, 300.0),
                    notes = measurement.notes?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
                )
            )
            id
        }

    override suspend fun deleteBodyMeasurement(userId: String, measurementId: String): Result<Unit> =
        runCatchingSafe {
            dao.deleteMeasurement(userId, measurementId)
        }

    private inline fun <T> runCatchingSafe(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Deterministic JSON Serialization Helpers ---

    private fun encodeStringList(list: List<String>): String = JSONArray(list).toString()

    private fun decodeStringList(json: String): List<String> = try {
        val arr = JSONArray(json)
        List(arr.length()) { arr.optString(it) }.filter { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyList()
    }

    private fun encodeRoutineExercises(list: List<RoutineExercise>): String {
        val arr = JSONArray()
        list.forEach { ex ->
            val setsArr = JSONArray()
            ex.sets.forEach { s ->
                setsArr.put(
                    JSONObject().apply {
                        put("setType", s.setType)
                        put("targetWeightKg", s.targetWeightKg)
                        put("targetReps", s.targetReps)
                        put("targetRepsMax", s.targetRepsMax)
                        put("targetRpe", s.targetRpe)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("exerciseId", ex.exerciseId)
                    put("exerciseName", ex.exerciseName)
                    put("muscleGroup", ex.muscleGroup)
                    put("equipment", ex.equipment)
                    put("notes", ex.notes)
                    put("restSeconds", ex.restSeconds)
                    put("supersetId", ex.supersetId)
                    put("useRepRange", ex.useRepRange)
                    put("sets", setsArr)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeRoutineExercises(json: String): List<RoutineExercise> = try {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val setsArr = o.optJSONArray("sets") ?: JSONArray()
            val sets = List(setsArr.length()) { j ->
                val s = setsArr.getJSONObject(j)
                RoutineSet(
                    setType = s.optString("setType", "NORMAL"),
                    targetWeightKg = s.optDouble("targetWeightKg", 0.0),
                    targetReps = s.optLong("targetReps", 10L),
                    targetRepsMax = s.optLong("targetRepsMax", 0L),
                    targetRpe = s.optDouble("targetRpe", 0.0),
                )
            }
            RoutineExercise(
                exerciseId = o.optString("exerciseId"),
                exerciseName = o.optString("exerciseName"),
                muscleGroup = o.optString("muscleGroup", "Chest"),
                equipment = o.optString("equipment", "Barbell"),
                notes = o.optString("notes"),
                restSeconds = o.optLong("restSeconds", 90L),
                supersetId = o.optString("supersetId"),
                useRepRange = o.optBoolean("useRepRange", false),
                sets = sets,
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun encodeLoggedExercises(list: List<LoggedExercise>): String {
        val arr = JSONArray()
        list.forEach { ex ->
            val setsArr = JSONArray()
            ex.sets.forEach { s ->
                setsArr.put(
                    JSONObject().apply {
                        put("setType", s.setType)
                        put("weightKg", s.weightKg)
                        put("reps", s.reps)
                        put("rpe", s.rpe)
                        put("completed", s.completed)
                        put("prWeight", s.prWeight)
                        put("prVolume", s.prVolume)
                        put("prOneRm", s.prOneRm)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("exerciseId", ex.exerciseId)
                    put("exerciseName", ex.exerciseName)
                    put("muscleGroup", ex.muscleGroup)
                    put("equipment", ex.equipment)
                    put("notes", ex.notes)
                    put("supersetId", ex.supersetId)
                    put("sets", setsArr)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeLoggedExercises(json: String): List<LoggedExercise> = try {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val setsArr = o.optJSONArray("sets") ?: JSONArray()
            val sets = List(setsArr.length()) { j ->
                val s = setsArr.getJSONObject(j)
                LoggedSet(
                    setType = s.optString("setType", "NORMAL"),
                    weightKg = s.optDouble("weightKg", 0.0),
                    reps = s.optLong("reps", 0L),
                    rpe = s.optDouble("rpe", 0.0),
                    completed = s.optBoolean("completed", false),
                    prWeight = s.optBoolean("prWeight", false),
                    prVolume = s.optBoolean("prVolume", false),
                    prOneRm = s.optBoolean("prOneRm", false),
                )
            }
            LoggedExercise(
                exerciseId = o.optString("exerciseId"),
                exerciseName = o.optString("exerciseName"),
                muscleGroup = o.optString("muscleGroup", "Chest"),
                equipment = o.optString("equipment", "Barbell"),
                notes = o.optString("notes"),
                supersetId = o.optString("supersetId"),
                sets = sets,
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}
