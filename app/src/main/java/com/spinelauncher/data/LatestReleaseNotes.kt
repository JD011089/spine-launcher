package com.spinelauncher.data

/**
 * Plain-English "What's New" highlights for the current Spine Launcher release,
 * shown right inside Settings -> System -> Updates, Backup & About so users immediately see what changed.
 * Replace these items with each new release to keep the changelog clean and focused.
 */
object LatestReleaseNotes {
    const val VERSION_LABEL = "v2.5.17"

    data class Highlight(
        val title: String,
        val summary: String
    )

    val highlights: List<Highlight> = listOf(
        Highlight(
            title = "T9 Muscle-Memory Pinning (Lock #1 Match to Any Code)",
            summary = "Dial any T9 code (like 225 for Calendar/Calculator or Calendario/Calculadora) and tap Pin on the top match — or long-press any runner-up in the carousel — to lock that app permanently into the #1 spot closest to your thumb, even when launch counts or unread alerts change."
        ),
        Highlight(
            title = "Spanish Accent Folding in T9 Search",
            summary = "Accented letters (á, é, í, ó, ú, ñ, ü, ç) now map seamlessly to their T9 keys so apps and contacts like Música, Teléfono, and Cámara match effortlessly."
        ),
        Highlight(
            title = "T9 Pins Manager & JSON Backup Support",
            summary = "View or remove saved T9 pins anytime under Settings → Look → T9 Menu & Search → T9 Muscle-Memory Pins, with automatic export and restore in spine_backup.json."
        )
    )
}
