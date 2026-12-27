package com.example.data.repository

import android.content.Context
import com.example.data.catalog.ExerciseCatalog
import com.example.data.firebase.OperationType
import com.example.data.firebase.getFirebaseStringOrNull
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.ExerciseType
import com.example.data.model.MeasurementUnit
import com.example.data.model.Routine
import com.example.data.model.RoutineFolder
import com.example.data.model.UserProfile
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IronLogRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) : IronLogDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            getFirebaseStringOrNull(context.applicationContext, "firestore_database_id") ?: "(default)"
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        }
        return uid
    }

    private suspend fun awaitUserToken(
        expectedUserId: String,
        forceRefresh: Boolean = false,
    ): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(user.uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        runCatching { user.getIdToken(forceRefresh).await() }
        return user.uid
    }

    override suspend fun refreshAuthToken(userId: String): Result<Unit> = try {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not signed in."))
        check(user.uid == userId) { "Signed-in user changed; refusing cross-user operation." }
        user.getIdToken(true).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    override fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        awaitUserToken(userId)
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    override fun observeRoutineFolders(userId: String): Flow<List<RoutineFolder>> = flow {
        awaitUserToken(userId)
        val path = "users/$userId/routineFolders"
        emitAll(
            userDoc(userId).collection("routineFolders")
                .orderBy("sortOrder", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RoutineFolder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeRoutines(userId: String): Flow<List<Routine>> = flow {
        awaitUserToken(userId)
        val path = "users/$userId/routines"
        emitAll(
            userDoc(userId).collection("routines")
                .orderBy("sortOrder", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Routine::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeWorkouts(userId: String): Flow<List<WorkoutLog>> = flow {
        awaitUserToken(userId)
        val path = "users/$userId/workouts"
        emitAll(
            userDoc(userId).collection("workouts")
                .orderBy("startedAtEpochMs", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeCustomExercises(userId: String): Flow<List<CustomExercise>> = flow {
        awaitUserToken(userId)
        val path = "users/$userId/customExercises"
        emitAll(
            userDoc(userId).collection("customExercises")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomExercise::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeMeasurements(userId: String): Flow<List<BodyMeasurement>> = flow {
        awaitUserToken(userId)
        val path = "users/$userId/measurements"
        emitAll(
            userDoc(userId).collection("measurements")
                .orderBy("recordedAtEpochMs", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BodyMeasurement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun handleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    /**
     * Ensures the user profile exists and seeds the starter 6-Day PPL Split once
     * so users immediately experience unlimited (>4) routines out of the box.
     */
    override suspend fun ensureProfileAndSeedSixDaySplit(userId: String, googleDisplayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = awaitUserToken(userId)
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            val safeName = (googleDisplayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Athlete").take(60)

            if (!snapshot.exists()) {
                val batch = db.batch()
                val folderRef = docRef.collection("routineFolders").document("folder_6day_ppl")
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "weightUnit" to WeightUnit.KG.name,
                        "distanceUnit" to "KM",
                        "measurementUnit" to MeasurementUnit.CM.name,
                        "defaultRestSeconds" to 90L,
                        "rpeEnabled" to true,
                        "seededDefaults" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.set(
                    folderRef,
                    mapOf(
                        "userId" to uid,
                        "name" to "6-Day Push / Pull / Legs",
                        "sortOrder" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                val starters = ExerciseCatalog.buildDefaultSixDayPplRoutines(uid, folderRef.id)
                starters.forEachIndexed { idx, routine ->
                    val rRef = docRef.collection("routines").document("starter_ppl_day_${idx + 1}")
                    batch.set(rRef, routineToCreateMap(uid, routine))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun installSixDayPplTemplate(userId: String): Result<Unit> {
        val path = "users/$userId/routines"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            val batch = db.batch()
            val folderRef = docRef.collection("routineFolders").document()
            batch.set(
                folderRef,
                mapOf(
                    "userId" to uid,
                    "name" to "6-Day Push / Pull / Legs",
                    "sortOrder" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            ExerciseCatalog.buildDefaultSixDayPplRoutines(uid, folderRef.id).forEach { routine ->
                val rRef = docRef.collection("routines").document()
                batch.set(rRef, routineToCreateMap(uid, routine))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateProfilePreferences(
        userId: String,
        displayName: String?,
        weightUnit: WeightUnit?,
        measurementUnit: MeasurementUnit?,
        defaultRestSeconds: Int?,
        rpeEnabled: Boolean?,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(60) }
            weightUnit?.let { updates["weightUnit"] = it.name }
            measurementUnit?.let { updates["measurementUnit"] = it.name }
            defaultRestSeconds?.let { updates["defaultRestSeconds"] = it.coerceIn(15, 600).toLong() }
            rpeEnabled?.let { updates["rpeEnabled"] = it }

            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun createRoutineFolder(userId: String, name: String, sortOrder: Int): Result<String> {
        var path = "users/$userId/routineFolders"
        return try {
            val uid = requireUserId(userId)
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Folder name cannot be empty" }
            val ref = userDoc(uid).collection("routineFolders").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "sortOrder" to sortOrder.coerceIn(0, 1000).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun renameRoutineFolder(userId: String, folderId: String, newName: String): Result<Unit> {
        val path = "users/$userId/routineFolders/$folderId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = newName.trim().take(60)
            require(folderId.isNotBlank() && cleanName.isNotEmpty()) { "Invalid folder rename" }
            userDoc(uid).collection("routineFolders").document(folderId).update(
                mapOf(
                    "name" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteRoutineFolder(userId: String, folderId: String, routinesInFolder: List<Routine>): Result<Unit> {
        val path = "users/$userId/routineFolders/$folderId"
        return try {
            val uid = requireUserId(userId)
            require(folderId.isNotBlank())
            val batch = db.batch()
            routinesInFolder.forEach { routine ->
                if (routine.id.isNotBlank()) {
                    batch.update(
                        userDoc(uid).collection("routines").document(routine.id),
                        mapOf(
                            "folderId" to "",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            batch.delete(userDoc(uid).collection("routineFolders").document(folderId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveRoutine(userId: String, routine: Routine): Result<String> {
        var path = "users/$userId/routines"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = routine.title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Routine title cannot be empty" }
            val safeRoutine = routine.copy(
                title = cleanTitle,
                notes = routine.notes.trim().take(500),
                dayTag = routine.dayTag.trim().take(24),
                folderId = routine.folderId.take(128),
                sortOrder = routine.sortOrder.coerceIn(0L, 1000L),
                exercises = routine.exercises.take(40),
            )
            if (routine.id.isBlank()) {
                val ref = userDoc(uid).collection("routines").document()
                path = ref.path
                ref.set(routineToCreateMap(uid, safeRoutine)).await()
                Result.success(ref.id)
            } else {
                val ref = userDoc(uid).collection("routines").document(routine.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "folderId" to safeRoutine.folderId,
                        "title" to safeRoutine.title,
                        "notes" to safeRoutine.notes,
                        "dayTag" to safeRoutine.dayTag,
                        "sortOrder" to safeRoutine.sortOrder,
                        "exercises" to safeRoutine.exercises.map { it.toMap() },
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                Result.success(routine.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (routine.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteRoutine(userId: String, routineId: String): Result<Unit> {
        val path = "users/$userId/routines/$routineId"
        return try {
            val uid = requireUserId(userId)
            require(routineId.isNotBlank())
            userDoc(uid).collection("routines").document(routineId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveWorkoutLog(userId: String, workout: WorkoutLog): Result<String> {
        var path = "users/$userId/workouts"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = workout.title.trim().ifEmpty { "Workout" }.take(80)
            val ref = userDoc(uid).collection("workouts").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "routineId" to workout.routineId.take(128),
                "notes" to workout.notes.trim().take(1000),
                "startedAtEpochMs" to workout.startedAtEpochMs.coerceAtLeast(0L),
                "durationSeconds" to workout.durationSeconds.coerceIn(0L, 86400L),
                "totalVolumeKg" to workout.totalVolumeKg.coerceIn(0.0, 10000000.0),
                "totalSets" to workout.totalSets.coerceIn(0L, 500L),
                "totalReps" to workout.totalReps.coerceIn(0L, 10000L),
                "prCount" to workout.prCount.coerceIn(0L, 100L),
                "muscleGroups" to workout.muscleGroups.distinct().take(20),
                "exercises" to workout.exercises.take(40).map { it.toMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteWorkoutLog(userId: String, workoutId: String): Result<Unit> {
        val path = "users/$userId/workouts/$workoutId"
        return try {
            val uid = requireUserId(userId)
            require(workoutId.isNotBlank())
            userDoc(uid).collection("workouts").document(workoutId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun createCustomExercise(
        userId: String,
        name: String,
        muscleGroup: String,
        secondaryMuscles: List<String>,
        equipment: String,
        exerciseType: ExerciseType,
        instructions: String,
    ): Result<String> {
        var path = "users/$userId/customExercises"
        return try {
            val uid = requireUserId(userId)
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Exercise name cannot be empty" }
            val ref = userDoc(uid).collection("customExercises").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "muscleGroup" to muscleGroup.trim().ifEmpty { "Other" }.take(40),
                    "secondaryMuscles" to secondaryMuscles.filter { it.isNotBlank() }.distinct().take(6),
                    "equipment" to equipment.trim().ifEmpty { "Other" }.take(40),
                    "exerciseType" to exerciseType.name,
                    "instructions" to instructions.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteCustomExercise(userId: String, exerciseId: String): Result<Unit> {
        val path = "users/$userId/customExercises/$exerciseId"
        return try {
            val uid = requireUserId(userId)
            require(exerciseId.isNotBlank())
            userDoc(uid).collection("customExercises").document(exerciseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun addBodyMeasurement(userId: String, measurement: BodyMeasurement): Result<String> {
        var path = "users/$userId/measurements"
        return try {
            val uid = requireUserId(userId)
            val ref = userDoc(uid).collection("measurements").document()
            path = ref.path
            val rawMap: Map<String, Any?> = mapOf(
                "userId" to uid,
                "recordedAtEpochMs" to measurement.recordedAtEpochMs.coerceAtLeast(0L),
                "bodyWeightKg" to measurement.bodyWeightKg?.coerceIn(0.0, 500.0),
                "bodyFatPercent" to measurement.bodyFatPercent?.coerceIn(0.0, 100.0),
                "chestCm" to measurement.chestCm?.coerceIn(0.0, 300.0),
                "waistCm" to measurement.waistCm?.coerceIn(0.0, 300.0),
                "hipsCm" to measurement.hipsCm?.coerceIn(0.0, 300.0),
                "leftArmCm" to measurement.leftArmCm?.coerceIn(0.0, 150.0),
                "rightArmCm" to measurement.rightArmCm?.coerceIn(0.0, 150.0),
                "leftThighCm" to measurement.leftThighCm?.coerceIn(0.0, 150.0),
                "rightThighCm" to measurement.rightThighCm?.coerceIn(0.0, 150.0),
                "shouldersCm" to measurement.shouldersCm?.coerceIn(0.0, 300.0),
                "notes" to measurement.notes?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            @Suppress("UNCHECKED_CAST")
            val filtered = rawMap.filterValues { it != null } as Map<String, Any>
            ref.set(filtered).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteBodyMeasurement(userId: String, measurementId: String): Result<Unit> {
        val path = "users/$userId/measurements/$measurementId"
        return try {
            val uid = requireUserId(userId)
            require(measurementId.isNotBlank())
            userDoc(uid).collection("measurements").document(measurementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun routineToCreateMap(uid: String, routine: Routine): Map<String, Any> = mapOf(
        "userId" to uid,
        "folderId" to routine.folderId.take(128),
        "title" to routine.title.take(80),
        "notes" to routine.notes.take(500),
        "dayTag" to routine.dayTag.take(24),
        "sortOrder" to routine.sortOrder.coerceIn(0L, 1000L),
        "exercises" to routine.exercises.take(40).map { it.toMap() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}
