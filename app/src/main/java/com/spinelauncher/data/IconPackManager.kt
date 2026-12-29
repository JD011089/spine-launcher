package com.spinelauncher.data

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.drawable.Drawable
import androidx.core.content.res.ResourcesCompat
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/**
 * Discovers installed Android icon packs (Whicons, Lines, Reev, Nothing, etc.)
 * and resolves component icons via their appfilter.xml mappings.
 */
class IconPackManager(private val context: Context) {

    private var loadedPackPackage: String? = null
    private var packResources: Resources? = null
    private var componentMap: Map<String, String> = emptyMap()
    private var packageFallbackMap: Map<String, String> = emptyMap()

    fun discoverInstalledIconPacks(): List<IconPackInfo> {
        val pm = context.packageManager
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.anddoes.launcher.THEME"
        )
        val seen = LinkedHashMap<String, IconPackInfo>()
        for (action in actions) {
            val resolved = runCatching { pm.queryIntentActivities(Intent(action), 0) }
                .getOrDefault(emptyList())
            for (info in resolved) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == context.packageName || seen.containsKey(pkg)) continue
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                seen[pkg] = IconPackInfo(packageName = pkg, label = label)
            }
        }
        return seen.values.sortedBy { it.label.lowercase() }
    }

    @Synchronized
    fun loadIconFromPack(
        packPackage: String,
        app: AppEntry,
        isDarkMode: Boolean = false
    ): Drawable? {
        if (loadedPackPackage != packPackage) {
            loadAppFilter(packPackage)
        }
        val res = packResources ?: return null
        val exactKey = "ComponentInfo{${app.packageName}/${app.activityName}}"
        val drawableName = componentMap[exactKey]
            ?: packageFallbackMap[app.packageName]
            ?: return null

        val resId = if (isDarkMode) {
            res.getIdentifier("${drawableName}_dark", "drawable", packPackage)
                .takeIf { it != 0 }
                ?: res.getIdentifier(drawableName, "drawable", packPackage)
        } else {
            res.getIdentifier(drawableName, "drawable", packPackage)
        }
        if (resId == 0) return null
        return runCatching { ResourcesCompat.getDrawable(res, resId, null) }.getOrNull()
    }

    @Synchronized
    fun clearLoadedPack() {
        loadedPackPackage = null
        packResources = null
        componentMap = emptyMap()
        packageFallbackMap = emptyMap()
    }

    private fun loadAppFilter(packPackage: String) {
        loadedPackPackage = packPackage
        componentMap = emptyMap()
        packageFallbackMap = emptyMap()

        val res = runCatching { context.packageManager.getResourcesForApplication(packPackage) }
            .getOrNull() ?: return
        packResources = res

        val compMap = HashMap<String, String>(512)
        val pkgMap = HashMap<String, String>(256)

        // 1. Try res/xml/appfilter.xml first
        val xmlResId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                res.getXml(xmlResId).use { parser ->
                    parseAppFilter(parser, compMap, pkgMap)
                }
            }
        }

        // 2. Fallback to assets/appfilter.xml
        if (compMap.isEmpty()) {
            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    val factory = XmlPullParserFactory.newInstance()
                    val parser = factory.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    parseAppFilter(parser, compMap, pkgMap)
                }
            }
        }

        componentMap = compMap
        packageFallbackMap = pkgMap
    }

    private fun parseAppFilter(
        parser: XmlPullParser,
        compMap: MutableMap<String, String>,
        pkgMap: MutableMap<String, String>
    ) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    compMap[component] = drawable
                    // Extract package name from ComponentInfo{pkg/activity}
                    val start = component.indexOf('{')
                    val slash = component.indexOf('/')
                    if (start >= 0 && slash > start + 1) {
                        val pkg = component.substring(start + 1, slash)
                        pkgMap.putIfAbsent(pkg, drawable)
                    }
                }
            }
            event = parser.next()
        }
    }
}
