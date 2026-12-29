package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackStoreTest {

    @Test
    fun isAllowedPackUrl_allowsHttpsGitHubHostsOnly() {
        assertTrue(PackStore.isAllowedPackUrl("https://github.com/JD011089/spine-launcher/releases/download/packs-v1/pack.apk"))
        assertTrue(PackStore.isAllowedPackUrl("https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/catalog.json"))
        assertTrue(PackStore.isAllowedPackUrl("https://objects.githubusercontent.com/some/file.apk"))
        assertFalse(PackStore.isAllowedPackUrl("http://github.com/JD011089/spine-launcher/pack.apk"))
        assertFalse(PackStore.isAllowedPackUrl("https://evil.example.com/pack.apk"))
        assertFalse(PackStore.isAllowedPackUrl("not-a-url"))
    }

    @Test
    fun parsePackCatalogJson_parsesValidAndSkipsUntrustedOrInvalidEntries() {
        val validSha = "b46014bedd99bf18466ee4b1f8c93c6d05838ba2db5e4278a4e2a81082c6d770"
        val json = """
            {
              "schemaVersion": 1,
              "packs": [
                {
                  "id": "spine-glass",
                  "name": "Spine Glassmorphic",
                  "packageName": "com.spinelauncher.pack.glass",
                  "versionCode": 6,
                  "versionName": "6.0",
                  "author": "Spine Studio",
                  "description": "49 glass icons",
                  "iconCount": 49,
                  "sizeBytes": 2482620,
                  "sha256": "$validSha",
                  "downloadUrl": "https://github.com/JD011089/spine-launcher/releases/download/packs-v1/Spine_Glassmorphic_v6.apk",
                  "previewUrl": "https://raw.githubusercontent.com/JD011089/spine-launcher/main/pack-store/previews/spine-glass.webp",
                  "accentHex": "#5EEAD4",
                  "tags": ["3D Glass", "Official"]
                },
                {
                  "id": "bad-host",
                  "name": "Untrusted",
                  "packageName": "com.evil.pack",
                  "versionCode": 1,
                  "versionName": "1.0",
                  "sha256": "$validSha",
                  "downloadUrl": "https://example.com/evil.apk"
                },
                {
                  "id": "bad-sha",
                  "name": "Bad Sha",
                  "packageName": "com.spinelauncher.pack.bad",
                  "versionCode": 1,
                  "versionName": "1.0",
                  "sha256": "12345",
                  "downloadUrl": "https://github.com/JD011089/spine-launcher/releases/download/packs-v1/bad.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = PackStore.parsePackCatalogJson(json)
        assertEquals(1, parsed.size)
        val pack = parsed.first()
        assertEquals("spine-glass", pack.id)
        assertEquals(6L, pack.versionCode)
        assertEquals(49, pack.iconCount)
        assertEquals(listOf("3D Glass", "Official"), pack.tags)
    }

    @Test
    fun resolveInstallStatus_handlesAllLifecycleStates() {
        assertTrue(PackStore.bundledFallbackPacks.size >= 2)
        val pack = PackStore.bundledFallbackPacks.first { it.id == "spine-glass" }
        assertEquals(
            PackInstallStatus.NOT_INSTALLED,
            PackStore.resolveInstallStatus(pack, emptyMap(), null)
        )
        assertEquals(
            PackInstallStatus.UPDATE_AVAILABLE,
            PackStore.resolveInstallStatus(pack, mapOf(pack.packageName to 5L), pack.packageName)
        )
        assertEquals(
            PackInstallStatus.INSTALLED,
            PackStore.resolveInstallStatus(pack, mapOf(pack.packageName to pack.versionCode), null)
        )
        assertEquals(
            PackInstallStatus.ACTIVE,
            PackStore.resolveInstallStatus(pack, mapOf(pack.packageName to pack.versionCode), pack.packageName)
        )
    }

    @Test
    fun validPackArchive_requiresMatchingPackageAndMinimumVersion() {
        assertTrue(PackStore.validPackArchive("com.spinelauncher.pack.glass", 6L, "com.spinelauncher.pack.glass", 6L))
        assertTrue(PackStore.validPackArchive("com.spinelauncher.pack.glass", 6L, "com.spinelauncher.pack.glass", 7L))
        assertFalse(PackStore.validPackArchive("com.spinelauncher.pack.glass", 6L, "com.other.pack", 6L))
        assertFalse(PackStore.validPackArchive("com.spinelauncher.pack.glass", 6L, "com.spinelauncher.pack.glass", 5L))
        assertFalse(PackStore.validPackArchive("com.spinelauncher.pack.glass", 6L, null, 6L))
    }
}
