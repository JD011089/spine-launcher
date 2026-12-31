package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import java.io.File

/**
 * Google Play build stub: self-updates and external APK installs are disabled
 * in the Play distribution flavor to comply with Google Play policies.
 */
internal suspend fun prepareUpdate(context: Context, release: GitHubReleaseInfo, progress: (Int) -> Unit): File {
    throw UnsupportedOperationException("Updates are managed by Google Play")
}

internal fun installerIntent(context: Context, file: File): Intent = Intent()
