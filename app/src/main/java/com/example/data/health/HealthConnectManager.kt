package com.example.data.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Percentage
import com.example.data.model.BodyMeasurement
import com.example.data.model.WorkoutLog
import java.time.Instant
import java.time.ZoneId

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE,
}

/**
 * Official Android Health Connect integration for IronLog.
 * Handles permission state inspection, writing completed workouts & active calories,
 * writing body weight & body fat measurements, and opening Health Connect settings.
 *
 * All SDK calls are safely guarded for API 26+ while keeping project `minSdk = 24`.
 */
object HealthConnectManager {
    private const val TAG = "IronLogHC"
    private const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"

    /** Minimal Health Connect permission set matching `AndroidManifest.xml`. */
    val REQUIRED_PERMISSIONS: Set<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setOf(
                HealthPermission.getReadPermission(ExerciseSessionRecord::class),
                HealthPermission.getWritePermission(ExerciseSessionRecord::class),
                HealthPermission.getWritePermission(ActiveCaloriesBurnedRecord::class),
                HealthPermission.getReadPermission(WeightRecord::class),
                HealthPermission.getWritePermission(WeightRecord::class),
                HealthPermission.getReadPermission(BodyFatRecord::class),
                HealthPermission.getWritePermission(BodyFatRecord::class),
            )
        } else {
            emptySet()
        }

    fun getAvailability(context: Context): HealthConnectAvailability {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return HealthConnectAvailability.UNAVAILABLE
        }
        return when (HealthConnectClient.getSdkStatus(context, HEALTH_CONNECT_PACKAGE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.UNAVAILABLE
        }
    }

    suspend fun getGrantedPermissions(context: Context): Set<String> {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return emptySet()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getGrantedPermissionsApi26(context)
        } else {
            emptySet()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun getGrantedPermissionsApi26(context: Context): Set<String> {
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            client.permissionController.getGrantedPermissions()
        }.getOrElse { e ->
            Log.w(TAG, "Unable to query granted Health Connect permissions", e)
            emptySet()
        }
    }

    /**
     * Writes a completed IronLog workout (and estimated active calories) to Health Connect
     * whenever the user has granted the corresponding write permissions.
     */
    suspend fun syncWorkout(context: Context, workout: WorkoutLog): Boolean {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            syncWorkoutApi26(context, workout)
        } else {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun syncWorkoutApi26(context: Context, workout: WorkoutLog): Boolean {
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val canWriteExercise =
                HealthPermission.getWritePermission(ExerciseSessionRecord::class) in granted
            val canWriteCalories =
                HealthPermission.getWritePermission(ActiveCaloriesBurnedRecord::class) in granted
            if (!canWriteExercise && !canWriteCalories) return false

            val startMs = if (workout.startedAtEpochMs > 0L) {
                workout.startedAtEpochMs
            } else {
                System.currentTimeMillis() - (workout.durationSeconds.coerceAtLeast(60L) * 1000L)
            }
            val durationSec = workout.durationSeconds.coerceAtLeast(60L)
            val startTime = Instant.ofEpochMilli(startMs)
            val endTime = startTime.plusSeconds(durationSec)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startTime)

            val records = mutableListOf<Record>()
            if (canWriteExercise) {
                val isMostlyCardio = workout.muscleGroups.isNotEmpty() &&
                    workout.muscleGroups.all { it.equals("Cardio", ignoreCase = true) }
                val exerciseType = if (isMostlyCardio) {
                    ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT
                } else {
                    ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING
                }
                records.add(
                    ExerciseSessionRecord(
                        startTime = startTime,
                        startZoneOffset = zoneOffset,
                        endTime = endTime,
                        endZoneOffset = zoneOffset,
                        exerciseType = exerciseType,
                        title = workout.title.ifBlank { "IronLog Workout" },
                        notes = workout.notes.ifBlank { null },
                        metadata = Metadata.manualEntry(),
                    ),
                )
            }

            if (canWriteCalories) {
                val minutes = (durationSec / 60.0).coerceAtLeast(1.0)
                val volumeBonusKcal = (workout.totalVolumeKg / 250.0).coerceIn(0.0, 220.0)
                val estimatedKcal = (minutes * 5.2 + volumeBonusKcal).coerceIn(10.0, 2500.0)
                records.add(
                    ActiveCaloriesBurnedRecord(
                        startTime = startTime,
                        startZoneOffset = zoneOffset,
                        endTime = endTime,
                        endZoneOffset = zoneOffset,
                        energy = Energy.kilocalories(estimatedKcal),
                        metadata = Metadata.manualEntry(),
                    ),
                )
            }

            if (records.isNotEmpty()) {
                client.insertRecords(records)
                true
            } else {
                false
            }
        }.onFailure { e ->
            Log.w(TAG, "Failed to sync workout to Health Connect", e)
        }.getOrDefault(false)
    }

    /**
     * Writes logged body weight and body fat % measurements to Health Connect
     * whenever the user has granted the corresponding write permissions.
     */
    suspend fun syncMeasurement(context: Context, measurement: BodyMeasurement): Boolean {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            syncMeasurementApi26(context, measurement)
        } else {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun syncMeasurementApi26(
        context: Context,
        measurement: BodyMeasurement,
    ): Boolean {
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val canWriteWeight =
                HealthPermission.getWritePermission(WeightRecord::class) in granted
            val canWriteBodyFat =
                HealthPermission.getWritePermission(BodyFatRecord::class) in granted

            val timeMs = if (measurement.recordedAtEpochMs > 0L) {
                measurement.recordedAtEpochMs
            } else {
                System.currentTimeMillis()
            }
            val instant = Instant.ofEpochMilli(timeMs)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(instant)

            val records = mutableListOf<Record>()
            val weightKg = measurement.bodyWeightKg
            if (canWriteWeight && weightKg != null && weightKg > 0.0) {
                records.add(
                    WeightRecord(
                        time = instant,
                        zoneOffset = zoneOffset,
                        weight = Mass.kilograms(weightKg),
                        metadata = Metadata.manualEntry(),
                    ),
                )
            }

            val bodyFat = measurement.bodyFatPercent
            if (canWriteBodyFat && bodyFat != null && bodyFat in 1.0..80.0) {
                records.add(
                    BodyFatRecord(
                        time = instant,
                        zoneOffset = zoneOffset,
                        percentage = Percentage(bodyFat),
                        metadata = Metadata.manualEntry(),
                    ),
                )
            }

            if (records.isNotEmpty()) {
                client.insertRecords(records)
                true
            } else {
                false
            }
        }.onFailure { e ->
            Log.w(TAG, "Failed to sync measurement to Health Connect", e)
        }.getOrDefault(false)
    }

    fun openHealthConnectSettings(context: Context) {
        runCatching {
            val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS
            } else {
                "androidx.health.ACTION_HEALTH_CONNECT_SETTINGS"
            }
            context.startActivity(Intent(action))
        }.onFailure {
            openPlayStoreForHealthConnect(context)
        }
    }

    fun openPlayStoreForHealthConnect(context: Context) {
        runCatching {
            val uri = Uri.parse("market://details?id=$HEALTH_CONNECT_PACKAGE&url=healthconnect%3A%2F%2Fonboarding")
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.android.vending")
                    putExtra("overlay", true)
                    putExtra("callerId", context.packageName)
                },
            )
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$HEALTH_CONNECT_PACKAGE"),
                    ),
                )
            }
        }
    }
}
