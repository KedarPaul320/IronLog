package com.example.data.catalog

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Verified exercise media metadata resolved from the open-source
 * `hasaneyldrm/exercises-dataset` repository (1,324 exercises, 180×180 color
 * anatomical thumbnails in `images/` and looping demonstration GIFs in `videos/`).
 */
data class ExerciseMediaEntry(
    val id: String,
    val name: String,
    val imageUrl: String,
    val gifUrl: String,
    val equipment: String = "",
    val target: String = "",
    val bodyPart: String = "",
    val englishSteps: List<String> = emptyList(),
)

/**
 * Connects IronLog to `https://github.com/hasaneyldrm/exercises-dataset`
 * (zero API key required, disk-cached for instant repeat launches).
 *
 * Maps any IronLog/Hevy exercise name (including user-created custom exercises)
 * to its static thumbnail URL (`images/`) and looping animated GIF URL (`videos/`).
 * Whenever offline or when no strong match exists, UI components seamlessly fall
 * back to the built-in anatomical Canvas artwork and motion animations.
 */
object ExerciseArtRegistry {
    private const val RAW_BASE_URL =
        "https://raw.githubusercontent.com/hasaneyldrm/exercises-dataset/main/"
    private const val DATASET_URL = "${RAW_BASE_URL}data/exercises.json"
    private const val CACHE_FILE_NAME = "hasaneyldrm_exercises_dataset_v1.json"
    private const val CACHE_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheLoaded = AtomicBoolean(false)
    private val networkFetchInFlight = AtomicBoolean(false)

    /** Maps normalized exercise lookup phrase -> [ExerciseMediaEntry]. */
    private val _mediaIndex = MutableStateFlow<Map<String, ExerciseMediaEntry>>(emptyMap())
    val mediaIndex: StateFlow<Map<String, ExerciseMediaEntry>> = _mediaIndex.asStateFlow()

    /**
     * Maps normalized IronLog/Hevy exercise names to canonical `hasaneyldrm/exercises-dataset`
     * (ExerciseDB-style) candidate names in priority order.
     */
    private val curatedCandidateNames: Map<String, List<String>> = mapOf(
        // Warm up & mobility
        "warm up" to listOf("jumping jack", "arm circles", "high knee against wall"),
        "stretching" to listOf("standing quad stretch", "hamstring stretch", "spine stretch"),

        // Chest
        "bench press (barbell)" to listOf("barbell bench press"),
        "incline bench press (barbell)" to listOf("barbell incline bench press"),
        "bench press (dumbbell)" to listOf("dumbbell bench press"),
        "incline bench press (dumbbell)" to listOf("dumbbell incline bench press"),
        "decline bench press (barbell)" to listOf("barbell decline bench press"),
        "bench press (smith machine)" to listOf("smith bench press"),
        "incline chest press (machine)" to listOf("lever incline chest press", "smith incline bench press"),
        "cable fly crossovers" to listOf("cable standing fly", "cable middle fly", "cable crossover"),
        "low cable fly crossovers" to listOf("cable low fly", "cable incline fly"),
        "butterfly (pec deck)" to listOf("lever seated fly", "lever pec deck fly"),
        "chest fly (dumbbell)" to listOf("dumbbell fly"),
        "chest dip" to listOf("chest dip", "weighted chest dip"),
        "push up" to listOf("push-up", "push up"),
        "chest press (machine)" to listOf("lever chest press"),
        "floor press (barbell)" to listOf("barbell floor press", "barbell bench press"),

        // Back
        "deadlift (barbell)" to listOf("barbell deadlift"),
        "pull up" to listOf("pull-up", "pull up"),
        "chin up" to listOf("chin-up", "chin up"),
        "lat pulldown (cable)" to listOf("cable lat pulldown full range of motion", "cable pulldown", "cable wide-grip lat pulldown"),
        "lat pulldown - close grip (cable)" to listOf("cable close grip lat pulldown", "cable pulldown (pro lat bar)"),
        "bent over row (barbell)" to listOf("barbell bent over row"),
        "pendlay row (barbell)" to listOf("barbell pendlay row", "barbell bent over row"),
        "seated cable row - v grip (cable)" to listOf("cable seated row"),
        "dumbbell row" to listOf("dumbbell bent over row", "dumbbell one arm bent-over row"),
        "t-bar row" to listOf("lever t bar row", "lever bent over row", "barbell t-bar row"),
        "iso-lateral row (machine)" to listOf("lever seated row", "lever alternating narrow grip seated row"),
        "straight arm lat pulldown (cable)" to listOf("cable straight arm pulldown"),
        "shrug (dumbbell)" to listOf("dumbbell shrug"),
        "shrug (barbell)" to listOf("barbell shrug"),
        "back extension (hyperextension)" to listOf("hyperextension", "back extension"),
        "face pull" to listOf("cable face pull", "cable rear delt row (with rope)"),

        // Shoulders
        "overhead press (barbell)" to listOf("barbell standing military press", "barbell seated overhead press", "barbell overhead press"),
        "shoulder press (dumbbell)" to listOf("dumbbell seated shoulder press", "dumbbell standing overhead press"),
        "seated shoulder press (machine)" to listOf("lever shoulder press", "smith shoulder press"),
        "arnold press (dumbbell)" to listOf("dumbbell arnold press"),
        "lateral raise (dumbbell)" to listOf("dumbbell lateral raise"),
        "lateral raise (cable)" to listOf("cable lateral raise", "cable one arm lateral raise"),
        "rear delt reverse fly (machine)" to listOf("lever seated reverse fly", "lever reverse fly"),
        "rear delt reverse fly (cable)" to listOf("cable rear delt fly", "cable seated rear lateral raise"),
        "front raise (dumbbell)" to listOf("dumbbell front raise"),
        "upright row (cable)" to listOf("cable upright row"),

        // Biceps
        "bicep curl (barbell)" to listOf("barbell curl"),
        "ez bar biceps curl" to listOf("ez barbell curl"),
        "bicep curl (dumbbell)" to listOf("dumbbell biceps curl", "dumbbell alternating biceps curl"),
        "hammer curl (dumbbell)" to listOf("dumbbell hammer curl"),
        "seated incline curl (dumbbell)" to listOf("dumbbell incline biceps curl", "dumbbell incline curl"),
        "preacher curl (machine)" to listOf("lever preacher curl"),
        "preacher curl (barbell)" to listOf("ez barbell preacher curl", "barbell preacher curl"),
        "concentration curl" to listOf("dumbbell concentration curl"),
        "spider curl (dumbbell)" to listOf("dumbbell spider curl", "ez barbell spider curl"),
        "bicep curl (cable)" to listOf("cable curl", "cable standing curl"),
        "zottman curl (dumbbell)" to listOf("dumbbell zottman curl"),

        // Triceps
        "triceps rope pushdown" to listOf("cable triceps pushdown (v-bar)", "cable pushdown (with rope attachment)", "cable pushdown"),
        "triceps pushdown" to listOf("cable pushdown", "cable triceps pushdown (v-bar)"),
        "overhead triceps extension (cable)" to listOf("cable overhead triceps extension (rope attachment)", "cable high pulley overhead tricep extension"),
        "skullcrusher (barbell)" to listOf("ez barbell lying triceps extension", "barbell lying triceps extension skull crusher", "barbell lying triceps extension"),
        "skullcrusher (dumbbell)" to listOf("dumbbell lying triceps extension", "dumbbell lying elbow press"),
        "bench press - close grip (barbell)" to listOf("barbell close-grip bench press"),
        "seated dip machine" to listOf("lever seated dip", "lever triceps dip"),
        "triceps dip" to listOf("triceps dip", "weighted triceps dip"),
        "single arm triceps pushdown (cable)" to listOf("cable one arm tricep pushdown", "cable one arm triceps pushdown"),
        "triceps kickback (cable)" to listOf("cable kickback", "cable one arm kickback"),

        // Quads
        "squat (barbell)" to listOf("barbell full squat", "barbell squat"),
        "front squat (barbell)" to listOf("barbell front squat"),
        "squat (smith machine)" to listOf("smith squat", "smith chair squat"),
        "leg press (machine)" to listOf("sled 45° leg press", "sled 45 leg press", "lever leg press"),
        "hack squat (machine)" to listOf("sled hack squat", "lever hack squat"),
        "pendulum squat (machine)" to listOf("sled hack squat", "lever squat"),
        "bulgarian split squat (dumbbell)" to listOf("dumbbell single leg split squat", "dumbbell bulgarian split squat"),
        "leg extension (machine)" to listOf("lever leg extension"),
        "walking lunge (dumbbell)" to listOf("dumbbell walking lunge", "dumbbell lunge"),
        "reverse lunge (dumbbell)" to listOf("dumbbell reverse lunge", "dumbbell rear lunge"),
        "goblet squat (kettlebell)" to listOf("kettlebell goblet squat", "dumbbell goblet squat"),
        "sissy squat (weighted)" to listOf("sissy squat", "weighted sissy squat"),
        "zercher squat" to listOf("barbell zercher squat", "barbell front squat"),

        // Hamstrings
        "romanian deadlift (barbell)" to listOf("barbell romanian deadlift"),
        "romanian deadlift (dumbbell)" to listOf("dumbbell romanian deadlift"),
        "lying leg curl (machine)" to listOf("lever lying leg curl"),
        "seated leg curl (machine)" to listOf("lever seated leg curl"),
        "nordic hamstrings curls" to listOf("glute ham raise", "nordic hamstring curl"),
        "good morning (barbell)" to listOf("barbell good morning"),

        // Glutes
        "hip thrust (barbell)" to listOf("barbell glute bridge", "barbell hip thrust"),
        "glute bridge (barbell)" to listOf("barbell glute bridge"),
        "glute kickback (cable)" to listOf("cable standing hip extension", "cable glute kickback"),
        "hip abduction (machine)" to listOf("lever seated hip abduction"),
        "hip adduction (machine)" to listOf("lever seated hip adduction"),
        "sumo deadlift (barbell)" to listOf("barbell sumo deadlift"),

        // Calves
        "standing calf raise (machine)" to listOf("lever standing calf raise"),
        "standing calf raise (barbell)" to listOf("barbell standing calf raise"),
        "seated calf raise" to listOf("lever seated calf raise"),
        "calf press (machine)" to listOf("sled calf press on leg press"),

        // Core
        "hanging leg raise" to listOf("hanging leg raise", "hanging straight leg raise"),
        "cable crunch" to listOf("cable kneeling crunch"),
        "ab wheel" to listOf("wheel rollout", "standing wheel rollerout"),
        "plank" to listOf("front plank with twist", "plank", "weighted front plank"),
        "side plank" to listOf("side plank", "bodyweight side plank"),
        "cable core pallof press" to listOf("cable twist", "cable seated twist"),
        "russian twist (weighted)" to listOf("russian twist", "weighted russian twist"),
        "bicycle crunch" to listOf("elbow to knee", "bicycle crunch"),
        "dead bug" to listOf("dead bug"),
        "v up" to listOf("jackknife sit-up", "v-up"),

        // Forearms
        "seated wrist curl (barbell)" to listOf("barbell palms up wrist curl over a bench", "barbell wrist curl"),
        "reverse curl (barbell)" to listOf("barbell reverse curl"),
        "farmers walk" to listOf("farmers walk", "dumbbell farmers walk"),

        // Full body & cardio
        "kettlebell swing" to listOf("kettlebell two arm swing", "kettlebell swing"),
        "clean and press" to listOf("barbell clean and press"),
        "burpee" to listOf("burpee"),
        "battle ropes" to listOf("battling ropes", "battle ropes"),
        "rowing machine" to listOf("rowing", "row"),
        "treadmill" to listOf("run", "walk elliptical cross trainer", "walking on incline treadmill"),
        "stair machine (floors)" to listOf("stair mill", "walking on stepmill"),
        "jump rope" to listOf("jump rope"),
    )

    /**
     * Loads the cached dataset immediately if present and refreshes from GitHub
     * in the background when missing or stale. Safe to invoke from any composable.
     */
    fun ensureLoaded(context: Context? = null) {
        val appContext = context?.applicationContext
        val cacheFile = appContext?.cacheDir?.let { File(it, CACHE_FILE_NAME) }

        if (cacheFile != null && cacheLoaded.compareAndSet(false, true)) {
            scope.launch {
                val cachedEntries = runCatching {
                    if (cacheFile.exists() && cacheFile.length() > 128L) {
                        parseDataset(cacheFile.readText())
                    } else {
                        emptyMap()
                    }
                }.getOrDefault(emptyMap())

                if (cachedEntries.isNotEmpty() && _mediaIndex.value.isEmpty()) {
                    _mediaIndex.value = cachedEntries
                }

                val isFresh = cacheFile.exists() &&
                    (System.currentTimeMillis() - cacheFile.lastModified()) < CACHE_MAX_AGE_MS &&
                    cachedEntries.isNotEmpty()
                if (!isFresh) {
                    refreshFromNetwork(cacheFile)
                }
            }
            return
        }

        if (_mediaIndex.value.isEmpty()) {
            refreshFromNetwork(cacheFile)
        }
    }

    private fun refreshFromNetwork(cacheFile: File?) {
        if (!networkFetchInFlight.compareAndSet(false, true)) return
        scope.launch {
            try {
                val connection = (URL(DATASET_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    if (connection.responseCode in 200..299) {
                        val raw = connection.inputStream.bufferedReader().use { it.readText() }
                        val parsed = parseDataset(raw)
                        if (parsed.isNotEmpty()) {
                            _mediaIndex.value = parsed
                            if (cacheFile != null) {
                                runCatching { cacheFile.writeText(raw) }
                            }
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            } catch (_: Throwable) {
                // Keep cached index or built-in Canvas fallback silently when offline.
            } finally {
                networkFetchInFlight.set(false)
            }
        }
    }

    /**
     * Resolves the best matching [ExerciseMediaEntry] for [exerciseName].
     */
    fun resolveEntry(
        exerciseName: String,
        index: Map<String, ExerciseMediaEntry>,
    ): ExerciseMediaEntry? {
        if (exerciseName.isBlank() || index.isEmpty()) return null

        val lowerFull = exerciseName.trim().lowercase()

        // 1. Curated IronLog/Hevy -> hasaneyldrm/exercises-dataset canonical name match
        curatedCandidateNames[lowerFull]?.forEach { candidate ->
            index[normalize(candidate)]?.let { return it }
        }

        // 2. Direct normalized exact match
        val normalizedFull = normalize(exerciseName)
        index[normalizedFull]?.let { return it }

        // 3. Re-ordered parenthetical equipment form (e.g. "Bench Press (Barbell)" -> "barbell bench press")
        val parenMatch = Regex("""^(.*?)\s*\(([^)]+)\)\s*$""").find(exerciseName.trim())
        val baseNormalized = parenMatch?.let { normalize(it.groupValues[1]) } ?: normalizedFull
        val equipNormalized = parenMatch?.let { normalizeEquipment(it.groupValues[2]) } ?: ""

        if (parenMatch != null) {
            if (equipNormalized.isNotEmpty()) {
                index["$equipNormalized $baseNormalized"]?.let { return it }
                index["$baseNormalized $equipNormalized"]?.let { return it }
                // Handle dataset "lever" naming for machine exercises
                if (equipNormalized == "machine") {
                    index["lever $baseNormalized"]?.let { return it }
                    index["sled $baseNormalized"]?.let { return it }
                }
            }
            index[baseNormalized]?.let { return it }
        }

        // 4. Curated candidate substring fallback (handles slight naming drift across dataset updates)
        curatedCandidateNames[lowerFull]?.forEach { candidate ->
            val normCand = normalize(candidate)
            val candTokens = normCand.split(' ').filter { it.length > 1 }.toSet()
            if (candTokens.isNotEmpty()) {
                val match = findBestTokenMatch(candTokens, equipNormalized, index, minScore = 0.72)
                if (match != null) return match
            }
        }

        // 5. General high-precision token overlap (supports user-created custom exercises)
        val queryTokens = normalizedFull.split(' ')
            .filter { it.length > 1 && it != "with" && it != "and" && it != "the" && it != "on" }
            .toSet()
        if (queryTokens.size >= 2) {
            return findBestTokenMatch(queryTokens, equipNormalized, index, minScore = 0.68)
        }
        return null
    }

    fun resolveImageUrl(
        exerciseName: String,
        index: Map<String, ExerciseMediaEntry>,
    ): String? = resolveEntry(exerciseName, index)?.imageUrl?.takeIf { it.isNotBlank() }

    fun resolveGifUrl(
        exerciseName: String,
        index: Map<String, ExerciseMediaEntry>,
    ): String? = resolveEntry(exerciseName, index)?.gifUrl?.takeIf { it.isNotBlank() }

    private fun findBestTokenMatch(
        queryTokens: Set<String>,
        requestedEquipment: String,
        index: Map<String, ExerciseMediaEntry>,
        minScore: Double,
    ): ExerciseMediaEntry? {
        var bestEntry: ExerciseMediaEntry? = null
        var bestScore = 0.0
        for ((key, entry) in index) {
            val keyTokens = key.split(' ').filter { it.length > 1 }.toSet()
            if (keyTokens.isEmpty()) continue
            val overlap = queryTokens.intersect(keyTokens).size
            if (overlap == 0) continue

            var score = (2.0 * overlap) / (queryTokens.size + keyTokens.size)
            if (requestedEquipment.isNotEmpty()) {
                val entryEquip = normalizeEquipment(entry.equipment)
                if (entryEquip == requestedEquipment) {
                    score += 0.08
                } else if (entryEquip.isNotEmpty()) {
                    score -= 0.08
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestEntry = entry
            }
        }
        return if (bestEntry != null && bestScore >= minScore) bestEntry else null
    }

    private fun parseDataset(raw: String): Map<String, ExerciseMediaEntry> {
        val trimmed = raw.trim()
        val arr = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                root.optJSONArray("exercises") ?: root.optJSONArray("data") ?: return emptyMap()
            }
            else -> return emptyMap()
        }

        val result = LinkedHashMap<String, ExerciseMediaEntry>(arr.length() + 64)
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            if (name.isBlank()) continue

            val rawImage = obj.optString("image")
                .ifBlank { obj.optString("image_url") }
                .ifBlank { obj.optString("thumbnail") }
                .trim()
            val rawGif = obj.optString("gif_url")
                .ifBlank { obj.optString("gifUrl") }
                .ifBlank { obj.optString("video") }
                .ifBlank { obj.optString("video_url") }
                .trim()

            val imageUrl = resolveAssetUrl(rawImage, defaultDir = "images")
            val gifUrl = resolveAssetUrl(rawGif, defaultDir = "videos")
            if (imageUrl.isBlank() && gifUrl.isBlank()) continue

            val entry = ExerciseMediaEntry(
                id = id,
                name = name,
                imageUrl = imageUrl,
                gifUrl = gifUrl,
                equipment = obj.optString("equipment").trim(),
                target = obj.optString("target").trim(),
                bodyPart = obj.optString("body_part").ifBlank { obj.optString("bodyPart") }.trim(),
                englishSteps = parseEnglishSteps(obj),
            )

            val normName = normalize(name)
            if (normName.isNotEmpty() && !result.containsKey(normName)) {
                result[normName] = entry
            }
            // Also index without leading equipment when helpful, only if slot is free
            val eqNorm = normalizeEquipment(entry.equipment)
            if (eqNorm.isNotEmpty() && normName.startsWith("$eqNorm ")) {
                val stripped = normName.removePrefix("$eqNorm ").trim()
                if (stripped.isNotEmpty() && !result.containsKey(stripped)) {
                    result[stripped] = entry
                }
            }
        }
        return result
    }

    private fun resolveAssetUrl(rawPath: String, defaultDir: String): String {
        if (rawPath.isBlank()) return ""
        if (rawPath.startsWith("http://", ignoreCase = true) ||
            rawPath.startsWith("https://", ignoreCase = true)
        ) {
            return rawPath
        }
        val cleaned = rawPath.removePrefix("./").removePrefix("/")
        return if (cleaned.contains("/")) {
            "$RAW_BASE_URL$cleaned"
        } else {
            "$RAW_BASE_URL$defaultDir/$cleaned"
        }
    }

    private fun parseEnglishSteps(obj: JSONObject): List<String> {
        val stepsObj = obj.optJSONObject("instruction_steps") ?: return emptyList()
        val enArr = stepsObj.optJSONArray("en") ?: return emptyList()
        return buildList {
            for (i in 0 until enArr.length()) {
                val line = enArr.optString(i).trim()
                if (line.isNotEmpty()) add(line)
            }
        }
    }

    private fun normalizeEquipment(raw: String): String {
        val lower = raw.trim().lowercase()
        return when {
            lower.contains("leverage") || lower.contains("lever") || lower.contains("machine") || lower.contains("sled") -> "machine"
            lower.contains("smith") -> "smith"
            lower.contains("ez barbell") -> "ez barbell"
            lower.contains("barbell") -> "barbell"
            lower.contains("dumbbell") -> "dumbbell"
            lower.contains("cable") -> "cable"
            lower.contains("kettlebell") -> "kettlebell"
            lower.contains("body weight") || lower.contains("bodyweight") -> "bodyweight"
            lower.contains("band") -> "band"
            else -> lower
        }
    }

    private fun normalize(text: String): String {
        return text.lowercase()
            .replace("°", "")
            .replace("biceps", "bicep")
            .replace("triceps", "tricep")
            .replace("dumbbells", "dumbbell")
            .replace("barbells", "barbell")
            .replace("push-ups", "push up")
            .replace("pushups", "push up")
            .replace("pushup", "push up")
            .replace("push-up", "push up")
            .replace("pull-ups", "pull up")
            .replace("pullups", "pull up")
            .replace("pullup", "pull up")
            .replace("pull-up", "pull up")
            .replace("chin-ups", "chin up")
            .replace("chinups", "chin up")
            .replace("chinup", "chin up")
            .replace("chin-up", "chin up")
            .replace("leverage machine", "machine")
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }
}
