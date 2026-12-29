package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.11"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "Built-In Spine Icon Store",
            summary = "Open Settings → Icons → Icon packs & Spine Store → Open Spine Icon Store to browse official Spine icon packs, see live previews, and download or update packs right inside the launcher with automatic SHA-256 and package verification."
        ),
        Highlight(
            title = "1-Tap Icon & Day/Night Wallpaper Bundles",
            summary = "Apply Spine Kintsugi (Porcelain & Obsidian Gold) or Spine Glassmorphic (3D Frosted Prism) as a complete bundle with matching Day & Night Studio Wallpapers that switch automatically with your theme."
        ),
        Highlight(
            title = "Automatic Day & Night Icon Switching + Full-Bleed Fill",
            summary = "Icon packs with Day and Night variants (like Spine Kintsugi v2) now switch automatically between Light and Dark mode, icon caches refresh instantly when packs update, and Original mode fills circular and custom orbs cleanly edge-to-edge."
        ),
        Highlight(
            title = "Bundle-Matched Centerpiece & Crescent Dock",
            summary = "Style the bottom dial centerpiece and Crescent Island dock to match your active Kintsugi Gold or Glassmorphic Prism bundle — or toggle 'Match centerpiece & dock to bundle' off anytime inside the Store to keep the regular glass look."
        )
    )
}
