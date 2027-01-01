package com.spinelauncher.data

/**
 * Pure-Kotlin JSON backup & restore codec for LauncherPrefs.
 * Works identically on Android and JVM unit tests with zero third-party JSON dependencies.
 */
object SpineBackupCodec {

    private const val FORMAT_VERSION = 1

    fun exportToJson(prefs: LauncherPrefs): String {
        val sb = StringBuilder(1024)
        sb.append("{\n")
        val fields = mutableListOf<String>()

        fun addStr(k: String, v: String) = fields.add("  ${quote(k)}: ${quote(v)}")
        fun addBool(k: String, v: Boolean) = fields.add("  ${quote(k)}: $v")
        fun addNum(k: String, v: Number) = fields.add("  ${quote(k)}: $v")
        fun addStrList(k: String, list: List<String>) {
            fields.add("  ${quote(k)}: [${list.joinToString(", ") { quote(it) }}]")
        }
        fun addStrMap(k: String, map: Map<String, String>) {
            val entries = map.entries.joinToString(", ") { "${quote(it.key)}: ${quote(it.value)}" }
            fields.add("  ${quote(k)}: {$entries}")
        }
        fun addMapOfLists(k: String, map: Map<String, List<String>>) {
            val entries = map.entries.joinToString(", ") { (mk, mv) ->
                "${quote(mk)}: [${mv.joinToString(", ") { quote(it) }}]"
            }
            fields.add("  ${quote(k)}: {$entries}")
        }

        addNum("formatVersion", FORMAT_VERSION)
        addStr("themeMode", prefs.themeMode.name)
        addStr("homeLayout", prefs.homeLayout.name)
        addStr("settingsPins", prefs.settingsPins.joinToString(",") { it.name })
        addBool("animateWeather", prefs.animateWeather)
        addBool("haloRingEnabled", prefs.haloRingEnabled)
        addBool("chargingAnimationEnabled", prefs.chargingAnimationEnabled)
        addStr("notificationBadgeStyle", prefs.notificationBadgeStyle.name)
        addStr("railSide", prefs.railSide.name)
        T9Option.entries.forEach { addBool("t9_" + it.name, it in prefs.t9Options) }
        addStr("drawerMode", prefs.drawerMode.name)
        addBool("useSystemWallpaper", prefs.useSystemWallpaper)
        addStr("studioWallpaper", prefs.studioWallpaper.name)
        addStr("studioWallpaperTarget", prefs.studioWallpaperTarget.name)
        addBool("materialYouEnabled", prefs.materialYouEnabled)
        addBool("hideStatusBar", prefs.hideStatusBar)
        addBool("hideDeckBar", prefs.hideDeckBar)
        addNum("activeDeckIndex", prefs.activeDeckIndex)
        addMapOfLists("customDecks", prefs.customDecks)
        addStrMap("customDeckNames", prefs.customDeckNames)
        addMapOfLists("customSubTrays", prefs.customSubTrays)
        addStrMap("customDockSlots", prefs.customDockSlots)
        addStrList("pinnedAnchorIds", prefs.pinnedAnchorIds)
        addStrMap("appNicknames", prefs.appNicknames)
        addStrMap("t9PinnedApps", prefs.t9PinnedApps)
        addBool("rotaryAppArchEnabled", prefs.rotaryAppArchEnabled)
        addStrList("mindfulAppIds", prefs.mindfulAppIds.toList())
        addStrList("hiddenAppIds", prefs.hiddenAppIds.toList())
        addBool("separateProfilesInDrawer", prefs.separateProfilesInDrawer)
        addBool("hideWorkProfile", prefs.hideWorkProfile)
        addBool("hidePrivateSpace", prefs.hidePrivateSpace)
        addBool("hideOtherProfiles", prefs.hideOtherProfiles)
        addStr("iconShapeStyle", prefs.iconShapeStyle.name)
        addStr("iconColorStyle", prefs.iconColorStyle.name)
        addStr("iconRenderStyle", prefs.iconRenderStyle.name)
        addStr("iconPackPackage", prefs.iconPackPackage.orEmpty())
        addBool("useBespokeVectors", prefs.useBespokeVectors)
        addBool("showAppLabels", prefs.showAppLabels)
        addNum("iconSizeDp", prefs.iconSizeDp)
        addNum("railBottomOffsetDp", prefs.railBottomOffsetDp)
        addNum("clockSizeSp", prefs.clockSizeSp)
        addNum("glassStrength", prefs.glassStrength)
        addBool("wallpaperVignette", prefs.wallpaperVignette)
        addStr("canvasMode", prefs.canvasMode.name)
        addNum("canvasWidgetHeightDp", prefs.canvasWidgetHeightDp)
        addStrList("enabledQuickActions", prefs.enabledQuickActions.map { it.name })
        addStr("quickNote", prefs.quickNote)
        val taskEntries = prefs.focusTasks.joinToString(", ") { t ->
            "{${quote("id")}: ${quote(t.id)}, ${quote("text")}: ${quote(t.text)}, ${quote("done")}: ${t.done}}"
        }
        fields.add("  ${quote("focusTasks")}: [$taskEntries]")
        addBool("smartAutoDecks", prefs.smartAutoDecks)
        addBool("smartAutoDecksUseBluetooth", prefs.smartAutoDecksUseBluetooth)
        addBool("doubleTapToSleep", prefs.doubleTapToSleep)
        addBool("swipeDownForShade", prefs.swipeDownForShade)
        addBool("swipeRightForGoogleFeed", prefs.swipeRightForGoogleFeed)
        addStr("weatherCity", prefs.weatherCity)
        addStr("tempUnit", prefs.tempUnit.name)
        addStr("preferredMusicAppId", prefs.preferredMusicAppId.orEmpty())
        addStr("preferredWeatherAppId", prefs.preferredWeatherAppId.orEmpty())
        addStr("expressiveWidget", prefs.expressiveWidget.name)
        addStr("centerHubFace", prefs.centerHubFace.name)
        addBool("showOtherDeckAlerts", prefs.showOtherDeckAlerts)
        addBool("autoDayNightWallpaperPair", prefs.autoDayNightWallpaperPair)
        addStr("lightStudioWallpaper", prefs.lightStudioWallpaper.name)
        addStr("darkStudioWallpaper", prefs.darkStudioWallpaper.name)
        addStr("appLanguage", prefs.appLanguage.name)
        addStr("clockStyle", prefs.clockStyle.name)
        addStr("t9ThemeStyle", prefs.t9ThemeStyle.name)
        addStr("glassMaterial", prefs.glassMaterial.name)

        sb.append(fields.joinToString(",\n"))
        sb.append("\n}")
        return sb.toString()
    }

    @Suppress("UNCHECKED_CAST")
    fun importFromJson(json: String, fallback: LauncherPrefs = LauncherPrefs()): LauncherPrefs? {
        val root = runCatching { MiniJsonParser(json).parseValue() as? Map<String, Any?> }.getOrNull()
            ?: return null
        if (root.isEmpty()) return null

        fun str(k: String): String? = root[k] as? String
        fun bool(k: String, default: Boolean): Boolean = (root[k] as? Boolean) ?: default
        fun floatVal(k: String, default: Float): Float = (root[k] as? Number)?.toFloat() ?: default
        fun intVal(k: String, default: Int): Int = (root[k] as? Number)?.toInt() ?: default
        fun strList(k: String): List<String>? = (root[k] as? List<*>)?.mapNotNull { it as? String }
        fun strMap(k: String): Map<String, String>? =
            (root[k] as? Map<*, *>)?.entries?.mapNotNull { (mk, mv) ->
                val ks = mk as? String
                val vs = mv as? String
                if (ks != null && vs != null) ks to vs else null
            }?.toMap()
        fun mapOfLists(k: String): Map<String, List<String>>? =
            (root[k] as? Map<*, *>)?.entries?.mapNotNull { (mk, mv) ->
                val ks = mk as? String
                val vl = (mv as? List<*>)?.mapNotNull { it as? String }
                if (ks != null && vl != null) ks to vl else null
            }?.toMap()

        val theme = str("themeMode")?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: fallback.themeMode
        val homeLayout = str("homeLayout")?.let { runCatching { HomeLayout.valueOf(it) }.getOrNull() } ?: fallback.homeLayout
        val badgeStyle = str("notificationBadgeStyle")?.let { runCatching { NotificationBadgeStyle.valueOf(it) }.getOrNull() } ?: fallback.notificationBadgeStyle
        val rail = str("railSide")?.let { runCatching { RailSide.valueOf(it) }.getOrNull() } ?: fallback.railSide
        val drawer = str("drawerMode")?.let { runCatching { DrawerMode.valueOf(it) }.getOrNull() } ?: fallback.drawerMode
        val studioWall = str("studioWallpaper")?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() } ?: fallback.studioWallpaper
        val studioWallTarget = str("studioWallpaperTarget")?.let { runCatching { StudioWallpaperTarget.valueOf(it) }.getOrNull() }
            ?: fallback.studioWallpaperTarget
        val shape = str("iconShapeStyle")?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() } ?: fallback.iconShapeStyle
        val color = str("iconColorStyle")?.let { runCatching { IconColorStyle.valueOf(it) }.getOrNull() } ?: fallback.iconColorStyle
        val render = str("iconRenderStyle")?.let { runCatching { IconRenderStyle.valueOf(it) }.getOrNull() } ?: fallback.iconRenderStyle
        val canvas = str("canvasMode")?.let { runCatching { CanvasMode.valueOf(it) }.getOrNull() } ?: fallback.canvasMode
        val tempUnit = str("tempUnit")?.let { runCatching { TempUnit.valueOf(it) }.getOrNull() } ?: fallback.tempUnit
        val actions = strList("enabledQuickActions")
            ?.mapNotNull { runCatching { QuickActionType.valueOf(it) }.getOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: fallback.enabledQuickActions

        val tasks = (root["focusTasks"] as? List<*>)?.mapNotNull { entry ->
            val m = entry as? Map<*, *> ?: return@mapNotNull null
            val id = m["id"] as? String ?: return@mapNotNull null
            val text = m["text"] as? String ?: return@mapNotNull null
            val done = (m["done"] as? Boolean) ?: false
            if (text.isBlank()) null else FocusTask(id = id, text = text, done = done)
        }?.take(6) ?: fallback.focusTasks

        return fallback.copy(
            themeMode = theme,
            homeLayout = homeLayout,
            settingsPins = str("settingsPins")?.let { SettingsPin.decode(it) } ?: fallback.settingsPins,
            animateWeather = bool("animateWeather", fallback.animateWeather),
            haloRingEnabled = bool("haloRingEnabled", fallback.haloRingEnabled),
            chargingAnimationEnabled = bool("chargingAnimationEnabled", fallback.chargingAnimationEnabled),
            notificationBadgeStyle = badgeStyle,
            railSide = rail,
            t9Options = T9Option.entries.filter { bool("t9_" + it.name, it in fallback.t9Options) }.toSet(),
            drawerMode = drawer,
            useSystemWallpaper = bool("useSystemWallpaper", fallback.useSystemWallpaper),
            studioWallpaper = studioWall,
            studioWallpaperTarget = studioWallTarget,
            materialYouEnabled = bool("materialYouEnabled", fallback.materialYouEnabled),
            hideStatusBar = bool("hideStatusBar", fallback.hideStatusBar),
            hideDeckBar = bool("hideDeckBar", fallback.hideDeckBar),
            activeDeckIndex = intVal("activeDeckIndex", fallback.activeDeckIndex).coerceIn(0, 2),
            customDecks = mapOfLists("customDecks") ?: fallback.customDecks,
            customDeckNames = strMap("customDeckNames") ?: fallback.customDeckNames,
            customSubTrays = mapOfLists("customSubTrays") ?: fallback.customSubTrays,
            customDockSlots = strMap("customDockSlots") ?: fallback.customDockSlots,
            pinnedAnchorIds = (strList("pinnedAnchorIds") ?: fallback.pinnedAnchorIds).take(2),
            appNicknames = strMap("appNicknames") ?: fallback.appNicknames,
            t9PinnedApps = strMap("t9PinnedApps") ?: fallback.t9PinnedApps,
            rotaryAppArchEnabled = bool("rotaryAppArchEnabled", fallback.rotaryAppArchEnabled),
            mindfulAppIds = (strList("mindfulAppIds") ?: fallback.mindfulAppIds.toList()).toSet(),
            hiddenAppIds = (strList("hiddenAppIds") ?: fallback.hiddenAppIds.toList()).toSet(),
            separateProfilesInDrawer = bool("separateProfilesInDrawer", fallback.separateProfilesInDrawer),
            hideWorkProfile = bool("hideWorkProfile", fallback.hideWorkProfile),
            hidePrivateSpace = bool("hidePrivateSpace", fallback.hidePrivateSpace),
            hideOtherProfiles = bool("hideOtherProfiles", fallback.hideOtherProfiles),
            iconShapeStyle = shape,
            iconColorStyle = color,
            iconRenderStyle = render,
            iconPackPackage = str("iconPackPackage")?.takeIf { it.isNotBlank() },
            useBespokeVectors = bool("useBespokeVectors", fallback.useBespokeVectors),
            showAppLabels = bool("showAppLabels", fallback.showAppLabels),
            iconSizeDp = floatVal("iconSizeDp", fallback.iconSizeDp).coerceIn(44f, 64f),
            railBottomOffsetDp = floatVal("railBottomOffsetDp", fallback.railBottomOffsetDp).coerceIn(12f, 150f),
            clockSizeSp = floatVal("clockSizeSp", fallback.clockSizeSp).coerceIn(46f, 80f),
            glassStrength = floatVal("glassStrength", fallback.glassStrength).coerceIn(0.2f, 1f),
            wallpaperVignette = bool("wallpaperVignette", fallback.wallpaperVignette),
            canvasMode = canvas,
            canvasWidgetHeightDp = floatVal("canvasWidgetHeightDp", fallback.canvasWidgetHeightDp).coerceIn(110f, 260f),
            enabledQuickActions = actions,
            quickNote = (str("quickNote") ?: fallback.quickNote).take(180),
            focusTasks = tasks,
            smartAutoDecks = bool("smartAutoDecks", fallback.smartAutoDecks),
            smartAutoDecksUseBluetooth = bool("smartAutoDecksUseBluetooth", fallback.smartAutoDecksUseBluetooth),
            doubleTapToSleep = bool("doubleTapToSleep", fallback.doubleTapToSleep),
            swipeDownForShade = bool("swipeDownForShade", fallback.swipeDownForShade),
            swipeRightForGoogleFeed = bool("swipeRightForGoogleFeed", fallback.swipeRightForGoogleFeed),
            weatherCity = (str("weatherCity") ?: fallback.weatherCity).trim(),
            tempUnit = tempUnit,
            preferredMusicAppId = str("preferredMusicAppId")?.takeIf { it.isNotBlank() } ?: fallback.preferredMusicAppId,
            preferredWeatherAppId = str("preferredWeatherAppId")?.takeIf { it.isNotBlank() } ?: fallback.preferredWeatherAppId,
            expressiveWidget = str("expressiveWidget")
                ?.let { runCatching { ExpressiveHomeWidget.valueOf(it) }.getOrNull() }
                ?: fallback.expressiveWidget,
            centerHubFace = str("centerHubFace")
                ?.let { runCatching { CenterHubFace.valueOf(it) }.getOrNull() }
                ?: fallback.centerHubFace,
            showOtherDeckAlerts = bool("showOtherDeckAlerts", fallback.showOtherDeckAlerts),
            autoDayNightWallpaperPair = bool("autoDayNightWallpaperPair", fallback.autoDayNightWallpaperPair),
            lightStudioWallpaper = str("lightStudioWallpaper")
                ?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() }
                ?: fallback.lightStudioWallpaper,
            darkStudioWallpaper = str("darkStudioWallpaper")
                ?.let { runCatching { StudioWallpaper.valueOf(it) }.getOrNull() }
                ?: fallback.darkStudioWallpaper,
            appLanguage = str("appLanguage")
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: fallback.appLanguage,
            clockStyle = str("clockStyle")
                ?.let { runCatching { ClockStyle.valueOf(it) }.getOrNull() }
                ?: fallback.clockStyle,
            t9ThemeStyle = str("t9ThemeStyle")
                ?.let { runCatching { T9ThemeStyle.valueOf(it) }.getOrNull() }
                ?: fallback.t9ThemeStyle,
            glassMaterial = str("glassMaterial")
                ?.let { runCatching { GlassMaterial.valueOf(it) }.getOrNull() }
                ?: fallback.glassMaterial
        )
    }

    private fun quote(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('"')
        for (c in s) {
            when (c) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c.code < 0x20) sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class MiniJsonParser(private val src: String) {
        private var i = 0

        fun parseValue(): Any? {
            skipWs()
            if (i >= src.length) error("Unexpected EOF")
            return when (src[i]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> { expect("true"); true }
                'f' -> { expect("false"); false }
                'n' -> { expect("null"); null }
                else -> parseNumber()
            }
        }

        private fun parseObject(): Map<String, Any?> {
            i++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (i < src.length && src[i] == '}') { i++; return map }
            while (i < src.length) {
                skipWs()
                val key = parseString()
                skipWs()
                if (i >= src.length || src[i] != ':') error("Expected ':'")
                i++
                map[key] = parseValue()
                skipWs()
                if (i < src.length && src[i] == ',') { i++; continue }
                if (i < src.length && src[i] == '}') { i++; return map }
                error("Expected ',' or '}'")
            }
            error("Unterminated object")
        }

        private fun parseArray(): List<Any?> {
            i++ // '['
            val list = mutableListOf<Any?>()
            skipWs()
            if (i < src.length && src[i] == ']') { i++; return list }
            while (i < src.length) {
                list.add(parseValue())
                skipWs()
                if (i < src.length && src[i] == ',') { i++; continue }
                if (i < src.length && src[i] == ']') { i++; return list }
                error("Expected ',' or ']'")
            }
            error("Unterminated array")
        }

        private fun parseString(): String {
            if (src[i] != '"') error("Expected '\"'")
            i++
            val sb = StringBuilder()
            while (i < src.length) {
                val c = src[i++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    if (i >= src.length) error("Unterminated escape")
                    when (val esc = src[i++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'u' -> {
                            val hex = src.substring(i, i + 4)
                            sb.append(hex.toInt(16).toChar())
                            i += 4
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            error("Unterminated string")
        }

        private fun parseNumber(): Number {
            val start = i
            if (i < src.length && src[i] == '-') i++
            while (i < src.length && (src[i].isDigit() || src[i] in ".eE+-")) i++
            val token = src.substring(start, i)
            return if ('.' in token || 'e' in token || 'E' in token) token.toDouble() else token.toLong()
        }

        private fun expect(lit: String) {
            if (!src.startsWith(lit, i)) error("Expected $lit")
            i += lit.length
        }

        private fun skipWs() {
            while (i < src.length && src[i].isWhitespace()) i++
        }
    }
}
