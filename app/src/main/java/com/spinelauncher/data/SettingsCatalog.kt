package com.spinelauncher.data

import java.util.Locale

/**
 * Top-level Settings categories shown in Spine's Material 3 Expressive Category Hub.
 * Grouped by user intent so every control has one obvious, predictable home.
 */
enum class SettingsCategory(
    val title: String,
    val shortHint: String
) {
    HOME_DECKS("Home & Decks", "Layout, Daily/Work/Chill pills, quick actions & widget"),
    APPEARANCE("Theme & Wallpaper", "Auto/Dark/Light, Material You, Studio wallpapers & presets"),
    ICONS_SIZES("Icons, Badges & Sizes", "Shapes, colors, badges, icon packs & live-preview sliders"),
    DRAWER_PRIVACY("App Drawer & Privacy", "T9/A–Z mode, hidden apps, mindful pause & Android profiles"),
    GESTURES_WEATHER("Gestures & Weather", "Swipe/double-tap gestures, city, °F/°C & local weather"),
    SYSTEM_UPDATES("System & Updates", "GitHub updates, feedback, backup/restore & permissions")
}

enum class SettingsQuickAction {
    OPEN_CATEGORY,
    MANAGE_HIDDEN_APPS,
    MANAGE_MINDFUL_APPS,
    MANAGE_ANCHORS,
    PICK_PREFERRED_MUSIC_APP,
    PICK_PREFERRED_WEATHER_APP
}

data class SettingsSearchEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SettingsCategory,
    val keywords: List<String>,
    val quickAction: SettingsQuickAction = SettingsQuickAction.OPEN_CATEGORY
)

/**
 * Pure-Kotlin instant search index for Spine Settings.
 * Matches setting titles, subtitles, category titles, and natural synonyms.
 */
object SettingsSearchIndex {

    val entries: List<SettingsSearchEntry> = listOf(
        // Home & Decks
        SettingsSearchEntry(
            id = "home_layout",
            title = "Home Layout",
            subtitle = "Thumb Arc, Nebula Console, Crescent Bar, Orbit Dial or Spine Rail",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("layout", "nebula", "console", "crescent", "bar", "thumb", "arc", "orbit", "dial", "spine", "rail", "style", "view", "mode")
        ),
        SettingsSearchEntry(
            id = "charging_animation",
            title = "Charging Animation",
            subtitle = "Layout-matched charging animation on the home screen and as a charging screensaver",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("charging", "charger", "plug", "battery", "animation", "screensaver", "lock", "screen", "dream", "power")
        ),
        SettingsSearchEntry(
            id = "living_halo",
            title = "Living Halo & Modular Smart Dome",
            subtitle = "Live glowing arc for Battery, Timer, Music, Weather & Split Dual-Arc Devices/Steps",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("halo", "ring", "glow", "battery", "timer", "music", "weather", "arc", "orb", "dome", "devices", "buds", "steps", "dual")
        ),
        SettingsSearchEntry(
            id = "living_ambient_pill",
            title = "Top Living Ambient Pill",
            subtitle = "Live music waveform, focus countdown & upcoming meeting pill below the clock",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("ambient", "pill", "island", "waveform", "music", "live", "top", "clock")
        ),
        SettingsSearchEntry(
            id = "depth_clock",
            title = "3D Depth-Effect Clock (Obsidian Peaks)",
            subtitle = "Obsidian Peaks mountain ridge softly overlaps the bottom edge of the hero clock",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("depth", "3d", "obsidian", "peaks", "mountain", "clock", "parallax", "wallpaper")
        ),
        SettingsSearchEntry(
            id = "preferred_music_app",
            title = "Preferred Music App (Music Dome)",
            subtitle = "Choose the music player launched from the circular Media dome",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("music", "spotify", "player", "audio", "media", "album", "art", "dome", "songs", "youtube"),
            quickAction = SettingsQuickAction.PICK_PREFERRED_MUSIC_APP
        ),
        SettingsSearchEntry(
            id = "preferred_weather_app",
            title = "Preferred Weather App (Weather Dome)",
            subtitle = "Choose Google Weather, Samsung Weather, or any installed weather app",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("weather", "google weather", "samsung weather", "forecast", "app", "dome", "hub", "froggy"),
            quickAction = SettingsQuickAction.PICK_PREFERRED_WEATHER_APP
        ),
        SettingsSearchEntry(
            id = "customize_decks",
            title = "Customize Deck Apps (Daily / Work / Chill)",
            subtitle = "Pick, reorder, or rename apps in each deck",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("daily", "work", "chill", "deck", "decks", "profiles", "apps", "rename", "edit", "pin")
        ),
        SettingsSearchEntry(
            id = "hide_deck_pills",
            title = "Hide Deck Pills on Home",
            subtitle = "Hide the Daily · Work · Chill bar on all 3 views",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("hide", "deck", "pills", "bar", "daily", "work", "chill", "profiles", "clean", "minimal")
        ),
        SettingsSearchEntry(
            id = "other_deck_alerts",
            title = "Other-Deck Notification Indicator",
            subtitle = "Show a dot or swipe pill when Work or Chill has unread notifications",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("other", "deck", "notification", "alert", "whisper", "pill", "swipe", "work", "chill", "unread", "status")
        ),
        SettingsSearchEntry(
            id = "smart_auto_decks",
            title = "Smart Auto-Decks & Bluetooth",
            subtitle = "Auto-switch Work 9–5, Chill evening or headphones",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("smart", "auto", "deck", "schedule", "bluetooth", "headphones", "work", "chill")
        ),
        SettingsSearchEntry(
            id = "rail_side",
            title = "Spine Rail Side (Left / Right Edge)",
            subtitle = "Move the vertical rail to your preferred thumb edge",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("left", "right", "handed", "rail", "edge", "side", "thumb")
        ),
        SettingsSearchEntry(
            id = "hide_status_bar",
            title = "Hide Android Status Bar",
            subtitle = "Ultra-clean edge-to-edge home canvas",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("status", "bar", "fullscreen", "hide", "top", "clock", "notch", "clean")
        ),
        SettingsSearchEntry(
            id = "pinned_anchors",
            title = "Pinned Anchor Slots",
            subtitle = "Lock up to 2 apps across all Spine Rail decks",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("anchor", "anchors", "pinned", "lock", "bottom", "rail"),
            quickAction = SettingsQuickAction.MANAGE_ANCHORS
        ),
        SettingsSearchEntry(
            id = "quick_actions",
            title = "Quick Actions",
            subtitle = "Toggle Note, Timer, Torch, Wi-Fi, Bluetooth, Camera, DND, Voice Note & Screenshot",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("quick", "actions", "torch", "flashlight", "timer", "note", "wifi", "bluetooth", "camera", "alarms", "volume", "dock", "dnd", "voice", "screenshot")
        ),
        SettingsSearchEntry(
            id = "home_widget",
            title = "Home Widgets (M3 Expressive & Android)",
            subtitle = "Add Weather Bloom, Music Wave, Agenda & Battery, Focus & Note, or Android widgets",
            category = SettingsCategory.HOME_DECKS,
            keywords = listOf("widget", "widgets", "expressive", "material", "m3", "canvas", "card", "timeline", "media", "music", "weather", "battery", "focus", "note", "clean")
        ),

        // Theme & Wallpaper
        SettingsSearchEntry(
            id = "clock_style",
            title = "Clock Design (Auto-Match & 6 Bespoke Clocks)",
            subtitle = "Auto-match your wallpaper or pick Molten Split, Aurora Mask, Glass Capsules, Solar Eclipse, Kintsugi Seal or Brickcraft 3D",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("clock", "reloj", "style", "estilo", "design", "molten", "aurora", "glass", "solar", "eclipse", "kintsugi", "brickcraft", "auto", "match", "wallpaper")
        ),
        SettingsSearchEntry(
            id = "theme_mode",
            title = "Theme Mode (Auto / Dark / Light)",
            subtitle = "Follow phone's system Light/Dark schedule automatically, or force Dark / Light",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("theme", "dark", "light", "auto", "system", "schedule", "day", "night", "mode")
        ),
        SettingsSearchEntry(
            id = "material_you",
            title = "Material You Dynamic Color",
            subtitle = "Material 3 Expressive tonal accents from your wallpaper",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("material", "you", "dynamic", "color", "accent", "monet", "m3")
        ),
        SettingsSearchEntry(
            id = "wallpapers",
            title = "System, Studio & Auto Day/Night Wallpapers",
            subtitle = "Pick Light/Dark Studio wallpapers or separate Day & Night photos",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("wallpaper", "background", "studio", "lock", "screen", "day", "night", "pair", "light", "dark", "photo", "sunlit", "obsidian", "aurora", "porcelain")
        ),
        SettingsSearchEntry(
            id = "vignette",
            title = "Wallpaper Legibility Vignette",
            subtitle = "Soft edge wash behind clock & icons on busy photos",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("vignette", "legibility", "contrast", "scrim", "readability", "wallpaper")
        ),
        SettingsSearchEntry(
            id = "studio_presets",
            title = "1-Tap Studio Mood Presets",
            subtitle = "Instant curated theme, shape & glass combinations",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("preset", "presets", "mood", "studio", "quick", "style")
        ),

        // Icons, Badges & Sizes
        SettingsSearchEntry(
            id = "icon_shape_color",
            title = "Icon Shape & Color Style",
            subtitle = "Circle/Squircle/Leaf shapes and Stained/Jewel/Mono/Original finishes",
            category = SettingsCategory.ICONS_SIZES,
            keywords = listOf("icon", "icons", "shape", "circle", "squircle", "leaf", "hex", "stained", "jewel", "duotone", "monochrome", "original", "color", "orb")
        ),
        SettingsSearchEntry(
            id = "app_labels",
            title = "Show App Names Under Icons",
            subtitle = "Toggle icon text labels on the home screen",
            category = SettingsCategory.ICONS_SIZES,
            keywords = listOf("label", "labels", "names", "text", "hide", "icons")
        ),
        SettingsSearchEntry(
            id = "notification_badges",
            title = "Notification Badges (Numbers / Dots / Off)",
            subtitle = "Unread counts or minimal dots on app icons",
            category = SettingsCategory.ICONS_SIZES,
            keywords = listOf("badge", "badges", "notification", "unread", "dot", "dots", "numbers", "count")
        ),
        SettingsSearchEntry(
            id = "sizes_sliders",
            title = "Icon Size, Clock Scale & Glass Strength",
            subtitle = "Hold any slider to live-preview changes on your home screen",
            category = SettingsCategory.ICONS_SIZES,
            keywords = listOf("size", "clock", "scale", "font", "glass", "frost", "blur", "slider", "rail", "height", "offset", "widget")
        ),
        SettingsSearchEntry(
            id = "icon_packs",
            title = "Glyph Engine & Third-Party Icon Packs",
            subtitle = "Bespoke vectors, silhouette style & Whicons/Lines/Reev packs",
            category = SettingsCategory.ICONS_SIZES,
            keywords = listOf("pack", "packs", "icon", "glyph", "vector", "silhouette", "whicons", "lines", "reev")
        ),

        // App Drawer & Privacy
        SettingsSearchEntry(
            id = "t9_theme_style",
            title = "T9 menu design",
            subtitle = "Auto-match T9 keypad & stage to your wallpaper & bundle, or use Default Glass",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("t9", "menu", "theme", "design", "keypad", "bundle", "wallpaper", "brickcraft", "kintsugi", "glass", "default")
        ),
        SettingsSearchEntry(
            id = "glass_material",
            title = "Glass material (Liquid Crystal / Ghost / Frosted)",
            subtitle = "Switch system-wide launcher transparency between Liquid Crystal, Ghost Clear, and Frosted",
            category = SettingsCategory.APPEARANCE,
            keywords = listOf("liquid", "crystal", "glass", "transparent", "clear", "ghost", "frosted", "opacity", "material")
        ),
        SettingsSearchEntry(
            id = "t9_notifications",
            title = "T9 notifications",
            subtitle = "Notification pill, app row, illuminated keys and alert priority",
            category = SettingsCategory.DRAWER_PRIVACY,
            keywords = listOf("t9", "alerts", "notifications", "pill", "row", "keys", "priority")
        ),
        SettingsSearchEntry(
            id = "drawer_mode",
            title = "App Drawer Style (T9 Quick-Dial / A–Z)",
            subtitle = "Choose default drawer mode when swiping up or tapping hub",
            category = SettingsCategory.DRAWER_PRIVACY,
            keywords = listOf("drawer", "t9", "dial", "az", "alphabet", "list", "search", "apps")
        ),
        SettingsSearchEntry(
            id = "hidden_apps",
            title = "Manage Hidden Apps",
            subtitle = "Hide individual apps from the drawer list",
            category = SettingsCategory.DRAWER_PRIVACY,
            keywords = listOf("hidden", "hide", "apps", "privacy", "secret", "drawer"),
            quickAction = SettingsQuickAction.MANAGE_HIDDEN_APPS
        ),
        SettingsSearchEntry(
            id = "mindful_pause",
            title = "Mindful \"Breathe Pause\" Apps",
            subtitle = "Add an intentional breath pause before opening distracting apps",
            category = SettingsCategory.DRAWER_PRIVACY,
            keywords = listOf("mindful", "breathe", "pause", "focus", "screen", "time", "detox", "wellbeing"),
            quickAction = SettingsQuickAction.MANAGE_MINDFUL_APPS
        ),
        SettingsSearchEntry(
            id = "android_profiles",
            title = "Android Profiles (Work & Private Space)",
            subtitle = "Separate Work/Private tabs, hide profiles & lock/pause controls",
            category = SettingsCategory.DRAWER_PRIVACY,
            keywords = listOf("work", "profile", "profiles", "private", "space", "clone", "dual", "hide", "lock", "pause")
        ),

        // Gestures & Weather
        SettingsSearchEntry(
            id = "gestures",
            title = "Home Gestures (Google Feed, Shade, Double-Tap Lock)",
            subtitle = "Configure swipe right, swipe down, and double-tap to sleep",
            category = SettingsCategory.GESTURES_WEATHER,
            keywords = listOf("gesture", "gestures", "swipe", "double", "tap", "sleep", "lock", "shade", "notification", "google", "discover", "feed")
        ),
        SettingsSearchEntry(
            id = "weather",
            title = "Live Weather (City, °F / °C & GPS)",
            subtitle = "Set manual city, temperature unit, or coarse location",
            category = SettingsCategory.GESTURES_WEATHER,
            keywords = listOf("weather", "animate weather", "temperature", "fahrenheit", "celsius", "city", "gps", "location", "forecast", "meteo")
        ),

        // System & Updates
        SettingsSearchEntry(
            id = "language",
            title = "Language (English / Español)",
            subtitle = "Switch the entire launcher between System Default, English & Spanish",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("language", "idioma", "spanish", "español", "espanol", "english", "ingles", "inglés", "locale", "translate", "traducir")
        ),
        SettingsSearchEntry(
            id = "whats_new",
            title = "What's New (Latest Changelog)",
            subtitle = "See what changed in the newest Spine Launcher update",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("changelog", "whats new", "new", "changes", "features", "release", "notes", "latest", "novedades", "cambios")
        ),
        SettingsSearchEntry(
            id = "updates",
            title = "App Updates (GitHub Releases)",
            subtitle = "Check for new versions & toggle daily auto-check",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("update", "updates", "version", "github", "release", "download", "check", "actualizacion", "actualizaciones")
        ),
        SettingsSearchEntry(
            id = "feedback",
            title = "Send Feedback (GitHub Issues)",
            subtitle = "Report a bug or suggest a feature on GitHub",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("feedback", "bug", "report", "issue", "issues", "feature", "suggest", "github", "help", "comentarios", "error", "ayuda")
        ),
        SettingsSearchEntry(
            id = "share_setup",
            title = "Share Your Spine Setup (QR & Setup Code)",
            subtitle = "Generate a scannable QR card of your layout & colors, or import a friend's setup",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("share", "setup", "qr", "code", "theme", "card", "export", "import", "reddit", "palette", "compartir", "configuracion")
        ),
        SettingsSearchEntry(
            id = "backup_restore",
            title = "Backup & Restore (JSON) & Welcome Tour",
            subtitle = "Export or import all Spine settings, or replay onboarding",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("backup", "restore", "export", "import", "json", "save", "tour", "welcome", "onboarding", "respaldo", "restaurar", "copia")
        ),
        SettingsSearchEntry(
            id = "permissions_default",
            title = "Permissions & Default Home Launcher",
            subtitle = "Notification access, Accessibility, Usage, Calendar, Contacts & Home role",
            category = SettingsCategory.SYSTEM_UPDATES,
            keywords = listOf("permission", "permissions", "default", "home", "launcher", "accessibility", "notification", "calendar", "contacts", "usage", "privacy", "permisos", "predeterminado")
        )
    )

    private fun norm(text: String): String {
        val decomposed = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{Mn}+"), "").lowercase(Locale.US)
    }

    fun search(query: String): List<SettingsSearchEntry> {
        val tokens = norm(query).trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()

        return entries.mapNotNull { entry ->
            val titleEn = norm(entry.title)
            val subEn = norm(entry.subtitle)
            val catEn = norm(entry.category.title)
            val titleEs = norm(SpineI18n.t(entry.title, isSpanish = true))
            val subEs = norm(SpineI18n.t(entry.subtitle, isSpanish = true))
            val catEs = norm(SpineI18n.t(entry.category.title, isSpanish = true))
            val kws = entry.keywords.map(::norm)

            var totalScore = 0
            for (token in tokens) {
                val tokenScore = when {
                    titleEn.startsWith(token) || titleEs.startsWith(token) -> 120
                    titleEn.contains(token) || titleEs.contains(token) -> 90
                    kws.any { it == token } -> 85
                    kws.any { it.startsWith(token) } -> 70
                    subEn.contains(token) || subEs.contains(token) -> 50
                    catEn.contains(token) || catEs.contains(token) -> 40
                    kws.any { it.contains(token) } -> 35
                    else -> 0
                }
                if (tokenScore == 0) return@mapNotNull null
                totalScore += tokenScore
            }
            entry to totalScore
        }
            .sortedWith(compareByDescending<Pair<SettingsSearchEntry, Int>> { it.second }.thenBy { it.first.title })
            .map { it.first }
    }
}
