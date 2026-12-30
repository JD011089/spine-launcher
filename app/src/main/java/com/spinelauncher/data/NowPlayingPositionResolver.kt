package com.spinelauncher.data

data class ResolvedPlaybackPosition(
    val positionMs: Long,
    val positionUpdateElapsedMs: Long
)

/**
 * Stabilizes MediaSession playback position updates across Android OEMs and media apps.
 *
 * Some players and OEM media bridges (e.g. OnePlus/OxygenOS, streaming/radio apps, or periodic
 * metadata/state broadcasts) re-emit `PlaybackState` every 1–3 seconds with `PLAYBACK_POSITION_UNKNOWN`
 * (`-1`), `0`, a frozen snapshot position, or a missing/wall-clock `lastPositionUpdateTime`.
 * Blindly overwriting `positionMs` and `positionUpdateElapsedMs` causes the Living Ambient Pill
 * and Music Halo to tick `0:01 -> 0:02` and repeatedly reset to `0:00`.
 */
object NowPlayingPositionResolver {

    fun resolve(
        previous: NowPlayingInfo?,
        packageName: String,
        title: String,
        artist: String,
        isPlaying: Boolean,
        rawPositionMs: Long,
        rawUpdateTimeMs: Long,
        durationMs: Long,
        playbackSpeed: Float,
        nowElapsedMs: Long
    ): ResolvedPlaybackPosition {
        val hasValidUpdateTime = rawUpdateTimeMs > 0L &&
            rawUpdateTimeMs <= nowElapsedMs + 5_000L &&
            (nowElapsedMs - rawUpdateTimeMs) < 86_400_000L
        val sanitizedUpdateElapsedMs = if (hasValidUpdateTime) rawUpdateTimeMs else nowElapsedMs

        fun clamp(ms: Long): Long {
            val nonNeg = ms.coerceAtLeast(0L)
            return if (durationMs > 0L) nonNeg.coerceAtMost(durationMs) else nonNeg
        }

        val sameTrack = previous != null &&
            previous.packageName == packageName &&
            previous.title == title &&
            previous.artist == artist

        if (!sameTrack) {
            return ResolvedPlaybackPosition(
                positionMs = clamp(rawPositionMs),
                positionUpdateElapsedMs = sanitizedUpdateElapsedMs
            )
        }

        val prev = previous!!
        val prevSpeed = if (prev.isPlaying && prev.playbackSpeed <= 0.01f) 1f else prev.playbackSpeed.coerceAtLeast(0f)
        val prevDelta = if (prev.isPlaying && prev.positionUpdateElapsedMs > 0L) {
            ((nowElapsedMs - prev.positionUpdateElapsedMs).coerceAtLeast(0L) * prevSpeed).toLong()
        } else {
            0L
        }
        val prevLivePos = clamp(prev.positionMs + prevDelta)

        // Continuously playing the same track
        if (prev.isPlaying && isPlaying) {
            // 1. Player emitted PLAYBACK_POSITION_UNKNOWN (-1)
            if (rawPositionMs < 0L) {
                return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
            }
            // 2. Player keeps emitting 0ms while track is already advancing (never reported >0 or early handshake)
            if (rawPositionMs == 0L && (prev.positionMs == 0L && prevLivePos > 0L || prevLivePos in 1L..5_000L)) {
                return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
            }
            // 3. Player re-emitted the exact same snapshot position without a valid update timestamp
            if (rawPositionMs == prev.positionMs && !hasValidUpdateTime) {
                return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
            }
            // 4. Player bumped lastPositionUpdateTime without advancing its frozen position snapshot
            if (rawPositionMs == prev.positionMs &&
                hasValidUpdateTime &&
                sanitizedUpdateElapsedMs > prev.positionUpdateElapsedMs &&
                (prevLivePos - rawPositionMs) in 1L..8_000L
            ) {
                return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
            }
            // 5. Avoid small backward jitter (<= 2s) from asynchronous callback latency
            val effectiveSpeed = if (playbackSpeed <= 0.01f) 1f else playbackSpeed
            val incomingDelta = ((nowElapsedMs - sanitizedUpdateElapsedMs).coerceAtLeast(0L) * effectiveSpeed).toLong()
            val incomingLivePos = clamp(rawPositionMs + incomingDelta)
            if (prevLivePos > incomingLivePos && (prevLivePos - incomingLivePos) <= 2_000L) {
                return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
            }
            return ResolvedPlaybackPosition(clamp(rawPositionMs), sanitizedUpdateElapsedMs)
        }

        // Transitioning from playing -> paused
        if (prev.isPlaying && !isPlaying) {
            if (rawPositionMs <= 0L && prevLivePos > 0L) {
                return ResolvedPlaybackPosition(prevLivePos, nowElapsedMs)
            }
            return ResolvedPlaybackPosition(clamp(rawPositionMs), sanitizedUpdateElapsedMs)
        }

        // Transitioning from paused -> playing
        if (!prev.isPlaying && isPlaying) {
            if (rawPositionMs <= 0L && prev.positionMs > 0L) {
                return ResolvedPlaybackPosition(prev.positionMs, nowElapsedMs)
            }
            return ResolvedPlaybackPosition(clamp(rawPositionMs), sanitizedUpdateElapsedMs)
        }

        // Still paused
        if (rawPositionMs <= 0L && prev.positionMs > 0L) {
            return ResolvedPlaybackPosition(prev.positionMs, prev.positionUpdateElapsedMs)
        }
        return ResolvedPlaybackPosition(clamp(rawPositionMs), sanitizedUpdateElapsedMs)
    }
}
