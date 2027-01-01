package com.spinelauncher

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Column
import com.spinelauncher.data.WeatherStatus
import com.spinelauncher.service.SpineNotificationService
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.graphicsLayer
import com.spinelauncher.ui.components.EditorTab
import com.spinelauncher.data.HomeLayout
import com.spinelauncher.ui.components.AlertDigestOverlay
import com.spinelauncher.ui.components.BreathePauseOverlay
import com.spinelauncher.ui.components.DockShortcutCustomizerOverlay
import com.spinelauncher.ui.components.InlineTextPromptOverlay
import com.spinelauncher.ui.components.MusicAppPickerOverlay
import com.spinelauncher.ui.components.OrbitDialHomeScreen
import com.spinelauncher.ui.components.SpineDrawerScreen
import com.spinelauncher.ui.components.SpineHomeScreen
import com.spinelauncher.ui.components.SpineSettingsSheet
import com.spinelauncher.ui.components.ThumbArcHomeScreen
import com.spinelauncher.ui.components.WeatherAppPickerOverlay
import com.spinelauncher.ui.theme.LocalSpinePalette
import com.spinelauncher.ui.theme.SpineArchitecturalBackdrop
import com.spinelauncher.ui.theme.SpineTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        CrashGuard.install(this)
        com.spinelauncher.data.SpineI18n.init(applicationContext)
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        enableEdgeToEdge()

        val initialCrash = CrashGuard.recentCrashReport(this)

        setContent {
            var crashReport by remember { mutableStateOf(initialCrash) }
            if (crashReport != null) {
                CrashRecoveryScreen(
                    report = crashReport!!,
                    onRetry = {
                        CrashGuard.clearRecentCrash(this)
                        crashReport = null
                    }
                )
            } else {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                SpineLauncherRoot(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.widgetHostManager.startListening()
    }

    override fun onStop() {
        super.onStop()
        viewModel.widgetHostManager.stopListening()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshGlances()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.setDrawerOpen(false)
        viewModel.setSettingsOpen(false)
        viewModel.setAlertDigestOpen(false)
        viewModel.setShareSetupOpen(false)
        viewModel.dismissMindfulPause()
        viewModel.dismissMusicAppPicker()
        viewModel.dismissWeatherAppPicker()
        viewModel.setEditingQuickNote(false)
        viewModel.setAddingFocusTask(false)
        viewModel.setEditingDockSlot(null)
        viewModel.setRenamingApp(null)
        viewModel.setRenamingDeck(null)
        viewModel.closeSubTray()
    }
}

@Composable
internal fun SpineLauncherRoot(
    state: LauncherUiState,
    viewModel: LauncherViewModel
) {
    val view = LocalView.current
    val context = LocalContext.current
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val packStoreState by viewModel.packStoreState.collectAsStateWithLifecycle()
    var isIconStoreOpen by remember { mutableStateOf(false) }

    LaunchedEffect(systemDark) {
        viewModel.setSystemDarkMode(systemDark)
    }

    SideEffect {
        val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = state.isLightMode
        controller.isAppearanceLightNavigationBars = state.isLightMode
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (state.prefs.hideStatusBar) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshGlances()
        if (granted) viewModel.showStatusToast("Calendar glance active ✓")
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshGlances()
        if (granted) {
            viewModel.refreshT9Contacts()
            viewModel.showStatusToast("Contacts search active ✓")
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    if (state.prefs.centerHubFace == com.spinelauncher.data.CenterHubFace.WEATHER && !state.isDrawerOpen) {
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    viewModel.refreshCircleWeather()
                    kotlinx.coroutines.delay(30 * 60_000L)
                }
            }
        }
    }

    var showWeatherSetup by remember { mutableStateOf(false) }
    val openWeather: () -> Unit = {
        if (state.weather == null || state.weatherStatus == WeatherStatus.CACHED) {
            showWeatherSetup = true
        } else {
            viewModel.openPreferredWeatherAppOrPicker()
        }
    }
    val localWeatherLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setWeatherCity("")
            showWeatherSetup = false
        } else {
            viewModel.showStatusToast("Enter a city to see weather without location access")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshGlances(forceWeather = granted)
        if (granted) viewModel.showStatusToast("Local weather location active ✓")
    }

    val ecosystemPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.refreshDeviceEcosystem()
        val activity = results[Manifest.permission.ACTIVITY_RECOGNITION] == true
        val bluetooth = results[Manifest.permission.BLUETOOTH_CONNECT] == true
        viewModel.showStatusToast(when {
            activity && bluetooth -> "Physical activity and Bluetooth allowed"
            activity -> "Physical activity allowed"
            bluetooth -> "Bluetooth allowed. Steps need Physical activity access."
            else -> "Devices and steps need permission in App info"
        })
    }

    val requestEcosystemPermissions: () -> Unit = {
        val perms = buildList {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        ecosystemPermissionLauncher.launch(perms.toTypedArray())
    }

    val voiceNoteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data
                ?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.appendVoiceNote(spoken)
            }
        }
    }

    val startVoiceNote: () -> Unit = {
        val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak a quick Spine note…")
        }
        runCatching { voiceNoteLauncher.launch(intent) }.onFailure {
            viewModel.setEditingQuickNote(true)
        }
    }

    val openQrScanner: () -> Unit = {
        val candidates = listOf(
            Intent("com.google.android.gms.mlkit.vision.barcode.SCAN"),
            Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        )
        var launched = false
        for (i in candidates) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(i); true }.getOrDefault(false)) {
                launched = true
                break
            }
        }
        if (!launched) {
            viewModel.showStatusToast("Open your Camera app to scan a Spine QR code")
        }
    }

    // SAF JSON Backup Export / Import
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                val json = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                true
            }.getOrDefault(false)
            viewModel.showStatusToast(if (ok) "Exported spine_backup.json ✓" else "Backup export failed")
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (content != null) {
                viewModel.importBackupJson(content)
            } else {
                viewModel.showStatusToast("Could not read backup file")
            }
        }
    }

    val pickDayPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.saveCustomDayNightPhoto(uri, isDay = true)
    }

    val pickNightPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.saveCustomDayNightPhoto(uri, isDay = false)
    }

    // Native Android AppWidget Picker + Optional Configuration Activity
    var pendingWidgetId by remember { mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID) }

    val configureWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val id = pendingWidgetId
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        if (res.resultCode == Activity.RESULT_OK && id > AppWidgetManager.INVALID_APPWIDGET_ID) {
            viewModel.saveCanvasWidgetId(id)
            viewModel.showStatusToast("Widget added to Canvas ✓")
        } else if (id > AppWidgetManager.INVALID_APPWIDGET_ID) {
            viewModel.widgetHostManager.deleteWidgetId(id)
        }
    }

    val pickWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val id = res.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
        if (res.resultCode == Activity.RESULT_OK && id > AppWidgetManager.INVALID_APPWIDGET_ID) {
            val info = viewModel.widgetHostManager.getProviderInfo(id)
            val cfgIntent = info?.let { viewModel.widgetHostManager.buildConfigureIntent(id, it) }
            if (cfgIntent != null) {
                pendingWidgetId = id
                runCatching { configureWidgetLauncher.launch(cfgIntent) }.onFailure {
                    pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                    viewModel.saveCanvasWidgetId(id)
                }
            } else {
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                viewModel.saveCanvasWidgetId(id)
                viewModel.showStatusToast("Widget added to Canvas ✓")
            }
        } else {
            if (pendingWidgetId > AppWidgetManager.INVALID_APPWIDGET_ID) {
                viewModel.widgetHostManager.deleteWidgetId(pendingWidgetId)
            }
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        }
    }

    fun launchWidgetPicker() {
        val allocatedId = viewModel.widgetHostManager.allocateWidgetId()
        if (allocatedId > AppWidgetManager.INVALID_APPWIDGET_ID) {
            pendingWidgetId = allocatedId
            val pickIntent = viewModel.widgetHostManager.buildPickIntent(allocatedId)
            runCatching { pickWidgetLauncher.launch(pickIntent) }.onFailure {
                viewModel.widgetHostManager.deleteWidgetId(allocatedId)
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                viewModel.showStatusToast("Widget picker unavailable")
            }
        }
    }

    var pendingUpdate by remember { mutableStateOf<com.spinelauncher.data.GitHubReleaseInfo?>(null) }
    var showMediaAccess by remember { mutableStateOf(false) }
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }
    var showStandbyPreview by remember { mutableStateOf(false) }
    val handleQuickAction: (com.spinelauncher.data.QuickActionType) -> Unit = { action ->
        when (action) {
            com.spinelauncher.data.QuickActionType.VOICE_NOTE -> startVoiceNote()
            com.spinelauncher.data.QuickActionType.SCREENSHOT -> {
                if (state.accessibilityConnected) {
                    viewModel.takeScreenshot()
                } else {
                    showAccessibilityDisclosure = true
                }
            }
            else -> viewModel.executeQuickAction(action)
        }
    }

    BackHandler(enabled = true) {
        when {
            showStandbyPreview -> showStandbyPreview = false
            showAccessibilityDisclosure -> showAccessibilityDisclosure = false
            !state.prefs.hasCompletedOnboarding -> viewModel.completeOnboarding()
            state.mindfulPauseRequest != null -> viewModel.dismissMindfulPause()
            state.isAlertDigestOpen -> viewModel.setAlertDigestOpen(false)
            state.editingDockSlotKey != null -> viewModel.setEditingDockSlot(null)
            state.renamingDeckId != null -> viewModel.setRenamingDeck(null)
            state.renamingAppId != null -> viewModel.setRenamingApp(null)
            state.isEditingQuickNote -> viewModel.setEditingQuickNote(false)
            state.isAddingFocusTask -> viewModel.setAddingFocusTask(false)
            state.editingSubTrayAppId != null -> viewModel.setEditingSubTray(null)
            state.editingDeckIndex != null -> viewModel.setEditingDeck(null)
            state.managingAnchors -> viewModel.setManagingAnchors(false)
            state.managingMindfulApps -> viewModel.setManagingMindfulApps(false)
            state.managingHiddenApps -> viewModel.setManagingHiddenApps(false)
            state.isPickingPreferredMusicApp -> viewModel.dismissMusicAppPicker()
            state.isPickingPreferredWeatherApp -> viewModel.dismissWeatherAppPicker()
            state.isSettingsOpen -> viewModel.setSettingsOpen(false)
            state.isDrawerOpen -> viewModel.setDrawerOpen(false)
            state.expandedSubTrayAppId != null -> viewModel.closeSubTray()
            else -> Unit
        }
    }

    var editor by remember(state.isSettingsOpen) { mutableStateOf<EditorTab?>(null) }
    var sheetFraction by remember(state.isSettingsOpen) { mutableStateOf(.46f) }
    val editingHome = editor != null
    var isLivePreviewingSlider by remember { mutableStateOf(false) }
    LaunchedEffect(state.isSettingsOpen) {
        if (!state.isSettingsOpen) isLivePreviewingSlider = false
    }

    val hasModalOverlay = state.isDrawerOpen ||
        (state.isSettingsOpen && !isLivePreviewingSlider) ||
        !state.prefs.hasCompletedOnboarding ||
        showAccessibilityDisclosure ||
        state.isAlertDigestOpen ||
        state.isShareSetupOpen ||
        state.isPickingPreferredMusicApp ||
        state.isPickingPreferredWeatherApp ||
        state.mindfulPauseRequest != null ||
        state.isEditingQuickNote ||
        state.isAddingFocusTask ||
        state.editingDockSlotKey != null ||
        state.renamingAppId != null ||
        state.renamingDeckId != null
    val blurRadius by animateDpAsState(
        targetValue = if (hasModalOverlay && !editingHome) 16.dp else 0.dp,
        animationSpec = tween(160),
        label = "homeBlur"
    )

    val isSpanish = com.spinelauncher.data.SpineI18n.setActiveLanguage(state.prefs.appLanguage)

    SpineTheme(
        isLight = state.isLightMode,
        glassStrength = state.prefs.glassStrength,
        glassMaterial = state.prefs.glassMaterial,
        materialYouEnabled = state.prefs.materialYouEnabled,
        bundleStyle = if (state.prefs.matchBundleCenterpiece && !state.prefs.useSystemWallpaper) {
            state.activeStudioWallpaper
        } else {
            null
        },
        isSpanish = isSpanish
    ) {
        val palette = LocalSpinePalette.current

        if (!BuildConfig.IS_PLAY_BUILD) {
            pendingUpdate?.let { release ->
                com.spinelauncher.ui.components.UpdateDialog(release) { pendingUpdate = null }
            }
        }
        if (showWeatherSetup) {
            var city by remember { mutableStateOf(state.prefs.weatherCity) }
            AlertDialog(
                onDismissRequest = { showWeatherSetup = false },
                title = { Text("Weather in the circle") },
                text = {
                    Column {
                        Text(when (state.weatherStatus) {
                            WeatherStatus.CITY_NOT_FOUND -> "City not found. Check the spelling or try a nearby city."
                            WeatherStatus.UNAVAILABLE, WeatherStatus.CACHED ->
                                "Couldn’t refresh. Check your connection or try another location."
                            else -> "Choose a location for the forecast. Your preferred app still opens when you tap the forecast."
                        })
                        OutlinedTextField(value = city, onValueChange = { city = it },
                            label = { Text("City") }, placeholder = { Text("Seattle") }, singleLine = true)
                        TextButton(onClick = {
                            localWeatherLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }) { Text("Use approximate location") }
                        Text("Spine sends the city or approximate coordinates to Open-Meteo.",
                            fontSize = 12.sp, lineHeight = 16.sp)
                    }
                },
                confirmButton = {
                    TextButton(enabled = city.isNotBlank(), onClick = {
                        viewModel.setWeatherCity(city.trim())
                        showWeatherSetup = false
                    }) { Text("Show weather") }
                },
                dismissButton = {
                    TextButton(onClick = { showWeatherSetup = false }) { Text("Cancel") }
                }
            )
        }

        if (showMediaAccess) {
            val granted = remember { SpineNotificationService.isAccessGranted(context) }
            AlertDialog(
                onDismissRequest = { showMediaAccess = false },
                title = { Text("Notification access for music") },
                text = {
                    Text(if (granted)
                        "Access is allowed. Try reconnecting the listener, then start a song in your player."
                    else
                        "To show live playback controls, Spine needs special access to read notifications, including their contents. This is separate from permission to send notifications. Select this copy of Spine in Notification access.\n\nLong-press Music to choose a player without granting access.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        showMediaAccess = false
                        if (granted) SpineNotificationService.ensureBoundOrRefresh(context)
                        else viewModel.openNotificationAccessSettings()
                    }) { Text(if (granted) "Reconnect" else "Open settings") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showMediaAccess = false
                        if (granted) viewModel.openNotificationAccessSettings()
                    }) { Text(if (granted) "Open settings" else "Cancel") }
                }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (!state.prefs.useSystemWallpaper) {
                SpineArchitecturalBackdrop(
                    isLight = state.isLightMode,
                    wallpaper = state.activeStudioWallpaper,
                    modifier = Modifier.blur(blurRadius)
                )
            }

            // Home Canvas (Thumb Arc, Orbit Dial Spatial Hub, or Classic Spine Rail)
            AnimatedVisibility(
                visible = !state.isDrawerOpen || editingHome,
                modifier = if (!editingHome) Modifier else Modifier.graphicsLayer {
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f)
                    translationY = -size.height * sheetFraction - 4.dp.toPx()
                    scaleX = if (state.prefs.homeLayout == HomeLayout.SPINE_RAIL) 1f - sheetFraction
                        else ((size.height * (1f - sheetFraction) - 118.dp.toPx()) / 310.dp.toPx()).coerceIn(.4f, 1f)
                    scaleY = scaleX
                },
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(180))
            ) {
                // Start the preview with the requested face, without animating from the saved one.
                androidx.compose.runtime.key(editor == EditorTab.WEATHER) {
                    val state = if (!editingHome) state else state.copy(prefs = state.prefs.copy(
                        canvasWidgetId = 0, expressiveWidget = com.spinelauncher.data.ExpressiveHomeWidget.NONE,
                        centerHubFace = if (editor == EditorTab.WEATHER) com.spinelauncher.data.CenterHubFace.WEATHER
                            else state.prefs.centerHubFace
                    ))
                    when (state.prefs.homeLayout) {
                        HomeLayout.THUMB_ARC,
                        HomeLayout.NEBULA_CONSOLE,
                        HomeLayout.CRESCENT_BAR -> {
                            val arcCallbacks = com.spinelauncher.ui.components.ThumbArcCallbacks(
                                onLaunchApp = { app -> viewModel.launchApp(app) },
                                onLaunchShortcut = viewModel::launchShortcut,
                                onOpenCalendarEvent = viewModel::openCalendarEvent,
                                onRefreshWeatherOrSettings = viewModel::refreshWeatherOrOpenSettings,
                                onOpenAlertDigest = { viewModel.setAlertDigestOpen(true) },
                                onOpenQuickNoteEditor = { viewModel.setEditingQuickNote(true) },
                                onToggleFocusTask = viewModel::toggleFocusTask,
                                onOpenAddFocusTask = { viewModel.setAddingFocusTask(true) },
                                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                                onMediaSkipNext = viewModel::skipMediaNext,
                                onMediaSkipPrev = viewModel::skipMediaPrevious,
                                onOpenMusicAppOrPicker = viewModel::openPreferredMusicAppOrPicker,
                                onOpenMusicAppPicker = { viewModel.openMusicAppPicker(launchOnSelect = false) },
                                onOpenWeatherAppOrPicker = openWeather,
                                onOpenWeatherAppPicker = { viewModel.openWeatherAppPicker(launchOnSelect = false) },
                                onSelectCenterHubFace = viewModel::setCenterHubFace,
                                onCycleCenterHubFace = viewModel::cycleCenterHubFace,
                                onOpenNotificationAccess = { showMediaAccess = true },
                                onExecuteQuickAction = handleQuickAction,
                                onExecuteDockSlot = viewModel::executeDockSlot,
                                onCustomizeDockSlot = viewModel::openDockSlotCustomizer,
                                onResetTimer = viewModel::resetTimer,
                                onToggleSubTray = viewModel::toggleSubTray,
                                onCloseSubTray = viewModel::closeSubTray,
                                onCustomizeSubTray = viewModel::openSubTrayCustomizer,
                                onDismissNotification = viewModel::dismissNotification,
                                onSelectDeck = viewModel::selectDeck,
                                onEditDeckDirect = { idx ->
                                    viewModel.setSettingsOpen(true)
                                    viewModel.setEditingDeck(idx)
                                },
                                onCycleDeck = viewModel::cycleDeck,
                                onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                onExpandShade = viewModel::expandNotificationShade,
                                onDoubleTapSleep = viewModel::triggerDoubleTapSleep,
                                onOpenGoogleFeed = viewModel::openGoogleDiscoverFeed,
                                onOpenSettings = { viewModel.setSettingsOpen(true) },
                                onRequestEcosystemPermissions = requestEcosystemPermissions,
                                onRenameApp = viewModel::setRenamingApp,
                                onToggleHideApp = viewModel::toggleHiddenApp,
                                onReplyNotification = { key, text -> viewModel.sendInlineReply(key, text) },
                                onMediaSeekTo = viewModel::seekMediaTo,
                                onSetTimerDurationMinutes = viewModel::setTimerDurationMinutes
                            )
                            when (state.prefs.homeLayout) {
                                HomeLayout.NEBULA_CONSOLE -> com.spinelauncher.ui.components.NebulaConsoleHomeScreen(
                                    state = state,
                                    iconCache = viewModel.iconCache,
                                    widgetHostManager = viewModel.widgetHostManager,
                                    callbacks = arcCallbacks,
                                    modifier = Modifier.blur(blurRadius)
                                )
                                HomeLayout.CRESCENT_BAR -> com.spinelauncher.ui.components.CrescentBarHomeScreen(
                                    state = state,
                                    iconCache = viewModel.iconCache,
                                    widgetHostManager = viewModel.widgetHostManager,
                                    callbacks = arcCallbacks,
                                    modifier = Modifier.blur(blurRadius)
                                )
                                else -> ThumbArcHomeScreen(
                                    state = state,
                                    iconCache = viewModel.iconCache,
                                    widgetHostManager = viewModel.widgetHostManager,
                                    callbacks = arcCallbacks,
                                    modifier = Modifier.blur(blurRadius)
                                )
                            }
                        }

                        HomeLayout.ORBIT_DIAL -> {
                            OrbitDialHomeScreen(
                                state = state,
                                iconCache = viewModel.iconCache,
                                callbacks = com.spinelauncher.ui.components.OrbitDialCallbacks(
                                    onLaunchApp = { app -> viewModel.launchApp(app) },
                                onLaunchShortcut = viewModel::launchShortcut,
                                onOpenCalendarEvent = viewModel::openCalendarEvent,
                                onRefreshWeatherOrSettings = viewModel::refreshWeatherOrOpenSettings,
                                onOpenAlertDigest = { viewModel.setAlertDigestOpen(true) },
                                onOpenQuickNoteEditor = { viewModel.setEditingQuickNote(true) },
                                onToggleFocusTask = viewModel::toggleFocusTask,
                                onOpenAddFocusTask = { viewModel.setAddingFocusTask(true) },
                                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                                onMediaSkipNext = viewModel::skipMediaNext,
                                onMediaSkipPrev = viewModel::skipMediaPrevious,
                                onOpenMusicAppOrPicker = viewModel::openPreferredMusicAppOrPicker,
                                onOpenMusicAppPicker = { viewModel.openMusicAppPicker(launchOnSelect = false) },
                                onOpenWeatherAppOrPicker = openWeather,
                                onOpenWeatherAppPicker = { viewModel.openWeatherAppPicker(launchOnSelect = false) },
                                onCycleCenterHubFace = viewModel::cycleCenterHubFace,
                                onOpenNotificationAccess = { showMediaAccess = true },
                                onExecuteQuickAction = handleQuickAction,
                                onExecuteDockSlot = viewModel::executeDockSlot,
                                onCustomizeDockSlot = viewModel::openDockSlotCustomizer,
                                onResetTimer = viewModel::resetTimer,
                                onToggleSubTray = viewModel::toggleSubTray,
                                onCloseSubTray = viewModel::closeSubTray,
                                onCustomizeSubTray = viewModel::openSubTrayCustomizer,
                                onDismissNotification = viewModel::dismissNotification,
                                onSelectDeck = viewModel::selectDeck,
                                onEditDeckDirect = { idx ->
                                    viewModel.setSettingsOpen(true)
                                    viewModel.setEditingDeck(idx)
                                },
                                onCycleDeck = viewModel::cycleDeck,
                                onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                onExpandShade = viewModel::expandNotificationShade,
                                onDoubleTapSleep = viewModel::triggerDoubleTapSleep,
                                onOpenGoogleFeed = viewModel::openGoogleDiscoverFeed,
                                onOpenSettings = { viewModel.setSettingsOpen(true) },
                                onSelectCenterHubFace = viewModel::setCenterHubFace,
                                onRequestEcosystemPermissions = requestEcosystemPermissions
                                ),
                                modifier = Modifier.blur(blurRadius)
                            )
                        }

                        HomeLayout.SPINE_RAIL -> {
                            SpineHomeScreen(
                                state = state,
                                iconCache = viewModel.iconCache,
                                widgetHostManager = viewModel.widgetHostManager,
                                onLaunchApp = { app -> viewModel.launchApp(app) },
                                onLaunchPackage = viewModel::launchByPackage,
                                onLaunchShortcut = viewModel::launchShortcut,
                                onOpenMusicFallback = viewModel::openMusicFallback,
                                onOpenCalendarEvent = viewModel::openCalendarEvent,
                                onRefreshWeatherOrSettings = viewModel::refreshWeatherOrOpenSettings,
                                onOpenAlertDigest = { viewModel.setAlertDigestOpen(true) },
                                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                                onMediaSkipNext = viewModel::skipMediaNext,
                                onMediaSkipPrev = viewModel::skipMediaPrevious,
                                onCycleCanvasMode = viewModel::cycleCanvasMode,
                                onPickWidget = ::launchWidgetPicker,
                                onClearWidget = viewModel::clearCanvasWidget,
                                onOpenQuickNoteEditor = { viewModel.setEditingQuickNote(true) },
                                onExecuteQuickAction = handleQuickAction,
                                onExecuteDockSlot = viewModel::executeDockSlot,
                                onCustomizeDockSlot = viewModel::openDockSlotCustomizer,
                                onResetTimer = viewModel::resetTimer,
                                onToggleTask = viewModel::toggleFocusTask,
                                onDeleteTask = viewModel::deleteFocusTask,
                                onOpenAddTaskDialog = { viewModel.setAddingFocusTask(true) },
                                onToggleSubTray = viewModel::toggleSubTray,
                                onCloseSubTray = viewModel::closeSubTray,
                                onCustomizeSubTray = viewModel::openSubTrayCustomizer,
                                onDismissNotification = viewModel::dismissNotification,
                                onSelectDeck = viewModel::selectDeck,
                                onEditDeckDirect = { idx ->
                                    viewModel.setSettingsOpen(true)
                                    viewModel.setEditingDeck(idx)
                                },
                                onCycleDeck = viewModel::cycleDeck,
                                onOpenDrawer = { viewModel.setDrawerOpen(true) },
                                onExpandShade = viewModel::expandNotificationShade,
                                onDoubleTapSleep = viewModel::triggerDoubleTapSleep,
                                onOpenGoogleFeed = viewModel::openGoogleDiscoverFeed,
                                onOpenSettings = { viewModel.setSettingsOpen(true) },
                                modifier = Modifier.blur(blurRadius)
                            )
                        }
                    }
                }
            }

            // Morphed T9 Quick-Dial / A-Z Drawer & Universal Search
            AnimatedVisibility(
                visible = state.isDrawerOpen && !editingHome,
                enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 8 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(210)) { it / 10 }
            ) {
                SpineDrawerScreen(
                    state = state,
                    iconCache = viewModel.iconCache,
                    onLaunchApp = { app -> viewModel.launchApp(app) },
                    onSetT9Pin = viewModel::setT9Pin,
                    onLaunchShortcut = viewModel::launchShortcut,
                    onDialContact = viewModel::dialContact,
                    onMessageContact = viewModel::messageContact,
                    onLaunchWebSearch = viewModel::launchWebSearch,
                    onOpenAppInfo = { app -> viewModel.openAppInfo(app) },
                    onUninstallApp = { app -> viewModel.uninstallApp(app) },
                    onRenameApp = { appId -> viewModel.setRenamingApp(appId) },
                    onToggleAppInActiveDeck = viewModel::toggleAppInActiveDeck,
                    onHideApp = viewModel::toggleHiddenApp,
                    onSelectProfile = viewModel::selectDrawerProfile,
                    onRevealHiddenProfile = viewModel::revealHiddenProfile,
                    onHideRevealedProfile = viewModel::hideRevealedProfile,
                    onToggleProfileQuietMode = viewModel::toggleProfileQuietMode,
                    onT9DigitsChange = viewModel::updateT9Digits,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSelectLetter = viewModel::selectScrubberLetter,
                    onRequestContactsPermission = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onClose = { viewModel.setDrawerOpen(false) }
                )
            }

            // Quiet Alert Digest & Inline Quick Reply Overlay
            val appLabelsByPkg = remember(state.allApps) {
                state.allApps.associate { it.packageName to it.label }
            }
            AnimatedVisibility(
                visible = state.isAlertDigestOpen,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 12 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(170)) { -it / 14 }
            ) {
                AlertDigestOverlay(
                    alerts = state.activeAlerts,
                    appLabelsByPackage = appLabelsByPkg,
                    notificationServiceConnected = state.notificationServiceConnected,
                    onSendReply = viewModel::sendInlineReply,
                    onOpenAlert = viewModel::openAlert,
                    onDismissAlert = viewModel::dismissNotification,
                    onClearAll = viewModel::clearAllAlerts,
                    onOpenNotificationSettings = viewModel::openNotificationAccessSettings,
                    onClose = { viewModel.setAlertDigestOpen(false) }
                )
            }

            // Mindful "Breathe Pause" & Screen-Time Pulse Overlay
            AnimatedVisibility(
                visible = state.mindfulPauseRequest != null,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(160))
            ) {
                state.mindfulPauseRequest?.let { req ->
                    BreathePauseOverlay(
                        request = req,
                        onStayHome = viewModel::dismissMindfulPause,
                        onContinueToApp = viewModel::confirmMindfulLaunch,
                        onOpenUsageAccessSettings = {
                            viewModel.dismissMindfulPause()
                            viewModel.openUsageAccessSettings()
                        }
                    )
                }
            }

            // Inline Quick Note Editor Overlay
            AnimatedVisibility(
                visible = state.isEditingQuickNote,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                InlineTextPromptOverlay(
                    title = "Quick Home Note",
                    placeholder = "Jot a thought or reminder...",
                    initialValue = state.prefs.quickNote,
                    onSave = viewModel::saveQuickNote,
                    onDismiss = { viewModel.setEditingQuickNote(false) }
                )
            }

            // Inline Add Focus Task Overlay
            AnimatedVisibility(
                visible = state.isAddingFocusTask,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                InlineTextPromptOverlay(
                    title = "Add Focus Task",
                    placeholder = "What matters today?",
                    initialValue = "",
                    onSave = viewModel::addFocusTask,
                    onDismiss = { viewModel.setAddingFocusTask(false) }
                )
            }

            // Minimalist Settings, Mood Presets, Sliders & Customizers Overlay
            AnimatedVisibility(
                visible = state.isSettingsOpen,
                enter = fadeIn(tween(200)) + slideInVertically(tween(250)) { it / 10 },
                exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { it / 12 }
            ) {
                SpineSettingsSheet(
                    state = state,
                    iconCache = viewModel.iconCache,
                    callbacks = com.spinelauncher.ui.components.SpineSettingsCallbacks(
                        editorTab = editor,
                        onEditHome = { editor = it },
                        sheetFraction = sheetFraction,
                        onSheetFraction = { sheetFraction = it },
                        onSetPins = viewModel::setSettingsPins,
                        onSetAnimateWeather = viewModel::setAnimateWeather,
                        onWeatherSetup = { showWeatherSetup = true },
                        onLivePreviewChange = { isLivePreviewingSlider = it },
                    onApplyMoodPreset = viewModel::applyMoodPreset,
                    onSetHomeLayout = viewModel::setHomeLayout,
                    onSetHaloRingEnabled = viewModel::setHaloRingEnabled,
                    onSetChargingAnimationEnabled = viewModel::setChargingAnimationEnabled,
                    onSetNotificationBadgeStyle = viewModel::setNotificationBadgeStyle,
                    onSetThemeMode = viewModel::setThemeMode,
                    onSetAppLanguage = viewModel::setAppLanguage,
                    onSetClockStyle = viewModel::setClockStyle,
                    onSetT9ThemeStyle = viewModel::setT9ThemeStyle,
                    onSetGlassMaterial = viewModel::setGlassMaterial,
                    onSetRailSide = viewModel::setRailSide,
                    onSetT9Option = viewModel::setT9Option,
                    onSetT9Pin = viewModel::setT9Pin,
                    onSetRotaryAppArchEnabled = viewModel::setRotaryAppArchEnabled,
                    onSetDrawerMode = viewModel::setDrawerMode,
                    onSetUseSystemWallpaper = viewModel::setUseSystemWallpaper,
                    onSetStudioWallpaper = viewModel::setStudioWallpaper,
                    onSetAutoDayNightWallpaperPair = viewModel::setAutoDayNightWallpaperPair,
                    onSetLightStudioWallpaper = viewModel::setLightStudioWallpaper,
                    onSetDarkStudioWallpaper = viewModel::setDarkStudioWallpaper,
                    onPickDayPhoto = { pickDayPhotoLauncher.launch(arrayOf("image/*")) },
                    onPickNightPhoto = { pickNightPhotoLauncher.launch(arrayOf("image/*")) },
                    onApplyStudioWallpaperTo = viewModel::applyStudioWallpaperTo,
                    onSetMaterialYouEnabled = viewModel::setMaterialYouEnabled,
                    onOpenSystemWallpaperPicker = viewModel::openSystemWallpaperPicker,
                    onSetHideStatusBar = viewModel::setHideStatusBar,
                    onSetHideDeckBar = viewModel::setHideDeckBar,
                    onSetShowOtherDeckAlerts = viewModel::setShowOtherDeckAlerts,
                    onSetCanvasMode = viewModel::setCanvasMode,
                    onSetExpressiveWidget = viewModel::setExpressiveWidget,
                    onSetCanvasWidgetHeightDp = viewModel::setCanvasWidgetHeightDp,
                    onPickWidget = {
                        viewModel.setSettingsOpen(false)
                        launchWidgetPicker()
                    },
                    onClearWidget = viewModel::clearCanvasWidget,
                    onToggleQuickAction = viewModel::toggleQuickActionEnabled,
                    onSetIconShapeStyle = viewModel::setIconShapeStyle,
                    onSetIconColorStyle = viewModel::setIconColorStyle,
                    onSetIconRenderStyle = viewModel::setIconRenderStyle,
                    onSetIconPack = viewModel::setIconPackPackage,
                    onSetUseBespokeVectors = viewModel::setUseBespokeVectors,
                    onSetShowAppLabels = viewModel::setShowAppLabels,
                    onSetIconSizeDp = viewModel::setIconSizeDp,
                    onSetRailBottomOffsetDp = viewModel::setRailBottomOffsetDp,
                    onSetClockSizeSp = viewModel::setClockSizeSp,
                    onSetGlassStrength = viewModel::setGlassStrength,
                    onSetWallpaperVignette = viewModel::setWallpaperVignette,
                    onSetSmartAutoDecks = viewModel::setSmartAutoDecks,
                    onSetSmartAutoDecksUseBluetooth = viewModel::setSmartAutoDecksUseBluetooth,
                    onSetDoubleTapToSleep = viewModel::setDoubleTapToSleep,
                    onSetSwipeDownForShade = viewModel::setSwipeDownForShade,
                    onSetSwipeRightForGoogleFeed = viewModel::setSwipeRightForGoogleFeed,
                    onSetWeatherCity = viewModel::setWeatherCity,
                    onSetTempUnit = viewModel::setTempUnit,
                    onEditDeck = viewModel::setEditingDeck,
                    onRenameDeck = viewModel::setRenamingDeck,
                    onToggleAppInDeck = viewModel::toggleAppInDeck,
                    onMoveAppInDeck = viewModel::moveAppInDeck,
                    onEditSubTray = viewModel::setEditingSubTray,
                    onToggleAppInSubTray = viewModel::toggleAppInSubTray,
                    onResetSubTray = viewModel::resetSubTray,
                    onRenameApp = viewModel::setRenamingApp,
                    onManageAnchors = viewModel::setManagingAnchors,
                    onTogglePinnedAnchor = viewModel::togglePinnedAnchor,
                    onClearPinnedAnchors = viewModel::clearPinnedAnchors,
                    onManageMindfulApps = viewModel::setManagingMindfulApps,
                    onToggleMindfulApp = viewModel::toggleMindfulApp,
                    onManageHiddenApps = viewModel::setManagingHiddenApps,
                    onToggleHiddenApp = viewModel::toggleHiddenApp,
                    onSetSeparateProfilesInDrawer = viewModel::setSeparateProfilesInDrawer,
                    onSetHideWorkProfile = viewModel::setHideWorkProfile,
                    onSetHidePrivateSpace = viewModel::setHidePrivateSpace,
                    onSetHideOtherProfiles = viewModel::setHideOtherProfiles,
                    onToggleProfileQuietMode = viewModel::toggleProfileQuietMode,
                    onExportBackup = { exportBackupLauncher.launch("spine_backup.json") },
                    onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    onReplayOnboarding = viewModel::replayOnboarding,
                    onSetAutoCheckUpdates = viewModel::setAutoCheckUpdates,
                    onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
                    onOpenUpdateDownload = { pendingUpdate = it },
                    onOpenFeedbackGitHub = viewModel::openFeedbackGitHub,
                    onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                    onOpenAccessibilitySettings = {
                        if (state.accessibilityConnected) {
                            viewModel.openAccessibilitySettings()
                        } else {
                            showAccessibilityDisclosure = true
                        }
                    },
                    onOpenUsageAccessSettings = viewModel::openUsageAccessSettings,
                    onRequestCalendarPermission = {
                        calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    },
                    onRequestContactsPermission = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onOpenDefaultLauncher = viewModel::openDefaultLauncherSettings,
                    onPickPreferredMusicApp = { viewModel.openMusicAppPicker(launchOnSelect = false) },
                    onPickPreferredWeatherApp = { viewModel.openWeatherAppPicker(launchOnSelect = false) },
                    onSetLivingAmbientPillEnabled = viewModel::setLivingAmbientPillEnabled,
                    onSetRadialEdgeWheelEnabled = viewModel::setRadialEdgeWheelEnabled,
                    onSetRadialEdgeWheelSide = viewModel::setRadialEdgeWheelSide,
                    onSetDepthClockEnabled = viewModel::setDepthClockEnabled,
                    onOpenShareSetup = { viewModel.setShareSetupOpen(true) },
                    packStoreState = packStoreState,
                    onRefreshPackStore = viewModel::refreshPackStore,
                    onDownloadStorePack = { pack ->
                        viewModel.downloadAndInstallPack(pack) { intent ->
                            runCatching { context.startActivity(intent) }
                        }
                    },
                    onOpenIconStore = { isIconStoreOpen = true },
                    onPreviewStandby = { showStandbyPreview = true },
                    onClose = { viewModel.setSettingsOpen(false) }
                    )
                )
            }

            // Full-Screen Interactive Spine Standby Preview Overlay (4 Worlds + 3 AM Sleep Shield toggle)
            AnimatedVisibility(
                visible = showStandbyPreview,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(180))
            ) {
                val standbyPrefs = remember(context) {
                    context.getSharedPreferences("spine_standby_prefs", android.content.Context.MODE_PRIVATE)
                }
                val initialWorld = remember(showStandbyPreview) {
                    runCatching { standbyPrefs.getInt("standby_world_index", 0) }.getOrDefault(0)
                }
                val nextAlarmText = remember(showStandbyPreview, state.clockBattery.timeText) {
                    runCatching {
                        val am = context.getSystemService(android.content.Context.ALARM_SERVICE) as? android.app.AlarmManager
                        val next = am?.nextAlarmClock?.triggerTime ?: return@runCatching null
                        val fmt = if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
                        java.text.SimpleDateFormat(fmt, java.util.Locale.getDefault()).format(java.util.Date(next))
                    }.getOrNull()
                }
                val weatherSummary = state.weather?.let { "${it.tempDisplay}° ${it.condition}" }
                com.spinelauncher.ui.components.SpineStandbyScreen(
                    timeText = state.clockBattery.timeText,
                    dateText = state.clockBattery.dateText,
                    batteryPercent = state.clockBattery.batteryPercent,
                    isFull = state.clockBattery.batteryPercent >= 100,
                    nextAlarmText = nextAlarmText,
                    weatherSummary = weatherSummary,
                    nowPlaying = state.nowPlaying,
                    isSleepShield = false,
                    initialWorldIndex = initialWorld,
                    isPreview = true,
                    onWorldChanged = { idx ->
                        runCatching { standbyPrefs.edit().putInt("standby_world_index", idx).apply() }
                    },
                    onMediaPrev = viewModel::skipMediaPrevious,
                    onMediaPlayPause = viewModel::toggleMediaPlayPause,
                    onMediaNext = viewModel::skipMediaNext,
                    onDismiss = { showStandbyPreview = false }
                )
            }

            // Dedicated Full-Screen Spine Icon Store Overlay
            AnimatedVisibility(
                visible = isIconStoreOpen,
                enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 8 },
                exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { it / 10 }
            ) {
                com.spinelauncher.ui.components.SpineIconStoreScreen(
                    storeState = packStoreState,
                    installedIconPacks = state.installedIconPacks,
                    activeIconPackPackage = state.prefs.iconPackPackage,
                    matchBundleCenterpiece = state.prefs.matchBundleCenterpiece,
                    onSetMatchBundleCenterpiece = viewModel::setMatchBundleCenterpiece,
                    onRefresh = viewModel::refreshPackStore,
                    onDownloadPack = { pack ->
                        viewModel.downloadAndInstallPack(pack) { intent ->
                            runCatching { context.startActivity(intent) }
                        }
                    },
                    onApplyPack = viewModel::setIconPackPackage,
                    onApplyBundle = viewModel::applyPackBundle,
                    onApplyWallpaperOnly = viewModel::applyBundleWallpaperOnly,
                    onClose = { isIconStoreOpen = false }
                )
            }

            // Share Your Spine Setup Card Overlay (QR code, color swatches & setup code)
            AnimatedVisibility(
                visible = state.isShareSetupOpen,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                com.spinelauncher.ui.components.SetupShareCardOverlay(
                    state = state,
                    onShareCode = { code ->
                        runCatching {
                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            cm?.setPrimaryClip(android.content.ClipData.newPlainText("Spine Setup Code", code))
                        }
                        runCatching {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "My Spine Launcher Setup")
                                putExtra(Intent.EXTRA_TEXT, "Check out my Spine Launcher setup! Import this code in Spine Settings → Share Your Spine Setup:\n\n$code")
                            }
                            context.startActivity(Intent.createChooser(share, "Share Spine Setup Code"))
                        }
                    },
                    onCopyCode = { code ->
                        runCatching {
                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            cm?.setPrimaryClip(android.content.ClipData.newPlainText("Spine Setup Code", code))
                            viewModel.showStatusToast("Setup code copied ✓")
                        }
                    },
                    onImportCode = viewModel::importSetupCode,
                    onOpenQrScanner = openQrScanner,
                    onDismiss = { viewModel.setShareSetupOpen(false) }
                )
            }

            // Preferred Music App Picker Overlay (for Circular Music Dome & Settings)
            AnimatedVisibility(
                visible = state.isPickingPreferredMusicApp,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 10 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 12 }
            ) {
                MusicAppPickerOverlay(
                    allApps = state.allApps,
                    selectedAppId = state.prefs.preferredMusicAppId,
                    prefs = state.prefs,
                    iconCache = viewModel.iconCache,
                    onSelectApp = viewModel::selectPreferredMusicApp,
                    onClearPreferred = viewModel::clearPreferredMusicApp,
                    onDismiss = viewModel::dismissMusicAppPicker
                )
            }

            // Preferred Weather App Picker Overlay (for Circular Weather Dome & Settings — includes Google Weather)
            AnimatedVisibility(
                visible = state.isPickingPreferredWeatherApp,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 10 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 12 }
            ) {
                WeatherAppPickerOverlay(
                    allApps = state.allApps,
                    selectedAppId = state.prefs.preferredWeatherAppId,
                    prefs = state.prefs,
                    iconCache = viewModel.iconCache,
                    onSelectGoogleWeather = viewModel::selectGoogleWeather,
                    onSelectApp = viewModel::selectPreferredWeatherApp,
                    onClearPreferred = viewModel::clearPreferredWeatherApp,
                    onDismiss = viewModel::dismissWeatherAppPicker
                )
            }

            // Long-Press Bottom Shortcut Dock Customizer Overlay
            AnimatedVisibility(
                visible = state.editingDockSlotKey != null,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 10 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 12 }
            ) {
                state.editingDockSlotKey?.let { slotKey ->
                    DockShortcutCustomizerOverlay(
                        slotKey = slotKey,
                        state = state,
                        iconCache = viewModel.iconCache,
                        onSelectTarget = { target ->
                            viewModel.setCustomDockSlot(slotKey, target)
                            viewModel.setEditingDockSlot(null)
                        },
                        onResetDefault = {
                            viewModel.setCustomDockSlot(slotKey, null)
                            viewModel.setEditingDockSlot(null)
                        },
                        onResetTimer = {
                            viewModel.resetTimer()
                            viewModel.setEditingDockSlot(null)
                        },
                        onDismiss = { viewModel.setEditingDockSlot(null) }
                    )
                }
            }

            // Explicit Prominent Disclosure before opening Android Accessibility Settings
            AnimatedVisibility(
                visible = showAccessibilityDisclosure,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                com.spinelauncher.ui.components.AccessibilityDisclosureOverlay(
                    onAgreeAndContinue = {
                        showAccessibilityDisclosure = false
                        viewModel.openAccessibilitySettings()
                    },
                    onDecline = { showAccessibilityDisclosure = false }
                )
            }

            // 3-Step Interactive First-Run Welcome Onboarding Tour
            AnimatedVisibility(
                visible = !state.prefs.hasCompletedOnboarding,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(180))
            ) {
                com.spinelauncher.ui.components.WelcomeOnboardingOverlay(
                    prefs = state.prefs,
                    notificationServiceConnected = state.notificationServiceConnected,
                    isDefaultHome = state.isDefaultHome,
                    onSetHomeLayout = viewModel::setHomeLayout,
                    onSetThemeMode = viewModel::setThemeMode,
                    onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                    onOpenDefaultLauncher = viewModel::openDefaultLauncherSettings,
                    onFinish = viewModel::completeOnboarding
                )
            }

            // Inline App Nickname Editor Overlay (above Drawer & Settings!)
            val renamingApp = state.renamingAppId?.let { id -> state.allApps.firstOrNull { it.id == id } }
            AnimatedVisibility(
                visible = renamingApp != null,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(130))
            ) {
                if (renamingApp != null) {
                    InlineTextPromptOverlay(
                        title = "Rename ${renamingApp.originalLabel}",
                        placeholder = "Leave blank to restore default name",
                        initialValue = state.prefs.appNicknames[renamingApp.id] ?: renamingApp.label,
                        onSave = { newName -> viewModel.saveAppNickname(renamingApp.id, newName) },
                        onDismiss = { viewModel.setRenamingApp(null) }
                    )
                }
            }

            // Inline Deck Rename Editor Overlay (above Settings!)
            val renamingDeck = state.renamingDeckId?.let { id -> state.decks.firstOrNull { it.id == id } }
            AnimatedVisibility(
                visible = renamingDeck != null,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(130))
            ) {
                if (renamingDeck != null) {
                    InlineTextPromptOverlay(
                        title = "Rename ${renamingDeck.name} Deck",
                        placeholder = "Leave blank to restore default name",
                        initialValue = renamingDeck.name,
                        onSave = { newName -> viewModel.saveCustomDeckName(renamingDeck.id, newName) },
                        onDismiss = { viewModel.setRenamingDeck(null) }
                    )
                }
            }

            // Subtle Frosted Status Toast (Backup exported, Reply sent, Preset applied, Widget added)
            AnimatedVisibility(
                visible = state.statusMessage != null,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 52.dp)
            ) {
                state.statusMessage?.let { msg ->
                    val pillShape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(palette.scrubberActiveBg)
                            .border(1.dp, palette.glassBorder, pillShape)
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = msg,
                            color = palette.scrubberActiveInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            ChargingOverlayHost(state = state)
        }
    }
}

/** Plays the layout-matched charging animation for a few seconds when the charger is plugged in. */
@Composable
private fun ChargingOverlayHost(state: LauncherUiState) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    var level by remember { mutableIntStateOf(state.clockBattery.batteryPercent.coerceIn(0, 100)) }
    var showToken by remember { mutableIntStateOf(0) }
    var settled by remember { mutableStateOf(false) }
    val enabled = state.prefs.chargingAnimationEnabled

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1200)
        settled = true
    }

    var prevCharging by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(state.clockBattery.isCharging, state.clockBattery.batteryPercent, enabled, settled) {
        val nowCharging = state.clockBattery.isCharging
        val wasCharging = prevCharging
        prevCharging = nowCharging
        if (visible && nowCharging) {
            level = state.clockBattery.batteryPercent.coerceIn(0, 100)
        }
        if (enabled && settled && wasCharging == false && nowCharging) {
            level = state.clockBattery.batteryPercent.coerceIn(0, 100)
            visible = true
            showToken++
        } else if (!nowCharging && visible) {
            visible = false
        }
    }

    LaunchedEffect(showToken) {
        if (showToken > 0) {
            kotlinx.coroutines.delay(4200)
            visible = false
        }
    }

    val timeText = remember(showToken) {
        val pattern = if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
        android.text.format.DateFormat.format(pattern, java.util.Calendar.getInstance()).toString()
    }

    AnimatedVisibility(visible = visible, enter = fadeIn(tween(350)), exit = fadeOut(tween(450))) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) { visible = false }
        ) {
            com.spinelauncher.ui.components.ChargingAnimation(
                layout = state.prefs.homeLayout,
                level = level,
                isFull = level >= 100,
                isLight = state.isLightMode,
                railSide = state.prefs.railSide,
                timeText = timeText
            )
        }
    }
}

/** Safe fallback recovery card shown only if Spine crashes repeatedly within 15 seconds. */
@Composable
private fun CrashRecoveryScreen(
    report: String,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val scroll = androidx.compose.foundation.rememberScrollState()
    var copied by remember { mutableStateOf(false) }

    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color(0xFF0B110E))
            .padding(horizontal = 20.dp, vertical = 48.dp)
            .navigationBarsPadding()
    ) {
        Text(
            text = "Spine Launcher Recovery",
            color = androidx.compose.ui.graphics.Color(0xFFF1F7F3),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Spine caught a startup crash so it wouldn't loop. Copy the details below to share, or tap Retry.",
            color = androidx.compose.ui.graphics.Color(0xFFA7B8AE),
            fontSize = 13.sp
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(14.dp))
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
        ) {
            val pill = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .clip(pill)
                    .background(androidx.compose.ui.graphics.Color(0xFF2D6A4F))
                    .clickable {
                        runCatching {
                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            cm.setPrimaryClip(android.content.ClipData.newPlainText("Spine Crash", report))
                            copied = true
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (copied) "Copied ✓" else "Copy Error",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .clip(pill)
                    .background(androidx.compose.ui.graphics.Color(0xFF1B2822))
                    .border(1.dp, androidx.compose.ui.graphics.Color(0xFF395246), pill)
                    .clickable(onClick = onRetry)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Retry Launch",
                    color = androidx.compose.ui.graphics.Color(0xFFF1F7F3),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(androidx.compose.ui.graphics.Color(0xFF111A16))
                .border(1.dp, androidx.compose.ui.graphics.Color(0xFF25352E), RoundedCornerShape(14.dp))
                .padding(12.dp)
                .verticalScroll(scroll)
        ) {
            Text(
                text = report,
                color = androidx.compose.ui.graphics.Color(0xFFD7E6DD),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
