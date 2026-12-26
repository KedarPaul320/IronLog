package com.example.data.catalog

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Connects IronLog to the free, open-source AlexMollard/Open-Exercise-Art illustration database
 * (560+ consistent exercise illustrations on GitHub, zero API key required).
 *
 * Downloads and caches `catalogue.json` once in memory on [Dispatchers.IO], then maps any
 * Hevy-style exercise name (including user-created custom exercises) to its verified PNG URL.
 * Whenever offline or an exercise is not present in the catalogue, callers seamlessly fall back
 * to the built-in anatomical [com.example.ui.components.HevyExercisePoseCanvas].
 */
object ExerciseArtRegistry {
    private const val CATALOGUE_URL =
        "https://raw.githubusercontent.com/AlexMollard/Open-Exercise-Art/main/catalogue.json"
    private const val PNG_BASE_URL =
        "https://raw.githubusercontent.com/AlexMollard/Open-Exercise-Art/main/png/"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fetchStarted = AtomicBoolean(false)

    /** Maps normalized lookup phrase -> verified slug in Open-Exercise-Art. */
    private val _slugIndex = MutableStateFlow<Map<String, String>>(emptyMap())
    val slugIndex: StateFlow<Map<String, String>> = _slugIndex.asStateFlow()

    /** Maps normalized Hevy exercise names to preferred Open-Exercise-Art candidate phrases. */
    private val curatedCandidateSlugs: Map<String, List<String>> = mapOf(
        "warm up" to listOf("jumping-jacks", "jumping-jack", "high-knees", "arm-circles"),
        "stretching" to listOf("standing-quad-stretch", "hamstring-stretch", "childs-pose"),
        "bench press (barbell)" to listOf("barbell-bench-press", "bench-press", "flat-bench-press"),
        "bench press (dumbbell)" to listOf("dumbbell-bench-press", "dumbbell-chest-press"),
        "incline bench press (barbell)" to listOf("incline-barbell-bench-press", "incline-bench-press"),
        "incline bench press (dumbbell)" to listOf("incline-dumbbell-bench-press", "incline-dumbbell-press"),
        "decline bench press (barbell)" to listOf("decline-bench-press", "decline-barbell-bench-press"),
        "cable fly crossovers" to listOf("cable-crossover", "cable-fly", "cable-chest-fly"),
        "low cable fly crossovers" to listOf("low-cable-fly", "low-to-high-cable-fly", "cable-crossover"),
        "butterfly (pec deck)" to listOf("pec-deck", "pec-deck-fly", "machine-chest-fly"),
        "chest fly (dumbbell)" to listOf("dumbbell-fly", "dumbbell-chest-fly", "chest-fly"),
        "chest press (machine)" to listOf("machine-chest-press", "chest-press-machine", "seated-chest-press"),
        "incline chest press (machine)" to listOf("incline-chest-press-machine", "incline-machine-chest-press"),
        "push up" to listOf("push-up", "pushup", "push-ups"),
        "chest dip" to listOf("chest-dip", "dips", "parallel-bar-dip"),
        "triceps dip" to listOf("tricep-dip", "dips", "parallel-bar-dip"),
        "deadlift (barbell)" to listOf("barbell-deadlift", "deadlift", "conventional-deadlift"),
        "romanian deadlift (barbell)" to listOf("romanian-deadlift", "barbell-romanian-deadlift"),
        "romanian deadlift (dumbbell)" to listOf("dumbbell-romanian-deadlift", "romanian-deadlift"),
        "sumo deadlift (barbell)" to listOf("sumo-deadlift", "barbell-sumo-deadlift"),
        "pull up" to listOf("pull-up", "pullup", "pull-ups"),
        "chin up" to listOf("chin-up", "chinup", "chin-ups"),
        "lat pulldown (cable)" to listOf("lat-pulldown", "wide-grip-lat-pulldown", "cable-lat-pulldown"),
        "lat pulldown - close grip (cable)" to listOf("close-grip-lat-pulldown", "lat-pulldown"),
        "bent over row (barbell)" to listOf("bent-over-row", "barbell-row", "barbell-bent-over-row"),
        "seated cable row - v grip (cable)" to listOf("seated-cable-row", "cable-row"),
        "dumbbell row" to listOf("dumbbell-row", "one-arm-dumbbell-row", "single-arm-dumbbell-row"),
        "t-bar row" to listOf("t-bar-row"),
        "shrug (dumbbell)" to listOf("dumbbell-shrug", "shrug"),
        "shrug (barbell)" to listOf("barbell-shrug", "shrug"),
        "face pull" to listOf("face-pull", "cable-face-pull"),
        "overhead press (barbell)" to listOf("overhead-press", "barbell-overhead-press", "military-press"),
        "shoulder press (dumbbell)" to listOf("dumbbell-shoulder-press", "seated-dumbbell-shoulder-press", "shoulder-press"),
        "arnold press (dumbbell)" to listOf("arnold-press"),
        "lateral raise (dumbbell)" to listOf("lateral-raise", "dumbbell-lateral-raise"),
        "lateral raise (cable)" to listOf("cable-lateral-raise", "lateral-raise"),
        "rear delt reverse fly (machine)" to listOf("reverse-pec-deck", "rear-delt-fly", "reverse-fly"),
        "rear delt reverse fly (cable)" to listOf("cable-rear-delt-fly", "rear-delt-fly"),
        "front raise (dumbbell)" to listOf("front-raise", "dumbbell-front-raise"),
        "bicep curl (barbell)" to listOf("barbell-curl", "barbell-bicep-curl", "bicep-curl"),
        "bicep curl (dumbbell)" to listOf("dumbbell-curl", "dumbbell-bicep-curl", "bicep-curl"),
        "hammer curl (dumbbell)" to listOf("hammer-curl", "dumbbell-hammer-curl"),
        "preacher curl (machine)" to listOf("preacher-curl", "machine-preacher-curl"),
        "preacher curl (barbell)" to listOf("barbell-preacher-curl", "preacher-curl"),
        "concentration curl" to listOf("concentration-curl"),
        "triceps rope pushdown" to listOf("tricep-rope-pushdown", "tricep-pushdown", "cable-tricep-pushdown"),
        "triceps pushdown" to listOf("tricep-pushdown", "cable-tricep-pushdown"),
        "overhead triceps extension (cable)" to listOf("cable-overhead-tricep-extension", "overhead-tricep-extension"),
        "skullcrusher (barbell)" to listOf("skull-crusher", "skullcrusher", "lying-tricep-extension"),
        "squat (barbell)" to listOf("barbell-squat", "back-squat", "squat"),
        "front squat (barbell)" to listOf("front-squat", "barbell-front-squat"),
        "goblet squat (kettlebell)" to listOf("goblet-squat"),
        "hack squat (machine)" to listOf("hack-squat", "machine-hack-squat"),
        "leg press (machine)" to listOf("leg-press", "sled-leg-press"),
        "leg extension (machine)" to listOf("leg-extension", "machine-leg-extension"),
        "lying leg curl (machine)" to listOf("lying-leg-curl", "leg-curl"),
        "seated leg curl (machine)" to listOf("seated-leg-curl", "leg-curl"),
        "bulgarian split squat (dumbbell)" to listOf("bulgarian-split-squat", "split-squat"),
        "walking lunge (dumbbell)" to listOf("walking-lunge", "dumbbell-lunge", "lunge"),
        "reverse lunge (dumbbell)" to listOf("reverse-lunge", "lunge"),
        "hip thrust (barbell)" to listOf("barbell-hip-thrust", "hip-thrust"),
        "glute bridge (barbell)" to listOf("glute-bridge", "barbell-glute-bridge"),
        "standing calf raise (machine)" to listOf("standing-calf-raise", "calf-raise"),
        "seated calf raise" to listOf("seated-calf-raise", "calf-raise"),
        "hanging leg raise" to listOf("hanging-leg-raise"),
        "cable crunch" to listOf("cable-crunch", "kneeling-cable-crunch"),
        "ab wheel" to listOf("ab-wheel-rollout", "ab-rollout", "ab-wheel"),
        "plank" to listOf("plank", "forearm-plank"),
        "side plank" to listOf("side-plank"),
        "russian twist (weighted)" to listOf("russian-twist"),
        "bicycle crunch" to listOf("bicycle-crunch"),
        "kettlebell swing" to listOf("kettlebell-swing"),
        "burpee" to listOf("burpee", "burpees"),
        "jump rope" to listOf("jump-rope"),
        "rowing machine" to listOf("rowing-machine", "rower"),
    )

    /**
     * Triggers a one-time background fetch of Open-Exercise-Art's `catalogue.json`.
     * Safe to invoke from any composable or ViewModel.
     */
    fun ensureLoaded() {
        if (!fetchStarted.compareAndSet(false, true)) return
        scope.launch {
            runCatching {
                val connection = (URL(CATALOGUE_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6_000
                    readTimeout = 8_000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    if (connection.responseCode in 200..299) {
                        val raw = connection.inputStream.bufferedReader().use { it.readText() }
                        val parsed = parseCatalogue(raw)
                        if (parsed.isNotEmpty()) {
                            _slugIndex.value = parsed
                        } else {
                            fetchStarted.set(false)
                        }
                    } else {
                        fetchStarted.set(false)
                    }
                } finally {
                    connection.disconnect()
                }
            }.onFailure {
                // Allow retry on next launch if offline at startup
                fetchStarted.set(false)
            }
        }
    }

    /**
     * Resolves a verified Open-Exercise-Art PNG URL for [exerciseName] using the fetched [index].
     * Returns `null` when offline or when no strong match exists so the built-in anatomical pose
     * renders cleanly without broken images.
     */
    fun resolveArtUrl(exerciseName: String, index: Map<String, String>): String? {
        if (exerciseName.isBlank() || index.isEmpty()) return null

        val lowerFull = exerciseName.trim().lowercase()
        val availableSlugs = index.values.toSet()

        // 1. Curated Hevy -> Open-Exercise-Art verified alias match
        curatedCandidateSlugs[lowerFull]?.firstOrNull { candidate ->
            candidate in availableSlugs
        }?.let { slug ->
            return "$PNG_BASE_URL$slug.png"
        }

        // 2. Direct normalized exact match (full name, base name without parentheses, or equipment + base)
        val normalizedFull = normalize(exerciseName)
        index[normalizedFull]?.let { return "$PNG_BASE_URL$it.png" }

        val parenMatch = Regex("""^(.*?)\s*\(([^)]+)\)\s*$""").find(exerciseName.trim())
        if (parenMatch != null) {
            val base = normalize(parenMatch.groupValues[1])
            val equip = normalize(parenMatch.groupValues[2])
            index["$equip $base"]?.let { return "$PNG_BASE_URL$it.png" }
            index["$base $equip"]?.let { return "$PNG_BASE_URL$it.png" }
            index[base]?.let { return "$PNG_BASE_URL$it.png" }
        }

        // 3. Slug hyphenated lookup
        val slugCandidate = normalizedFull.replace(' ', '-')
        if (slugCandidate in availableSlugs) {
            return "$PNG_BASE_URL$slugCandidate.png"
        }

        // 4. High-confidence token match against catalogue entries
        val queryTokens = normalizedFull.split(' ').filter { it.length > 1 }.toSet()
        if (queryTokens.size >= 2) {
            var bestSlug: String? = null
            var bestScore = 0.0
            for ((key, slug) in index) {
                val keyTokens = key.split(' ').filter { it.length > 1 }.toSet()
                if (keyTokens.isEmpty()) continue
                val overlap = queryTokens.intersect(keyTokens).size
                if (overlap == 0) continue
                val score = (2.0 * overlap) / (queryTokens.size + keyTokens.size)
                if (score > bestScore) {
                    bestScore = score
                    bestSlug = slug
                }
            }
            if (bestSlug != null && bestScore >= 0.78) {
                return "$PNG_BASE_URL$bestSlug.png"
            }
        }

        return null
    }

    private fun parseCatalogue(raw: String): Map<String, String> {
        val trimmed = raw.trim()
        val result = LinkedHashMap<String, String>(1200)

        fun indexItem(obj: JSONObject, fallbackSlug: String = "") {
            val rawSlug = obj.optString("slug").ifBlank {
                obj.optString("id").ifBlank {
                    obj.optString("file").removeSuffix(".png").removeSuffix(".svg").ifBlank { fallbackSlug }
                }
            }.trim().removePrefix("png/").removeSuffix(".png")
            if (rawSlug.isBlank()) return

            result[normalize(rawSlug)] = rawSlug
            val name = obj.optString("name").ifBlank { obj.optString("title") }
            if (name.isNotBlank()) {
                result[normalize(name)] = rawSlug
            }
            val aliases = obj.optJSONArray("aliases") ?: obj.optJSONArray("alternative_names")
            if (aliases != null) {
                for (i in 0 until aliases.length()) {
                    val alias = aliases.optString(i)
                    if (alias.isNotBlank()) {
                        result[normalize(alias)] = rawSlug
                    }
                }
            }
        }

        if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                indexItem(obj)
            }
        } else if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            val listArray = root.optJSONArray("exercises")
                ?: root.optJSONArray("items")
                ?: root.optJSONArray("catalogue")
                ?: root.optJSONArray("assets")
            if (listArray != null) {
                for (i in 0 until listArray.length()) {
                    val obj = listArray.optJSONObject(i) ?: continue
                    indexItem(obj)
                }
            } else {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key)
                    if (obj != null) {
                        indexItem(obj, fallbackSlug = key)
                    }
                }
            }
        }
        return result
    }

    private fun normalize(text: String): String {
        return text.lowercase()
            .replace("triceps", "tricep")
            .replace("biceps", "bicep")
            .replace("dumbbells", "dumbbell")
            .replace("barbells", "barbell")
            .replace("pushups", "push up")
            .replace("pushup", "push up")
            .replace("pullups", "pull up")
            .replace("pullup", "pull up")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }
}
