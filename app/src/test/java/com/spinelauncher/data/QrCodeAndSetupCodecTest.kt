package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeAndSetupCodecTest {

    @Test
    fun setupCodeRoundTripsAllVisualPreferencesWhilePreservingPersonalDecks() {
        val original = LauncherPrefs(
            homeLayout = HomeLayout.ORBIT_DIAL,
            themeMode = ThemeMode.DARK,
            materialYouEnabled = false,
            useSystemWallpaper = false,
            studioWallpaper = StudioWallpaper.OBSIDIAN_PEAKS,
            autoDayNightWallpaperPair = true,
            lightStudioWallpaper = StudioWallpaper.SAGE_TERRACE,
            darkStudioWallpaper = StudioWallpaper.OBSIDIAN_PEAKS,
            iconShapeStyle = IconShapeStyle.CHAMFERED,
            iconColorStyle = IconColorStyle.JEWEL_RIM,
            showAppLabels = false,
            glassStrength = 0.78f,
            haloRingEnabled = true,
            chargingAnimationEnabled = false,
            hideDeckBar = true,
            expressiveWidget = ExpressiveHomeWidget.MUSIC_WAVE,
            livingAmbientPillEnabled = true,
            radialEdgeWheelEnabled = true,
            radialEdgeWheelSide = RailSide.LEFT,
            depthClockEnabled = true
        )

        val code = SpineSetupCodeCodec.encode(original)
        assertTrue("Expected SPINE1: prefix, got $code", code.startsWith("SPINE1:"))
        assertTrue("Expected compact code under 260 chars for crisp QR, got ${code.length}", code.length < 260)

        val friendBase = LauncherPrefs(
            weatherCity = "Seattle",
            quickNote = "Keep my personal note!",
            hiddenAppIds = setOf("com.secret.app")
        )
        val restored = SpineSetupCodeCodec.decodeOnto(code, friendBase).getOrThrow()

        assertEquals(HomeLayout.ORBIT_DIAL, restored.homeLayout)
        assertEquals(StudioWallpaper.OBSIDIAN_PEAKS, restored.studioWallpaper)
        assertEquals(IconShapeStyle.CHAMFERED, restored.iconShapeStyle)
        assertEquals(IconColorStyle.JEWEL_RIM, restored.iconColorStyle)
        assertEquals(RailSide.LEFT, restored.radialEdgeWheelSide)
        assertEquals(ExpressiveHomeWidget.MUSIC_WAVE, restored.expressiveWidget)
        assertEquals(0.78f, restored.glassStrength, 0.01f)
        // Personal private data must remain untouched!
        assertEquals("Seattle", restored.weatherCity)
        assertEquals("Keep my personal note!", restored.quickNote)
        assertEquals(setOf("com.secret.app"), restored.hiddenAppIds)
    }

    @Test
    fun setupCodeRejectsInvalidPrefix() {
        val res = SpineSetupCodeCodec.decodeOnto("NOT_A_CODE", LauncherPrefs())
        assertTrue(res.isFailure)
    }

    @Test
    fun qrCodeEncoderProducesValidSquareMatrixWithFinderAndTimingPatterns() {
        val code = SpineSetupCodeCodec.encode(LauncherPrefs(studioWallpaper = StudioWallpaper.OBSIDIAN_PEAKS))
        val qr = QrCodeEncoder.encode(code)

        assertTrue("QR version should be in 1..10, got ${qr.version}", qr.version in 1..10)
        assertEquals(17 + 4 * qr.version, qr.size)
        assertEquals(qr.size * qr.size, qr.modules.size)

        // Top-left 7x7 finder outer ring and 3x3 center must be dark, inner ring light
        assertTrue(qr[0, 0])
        assertTrue(qr[3, 3])
        assertFalse(qr[1, 1])
        assertFalse(qr[7, 7]) // white separator

        // Top-right finder center dark
        assertTrue(qr[qr.size - 4, 3])
        // Bottom-left finder center dark
        assertTrue(qr[3, qr.size - 4])
        // Dark module at (8, size - 8)
        assertTrue(qr[8, qr.size - 8])
    }

    @Test
    fun deviceEcosystemCleanBtLabelFormatsCommonAccessories() {
        assertEquals("BUDS", DeviceEcosystemRepository.cleanBtLabel("Galaxy Buds2 Pro"))
        assertEquals("WATCH", DeviceEcosystemRepository.cleanBtLabel("Galaxy Watch7"))
        assertEquals("AIRPODS", DeviceEcosystemRepository.cleanBtLabel("John's AirPods Pro"))
        assertEquals("SONY", DeviceEcosystemRepository.cleanBtLabel("Sony WH-1000XM5"))
    }
}
