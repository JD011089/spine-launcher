package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System -> Updates, Backup & About so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.16"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "One-Handed 4-Tab Settings Studio + 13 Focused Sub-Views",
            summary = "Completely redesigned Spine Settings with a thumb-reachable bottom tab bar (Look · Icons · Home · System), pinned instant search, inline Glass Material & 5-Shape chips, and 13 dedicated Liquid Crystal sub-views featuring live wallpaper, clock, icon, and badge previews plus a color-coded Permissions Health checklist."
        ),
        Highlight(
            title = "Full-Bleed 5-Shape Icons Across Every Layout",
            summary = "All 5 icon shapes (Circle, Squircle, Sculpted Leaf, Chamfered, Soft Hex) now fill edge-to-edge cleanly across every home layout without cramped circular glass halos around Original Color icons."
        ),
        Highlight(
            title = "Smart Non-Collision Nebula Console Arc Spacing",
            summary = "Dynamic trigonometric spacing guarantees clean breathing room between adjacent icons and screen edges in Nebula Console at every icon size — even at maximum size."
        ),
        Highlight(
            title = "Restored T9 Contacts Search & 1-Tap Direct Dial",
            summary = "Expanded T9 contact scanning up to 5,000 rows, added a 1-tap Enable Contacts banner right inside T9 when permission is off, and added a 1-tap Call / Text card whenever you dial any 3+ digit number."
        )
    )
}
