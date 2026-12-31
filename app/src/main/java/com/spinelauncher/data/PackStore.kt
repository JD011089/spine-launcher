package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.Collections

data class StorePackEntry(
    val id: String,
    val name: String,
    val packageName: String,
    val versionCode: Long,
    val versionName: String,
    val author: String,
    val description: String,
    val iconCount: Int,
    val sizeBytes: Long,
    val sha256: String,
    val downloadUrl: String,
    val previewUrl: String,
    val accentHex: String,
    val tags: List<String>,
    val bundledWallpaper: String? = null
) {
    fun resolveBundledWallpaper(): StudioWallpaper? =
        bundledWallpaper?.let { name -> StudioWallpaper.entries.firstOrNull { it.name == name } }
}

data class PackStoreState(
    val isLoading: Boolean = false,
    val packs: List<StorePackEntry> = emptyList(),
    val installedVersions: Map<String, Long> = emptyMap(),
    val downloadingPackId: String? = null,
    val downloadProgress: Int = 0,
    val errorMessage: String? = null,
    val usingFallbackCatalog: Boolean = false
)

enum class PackInstallStatus {
    NOT_INSTALLED,
    UPDATE_AVAILABLE,
    INSTALLED,
    ACTIVE
}

object PackStore {

    const val CATALOG_URL =
        "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/catalog.json"

    private val ALLOWED_HOSTS = setOf(
        "github.com",
        "raw.githubusercontent.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    private const val MAX_PACK_BYTES = 80L * 1024L * 1024L // 80 MB safety cap
    private val previewCache: MutableMap<String, Bitmap> = Collections.synchronizedMap(
        object : LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean =
                size > 16
        }
    )

    val bundledFallbackPacks: List<StorePackEntry> = listOf(
        StorePackEntry(
            id = "spine-kintsugi",
            name = "Spine Kintsugi",
            packageName = "com.spinelauncher.pack.kintsugi",
            versionCode = 2L,
            versionName = "2.0",
            author = "Spine Studio",
            description = "85 distinct Day Porcelain & Night Obsidian Kintsugi Gold icons (170 drawables) that switch automatically with your theme.",
            iconCount = 85,
            sizeBytes = 3213870L,
            sha256 = "532b3bb770ad3fbaedd7393edd9e5ded683488a26b8fdf070ae49dafe22659e1",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Kintsugi_v2.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-kintsugi.webp",
            accentHex = "#E6C17A",
            tags = listOf("Day & Night Icons", "Porcelain & Obsidian", "Official"),
            bundledWallpaper = "KINTSUGI_PORCELAIN"
        ),
        StorePackEntry(
            id = "spine-glass",
            name = "Spine Glassmorphic",
            packageName = "com.spinelauncher.pack.glass",
            versionCode = 7L,
            versionName = "7.0",
            author = "Spine Studio",
            description = "85 distinct luminous 3D frosted-glass icons with glowing accents and matching Day/Night Glassmorphic Prism bundle.",
            iconCount = 85,
            sizeBytes = 3816787L,
            sha256 = "c89c87e77b0d7e413212667f783aaa7668afd41949a7f762f8b0f3f02cf164ad",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Glassmorphic_v7.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-glass.webp",
            accentHex = "#5EEAD4",
            tags = listOf("85 Icons", "3D Glass", "Day/Night Bundle"),
            bundledWallpaper = "GLASS_AURA"
        ),
        StorePackEntry(
            id = "spine-brickcraft",
            name = "Spine Brickcraft",
            packageName = "com.spinelauncher.pack.brickcraft",
            versionCode = 1L,
            versionName = "1.0",
            author = "Spine Studio",
            description = "85 playful 3D glossy toy-brick app icons on colorful studded baseplates with matching Day Coastal Town & Night Neon City wallpapers.",
            iconCount = 85,
            sizeBytes = 1662159L,
            sha256 = "f4db4ed49c493ade80b2aea1246b47fce816441fbeef25519148441b0c814022",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Brickcraft_v1.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-brickcraft.webp",
            accentHex = "#FBBF24",
            tags = listOf("85 Icons", "3D Toy Bricks", "Day/Night Bundle"),
            bundledWallpaper = "BRICKCRAFT_CITY"
        ),
        StorePackEntry(
            id = "spine-botanical",
            name = "Spine Botanical",
            packageName = "com.spinelauncher.pack.botanical",
            versionCode = 1L,
            versionName = "1.0",
            author = "Spine Studio",
            description = "85 luminous 3D glass terrarium icons with emerald moss & amber glow, paired with Sunlit Conservatory Day & Firefly Terrarium Night wallpapers.",
            iconCount = 85,
            sizeBytes = 2231503L,
            sha256 = "1cbcfdb4b1a42e6952dbb323dc9a03ab82e296fc53da30522e2d85554ae833ff",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Botanical_v1.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-botanical.webp",
            accentHex = "#34D399",
            tags = listOf("85 Icons", "3D Glass Terrarium", "Day/Night Bundle"),
            bundledWallpaper = "BOTANICAL_TERRARIUM"
        ),
        StorePackEntry(
            id = "spine-synth",
            name = "Spine Analog Synth",
            packageName = "com.spinelauncher.pack.synth",
            versionCode = 1L,
            versionName = "1.0",
            author = "Spine Studio",
            description = "85 tactile brushed-aluminum & smoked polycarbonate pocket-synth hardware icons with glowing orange/cyan LEDs and matching Day/Night studio wallpapers.",
            iconCount = 85,
            sizeBytes = 1170639L,
            sha256 = "7d00f63653f22cec45fbff7472f89188495beb69fd3e5f3a036627dd252eef88",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Synth_v1.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-synth.webp",
            accentHex = "#FB923C",
            tags = listOf("85 Icons", "Tactile Hardware", "Day/Night Bundle"),
            bundledWallpaper = "ANALOG_SYNTH"
        ),
        StorePackEntry(
            id = "spine-celestial",
            name = "Spine Celestial",
            packageName = "com.spinelauncher.pack.celestial",
            versionCode = 1L,
            versionName = "1.0",
            author = "Spine Studio",
            description = "85 backlit opalescent stained-glass & brushed-gold cloisonné medallions paired with Sunlit Cathedral Day & Midnight Observatory Night wallpapers.",
            iconCount = 85,
            sizeBytes = 3263695L,
            sha256 = "af748f7f10d76c69afb58c66355be9c596821da20d0a9a4bbd7f17dc80b14504",
            downloadUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/pack-store-apks/Spine_Celestial_v1.apk",
            previewUrl = "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-celestial.webp",
            accentHex = "#FBBF24",
            tags = listOf("85 Icons", "Stained Glass", "Day/Night Bundle"),
            bundledWallpaper = "CELESTIAL_STAINED"
        )
    )

    fun isAllowedPackUrl(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        return host in ALLOWED_HOSTS
    }

    @Suppress("UNCHECKED_CAST")
    fun parsePackCatalogJson(jsonText: String): List<StorePackEntry> {
        val root = MiniJson.parse(jsonText) as? Map<String, Any?> ?: return emptyList()
        val arr = root["packs"] as? List<Any?> ?: return emptyList()
        val result = ArrayList<StorePackEntry>(arr.size)
        for (raw in arr) {
            val obj = raw as? Map<String, Any?> ?: continue
            val id = (obj["id"] as? String).orEmpty().trim()
            val name = (obj["name"] as? String).orEmpty().trim()
            val pkg = (obj["packageName"] as? String).orEmpty().trim()
            val downloadUrl = (obj["downloadUrl"] as? String).orEmpty().trim()
            val sha256 = (obj["sha256"] as? String).orEmpty().trim().lowercase()
            if (id.isEmpty() || name.isEmpty() || pkg.isEmpty()) continue
            if (!isAllowedPackUrl(downloadUrl)) continue
            if (sha256.length != 64 || !sha256.all { it in '0'..'9' || it in 'a'..'f' }) continue

            val tags = (obj["tags"] as? List<Any?>)
                ?.mapNotNull { (it as? String)?.trim()?.takeIf(String::isNotEmpty) }
                .orEmpty()

            result.add(
                StorePackEntry(
                    id = id,
                    name = name,
                    packageName = pkg,
                    versionCode = (obj["versionCode"] as? Number)?.toLong() ?: 1L,
                    versionName = (obj["versionName"] as? String)?.trim()?.ifEmpty { "1.0" } ?: "1.0",
                    author = (obj["author"] as? String)?.trim()?.ifEmpty { "Spine Studio" } ?: "Spine Studio",
                    description = (obj["description"] as? String).orEmpty().trim(),
                    iconCount = (obj["iconCount"] as? Number)?.toInt() ?: 0,
                    sizeBytes = (obj["sizeBytes"] as? Number)?.toLong() ?: 0L,
                    sha256 = sha256,
                    downloadUrl = downloadUrl,
                    previewUrl = (obj["previewUrl"] as? String).orEmpty().trim(),
                    accentHex = (obj["accentHex"] as? String)?.trim()?.ifEmpty { "#5EEAD4" } ?: "#5EEAD4",
                    tags = tags,
                    bundledWallpaper = (obj["bundledWallpaper"] as? String)?.trim()?.takeIf(String::isNotEmpty)
                )
            )
        }
        return result
    }

    private class MiniJson(private val s: String) {
        private var i = 0

        private fun skipWs() {
            while (i < s.length && s[i] <= ' ') i++
        }

        fun parseValue(): Any? {
            skipWs()
            if (i >= s.length) return null
            return when (s[i]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> { i += 4; true }
                'f' -> { i += 5; false }
                'n' -> { i += 4; null }
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            i++ // '{'
            skipWs()
            if (i < s.length && s[i] == '}') { i++; return map }
            while (i < s.length) {
                skipWs()
                val key = parseString()
                skipWs()
                if (i < s.length && s[i] == ':') i++
                map[key] = parseValue()
                skipWs()
                if (i < s.length && s[i] == ',') { i++; continue }
                if (i < s.length && s[i] == '}') { i++; break }
                break
            }
            return map
        }

        private fun parseArray(): List<Any?> {
            val list = ArrayList<Any?>()
            i++ // '['
            skipWs()
            if (i < s.length && s[i] == ']') { i++; return list }
            while (i < s.length) {
                list.add(parseValue())
                skipWs()
                if (i < s.length && s[i] == ',') { i++; continue }
                if (i < s.length && s[i] == ']') { i++; break }
                break
            }
            return list
        }

        private fun parseString(): String {
            i++ // '"'
            val sb = StringBuilder()
            while (i < s.length) {
                val c = s[i++]
                if (c == '"') break
                if (c == '\\' && i < s.length) {
                    when (val esc = s[i++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> if (i + 4 <= s.length) {
                            sb.append(s.substring(i, i + 4).toInt(16).toChar())
                            i += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun parseNumber(): Number {
            val start = i
            while (i < s.length && (s[i] in '0'..'9' || s[i] in "-+.eE")) i++
            val token = s.substring(start, i)
            return if ('.' in token || 'e' in token || 'E' in token) {
                token.toDoubleOrNull() ?: 0.0
            } else {
                token.toLongOrNull() ?: 0L
            }
        }

        companion object {
            fun parse(text: String): Any? = runCatching { MiniJson(text).parseValue() }.getOrNull()
        }
    }

    fun resolveInstallStatus(
        pack: StorePackEntry,
        installedVersions: Map<String, Long>,
        activeIconPackPackage: String?
    ): PackInstallStatus {
        val installedCode = installedVersions[pack.packageName] ?: return PackInstallStatus.NOT_INSTALLED
        if (installedCode < pack.versionCode) return PackInstallStatus.UPDATE_AVAILABLE
        return if (activeIconPackPackage == pack.packageName) {
            PackInstallStatus.ACTIVE
        } else {
            PackInstallStatus.INSTALLED
        }
    }

    fun queryInstalledPackVersions(
        context: Context,
        packs: List<StorePackEntry>
    ): Map<String, Long> {
        val pm = context.packageManager
        val out = LinkedHashMap<String, Long>()
        for (pack in packs) {
            val info = runCatching { pm.getPackageInfo(pack.packageName, 0) }.getOrNull() ?: continue
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            out[pack.packageName] = code
        }
        return out
    }

    suspend fun fetchCatalog(catalogUrl: String = CATALOG_URL): Pair<List<StorePackEntry>, Boolean> =
        withContext(Dispatchers.IO) {
            if (com.spinelauncher.BuildConfig.IS_PLAY_BUILD) {
                return@withContext bundledFallbackPacks to true
            }
            val remote = runCatching {
                require(isAllowedPackUrl(catalogUrl)) { "Unsupported catalog URL" }
                val conn = (URL(catalogUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    useCaches = false
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                    setRequestProperty("User-Agent", "SpineLauncher-PackStore")
                }
                try {
                    if (conn.responseCode !in 200..299) {
                        throw IOException("HTTP ${conn.responseCode}")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parsePackCatalogJson(body)
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()

            if (!remote.isNullOrEmpty()) {
                remote to false
            } else {
                bundledFallbackPacks to true
            }
        }

    suspend fun loadPreviewBitmap(previewUrl: String): Bitmap? {
        if (com.spinelauncher.BuildConfig.IS_PLAY_BUILD) return null
        if (previewUrl.isBlank() || !isAllowedPackUrl(previewUrl)) return null
        previewCache.get(previewUrl)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(previewUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "SpineLauncher-PackStore")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching null
                    val bytes = conn.inputStream.use { it.readBytes() }
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
                    previewCache.put(previewUrl, bmp)
                    bmp
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
    }

    internal fun validPackArchive(
        expectedPackageName: String,
        expectedVersionCode: Long,
        archivePackageName: String?,
        archiveVersionCode: Long
    ): Boolean {
        return archivePackageName == expectedPackageName && archiveVersionCode >= expectedVersionCode
    }

    @Suppress("DEPRECATION")
    suspend fun downloadAndVerifyPack(
        context: Context,
        pack: StorePackEntry,
        onProgress: (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        require(isAllowedPackUrl(pack.downloadUrl)) { "Untrusted pack download URL" }
        val dir = File(context.cacheDir, "verified-packs")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Unable to create pack cache directory")
        val temp = File.createTempFile("spine-pack-", ".apk", context.cacheDir)
        try {
            val actualSha = downloadWithSha256(pack.downloadUrl, temp, pack.sizeBytes, onProgress)
            ensureActive()
            if (!actualSha.equals(pack.sha256, ignoreCase = true)) {
                throw SecurityException("Pack checksum mismatch — download aborted for your safety.")
            }

            val pm = context.packageManager
            val archive = pm.getPackageArchiveInfo(temp.absolutePath, 0)
                ?: throw IOException("Downloaded file is not a valid Android icon pack APK.")
            val archiveVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archive.longVersionCode
            } else {
                archive.versionCode.toLong()
            }
            if (!validPackArchive(pack.packageName, pack.versionCode, archive.packageName, archiveVersion)) {
                throw SecurityException("Pack package identity or version did not match catalog.")
            }

            ensureActive()
            val safeId = pack.id.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val verified = File(dir, "$safeId-v${pack.versionCode}.apk")
            if (verified.exists()) verified.delete()
            if (!temp.renameTo(verified)) {
                temp.copyTo(verified, overwrite = true)
            }
            dir.listFiles()?.filter { it != verified }?.forEach { it.delete() }
            verified
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    fun buildPackInstallIntent(context: Context, verifiedApk: File): Intent =
        installerIntent(context, verifiedApk)

    private fun downloadWithSha256(
        urlStr: String,
        target: File,
        expectedBytes: Long,
        onProgress: (Int) -> Unit
    ): String {
        var currentUrl = urlStr
        var redirects = 0
        while (redirects < 5) {
            require(isAllowedPackUrl(currentUrl)) { "Redirected to untrusted host" }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 20_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "SpineLauncher-PackStore")
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw IOException("Missing redirect location")
                currentUrl = URL(URL(currentUrl), loc).toString()
                redirects++
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw IOException("Pack download failed (HTTP $code)")
            }
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: expectedBytes
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastReported = -1
            try {
                conn.inputStream.use { input ->
                    FileOutputStream(target).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            downloaded += read
                            if (downloaded > MAX_PACK_BYTES) {
                                throw IOException("Pack exceeds maximum allowed size")
                            }
                            digest.update(buf, 0, read)
                            output.write(buf, 0, read)
                            if (total > 0) {
                                val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                                if (pct != lastReported) {
                                    lastReported = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }
            onProgress(100)
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
        throw IOException("Too many redirects while downloading pack")
    }
}
