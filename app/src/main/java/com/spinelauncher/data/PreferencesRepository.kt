package com.spinelauncher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.spineDataStore by preferencesDataStore(name = "spine_launcher_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SETTINGS_PINS = stringPreferencesKey("settings_pins")
        val ANIMATE_WEATHER = booleanPreferencesKey("animate_weather")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HOME_LAYOUT = stringPreferencesKey("home_layout")
        val MIGRATED_V22_THUMB_ARC = booleanPreferencesKey("migrated_v22_thumb_arc")
        val HALO_RING_ENABLED = booleanPreferencesKey("halo_ring_enabled")
        val CHARGING_ANIMATION_ENABLED = booleanPreferencesKey("charging_animation_enabled")
        val NOTIFICATION_BADGE_STYLE = stringPreferencesKey("notification_badge_style")
        val RAIL_SIDE = stringPreferencesKey("rail_side")
        val t9 = T9Option.entries.associateWith { booleanPreferencesKey("t9_" + it.name) }
        val DRAWER_MODE = stringPreferencesKey("drawer_mode")
        val USE_SYSTEM_WALLPAPER = booleanPreferencesKey("use_system_wallpaper")
        val STUDIO_WALLPAPER = stringPreferencesKey("studio_wallpaper")
        val STUDIO_WALLPAPER_TARGET = stringPreferencesKey("studio_wallpaper_target")
        val MATERIAL_YOU_ENABLED = booleanPreferencesKey("material_you_enabled")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val LAST_UPDATE_CHECK_MILLIS = longPreferencesKey("last_update_check_millis")
        val HIDE_STATUS_BAR = booleanPreferencesKey("hide_status_bar")
        val HIDE_DECK_BAR = booleanPreferencesKey("hide_deck_bar")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val ACTIVE_DECK = intPreferencesKey("active_deck")
        val DECK_DAILY = stringPreferencesKey("deck_daily")
        val DECK_WORK = stringPreferencesKey("deck_work")
        val DECK_CHILL = stringPreferencesKey("deck_chill")
        val DECK_NAMES = stringPreferencesKey("deck_names")
        val SUB_TRAYS = stringPreferencesKey("sub_trays")
        val CUSTOM_DOCK_SLOTS = stringPreferencesKey("custom_dock_slots")
        val PINNED_ANCHORS = stringPreferencesKey("pinned_anchors")
        val APP_NICKNAMES = stringPreferencesKey("app_nicknames")
        val MINDFUL_APPS = stringPreferencesKey("mindful_apps")
        val HIDDEN_APPS = stringPreferencesKey("hidden_apps")
        val SEPARATE_PROFILES_IN_DRAWER = booleanPreferencesKey("separate_profiles_in_drawer")
        val HIDE_WORK_PROFILE = booleanPreferencesKey("hide_work_profile")
        val HIDE_PRIVATE_SPACE = booleanPreferencesKey("hide_private_space")
        val HIDE_OTHER_PROFILES = booleanPreferencesKey("hide_other_profiles")
        val LAUNCH_COUNTS = stringPreferencesKey("launch_counts")

        val ICON_SHAPE_STYLE = stringPreferencesKey("icon_shape_style")
        val ICON_COLOR_STYLE = stringPreferencesKey("icon_color_style")
        val ICON_RENDER_STYLE = stringPreferencesKey("icon_render_style")
        val ICON_PACK_PACKAGE = stringPreferencesKey("icon_pack_package")
        val USE_BESPOKE_VECTORS = booleanPreferencesKey("use_bespoke_vectors")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
        val RAIL_BOTTOM_OFFSET_DP = floatPreferencesKey("rail_bottom_offset_dp")
        val CLOCK_SIZE_SP = floatPreferencesKey("clock_size_sp")
        val GLASS_STRENGTH = floatPreferencesKey("glass_strength")
        val WALLPAPER_VIGNETTE = booleanPreferencesKey("wallpaper_vignette")

        val CANVAS_MODE = stringPreferencesKey("canvas_mode")
        val CANVAS_WIDGET_ID = intPreferencesKey("canvas_widget_id")
        val CANVAS_WIDGET_HEIGHT_DP = floatPreferencesKey("canvas_widget_height_dp")
        val ENABLED_QUICK_ACTIONS = stringPreferencesKey("enabled_quick_actions")
        val QUICK_NOTE = stringPreferencesKey("quick_note")
        val FOCUS_TASKS = stringPreferencesKey("focus_tasks")

        val SMART_AUTO_DECKS = booleanPreferencesKey("smart_auto_decks")
        val SMART_AUTO_DECKS_BT = booleanPreferencesKey("smart_auto_decks_bt")
        val DOUBLE_TAP_SLEEP = booleanPreferencesKey("double_tap_sleep")
        val SWIPE_DOWN_SHADE = booleanPreferencesKey("swipe_down_shade")
        val SWIPE_RIGHT_GOOGLE_FEED = booleanPreferencesKey("swipe_right_google_feed")

        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val PREFERRED_MUSIC_APP_ID = stringPreferencesKey("preferred_music_app_id")
        val PREFERRED_WEATHER_APP_ID = stringPreferencesKey("preferred_weather_app_id")
        val EXPRESSIVE_WIDGET = stringPreferencesKey("expressive_widget")
        val CENTER_HUB_FACE = stringPreferencesKey("center_hub_face")
        val SHOW_OTHER_DECK_ALERTS = booleanPreferencesKey("show_other_deck_alerts")
        val AUTO_DAY_NIGHT_WALLPAPER_PAIR = booleanPreferencesKey("auto_day_night_wallpaper_pair")
        val LIGHT_STUDIO_WALLPAPER = stringPreferencesKey("light_studio_wallpaper")
        val DARK_STUDIO_WALLPAPER = stringPreferencesKey("dark_studio_wallpaper")
        val LIVING_AMBIENT_PILL_ENABLED = booleanPreferencesKey("living_ambient_pill_enabled")
        val RADIAL_EDGE_WHEEL_ENABLED = booleanPreferencesKey("radial_edge_wheel_enabled")
        val RADIAL_EDGE_WHEEL_SIDE = stringPreferencesKey("radial_edge_wheel_side")
        val DEPTH_CLOCK_ENABLED = booleanPreferencesKey("depth_clock_enabled")
        val MATCH_BUNDLE_CENTERPIECE = booleanPreferencesKey("match_bundle_centerpiece")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val T9_THEME_STYLE = stringPreferencesKey("t9_theme_style")
        val GLASS_MATERIAL = stringPreferencesKey("glass_material")
        val T9_PINNED_APPS = stringPreferencesKey("t9_pinned_apps")
        val ROTARY_APP_ARCH_ENABLED = booleanPreferencesKey("rotary_app_arch_enabled")
    }

    val prefs: Flow<LauncherPrefs> = context.spineDataStore.data.map { p ->
        val theme = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.AUTO_WALLPAPER.name) }
            .getOrDefault(ThemeMode.AUTO_WALLPAPER)
        val homeLayout = runCatching { HomeLayout.valueOf(p[Keys.HOME_LAYOUT] ?: HomeLayout.THUMB_ARC.name) }
            .getOrDefault(HomeLayout.THUMB_ARC)
        val badgeStyle = runCatching {
            NotificationBadgeStyle.valueOf(p[Keys.NOTIFICATION_BADGE_STYLE] ?: NotificationBadgeStyle.COUNT.name)
        }.getOrDefault(NotificationBadgeStyle.COUNT)
        val rail = runCatching { RailSide.valueOf(p[Keys.RAIL_SIDE] ?: RailSide.RIGHT.name) }
            .getOrDefault(RailSide.RIGHT)
        val drawerMode = runCatching { DrawerMode.valueOf(p[Keys.DRAWER_MODE] ?: DrawerMode.T9_DIAL.name) }
            .getOrDefault(DrawerMode.T9_DIAL)
        val studioWallpaper = runCatching {
            StudioWallpaper.valueOf(p[Keys.STUDIO_WALLPAPER] ?: StudioWallpaper.SUNLIT_ATRIUM.name)
        }.getOrDefault(StudioWallpaper.SUNLIT_ATRIUM)
        val studioWallpaperTarget = runCatching {
            StudioWallpaperTarget.valueOf(p[Keys.STUDIO_WALLPAPER_TARGET] ?: StudioWallpaperTarget.HOME_ONLY.name)
        }.getOrDefault(StudioWallpaperTarget.HOME_ONLY)
        val iconShape = runCatching {
            IconShapeStyle.valueOf(p[Keys.ICON_SHAPE_STYLE] ?: IconShapeStyle.SCULPTED_LEAF.name)
        }.getOrDefault(IconShapeStyle.SCULPTED_LEAF)
        val iconColor = runCatching {
            IconColorStyle.valueOf(p[Keys.ICON_COLOR_STYLE] ?: IconColorStyle.STAINED_GLASS.name)
        }.getOrDefault(IconColorStyle.STAINED_GLASS)
        val iconStyle = runCatching {
            IconRenderStyle.valueOf(p[Keys.ICON_RENDER_STYLE] ?: IconRenderStyle.PURE_SILHOUETTE.name)
        }.getOrDefault(IconRenderStyle.PURE_SILHOUETTE)
        // Migrate old v0.4 CanvasMode names smoothly
        val canvasMode = when (p[Keys.CANVAS_MODE]) {
            "TIMELINE_PLUS", "TIMELINE", null -> CanvasMode.TIMELINE
            "FOCUS_STACK", "FOCUS" -> CanvasMode.FOCUS
            "TELEMETRY", "WEATHER" -> CanvasMode.WEATHER
            "MEDIA" -> CanvasMode.MEDIA
            "WIDGET" -> CanvasMode.WIDGET
            "CLEAN" -> CanvasMode.CLEAN
            else -> CanvasMode.TIMELINE
        }
        val enabledActions = p[Keys.ENABLED_QUICK_ACTIONS]?.takeIf { it.isNotBlank() }?.let { raw ->
            decodeList(raw).mapNotNull { name -> runCatching { QuickActionType.valueOf(name) }.getOrNull() }
        }?.takeIf { it.isNotEmpty() } ?: QuickActionType.entries.toList()

        val tempUnit = runCatching {
            TempUnit.valueOf(p[Keys.TEMP_UNIT] ?: TempUnit.FAHRENHEIT.name)
        }.getOrDefault(TempUnit.FAHRENHEIT)

        val decks = mutableMapOf<String, List<String>>()
        p[Keys.DECK_DAILY]?.takeIf { it.isNotBlank() }?.let { decks["daily"] = decodeList(it) }
        p[Keys.DECK_WORK]?.takeIf { it.isNotBlank() }?.let { decks["work"] = decodeList(it) }
        p[Keys.DECK_CHILL]?.takeIf { it.isNotBlank() }?.let { decks["chill"] = decodeList(it) }

        LauncherPrefs(
            themeMode = theme,
            homeLayout = homeLayout,
            settingsPins = SettingsPin.decode(p[Keys.SETTINGS_PINS]),
            animateWeather = p[Keys.ANIMATE_WEATHER] ?: true,
            haloRingEnabled = p[Keys.HALO_RING_ENABLED] ?: true,
            chargingAnimationEnabled = p[Keys.CHARGING_ANIMATION_ENABLED] ?: true,
            notificationBadgeStyle = badgeStyle,
            railSide = rail,
            t9Options = T9Option.entries.filter { p[Keys.t9.getValue(it)] ?: it.default }.toSet(),
            drawerMode = drawerMode,
            useSystemWallpaper = p[Keys.USE_SYSTEM_WALLPAPER] ?: true,
            studioWallpaper = studioWallpaper,
            studioWallpaperTarget = studioWallpaperTarget,
            materialYouEnabled = p[Keys.MATERIAL_YOU_ENABLED] ?: true,
            autoCheckUpdates = p[Keys.AUTO_CHECK_UPDATES] ?: true,
            lastUpdateCheckMillis = p[Keys.LAST_UPDATE_CHECK_MILLIS] ?: 0L,
            hideStatusBar = p[Keys.HIDE_STATUS_BAR] ?: false,
            hideDeckBar = p[Keys.HIDE_DECK_BAR] ?: false,
            hasCompletedOnboarding = p[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            activeDeckIndex = (p[Keys.ACTIVE_DECK] ?: 0).coerceIn(0, 2),
            customDecks = decks,
            customDeckNames = decodeStringMap(p[Keys.DECK_NAMES].orEmpty()),
            customSubTrays = decodeMapOfLists(p[Keys.SUB_TRAYS].orEmpty()),
            customDockSlots = decodeStringMap(p[Keys.CUSTOM_DOCK_SLOTS].orEmpty()),
            pinnedAnchorIds = decodeList(p[Keys.PINNED_ANCHORS].orEmpty()).take(2),
            appNicknames = decodeStringMap(p[Keys.APP_NICKNAMES].orEmpty()),
            t9PinnedApps = decodeStringMap(p[Keys.T9_PINNED_APPS].orEmpty()),
            rotaryAppArchEnabled = p[Keys.ROTARY_APP_ARCH_ENABLED] ?: true,
            mindfulAppIds = decodeList(p[Keys.MINDFUL_APPS].orEmpty()).toSet(),
            hiddenAppIds = decodeList(p[Keys.HIDDEN_APPS].orEmpty()).toSet(),
            separateProfilesInDrawer = p[Keys.SEPARATE_PROFILES_IN_DRAWER] ?: true,
            hideWorkProfile = p[Keys.HIDE_WORK_PROFILE] ?: false,
            hidePrivateSpace = p[Keys.HIDE_PRIVATE_SPACE] ?: false,
            hideOtherProfiles = p[Keys.HIDE_OTHER_PROFILES] ?: false,
            launchCounts = decodeCounts(p[Keys.LAUNCH_COUNTS].orEmpty()),
            iconShapeStyle = iconShape,
            iconColorStyle = iconColor,
            iconRenderStyle = iconStyle,
            iconPackPackage = p[Keys.ICON_PACK_PACKAGE]?.takeIf { it.isNotBlank() },
            useBespokeVectors = p[Keys.USE_BESPOKE_VECTORS] ?: true,
            showAppLabels = p[Keys.SHOW_APP_LABELS] ?: true,
            iconSizeDp = (p[Keys.ICON_SIZE_DP] ?: 50f).coerceIn(44f, 64f),
            railBottomOffsetDp = (p[Keys.RAIL_BOTTOM_OFFSET_DP] ?: 38f).coerceIn(12f, 150f),
            clockSizeSp = (p[Keys.CLOCK_SIZE_SP] ?: 60f).coerceIn(46f, 80f),
            glassStrength = (p[Keys.GLASS_STRENGTH] ?: 0.65f).coerceIn(0.2f, 1f),
            wallpaperVignette = p[Keys.WALLPAPER_VIGNETTE] ?: true,
            canvasMode = canvasMode,
            canvasWidgetId = p[Keys.CANVAS_WIDGET_ID] ?: 0,
            canvasWidgetHeightDp = (p[Keys.CANVAS_WIDGET_HEIGHT_DP] ?: 152f).coerceIn(110f, 260f),
            enabledQuickActions = enabledActions,
            quickNote = p[Keys.QUICK_NOTE].orEmpty(),
            focusTasks = decodeTasks(p[Keys.FOCUS_TASKS].orEmpty()),
            smartAutoDecks = p[Keys.SMART_AUTO_DECKS] ?: false,
            smartAutoDecksUseBluetooth = p[Keys.SMART_AUTO_DECKS_BT] ?: false,
            doubleTapToSleep = p[Keys.DOUBLE_TAP_SLEEP] ?: true,
            swipeDownForShade = p[Keys.SWIPE_DOWN_SHADE] ?: true,
            swipeRightForGoogleFeed = p[Keys.SWIPE_RIGHT_GOOGLE_FEED] ?: true,
            weatherCity = p[Keys.WEATHER_CITY].orEmpty(),
            tempUnit = tempUnit,
            preferredMusicAppId = p[Keys.PREFERRED_MUSIC_APP_ID]?.takeIf { it.isNotBlank() },
            preferredWeatherAppId = p[Keys.PREFERRED_WEATHER_APP_ID]?.takeIf { it.isNotBlank() },
            expressiveWidget = p[Keys.EXPRESSIVE_WIDGET]
                ?.let { runCatching { ExpressiveHomeWidget.valueOf(it) }.getOrNull() }
                ?: ExpressiveHomeWidget.NONE,
            centerHubFace = p[Keys.CENTER_HUB_FACE]
                ?.let { runCatching { CenterHubFace.valueOf(it) }.getOrNull() }
                ?: CenterHubFace.PRIMARY,
            showOtherDeckAlerts = p[Keys.SHOW_OTHER_DECK_ALERTS] ?: true,
            autoDayNightWallpaperPair = p[Keys.AUTO_DAY_NIGHT_WALLPAPER_PAIR] ?: false,
            lightStudioWallpaper = p[Keys.LIGHT_STUDIO_WALLPAPER]
                ?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() }
                ?: StudioWallpaper.PORCELAIN_DAWN,
            darkStudioWallpaper = p[Keys.DARK_STUDIO_WALLPAPER]
                ?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() }
                ?: StudioWallpaper.OBSIDIAN_PEAKS,
            livingAmbientPillEnabled = p[Keys.LIVING_AMBIENT_PILL_ENABLED] ?: true,
            radialEdgeWheelEnabled = p[Keys.RADIAL_EDGE_WHEEL_ENABLED] ?: true,
            radialEdgeWheelSide = p[Keys.RADIAL_EDGE_WHEEL_SIDE]
                ?.let { runCatching { RailSide.valueOf(it) }.getOrNull() }
                ?: RailSide.RIGHT,
            depthClockEnabled = p[Keys.DEPTH_CLOCK_ENABLED] ?: true,
            matchBundleCenterpiece = p[Keys.MATCH_BUNDLE_CENTERPIECE] ?: true,
            appLanguage = p[Keys.APP_LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.SYSTEM,
            clockStyle = p[Keys.CLOCK_STYLE]
                ?.let { runCatching { ClockStyle.valueOf(it) }.getOrNull() }
                ?: ClockStyle.AUTO_MATCH,
            t9ThemeStyle = p[Keys.T9_THEME_STYLE]
                ?.let { runCatching { T9ThemeStyle.valueOf(it) }.getOrNull() }
                ?: T9ThemeStyle.AUTO_MATCH,
            glassMaterial = p[Keys.GLASS_MATERIAL]
                ?.let { runCatching { GlassMaterial.valueOf(it) }.getOrNull() }
                ?: GlassMaterial.LIQUID_CRYSTAL
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.spineDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHomeLayout(layout: HomeLayout) {
        context.spineDataStore.edit {
            it[Keys.HOME_LAYOUT] = layout.name
            it[Keys.MIGRATED_V22_THUMB_ARC] = true
        }
    }

    /**
     * One-time v2.2.0 upgrade migration: switches existing Orbit Dial users onto the new
     * Thumb Arc default once, while preserving manual layout changes made afterward.
     */
    suspend fun ensureV22ThumbArcMigration() {
        context.spineDataStore.edit { p ->
            if (p[Keys.MIGRATED_V22_THUMB_ARC] != true) {
                val current = p[Keys.HOME_LAYOUT]
                if (current == null || current == HomeLayout.ORBIT_DIAL.name) {
                    p[Keys.HOME_LAYOUT] = HomeLayout.THUMB_ARC.name
                }
                p[Keys.MIGRATED_V22_THUMB_ARC] = true
            }
        }
    }

    suspend fun setChargingAnimationEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.CHARGING_ANIMATION_ENABLED] = enabled }
    }

    suspend fun setSettingsPins(pins: List<SettingsPin>) {
        context.spineDataStore.edit { it[Keys.SETTINGS_PINS] = pins.joinToString(",") { pin -> pin.name } }
    }

    suspend fun setAnimateWeather(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.ANIMATE_WEATHER] = enabled }
    }

    suspend fun setHaloRingEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.HALO_RING_ENABLED] = enabled }
    }

    suspend fun setNotificationBadgeStyle(style: NotificationBadgeStyle) {
        context.spineDataStore.edit { it[Keys.NOTIFICATION_BADGE_STYLE] = style.name }
    }

    suspend fun setRailSide(side: RailSide) {
        context.spineDataStore.edit { it[Keys.RAIL_SIDE] = side.name }
    }

    suspend fun setT9Option(option: T9Option, enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.t9.getValue(option)] = enabled }
    }

    suspend fun setDrawerMode(mode: DrawerMode) {
        context.spineDataStore.edit { it[Keys.DRAWER_MODE] = mode.name }
    }

    suspend fun setUseSystemWallpaper(useSystem: Boolean) {
        context.spineDataStore.edit { it[Keys.USE_SYSTEM_WALLPAPER] = useSystem }
    }

    suspend fun setStudioWallpaper(wallpaper: StudioWallpaper) {
        context.spineDataStore.edit {
            it[Keys.STUDIO_WALLPAPER] = wallpaper.name
            it[Keys.USE_SYSTEM_WALLPAPER] = false
        }
    }

    suspend fun setStudioWallpaperTarget(target: StudioWallpaperTarget) {
        context.spineDataStore.edit { it[Keys.STUDIO_WALLPAPER_TARGET] = target.name }
    }

    suspend fun setMaterialYouEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.MATERIAL_YOU_ENABLED] = enabled }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setLastUpdateCheckMillis(timestampMillis: Long) {
        context.spineDataStore.edit { it[Keys.LAST_UPDATE_CHECK_MILLIS] = timestampMillis }
    }

    suspend fun setCustomDockSlot(slotKey: String, target: DockSlotTarget?) {
        context.spineDataStore.edit { p ->
            val map = decodeStringMap(p[Keys.CUSTOM_DOCK_SLOTS].orEmpty()).toMutableMap()
            if (target == null) {
                map.remove(slotKey)
            } else {
                map[slotKey] = target.encode()
            }
            p[Keys.CUSTOM_DOCK_SLOTS] = encodeStringMap(map)
        }
    }

    suspend fun setActiveDeckIndex(index: Int) {
        context.spineDataStore.edit { it[Keys.ACTIVE_DECK] = index.coerceIn(0, 2) }
    }

    suspend fun setIconShapeStyle(shape: IconShapeStyle) {
        context.spineDataStore.edit { it[Keys.ICON_SHAPE_STYLE] = shape.name }
    }

    suspend fun setIconColorStyle(colorStyle: IconColorStyle) {
        context.spineDataStore.edit { it[Keys.ICON_COLOR_STYLE] = colorStyle.name }
    }

    suspend fun setIconRenderStyle(style: IconRenderStyle) {
        context.spineDataStore.edit { it[Keys.ICON_RENDER_STYLE] = style.name }
    }

    suspend fun setIconPackPackage(packageName: String?) {
        context.spineDataStore.edit { it[Keys.ICON_PACK_PACKAGE] = packageName.orEmpty() }
    }

    suspend fun setUseBespokeVectors(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.USE_BESPOKE_VECTORS] = enabled }
    }

    suspend fun setShowAppLabels(show: Boolean) {
        context.spineDataStore.edit { it[Keys.SHOW_APP_LABELS] = show }
    }

    suspend fun setIconSizeDp(sizeDp: Float) {
        context.spineDataStore.edit { it[Keys.ICON_SIZE_DP] = sizeDp.coerceIn(44f, 64f) }
    }

    suspend fun setRailBottomOffsetDp(offsetDp: Float) {
        context.spineDataStore.edit { it[Keys.RAIL_BOTTOM_OFFSET_DP] = offsetDp.coerceIn(12f, 150f) }
    }

    suspend fun setClockSizeSp(sizeSp: Float) {
        context.spineDataStore.edit { it[Keys.CLOCK_SIZE_SP] = sizeSp.coerceIn(46f, 80f) }
    }

    suspend fun setGlassStrength(strength: Float) {
        context.spineDataStore.edit { it[Keys.GLASS_STRENGTH] = strength.coerceIn(0.2f, 1f) }
    }

    suspend fun setWallpaperVignette(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.WALLPAPER_VIGNETTE] = enabled }
    }

    suspend fun setCanvasMode(mode: CanvasMode) {
        context.spineDataStore.edit { it[Keys.CANVAS_MODE] = mode.name }
    }

    suspend fun setEnabledQuickActions(actions: List<QuickActionType>) {
        val safe = actions.ifEmpty { listOf(QuickActionType.NOTE, QuickActionType.TIMER, QuickActionType.TORCH) }
        context.spineDataStore.edit { it[Keys.ENABLED_QUICK_ACTIONS] = encodeList(safe.map { a -> a.name }) }
    }

    suspend fun setQuickNote(note: String) {
        context.spineDataStore.edit { it[Keys.QUICK_NOTE] = note.take(180) }
    }

    suspend fun saveFocusTasks(tasks: List<FocusTask>) {
        context.spineDataStore.edit { it[Keys.FOCUS_TASKS] = encodeTasks(tasks.take(6)) }
    }

    suspend fun setSmartAutoDecks(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SMART_AUTO_DECKS] = enabled }
    }

    suspend fun setSmartAutoDecksUseBluetooth(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SMART_AUTO_DECKS_BT] = enabled }
    }

    suspend fun setCustomDeckName(deckId: String, name: String) {
        context.spineDataStore.edit { p ->
            val map = decodeStringMap(p[Keys.DECK_NAMES].orEmpty()).toMutableMap()
            val cleaned = name.trim().take(16)
            if (cleaned.isEmpty()) map.remove(deckId) else map[deckId] = cleaned
            p[Keys.DECK_NAMES] = encodeStringMap(map)
        }
    }

    suspend fun setDoubleTapToSleep(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.DOUBLE_TAP_SLEEP] = enabled }
    }

    suspend fun setSwipeDownForShade(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SWIPE_DOWN_SHADE] = enabled }
    }

    suspend fun setSwipeRightForGoogleFeed(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SWIPE_RIGHT_GOOGLE_FEED] = enabled }
    }

    suspend fun setWeatherCity(city: String) {
        context.spineDataStore.edit { it[Keys.WEATHER_CITY] = city.trim() }
    }

    suspend fun setTempUnit(unit: TempUnit) {
        context.spineDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
    }

    suspend fun setHideStatusBar(hide: Boolean) {
        context.spineDataStore.edit { it[Keys.HIDE_STATUS_BAR] = hide }
    }

    suspend fun setHideDeckBar(hide: Boolean) {
        context.spineDataStore.edit { it[Keys.HIDE_DECK_BAR] = hide }
    }

    suspend fun setCanvasWidgetId(widgetId: Int) {
        context.spineDataStore.edit { it[Keys.CANVAS_WIDGET_ID] = widgetId.coerceAtLeast(0) }
    }

    suspend fun setCanvasWidgetHeightDp(heightDp: Float) {
        context.spineDataStore.edit { it[Keys.CANVAS_WIDGET_HEIGHT_DP] = heightDp.coerceIn(110f, 260f) }
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        context.spineDataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun savePinnedAnchors(anchorIds: List<String>) {
        context.spineDataStore.edit { it[Keys.PINNED_ANCHORS] = encodeList(anchorIds.distinct().take(2)) }
    }

    suspend fun setAppNickname(appId: String, nickname: String) {
        context.spineDataStore.edit { p ->
            val map = decodeStringMap(p[Keys.APP_NICKNAMES].orEmpty()).toMutableMap()
            val cleaned = nickname.trim().take(24)
            if (cleaned.isEmpty()) map.remove(appId) else map[appId] = cleaned
            p[Keys.APP_NICKNAMES] = encodeStringMap(map)
        }
    }

    suspend fun setT9Pin(digits: String, appId: String?) {
        val cleaned = digits.filter { it in '0'..'9' }.take(12)
        if (cleaned.isEmpty()) return
        context.spineDataStore.edit { p ->
            val map = decodeStringMap(p[Keys.T9_PINNED_APPS].orEmpty()).toMutableMap()
            if (appId.isNullOrBlank()) map.remove(cleaned) else map[cleaned] = appId
            p[Keys.T9_PINNED_APPS] = encodeStringMap(map)
        }
    }

    suspend fun setRotaryAppArchEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.ROTARY_APP_ARCH_ENABLED] = enabled }
    }

    suspend fun toggleMindfulApp(appId: String) {
        context.spineDataStore.edit { p ->
            val current = decodeList(p[Keys.MINDFUL_APPS].orEmpty()).toMutableSet()
            if (!current.add(appId)) current.remove(appId)
            p[Keys.MINDFUL_APPS] = encodeList(current.toList())
        }
    }

    suspend fun applyMoodPreset(preset: StudioMoodPreset) {
        context.spineDataStore.edit { p ->
            p[Keys.THEME_MODE] = preset.themeMode.name
            p[Keys.ICON_SHAPE_STYLE] = preset.iconShapeStyle.name
            p[Keys.ICON_COLOR_STYLE] = preset.iconColorStyle.name
            p[Keys.GLASS_STRENGTH] = preset.glassStrength.coerceIn(0.2f, 1f)
            p[Keys.SHOW_APP_LABELS] = preset.showAppLabels
            p[Keys.WALLPAPER_VIGNETTE] = preset.wallpaperVignette
        }
    }

    suspend fun restoreFromBackup(restored: LauncherPrefs) {
        context.spineDataStore.edit { p ->
            p[Keys.THEME_MODE] = restored.themeMode.name
            p[Keys.HOME_LAYOUT] = restored.homeLayout.name
            p[Keys.MIGRATED_V22_THUMB_ARC] = true
            p[Keys.SETTINGS_PINS] = restored.settingsPins.joinToString(",") { it.name }
            p[Keys.ANIMATE_WEATHER] = restored.animateWeather
            p[Keys.HALO_RING_ENABLED] = restored.haloRingEnabled
            p[Keys.CHARGING_ANIMATION_ENABLED] = restored.chargingAnimationEnabled
            p[Keys.NOTIFICATION_BADGE_STYLE] = restored.notificationBadgeStyle.name
            p[Keys.RAIL_SIDE] = restored.railSide.name
            Keys.t9.forEach { (option, key) -> p[key] = option in restored.t9Options }
            p[Keys.DRAWER_MODE] = restored.drawerMode.name
            p[Keys.USE_SYSTEM_WALLPAPER] = restored.useSystemWallpaper
            p[Keys.STUDIO_WALLPAPER] = restored.studioWallpaper.name
            p[Keys.STUDIO_WALLPAPER_TARGET] = restored.studioWallpaperTarget.name
            p[Keys.MATERIAL_YOU_ENABLED] = restored.materialYouEnabled
            p[Keys.AUTO_CHECK_UPDATES] = restored.autoCheckUpdates
            p[Keys.HIDE_STATUS_BAR] = restored.hideStatusBar
            p[Keys.HIDE_DECK_BAR] = restored.hideDeckBar
            p[Keys.ACTIVE_DECK] = restored.activeDeckIndex.coerceIn(0, 2)
            p[Keys.DECK_DAILY] = encodeList(restored.customDecks["daily"].orEmpty().take(7))
            p[Keys.DECK_WORK] = encodeList(restored.customDecks["work"].orEmpty().take(7))
            p[Keys.DECK_CHILL] = encodeList(restored.customDecks["chill"].orEmpty().take(7))
            p[Keys.DECK_NAMES] = encodeStringMap(restored.customDeckNames)
            p[Keys.SUB_TRAYS] = encodeMapOfLists(restored.customSubTrays)
            p[Keys.CUSTOM_DOCK_SLOTS] = encodeStringMap(restored.customDockSlots)
            p[Keys.PINNED_ANCHORS] = encodeList(restored.pinnedAnchorIds.take(2))
            p[Keys.APP_NICKNAMES] = encodeStringMap(restored.appNicknames)
            p[Keys.T9_PINNED_APPS] = encodeStringMap(restored.t9PinnedApps)
            p[Keys.ROTARY_APP_ARCH_ENABLED] = restored.rotaryAppArchEnabled
            p[Keys.MINDFUL_APPS] = encodeList(restored.mindfulAppIds.toList())
            p[Keys.HIDDEN_APPS] = encodeList(restored.hiddenAppIds.toList())
            p[Keys.SEPARATE_PROFILES_IN_DRAWER] = restored.separateProfilesInDrawer
            p[Keys.HIDE_WORK_PROFILE] = restored.hideWorkProfile
            p[Keys.HIDE_PRIVATE_SPACE] = restored.hidePrivateSpace
            p[Keys.HIDE_OTHER_PROFILES] = restored.hideOtherProfiles
            p[Keys.ICON_SHAPE_STYLE] = restored.iconShapeStyle.name
            p[Keys.ICON_COLOR_STYLE] = restored.iconColorStyle.name
            p[Keys.ICON_RENDER_STYLE] = restored.iconRenderStyle.name
            p[Keys.ICON_PACK_PACKAGE] = restored.iconPackPackage.orEmpty()
            p[Keys.USE_BESPOKE_VECTORS] = restored.useBespokeVectors
            p[Keys.SHOW_APP_LABELS] = restored.showAppLabels
            p[Keys.ICON_SIZE_DP] = restored.iconSizeDp.coerceIn(44f, 64f)
            p[Keys.RAIL_BOTTOM_OFFSET_DP] = restored.railBottomOffsetDp.coerceIn(12f, 150f)
            p[Keys.CLOCK_SIZE_SP] = restored.clockSizeSp.coerceIn(46f, 80f)
            p[Keys.GLASS_STRENGTH] = restored.glassStrength.coerceIn(0.2f, 1f)
            p[Keys.WALLPAPER_VIGNETTE] = restored.wallpaperVignette
            p[Keys.CANVAS_MODE] = restored.canvasMode.name
            p[Keys.CANVAS_WIDGET_HEIGHT_DP] = restored.canvasWidgetHeightDp.coerceIn(110f, 260f)
            p[Keys.ENABLED_QUICK_ACTIONS] = encodeList(restored.enabledQuickActions.map { it.name })
            p[Keys.QUICK_NOTE] = restored.quickNote.take(180)
            p[Keys.FOCUS_TASKS] = encodeTasks(restored.focusTasks.take(6))
            p[Keys.SMART_AUTO_DECKS] = restored.smartAutoDecks
            p[Keys.SMART_AUTO_DECKS_BT] = restored.smartAutoDecksUseBluetooth
            p[Keys.DOUBLE_TAP_SLEEP] = restored.doubleTapToSleep
            p[Keys.SWIPE_DOWN_SHADE] = restored.swipeDownForShade
            p[Keys.SWIPE_RIGHT_GOOGLE_FEED] = restored.swipeRightForGoogleFeed
            p[Keys.WEATHER_CITY] = restored.weatherCity.trim()
            p[Keys.TEMP_UNIT] = restored.tempUnit.name
            p[Keys.PREFERRED_MUSIC_APP_ID] = restored.preferredMusicAppId.orEmpty()
            p[Keys.PREFERRED_WEATHER_APP_ID] = restored.preferredWeatherAppId.orEmpty()
            p[Keys.EXPRESSIVE_WIDGET] = restored.expressiveWidget.name
            p[Keys.CENTER_HUB_FACE] = restored.centerHubFace.name
            p[Keys.SHOW_OTHER_DECK_ALERTS] = restored.showOtherDeckAlerts
            p[Keys.AUTO_DAY_NIGHT_WALLPAPER_PAIR] = restored.autoDayNightWallpaperPair
            p[Keys.LIGHT_STUDIO_WALLPAPER] = restored.lightStudioWallpaper.name
            p[Keys.DARK_STUDIO_WALLPAPER] = restored.darkStudioWallpaper.name
            p[Keys.LIVING_AMBIENT_PILL_ENABLED] = restored.livingAmbientPillEnabled
            p[Keys.RADIAL_EDGE_WHEEL_ENABLED] = restored.radialEdgeWheelEnabled
            p[Keys.RADIAL_EDGE_WHEEL_SIDE] = restored.radialEdgeWheelSide.name
            p[Keys.DEPTH_CLOCK_ENABLED] = restored.depthClockEnabled
            p[Keys.MATCH_BUNDLE_CENTERPIECE] = restored.matchBundleCenterpiece
            p[Keys.APP_LANGUAGE] = restored.appLanguage.name
            p[Keys.CLOCK_STYLE] = restored.clockStyle.name
            p[Keys.T9_THEME_STYLE] = restored.t9ThemeStyle.name
            p[Keys.GLASS_MATERIAL] = restored.glassMaterial.name
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.spineDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setClockStyle(style: ClockStyle) {
        context.spineDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun setT9ThemeStyle(style: T9ThemeStyle) {
        context.spineDataStore.edit { it[Keys.T9_THEME_STYLE] = style.name }
    }

    suspend fun setGlassMaterial(material: GlassMaterial) {
        context.spineDataStore.edit { it[Keys.GLASS_MATERIAL] = material.name }
    }

    suspend fun setLivingAmbientPillEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.LIVING_AMBIENT_PILL_ENABLED] = enabled }
    }

    suspend fun setRadialEdgeWheelEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.RADIAL_EDGE_WHEEL_ENABLED] = enabled }
    }

    suspend fun setRadialEdgeWheelSide(side: RailSide) {
        context.spineDataStore.edit { it[Keys.RADIAL_EDGE_WHEEL_SIDE] = side.name }
    }

    suspend fun setDepthClockEnabled(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.DEPTH_CLOCK_ENABLED] = enabled }
    }

    suspend fun setMatchBundleCenterpiece(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.MATCH_BUNDLE_CENTERPIECE] = enabled }
    }

    suspend fun setPreferredMusicAppId(appId: String?) {
        context.spineDataStore.edit { it[Keys.PREFERRED_MUSIC_APP_ID] = appId.orEmpty() }
    }

    suspend fun setPreferredWeatherAppId(appId: String?) {
        context.spineDataStore.edit { it[Keys.PREFERRED_WEATHER_APP_ID] = appId.orEmpty() }
    }

    suspend fun setExpressiveWidget(widget: ExpressiveHomeWidget) {
        context.spineDataStore.edit { it[Keys.EXPRESSIVE_WIDGET] = widget.name }
    }

    suspend fun setCenterHubFace(face: CenterHubFace) {
        context.spineDataStore.edit { it[Keys.CENTER_HUB_FACE] = face.name }
    }

    suspend fun setShowOtherDeckAlerts(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SHOW_OTHER_DECK_ALERTS] = enabled }
    }

    suspend fun setAutoDayNightWallpaperPair(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.AUTO_DAY_NIGHT_WALLPAPER_PAIR] = enabled }
    }

    suspend fun setLightStudioWallpaper(wallpaper: StudioWallpaper) {
        context.spineDataStore.edit { it[Keys.LIGHT_STUDIO_WALLPAPER] = wallpaper.name }
    }

    suspend fun setDarkStudioWallpaper(wallpaper: StudioWallpaper) {
        context.spineDataStore.edit { it[Keys.DARK_STUDIO_WALLPAPER] = wallpaper.name }
    }

    suspend fun setSeparateProfilesInDrawer(enabled: Boolean) {
        context.spineDataStore.edit { it[Keys.SEPARATE_PROFILES_IN_DRAWER] = enabled }
    }

    suspend fun setHideWorkProfile(hidden: Boolean) {
        context.spineDataStore.edit { it[Keys.HIDE_WORK_PROFILE] = hidden }
    }

    suspend fun setHidePrivateSpace(hidden: Boolean) {
        context.spineDataStore.edit { it[Keys.HIDE_PRIVATE_SPACE] = hidden }
    }

    suspend fun setHideOtherProfiles(hidden: Boolean) {
        context.spineDataStore.edit { it[Keys.HIDE_OTHER_PROFILES] = hidden }
    }

    suspend fun toggleHiddenApp(appId: String) {
        context.spineDataStore.edit { p ->
            val current = decodeList(p[Keys.HIDDEN_APPS].orEmpty()).toMutableSet()
            if (!current.add(appId)) current.remove(appId)
            p[Keys.HIDDEN_APPS] = encodeList(current.toList())
        }
    }

    suspend fun saveDeckApps(deckId: String, appIds: List<String>) {
        val key = when (deckId) {
            "daily" -> Keys.DECK_DAILY
            "work" -> Keys.DECK_WORK
            else -> Keys.DECK_CHILL
        }
        context.spineDataStore.edit { it[key] = encodeList(appIds.take(7)) }
    }

    suspend fun saveSubTray(primaryAppId: String, subAppIds: List<String>) {
        context.spineDataStore.edit { p ->
            val map = decodeMapOfLists(p[Keys.SUB_TRAYS].orEmpty()).toMutableMap()
            if (subAppIds.isEmpty()) map.remove(primaryAppId) else map[primaryAppId] = subAppIds.take(3)
            p[Keys.SUB_TRAYS] = encodeMapOfLists(map)
        }
    }

    suspend fun recordLaunch(appId: String) {
        context.spineDataStore.edit { p ->
            val counts = decodeCounts(p[Keys.LAUNCH_COUNTS].orEmpty()).toMutableMap()
            counts[appId] = (counts[appId] ?: 0) + 1
            p[Keys.LAUNCH_COUNTS] = encodeCounts(counts)
        }
    }

    companion object {
        private const val ITEM_SEP = "||"
        private const val PAIR_SEP = "::"
        private const val ENTRY_SEP = "\n"

        internal fun encodeList(items: List<String>): String = items.joinToString(ITEM_SEP)
        internal fun decodeList(raw: String): List<String> =
            raw.split(ITEM_SEP).filter { it.isNotBlank() }

        internal fun encodeMapOfLists(map: Map<String, List<String>>): String =
            map.entries.joinToString(ENTRY_SEP) { "${it.key}$PAIR_SEP${encodeList(it.value)}" }

        internal fun decodeMapOfLists(raw: String): Map<String, List<String>> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(ENTRY_SEP).mapNotNull { line ->
                val parts = line.split(PAIR_SEP, limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank()) parts[0] to decodeList(parts[1]) else null
            }.toMap()
        }

        internal fun encodeStringMap(map: Map<String, String>): String =
            map.entries.joinToString(ENTRY_SEP) { (k, v) ->
                val safeVal = v.replace("\n", " ").replace(PAIR_SEP, " ").trim()
                "$k$PAIR_SEP$safeVal"
            }

        internal fun decodeStringMap(raw: String): Map<String, String> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(ENTRY_SEP).mapNotNull { line ->
                val parts = line.split(PAIR_SEP, limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    parts[0] to parts[1]
                } else null
            }.toMap()
        }

        internal fun encodeCounts(counts: Map<String, Int>): String =
            counts.entries.joinToString(ENTRY_SEP) { "${it.key}$PAIR_SEP${it.value}" }

        internal fun decodeCounts(raw: String): Map<String, Int> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(ENTRY_SEP).mapNotNull { line ->
                val parts = line.split(PAIR_SEP, limit = 2)
                val count = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && count != null) parts[0] to count else null
            }.toMap()
        }

        internal fun encodeTasks(tasks: List<FocusTask>): String =
            tasks.joinToString(ENTRY_SEP) { t ->
                val safeText = t.text.replace("\n", " ").replace(PAIR_SEP, " ")
                "${t.id}$PAIR_SEP${if (t.done) "1" else "0"}$PAIR_SEP$safeText"
            }

        internal fun decodeTasks(raw: String): List<FocusTask> {
            if (raw.isBlank()) return emptyList()
            return raw.split(ENTRY_SEP).mapNotNull { line ->
                val parts = line.split(PAIR_SEP, limit = 3)
                if (parts.size == 3 && parts[2].isNotBlank()) {
                    FocusTask(id = parts[0], done = parts[1] == "1", text = parts[2])
                } else null
            }
        }
    }
}
