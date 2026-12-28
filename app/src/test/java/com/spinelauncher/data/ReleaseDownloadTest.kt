package com.spinelauncher.data

import org.junit.Assert.*
import org.junit.Test
import java.net.URL

class ReleaseDownloadTest {
    private val release = GitHubReleaseInfo("v2.5.7", "2.5.7", "", "", "",
        "https://github.com/JD011089/spine-launcher/releases/download/v2.5.7/Spine-v2.5.7.apk", "", 4000000L)

    @Test fun acceptsOnlyOfficialVersionedAssets() {
        assertTrue(release.isOfficialAsset())
        assertFalse(release.copy(apkDownloadUrl = null).isOfficialAsset())
        assertFalse(release.copy(tagName = "v2.5.8").isOfficialAsset())
        assertFalse(release.copy(apkSize = MAX_APK_BYTES + 1).isOfficialAsset())
        assertFalse(release.copy(apkDownloadUrl = release.apkDownloadUrl + ".zip").isOfficialAsset())
    }

    @Test fun staysOnTrustedHttpsHosts() {
        assertTrue(allowedDownload(URL("https://release-assets.githubusercontent.com/file")))
        assertFalse(allowedDownload(URL("http://github.com/file")))
        assertFalse(allowedDownload(URL("https://github.com.example.com/file")))
        assertFalse(allowedDownload(URL("https://github.com@invalid.example/file")))
        assertFalse(allowedDownload(URL("https://github.com:8080/file")))
    }

    private fun matches(pkg: String = "com.spinelauncher", code: Long = 35,
                        keys: Set<String> = setOf("production"), version: String = "2.5.7") =
        validUpdate("com.spinelauncher", 34, setOf("production"), pkg, code, keys, version, "2.5.7")

    @Test fun acceptsMatchingUpgrade() = assertTrue(matches())

    @Test fun blocksWrongSignerPackageAndDowngrade() {
        assertFalse(matches(keys = setOf("debug")))
        assertFalse(matches(keys = emptySet()))
        assertFalse(matches(pkg = "com.spinelauncher.debug"))
        assertFalse(matches(code = 34))
        assertFalse(matches(code = 33))
        assertFalse(matches(version = "2.5.6"))
    }
}
