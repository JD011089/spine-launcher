package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SearchEngineTest {

    @Test
    fun evaluateMath_handlesPrecedenceParenthesesAndDecimals() {
        assertEquals("168", SearchEngine.evaluateMath("24 * 7"))
        assertEquals("14", SearchEngine.evaluateMath("2 + 3 * 4"))
        assertEquals("20", SearchEngine.evaluateMath("(2 + 3) * 4"))
        assertEquals("3.7", SearchEngine.evaluateMath("18.5 * 0.2"))
        assertEquals("-5", SearchEngine.evaluateMath("-10 + 5"))
    }

    @Test
    fun evaluateMath_rejectsPlainNumbersAndInvalidInput() {
        assertNull(SearchEngine.evaluateMath("2026"))
        assertNull(SearchEngine.evaluateMath("10 / 0"))
        assertNull(SearchEngine.evaluateMath("spotify"))
        assertNull(SearchEngine.evaluateMath("2 +"))
    }

    @Test
    fun evaluateUnitConversion_handlesTempLengthWeightAndData() {
        assertEquals("22.22 °C", SearchEngine.evaluateUnitConversion("72f to c"))
        assertEquals("68 °F", SearchEngine.evaluateUnitConversion("20 c in f"))
        assertEquals("6.21 mi", SearchEngine.evaluateUnitConversion("10 km to mi"))
        assertEquals("68.04 kg", SearchEngine.evaluateUnitConversion("150 lb to kg"))
        assertEquals("2560 MB", SearchEngine.evaluateUnitConversion("2.5 gb to mb"))
        assertNull(SearchEngine.evaluateUnitConversion("10 km to kg"))
        assertNull(SearchEngine.evaluateUnitConversion("hello world"))
    }

    @Test
    fun smartDeckController_selectsExpectedDeckByScheduleAndBluetooth() {
        // Bluetooth audio always suggests Chill
        assertEquals(
            SmartDeckController.DECK_CHILL,
            SmartDeckController.computeSuggestedDeck(11, Calendar.WEDNESDAY, isBluetoothAudioConnected = true)
        )
        // Weekday 9..16 suggests Work
        assertEquals(
            SmartDeckController.DECK_WORK,
            SmartDeckController.computeSuggestedDeck(14, Calendar.TUESDAY, isBluetoothAudioConnected = false)
        )
        // Late evening suggests Chill
        assertEquals(
            SmartDeckController.DECK_CHILL,
            SmartDeckController.computeSuggestedDeck(21, Calendar.FRIDAY, isBluetoothAudioConnected = false)
        )
        // Weekend midday suggests Daily
        assertEquals(
            SmartDeckController.DECK_DAILY,
            SmartDeckController.computeSuggestedDeck(13, Calendar.SATURDAY, isBluetoothAudioConnected = false)
        )
    }

    @Test
    fun weatherCodes_mapToCleanReadableLabels() {
        assertEquals("Clear", WeatherRepository.wmoCodeLabel(0))
        assertEquals("Partly Cloudy", WeatherRepository.wmoCodeLabel(2))
        assertEquals("Rain", WeatherRepository.wmoCodeLabel(63))
        assertEquals("Snow", WeatherRepository.wmoCodeLabel(71))
        assertEquals("Storm", WeatherRepository.wmoCodeLabel(95))
    }

    @Test
    fun matchScore_prioritizesExactPrefixAcronymAndFuzzy() {
        val exact = SearchEngine.matchScore("spotify", "spotify")
        val prefix = SearchEngine.matchScore("spotify", "sp")
        val acronym = SearchEngine.matchScore("samsung notes", "sn")
        val fuzzy = SearchEngine.matchScore("spotify", "sptfy")
        val miss = SearchEngine.matchScore("calendar", "xyz")

        assertTrue(exact > prefix)
        assertTrue(prefix > acronym)
        assertTrue(acronym > fuzzy)
        assertTrue(fuzzy > 0)
        assertEquals(0, miss)
    }

    @Test
    fun preferencesEncoding_roundTripsDecksSubTraysAndCounts() {
        val list = listOf("com.app.a/Main", "com.app.b/Home")
        assertEquals(list, PreferencesRepository.decodeList(PreferencesRepository.encodeList(list)))

        val trays = mapOf("com.app.msg/Main" to listOf("com.app.mail/Main", "com.app.phone/Main"))
        assertEquals(trays, PreferencesRepository.decodeMapOfLists(PreferencesRepository.encodeMapOfLists(trays)))

        val counts = mapOf("com.app.a/Main" to 12, "com.app.b/Home" to 3)
        assertEquals(counts, PreferencesRepository.decodeCounts(PreferencesRepository.encodeCounts(counts)))
    }

    @Test
    fun appColorPalette_producesDistinctHarmonicColors() {
        val cam = AppColorPalette.extractForApp("com.sec.android.app.camera", null)
        val music = AppColorPalette.extractForApp("com.spotify.music", null)
        val cal = AppColorPalette.extractForApp("com.google.android.calendar", null)

        assertTrue(cam.stainedStart != music.stainedStart)
        assertTrue(music.stainedStart != cal.stainedStart)
        assertTrue(cam.duotoneStart != cam.duotoneEnd)
    }

    @Test
    fun focusTaskEncoding_roundTripsTasks() {
        val tasks = listOf(
            FocusTask("t1", "Review Spine v0.4", done = false),
            FocusTask("t2", "Morning espresso", done = true)
        )
        assertEquals(tasks, PreferencesRepository.decodeTasks(PreferencesRepository.encodeTasks(tasks)))
    }

    @Test
    fun stringMapEncoding_roundTripsAppNicknames() {
        val nicknames = mapOf(
            "com.samsung.notes/Main" to "Notes",
            "com.google.android.gm/Main" to "Mail"
        )
        assertEquals(
            nicknames,
            PreferencesRepository.decodeStringMap(PreferencesRepository.encodeStringMap(nicknames))
        )
    }

    @Test
    fun deckResolver_partitionWithAnchorsLocksBottomSlotsWithoutDuplicates() {
        val valid = setOf("a", "b", "c", "d", "e", "f", "g", "phone", "msg")
        val deck = listOf("a", "b", "phone", "c", "d", "e", "f")
        val (upper, anchors) = DeckResolver.partitionWithAnchors(
            deckAppIds = deck,
            anchorIds = listOf("msg", "phone"),
            validAppIds = valid
        )
        assertEquals(listOf("msg", "phone"), anchors)
        assertEquals(listOf("a", "b", "c", "d", "e"), upper)
        assertEquals(7, upper.size + anchors.size)
    }

    @Test
    fun spineBackupCodec_roundTripsFullPrefsAndRejectsInvalidJson() {
        val original = LauncherPrefs(
            homeLayout = HomeLayout.SPINE_RAIL,
            haloRingEnabled = false,
            notificationBadgeStyle = NotificationBadgeStyle.DOT,
            themeMode = ThemeMode.LIGHT,
            railSide = RailSide.LEFT,
            useSystemWallpaper = false,
            hideStatusBar = true,
            activeDeckIndex = 2,
            customDecks = mapOf("daily" to listOf("com.a/Main", "com.b/Main")),
            customSubTrays = mapOf("com.a/Main" to listOf("com.c/Main")),
            pinnedAnchorIds = listOf("com.msg/Main", "com.phone/Main"),
            appNicknames = mapOf("com.notes/Main" to "Quick \"Notes\""),
            mindfulAppIds = setOf("com.insta/Main", "com.tiktok/Main"),
            hiddenAppIds = setOf("com.bloat/Main"),
            iconShapeStyle = IconShapeStyle.CHAMFERED,
            iconColorStyle = IconColorStyle.ORIGINAL_COLOR,
            iconSizeDp = 54f,
            clockSizeSp = 66f,
            glassStrength = 0.72f,
            canvasMode = CanvasMode.WIDGET,
            canvasWidgetHeightDp = 210f,
            quickNote = "Call Sarah\nat 4pm",
            focusTasks = listOf(FocusTask("id1", "Ship v0.7", done = true)),
            smartAutoDecks = true,
            swipeRightForGoogleFeed = false,
            weatherCity = "Seattle",
            tempUnit = TempUnit.CELSIUS
        )
        val json = SpineBackupCodec.exportToJson(original)
        val restored = SpineBackupCodec.importFromJson(json)
        assertTrue(restored != null)
        assertEquals(original.homeLayout, restored!!.homeLayout)
        assertEquals(original.haloRingEnabled, restored.haloRingEnabled)
        assertEquals(original.notificationBadgeStyle, restored.notificationBadgeStyle)
        assertEquals(original.themeMode, restored.themeMode)
        assertEquals(original.railSide, restored.railSide)
        assertEquals(original.hideStatusBar, restored.hideStatusBar)
        assertEquals(original.pinnedAnchorIds, restored.pinnedAnchorIds)
        assertEquals(original.appNicknames, restored.appNicknames)
        assertEquals(original.mindfulAppIds, restored.mindfulAppIds)
        assertEquals(original.customSubTrays, restored.customSubTrays)
        assertEquals(original.iconColorStyle, restored.iconColorStyle)
        assertEquals(original.canvasMode, restored.canvasMode)
        assertEquals(original.canvasWidgetHeightDp, restored.canvasWidgetHeightDp, 0.01f)
        assertEquals(original.quickNote, restored.quickNote)
        assertEquals(original.focusTasks, restored.focusTasks)
        assertEquals(original.swipeRightForGoogleFeed, restored.swipeRightForGoogleFeed)
        assertEquals(original.weatherCity, restored.weatherCity)

        assertNull(SpineBackupCodec.importFromJson("not valid json"))
        assertNull(SpineBackupCodec.importFromJson("{}"))
    }

    @Test
    fun studioMoodPresets_allHaveValidGlassRange() {
        assertEquals(4, StudioMoodPreset.entries.size)
        StudioMoodPreset.entries.forEach { preset ->
            assertTrue(preset.glassStrength in 0.2f..1.0f)
            assertTrue(preset.title.isNotBlank())
        }
    }

    @Test
    fun t9Matcher_scoresPrefixWordPrefixAcronymAndMisses() {
        assertEquals("7768439", SearchEngine.toT9Digits("Spotify"))
        val exactPrefix = SearchEngine.t9Score("Spotify", "77")
        val wordPrefix = SearchEngine.t9Score("Samsung Notes", "66") // "Notes" -> 66...
        val acronym = SearchEngine.t9Score("Samsung Notes", "76") // "SN" -> 76
        val miss = SearchEngine.t9Score("Calendar", "77")

        assertTrue(exactPrefix > wordPrefix)
        assertTrue(wordPrefix > acronym)
        assertTrue(acronym > 0)
        assertEquals(0, miss)
    }

    @Test
    fun thumbArcGeometry_neverClipsAndNeverClashesAcrossDeviceWidths() {
        val widths = listOf(360f, 390f, 411f, 440f) // Compact phone through Galaxy S26 Ultra
        val iconSizes = listOf(46f, 50f, 58f)

        for (w in widths) {
            for (reqIcon in iconSizes) {
                for (count in 1..6) {
                    val m = com.spinelauncher.ui.components.ThumbArcGeometry.computeMetrics(
                        screenWidthDp = w,
                        requestedIconSizeDp = reqIcon,
                        itemCount = count,
                        showLabels = true
                    )
                    val cx = w / 2f
                    val cy = m.containerHeightDp - m.domeBottomPadDp - m.domeDiameterDp / 2f

                    // 1. Flanking quick tools must never touch the center dome horizontally
                    val leftToolsRightEdge = m.toolSidePaddingDp + (2f * m.toolButtonSizeDp) + m.toolGapDp
                    val domeLeftEdge = cx - m.domeDiameterDp / 2f
                    assertTrue("Tools collided with dome at w=$w", domeLeftEdge - leftToolsRightEdge >= 12f)

                    // 2. Every app orb (1..6 apps) has EQUAL horizontal spacing and clears bounds, dome, tools, and neighbors
                    assertEquals(count, m.slotOffsets.size)
                    val centers = m.slotOffsets.map { off -> (cx + off.xDp) to (cy + off.yDp) }

                    // Verify equal horizontal spacing across all adjacent slots
                    if (count >= 3) {
                        val expectedDx = centers[1].first - centers[0].first
                        for (i in 1 until count - 1) {
                            val dx = centers[i + 1].first - centers[i].first
                            assertTrue(
                                "Unequal horizontal spacing at w=$w count=$count idx=$i: expected=$expectedDx actual=$dx",
                                kotlin.math.abs(dx - expectedDx) <= 0.1f
                            )
                        }
                    }

                    val orbRadius = m.iconSizeDp / 2f
                    val halfLabelW = m.labelWidthDp / 2f
                    val domeRadius = m.domeDiameterDp / 2f

                    centers.forEachIndexed { idx, (ix, iy) ->
                        // Horizontal & top bounds
                        assertTrue("Left clip at w=$w count=$count idx=$idx", ix - halfLabelW >= 4f)
                        assertTrue("Right clip at w=$w count=$count idx=$idx", ix + halfLabelW <= w - 4f)
                        assertTrue("Top clip at w=$w count=$count idx=$idx", iy - orbRadius >= 4f)

                        // Clearance above flanking quick tools (including label pill below orb)
                        val toolTopY = m.containerHeightDp - (m.domeBottomPadDp + 4f + m.toolButtonSizeDp)
                        val labelBottomY = iy + orbRadius + 16f
                        assertTrue("Icon label collided with tools at w=$w count=$count", toolTopY - labelBottomY >= 12f)

                        // Clearance from center Living Halo dome
                        val lblLeft = ix - halfLabelW
                        val lblRight = ix + halfLabelW
                        val lblTop = iy + orbRadius + 3f
                        val lblBottom = iy + orbRadius + 16f
                        val dnx = cx.coerceIn(lblLeft, lblRight)
                        val dny = cy.coerceIn(lblTop, lblBottom)
                        val domeGap = kotlin.math.hypot((cx - dnx).toDouble(), (cy - dny).toDouble()).toFloat() - domeRadius
                        assertTrue("Label $idx collided with dome at w=$w req=$reqIcon count=$count: $domeGap", domeGap >= 4f)

                        // Pairwise non-overlap: orb-to-orb, label-to-other-orb, and label-to-label
                        centers.forEachIndexed { j, (ox, oy) ->
                            if (j != idx) {
                                val orbGap = kotlin.math.hypot((ix - ox).toDouble(), (iy - oy).toDouble()).toFloat() - m.iconSizeDp
                                assertTrue("Orbs overlapped at w=$w req=$reqIcon count=$count ($idx,$j): $orbGap", orbGap >= 5f)

                                val nx = ox.coerceIn(lblLeft, lblRight)
                                val ny = oy.coerceIn(lblTop, lblBottom)
                                val lblOrbGap = kotlin.math.hypot((ox - nx).toDouble(), (oy - ny).toDouble()).toFloat() - orbRadius
                                assertTrue("Label $idx overlapped orb $j at w=$w req=$reqIcon count=$count: $lblOrbGap", lblOrbGap >= 2f)

                                val oLblLeft = ox - halfLabelW
                                val oLblRight = ox + halfLabelW
                                val oLblTop = oy + orbRadius + 3f
                                val oLblBottom = oy + orbRadius + 16f
                                val xOverlap = minOf(lblRight, oLblRight) - maxOf(lblLeft, oLblLeft)
                                val yOverlap = minOf(lblBottom, oLblBottom) - maxOf(lblTop, oLblTop)
                                assertTrue(
                                    "Labels $idx and $j overlapped at w=$w req=$reqIcon count=$count (x=$xOverlap, y=$yOverlap)",
                                    xOverlap <= 0f || yOverlap <= 0f
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun orbitDialGeometry_neverClashesWithHubOrNeighbors() {
        val widths = listOf(320f, 353f, 372f, 400f)
        val heights = listOf(360f, 386f, 440f)
        val iconSizes = listOf(46f, 50f, 58f)

        for (aw in widths) {
            for (ah in heights) {
                for (reqIcon in iconSizes) {
                    val m = com.spinelauncher.ui.components.OrbitDialGeometry.computeMetrics(
                        availableWidthDp = aw,
                        availableHeightDp = ah,
                        requestedIconSizeDp = reqIcon,
                        itemCount = 6,
                        showLabels = true
                    )
                    val orbRadius = m.iconSizeDp / 2f
                    val halfLabelW = m.labelWidthDp / 2f
                    val hubRadius = m.hubDiameterDp / 2f + 4f
                    val centers = List(6) { idx ->
                        val rad = (-90.0 + 60.0 * idx) * Math.PI / 180.0
                        (kotlin.math.cos(rad) * m.orbitRadiusDp).toFloat() to
                            (kotlin.math.sin(rad) * m.orbitRadiusDp).toFloat()
                    }
                    centers.forEachIndexed { idx, (ix, iy) ->
                        val lblLeft = ix - halfLabelW
                        val lblRight = ix + halfLabelW
                        val lblTop = iy + orbRadius + 3f
                        val lblBottom = iy + orbRadius + 15f
                        val hnx = 0f.coerceIn(lblLeft, lblRight)
                        val hny = 0f.coerceIn(lblTop, lblBottom)
                        val hubGap = kotlin.math.hypot(hnx.toDouble(), hny.toDouble()).toFloat() - hubRadius
                        assertTrue("Orbit label $idx clashed with hub at ${aw}x$ah req=$reqIcon: $hubGap", hubGap >= 4f)
                    }
                }
            }
        }
    }

    @Test
    fun dockSlotTarget_encodesAndDecodesActionsAndApps() {
        val act = DockSlotTarget.Action(QuickActionType.WIFI)
        assertEquals(act, DockSlotTarget.decode(act.encode()))

        val app = DockSlotTarget.App("com.spotify.music/MainActivity")
        assertEquals(app, DockSlotTarget.decode(app.encode()))

        assertNull(DockSlotTarget.decode(null))
        assertNull(DockSlotTarget.decode(""))
        assertNull(DockSlotTarget.decode("action:NON_EXISTENT"))
        assertNull(DockSlotTarget.decode("app:"))
    }

    @Test
    fun deckResolver_resolveSubTrayReturnsEmptyByDefaultWithoutGenericSuggestions() {
        val valid = setOf("com.google.android.gm/Main", "com.android.dialer/Main", "com.android.contacts/Main")
        val defaultResult = DeckResolver.resolveSubTrayIds(
            primaryAppId = "com.google.android.gm/Main",
            customSubTrays = emptyMap(),
            validAppIds = valid
        )
        assertTrue(defaultResult.isEmpty())

        val customResult = DeckResolver.resolveSubTrayIds(
            primaryAppId = "com.google.android.gm/Main",
            customSubTrays = mapOf("com.google.android.gm/Main" to listOf("com.android.contacts/Main")),
            validAppIds = valid
        )
        assertEquals(listOf("com.android.contacts/Main"), customResult)
    }

    @Test
    fun studioWallpaperManager_mapsTargetsAndClampsRenderSize() {
        assertEquals(StudioWallpaperManager.FLAG_HOME_SYSTEM, StudioWallpaperManager.resolveWallpaperFlags(StudioWallpaperTarget.HOME_ONLY))
        assertEquals(StudioWallpaperManager.FLAG_LOCK_SCREEN, StudioWallpaperManager.resolveWallpaperFlags(StudioWallpaperTarget.LOCK_ONLY))
        assertEquals(StudioWallpaperManager.FLAG_HOME_AND_LOCK, StudioWallpaperManager.resolveWallpaperFlags(StudioWallpaperTarget.BOTH))

        val (w1, h1) = StudioWallpaperManager.computeRenderSize(1080, 2400)
        assertEquals(1080, w1)
        assertEquals(2400, h1)

        val (w2, h2) = StudioWallpaperManager.computeRenderSize(1440, 3120)
        assertTrue(h2 <= 2560)
        assertTrue(w2 in 1000..1300)
    }

    @Test
    fun gitHubUpdateChecker_comparesSemVerAndDailyIntervalAccurately() {
        assertEquals("2.3.0", GitHubUpdateChecker.normalizeVersion("v2.3.0-alpha"))
        assertEquals("2.4.1", GitHubUpdateChecker.normalizeVersion("V2.4.1"))

        assertTrue(GitHubUpdateChecker.isNewerVersion("2.3.0-alpha", "v2.3.1"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("2.3.0", "2.4.0"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("2.3.9", "2.3.10"))
        assertTrue(!GitHubUpdateChecker.isNewerVersion("2.3.0", "v2.3.0"))
        assertTrue(!GitHubUpdateChecker.isNewerVersion("2.4.0", "v2.3.9"))

        val now = 1_000_000_000L
        assertTrue(!GitHubUpdateChecker.shouldRunDailyCheck(autoCheckEnabled = false, lastCheckMillis = 0L, nowMillis = now))
        assertTrue(GitHubUpdateChecker.shouldRunDailyCheck(autoCheckEnabled = true, lastCheckMillis = 0L, nowMillis = now))
        assertTrue(!GitHubUpdateChecker.shouldRunDailyCheck(autoCheckEnabled = true, lastCheckMillis = now - 60_000L, nowMillis = now))
        assertTrue(
            GitHubUpdateChecker.shouldRunDailyCheck(
                autoCheckEnabled = true,
                lastCheckMillis = now - GitHubUpdateChecker.DAILY_CHECK_INTERVAL_MS,
                nowMillis = now
            )
        )
    }

    @Test
    fun spineBackupCodec_roundTripsThumbArcLayoutWallpapersAndDockSlots() {
        val prefs = LauncherPrefs(
            homeLayout = HomeLayout.THUMB_ARC,
            haloRingEnabled = true,
            studioWallpaper = StudioWallpaper.DEEP_AURORA,
            studioWallpaperTarget = StudioWallpaperTarget.BOTH,
            materialYouEnabled = false,
            customDockSlots = mapOf(
                "thumb_0" to DockSlotTarget.App("com.spotify.music/Main").encode(),
                "dock_2" to DockSlotTarget.Action(QuickActionType.CAMERA).encode()
            ),
            customDeckNames = mapOf("daily" to "Home", "chill" to "Gym"),
            smartAutoDecksUseBluetooth = true
        )
        val json = SpineBackupCodec.exportToJson(prefs)
        val restored = SpineBackupCodec.importFromJson(json)
        assertEquals(HomeLayout.THUMB_ARC, restored?.homeLayout)
        assertEquals(true, restored?.haloRingEnabled)
        assertEquals(StudioWallpaper.DEEP_AURORA, restored?.studioWallpaper)
        assertEquals(StudioWallpaperTarget.BOTH, restored?.studioWallpaperTarget)
        assertEquals(false, restored?.materialYouEnabled)
        assertEquals(prefs.customDockSlots, restored?.customDockSlots)
        assertEquals(mapOf("daily" to "Home", "chill" to "Gym"), restored?.customDeckNames)
        assertEquals(true, restored?.smartAutoDecksUseBluetooth)
    }

    @Test
    fun orbitDialGeometry_bottomSatelliteLabelNeverClipsBottomDock() {
        val widths = listOf(320f, 353f, 372f, 400f)
        val heights = listOf(360f, 386f, 440f, 520f)
        val iconSizes = listOf(46f, 50f, 64f)

        for (aw in widths) {
            for (ah in heights) {
                for (reqIcon in iconSizes) {
                    val m = com.spinelauncher.ui.components.OrbitDialGeometry.computeMetrics(
                        availableWidthDp = aw,
                        availableHeightDp = ah,
                        requestedIconSizeDp = reqIcon,
                        itemCount = 6,
                        showLabels = true
                    )
                    // Bottom satellite sits at y = +orbitRadius; its label hangs below +orbitRadius + iconSize/2 + 16dp
                    val bottomEdge = m.orbitRadiusDp + (m.iconSizeDp / 2f) + 16f
                    assertTrue(
                        "Orbit bottom satellite label clipped at ${aw}x$ah req=$reqIcon (bottom=$bottomEdge > halfH=${ah / 2f})",
                        bottomEdge <= (ah / 2f) + 0.5f
                    )
                }
            }
        }
    }

    @Test
    fun thumbArcGeometry_flankingToolColumnsClearDomeWithNavBarInsets() {
        val widths = listOf(360f, 390f, 412f, 440f)
        val navInsets = listOf(0f, 24f, 48f)

        for (w in widths) {
            for (nav in navInsets) {
                val m = com.spinelauncher.ui.components.ThumbArcGeometry.computeMetrics(
                    screenWidthDp = w,
                    requestedIconSizeDp = 52f,
                    itemCount = 6,
                    showLabels = true,
                    navBottomPadDp = nav
                )
                val cx = w / 2f
                val toolColW = m.toolButtonSizeDp + 4f
                val leftToolsRightEdge = m.toolSidePaddingDp + (2f * toolColW) + m.toolGapDp
                val domeLeftEdge = cx - (m.domeDiameterDp / 2f)
                assertTrue(
                    "Tool columns collided with dome at w=$w nav=$nav (gap=${domeLeftEdge - leftToolsRightEdge})",
                    domeLeftEdge - leftToolsRightEdge >= 16f
                )
                assertTrue(
                    "Dome bottom pad must sit cleanly above nav bar (pad=${m.domeBottomPadDp}, nav=$nav)",
                    m.domeBottomPadDp >= nav + 16f
                )
            }
        }
    }

    @Test
    fun spineRailGeometry_neverClimbsIntoHeaderOrCollidesWithBottomGestureHandle() {
        val heights = listOf(580f, 680f, 780f, 900f)
        val clockSizes = listOf(46f, 60f, 80f)
        val iconSizes = listOf(44f, 50f, 64f)
        val bottomOffsets = listOf(12f, 38f, 150f)

        for (h in heights) {
            for (clk in clockSizes) {
                for (icon in iconSizes) {
                    for (offset in bottomOffsets) {
                        for (slots in listOf(4, 6, 7)) {
                            for (anchors in listOf(false, true)) {
                                val m = com.spinelauncher.ui.components.SpineRailGeometry.computeMetrics(
                                    availableHeightDp = h,
                                    clockSizeSp = clk,
                                    requestedIconSizeDp = icon,
                                    requestedBottomOffsetDp = offset,
                                    totalRailSlots = slots,
                                    hasPinnedAnchors = anchors,
                                    showLabels = true
                                )
                                // 1. Rail stays strictly above the 20dp bottom gesture handle
                                assertTrue(
                                    "Rail bottom offset dipped into 20dp gesture handle at h=$h offset=$offset: ${m.effectiveBottomOffsetDp}",
                                    m.effectiveBottomOffsetDp >= 26f
                                )
                                // 2. Rail top edge never climbs above topSafeReserveDp into TopDeckHeader
                                val railTopFromBottom = m.effectiveBottomOffsetDp + m.totalRailHeightDp
                                assertTrue(
                                    "Rail climbed into header at h=$h clk=$clk icon=$icon off=$offset slots=$slots anc=$anchors " +
                                        "(railTop=$railTopFromBottom > maxLower=${m.maxLowerBandDp})",
                                    railTopFromBottom <= m.maxLowerBandDp + 2f
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun secretProfileReveal_matchesHiddenKeywordsAndIgnoresVisibleOrAbsentProfiles() {
        val available = setOf(AppProfileType.PERSONAL, AppProfileType.WORK, AppProfileType.PRIVATE)
        val hidden = setOf(AppProfileType.WORK, AppProfileType.PRIVATE)

        // Exact keyword matches reveal only the matching hidden profile
        assertEquals(
            listOf(AppProfileType.WORK),
            SearchEngine.detectSecretProfileReveal("work", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileReveal("Private Space", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.WORK, AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileReveal("profiles", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.WORK, AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileReveal("hidden", hidden, available)
        )

        // Short or unrelated queries never trigger reveal
        assertTrue(SearchEngine.detectSecretProfileReveal("wor", hidden, available).isEmpty())
        assertTrue(SearchEngine.detectSecretProfileReveal("slack", hidden, available).isEmpty())

        // Visible (non-hidden) profiles never show a hidden reveal card
        assertTrue(
            SearchEngine.detectSecretProfileReveal("work", setOf(AppProfileType.PRIVATE), available).isEmpty()
        )
        // Absent profiles never show a hidden reveal card
        assertTrue(
            SearchEngine.detectSecretProfileReveal("clone", setOf(AppProfileType.OTHER), available).isEmpty()
        )
    }

    @Test
    fun secretProfileRevealT9_matchesHiddenDigitCodesStrictly() {
        val available = setOf(AppProfileType.PERSONAL, AppProfileType.WORK, AppProfileType.PRIVATE)
        val hidden = setOf(AppProfileType.WORK, AppProfileType.PRIVATE)

        assertEquals(
            listOf(AppProfileType.WORK),
            SearchEngine.detectSecretProfileRevealT9("9675", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileRevealT9("7748", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileRevealT9("7748283", hidden, available)
        )
        assertEquals(
            listOf(AppProfileType.WORK, AppProfileType.PRIVATE),
            SearchEngine.detectSecretProfileRevealT9("7763453", hidden, available)
        )

        // Partial codes or non-hidden profiles return empty
        assertTrue(SearchEngine.detectSecretProfileRevealT9("967", hidden, available).isEmpty())
        assertTrue(
            SearchEngine.detectSecretProfileRevealT9("9675", setOf(AppProfileType.PRIVATE), available).isEmpty()
        )
    }

    @Test
    fun profilePrefs_helpersAndBackupCodecRoundTripAccurately() {
        val prefs = LauncherPrefs(
            hideDeckBar = true,
            separateProfilesInDrawer = false,
            hideWorkProfile = true,
            hidePrivateSpace = true,
            hideOtherProfiles = false
        )
        assertTrue(!prefs.isProfileHidden(AppProfileType.PERSONAL))
        assertTrue(prefs.isProfileHidden(AppProfileType.WORK))
        assertTrue(prefs.isProfileHidden(AppProfileType.PRIVATE))
        assertTrue(!prefs.isProfileHidden(AppProfileType.OTHER))
        assertEquals(setOf(AppProfileType.WORK, AppProfileType.PRIVATE), prefs.hiddenProfileTypes())

        val json = SpineBackupCodec.exportToJson(prefs)
        val restored = SpineBackupCodec.importFromJson(json)
        assertEquals(true, restored?.hideDeckBar)
        assertEquals(false, restored?.separateProfilesInDrawer)
        assertEquals(true, restored?.hideWorkProfile)
        assertEquals(true, restored?.hidePrivateSpace)
        assertEquals(false, restored?.hideOtherProfiles)
    }

    @Test
    fun settingsSearchIndex_coversAllCategoriesAndFindsCommonQueries() {
        // Every SettingsCategory must be represented in the search catalog
        val indexedCategories = SettingsSearchIndex.entries.map { it.category }.toSet()
        assertEquals(SettingsCategory.entries.toSet(), indexedCategories)

        // Blank query returns empty
        assertTrue(SettingsSearchIndex.search("   ").isEmpty())

        // Common user searches land in the exact expected category
        assertEquals(
            SettingsCategory.HOME_DECKS,
            SettingsSearchIndex.search("hide deck pills").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.APPEARANCE,
            SettingsSearchIndex.search("wallpaper").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.ICONS_SIZES,
            SettingsSearchIndex.search("clock scale").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.ICONS_SIZES,
            SettingsSearchIndex.search("badges").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.DRAWER_PRIVACY,
            SettingsSearchIndex.search("private space").firstOrNull()?.category
        )
        assertEquals(
            SettingsQuickAction.MANAGE_HIDDEN_APPS,
            SettingsSearchIndex.search("hidden apps").firstOrNull()?.quickAction
        )
        assertEquals(
            SettingsCategory.GESTURES_WEATHER,
            SettingsSearchIndex.search("celsius").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.SYSTEM_UPDATES,
            SettingsSearchIndex.search("backup").firstOrNull()?.category
        )
        assertEquals(
            SettingsCategory.SYSTEM_UPDATES,
            SettingsSearchIndex.search("feedback").firstOrNull()?.category
        )
        val musicResult = SettingsSearchIndex.search("music").firstOrNull()
        assertEquals(SettingsCategory.HOME_DECKS, musicResult?.category)
        assertEquals(SettingsQuickAction.PICK_PREFERRED_MUSIC_APP, musicResult?.quickAction)
    }

    @Test
    fun musicAppCatalog_prioritizesKnownMusicAndPodcastApps() {
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.spotify.music", "Spotify"))
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.google.android.apps.youtube.music", "YT Music"))
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.apple.android.music", "Apple Music"))
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.maxmpz.audioplayer", "Poweramp"))
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("au.com.shiftyjelly.pocketcasts", "Pocket Casts"))
        assertTrue(com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.audible.application", "Audible"))
        assertTrue(!com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.google.android.calculator", "Calculator"))
        assertTrue(!com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.android.settings", "Settings"))
        assertTrue(!com.spinelauncher.ui.components.MusicAppCatalog.isLikelyMusicApp("com.google.android.gm", "Gmail"))
    }

    @Test
    fun spineBackupCodec_roundTripsPreferredMusicAppId() {
        val prefs = LauncherPrefs(preferredMusicAppId = "com.spotify.music/com.spotify.music.MainActivity")
        val json = SpineBackupCodec.exportToJson(prefs)
        val restored = SpineBackupCodec.importFromJson(json)
        assertEquals("com.spotify.music/com.spotify.music.MainActivity", restored?.preferredMusicAppId)
    }

    @Test
    fun livingHaloResolver_computesLiveMusicProgressAndFreezesWhenPaused() {
        // Idle -> tiny subtle sliver
        assertEquals(0.06f, LivingHaloResolver.musicProgress(null, 10_000L), 0.001f)

        // Playing track: 60s in + 30s elapsed out of 180s = 50%
        val playing = NowPlayingInfo(
            title = "Midnight City",
            artist = "M83",
            packageName = "com.spotify.music",
            isPlaying = true,
            durationMs = 180_000L,
            positionMs = 60_000L,
            playbackSpeed = 1f,
            positionUpdateElapsedMs = 1_000L
        )
        assertEquals(0.50f, LivingHaloResolver.musicProgress(playing, 31_000L), 0.001f)
        // Clamps cleanly at 100% once elapsed passes duration
        assertEquals(1.0f, LivingHaloResolver.musicProgress(playing, 200_000L), 0.001f)

        // Paused track freezes right at its paused position regardless of elapsed time
        val paused = playing.copy(isPlaying = false, positionMs = 45_000L)
        assertEquals(0.25f, LivingHaloResolver.musicProgress(paused, 999_000L), 0.001f)

        // Player reporting playbackSpeed = 0f while STATE_PLAYING must still advance at 1x speed
        val zeroSpeedPlaying = playing.copy(playbackSpeed = 0f)
        assertEquals(0.50f, LivingHaloResolver.musicProgress(zeroSpeedPlaying, 31_000L), 0.001f)

        // Live stream without durationMs advances smoothly instead of jumping to a hardcoded pause angle
        val streamPlaying = NowPlayingInfo(
            title = "Lofi Radio",
            artist = "Live",
            packageName = "com.example.radio",
            isPlaying = true,
            durationMs = 0L,
            positionMs = 15_000L,
            playbackSpeed = 1f,
            positionUpdateElapsedMs = 1_000L
        )
        assertEquals(0.50f, LivingHaloResolver.musicProgress(streamPlaying, 16_000L), 0.001f)
        val streamPaused = streamPlaying.copy(isPlaying = false, positionMs = 30_000L)
        assertEquals(0.50f, LivingHaloResolver.musicProgress(streamPaused, 999_000L), 0.001f)
    }

    @Test
    fun livingHaloResolver_resolvesWeatherColorsAndDailyRangeProgress() {
        fun sample(temp: Int, high: Int, low: Int, wmo: Int, unit: String = "°F") = WeatherGlance(
            tempDisplay = temp,
            highDisplay = high,
            lowDisplay = low,
            condition = WeatherRepository.wmoCodeLabel(wmo),
            locationName = "Test",
            unitSymbol = unit,
            wmoCode = wmo,
            updatedAtMillis = 0L
        )

        // Daily temperature arc between Low and High
        assertEquals(0.50f, LivingHaloResolver.weatherProgress(sample(60, high = 70, low = 50, wmo = 0)), 0.001f)
        assertEquals(1.0f, LivingHaloResolver.weatherProgress(sample(70, high = 70, low = 50, wmo = 0)), 0.001f)

        // Thermal & Sky colors (Fahrenheit)
        assertEquals(LivingHaloResolver.COLOR_FREEZING_BLUE, LivingHaloResolver.weatherColorArgb(sample(24, 30, 18, wmo = 0)))
        assertEquals(LivingHaloResolver.COLOR_COLD_BLUE, LivingHaloResolver.weatherColorArgb(sample(44, 50, 38, wmo = 1)))
        assertEquals(LivingHaloResolver.COLOR_CLEAR_SKY_BLUE, LivingHaloResolver.weatherColorArgb(sample(65, 70, 55, wmo = 0)))
        assertEquals(LivingHaloResolver.COLOR_WARM_ORANGE, LivingHaloResolver.weatherColorArgb(sample(78, 82, 64, wmo = 0)))
        assertEquals(LivingHaloResolver.COLOR_HOT_RED, LivingHaloResolver.weatherColorArgb(sample(94, 98, 76, wmo = 0)))

        // Sky conditions: Overcast gray, Rain blue, Thunderstorm violet
        assertEquals(LivingHaloResolver.COLOR_CLOUDY_GRAY, LivingHaloResolver.weatherColorArgb(sample(62, 66, 54, wmo = 3)))
        assertEquals(LivingHaloResolver.COLOR_RAIN_BLUE, LivingHaloResolver.weatherColorArgb(sample(60, 64, 52, wmo = 61)))
        assertEquals(LivingHaloResolver.COLOR_STORM_VIOLET, LivingHaloResolver.weatherColorArgb(sample(76, 80, 68, wmo = 95)))

        // Celsius normalization: 0°C -> Freezing, 32°C (~90°F) -> Hot Red
        assertEquals(LivingHaloResolver.COLOR_FREEZING_BLUE, LivingHaloResolver.weatherColorArgb(sample(0, 2, -4, wmo = 0, unit = "°C")))
        assertEquals(LivingHaloResolver.COLOR_HOT_RED, LivingHaloResolver.weatherColorArgb(sample(32, 34, 24, wmo = 0, unit = "°C")))
    }

    @Test
    fun weatherAppCatalog_detectsSamsungPixelAndThirdPartyWeatherApps() {
        assertTrue(com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("com.sec.android.daemonapp", "Weather"))
        assertTrue(com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("com.google.android.apps.weather", "Pixel Weather"))
        assertTrue(com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("org.breezyweather", "Breezy Weather"))
        assertTrue(com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("com.accuweather.android", "AccuWeather"))
        assertTrue(!com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("com.spotify.music", "Spotify"))
        assertTrue(!com.spinelauncher.ui.components.WeatherAppCatalog.isLikelyWeatherApp("com.android.settings", "Settings"))

        val wxSearch = SettingsSearchIndex.search("google weather").firstOrNull()
        assertEquals(SettingsCategory.HOME_DECKS, wxSearch?.category)
        assertEquals(SettingsQuickAction.PICK_PREFERRED_WEATHER_APP, wxSearch?.quickAction)
    }

    @Test
    fun spineBackupCodec_roundTripsGoogleWeatherAndLightStudioWallpapers() {
        val prefs = LauncherPrefs(
            preferredWeatherAppId = LauncherPrefs.GOOGLE_WEATHER_APP_ID,
            studioWallpaper = StudioWallpaper.PORCELAIN_DAWN,
            expressiveWidget = ExpressiveHomeWidget.MUSIC_WAVE,
            centerHubFace = CenterHubFace.MEDIA,
            showOtherDeckAlerts = false,
            autoDayNightWallpaperPair = true,
            lightStudioWallpaper = StudioWallpaper.SKY_CERAMIC,
            darkStudioWallpaper = StudioWallpaper.OBSIDIAN_RIDGE
        )
        val json = SpineBackupCodec.exportToJson(prefs)
        val restored = SpineBackupCodec.importFromJson(json)
        assertEquals(LauncherPrefs.GOOGLE_WEATHER_APP_ID, restored?.preferredWeatherAppId)
        assertEquals(StudioWallpaper.PORCELAIN_DAWN, restored?.studioWallpaper)
        assertEquals(ExpressiveHomeWidget.MUSIC_WAVE, restored?.expressiveWidget)
        assertEquals(CenterHubFace.MEDIA, restored?.centerHubFace)
        assertEquals(false, restored?.showOtherDeckAlerts)
        assertEquals(true, restored?.autoDayNightWallpaperPair)
        assertEquals(StudioWallpaper.SKY_CERAMIC, restored?.lightStudioWallpaper)
        assertEquals(StudioWallpaper.OBSIDIAN_RIDGE, restored?.darkStudioWallpaper)
        assertTrue(StudioWallpaper.entries.count { it.alwaysLight } >= 4)
        assertTrue(LatestReleaseNotes.highlights.isNotEmpty())
        assertEquals(
            SettingsCategory.SYSTEM_UPDATES,
            SettingsSearchIndex.search("changelog").firstOrNull()?.category
        )
    }

    @Test
    fun t9MuscleMemoryPinAndSpanishAccents() {
        // Spanish accent folding in T9
        assertEquals("687422", SearchEngine.toT9Digits("Música"))
        assertEquals("83533666", SearchEngine.toT9Digits("Teléfono"))
        assertEquals("226272", SearchEngine.toT9Digits("Cámara"))
        assertEquals("6666", SearchEngine.toT9Digits("Ñoño"))
        assertTrue(SearchEngine.t9Score("Música", "687") >= 800)

        // 225 (CAL) matches both Calendar/Calculator (EN) and Calendario/Calculadora (ES)
        assertTrue(SearchEngine.t9Score("Calendar", "225") >= 800)
        assertTrue(SearchEngine.t9Score("Calculator", "225") >= 800)
        assertTrue(SearchEngine.t9Score("Calendario", "225") >= 800)
        assertTrue(SearchEngine.t9Score("Calculadora", "225") >= 800)

        // PreferencesRepository map encoding + SpineBackupCodec round-trip preserve t9PinnedApps
        val pins = mapOf("225" to "com.calc/Main", "687" to "com.music/Main")
        val encoded = PreferencesRepository.encodeStringMap(pins)
        assertEquals(pins, PreferencesRepository.decodeStringMap(encoded))

        val prefs = LauncherPrefs(t9PinnedApps = pins)
        val restored = SpineBackupCodec.importFromJson(SpineBackupCodec.exportToJson(prefs))
        assertEquals(pins, restored?.t9PinnedApps)
    }
}



