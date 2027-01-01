package com.spinelauncher.data

import android.content.ComponentName
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.os.UserHandle

enum class ThemeMode {
    AUTO_WALLPAPER,
    DARK,
    LIGHT
}

enum class GlassMaterial(val label: String, val subtitle: String) {
    LIQUID_CRYSTAL("Liquid Crystal", "Ultra-clear optical glass with specular rims"),
    GHOST_CLEAR("Ghost Clear", "Near-invisible minimal glass with hairline rims"),
    FROSTED("Frosted", "Balanced smoked frosted glass")
}

enum class AppLanguage(val label: String, val nativeLabel: String) {
    SYSTEM("System Default", "Auto"),
    ENGLISH("English", "English"),
    SPANISH("Spanish", "Español")
}

enum class ClockStyle(val label: String, val subtitle: String) {
    AUTO_MATCH("Auto-Match", "Matches your active wallpaper"),
    CLASSIC("Classic", "Clean Spine editorial clock"),
    MOLTEN_SPLIT("Molten Split", "Asymmetrical Swiss + live seconds"),
    AURORA_MASK("Aurora Mask", "Flowing aurora gradient + horizon bar"),
    GLASS_CAPSULES("Glass Capsules", "4 sculpted 3D frosted prism tiles"),
    SOLAR_CHRONO("Solar Eclipse", "60-tick orbital bezel + comet flare"),
    KINTSUGI_SEAL("Kintsugi Seal", "Gold-vein cartouche + vertical date"),
    BRICKCRAFT_3D("Brickcraft 3D", "3D studded toy-brick digit matrix");

    companion object {
        fun resolve(
            pref: ClockStyle,
            wallpaper: StudioWallpaper,
            useSystemWallpaper: Boolean,
            analyzedStyle: ClockStyle? = null
        ): ClockStyle {
            if (pref != AUTO_MATCH) return pref
            if (useSystemWallpaper) return analyzedStyle ?: CLASSIC
            return when (wallpaper) {
                StudioWallpaper.LIVE_LIQUID_SILK,
                StudioWallpaper.OBSIDIAN_PEAKS,
                StudioWallpaper.OBSIDIAN_RIDGE,
                StudioWallpaper.AMBER_HORIZON,
                StudioWallpaper.ANALOG_SYNTH -> MOLTEN_SPLIT
                StudioWallpaper.LIVE_VOLUMETRIC_AURORA,
                StudioWallpaper.NEBULA_AURORA,
                StudioWallpaper.DEEP_AURORA -> AURORA_MASK
                StudioWallpaper.LIVE_LIQUID_GLASS,
                StudioWallpaper.GLASS_AURA,
                StudioWallpaper.EMERALD_GLASS,
                StudioWallpaper.BOTANICAL_TERRARIUM -> GLASS_CAPSULES
                StudioWallpaper.LIVE_SOLAR_ECLIPSE,
                StudioWallpaper.CELESTIAL_STAINED -> SOLAR_CHRONO
                StudioWallpaper.KINTSUGI_PORCELAIN,
                StudioWallpaper.PORCELAIN_DAWN,
                StudioWallpaper.SANDSTONE_MIST -> KINTSUGI_SEAL
                StudioWallpaper.BRICKCRAFT_CITY -> BRICKCRAFT_3D
                else -> analyzedStyle ?: CLASSIC
            }
        }
    }
}

enum class T9ThemeStyle(val label: String, val subtitle: String) {
    AUTO_MATCH("Auto-Match", "Matches your wallpaper & bundle"),
    DEFAULT_GLASS("Default Glass", "Classic Spine frosted emerald glass"),
    LIQUID_PRISM("Liquid Prism", "Iridescent cyan & violet glass tiles"),
    KINTSUGI_GOLD("Kintsugi Gold", "Porcelain tiles with 24k gold veins"),
    BRICKCRAFT_3D("Brickcraft 3D", "Glossy 3D studded toy-brick keycaps"),
    VOLUMETRIC_AURORA("Volumetric Aurora", "Cosmic obsidian with aurora shimmer"),
    SOLAR_ECLIPSE("Solar Eclipse", "Dark eclipse keys with molten amber rim"),
    OBSIDIAN_SILK("Obsidian Silk", "Brushed titanium with molten gold trim");

    companion object {
        fun resolve(
            pref: T9ThemeStyle,
            wallpaper: StudioWallpaper,
            useSystemWallpaper: Boolean,
            iconPackPackage: String?,
            analyzedStyle: T9ThemeStyle? = null
        ): T9ThemeStyle {
            if (pref != AUTO_MATCH) return pref
            // 1. Check active Spine setup bundle icon pack first if using system wallpaper or matching pack
            when (iconPackPackage) {
                "com.spinelauncher.pack.brickcraft" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.BRICKCRAFT_CITY) return BRICKCRAFT_3D
                "com.spinelauncher.pack.kintsugi" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.KINTSUGI_PORCELAIN) return KINTSUGI_GOLD
                "com.spinelauncher.pack.glassmorphic",
                "com.spinelauncher.pack.glass" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.GLASS_AURA) return LIQUID_PRISM
                "com.spinelauncher.pack.botanical" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.BOTANICAL_TERRARIUM) return LIQUID_PRISM
                "com.spinelauncher.pack.synth" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.ANALOG_SYNTH) return OBSIDIAN_SILK
                "com.spinelauncher.pack.celestial" -> if (useSystemWallpaper || wallpaper == StudioWallpaper.CELESTIAL_STAINED) return KINTSUGI_GOLD
            }
            if (useSystemWallpaper) return analyzedStyle ?: DEFAULT_GLASS
            // 2. Match active Spine wallpaper (live shaders, bundles, and studio wallpapers)
            return when (wallpaper) {
                StudioWallpaper.BRICKCRAFT_CITY -> BRICKCRAFT_3D
                StudioWallpaper.KINTSUGI_PORCELAIN,
                StudioWallpaper.CELESTIAL_STAINED,
                StudioWallpaper.PORCELAIN_DAWN,
                StudioWallpaper.SANDSTONE_MIST -> KINTSUGI_GOLD
                StudioWallpaper.LIVE_LIQUID_GLASS,
                StudioWallpaper.GLASS_AURA,
                StudioWallpaper.EMERALD_GLASS,
                StudioWallpaper.BOTANICAL_TERRARIUM -> LIQUID_PRISM
                StudioWallpaper.LIVE_VOLUMETRIC_AURORA,
                StudioWallpaper.NEBULA_AURORA,
                StudioWallpaper.DEEP_AURORA -> VOLUMETRIC_AURORA
                StudioWallpaper.LIVE_SOLAR_ECLIPSE -> SOLAR_ECLIPSE
                StudioWallpaper.LIVE_LIQUID_SILK,
                StudioWallpaper.OBSIDIAN_PEAKS,
                StudioWallpaper.OBSIDIAN_RIDGE,
                StudioWallpaper.AMBER_HORIZON,
                StudioWallpaper.ANALOG_SYNTH -> OBSIDIAN_SILK
                else -> analyzedStyle ?: DEFAULT_GLASS
            }
        }
    }
}

enum class RailSide {
    RIGHT,
    LEFT
}

enum class DrawerMode {
    T9_DIAL,
    AZ_LIST
}

enum class HomeLayout {
    THUMB_ARC,
    NEBULA_CONSOLE,
    CRESCENT_BAR,
    ORBIT_DIAL,
    SPINE_RAIL
}

enum class NotificationBadgeStyle {
    COUNT,
    DOT,
    OFF
}

enum class IconRenderStyle {
    PURE_SILHOUETTE,
    SOFT_MONOCHROME
}

enum class IconShapeStyle {
    CIRCLE,
    CHAMFERED,
    SCULPTED_LEAF,
    SOFT_HEX,
    SQUIRCLE
}

enum class IconColorStyle {
    STAINED_GLASS,
    JEWEL_RIM,
    VIVID_DUOTONE,
    MONOCHROME,
    ORIGINAL_COLOR
}

enum class TempUnit {
    FAHRENHEIT,
    CELSIUS
}

enum class CanvasMode {
    TIMELINE,
    MEDIA,
    FOCUS,
    WEATHER,
    WIDGET,
    CLEAN
}

enum class ExpressiveHomeWidget(val title: String, val subtitle: String) {
    NONE("None", "Clean open wallpaper"),
    WEATHER_BLOOM("Weather Bloom", "Temp, sky glow & hourly"),
    MUSIC_WAVE("Music Wave", "Album art & wavy bar"),
    AGENDA_BATTERY("Agenda & Battery", "Next event + live gauge"),
    FOCUS_BOARD("Focus & Note", "Tasks + quick home note")
}

enum class CenterHubFace {
    PRIMARY,
    MEDIA,
    TIMER,
    WEATHER,
    DEVICES
}

enum class QuickActionType(val label: String) {
    NOTE("Note"),
    TIMER("Timer"),
    TORCH("Torch"),
    VOLUME("Volume"),
    WIFI("Wi-Fi"),
    BLUETOOTH("Bluetooth"),
    ALARMS("Alarms"),
    CAMERA("Camera"),
    DND("DND"),
    VOICE_NOTE("Voice"),
    SCREENSHOT("Shot")
}

enum class StudioWallpaper(
    val title: String,
    val subtitle: String,
    val alwaysLight: Boolean = false,
    val supportsDepthClock: Boolean = false
) {
    LIVE_LIQUID_SILK("Liquid Obsidian Silk", "Live GPU • Fluid metallic silk"),
    LIVE_VOLUMETRIC_AURORA("Volumetric Aurora", "Live GPU • 3D aurora & peaks"),
    LIVE_LIQUID_GLASS("Iridescent Liquid Glass", "Live GPU • Chromatic prism waves"),
    LIVE_SOLAR_ECLIPSE("Solar Corona Eclipse", "Live GPU • Swirling plasma corona"),
    OBSIDIAN_PEAKS("Obsidian Peaks", "Depth 3D • Glowing obsidian ridges", supportsDepthClock = true),
    KINTSUGI_PORCELAIN("Kintsugi Porcelain", "Day/Night • Porcelain & gold veins"),
    GLASS_AURA("Glassmorphic Prism", "Day/Night • Frosted crystal ribbons"),
    BRICKCRAFT_CITY("Brickcraft City", "Day/Night • 3D toy-brick skyline"),
    BOTANICAL_TERRARIUM("Botanical Terrarium", "Day/Night • Glass conservatory & fireflies"),
    ANALOG_SYNTH("Analog Synth", "Day/Night • Machined aluminum & LEDs"),
    CELESTIAL_STAINED("Celestial Observatory", "Day/Night • Stained glass & astrolabe"),
    NEBULA_AURORA("Nebula Aurora", "Mockup #3 • Cyan-violet aurora ribbons"),
    EMERALD_GLASS("Emerald Glass", "Mockup #4 • Luminous sage glass orbs"),
    SUNLIT_ATRIUM("Sunlit Atrium", "Day/Night • Window light"),
    OBSIDIAN_RIDGE("Obsidian Ridge", "Day/Night • Mountain ridge"),
    BOTANICAL_MIST("Botanical Mist", "Day/Night • Soft sage"),
    AMBER_HORIZON("Amber Horizon", "Day/Night • Warm glow"),
    MONOLITH_LINEN("Monolith Linen", "Day/Night • Minimal bands"),
    DEEP_AURORA("Deep Aurora", "Day/Night • Glacial ribbon"),
    PORCELAIN_DAWN("Porcelain Dawn", "Light • Peach sunrise", alwaysLight = true),
    SKY_CERAMIC("Sky Ceramic", "Light • Morning azure", alwaysLight = true),
    SAGE_TERRACE("Sage Terrace", "Light • Sunlit botanical", alwaysLight = true),
    SANDSTONE_MIST("Sandstone Mist", "Light • Warm travertine", alwaysLight = true)
}

enum class StudioWallpaperTarget(val label: String) {
    HOME_ONLY("Home Screen"),
    LOCK_ONLY("Lock Screen"),
    BOTH("Home & Lock")
}

sealed interface DockSlotTarget {
    data class Action(val action: QuickActionType) : DockSlotTarget
    data class App(val appId: String) : DockSlotTarget

    fun encode(): String = when (this) {
        is Action -> "action:${action.name}"
        is App -> "app:$appId"
    }

    companion object {
        fun decode(raw: String?): DockSlotTarget? {
            if (raw.isNullOrBlank()) return null
            return when {
                raw.startsWith("action:") -> {
                    val name = raw.removePrefix("action:")
                    runCatching { QuickActionType.valueOf(name) }.getOrNull()?.let { Action(it) }
                }
                raw.startsWith("app:") -> {
                    val id = raw.removePrefix("app:")
                    if (id.isNotBlank()) App(id) else null
                }
                else -> null
            }
        }
    }
}

data class FocusTask(
    val id: String,
    val text: String,
    val done: Boolean = false
)

data class HourlyTempPoint(
    val hourLabel: String,
    val tempDisplay: Int
)

enum class AppProfileType(val label: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    PRIVATE("Private"),
    OTHER("Other")
}

data class DeviceProfileInfo(
    val type: AppProfileType,
    val userHandle: UserHandle,
    val isQuietMode: Boolean = false,
    val appCount: Int = 0
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val userHandle: UserHandle,
    val originalLabel: String = label,
    val isWorkProfile: Boolean = false,
    val profileType: AppProfileType = if (isWorkProfile) AppProfileType.WORK else AppProfileType.PERSONAL,
) {
    val id: String
        get() = if (profileType == AppProfileType.PERSONAL && !isWorkProfile) "$packageName/$activityName"
        else "$packageName/$activityName#w${userHandle.hashCode()}"
    val componentName: ComponentName get() = ComponentName(packageName, activityName)
    val firstLetter: Char
        get() {
            val ch = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (ch in 'A'..'Z') ch else '#'
        }
}

data class IconPackInfo(
    val packageName: String,
    val label: String
)

data class DeckConfig(
    val id: String,
    val name: String,
    val appIds: List<String>
)

data class LauncherPrefs(
    val settingsPins: List<SettingsPin> = SettingsPin.defaults,
    val animateWeather: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.AUTO_WALLPAPER,
    val homeLayout: HomeLayout = HomeLayout.THUMB_ARC,
    val haloRingEnabled: Boolean = true,
    val chargingAnimationEnabled: Boolean = true,
    val notificationBadgeStyle: NotificationBadgeStyle = NotificationBadgeStyle.COUNT,
    val railSide: RailSide = RailSide.RIGHT,
    val t9Options: Set<T9Option> = T9Option.entries.filter { it.default }.toSet(),
    val drawerMode: DrawerMode = DrawerMode.T9_DIAL,
    val useSystemWallpaper: Boolean = true,
    val studioWallpaper: StudioWallpaper = StudioWallpaper.SUNLIT_ATRIUM,
    val studioWallpaperTarget: StudioWallpaperTarget = StudioWallpaperTarget.HOME_ONLY,
    val materialYouEnabled: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckMillis: Long = 0L,
    val hideStatusBar: Boolean = false,
    val hideDeckBar: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val activeDeckIndex: Int = 0,
    val customDecks: Map<String, List<String>> = emptyMap(),
    val customDeckNames: Map<String, String> = emptyMap(),
    val customSubTrays: Map<String, List<String>> = emptyMap(),
    val customDockSlots: Map<String, String> = emptyMap(),
    val pinnedAnchorIds: List<String> = emptyList(),
    val appNicknames: Map<String, String> = emptyMap(),
    val mindfulAppIds: Set<String> = emptySet(),
    val hiddenAppIds: Set<String> = emptySet(),
    // Android Profiles (Personal / Work Profile / Private Space / Other)
    val separateProfilesInDrawer: Boolean = true,
    val hideWorkProfile: Boolean = false,
    val hidePrivateSpace: Boolean = false,
    val hideOtherProfiles: Boolean = false,
    val launchCounts: Map<String, Int> = emptyMap(),
    // Visual polish controls
    val iconShapeStyle: IconShapeStyle = IconShapeStyle.SCULPTED_LEAF,
    val iconColorStyle: IconColorStyle = IconColorStyle.STAINED_GLASS,
    val iconRenderStyle: IconRenderStyle = IconRenderStyle.PURE_SILHOUETTE,
    val iconPackPackage: String? = null,
    val useBespokeVectors: Boolean = true,
    val showAppLabels: Boolean = true,
    val iconSizeDp: Float = 50f,
    val railBottomOffsetDp: Float = 38f,
    val clockSizeSp: Float = 60f,
    val glassStrength: Float = 0.65f,
    val wallpaperVignette: Boolean = true,
    // Left Canvas mode & home productivity data
    val canvasMode: CanvasMode = CanvasMode.TIMELINE,
    val canvasWidgetId: Int = 0,
    val canvasWidgetHeightDp: Float = 152f,
    val enabledQuickActions: List<QuickActionType> = QuickActionType.entries.toList(),
    val quickNote: String = "",
    val focusTasks: List<FocusTask> = emptyList(),
    // Smart features & gestures
    val smartAutoDecks: Boolean = false,
    val smartAutoDecksUseBluetooth: Boolean = false,
    val doubleTapToSleep: Boolean = true,
    val swipeDownForShade: Boolean = true,
    val swipeRightForGoogleFeed: Boolean = true,
    // Weather & Media preferences
    val weatherCity: String = "",
    val tempUnit: TempUnit = TempUnit.FAHRENHEIT,
    val preferredMusicAppId: String? = null,
    val preferredWeatherAppId: String? = null,
    val expressiveWidget: ExpressiveHomeWidget = ExpressiveHomeWidget.NONE,
    val centerHubFace: CenterHubFace = CenterHubFace.PRIMARY,
    val showOtherDeckAlerts: Boolean = true,
    val autoDayNightWallpaperPair: Boolean = false,
    val matchBundleCenterpiece: Boolean = true,
    val lightStudioWallpaper: StudioWallpaper = StudioWallpaper.PORCELAIN_DAWN,
    val darkStudioWallpaper: StudioWallpaper = StudioWallpaper.OBSIDIAN_PEAKS,
    // v2.5 Modular Smart Dome, Living Ambient Pill, Radial Edge Wheel & Depth Clock
    val livingAmbientPillEnabled: Boolean = true,
    val radialEdgeWheelEnabled: Boolean = true,
    val radialEdgeWheelSide: RailSide = RailSide.RIGHT,
    val depthClockEnabled: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val clockStyle: ClockStyle = ClockStyle.AUTO_MATCH,
    val t9ThemeStyle: T9ThemeStyle = T9ThemeStyle.AUTO_MATCH,
    val glassMaterial: GlassMaterial = GlassMaterial.LIQUID_CRYSTAL,
    val t9PinnedApps: Map<String, String> = emptyMap(),
    val rotaryAppArchEnabled: Boolean = true,
) {
    companion object {
        const val GOOGLE_WEATHER_APP_ID = "__spine_google_weather__"
    }

    fun isProfileHidden(type: AppProfileType): Boolean = when (type) {
        AppProfileType.PERSONAL -> false
        AppProfileType.WORK -> hideWorkProfile
        AppProfileType.PRIVATE -> hidePrivateSpace
        AppProfileType.OTHER -> hideOtherProfiles
    }

    fun hiddenProfileTypes(): Set<AppProfileType> = buildSet {
        if (hideWorkProfile) add(AppProfileType.WORK)
        if (hidePrivateSpace) add(AppProfileType.PRIVATE)
        if (hideOtherProfiles) add(AppProfileType.OTHER)
    }
}

data class ConnectedBtDevice(
    val shortName: String,
    val fullName: String,
    val batteryPercent: Int?
)

data class DeviceEcosystemState(
    val btDeviceName: String? = null,
    val btBatteryPercent: Int? = null,
    val connectedDevices: List<ConnectedBtDevice> = emptyList(),
    val dailySteps: Int = 0,
    val stepGoal: Int = 8000,
    val hasBluetoothPermission: Boolean = false,
    val hasActivityPermission: Boolean = false,
    val stepSensorReady: Boolean = false,
    val isDndActive: Boolean = false
)

data class OffScreenDeckAlert(
    val deckIndex: Int,
    val deckName: String,
    val unreadCount: Int,
    val swipeDirection: Int // -1 = left, +1 = right
)

data class NotificationPeekItem(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTimeMillis: Long,
    val isClearable: Boolean,
    val canReply: Boolean = false,
    val replyHint: String? = null
)

data class MindfulPauseRequest(
    val app: AppEntry,
    val opensToday: Int,
    val minutesToday: Int,
    val hasUsageAccess: Boolean
)

data class NowPlayingInfo(
    val title: String,
    val artist: String,
    val packageName: String,
    val isPlaying: Boolean,
    val albumArt: Bitmap? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val positionUpdateElapsedMs: Long = 0L
)

data class CalendarEventGlance(
    val title: String,
    val startTimeMillis: Long,
    val location: String?
)

data class WeatherGlance(
    val tempDisplay: Int,
    val highDisplay: Int,
    val lowDisplay: Int,
    val condition: String,
    val locationName: String,
    val unitSymbol: String,
    val wmoCode: Int,
    val updatedAtMillis: Long,
    val hourlyPoints: List<HourlyTempPoint> = emptyList(),
    val isDay: Boolean = true
)

data class ContactSearchResult(
    val id: String,
    val name: String,
    val phoneNumber: String
)

data class ShortcutSearchResult(
    val id: String,
    val packageName: String,
    val label: String,
    val appLabel: String,
    val shortcutInfo: ShortcutInfo
)
