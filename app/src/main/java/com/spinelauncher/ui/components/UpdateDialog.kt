package com.spinelauncher.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.spinelauncher.data.GitHubReleaseInfo
import com.spinelauncher.data.installerIntent
import com.spinelauncher.data.prepareUpdate
import java.io.File
import kotlinx.coroutines.CancellationException

@Composable
internal fun UpdateDialog(release: GitHubReleaseInfo, close: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf<File?>(null) }
    var percent by remember { mutableIntStateOf(0) }
    var attempt by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(release, attempt) {
        try {
            ready = prepareUpdate(context.applicationContext, release) { percent = it }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IllegalArgumentException) {
            message = "Spine couldn’t verify this update. Check for updates again. Only matching, newer signed builds can be installed."
        } catch (_: Exception) {
            message = "Download failed. Check your connection and available storage, then retry."
        }
    }

    fun install() {
        val file = ready ?: return
        if (!file.isFile) {
            ready = null
            message = "The cached update expired. Download it again."
            return
        }
        try {
            context.startActivity(installerIntent(context, file))
            close()
        } catch (_: Exception) {
            message = "Android couldn’t open the installer. Check whether your device allows app installs."
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (context.packageManager.canRequestPackageInstalls()) install()
        else message = "Installation is still blocked. Allow installs from Spine to continue, or cancel."
    }

    AlertDialog(
        onDismissRequest = close,
        title = { Text("Spine ${release.tagName}") },
        text = {
            Text(message ?: when {
                ready != null -> "Update verified. Android will ask you to confirm installation. You may first need to allow installs from Spine."
                percent == 100 -> "Verifying the update…"
                else -> "Downloading from GitHub… $percent%"
            })
        },
        confirmButton = {
            if (ready != null) {
                TextButton(onClick = {
                    if (context.packageManager.canRequestPackageInstalls()) install()
                    else try {
                        permission.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}")))
                    } catch (_: Exception) {
                        message = "Open Android Settings → Install unknown apps and select Spine."
                    }
                }) { Text("Install update") }
            } else if (message != null) {
                TextButton(onClick = { percent = 0; message = null; attempt++ }) { Text("Retry") }
            }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } }
    )
}
