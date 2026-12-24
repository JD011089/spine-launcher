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
}
