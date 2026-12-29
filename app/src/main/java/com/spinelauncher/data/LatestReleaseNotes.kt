package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System & Updates so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.13"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "4 Flagship GPU-Shader Live Wallpapers",
            summary = "Choose Liquid Obsidian Silk, Volumetric Aurora, Iridescent Liquid Glass, or Solar Corona Eclipse under Settings → Theme & Wallpaper. Powered by native Android GPU shaders for seamless 60–120fps loops with automatic Day/Night colors and instant pause when apps open."
        ),
        Highlight(
            title = "Spine Brickcraft 3D Icon Pack & City Bundle",
            summary = "Open the Spine Icon Store to download Spine Brickcraft (85 playful 3D glossy toy-brick app icons) and tap Apply Bundle for matching Day Coastal Town & Night Neon City wallpapers plus a studded Crescent Island centerpiece."
        ),
        Highlight(
            title = "Update Notification Badge on Settings",
            summary = "Spine now checks GitHub every 6 hours and shows a clean green notification dot on your home screen Settings button (across all 5 layouts) and on System & Updates whenever a new version is ready."
        ),
        Highlight(
            title = "Cleaner Home Screen & New Quick Actions",
            summary = "Removed the bezel edge wheel to eliminate Android Back-gesture conflicts and promoted Do Not Disturb, Voice Note, and Screenshot directly into customizable Quick Actions — plus added a 1-tap Restricted Settings helper for Android 13+ Accessibility."
        )
    )
}
