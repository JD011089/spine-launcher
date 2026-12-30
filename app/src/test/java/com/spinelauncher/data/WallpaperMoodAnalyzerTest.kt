package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperMoodAnalyzerTest {

    @Test
    fun fierySunsetSelectsSolarEclipse() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFFEA580C.toInt(),
            secondaryArgb = 0xFF1C0F0A.toInt()
        )
        assertEquals(ClockStyle.SOLAR_CHRONO, mood.clockStyle)
        assertEquals(T9ThemeStyle.SOLAR_ECLIPSE, mood.t9ThemeStyle)
    }

    @Test
    fun emeraldNightSelectsAuroraMask() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFF10B981.toInt(),
            secondaryArgb = 0xFF0F172A.toInt()
        )
        assertEquals(ClockStyle.AURORA_MASK, mood.clockStyle)
        assertEquals(T9ThemeStyle.VOLUMETRIC_AURORA, mood.t9ThemeStyle)
    }

    @Test
    fun coolSkyBlueSelectsGlassCapsules() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFF38BDF8.toInt(),
            secondaryArgb = 0xFF1E3A8A.toInt()
        )
        assertEquals(ClockStyle.GLASS_CAPSULES, mood.clockStyle)
        assertEquals(T9ThemeStyle.LIQUID_PRISM, mood.t9ThemeStyle)
    }

    @Test
    fun warmGoldCreamSelectsKintsugiSeal() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFFE6C17A.toInt(),
            supportsDarkText = true
        )
        assertEquals(ClockStyle.KINTSUGI_SEAL, mood.clockStyle)
        assertEquals(T9ThemeStyle.KINTSUGI_GOLD, mood.t9ThemeStyle)
    }

    @Test
    fun vividMulticolorSelectsBrickcraft3D() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFFEF4444.toInt(),
            secondaryArgb = 0xFF22C55E.toInt(),
            tertiaryArgb = 0xFF3B82F6.toInt(),
            hueSpreadDeg = 140f
        )
        assertEquals(ClockStyle.BRICKCRAFT_3D, mood.clockStyle)
        assertEquals(T9ThemeStyle.BRICKCRAFT_3D, mood.t9ThemeStyle)
    }

    @Test
    fun darkMonochromeMountainSelectsMoltenSplit() {
        val mood = WallpaperMoodAnalyzer.analyzeColors(
            primaryArgb = 0xFF1E293B.toInt(),
            secondaryArgb = 0xFF0F172A.toInt(),
            skyContrast = 0.24f
        )
        assertEquals(ClockStyle.MOLTEN_SPLIT, mood.clockStyle)
        assertEquals(T9ThemeStyle.OBSIDIAN_SILK, mood.t9ThemeStyle)
        assertEquals("Mountain Horizon", mood.moodLabel)
    }
}
