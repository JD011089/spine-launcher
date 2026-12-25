package com.spinelauncher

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SpineLauncherRoot(
                state = state,
                viewModel = viewModel
            )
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
private fun SpineLauncherRoot(
    state: LauncherUiState,
    viewModel: LauncherViewModel
) {
    val view = LocalView.current
    val context = LocalContext.current
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()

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
        if (granted) viewModel.showStatusToast("Contacts search active ✓")
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshGlances(forceWeather = granted)
        if (granted) viewModel.showStatusToast("Local weather location active ✓")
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

    var showAccessibilityDisclosure by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        when {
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

    var isLivePreviewingSlider by remember { mutableStateOf(false) }
    LaunchedEffect(state.isSettingsOpen) {
        if (!state.isSettingsOpen) isLivePreviewingSlider = false
    }

    val hasModalOverlay = state.isDrawerOpen ||
        (state.isSettingsOpen && !isLivePreviewingSlider) ||
        !state.prefs.hasCompletedOnboarding ||
        showAccessibilityDisclosure ||
        state.isAlertDigestOpen ||
        state.isPickingPreferredMusicApp ||
        state.isPickingPreferredWeatherApp ||
        state.mindfulPauseRequest != null ||
        state.isEditingQuickNote ||
        state.isAddingFocusTask ||
        state.editingDockSlotKey != null ||
        state.renamingAppId != null ||
        state.renamingDeckId != null
    val blurRadius by animateDpAsState(
        targetValue = if (hasModalOverlay) 16.dp else 0.dp,
        animationSpec = tween(160),
        label = "homeBlur"
    )

    SpineTheme(
        isLight = state.isLightMode,
        glassStrength = state.prefs.glassStrength,
        materialYouEnabled = state.prefs.materialYouEnabled
    ) {
        val palette = LocalSpinePalette.current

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
                visible = !state.isDrawerOpen,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(180))
            ) {
                when (state.prefs.homeLayout) {
                    HomeLayout.THUMB_ARC -> {
                        ThumbArcHomeScreen(
                            state = state,
                            iconCache = viewModel.iconCache,
                            widgetHostManager = viewModel.widgetHostManager,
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
                            onOpenWeatherAppOrPicker = viewModel::openPreferredWeatherAppOrPicker,
                            onOpenWeatherAppPicker = { viewModel.openWeatherAppPicker(launchOnSelect = false) },
                            onSelectCenterHubFace = viewModel::setCenterHubFace,
                            onCycleCenterHubFace = viewModel::cycleCenterHubFace,
                            onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                            onExecuteQuickAction = viewModel::executeQuickAction,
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
                            modifier = Modifier.blur(blurRadius)
                        )
                    }

                    HomeLayout.ORBIT_DIAL -> {
                        OrbitDialHomeScreen(
                            state = state,
                            iconCache = viewModel.iconCache,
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
                            onOpenWeatherAppOrPicker = viewModel::openPreferredWeatherAppOrPicker,
                            onOpenWeatherAppPicker = { viewModel.openWeatherAppPicker(launchOnSelect = false) },
                            onCycleCenterHubFace = viewModel::cycleCenterHubFace,
                            onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                            onExecuteQuickAction = viewModel::executeQuickAction,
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
                            onExecuteQuickAction = viewModel::executeQuickAction,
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

            // Morphed T9 Quick-Dial / A-Z Drawer & Universal Search
            AnimatedVisibility(
                visible = state.isDrawerOpen,
                enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 8 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(210)) { it / 10 }
            ) {
                SpineDrawerScreen(
                    state = state,
                    iconCache = viewModel.iconCache,
                    onLaunchApp = { app -> viewModel.launchApp(app) },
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
                    onLivePreviewChange = { isLivePreviewingSlider = it },
                    onApplyMoodPreset = viewModel::applyMoodPreset,
                    onSetHomeLayout = viewModel::setHomeLayout,
                    onSetHaloRingEnabled = viewModel::setHaloRingEnabled,
                    onSetNotificationBadgeStyle = viewModel::setNotificationBadgeStyle,
                    onSetThemeMode = viewModel::setThemeMode,
                    onSetRailSide = viewModel::setRailSide,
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
                    onOpenUpdateDownload = viewModel::openUpdateDownload,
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
                    onClose = { viewModel.setSettingsOpen(false) }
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
        }
    }
}
