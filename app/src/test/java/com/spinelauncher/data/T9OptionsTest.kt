package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class T9OptionsTest {
    @Test fun independentControlsSurviveBackup() {
        for (mask in 0 until (1 shl T9Option.entries.size)) {
            val enabled = T9Option.entries.filter { mask and (1 shl it.ordinal) != 0 }.toSet()
            val prefs = LauncherPrefs(t9Options = enabled)
            val restored = SpineBackupCodec.importFromJson(SpineBackupCodec.exportToJson(prefs))
            assertEquals(enabled, restored?.t9Options)
        }
    }

    @Test fun defaultStartsCollapsedWithHintsAndPriority() {
        assertEquals(setOf(T9Option.PILL, T9Option.KEYS, T9Option.PRIORITY), LauncherPrefs().t9Options)
    }
}
