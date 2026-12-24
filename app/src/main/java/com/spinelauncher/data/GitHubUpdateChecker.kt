package com.spinelauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val normalizedVersion: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val publishedAt: String
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val latestTag: String?) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Lightweight, dependency-free GitHub Releases update checker for Spine Launcher.
 * Checks `repos/JD011089/spine-launcher/releases/latest` (or falls back to the newest release)
 * with clean semantic version comparison and automatic daily cadence gating.
 */
object GitHubUpdateChecker {

    const val REPO_OWNER = "JD011089"
    const val REPO_NAME = "spine-launcher"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    const val DAILY_CHECK_INTERVAL_MS: Long = 24L * 60L * 60L * 1000L

    fun shouldRunDailyCheck(
        autoCheckEnabled: Boolean,
        lastCheckMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!autoCheckEnabled) return false
        if (lastCheckMillis <= 0L) return true
        return (nowMillis - lastCheckMillis) >= DAILY_CHECK_INTERVAL_MS
    }

    /**
     * Strips leading 'v'/'V' and build suffixes (e.g. "-alpha", "-debug") to get clean numeric SemVer.
     */
    fun normalizeVersion(raw: String): String {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        return trimmed.substringBefore('-').substringBefore('+').trim()
    }

    /**
     * Returns true strictly when [remoteVersion] is a newer semantic version than [currentVersion].
     */
    fun isNewerVersion(currentVersion: String, remoteVersion: String): Boolean {
        val cur = parseSemVerParts(currentVersion)
        val rem = parseSemVerParts(remoteVersion)
        if (cur.isEmpty() || rem.isEmpty()) return false
        val len = maxOf(cur.size, rem.size)
        for (i in 0 until len) {
            val c = cur.getOrElse(i) { 0 }
            val r = rem.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseSemVerParts(raw: String): List<Int> {
        val normalized = normalizeVersion(raw)
        if (normalized.isBlank()) return emptyList()
        return normalized.split('.').mapNotNull { it.toIntOrNull() }
    }

    internal fun parseReleaseJson(jsonText: String): GitHubReleaseInfo? {
        val obj = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val tag = obj.optString("tag_name", "").trim()
        if (tag.isBlank()) return null
        val name = obj.optString("name", "").trim().ifBlank { tag }
        val body = obj.optString("body", "").trim()
        val htmlUrl = obj.optString("html_url", "").trim().ifBlank { RELEASES_PAGE_URL }
        val publishedAt = obj.optString("published_at", "").trim()

        var apkUrl: String? = null
        val assets = obj.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "").lowercase()
                val dl = asset.optString("browser_download_url", "").trim()
                if (assetName.endsWith(".apk") && dl.isNotBlank()) {
                    // Prefer release APK over debug APK if multiple APK assets exist
                    if (apkUrl == null || !assetName.contains("debug")) {
                        apkUrl = dl
                    }
                }
            }
        }

        return GitHubReleaseInfo(
            tagName = tag,
            normalizedVersion = normalizeVersion(tag),
            title = name,
            releaseNotes = body,
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkUrl,
            publishedAt = publishedAt
        )
    }

    suspend fun checkLatestRelease(currentVersionName: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val normalizedCurrent = normalizeVersion(currentVersionName)
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "SpineLauncher/$normalizedCurrent")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersion = normalizedCurrent,
                    latestTag = null
                )
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error("GitHub returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = parseReleaseJson(body)
                ?: return@withContext UpdateCheckResult.Error("Could not parse release info")

            if (isNewerVersion(normalizedCurrent, release.tagName)) {
                UpdateCheckResult.UpdateAvailable(release)
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = normalizedCurrent,
                    latestTag = release.tagName
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.message?.take(80) ?: "Unable to reach GitHub")
        } finally {
            conn?.disconnect()
        }
    }
}
