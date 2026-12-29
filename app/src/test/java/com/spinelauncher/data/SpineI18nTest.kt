package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Locale

class SpineI18nTest {

    @Before
    fun loadRealSpanishDictionary() {
        val candidates = listOf(
            File("src/main/assets/i18n/es.json"),
            File("app/src/main/assets/i18n/es.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate assets/i18n/es.json from ${File(".").absolutePath}")
        val raw = file.readText(Charsets.UTF_8)
        SpineI18n.loadSpanishJson(raw)
        SpineI18n.setActiveLanguage(AppLanguage.SPANISH)
    }

    @Test
    fun dictionaryLoadsCleanlyWithFullCoverage() {
        val candidates = listOf(
            File("src/main/assets/i18n/es.json"),
            File("app/src/main/assets/i18n/es.json")
        )
        val parsed = SpineI18n.parseFlatStringMap(candidates.first { it.exists() }.readText(Charsets.UTF_8))
        assertTrue("Expected >= 800 Spanish entries, got ${parsed.size}", parsed.size >= 800)
        assertTrue("No empty Spanish values allowed", parsed.values.none { it.isBlank() })
    }

    @Test
    fun languageResolutionRespectsSystemAndOverrides() {
        assertTrue(SpineI18n.resolveIsSpanish(AppLanguage.SPANISH, Locale.US))
        assertFalse(SpineI18n.resolveIsSpanish(AppLanguage.ENGLISH, Locale("es", "MX")))
        assertTrue(SpineI18n.resolveIsSpanish(AppLanguage.SYSTEM, Locale("es", "ES")))
        assertFalse(SpineI18n.resolveIsSpanish(AppLanguage.SYSTEM, Locale.US))
    }

    @Test
    fun englishPassThroughLeavesTextUnchanged() {
        assertEquals("Settings", SpineI18n.t("Settings", isSpanish = false))
        assertEquals("Downloading 50%…", SpineI18n.t("Downloading 50%…", isSpanish = false))
    }

    @Test
    fun coreUiStringsTranslateAcrossEveryScreen() {
        val samples = listOf(
            "Settings",
            "Home & Decks",
            "Theme & Wallpaper",
            "Icons, Badges & Sizes",
            "App Drawer & Privacy",
            "Gestures & Weather",
            "System & Updates",
            "Language",
            "System Default",
            "Breathe Pause",
            "What's New",
            "Devices & Steps",
            "Google Weather",
            "Open settings",
            "Choose apps",
            "Language updated ✓"
        )
        for (s in samples) {
            val translated = SpineI18n.t(s, isSpanish = true)
            assertNotEquals("Expected Spanish translation for '$s'", s, translated)
            assertTrue("Expected non-blank translation for '$s'", translated.isNotBlank())
        }
    }

    @Test
    fun allCapsStringsTranslateCleanly() {
        val clear = SpineI18n.t("CLEAR", isSpanish = true)
        assertNotEquals("CLEAR", clear)
        assertEquals(clear, clear.uppercase(Locale("es")))
    }

    @Test
    fun dynamicTemplatesTranslateAccurately() {
        assertEquals("Descargando 42%…", SpineI18n.t("Downloading 42%…", isSpanish = true))
        assertEquals("TELÉFONO 85%", SpineI18n.t("PHONE 85%", isSpanish = true))
        assertEquals("PASOS 50%", SpineI18n.t("STEPS 50%", isSpanish = true))
        assertEquals("4,200 pasos", SpineI18n.t("4,200 Steps", isSpanish = true))
        assertEquals("Máx 68°   Mín 45°", SpineI18n.t("H 68°   L 45°", isSpanish = true))
        assertEquals("Continuar a Instagram", SpineI18n.t("Continue to Instagram", isSpanish = true))
        assertEquals("Abierta 3× hoy  •  12m", SpineI18n.t("Opened 3× today  •  12m", isSpanish = true))
        assertEquals(
            "85 iconos • 3.1 MB • Spine Studio",
            SpineI18n.t("85 icons • 3.1 MB • Spine Studio", isSpanish = true)
        )
        assertEquals(
            "Paquete Spine Kintsugi aplicado (Iconos + Fondo Día/Noche)",
            SpineI18n.t("Applied Spine Kintsugi Bundle (Icons + Auto Day/Night Wallpaper)", isSpanish = true)
        )
        assertEquals(
            "Spine v2.5.12 está actualizado ✓",
            SpineI18n.t("Spine v2.5.12 is up to date ✓", isSpanish = true)
        )
    }

    @Test
    fun userAppNamesAndPersonalDataRemainUntouched() {
        val untouched = listOf("Spotify", "WhatsApp", "YouTube", "Mom", "Standup with Alex")
        for (item in untouched) {
            assertEquals(item, SpineI18n.t(item, isSpanish = true))
        }
    }

    @Test
    fun settingsSearchMatchesSpanishQueries() {
        assertTrue(SettingsSearchIndex.search("idioma").any { it.id == "language" })
        assertTrue(SettingsSearchIndex.search("espanol").any { it.id == "language" })
        assertTrue(SettingsSearchIndex.search("actualizaciones").any { it.id == "updates" })
        assertTrue(SettingsSearchIndex.search("respaldo").any { it.id == "backup_restore" })
    }

    @Test
    fun backupCodecRoundTripsAppLanguage() {
        val original = LauncherPrefs(appLanguage = AppLanguage.SPANISH)
        val json = SpineBackupCodec.exportToJson(original)
        val restored = SpineBackupCodec.importFromJson(json)
        assertEquals(AppLanguage.SPANISH, restored?.appLanguage)
    }
}
