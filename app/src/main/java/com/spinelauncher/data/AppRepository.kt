package com.spinelauncher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Discovers all launchable apps via LauncherApps across Personal, Work Profile,
 * Android 15 Private Space, and Clone / Dual Messenger profiles, staying reactively
 * updated on installs, removals, and profile pause/lock transitions.
 */
class AppRepository(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
    private val ownPackage = context.packageName

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val _profiles = MutableStateFlow<List<DeviceProfileInfo>>(emptyList())
    val profiles: StateFlow<List<DeviceProfileInfo>> = _profiles.asStateFlow()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageAdded(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageChanged(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
        override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = refresh()
    }

    private val profileReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refresh()
        }
    }

    init {
        runCatching { launcherApps.registerCallback(callback) }
        registerProfileBroadcasts()
        refresh()
    }

    private fun registerProfileBroadcasts() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                addAction(Intent.ACTION_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_PROFILE_UNAVAILABLE)
                addAction(Intent.ACTION_PROFILE_ADDED)
                addAction(Intent.ACTION_PROFILE_REMOVED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                addAction(Intent.ACTION_PROFILE_ACCESSIBLE)
                addAction(Intent.ACTION_PROFILE_INACCESSIBLE)
            }
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                profileReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }
    }

    private fun classifyProfile(profile: UserHandle, primaryUser: UserHandle): AppProfileType {
        if (profile == primaryUser) return AppProfileType.PERSONAL

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            val userType = runCatching { launcherApps.getLauncherUserInfo(profile)?.userType }.getOrNull()
            when (userType) {
                UserManager.USER_TYPE_PROFILE_PRIVATE -> return AppProfileType.PRIVATE
                UserManager.USER_TYPE_PROFILE_MANAGED -> return AppProfileType.WORK
                UserManager.USER_TYPE_PROFILE_CLONE -> return AppProfileType.OTHER
            }
        }

        // On Android 12-14, secondary profiles exposed to launchers are Work Profiles
        // (or Dual Messenger / Clone). Treat managed/secondary profiles as Work by default.
        return AppProfileType.WORK
    }

    fun refresh() {
        scope.launch {
            val (loadedApps, loadedProfiles) = withContext(Dispatchers.IO) {
                val primaryUser = Process.myUserHandle()
                val discoveredHandles = LinkedHashSet<UserHandle>().apply {
                    add(primaryUser)
                    runCatching { launcherApps.profiles }.getOrNull()?.let { addAll(it) }
                    runCatching { userManager?.userProfiles }.getOrNull()?.let { addAll(it) }
                }

                val allEntries = mutableListOf<AppEntry>()
                val profileInfos = mutableListOf<DeviceProfileInfo>()

                for (profile in discoveredHandles) {
                    val profileType = classifyProfile(profile, primaryUser)
                    val isSecondary = profileType != AppProfileType.PERSONAL
                    val isQuiet = if (isSecondary) {
                        runCatching { userManager?.isQuietModeEnabled(profile) == true }.getOrDefault(false)
                    } else false

                    val activities = runCatching { launcherApps.getActivityList(null, profile) }
                        .getOrDefault(emptyList())
                    var count = 0
                    activities
                        .filter { it.applicationInfo.packageName != ownPackage }
                        .forEach { info ->
                            val baseLabel = info.label?.toString()?.trim().orEmpty()
                                .ifEmpty { info.applicationInfo.packageName }
                            allEntries.add(
                                AppEntry(
                                    packageName = info.applicationInfo.packageName,
                                    activityName = info.componentName.className,
                                    label = baseLabel,
                                    userHandle = info.user,
                                    originalLabel = baseLabel,
                                    isWorkProfile = isSecondary,
                                    profileType = profileType
                                )
                            )
                            count++
                        }

                    // Keep secondary profile visible even when locked/paused (count may be 0 for locked Private Space)
                    if (profileType == AppProfileType.PERSONAL || count > 0 || isQuiet || profileType == AppProfileType.PRIVATE) {
                        profileInfos.add(
                            DeviceProfileInfo(
                                type = profileType,
                                userHandle = profile,
                                isQuietMode = isQuiet,
                                appCount = count
                            )
                        )
                    }
                }

                // Merge multiple handles of the same AppProfileType into ordered unique profile entries
                val orderedTypes = listOf(
                    AppProfileType.PERSONAL,
                    AppProfileType.WORK,
                    AppProfileType.PRIVATE,
                    AppProfileType.OTHER
                )
                val mergedProfiles = orderedTypes.mapNotNull { type ->
                    val matching = profileInfos.filter { it.type == type }
                    if (matching.isEmpty()) null
                    else DeviceProfileInfo(
                        type = type,
                        userHandle = matching.first().userHandle,
                        isQuietMode = matching.all { it.isQuietMode },
                        appCount = matching.sumOf { it.appCount }
                    )
                }

                allEntries.sortedBy { it.label.lowercase() } to mergedProfiles
            }
            _apps.value = loadedApps
            _profiles.value = loadedProfiles
        }
    }

    /**
     * Requests Android to pause/resume Work Profile or lock/unlock Private Space.
     * Requires Spine to be the default Home launcher on Android 9+.
     */
    fun setProfileQuietMode(profileType: AppProfileType, enableQuietMode: Boolean): Boolean {
        val handle = _profiles.value.firstOrNull { it.type == profileType }?.userHandle ?: return false
        val ok = runCatching {
            userManager?.requestQuietModeEnabled(enableQuietMode, handle) ?: false
        }.getOrDefault(false)
        if (ok) {
            refresh()
        }
        return ok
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

    fun openAppInfo(app: AppEntry) {
        val opened = runCatching {
            launcherApps.startAppDetailsActivity(app.componentName, app.userHandle, null, null)
            true
        }.getOrDefault(false)
        if (!opened) {
            openAppInfo(app.packageName)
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

    fun uninstallApp(app: AppEntry) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}")).apply {
                putExtra(Intent.EXTRA_USER, app.userHandle)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun uninstallApp(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun dispose() {
        runCatching { launcherApps.unregisterCallback(callback) }
        runCatching { context.unregisterReceiver(profileReceiver) }
    }
}
