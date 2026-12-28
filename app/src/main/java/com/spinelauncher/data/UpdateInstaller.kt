package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive

private fun PackageInfo.signers() =
    signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet().orEmpty()

@Suppress("DEPRECATION")
internal suspend fun prepareUpdate(context: Context, release: GitHubReleaseInfo, progress: (Int) -> Unit): File =
    withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "verified-updates")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException()
        val temp = File.createTempFile("spine-update-", ".apk", context.cacheDir)
        try {
            downloadRelease(release, temp, progress)
            ensureActive()
            val pm = context.packageManager
            val flags = PackageManager.GET_SIGNING_CERTIFICATES
            val current = pm.getPackageInfo(context.packageName, flags)
            val apk = requireNotNull(pm.getPackageArchiveInfo(temp.absolutePath, flags))
            require(validUpdate(
                current.packageName, current.longVersionCode, current.signers(),
                apk.packageName, apk.longVersionCode, apk.signers(),
                apk.versionName, release.normalizedVersion
            ))
            ensureActive()
            val verified = File(dir, "Spine-${release.tagName}.apk")
            if (!temp.renameTo(verified)) throw IOException()
            dir.listFiles()?.filter { it != verified }?.forEach { it.delete() }
            verified
        } finally {
            temp.delete()
        }
    }

internal fun installerIntent(context: Context, file: File): Intent {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
    return Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
