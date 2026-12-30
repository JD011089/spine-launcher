package com.spinelauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class NowPlayingPositionResolverTest {

    private fun baseTrack(
        title: String = "Midnight City",
        artist: String = "M83",
        isPlaying: Boolean = true,
        posMs: Long = 0L,
        updateElapsedMs: Long = 10_000L,
        durationMs: Long = 240_000L
    ) = NowPlayingInfo(
        title = title,
        artist = artist,
        packageName = "com.spotify.music",
        isPlaying = isPlaying,
        durationMs = durationMs,
        positionMs = posMs,
        playbackSpeed = if (isPlaying) 1f else 0f,
        positionUpdateElapsedMs = updateElapsedMs
    )

    @Test
    fun repeatedZeroPositionWhilePlayingDoesNotResetClock() {
        val prev = baseTrack(posMs = 0L, updateElapsedMs = 10_000L)
        // Player re-emits position=0 with a fresh timestamp 2.5s later
        val resolved = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = prev.title,
            artist = prev.artist,
            isPlaying = true,
            rawPositionMs = 0L,
            rawUpdateTimeMs = 12_500L,
            durationMs = prev.durationMs,
            playbackSpeed = 1f,
            nowElapsedMs = 12_500L
        )
        assertEquals(0L, resolved.positionMs)
        assertEquals(10_000L, resolved.positionUpdateElapsedMs)
    }

    @Test
    fun playbackPositionUnknownDoesNotResetClock() {
        val prev = baseTrack(posMs = 15_000L, updateElapsedMs = 20_000L)
        val resolved = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = prev.title,
            artist = prev.artist,
            isPlaying = true,
            rawPositionMs = -1L,
            rawUpdateTimeMs = 23_000L,
            durationMs = prev.durationMs,
            playbackSpeed = 1f,
            nowElapsedMs = 23_000L
        )
        assertEquals(15_000L, resolved.positionMs)
        assertEquals(20_000L, resolved.positionUpdateElapsedMs)
    }

    @Test
    fun frozenPositionWithBumpedTimestampDoesNotRewindClock() {
        val prev = baseTrack(posMs = 30_000L, updateElapsedMs = 50_000L)
        // OEM bridge bumps updateTime by 2.2s while leaving position at 30_000L
        val resolved = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = prev.title,
            artist = prev.artist,
            isPlaying = true,
            rawPositionMs = 30_000L,
            rawUpdateTimeMs = 52_200L,
            durationMs = prev.durationMs,
            playbackSpeed = 1f,
            nowElapsedMs = 52_200L
        )
        assertEquals(30_000L, resolved.positionMs)
        assertEquals(50_000L, resolved.positionUpdateElapsedMs)
    }

    @Test
    fun genuineSeekForwardOrBackwardIsAccepted() {
        val prev = baseTrack(posMs = 30_000L, updateElapsedMs = 50_000L)
        val resolved = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = prev.title,
            artist = prev.artist,
            isPlaying = true,
            rawPositionMs = 95_000L,
            rawUpdateTimeMs = 55_000L,
            durationMs = prev.durationMs,
            playbackSpeed = 1f,
            nowElapsedMs = 55_000L
        )
        assertEquals(95_000L, resolved.positionMs)
        assertEquals(55_000L, resolved.positionUpdateElapsedMs)
    }

    @Test
    fun trackChangeAlwaysResetsToIncomingPosition() {
        val prev = baseTrack(title = "Track A", posMs = 60_000L, updateElapsedMs = 50_000L)
        val resolved = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = "Track B",
            artist = prev.artist,
            isPlaying = true,
            rawPositionMs = 0L,
            rawUpdateTimeMs = 60_000L,
            durationMs = 180_000L,
            playbackSpeed = 1f,
            nowElapsedMs = 60_000L
        )
        assertEquals(0L, resolved.positionMs)
        assertEquals(60_000L, resolved.positionUpdateElapsedMs)
    }

    @Test
    fun pauseWithUnknownPositionFreezesElapsedTime() {
        val prev = baseTrack(posMs = 0L, updateElapsedMs = 10_000L, isPlaying = true)
        val paused = NowPlayingPositionResolver.resolve(
            previous = prev,
            packageName = prev.packageName,
            title = prev.title,
            artist = prev.artist,
            isPlaying = false,
            rawPositionMs = 0L,
            rawUpdateTimeMs = 24_000L,
            durationMs = prev.durationMs,
            playbackSpeed = 0f,
            nowElapsedMs = 24_000L
        )
        assertEquals(14_000L, paused.positionMs)
        assertEquals(24_000L, paused.positionUpdateElapsedMs)
    }
}
