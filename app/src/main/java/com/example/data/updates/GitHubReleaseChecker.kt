package com.example.data.updates

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val publishedAt: String,
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(
        val currentVersion: String,
        val release: GitHubReleaseInfo,
    ) : UpdateCheckResult

    data class UpToDate(
        val currentVersion: String,
        val latestTag: String,
    ) : UpdateCheckResult

    data class NoReleasesYet(
        val currentVersion: String,
    ) : UpdateCheckResult

    data class Error(
        val message: String,
    ) : UpdateCheckResult
}

object GitHubReleaseChecker {
    const val REPO_OWNER = "KedarPaul320"
    const val REPO_NAME = "IronLog"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    private const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    suspend fun checkLatestRelease(
        currentVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "IronLog-Android/${currentVersion}")
            }

            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    UpdateCheckResult.NoReleasesYet(currentVersion)
                }

                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val tagName = json.optString("tag_name", "").trim()
                    val name = json.optString("name", tagName).ifBlank { tagName }
                    val notes = json.optString("body", "").trim()
                    val rawUrl = json.optString("html_url", RELEASES_PAGE_URL).trim()
                    val safeUrl = if (rawUrl.startsWith("https://github.com/$REPO_OWNER/$REPO_NAME")) {
                        rawUrl
                    } else {
                        RELEASES_PAGE_URL
                    }
                    val publishedAt = json.optString("published_at", "").take(10)

                    if (tagName.isEmpty()) {
                        UpdateCheckResult.NoReleasesYet(currentVersion)
                    } else if (isNewerVersion(latestTag = tagName, currentVersion = currentVersion)) {
                        UpdateCheckResult.UpdateAvailable(
                            currentVersion = currentVersion,
                            release = GitHubReleaseInfo(
                                tagName = tagName,
                                releaseName = name,
                                releaseNotes = notes,
                                htmlUrl = safeUrl,
                                publishedAt = publishedAt,
                            ),
                        )
                    } else {
                        UpdateCheckResult.UpToDate(
                            currentVersion = currentVersion,
                            latestTag = tagName,
                        )
                    }
                }

                else -> {
                    UpdateCheckResult.Error("GitHub returned HTTP $code. Please try again later.")
                }
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: "Could not reach GitHub Releases.")
        } finally {
            connection?.disconnect()
        }
    }

    fun formatReleaseNotes(raw: String): String {
        if (raw.isBlank()) return ""
        return raw.lines()
            .map { line ->
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("#") -> trimmed.trimStart('#').trim()
                    trimmed.startsWith(">") -> trimmed.trimStart('>').trim()
                    else -> trimmed
                }
                    .replace("**", "")
                    .replace("`", "")
            }
            .joinToString("\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    internal fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latestParts = parseVersionParts(latestTag)
        val currentParts = parseVersionParts(currentVersion)
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val latest = latestParts.getOrElse(i) { 0 }
            val current = currentParts.getOrElse(i) { 0 }
            if (latest != current) return latest > current
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return cleaned.split(".").map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
