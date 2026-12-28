package com.spinelauncher.data

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal const val MAX_APK_BYTES = 128L * 1024 * 1024

internal fun GitHubReleaseInfo.isOfficialAsset(): Boolean =
    tagName.matches(Regex("""v[0-9]+\.[0-9]+\.[0-9]+""")) &&
        apkSize in 1..MAX_APK_BYTES &&
        apkDownloadUrl == "${GitHubUpdateChecker.RELEASES_PAGE_URL}/download/$tagName/Spine-$tagName.apk"

internal fun allowedDownload(url: URL): Boolean =
    url.protocol == "https" && url.userInfo == null && url.port in setOf(-1, 443) &&
        url.host in setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")

internal fun validUpdate(
    installedPackage: String, installedCode: Long, installedSigners: Set<String>,
    candidatePackage: String, candidateCode: Long, candidateSigners: Set<String>,
    candidateVersion: String?, expectedVersion: String
): Boolean = installedPackage == candidatePackage && candidateCode > installedCode &&
    candidateVersion == expectedVersion && installedSigners.isNotEmpty() && installedSigners == candidateSigners

// Run on IO. A partial download stays outside the provider's directory.
internal suspend fun downloadRelease(release: GitHubReleaseInfo, target: File, progress: (Int) -> Unit) {
    require(release.isOfficialAsset())
    var url = URL(release.apkDownloadUrl!!)
    repeat(5) {
        currentCoroutineContext().ensureActive()
        require(allowedDownload(url))
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 12_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Accept-Encoding", "identity")
            connection.setRequestProperty("User-Agent", "SpineLauncher")
            when (connection.responseCode) {
                301, 302, 303, 307, 308 -> {
                    url = URL(url, connection.getHeaderField("Location") ?: throw IOException())
                    return@repeat
                }
                200 -> Unit
                else -> throw IOException()
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var total = 0L
            var last = -1
            connection.inputStream.use { input ->
                target.outputStream().buffered().use { out ->
                    val bytes = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(bytes)
                        if (n < 0) break
                        total += n
                        require(total <= release.apkSize)
                        digest.update(bytes, 0, n)
                        out.write(bytes, 0, n)
                        val percent = (total * 100 / release.apkSize).toInt()
                        if (percent != last) progress(percent)
                        last = percent
                    }
                }
            }
            require(total == release.apkSize)
            release.apkDigest?.let { expected ->
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                require(expected.equals("sha256:$actual", ignoreCase = true))
            }
            return
        } finally {
            connection.disconnect()
        }
    }
    throw IOException("Too many redirects")
}
