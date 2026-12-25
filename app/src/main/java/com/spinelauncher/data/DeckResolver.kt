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
        customDeckNames: Map<String, String> = emptyMap(),
        hiddenProfiles: Set<AppProfileType> = emptySet()
    ): List<DeckConfig> {
        val byId = allApps.associateBy { it.id }
        // Auto-populated defaults never pull from hidden profiles, and prefer Personal apps
        val autoPool = allApps
            .filter { it.profileType !in hiddenProfiles }
            .let { visible ->
                val personal = visible.filter { it.profileType == AppProfileType.PERSONAL }
                if (personal.isNotEmpty()) personal else visible
            }

        fun buildDeck(id: String, defaultName: String, hints: List<List<String>>, fallbackOffset: Int): DeckConfig {
            val name = customDeckNames[id]?.trim()?.takeIf { it.isNotEmpty() } ?: defaultName
            val saved = customDecks[id]?.mapNotNull { byId[it]?.id }.orEmpty()
            if (saved.isNotEmpty()) {
                return DeckConfig(id = id, name = name, appIds = saved.take(7))
            }
            val chosen = mutableListOf<String>()
            for (group in hints) {
                val match = autoPool.firstOrNull { app ->
                    app.id !in chosen && group.any { hint ->
                        app.packageName.lowercase().contains(hint) ||
                            app.label.lowercase().contains(hint)
                    }
                }
                if (match != null) chosen.add(match.id)
            }
            // Fill remaining slots up to 7 cleanly from installed apps
            if (chosen.size < 7 && autoPool.isNotEmpty()) {
                val rotated = autoPool.drop(fallbackOffset % autoPool.size) + autoPool.take(fallbackOffset % autoPool.size)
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

    fun resolveSubTrayIds(
        primaryAppId: String,
        customSubTrays: Map<String, List<String>>,
        validAppIds: Set<String>
    ): List<String> {
        return customSubTrays[primaryAppId]
            ?.filter { it in validAppIds && it != primaryAppId }
            ?.distinct()
            ?.take(3)
            .orEmpty()
    }

    fun resolveSubTray(
        primary: AppEntry,
        allApps: List<AppEntry>,
        customSubTrays: Map<String, List<String>>
    ): List<AppEntry> {
        val byId = allApps.associateBy { it.id }
        return resolveSubTrayIds(primary.id, customSubTrays, byId.keys).mapNotNull { byId[it] }
    }

    /**
     * Computes unread notification counts per inactive deck (excluding packages already visible on
     * the active deck and excluding any hidden Android profiles).
     */
    fun computeOtherDeckAlerts(
        decks: List<DeckConfig>,
        activeDeckIndex: Int,
        appsById: Map<String, AppEntry>,
        unreadCountsByPackage: Map<String, Int>,
        hiddenProfiles: Set<AppProfileType>
    ): List<OffScreenDeckAlert> {
        if (decks.size <= 1 || unreadCountsByPackage.isEmpty()) return emptyList()
        val activeDeck = decks.getOrNull(activeDeckIndex)
        val activePackages = activeDeck?.appIds
            ?.mapNotNull { appsById[it] }
            ?.filter { it.profileType !in hiddenProfiles }
            ?.map { it.packageName }
            ?.toSet()
            .orEmpty()

        val result = mutableListOf<OffScreenDeckAlert>()
        val n = decks.size
        decks.forEachIndexed { idx, deck ->
            if (idx == activeDeckIndex) return@forEachIndexed
            val deckPackages = deck.appIds
                .mapNotNull { appsById[it] }
                .filter { it.profileType !in hiddenProfiles }
                .map { it.packageName }
                .toSet()
                .minus(activePackages)
            val unread = deckPackages.sumOf { pkg -> (unreadCountsByPackage[pkg] ?: 0).coerceAtLeast(0) }
            if (unread > 0) {
                val forwardDist = (idx - activeDeckIndex + n) % n
                val backwardDist = (activeDeckIndex - idx + n) % n
                val dir = if (forwardDist <= backwardDist) 1 else -1
                result.add(
                    OffScreenDeckAlert(
                        deckIndex = idx,
                        deckName = deck.name,
                        unreadCount = unread,
                        swipeDirection = dir
                    )
                )
            }
        }
        return result.sortedByDescending { it.unreadCount }
    }
}
