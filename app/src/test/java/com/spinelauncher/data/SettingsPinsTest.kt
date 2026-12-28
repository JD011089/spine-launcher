package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsPinsTest {
    @Test fun existingPinsSwap() {
        assertEquals(listOf(SettingsPin.WEATHER, SettingsPin.LAYOUT, SettingsPin.HALO, SettingsPin.DARK),
            SettingsPin.defaults.replacePin(0, SettingsPin.WEATHER))
    }

    @Test fun incompleteOrDuplicatePinsAreRepaired() {
        assertEquals(SettingsPin.defaults, SettingsPin.decode(null))
        assertEquals(listOf(SettingsPin.ICONS, SettingsPin.LAYOUT, SettingsPin.WEATHER, SettingsPin.HALO),
            SettingsPin.decode("ICONS,INVALID,ICONS"))
    }

    @Test fun backupRetainsEditorSettings() {
        val prefs = LauncherPrefs(settingsPins = SettingsPin.defaults.replacePin(1, SettingsPin.UPDATES),
            animateWeather = false)
        val restored = SpineBackupCodec.importFromJson(SpineBackupCodec.exportToJson(prefs))!!
        assertEquals(prefs.settingsPins, restored.settingsPins)
        assertEquals(false, restored.animateWeather)
    }
}
