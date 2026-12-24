package com.spinelauncher.data

/**
 * Resolves the 3 Spine decks (Daily, Work, Chill) and default 3-app sub-trays from installed apps,
 * prioritizing common Android & Samsung Galaxy flagship apps while honoring user customizations.
 */
object DeckResolver {

    private val dailyHints = listOf(
        listOf("camera", "sec.android.app.camera"),
        listOf("messaging", "messages", "whatsapp", "signal", "telegram"),
        listOf("sbrowser", "chrome", "firefox", "brave", "browser"),
        listOf("calendar", "samsung.android.calendar"),
        listOf("spotify", "youtubemusic", "music", "tidal", "apple.android.music"),
        listOf("notes", "keep", "obsidian", "notion", "samsungnotes"),
        listOf("settings")
    )

    private val workHints = listOf(
        listOf("gmail", "outlook", "email", "mail"),
        listOf("slack", "teams", "discord", "chat"),
        listOf("calendar", "tasks", "todo"),
        listOf("docs", "drive", "sheets", "office", "notion"),
        listOf("myfiles", "files", "documentsui"),
        listOf("calculator", "calc"),
        listOf("clock", "deskclock")
    )

    private val chillHints = listOf(
        listOf("youtube", "netflix", "twitch", "plex"),
        listOf("gallery", "photos", "gallery3d"),
        listOf("maps", "waze"),
        listOf("kindle", "books", "reddit", "pocket"),
        listOf("strava", "shealth", "fitness", "health"),
        listOf("spotify", "audible", "podcasts"),
        listOf("phone", "dialer", "contacts")
    )

    fun resolveDecks(
        allApps: List<AppEntry>,
        customDecks: Map<String, List<String>>,
        customDeckNames: Map<String, String> = emptyMap()
    ): List<DeckConfig> {
        val byId = allApps.associateBy { it.id }

        fun buildDeck(id: String, defaultName: String, hints: List<List<String>>, fallbackOffset: Int): DeckConfig {
            val name = customDeckNames[id]?.trim()?.takeIf { it.isNotEmpty() } ?: defaultName
            val saved = customDecks[id]?.mapNotNull { byId[it]?.id }.orEmpty()
            if (saved.isNotEmpty()) {
                return DeckConfig(id = id, name = name, appIds = saved.take(7))
            }
            val chosen = mutableListOf<String>()
            for (group in hints) {
                val match = allApps.firstOrNull { app ->
                    app.id !in chosen && group.any { hint ->
                        app.packageName.lowercase().contains(hint) ||
                            app.label.lowercase().contains(hint)
                    }
                }
                if (match != null) chosen.add(match.id)
            }
            // Fill remaining slots up to 7 cleanly from installed apps
            if (chosen.size < 7 && allApps.isNotEmpty()) {
                val rotated = allApps.drop(fallbackOffset % allApps.size) + allApps.take(fallbackOffset % allApps.size)
                for (app in rotated) {
                    if (chosen.size >= 7) break
                    if (app.id !in chosen) chosen.add(app.id)
                }
            }
            return DeckConfig(id = id, name = name, appIds = chosen)
        }

        return listOf(
            buildDeck("daily", "Daily", dailyHints, 0),
            buildDeck("work", "Work", workHints, 7),
            buildDeck("chill", "Chill", chillHints, 14)
        )
    }

    /**
     * Splits a resolved deck into upper deck-specific apps and bottom pinned Anchor apps
     * (up to 2) that stay stationary across Daily, Work, and Chill decks.
     */
    fun partitionWithAnchors(
        deckAppIds: List<String>,
        anchorIds: List<String>,
        validAppIds: Set<String>
    ): Pair<List<String>, List<String>> {
        val validAnchors = anchorIds.distinct().filter { it in validAppIds }.take(2)
        if (validAnchors.isEmpty()) return deckAppIds.take(7) to emptyList()
        val anchorSet = validAnchors.toSet()
        val maxUpper = (7 - validAnchors.size).coerceAtLeast(1)
        val upper = deckAppIds.filter { it !in anchorSet && it in validAppIds }.take(maxUpper)
        return upper to validAnchors
    }

    fun resolveSubTray(
        primary: AppEntry,
        allApps: List<AppEntry>,
        customSubTrays: Map<String, List<String>>
    ): List<AppEntry> {
        val byId = allApps.associateBy { it.id }
        val custom = customSubTrays[primary.id]?.mapNotNull { byId[it] }.orEmpty()
        if (custom.isNotEmpty()) return custom.take(3)

        val pkg = "${primary.packageName} ${primary.label}".lowercase()
        val categoryHints = when {
            pkg.containsAny("messag", "whatsapp", "signal", "telegram", "chat", "slack", "discord") ->
                listOf("whatsapp", "mail", "gmail", "phone", "dialer", "telegram", "discord", "slack", "contacts")
            pkg.containsAny("camera", "photo", "gallery") ->
                listOf("gallery", "photos", "lightroom", "snapseed", "instagram", "video")
            pkg.containsAny("browser", "chrome", "firefox", "brave") ->
                listOf("maps", "youtube", "reddit", "translate", "drive")
            pkg.containsAny("music", "spotify", "podcast", "audible") ->
                listOf("youtube", "podcasts", "audible", "shazam", "recorder", "sound")
            pkg.containsAny("calendar", "clock", "note", "keep", "doc") ->
                listOf("clock", "notes", "keep", "tasks", "drive", "calculator", "gmail")
            else -> listOf("settings", "files", "calculator", "clock", "phone", "camera")
        }

        val picked = mutableListOf<AppEntry>()
        for (hint in categoryHints) {
            if (picked.size >= 3) break
            val match = allApps.firstOrNull { app ->
                app.id != primary.id &&
                    picked.none { it.id == app.id } &&
                    (app.packageName.lowercase().contains(hint) || app.label.lowercase().contains(hint))
            }
            if (match != null) picked.add(match)
        }
        if (picked.size < 3) {
            for (app in allApps) {
                if (picked.size >= 3) break
                if (app.id != primary.id && picked.none { it.id == app.id }) {
                    picked.add(app)
                }
            }
        }
        return picked
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }
}
