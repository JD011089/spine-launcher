package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Discovers all launchable apps via LauncherApps and stays reactively updated when apps
 * are installed, updated, or removed.
 */
class AppRepository(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val ownPackage = context.packageName

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageAdded(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageChanged(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
        override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
    }

    init {
        runCatching { launcherApps.registerCallback(callback) }
        refresh()
    }

    fun refresh() {
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val user = Process.myUserHandle()
                val activities = runCatching { launcherApps.getActivityList(null, user) }
                    .getOrDefault(emptyList())

                activities
                    .filter { it.applicationInfo.packageName != ownPackage }
                    .map { info ->
                        AppEntry(
                            packageName = info.applicationInfo.packageName,
                            activityName = info.componentName.className,
                            label = info.label?.toString()?.trim().orEmpty()
                                .ifEmpty { info.applicationInfo.packageName },
                            userHandle = info.user
                        )
                    }
                    .sortedBy { it.label.lowercase() }
            }
            _apps.value = loaded
        }
    }

    fun launchApp(app: AppEntry): Boolean {
        return runCatching {
            launcherApps.startMainActivity(app.componentName, app.userHandle, null, null)
            true
        }.getOrElse {
            runCatching {
                val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun dispose() {
        runCatching { launcherApps.unregisterCallback(callback) }
    }
}
