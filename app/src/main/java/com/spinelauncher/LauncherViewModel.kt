package com.spinelauncher

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.VibratorManager
import android.provider.CalendarContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.spinelauncher.data.AppEntry
import com.spinelauncher.data.AppProfileType
import com.spinelauncher.data.AppLanguage
import com.spinelauncher.data.AppRepository
import com.spinelauncher.data.CalendarEventGlance
import com.spinelauncher.data.CanvasMode
import com.spinelauncher.data.ClockBatteryState
import com.spinelauncher.data.ContactSearchResult
import com.spinelauncher.data.DeckConfig
import com.spinelauncher.data.DeckResolver
import com.spinelauncher.data.DeviceProfileInfo
import com.spinelauncher.data.DockSlotTarget
import com.spinelauncher.data.FocusTask
import com.spinelauncher.data.GitHubUpdateChecker
import com.spinelauncher.data.GlanceRepository
import com.spinelauncher.data.IconColorStyle
import com.spinelauncher.data.IconPackInfo
import com.spinelauncher.data.IconRenderStyle
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.LauncherPrefs
import com.spinelauncher.data.MindfulPauseRequest
import com.spinelauncher.data.MonochromeIconCache
import com.spinelauncher.data.NotificationPeekItem
import com.spinelauncher.data.NowPlayingInfo
import com.spinelauncher.data.PackStore
import com.spinelauncher.data.PackStoreState
import com.spinelauncher.data.PreferencesRepository
import com.spinelauncher.data.QuickActionType
import com.spinelauncher.data.RailSide
import com.spinelauncher.data.SearchEngine
import com.spinelauncher.data.ShortcutSearchResult
import com.spinelauncher.data.SmartDeckController
import com.spinelauncher.data.SpineBackupCodec
import com.spinelauncher.data.SpineI18n
import com.spinelauncher.data.SpineWidgetHostManager
import com.spinelauncher.data.StorePackEntry
import com.spinelauncher.data.StudioMoodPreset
import com.spinelauncher.data.StudioWallpaper
import com.spinelauncher.data.StudioWallpaperManager
import com.spinelauncher.data.StudioWallpaperTarget
import com.spinelauncher.data.TempUnit
import com.spinelauncher.data.ThemeMode
import com.spinelauncher.data.TorchController
import com.spinelauncher.data.UniversalSearchRepository
import com.spinelauncher.data.UpdateCheckResult
import com.spinelauncher.data.UsagePulseRepository
import com.spinelauncher.data.WeatherGlance
import com.spinelauncher.data.WeatherReport
import com.spinelauncher.data.WeatherStatus
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import com.spinelauncher.data.WeatherRepository
import com.spinelauncher.service.AccessibilityBridge
import com.spinelauncher.service.NotificationStateHub
import com.spinelauncher.service.SpineNotificationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val allApps: List<AppEntry> = emptyList(),
    val deviceProfiles: List<DeviceProfileInfo> = emptyList(),
    val visibleProfileTabs: List<DeviceProfileInfo> = emptyList(),
    val activeDrawerProfile: AppProfileType = AppProfileType.PERSONAL,
    val activeProfileInfo: DeviceProfileInfo? = null,
    val isViewingHiddenProfile: Boolean = false,
    val drawerScopeApps: List<AppEntry> = emptyList(),
    val secretRevealedProfiles: List<DeviceProfileInfo> = emptyList(),
    val t9SecretRevealedProfiles: List<DeviceProfileInfo> = emptyList(),
    val installedIconPacks: List<IconPackInfo> = emptyList(),
    val decks: List<DeckConfig> = emptyList(),
    val activeDeckIndex: Int = 0,
    val activeDeckApps: List<AppEntry> = emptyList(),
    val activeDeckUpperApps: List<AppEntry> = emptyList(),
    val pinnedAnchorApps: List<AppEntry> = emptyList(),
    val frequentApps: List<AppEntry> = emptyList(),
    val prefs: LauncherPrefs = LauncherPrefs(),
    val isLightMode: Boolean = false,
    val clockBattery: ClockBatteryState = ClockBatteryState(),
    val weather: WeatherGlance? = null,
    val weatherStatus: WeatherStatus = WeatherStatus.LOADING,
    val nowPlaying: NowPlayingInfo? = null,
    val preferredMusicApp: AppEntry? = null,
    val isPickingPreferredMusicApp: Boolean = false,
    val preferredWeatherAppLabel: String? = null,
    val isPickingPreferredWeatherApp: Boolean = false,
    val nextEvent: CalendarEventGlance? = null,
    val upcomingEvents: List<CalendarEventGlance> = emptyList(),
    val notificationsByPackage: Map<String, NotificationPeekItem> = emptyMap(),
    val profileCounts: com.spinelauncher.data.ProfileCounts = emptyMap(),
    val unreadCountsByPackage: Map<String, Int> = emptyMap(),
    val otherDeckAlerts: List<com.spinelauncher.data.OffScreenDeckAlert> = emptyList(),
    val unreadCountByDeckIndex: Map<Int, Int> = emptyMap(),
    val activeStudioWallpaper: StudioWallpaper = StudioWallpaper.SUNLIT_ATRIUM,
    val hasCustomDayPhoto: Boolean = false,
    val hasCustomNightPhoto: Boolean = false,
    val wallpaperMood: com.spinelauncher.data.WallpaperMoodAnalysis? = null,
    val activeAlerts: List<NotificationPeekItem> = emptyList(),
    val notificationServiceConnected: Boolean = false,
    val accessibilityConnected: Boolean = false,
    val usageAccessConnected: Boolean = false,
    val calendarGranted: Boolean = false,
    val contactsGranted: Boolean = false,
    val locationGranted: Boolean = false,
    val isDefaultHome: Boolean = false,
    val isGoogleAppInstalled: Boolean = true,
    val bluetoothAudioConnected: Boolean = false,
    val isTorchOn: Boolean = false,
    val timerSecondsRemaining: Int = 15 * 60,
    val isTimerRunning: Boolean = false,
    val isEditingQuickNote: Boolean = false,
    val isAddingFocusTask: Boolean = false,
    val isAlertDigestOpen: Boolean = false,
    val mindfulPauseRequest: MindfulPauseRequest? = null,
    val expandedSubTrayAppId: String? = null,
    val subTrayApps: List<AppEntry> = emptyList(),
    val subTrayShortcuts: List<ShortcutSearchResult> = emptyList(),
    val isDrawerOpen: Boolean = false,
    val activeScrubberLetter: Char = 'A',
    val searchQuery: String = "",
    val filteredDrawerApps: List<AppEntry> = emptyList(),
    val contactResults: List<ContactSearchResult> = emptyList(),
    val t9ContactResults: List<ContactSearchResult> = emptyList(),
    val shortcutResults: List<ShortcutSearchResult> = emptyList(),
    val instantMathResult: String? = null,
    val instantUnitResult: String? = null,
    val isSettingsOpen: Boolean = false,
    val editingDeckIndex: Int? = null,
    val renamingDeckId: String? = null,
    val editingSubTrayAppId: String? = null,
    val editingDockSlotKey: String? = null,
    val renamingAppId: String? = null,
    val managingAnchors: Boolean = false,
    val managingMindfulApps: Boolean = false,
    val managingHiddenApps: Boolean = false,
    val appVersionName: String = "2.3.0",
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.Idle,
    val isApplyingWallpaper: Boolean = false,
    val deviceEcosystem: com.spinelauncher.data.DeviceEcosystemState = com.spinelauncher.data.DeviceEcosystemState(),
    val isShareSetupOpen: Boolean = false,
    val statusMessage: String? = null
)

private data class InteractionState(
    val expandedSubTrayAppId: String? = null,
    val isDrawerOpen: Boolean = false,
    val activeDrawerProfile: AppProfileType = AppProfileType.PERSONAL,
    val temporarilyRevealedProfiles: Set<AppProfileType> = emptySet(),
    val activeScrubberLetter: Char = 'A',
    val searchQuery: String = "",
    val t9Digits: String = "",
    val isSettingsOpen: Boolean = false,
    val isPickingPreferredMusicApp: Boolean = false,
    val isPickingPreferredWeatherApp: Boolean = false,
    val editingDeckIndex: Int? = null,
    val renamingDeckId: String? = null,
    val editingSubTrayAppId: String? = null,
    val editingDockSlotKey: String? = null,
    val renamingAppId: String? = null,
    val managingAnchors: Boolean = false,
    val managingMindfulApps: Boolean = false,
    val managingHiddenApps: Boolean = false,
    val isEditingQuickNote: Boolean = false,
    val isAddingFocusTask: Boolean = false,
    val isAlertDigestOpen: Boolean = false,
    val isShareSetupOpen: Boolean = false,
    val mindfulPauseRequest: MindfulPauseRequest? = null,
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.Idle,
    val isApplyingWallpaper: Boolean = false,
    val hasCustomDayPhoto: Boolean = false,
    val hasCustomNightPhoto: Boolean = false,
    val statusMessage: String? = null
)

private data class TimerState(
    val secondsRemaining: Int = 15 * 60,
    val isRunning: Boolean = false,
    val endTimeMillis: Long? = null
)

private data class PermissionSnapshot(
    val usageAccess: Boolean = false,
    val calendarGranted: Boolean = false,
    val contactsGranted: Boolean = false,
    val locationGranted: Boolean = false,
    val isDefaultHome: Boolean = false,
    val isGoogleAppInstalled: Boolean = true
)

private data class SearchExtras(
    val contacts: List<ContactSearchResult> = emptyList(),
    val t9Contacts: List<ContactSearchResult> = emptyList(),
    val shortcuts: List<ShortcutSearchResult> = emptyList(),
    val subTrayShortcuts: List<ShortcutSearchResult> = emptyList()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = AppRepository(application, viewModelScope)
    private val prefsRepo = PreferencesRepository(application)
    private val glanceRepo = GlanceRepository(application, viewModelScope)
    private val weatherRepo = WeatherRepository(application)
    private val smartDeckController = SmartDeckController(application)
    private val universalSearchRepo = UniversalSearchRepository(application)
    private val torchController = TorchController(application)
    private val usagePulseRepo = UsagePulseRepository(application)
    private val deviceEcosystemRepo = com.spinelauncher.data.DeviceEcosystemRepository(application)
    val widgetHostManager = SpineWidgetHostManager(application)
    val iconCache = MonochromeIconCache(application)

    private val installedVersionName: String = runCatching {
        application.packageManager.getPackageInfo(application.packageName, 0).versionName ?: "2.3.0"
    }.getOrDefault("2.3.0")

    private val interaction = MutableStateFlow(InteractionState())
    private val searchExtras = MutableStateFlow(SearchExtras())
    private val installedPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    private val _packStoreState = MutableStateFlow(PackStoreState())
    val packStoreState: StateFlow<PackStoreState> = _packStoreState.asStateFlow()
    private val timerState = MutableStateFlow(TimerState())
    private val permissionState = MutableStateFlow(readPermissionSnapshot())
    private val systemDarkMode = MutableStateFlow(readSystemDarkMode())
    private var searchJob: Job? = null
    private var t9SearchJob: Job? = null
    private var subTrayShortcutJob: Job? = null
    private var timerJob: Job? = null
    private var statusToastJob: Job? = null
    private var wallpaperSyncJob: Job? = null
    private var updateCheckJob: Job? = null
    private var packDownloadJob: Job? = null
    private var lastAutoSuggestedDeck: Int? = null
    private var launchAfterMusicPick: Boolean = false
    private var launchAfterWeatherPick: Boolean = false

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            if (action == Intent.ACTION_PACKAGE_ADDED ||
                action == Intent.ACTION_PACKAGE_REPLACED ||
                action == Intent.ACTION_PACKAGE_REMOVED ||
                action == Intent.ACTION_PACKAGE_CHANGED
            ) {
                viewModelScope.launch {
                    iconCache.invalidateIconPackCache()
                    installedPacks.value = iconCache.discoverIconPacks()
                    val currentPacks = _packStoreState.value.packs
                    if (currentPacks.isNotEmpty()) {
                        val versions = PackStore.queryInstalledPackVersions(getApplication(), currentPacks)
                        _packStoreState.update { it.copy(installedVersions = versions) }
                    }
                }
            }
        }
    }

    private var lastAutoAppliedLightMode: Boolean? = null
    private val customPhotoMoods = MutableStateFlow<Pair<com.spinelauncher.data.WallpaperMoodAnalysis?, com.spinelauncher.data.WallpaperMoodAnalysis?>>(null to null)

    private fun readSystemDarkMode(): Boolean {
        val nightFlags = getApplication<Application>().resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return nightFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    fun setSystemDarkMode(isDark: Boolean) {
        if (systemDarkMode.value != isDark) {
            systemDarkMode.value = isDark
            maybeAutoSyncDayNightWallpaper(isLight = !isDark)
        }
    }

    private fun resolveActiveStudioWallpaper(prefs: LauncherPrefs, isLight: Boolean): StudioWallpaper =
        if (prefs.themeMode == ThemeMode.AUTO_WALLPAPER && prefs.autoDayNightWallpaperPair) {
            if (isLight) prefs.lightStudioWallpaper else prefs.darkStudioWallpaper
        } else {
            prefs.studioWallpaper
        }

    private fun resolveEffectiveLightMode(prefs: LauncherPrefs): Boolean = when (prefs.themeMode) {
        ThemeMode.LIGHT -> true
        ThemeMode.DARK -> false
        ThemeMode.AUTO_WALLPAPER -> !systemDarkMode.value
    }

    private fun maybeAutoSyncDayNightWallpaper(isLight: Boolean) {
        val prefs = uiState.value.prefs
        if (prefs.themeMode != ThemeMode.AUTO_WALLPAPER) return
        if (lastAutoAppliedLightMode == isLight) return
        lastAutoAppliedLightMode = isLight
        val ctx = getApplication<Application>()
        val target = prefs.studioWallpaperTarget
        if (prefs.useSystemWallpaper) {
            if (prefs.autoDayNightWallpaperPair &&
                StudioWallpaperManager.hasCustomPhotoWallpaper(ctx, isDay = isLight)
            ) {
                wallpaperSyncJob?.cancel()
                wallpaperSyncJob = viewModelScope.launch {
                    StudioWallpaperManager.applyCustomPhotoWallpaper(ctx, isDay = isLight, target = target)
                }
            }
        } else {
            val wp = resolveActiveStudioWallpaper(prefs, isLight)
            val syncTarget = if (target == StudioWallpaperTarget.BOTH) StudioWallpaperTarget.BOTH else StudioWallpaperTarget.HOME_ONLY
            syncStudioWallpaperToAndroid(wallpaper = wp, isLight = isLight, target = syncTarget, showToast = false)
        }
    }

    private fun maybeResyncStaleStudioWallpaper(prefs: LauncherPrefs) {
        if (prefs.useSystemWallpaper) return
        val ctx = getApplication<Application>()
        val isLight = resolveEffectiveLightMode(prefs)
        val activeWp = resolveActiveStudioWallpaper(prefs, isLight)
        val syncTarget = if (prefs.studioWallpaperTarget == StudioWallpaperTarget.BOTH) {
            StudioWallpaperTarget.BOTH
        } else {
            StudioWallpaperTarget.HOME_ONLY
        }
        val expectedStamp = StudioWallpaperManager.buildSyncStamp(activeWp, isLight, syncTarget)
        if (StudioWallpaperManager.getLastSyncedStamp(ctx) != expectedStamp) {
            syncStudioWallpaperToAndroid(
                wallpaper = activeWp,
                isLight = isLight,
                target = syncTarget,
                showToast = false
            )
        }
    }

    init {
        val ctx = getApplication<Application>()
        SpineI18n.init(ctx)
        interaction.value = interaction.value.copy(
            hasCustomDayPhoto = StudioWallpaperManager.hasCustomPhotoWallpaper(ctx, isDay = true),
            hasCustomNightPhoto = StudioWallpaperManager.hasCustomPhotoWallpaper(ctx, isDay = false)
        )
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                customPhotoMoods.value = StudioWallpaperManager.analyzeCustomPhotoWallpaper(ctx, isDay = true) to
                    StudioWallpaperManager.analyzeCustomPhotoWallpaper(ctx, isDay = false)
            }
        }
        SpineNotificationService.ensureBoundOrRefresh(ctx)

        viewModelScope.launch {
            prefsRepo.ensureV22ThumbArcMigration()
        }

        viewModelScope.launch {
            prefsRepo.prefs.map { it.weatherCity to it.tempUnit }.distinctUntilChanged()
                .collectLatest { (city, unit) -> weatherRepo.refreshIfNeeded(city, unit) }
        }

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(
                ctx,
                packageChangeReceiver,
                pkgFilter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }

        viewModelScope.launch {
            installedPacks.value = iconCache.discoverIconPacks()
        }
        refreshPackStore()

        viewModelScope.launch {
            prefsRepo.prefs.collect { prefs ->
                val prevEs = SpineI18n.currentIsSpanish
                val nowEs = SpineI18n.setActiveLanguage(prefs.appLanguage)
                if (prevEs != nowEs) {
                    glanceRepo.refreshNow()
                }
                smartDeckController.setUseBluetoothForChill(prefs.smartAutoDecksUseBluetooth)
                maybeResyncStaleStudioWallpaper(prefs)
            }
        }

        viewModelScope.launch {
            combine(
                prefsRepo.prefs,
                smartDeckController.suggestedDeckIndex
            ) { prefs, suggested -> prefs.smartAutoDecks to suggested }
                .collect { (enabled, suggested) ->
                    if (enabled && suggested != lastAutoSuggestedDeck) {
                        lastAutoSuggestedDeck = suggested
                        prefsRepo.setActiveDeckIndex(suggested)
                    } else if (!enabled) {
                        lastAutoSuggestedDeck = null
                    }
                }
        }
    }

    private fun readPermissionSnapshot(): PermissionSnapshot {
        val ctx = getApplication<Application>()
        val pm = ctx.packageManager
        val cal = ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        val contacts = ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val loc = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val isHome = runCatching {
            val rm = ctx.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
                rm.isRoleHeld(RoleManager.ROLE_HOME)
            } else {
                val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                val resolved = pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
                resolved?.activityInfo?.packageName == ctx.packageName
            }
        }.getOrDefault(false)
        val hasGoogleApp = runCatching {
            pm.getLaunchIntentForPackage("com.google.android.googlequicksearchbox") != null
        }.getOrDefault(false)

        return PermissionSnapshot(
            usageAccess = usagePulseRepo.hasUsageAccess(),
            calendarGranted = cal,
            contactsGranted = contacts,
            locationGranted = loc,
            isDefaultHome = isHome,
            isGoogleAppInstalled = hasGoogleApp
        )
    }

    private val appsAndProfilesFlow = combine(
        appRepo.apps,
        appRepo.profiles
    ) { apps, profiles -> apps to profiles }

    private val coreDataFlow = combine(
        appsAndProfilesFlow,
        prefsRepo.prefs,
        glanceRepo.clockBattery,
        glanceRepo.upcomingEvents,
        systemDarkMode
    ) { (apps, profiles), prefs, clockBattery, upcomingEvents, isSystemDark ->
        CoreSnapshot(apps, profiles, prefs, clockBattery, upcomingEvents, !isSystemDark)
    }

    private val notificationsBundleFlow = combine(
        NotificationStateHub.notificationsByPackage,
        NotificationStateHub.activeAlerts,
        NotificationStateHub.unreadCountsByPackage
    ) { byPkg, alerts, counts -> Triple(byPkg, alerts, counts) }

    private val liveSignalsFlow = combine(
        notificationsBundleFlow,
        NotificationStateHub.nowPlaying,
        NotificationStateHub.isConnected,
        weatherRepo.weather,
        NotificationStateHub.profileCounts
    ) { notifBundle, media, connected, weather, scoped ->
        LiveSignals(
            notifications = notifBundle.first,
            activeAlerts = notifBundle.second,
            unreadCounts = notifBundle.third,
            profileCounts = scoped,
            nowPlaying = media,
            connected = connected,
            weather = weather
        )
    }

    private val permsAndEcosystemFlow = combine(
        permissionState,
        deviceEcosystemRepo.state,
        glanceRepo.wallpaperMood,
        customPhotoMoods
    ) { perms, eco, sysMood, photoMoods ->
        WallpaperAndPerms(perms, eco, sysMood, photoMoods)
    }

    private val hardwareFlow = combine(
        torchController.isTorchOn,
        timerState,
        installedPacks,
        AccessibilityBridge.isEnabled,
        permsAndEcosystemFlow
    ) { torchOn, timer, packs, accessibility, wp ->
        HardwareSignals(torchOn, timer, packs, accessibility, wp.perms, wp.eco, wp.sysMood, wp.photoMoods)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        coreDataFlow,
        liveSignalsFlow,
        interaction,
        searchExtras,
        hardwareFlow
    ) { core, live, ui, extras, hw ->
        // Apply custom app nicknames consistently everywhere while preserving originalLabel for search
        val aliasedApps = core.apps
            .map { app ->
                val nick = core.prefs.appNicknames[app.id]?.trim()
                if (!nick.isNullOrEmpty()) app.copy(label = nick, originalLabel = app.originalLabel) else app
            }
            .sortedBy { it.label.lowercase() }

        val hiddenProfiles = core.prefs.hiddenProfileTypes()
        val availableProfileTypes = core.profiles.map { it.type }.toSet()

        val candidateTabs = core.profiles.filter { profile ->
            profile.type == AppProfileType.PERSONAL ||
                profile.type !in hiddenProfiles ||
                profile.type in ui.temporarilyRevealedProfiles
        }
        val showProfileTabs = (core.prefs.separateProfilesInDrawer || ui.temporarilyRevealedProfiles.isNotEmpty()) &&
            candidateTabs.size > 1
        val visibleProfileTabs = if (showProfileTabs) candidateTabs else emptyList()

        val effectiveActiveProfile = if (showProfileTabs && candidateTabs.any { it.type == ui.activeDrawerProfile }) {
            ui.activeDrawerProfile
        } else {
            AppProfileType.PERSONAL
        }
        val activeProfileInfo = core.profiles.firstOrNull { it.type == effectiveActiveProfile }
        val isViewingHiddenProfile = effectiveActiveProfile in hiddenProfiles

        // Scope drawer apps strictly to the active tab when separated (or viewing a revealed hidden profile),
        // and exclude hidden profiles when merged so hidden profiles never leak into Personal lists/search.
        val drawerScopeApps = if (isViewingHiddenProfile || showProfileTabs) {
            aliasedApps.filter { it.profileType == effectiveActiveProfile }
        } else {
            aliasedApps.filter { it.profileType !in hiddenProfiles }
        }

        val appsById = aliasedApps.associateBy { it.id }
        val decks = DeckResolver.resolveDecks(
            allApps = aliasedApps,
            customDecks = core.prefs.customDecks,
            customDeckNames = core.prefs.customDeckNames,
            hiddenProfiles = hiddenProfiles
        )
        val deckIdx = core.prefs.activeDeckIndex.coerceIn(0, (decks.size - 1).coerceAtLeast(0))
        val rawDeckIds = decks.getOrNull(deckIdx)?.appIds.orEmpty()
        val (upperIds, anchorIds) = DeckResolver.partitionWithAnchors(
            deckAppIds = rawDeckIds,
            anchorIds = core.prefs.pinnedAnchorIds,
            validAppIds = appsById.keys
        )
        val activeDeckUpperApps = upperIds.mapNotNull { appsById[it] }
        val pinnedAnchorApps = anchorIds.mapNotNull { appsById[it] }
        val activeDeckApps = activeDeckUpperApps + pinnedAnchorApps

        val visibleApps = drawerScopeApps.filter { it.id !in core.prefs.hiddenAppIds }
        val frequent = visibleApps
            .sortedWith(compareByDescending<AppEntry> { core.prefs.launchCounts[it.id] ?: 0 }.thenBy { it.label.lowercase() })
            .take(4)

        val subTrayTarget = ui.expandedSubTrayAppId?.let { appsById[it] }
        val subTrayApps = if (subTrayTarget != null) {
            DeckResolver.resolveSubTray(subTrayTarget, aliasedApps, core.prefs.customSubTrays)
        } else emptyList()

        val isLight = when (core.prefs.themeMode) {
            ThemeMode.LIGHT -> true
            ThemeMode.DARK -> false
            ThemeMode.AUTO_WALLPAPER -> core.wallpaperLight
        }

        val filtered = SearchEngine.filterApps(
            apps = drawerScopeApps,
            query = ui.searchQuery,
            launchCounts = core.prefs.launchCounts,
            hiddenAppIds = core.prefs.hiddenAppIds
        )

        val secretRevealedProfiles = SearchEngine.detectSecretProfileReveal(
            query = ui.searchQuery,
            hiddenProfiles = hiddenProfiles,
            availableProfiles = availableProfileTypes
        ).mapNotNull { type -> core.profiles.firstOrNull { it.type == type } }

        val t9SecretRevealedProfiles = SearchEngine.detectSecretProfileRevealT9(
            digits = ui.t9Digits,
            hiddenProfiles = hiddenProfiles,
            availableProfiles = availableProfileTypes
        ).mapNotNull { type -> core.profiles.firstOrNull { it.type == type } }

        val otherDeckAlerts = if (core.prefs.showOtherDeckAlerts) {
            DeckResolver.computeOtherDeckAlerts(
                decks = decks,
                activeDeckIndex = deckIdx,
                appsById = appsById,
                unreadCountsByPackage = live.unreadCounts,
                hiddenProfiles = hiddenProfiles
            )
        } else {
            emptyList()
        }
        val unreadCountByDeckIndex = otherDeckAlerts.associate { it.deckIndex to it.unreadCount }
        val activeStudioWallpaper = if (core.prefs.themeMode == ThemeMode.AUTO_WALLPAPER && core.prefs.autoDayNightWallpaperPair) {
            if (isLight) core.prefs.lightStudioWallpaper else core.prefs.darkStudioWallpaper
        } else {
            core.prefs.studioWallpaper
        }

        LauncherUiState(
            allApps = aliasedApps,
            deviceProfiles = core.profiles,
            visibleProfileTabs = visibleProfileTabs,
            activeDrawerProfile = effectiveActiveProfile,
            activeProfileInfo = activeProfileInfo,
            isViewingHiddenProfile = isViewingHiddenProfile,
            drawerScopeApps = drawerScopeApps,
            secretRevealedProfiles = secretRevealedProfiles,
            t9SecretRevealedProfiles = t9SecretRevealedProfiles,
            installedIconPacks = hw.packs,
            decks = decks,
            activeDeckIndex = deckIdx,
            activeDeckApps = activeDeckApps,
            activeDeckUpperApps = activeDeckUpperApps,
            pinnedAnchorApps = pinnedAnchorApps,
            frequentApps = frequent,
            prefs = core.prefs,
            isLightMode = isLight,
            clockBattery = core.clockBattery,
            weather = live.weather.glance,
            weatherStatus = live.weather.status,
            nowPlaying = live.nowPlaying,
            preferredMusicApp = core.prefs.preferredMusicAppId?.let { appsById[it] },
            isPickingPreferredMusicApp = ui.isPickingPreferredMusicApp,
            preferredWeatherAppLabel = when (val wxId = core.prefs.preferredWeatherAppId) {
                null -> null
                LauncherPrefs.GOOGLE_WEATHER_APP_ID -> "Google Weather"
                else -> appsById[wxId]?.label
            },
            isPickingPreferredWeatherApp = ui.isPickingPreferredWeatherApp,
            nextEvent = core.upcomingEvents.firstOrNull(),
            upcomingEvents = core.upcomingEvents,
            notificationsByPackage = live.notifications,
            profileCounts = live.profileCounts,
            unreadCountsByPackage = live.unreadCounts,
            otherDeckAlerts = otherDeckAlerts,
            unreadCountByDeckIndex = unreadCountByDeckIndex,
            activeStudioWallpaper = activeStudioWallpaper,
            hasCustomDayPhoto = ui.hasCustomDayPhoto,
            hasCustomNightPhoto = ui.hasCustomNightPhoto,
            wallpaperMood = (if (isLight) hw.photoMoods.first else hw.photoMoods.second)
                ?.takeIf { core.prefs.autoDayNightWallpaperPair && core.prefs.useSystemWallpaper }
                ?: hw.sysMood,
            activeAlerts = live.activeAlerts,
            notificationServiceConnected = live.connected,
            accessibilityConnected = hw.accessibility,
            usageAccessConnected = hw.perms.usageAccess,
            calendarGranted = hw.perms.calendarGranted,
            contactsGranted = hw.perms.contactsGranted,
            locationGranted = hw.perms.locationGranted,
            isDefaultHome = hw.perms.isDefaultHome,
            isGoogleAppInstalled = hw.perms.isGoogleAppInstalled,
            bluetoothAudioConnected = smartDeckController.bluetoothAudioConnected.value,
            isTorchOn = hw.torchOn,
            timerSecondsRemaining = hw.timer.secondsRemaining,
            isTimerRunning = hw.timer.isRunning,
            isEditingQuickNote = ui.isEditingQuickNote,
            isAddingFocusTask = ui.isAddingFocusTask,
            isAlertDigestOpen = ui.isAlertDigestOpen,
            mindfulPauseRequest = ui.mindfulPauseRequest,
            expandedSubTrayAppId = ui.expandedSubTrayAppId,
            subTrayApps = subTrayApps,
            subTrayShortcuts = if (subTrayTarget != null) extras.subTrayShortcuts else emptyList(),
            isDrawerOpen = ui.isDrawerOpen,
            activeScrubberLetter = ui.activeScrubberLetter,
            searchQuery = ui.searchQuery,
            filteredDrawerApps = filtered,
            contactResults = if (ui.searchQuery.isNotBlank()) extras.contacts else emptyList(),
            t9ContactResults = extras.t9Contacts,
            shortcutResults = if (ui.searchQuery.isNotBlank()) extras.shortcuts else emptyList(),
            instantMathResult = SearchEngine.evaluateMath(ui.searchQuery),
            instantUnitResult = SearchEngine.evaluateUnitConversion(ui.searchQuery),
            isSettingsOpen = ui.isSettingsOpen,
            editingDeckIndex = ui.editingDeckIndex,
            renamingDeckId = ui.renamingDeckId,
            editingSubTrayAppId = ui.editingSubTrayAppId,
            editingDockSlotKey = ui.editingDockSlotKey,
            renamingAppId = ui.renamingAppId,
            managingAnchors = ui.managingAnchors,
            managingMindfulApps = ui.managingMindfulApps,
            managingHiddenApps = ui.managingHiddenApps,
            appVersionName = installedVersionName,
            updateCheckResult = ui.updateCheckResult,
            isApplyingWallpaper = ui.isApplyingWallpaper,
            deviceEcosystem = hw.ecosystem,
            isShareSetupOpen = ui.isShareSetupOpen,
            statusMessage = ui.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherUiState(appVersionName = installedVersionName)
    )

    fun launchApp(app: AppEntry, bypassMindfulPause: Boolean = false) {
        if (!bypassMindfulPause && app.id in uiState.value.prefs.mindfulAppIds) {
            viewModelScope.launch {
                val (opens, minutes, hasAccess) = usagePulseRepo.getTodayPulse(app.packageName)
                permissionState.value = permissionState.value.copy(usageAccess = hasAccess)
                interaction.value = interaction.value.copy(
                    mindfulPauseRequest = MindfulPauseRequest(
                        app = app,
                        opensToday = opens,
                        minutesToday = minutes,
                        hasUsageAccess = hasAccess
                    ),
                    expandedSubTrayAppId = null,
                    isDrawerOpen = false,
                    activeDrawerProfile = AppProfileType.PERSONAL,
                    temporarilyRevealedProfiles = emptySet(),
                    searchQuery = "",
                    t9Digits = ""
                )
            }
            return
        }

        if (appRepo.launchApp(app)) {
            usagePulseRepo.recordLocalOpen(app.packageName)
            viewModelScope.launch { prefsRepo.recordLaunch(app.id) }
            interaction.value = interaction.value.copy(
                expandedSubTrayAppId = null,
                isDrawerOpen = false,
                activeDrawerProfile = AppProfileType.PERSONAL,
                temporarilyRevealedProfiles = emptySet(),
                isAlertDigestOpen = false,
                mindfulPauseRequest = null,
                searchQuery = "",
                t9Digits = ""
            )
            searchExtras.value = SearchExtras()
        }
    }

    fun confirmMindfulLaunch() {
        val pending = interaction.value.mindfulPauseRequest?.app ?: return
        interaction.value = interaction.value.copy(mindfulPauseRequest = null)
        launchApp(pending, bypassMindfulPause = true)
    }

    fun dismissMindfulPause() {
        interaction.value = interaction.value.copy(mindfulPauseRequest = null)
    }

    fun launchByPackage(packageName: String) {
        uiState.value.allApps.firstOrNull { it.packageName == packageName }?.let { launchApp(it) }
    }

    fun openMusicFallback() {
        uiState.value.preferredMusicApp?.let { preferred ->
            launchApp(preferred)
            return
        }
        val hints = listOf("spotify", "youtubemusic", "music", "tidal", "soundcloud", "podcasts")
        val app = uiState.value.allApps.firstOrNull { entry ->
            hints.any { h -> entry.packageName.lowercase().contains(h) || entry.label.lowercase().contains(h) }
        }
        if (app != null) launchApp(app) else setDrawerOpen(true)
    }

    fun openPreferredMusicAppOrPicker() {
        val current = uiState.value
        val activePkg = current.nowPlaying?.packageName
        if (!activePkg.isNullOrBlank()) {
            val activeApp = current.allApps.firstOrNull { it.packageName == activePkg }
            if (activeApp != null) {
                launchApp(activeApp)
                return
            }
        }
        val preferred = current.preferredMusicApp
        if (preferred != null) {
            launchApp(preferred)
        } else {
            openMusicAppPicker(launchOnSelect = true)
        }
    }

    fun openMusicAppPicker(launchOnSelect: Boolean = false) {
        launchAfterMusicPick = launchOnSelect
        interaction.value = interaction.value.copy(isPickingPreferredMusicApp = true)
    }

    fun selectPreferredMusicApp(app: AppEntry) {
        val shouldLaunch = launchAfterMusicPick
        launchAfterMusicPick = false
        interaction.value = interaction.value.copy(isPickingPreferredMusicApp = false)
        viewModelScope.launch {
            prefsRepo.setPreferredMusicAppId(app.id)
        }
        showStatusToast("Music app set to ${app.label} ✓")
        if (shouldLaunch) {
            launchApp(app)
        }
    }

    fun clearPreferredMusicApp() {
        launchAfterMusicPick = false
        interaction.value = interaction.value.copy(isPickingPreferredMusicApp = false)
        viewModelScope.launch {
            prefsRepo.setPreferredMusicAppId(null)
        }
        showStatusToast("Preferred music app cleared")
    }

    fun dismissMusicAppPicker() {
        launchAfterMusicPick = false
        interaction.value = interaction.value.copy(isPickingPreferredMusicApp = false)
    }

    fun openPreferredWeatherAppOrPicker() {
        val current = uiState.value
        when (val prefId = current.prefs.preferredWeatherAppId) {
            null -> openWeatherAppPicker(launchOnSelect = true)
            LauncherPrefs.GOOGLE_WEATHER_APP_ID -> launchGoogleWeather()
            else -> {
                val app = current.allApps.firstOrNull { it.id == prefId }
                if (app != null) {
                    launchApp(app)
                } else {
                    openWeatherAppPicker(launchOnSelect = true)
                }
            }
        }
    }

    fun openWeatherAppPicker(launchOnSelect: Boolean = false) {
        launchAfterWeatherPick = launchOnSelect
        interaction.value = interaction.value.copy(isPickingPreferredWeatherApp = true)
    }

    fun selectGoogleWeather() {
        val shouldLaunch = launchAfterWeatherPick
        launchAfterWeatherPick = false
        interaction.value = interaction.value.copy(isPickingPreferredWeatherApp = false)
        viewModelScope.launch {
            prefsRepo.setPreferredWeatherAppId(LauncherPrefs.GOOGLE_WEATHER_APP_ID)
        }
        showStatusToast("Weather app set to Google Weather ✓")
        if (shouldLaunch) {
            launchGoogleWeather()
        }
    }

    fun selectPreferredWeatherApp(app: AppEntry) {
        val shouldLaunch = launchAfterWeatherPick
        launchAfterWeatherPick = false
        interaction.value = interaction.value.copy(isPickingPreferredWeatherApp = false)
        viewModelScope.launch {
            prefsRepo.setPreferredWeatherAppId(app.id)
        }
        showStatusToast("Weather app set to ${app.label} ✓")
        if (shouldLaunch) {
            launchApp(app)
        }
    }

    fun clearPreferredWeatherApp() {
        launchAfterWeatherPick = false
        interaction.value = interaction.value.copy(isPickingPreferredWeatherApp = false)
        viewModelScope.launch {
            prefsRepo.setPreferredWeatherAppId(null)
        }
        showStatusToast("Preferred weather app cleared")
    }

    fun dismissWeatherAppPicker() {
        launchAfterWeatherPick = false
        interaction.value = interaction.value.copy(isPickingPreferredWeatherApp = false)
    }

    fun launchGoogleWeather() {
        // 1. Standalone Pixel Weather app if installed
        val pixelWeather = uiState.value.allApps.firstOrNull {
            it.packageName == "com.google.android.apps.weather"
        }
        if (pixelWeather != null) {
            launchApp(pixelWeather)
            return
        }

        val ctx = getApplication<Application>()
        val googlePkg = "com.google.android.googlequicksearchbox"

        // 2. Native Google Weather (Froggy) proxy inside the Google app (works on Samsung & most Android phones)
        val launchedProxy = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("dynact://velour/weather/ProxyActivity")).apply {
                setPackage(googlePkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            true
        }.getOrDefault(false)
        if (launchedProxy) return

        val city = uiState.value.prefs.weatherCity.trim()
        val query = if (city.isNotEmpty()) "weather ${Uri.encode(city)}" else "weather"
        val weatherUri = Uri.parse("https://www.google.com/search?q=$query")

        // 3. Google Weather card inside Google app
        val launchedGoogleSearch = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, weatherUri).apply {
                setPackage(googlePkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            true
        }.getOrDefault(false)
        if (launchedGoogleSearch) return

        // 4. Fallback to default browser
        val launchedBrowser = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, weatherUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!launchedBrowser) {
            showStatusToast("Could not open Google Weather")
        }
    }

    fun setExpressiveWidget(widget: com.spinelauncher.data.ExpressiveHomeWidget) {
        viewModelScope.launch {
            prefsRepo.setExpressiveWidget(widget)
            if (widget != com.spinelauncher.data.ExpressiveHomeWidget.NONE && uiState.value.prefs.canvasWidgetId > 0) {
                // Keep widget slot uncluttered by clearing any pinned system widget when choosing an M3 Expressive widget
                clearCanvasWidget()
            }
        }
        val msg = if (widget == com.spinelauncher.data.ExpressiveHomeWidget.NONE) {
            "Home widget cleared"
        } else {
            "${widget.title} widget added ✓"
        }
        showStatusToast(msg)
    }

    fun setCenterHubFace(face: com.spinelauncher.data.CenterHubFace) {
        viewModelScope.launch {
            prefsRepo.setCenterHubFace(face)
        }
    }

    fun cycleCenterHubFace(delta: Int) {
        val faces = com.spinelauncher.data.CenterHubFace.entries
        val currentIdx = faces.indexOf(uiState.value.prefs.centerHubFace).coerceAtLeast(0)
        val nextFace = faces[(currentIdx + delta + faces.size) % faces.size]
        setCenterHubFace(nextFace)
    }

    fun openCalendarEvent(startTimeMillis: Long?) {
        val ctx = getApplication<Application>()
        val targetMillis = startTimeMillis ?: System.currentTimeMillis()
        val opened = runCatching {
            val uri = ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(), targetMillis)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            true
        }.getOrDefault(false)

        if (!opened) {
            val calApp = uiState.value.allApps.firstOrNull {
                it.packageName.lowercase().contains("calendar") || it.label.lowercase().contains("calendar")
            }
            if (calApp != null) launchApp(calApp)
        }
    }

    fun refreshCircleWeather() = viewModelScope.launch {
        val prefs = prefsRepo.prefs.first()
        weatherRepo.refreshIfNeeded(prefs.weatherCity, prefs.tempUnit)
    }

    fun refreshWeatherOrOpenSettings() {
        val current = uiState.value
        if (current.weather == null && current.prefs.weatherCity.isBlank()) {
            setSettingsOpen(true)
        } else {
            refreshGlances(forceWeather = true)
        }
    }

    fun toggleTorch() {
        torchController.toggle()
    }

    fun toggleTimer() {
        val cur = timerState.value
        if (cur.isRunning) {
            timerJob?.cancel()
            val remaining = cur.endTimeMillis?.let {
                ((it - System.currentTimeMillis()) / 1_000L).toInt().coerceAtLeast(0)
            } ?: cur.secondsRemaining
            timerState.value = TimerState(secondsRemaining = remaining, isRunning = false, endTimeMillis = null)
        } else {
            val startSecs = if (cur.secondsRemaining <= 0) 15 * 60 else cur.secondsRemaining
            val targetEnd = System.currentTimeMillis() + startSecs * 1_000L
            timerState.value = TimerState(secondsRemaining = startSecs, isRunning = true, endTimeMillis = targetEnd)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (isActive) {
                    val end = timerState.value.endTimeMillis ?: break
                    val remaining = ((end - System.currentTimeMillis() + 500L) / 1_000L).toInt().coerceAtLeast(0)
                    if (remaining <= 0) {
                        timerState.value = TimerState(secondsRemaining = 0, isRunning = false, endTimeMillis = null)
                        notifyFocusTimerFinished()
                        break
                    } else {
                        timerState.value = TimerState(secondsRemaining = remaining, isRunning = true, endTimeMillis = end)
                    }
                    delay(1_000L)
                }
            }
        }
    }

    private fun syncWallClockTimer() {
        val cur = timerState.value
        if (!cur.isRunning || cur.endTimeMillis == null) return
        val remaining = ((cur.endTimeMillis - System.currentTimeMillis() + 500L) / 1_000L).toInt().coerceAtLeast(0)
        if (remaining <= 0) {
            timerJob?.cancel()
            timerState.value = TimerState(secondsRemaining = 0, isRunning = false, endTimeMillis = null)
            notifyFocusTimerFinished()
        } else {
            timerState.value = cur.copy(secondsRemaining = remaining)
        }
    }

    private fun notifyFocusTimerFinished() {
        showStatusToast("Focus session complete ✓")
        val ctx = getApplication<Application>()
        // Crisp double haptic pulse
        runCatching {
            val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 180, 110, 260), -1)
            )
        }
        // Best-effort local notification (works cleanly when notifications are permitted)
        runCatching {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return@runCatching
            val channelId = "spine_focus_timer"
            if (nm.getNotificationChannel(channelId) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(channelId, "Focus Timer", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val notif = Notification.Builder(ctx, channelId)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Focus session complete")
                .setContentText("Your 15-minute Spine focus timer finished.")
                .setAutoCancel(true)
                .build()
            nm.notify(9015, notif)
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerState.value = TimerState(secondsRemaining = 15 * 60, isRunning = false, endTimeMillis = null)
        showStatusToast("Focus timer reset to 15:00")
    }

    fun setTimerDurationMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 60)
        timerJob?.cancel()
        timerState.value = TimerState(secondsRemaining = clamped * 60, isRunning = false, endTimeMillis = null)
    }

    fun setEditingQuickNote(editing: Boolean) {
        interaction.value = interaction.value.copy(isEditingQuickNote = editing, isAddingFocusTask = false)
    }

    fun saveQuickNote(note: String) {
        interaction.value = interaction.value.copy(isEditingQuickNote = false)
        viewModelScope.launch { prefsRepo.setQuickNote(note.trim()) }
    }

    fun setAddingFocusTask(adding: Boolean) {
        interaction.value = interaction.value.copy(isAddingFocusTask = adding, isEditingQuickNote = false)
    }

    fun addFocusTask(text: String) {
        interaction.value = interaction.value.copy(isAddingFocusTask = false)
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val updated = listOf(FocusTask(id = UUID.randomUUID().toString().take(8), text = trimmed)) +
            uiState.value.prefs.focusTasks
        viewModelScope.launch { prefsRepo.saveFocusTasks(updated.take(6)) }
    }

    fun toggleFocusTask(id: String) {
        val updated = uiState.value.prefs.focusTasks.map { task ->
            if (task.id == id) task.copy(done = !task.done) else task
        }
        viewModelScope.launch { prefsRepo.saveFocusTasks(updated) }
    }

    fun deleteFocusTask(id: String) {
        val updated = uiState.value.prefs.focusTasks.filterNot { it.id == id }
        viewModelScope.launch { prefsRepo.saveFocusTasks(updated) }
    }

    fun cycleCanvasMode(delta: Int) {
        val pages = listOf(
            CanvasMode.TIMELINE,
            CanvasMode.MEDIA,
            CanvasMode.FOCUS,
            CanvasMode.WEATHER,
            CanvasMode.WIDGET
        )
        val curIdx = pages.indexOf(uiState.value.prefs.canvasMode).coerceAtLeast(0)
        val next = pages[(curIdx + delta + pages.size) % pages.size]
        setCanvasMode(next)
    }

    fun setCanvasMode(mode: CanvasMode) = viewModelScope.launch { prefsRepo.setCanvasMode(mode) }

    fun saveCanvasWidgetId(widgetId: Int) {
        val oldId = uiState.value.prefs.canvasWidgetId
        if (oldId > 0 && oldId != widgetId) {
            widgetHostManager.deleteWidgetId(oldId)
        }
        viewModelScope.launch {
            prefsRepo.setCanvasWidgetId(widgetId)
            if (widgetId > 0) {
                prefsRepo.setCanvasMode(CanvasMode.WIDGET)
                prefsRepo.setExpressiveWidget(com.spinelauncher.data.ExpressiveHomeWidget.NONE)
            }
        }
    }

    fun clearCanvasWidget() {
        val oldId = uiState.value.prefs.canvasWidgetId
        if (oldId > 0) widgetHostManager.deleteWidgetId(oldId)
        viewModelScope.launch { prefsRepo.setCanvasWidgetId(0) }
    }

    fun setShowAppLabels(show: Boolean) = viewModelScope.launch { prefsRepo.setShowAppLabels(show) }
    fun setUseBespokeVectors(enabled: Boolean) = viewModelScope.launch { prefsRepo.setUseBespokeVectors(enabled) }
    fun setHideStatusBar(hide: Boolean) = viewModelScope.launch { prefsRepo.setHideStatusBar(hide) }
    fun setHideDeckBar(hide: Boolean) = viewModelScope.launch { prefsRepo.setHideDeckBar(hide) }

    fun applyMoodPreset(preset: StudioMoodPreset) {
        viewModelScope.launch {
            prefsRepo.applyMoodPreset(preset)
            showStatusToast("Applied ${preset.title}")
        }
    }

    fun exportBackupJson(): String = SpineBackupCodec.exportToJson(uiState.value.prefs)

    fun importBackupJson(json: String): Boolean {
        val restored = SpineBackupCodec.importFromJson(json, uiState.value.prefs) ?: run {
            showStatusToast("Invalid Spine backup file")
            return false
        }
        viewModelScope.launch {
            prefsRepo.restoreFromBackup(restored)
            showStatusToast("Backup restored ✓")
        }
        return true
    }

    fun setAppLanguage(language: AppLanguage) {
        val nowEs = SpineI18n.setActiveLanguage(language)
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language)
            glanceRepo.refreshNow()
            showStatusToast(SpineI18n.t("Language updated ✓", nowEs))
        }
    }

    fun setClockStyle(style: com.spinelauncher.data.ClockStyle) {
        viewModelScope.launch {
            prefsRepo.setClockStyle(style)
        }
    }

    fun setT9ThemeStyle(style: com.spinelauncher.data.T9ThemeStyle) {
        viewModelScope.launch {
            prefsRepo.setT9ThemeStyle(style)
        }
    }

    fun setGlassMaterial(material: com.spinelauncher.data.GlassMaterial) {
        viewModelScope.launch {
            prefsRepo.setGlassMaterial(material)
        }
    }

    fun showStatusToast(message: String) {
        val localized = SpineI18n.t(message)
        statusToastJob?.cancel()
        interaction.value = interaction.value.copy(statusMessage = localized)
        statusToastJob = viewModelScope.launch {
            delay(2_200L)
            interaction.value = interaction.value.copy(statusMessage = null)
        }
    }

    fun toggleQuickActionEnabled(action: QuickActionType) {
        val current = uiState.value.prefs.enabledQuickActions.toMutableList()
        if (action in current) {
            if (current.size > 1) current.remove(action)
        } else {
            current.add(action)
        }
        viewModelScope.launch { prefsRepo.setEnabledQuickActions(current) }
    }

    fun executeQuickAction(action: QuickActionType) {
        val ctx = getApplication<Application>()
        when (action) {
            QuickActionType.NOTE -> setEditingQuickNote(true)
            QuickActionType.TIMER -> toggleTimer()
            QuickActionType.TORCH -> toggleTorch()
            QuickActionType.VOLUME -> {
                runCatching {
                    ctx.startActivity(Intent(Settings.Panel.ACTION_VOLUME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure {
                    runCatching {
                        ctx.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            }
            QuickActionType.WIFI -> {
                runCatching {
                    ctx.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure {
                    runCatching {
                        ctx.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            }
            QuickActionType.BLUETOOTH -> {
                runCatching {
                    ctx.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            QuickActionType.ALARMS -> {
                val opened = runCatching {
                    ctx.startActivity(Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    true
                }.getOrDefault(false)
                if (!opened) {
                    uiState.value.allApps.firstOrNull { it.packageName.lowercase().contains("clock") }?.let { launchApp(it) }
                }
            }
            QuickActionType.CAMERA -> {
                val cam = uiState.value.allApps.firstOrNull {
                    it.packageName.lowercase().contains("camera") || it.label.lowercase() == "camera"
                }
                if (cam != null) launchApp(cam)
            }
            QuickActionType.DND -> toggleDoNotDisturb()
            QuickActionType.VOICE_NOTE -> setEditingQuickNote(true)
            QuickActionType.SCREENSHOT -> takeScreenshot()
        }
    }

    // Quiet Alert Digest + Inline Quick Reply
    fun setAlertDigestOpen(open: Boolean) {
        interaction.value = interaction.value.copy(
            isAlertDigestOpen = open,
            expandedSubTrayAppId = null
        )
    }

    fun sendInlineReply(key: String, replyText: String): Boolean {
        val sent = NotificationStateHub.sendInlineReply(key, replyText)
        if (sent) showStatusToast("Reply sent ✓")
        return sent
    }

    fun openAlert(item: NotificationPeekItem) {
        setAlertDigestOpen(false)
        val launchedViaIntent = NotificationStateHub.openNotification(item.key)
        if (!launchedViaIntent) {
            launchByPackage(item.packageName)
        }
    }

    fun clearAllAlerts() {
        NotificationStateHub.dismissAllNotifications()
        setAlertDigestOpen(false)
    }

    fun launchShortcut(shortcut: ShortcutSearchResult) {
        if (universalSearchRepo.launchShortcut(shortcut)) {
            setDrawerOpen(false)
            closeSubTray()
        }
    }

    fun dialContact(phone: String) {
        universalSearchRepo.dialContact(phone)
        setDrawerOpen(false)
    }

    fun messageContact(phone: String) {
        universalSearchRepo.messageContact(phone)
        setDrawerOpen(false)
    }

    fun launchWebSearch(query: String) {
        if (query.isNotBlank()) {
            universalSearchRepo.launchWebSearch(query)
            setDrawerOpen(false)
        }
    }

    fun openAppInfo(app: AppEntry) = appRepo.openAppInfo(app)
    fun openAppInfo(packageName: String) = appRepo.openAppInfo(packageName)

    fun uninstallApp(app: AppEntry) {
        setDrawerOpen(false)
        appRepo.uninstallApp(app)
    }

    fun uninstallApp(packageName: String) {
        setDrawerOpen(false)
        appRepo.uninstallApp(packageName)
    }

    fun selectDrawerProfile(type: AppProfileType) {
        interaction.value = interaction.value.copy(
            activeDrawerProfile = type,
            searchQuery = "",
            t9Digits = ""
        )
    }

    fun revealHiddenProfile(type: AppProfileType) {
        val updatedRevealed = interaction.value.temporarilyRevealedProfiles + type
        interaction.value = interaction.value.copy(
            temporarilyRevealedProfiles = updatedRevealed,
            activeDrawerProfile = type,
            searchQuery = "",
            t9Digits = ""
        )
        t9SearchJob?.cancel()
        searchJob?.cancel()
        searchExtras.value = SearchExtras()
    }

    fun hideRevealedProfile(type: AppProfileType) {
        val updatedRevealed = interaction.value.temporarilyRevealedProfiles - type
        interaction.value = interaction.value.copy(
            temporarilyRevealedProfiles = updatedRevealed,
            activeDrawerProfile = AppProfileType.PERSONAL,
            searchQuery = "",
            t9Digits = ""
        )
    }

    fun toggleProfileQuietMode(type: AppProfileType) {
        val currentInfo = uiState.value.deviceProfiles.firstOrNull { it.type == type } ?: return
        val targetQuiet = !currentInfo.isQuietMode
        val ok = appRepo.setProfileQuietMode(type, targetQuiet)
        if (!ok) {
            showStatusToast("Set Spine as default Home launcher to pause or lock profiles")
        } else {
            val msg = when (type) {
                AppProfileType.PRIVATE -> if (targetQuiet) "Private Space locked" else "Unlocking Private Space…"
                AppProfileType.WORK -> if (targetQuiet) "Work Profile paused" else "Work Profile resumed ✓"
                else -> if (targetQuiet) "${type.label} paused" else "${type.label} resumed ✓"
            }
            showStatusToast(msg)
        }
    }

    fun setSeparateProfilesInDrawer(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSeparateProfilesInDrawer(enabled) }
    }

    fun setHideWorkProfile(hidden: Boolean) {
        if (hidden && interaction.value.activeDrawerProfile == AppProfileType.WORK) {
            interaction.value = interaction.value.copy(activeDrawerProfile = AppProfileType.PERSONAL)
        }
        viewModelScope.launch { prefsRepo.setHideWorkProfile(hidden) }
    }

    fun setHidePrivateSpace(hidden: Boolean) {
        if (hidden && interaction.value.activeDrawerProfile == AppProfileType.PRIVATE) {
            interaction.value = interaction.value.copy(activeDrawerProfile = AppProfileType.PERSONAL)
        }
        viewModelScope.launch { prefsRepo.setHidePrivateSpace(hidden) }
    }

    fun setHideOtherProfiles(hidden: Boolean) {
        if (hidden && interaction.value.activeDrawerProfile == AppProfileType.OTHER) {
            interaction.value = interaction.value.copy(activeDrawerProfile = AppProfileType.PERSONAL)
        }
        viewModelScope.launch { prefsRepo.setHideOtherProfiles(hidden) }
    }

    fun toggleAppInActiveDeck(appId: String) {
        val state = uiState.value
        val deckIdx = state.activeDeckIndex
        val deck = state.decks.getOrNull(deckIdx) ?: return
        val wasInDeck = appId in deck.appIds
        val maxApps = if (state.prefs.homeLayout == com.spinelauncher.data.HomeLayout.SPINE_RAIL) 7 else 6
        if (!wasInDeck && deck.appIds.size >= maxApps) {
            showStatusToast("${deck.name} is full ($maxApps/$maxApps) — edit in Settings")
            return
        }
        toggleAppInDeck(deckIdx, appId)
        showStatusToast(if (wasInDeck) "Removed from ${deck.name}" else "Added to ${deck.name} ✓")
    }

    fun toggleSubTray(app: AppEntry) {
        val current = interaction.value.expandedSubTrayAppId
        val nextId = if (current == app.id) null else app.id
        interaction.value = interaction.value.copy(expandedSubTrayAppId = nextId)
        subTrayShortcutJob?.cancel()
        if (nextId != null) {
            subTrayShortcutJob = viewModelScope.launch {
                val sc = universalSearchRepo.getShortcutsForPackage(app.packageName, app.label)
                searchExtras.value = searchExtras.value.copy(subTrayShortcuts = sc)
            }
        } else {
            searchExtras.value = searchExtras.value.copy(subTrayShortcuts = emptyList())
        }
    }

    fun closeSubTray() {
        if (interaction.value.expandedSubTrayAppId != null) {
            subTrayShortcutJob?.cancel()
            interaction.value = interaction.value.copy(expandedSubTrayAppId = null)
            searchExtras.value = searchExtras.value.copy(subTrayShortcuts = emptyList())
        }
    }

    fun openSubTrayCustomizer(appId: String) {
        closeSubTray()
        interaction.value = interaction.value.copy(
            isSettingsOpen = true,
            editingSubTrayAppId = appId,
            editingDeckIndex = null,
            managingAnchors = false,
            managingMindfulApps = false,
            managingHiddenApps = false
        )
    }

    fun dismissNotification(key: String) = NotificationStateHub.dismissNotification(key)
    fun toggleMediaPlayPause() = NotificationStateHub.toggleMediaPlayPause()
    fun skipMediaNext() = NotificationStateHub.skipMediaNext()
    fun skipMediaPrevious() = NotificationStateHub.skipMediaPrevious()
    fun seekMediaTo(positionMs: Long) = NotificationStateHub.seekMediaTo(positionMs)

    fun expandNotificationShade() {
        if (uiState.value.prefs.swipeDownForShade) {
            AccessibilityBridge.expandNotificationShade(getApplication())
        }
    }

    fun triggerDoubleTapSleep() {
        if (uiState.value.prefs.doubleTapToSleep) {
            val locked = AccessibilityBridge.lockScreen()
            if (!locked) {
                showStatusToast("Enable Spine Accessibility in Settings → System to lock screen")
            }
        }
    }

    fun openGoogleDiscoverFeed() {
        if (!uiState.value.prefs.swipeRightForGoogleFeed) return
        val ctx = getApplication<Application>()
        val pm = ctx.packageManager
        val googlePkg = "com.google.android.googlequicksearchbox"

        val launched = runCatching {
            val launchIntent = pm.getLaunchIntentForPackage(googlePkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (launchIntent != null) {
                ctx.startActivity(launchIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!launched) {
            runCatching {
                val fallback = Intent(Intent.ACTION_WEB_SEARCH).apply {
                    setPackage(googlePkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(fallback)
            }.onFailure {
                showStatusToast("Google App not installed")
            }
        }
    }

    fun selectDeck(index: Int) {
        closeSubTray()
        // Record manual selection so Smart Auto-Decks doesn't immediately fight the user
        lastAutoSuggestedDeck = smartDeckController.suggestedDeckIndex.value
        viewModelScope.launch { prefsRepo.setActiveDeckIndex(index.coerceIn(0, 2)) }
    }

    fun cycleDeck(delta: Int) {
        selectDeck((uiState.value.activeDeckIndex + delta + 3) % 3)
    }

    fun setDrawerOpen(open: Boolean) {
        interaction.value = interaction.value.copy(
            isDrawerOpen = open,
            expandedSubTrayAppId = null,
            activeDrawerProfile = if (open) interaction.value.activeDrawerProfile else AppProfileType.PERSONAL,
            temporarilyRevealedProfiles = if (open) interaction.value.temporarilyRevealedProfiles else emptySet(),
            searchQuery = if (open) interaction.value.searchQuery else "",
            t9Digits = if (open) interaction.value.t9Digits else ""
        )
        if (!open) {
            t9SearchJob?.cancel()
            searchExtras.value = SearchExtras()
        }
    }

    fun updateT9Digits(digits: String) {
        interaction.value = interaction.value.copy(t9Digits = digits)
        t9SearchJob?.cancel()
        if (digits.length < 2) {
            searchExtras.value = searchExtras.value.copy(t9Contacts = emptyList())
            return
        }
        t9SearchJob = viewModelScope.launch {
            delay(80)
            val contacts = universalSearchRepo.searchContactsByT9(digits)
            searchExtras.value = searchExtras.value.copy(t9Contacts = contacts)
        }
    }

    fun refreshT9Contacts() {
        val digits = interaction.value.t9Digits
        if (digits.length >= 2) updateT9Digits(digits)
    }

    fun updateSearchQuery(query: String) {
        interaction.value = interaction.value.copy(searchQuery = query)
        searchJob?.cancel()
        if (query.trim().length < 2) {
            searchExtras.value = searchExtras.value.copy(contacts = emptyList(), shortcuts = emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            delay(110)
            val appsByPkg = uiState.value.allApps.associateBy { it.packageName }
            val contacts = universalSearchRepo.searchContacts(query)
            val shortcuts = universalSearchRepo.searchShortcuts(query, appsByPkg)
            searchExtras.value = searchExtras.value.copy(contacts = contacts, shortcuts = shortcuts)
        }
    }

    fun selectScrubberLetter(letter: Char) {
        interaction.value = interaction.value.copy(
            activeScrubberLetter = letter,
            searchQuery = ""
        )
    }

    fun setSettingsOpen(open: Boolean) {
        interaction.value = interaction.value.copy(
            isSettingsOpen = open,
            editingDeckIndex = if (!open) null else interaction.value.editingDeckIndex,
            renamingDeckId = if (!open) null else interaction.value.renamingDeckId,
            editingSubTrayAppId = if (!open) null else interaction.value.editingSubTrayAppId,
            editingDockSlotKey = if (!open) null else interaction.value.editingDockSlotKey,
            renamingAppId = if (!open) null else interaction.value.renamingAppId,
            managingAnchors = if (!open) false else interaction.value.managingAnchors,
            managingMindfulApps = if (!open) false else interaction.value.managingMindfulApps,
            managingHiddenApps = if (!open) false else interaction.value.managingHiddenApps
        )
        if (open) {
            permissionState.value = readPermissionSnapshot()
            viewModelScope.launch {
                installedPacks.value = iconCache.discoverIconPacks()
            }
        }
    }

    fun openDockSlotCustomizer(slotKey: String) {
        interaction.value = interaction.value.copy(
            expandedSubTrayAppId = null,
            editingDockSlotKey = slotKey
        )
    }

    fun setEditingDockSlot(slotKey: String?) {
        interaction.value = interaction.value.copy(editingDockSlotKey = slotKey)
    }

    fun setCustomDockSlot(slotKey: String, target: DockSlotTarget?) {
        interaction.value = interaction.value.copy(editingDockSlotKey = null)
        viewModelScope.launch {
            prefsRepo.setCustomDockSlot(slotKey, target)
            showStatusToast(if (target == null) "Shortcut reset to default" else "Shortcut updated ✓")
        }
    }

    fun executeDockSlot(target: DockSlotTarget) {
        when (target) {
            is DockSlotTarget.Action -> executeQuickAction(target.action)
            is DockSlotTarget.App -> {
                val app = uiState.value.allApps.firstOrNull { it.id == target.appId }
                if (app != null) {
                    launchApp(app)
                } else {
                    showStatusToast("App no longer installed — long-press to change")
                }
            }
        }
    }

    private fun resolveLightModeForTheme(mode: ThemeMode): Boolean = when (mode) {
        ThemeMode.LIGHT -> true
        ThemeMode.DARK -> false
        ThemeMode.AUTO_WALLPAPER -> uiState.value.isLightMode
    }

    private fun syncStudioWallpaperToAndroid(
        wallpaper: StudioWallpaper,
        isLight: Boolean,
        target: StudioWallpaperTarget,
        showToast: Boolean
    ) {
        wallpaperSyncJob?.cancel()
        wallpaperSyncJob = viewModelScope.launch {
            interaction.value = interaction.value.copy(isApplyingWallpaper = true)
            val applied = StudioWallpaperManager.applyStudioWallpaper(
                context = getApplication(),
                wallpaper = wallpaper,
                isLight = isLight,
                target = target
            )
            interaction.value = interaction.value.copy(isApplyingWallpaper = false)
            if (showToast) {
                showStatusToast(
                    if (applied) "Applied ${wallpaper.title} to ${target.label} ✓"
                    else "Wallpaper set in Spine (Android blocked system write)"
                )
            }
        }
    }

    fun setStudioWallpaper(wallpaper: StudioWallpaper) {
        val currentState = uiState.value
        val syncTarget = if (currentState.prefs.studioWallpaperTarget == StudioWallpaperTarget.BOTH) {
            StudioWallpaperTarget.BOTH
        } else {
            StudioWallpaperTarget.HOME_ONLY
        }
        viewModelScope.launch {
            prefsRepo.setStudioWallpaper(wallpaper)
        }
        syncStudioWallpaperToAndroid(
            wallpaper = wallpaper,
            isLight = currentState.isLightMode,
            target = syncTarget,
            showToast = true
        )
    }

    fun applyStudioWallpaperTo(
        target: StudioWallpaperTarget,
        wallpaper: StudioWallpaper = uiState.value.activeStudioWallpaper
    ) {
        val currentState = uiState.value
        viewModelScope.launch {
            if (target != StudioWallpaperTarget.LOCK_ONLY && !currentState.prefs.autoDayNightWallpaperPair) {
                prefsRepo.setStudioWallpaper(wallpaper)
            }
            prefsRepo.setStudioWallpaperTarget(target)
        }
        syncStudioWallpaperToAndroid(
            wallpaper = wallpaper,
            isLight = currentState.isLightMode,
            target = target,
            showToast = true
        )
    }

    fun setShowOtherDeckAlerts(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowOtherDeckAlerts(enabled) }
    }

    fun setAutoDayNightWallpaperPair(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoDayNightWallpaperPair(enabled) }
        if (enabled) {
            lastAutoAppliedLightMode = null
            val current = uiState.value
            val isLight = !systemDarkMode.value
            val ctx = getApplication<Application>()
            val target = current.prefs.studioWallpaperTarget
            if (current.prefs.useSystemWallpaper) {
                if (com.spinelauncher.data.StudioWallpaperManager.hasCustomPhotoWallpaper(ctx, isDay = isLight)) {
                    lastAutoAppliedLightMode = isLight
                    wallpaperSyncJob?.cancel()
                    wallpaperSyncJob = viewModelScope.launch {
                        com.spinelauncher.data.StudioWallpaperManager.applyCustomPhotoWallpaper(ctx, isDay = isLight, target = target)
                    }
                }
            } else {
                lastAutoAppliedLightMode = isLight
                val wp = if (isLight) current.prefs.lightStudioWallpaper else current.prefs.darkStudioWallpaper
                syncStudioWallpaperToAndroid(wallpaper = wp, isLight = isLight, target = target, showToast = false)
            }
            showStatusToast("Auto Day/Night wallpaper pair enabled ✓")
        }
    }

    fun setLightStudioWallpaper(wallpaper: StudioWallpaper) {
        val current = uiState.value
        viewModelScope.launch { prefsRepo.setLightStudioWallpaper(wallpaper) }
        if (current.isLightMode && !current.prefs.useSystemWallpaper && current.prefs.autoDayNightWallpaperPair) {
            syncStudioWallpaperToAndroid(wallpaper, isLight = true, target = current.prefs.studioWallpaperTarget, showToast = true)
        } else {
            showStatusToast("Day wallpaper set to ${wallpaper.title} ✓")
        }
    }

    fun setDarkStudioWallpaper(wallpaper: StudioWallpaper) {
        val current = uiState.value
        viewModelScope.launch { prefsRepo.setDarkStudioWallpaper(wallpaper) }
        if (!current.isLightMode && !current.prefs.useSystemWallpaper && current.prefs.autoDayNightWallpaperPair) {
            syncStudioWallpaperToAndroid(wallpaper, isLight = false, target = current.prefs.studioWallpaperTarget, showToast = true)
        } else {
            showStatusToast("Night wallpaper set to ${wallpaper.title} ✓")
        }
    }

    fun saveCustomDayNightPhoto(uri: Uri, isDay: Boolean) {
        val ctx = getApplication<Application>()
        val current = uiState.value
        wallpaperSyncJob?.cancel()
        wallpaperSyncJob = viewModelScope.launch {
            interaction.value = interaction.value.copy(isApplyingWallpaper = true)
            val saved = com.spinelauncher.data.StudioWallpaperManager.saveCustomPhotoWallpaper(ctx, uri, isDay)
            if (saved) {
                interaction.value = interaction.value.copy(
                    hasCustomDayPhoto = if (isDay) true else interaction.value.hasCustomDayPhoto,
                    hasCustomNightPhoto = if (!isDay) true else interaction.value.hasCustomNightPhoto
                )
                val analyzed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    com.spinelauncher.data.StudioWallpaperManager.analyzeCustomPhotoWallpaper(ctx, isDay = isDay)
                }
                customPhotoMoods.value = if (isDay) {
                    analyzed to customPhotoMoods.value.second
                } else {
                    customPhotoMoods.value.first to analyzed
                }
                val matchesNow = (isDay && current.isLightMode) || (!isDay && !current.isLightMode)
                if (matchesNow && current.prefs.autoDayNightWallpaperPair && current.prefs.useSystemWallpaper) {
                    com.spinelauncher.data.StudioWallpaperManager.applyCustomPhotoWallpaper(
                        context = ctx,
                        isDay = isDay,
                        target = current.prefs.studioWallpaperTarget
                    )
                    lastAutoAppliedLightMode = current.isLightMode
                }
                showStatusToast(if (isDay) "Day (Light) photo saved ✓" else "Night (Dark) photo saved ✓")
            } else {
                showStatusToast("Could not load selected image")
            }
            interaction.value = interaction.value.copy(isApplyingWallpaper = false)
        }
    }

    fun setMaterialYouEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setMaterialYouEnabled(enabled)
            showStatusToast(if (enabled) "Material You Dynamic Color on ✓" else "Architectural Monochrome on")
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoCheckUpdates(enabled) }
    }

    fun checkForUpdates(manual: Boolean = true) {
        if (BuildConfig.IS_PLAY_BUILD) return
        if (interaction.value.updateCheckResult is UpdateCheckResult.Checking) return
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            interaction.value = interaction.value.copy(updateCheckResult = UpdateCheckResult.Checking)
            val result = GitHubUpdateChecker.checkLatestRelease(installedVersionName)
            prefsRepo.setLastUpdateCheckMillis(System.currentTimeMillis())
            interaction.value = interaction.value.copy(updateCheckResult = result)
            if (manual) {
                when (result) {
                    is UpdateCheckResult.UpdateAvailable ->
                        showStatusToast("Update ${result.release.tagName} available on GitHub!")
                    is UpdateCheckResult.UpToDate ->
                        showStatusToast("Spine v${result.currentVersion} is up to date ✓")
                    is UpdateCheckResult.Error ->
                        showStatusToast("Update check failed: ${result.message}")
                    else -> Unit
                }
            }
        }
    }

    fun openFeedbackGitHub() {
        val ctx = getApplication<Application>()
        val layoutName = uiState.value.prefs.homeLayout.name
        val title = "Feedback / Issue (Spine v$installedVersionName)"
        val body = "### Feedback or Issue\n\n\n### Device Info\n- **Spine Version:** v$installedVersionName\n- **Android:** ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\n- **Device:** ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\n- **Layout:** $layoutName"
        val url = "https://github.com/${GitHubUpdateChecker.REPO_OWNER}/${GitHubUpdateChecker.REPO_NAME}/issues/new" +
            "?title=${Uri.encode(title)}&body=${Uri.encode(body)}"
        runCatching {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            showStatusToast("Could not open GitHub Issues")
        }
    }

    fun openSystemWallpaperPicker() {
        val ctx = getApplication<Application>()
        viewModelScope.launch { prefsRepo.setUseSystemWallpaper(true) }
        val picker = Intent.createChooser(
            Intent(Intent.ACTION_SET_WALLPAPER),
            "Choose System Wallpaper"
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(picker) }.onFailure {
            showStatusToast("Wallpaper picker unavailable")
        }
    }

    fun setEditingDeck(deckIndex: Int?) {
        interaction.value = interaction.value.copy(
            editingDeckIndex = deckIndex,
            editingSubTrayAppId = null,
            editingDockSlotKey = null,
            managingAnchors = false,
            managingMindfulApps = false,
            managingHiddenApps = false
        )
    }

    fun setRenamingDeck(deckId: String?) {
        interaction.value = interaction.value.copy(renamingDeckId = deckId)
    }

    fun saveCustomDeckName(deckId: String, name: String) {
        interaction.value = interaction.value.copy(renamingDeckId = null)
        viewModelScope.launch { prefsRepo.setCustomDeckName(deckId, name) }
    }

    fun setEditingSubTray(appId: String?) {
        interaction.value = interaction.value.copy(
            editingSubTrayAppId = appId,
            managingAnchors = false,
            managingMindfulApps = false,
            managingHiddenApps = false
        )
    }

    fun setRenamingApp(appId: String?) {
        interaction.value = interaction.value.copy(renamingAppId = appId)
    }

    fun saveAppNickname(appId: String, nickname: String) {
        interaction.value = interaction.value.copy(renamingAppId = null)
        viewModelScope.launch { prefsRepo.setAppNickname(appId, nickname) }
    }

    fun setManagingAnchors(managing: Boolean) {
        interaction.value = interaction.value.copy(
            managingAnchors = managing,
            editingDeckIndex = null,
            editingSubTrayAppId = null,
            managingMindfulApps = false,
            managingHiddenApps = false
        )
    }

    fun togglePinnedAnchor(appId: String) {
        val current = uiState.value.prefs.pinnedAnchorIds.toMutableList()
        if (appId in current) {
            current.remove(appId)
        } else if (current.size < 2) {
            current.add(appId)
        } else {
            // Replace oldest anchor smoothly
            current.removeAt(0)
            current.add(appId)
        }
        viewModelScope.launch { prefsRepo.savePinnedAnchors(current) }
    }

    fun clearPinnedAnchors() {
        viewModelScope.launch { prefsRepo.savePinnedAnchors(emptyList()) }
    }

    fun setManagingMindfulApps(managing: Boolean) {
        interaction.value = interaction.value.copy(
            managingMindfulApps = managing,
            editingDeckIndex = null,
            editingSubTrayAppId = null,
            managingAnchors = false,
            managingHiddenApps = false
        )
    }

    fun toggleMindfulApp(appId: String) = viewModelScope.launch { prefsRepo.toggleMindfulApp(appId) }

    fun setManagingHiddenApps(managing: Boolean) {
        interaction.value = interaction.value.copy(
            managingHiddenApps = managing,
            editingDeckIndex = null,
            editingSubTrayAppId = null,
            managingAnchors = false,
            managingMindfulApps = false
        )
    }

    fun toggleHiddenApp(appId: String) = viewModelScope.launch { prefsRepo.toggleHiddenApp(appId) }

    fun toggleAppInDeck(deckIndex: Int, appId: String) {
        val deck = uiState.value.decks.getOrNull(deckIndex) ?: return
        val maxApps = if (uiState.value.prefs.homeLayout == com.spinelauncher.data.HomeLayout.SPINE_RAIL) 7 else 6
        val updated = deck.appIds.toMutableList()
        if (appId in updated) {
            if (updated.size > 1) updated.remove(appId)
        } else if (updated.size < maxApps) {
            updated.add(appId)
        }
        viewModelScope.launch { prefsRepo.saveDeckApps(deck.id, updated) }
    }

    fun moveAppInDeck(deckIndex: Int, appId: String, delta: Int) {
        val deck = uiState.value.decks.getOrNull(deckIndex) ?: return
        val updated = deck.appIds.toMutableList()
        val idx = updated.indexOf(appId)
        if (idx < 0) return
        val target = (idx + delta).coerceIn(0, updated.lastIndex)
        if (target == idx) return
        val item = updated.removeAt(idx)
        updated.add(target, item)
        viewModelScope.launch { prefsRepo.saveDeckApps(deck.id, updated) }
    }

    fun toggleAppInSubTray(primaryAppId: String, subAppId: String) {
        if (primaryAppId == subAppId) return
        val primary = uiState.value.allApps.firstOrNull { it.id == primaryAppId } ?: return
        val resolvedCurrent = uiState.value.prefs.customSubTrays[primaryAppId]
            ?: DeckResolver.resolveSubTray(primary, uiState.value.allApps, emptyMap()).map { it.id }
        val updated = resolvedCurrent.toMutableList()
        if (subAppId in updated) {
            updated.remove(subAppId)
        } else if (updated.size < 3) {
            updated.add(subAppId)
        } else {
            updated.removeAt(0)
            updated.add(subAppId)
        }
        viewModelScope.launch { prefsRepo.saveSubTray(primaryAppId, updated) }
    }

    fun resetSubTray(primaryAppId: String) {
        viewModelScope.launch { prefsRepo.saveSubTray(primaryAppId, emptyList()) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
        val currentState = uiState.value
        if (!currentState.prefs.useSystemWallpaper) {
            val target = if (currentState.prefs.studioWallpaperTarget == StudioWallpaperTarget.BOTH) {
                StudioWallpaperTarget.BOTH
            } else {
                StudioWallpaperTarget.HOME_ONLY
            }
            val nextLight = resolveLightModeForTheme(mode)
            val updatedPrefs = currentState.prefs.copy(themeMode = mode)
            syncStudioWallpaperToAndroid(
                wallpaper = resolveActiveStudioWallpaper(updatedPrefs, nextLight),
                isLight = nextLight,
                target = target,
                showToast = false
            )
        }
    }
    fun setHomeLayout(layout: com.spinelauncher.data.HomeLayout) = viewModelScope.launch { prefsRepo.setHomeLayout(layout) }
    fun setChargingAnimationEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setChargingAnimationEnabled(enabled) }
    fun setSettingsPins(pins: List<com.spinelauncher.data.SettingsPin>) = viewModelScope.launch { prefsRepo.setSettingsPins(pins) }
    fun setAnimateWeather(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAnimateWeather(enabled) }
    fun setHaloRingEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setHaloRingEnabled(enabled) }
    fun setNotificationBadgeStyle(style: com.spinelauncher.data.NotificationBadgeStyle) {
        viewModelScope.launch { prefsRepo.setNotificationBadgeStyle(style) }
        if (style != com.spinelauncher.data.NotificationBadgeStyle.OFF) {
            SpineNotificationService.ensureBoundOrRefresh(getApplication())
        }
    }
    fun setRailSide(side: RailSide) = viewModelScope.launch { prefsRepo.setRailSide(side) }
    fun setT9Option(option: com.spinelauncher.data.T9Option, enabled: Boolean) =
        viewModelScope.launch { prefsRepo.setT9Option(option, enabled) }
    fun setT9Pin(digits: String, appId: String?) {
        val cleaned = digits.filter { it in '0'..'9' }
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            prefsRepo.setT9Pin(cleaned, appId)
            val label = appId?.let { id -> uiState.value.allApps.firstOrNull { it.id == id }?.label }
            val msg = if (label != null) "Pinned $label to $cleaned ✓" else "Unpinned $cleaned"
            showStatusToast(msg)
        }
    }
    fun setRotaryAppArchEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setRotaryAppArchEnabled(enabled)
    }
    fun setDrawerMode(mode: com.spinelauncher.data.DrawerMode) = viewModelScope.launch { prefsRepo.setDrawerMode(mode) }
    fun setUseSystemWallpaper(useSystem: Boolean) {
        viewModelScope.launch { prefsRepo.setUseSystemWallpaper(useSystem) }
        if (!useSystem) {
            val currentState = uiState.value
            val target = if (currentState.prefs.studioWallpaperTarget == StudioWallpaperTarget.BOTH) {
                StudioWallpaperTarget.BOTH
            } else {
                StudioWallpaperTarget.HOME_ONLY
            }
            syncStudioWallpaperToAndroid(
                wallpaper = resolveActiveStudioWallpaper(currentState.prefs, currentState.isLightMode),
                isLight = currentState.isLightMode,
                target = target,
                showToast = true
            )
        }
    }
    fun setIconShapeStyle(shape: IconShapeStyle) = viewModelScope.launch { prefsRepo.setIconShapeStyle(shape) }
    fun setIconColorStyle(style: IconColorStyle) = viewModelScope.launch { prefsRepo.setIconColorStyle(style) }
    fun setIconRenderStyle(style: IconRenderStyle) = viewModelScope.launch { prefsRepo.setIconRenderStyle(style) }
    fun setIconPackPackage(pkg: String?) = viewModelScope.launch {
        iconCache.invalidateIconPackCache()
        prefsRepo.setIconPackPackage(pkg)
    }

    fun refreshPackStore() {
        viewModelScope.launch {
            _packStoreState.update { it.copy(isLoading = true, errorMessage = null) }
            val (packs, fallback) = PackStore.fetchCatalog()
            val versions = PackStore.queryInstalledPackVersions(getApplication(), packs)
            installedPacks.value = iconCache.discoverIconPacks()
            _packStoreState.update {
                it.copy(
                    isLoading = false,
                    packs = packs,
                    installedVersions = versions,
                    usingFallbackCatalog = fallback,
                    errorMessage = null
                )
            }
        }
    }

    fun downloadAndInstallPack(
        pack: StorePackEntry,
        onInstallIntent: (Intent) -> Unit
    ) {
        if (BuildConfig.IS_PLAY_BUILD) return
        if (packDownloadJob?.isActive == true) return
        packDownloadJob = viewModelScope.launch {
            _packStoreState.update {
                it.copy(
                    downloadingPackId = pack.id,
                    downloadProgress = 0,
                    errorMessage = null
                )
            }
            val result = runCatching {
                PackStore.downloadAndVerifyPack(getApplication(), pack) { pct ->
                    _packStoreState.update { st ->
                        if (st.downloadingPackId == pack.id) st.copy(downloadProgress = pct) else st
                    }
                }
            }
            result.onSuccess { verifiedApk ->
                _packStoreState.update {
                    it.copy(downloadingPackId = null, downloadProgress = 0, errorMessage = null)
                }
                onInstallIntent(PackStore.buildPackInstallIntent(getApplication(), verifiedApk))
            }.onFailure { err ->
                _packStoreState.update {
                    it.copy(
                        downloadingPackId = null,
                        downloadProgress = 0,
                        errorMessage = err.message ?: "Unable to download ${pack.name}"
                    )
                }
            }
        }
    }

    fun applyPackBundle(pack: StorePackEntry) = viewModelScope.launch {
        val packInstalled = installedPacks.value.any { it.packageName == pack.packageName }
        if (packInstalled) {
            iconCache.invalidateIconPackCache()
            prefsRepo.setIconPackPackage(pack.packageName)
            prefsRepo.setIconColorStyle(IconColorStyle.ORIGINAL_COLOR)
        }
        val wallpaper = pack.resolveBundledWallpaper()
        if (wallpaper != null) {
            prefsRepo.setUseSystemWallpaper(false)
            prefsRepo.setThemeMode(ThemeMode.AUTO_WALLPAPER)
            prefsRepo.setAutoDayNightWallpaperPair(true)
            prefsRepo.setStudioWallpaper(wallpaper)
            prefsRepo.setLightStudioWallpaper(wallpaper)
            prefsRepo.setDarkStudioWallpaper(wallpaper)
            prefsRepo.setClockStyle(com.spinelauncher.data.ClockStyle.AUTO_MATCH)
            prefsRepo.setT9ThemeStyle(com.spinelauncher.data.T9ThemeStyle.AUTO_MATCH)
            val isLight = !systemDarkMode.value
            syncStudioWallpaperToAndroid(
                wallpaper = wallpaper,
                isLight = isLight,
                target = StudioWallpaperTarget.HOME_ONLY,
                showToast = false
            )
            val toast = if (packInstalled) {
                "Applied ${pack.name} Bundle (Icons + Auto Day/Night Wallpaper)"
            } else {
                "Applied ${pack.name} Studio Theme Bundle (Auto Day/Night)"
            }
            showStatusToast(toast)
        } else if (packInstalled) {
            showStatusToast("Applied ${pack.name} icons")
        }
    }

    fun applyBundleWallpaperOnly(wallpaper: StudioWallpaper) = viewModelScope.launch {
        prefsRepo.setUseSystemWallpaper(false)
        prefsRepo.setThemeMode(ThemeMode.AUTO_WALLPAPER)
        prefsRepo.setAutoDayNightWallpaperPair(true)
        prefsRepo.setStudioWallpaper(wallpaper)
        prefsRepo.setLightStudioWallpaper(wallpaper)
        prefsRepo.setDarkStudioWallpaper(wallpaper)
        val isLight = !systemDarkMode.value
        syncStudioWallpaperToAndroid(
            wallpaper = wallpaper,
            isLight = isLight,
            target = StudioWallpaperTarget.HOME_ONLY,
            showToast = false
        )
        showStatusToast("Applied ${wallpaper.title} (Auto Day/Night)")
    }
    fun setMatchBundleCenterpiece(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setMatchBundleCenterpiece(enabled)
    }
    fun setIconSizeDp(sizeDp: Float) = viewModelScope.launch { prefsRepo.setIconSizeDp(sizeDp) }
    fun setRailBottomOffsetDp(offsetDp: Float) = viewModelScope.launch { prefsRepo.setRailBottomOffsetDp(offsetDp) }
    fun setClockSizeSp(sizeSp: Float) = viewModelScope.launch { prefsRepo.setClockSizeSp(sizeSp) }
    fun setCanvasWidgetHeightDp(heightDp: Float) = viewModelScope.launch { prefsRepo.setCanvasWidgetHeightDp(heightDp) }
    fun completeOnboarding() = viewModelScope.launch { prefsRepo.setHasCompletedOnboarding(true) }
    fun replayOnboarding() {
        setSettingsOpen(false)
        viewModelScope.launch { prefsRepo.setHasCompletedOnboarding(false) }
    }
    fun setGlassStrength(strength: Float) = viewModelScope.launch { prefsRepo.setGlassStrength(strength) }
    fun setWallpaperVignette(enabled: Boolean) = viewModelScope.launch { prefsRepo.setWallpaperVignette(enabled) }
    fun setSmartAutoDecks(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSmartAutoDecks(enabled) }
    fun setSmartAutoDecksUseBluetooth(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSmartAutoDecksUseBluetooth(enabled) }
    fun setDoubleTapToSleep(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDoubleTapToSleep(enabled) }
    fun setSwipeDownForShade(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSwipeDownForShade(enabled) }
    fun setSwipeRightForGoogleFeed(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSwipeRightForGoogleFeed(enabled) }
    fun setTempUnit(unit: TempUnit) = viewModelScope.launch { prefsRepo.setTempUnit(unit) }

    fun setWeatherCity(city: String) {
        viewModelScope.launch {
            val current = prefsRepo.prefs.first()
            if (city.trim() == current.weatherCity) {
                weatherRepo.refreshIfNeeded(city, current.tempUnit, force = true)
            } else {
                prefsRepo.setWeatherCity(city)
            }
        }
    }

    fun openNotificationAccessSettings() {
        val app = getApplication<Application>()
        val component = android.content.ComponentName(app, SpineNotificationService::class.java)
        val detail = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, component.flattenToString())
        for (intent in listOf(detail, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))) {
            try {
                app.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: android.content.ActivityNotFoundException) {
                // Some manufacturers only expose the listener list.
            } catch (_: SecurityException) {
                // A device policy may restrict this settings screen.
            }
        }
        showStatusToast("Open Settings and search for Notification access")
    }

    fun openAccessibilitySettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
        }
    }

    fun openUsageAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
        }
    }

    fun openDefaultLauncherSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
        }
    }

    fun setLivingAmbientPillEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setLivingAmbientPillEnabled(enabled)
    }

    fun setRadialEdgeWheelEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setRadialEdgeWheelEnabled(enabled)
    }

    fun setRadialEdgeWheelSide(side: RailSide) = viewModelScope.launch {
        prefsRepo.setRadialEdgeWheelSide(side)
    }

    fun setDepthClockEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setDepthClockEnabled(enabled)
    }

    fun setShareSetupOpen(open: Boolean) {
        interaction.value = interaction.value.copy(
            isShareSetupOpen = open,
            isSettingsOpen = if (open) false else interaction.value.isSettingsOpen
        )
    }

    fun refreshDeviceEcosystem() {
        deviceEcosystemRepo.refreshNow()
    }

    fun toggleDoNotDisturb() {
        val toggled = deviceEcosystemRepo.toggleDoNotDisturb()
        if (toggled) {
            val active = deviceEcosystemRepo.readIsDndActive()
            showStatusToast(if (active) "Do Not Disturb enabled" else "Do Not Disturb off")
        } else {
            showStatusToast("Grant Do Not Disturb access for 1-tap toggle")
        }
    }

    fun takeScreenshot() {
        if (AccessibilityBridge.takeScreenshot()) {
            return
        }
        showStatusToast("Enable Spine Accessibility in Settings for 1-tap Screenshot")
    }

    fun appendVoiceNote(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = prefsRepo.prefs.first().quickNote.trim()
            val updated = if (existing.isEmpty()) clean else "$existing\n• $clean"
            prefsRepo.setQuickNote(updated)
            showStatusToast("Voice note saved")
        }
    }

    fun importSetupCode(code: String) {
        viewModelScope.launch {
            val current = prefsRepo.prefs.first()
            val decoded = com.spinelauncher.data.SpineSetupCodeCodec.decodeOnto(code, current)
            decoded.onSuccess { updated ->
                prefsRepo.restoreFromBackup(updated)
                if (!updated.useSystemWallpaper) {
                    val isLight = resolveLightModeForTheme(updated.themeMode)
                    val wp = if (updated.themeMode == ThemeMode.AUTO_WALLPAPER && updated.autoDayNightWallpaperPair) {
                        if (isLight) updated.lightStudioWallpaper else updated.darkStudioWallpaper
                    } else {
                        updated.studioWallpaper
                    }
                    syncStudioWallpaperToAndroid(wp, isLight, updated.studioWallpaperTarget, showToast = false)
                }
                interaction.value = interaction.value.copy(isShareSetupOpen = false)
                showStatusToast("Spine setup applied!")
            }.onFailure {
                showStatusToast("Invalid Spine setup code")
            }
        }
    }

    fun refreshGlances(forceWeather: Boolean = false) {
        syncWallClockTimer()
        systemDarkMode.value = readSystemDarkMode()
        glanceRepo.refreshNow()
        appRepo.refresh()
        smartDeckController.refresh()
        deviceEcosystemRepo.refreshNow()
        permissionState.value = readPermissionSnapshot()
        SpineNotificationService.ensureBoundOrRefresh(getApplication())
        viewModelScope.launch {
            val current = prefsRepo.prefs.first()
            weatherRepo.refreshIfNeeded(current.weatherCity, current.tempUnit, force = forceWeather)
            if (GitHubUpdateChecker.shouldRunDailyCheck(current.autoCheckUpdates, current.lastUpdateCheckMillis)) {
                checkForUpdates(manual = false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        searchJob?.cancel()
        t9SearchJob?.cancel()
        subTrayShortcutJob?.cancel()
        statusToastJob?.cancel()
        wallpaperSyncJob?.cancel()
        updateCheckJob?.cancel()
        packDownloadJob?.cancel()
        runCatching { getApplication<Application>().unregisterReceiver(packageChangeReceiver) }
        appRepo.dispose()
        glanceRepo.dispose()
        smartDeckController.dispose()
        torchController.dispose()
        deviceEcosystemRepo.dispose()
        iconCache.clear()
    }

    private data class CoreSnapshot(
        val apps: List<AppEntry>,
        val profiles: List<DeviceProfileInfo>,
        val prefs: LauncherPrefs,
        val clockBattery: ClockBatteryState,
        val upcomingEvents: List<CalendarEventGlance>,
        val wallpaperLight: Boolean
    )

    private data class LiveSignals(
        val notifications: Map<String, NotificationPeekItem>,
        val activeAlerts: List<NotificationPeekItem>,
        val unreadCounts: Map<String, Int>,
        val profileCounts: com.spinelauncher.data.ProfileCounts,
        val nowPlaying: NowPlayingInfo?,
        val connected: Boolean,
        val weather: WeatherReport
    )

    private data class WallpaperAndPerms(
        val perms: PermissionSnapshot,
        val eco: com.spinelauncher.data.DeviceEcosystemState,
        val sysMood: com.spinelauncher.data.WallpaperMoodAnalysis?,
        val photoMoods: Pair<com.spinelauncher.data.WallpaperMoodAnalysis?, com.spinelauncher.data.WallpaperMoodAnalysis?>
    )

    private data class HardwareSignals(
        val torchOn: Boolean,
        val timer: TimerState,
        val packs: List<IconPackInfo>,
        val accessibility: Boolean,
        val perms: PermissionSnapshot,
        val ecosystem: com.spinelauncher.data.DeviceEcosystemState,
        val sysMood: com.spinelauncher.data.WallpaperMoodAnalysis?,
        val photoMoods: Pair<com.spinelauncher.data.WallpaperMoodAnalysis?, com.spinelauncher.data.WallpaperMoodAnalysis?>
    )
}
