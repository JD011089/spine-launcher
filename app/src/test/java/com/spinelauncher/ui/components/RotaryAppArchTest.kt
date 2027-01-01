package com.spinelauncher.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RotaryAppArchTest {

    @Test
    fun snappedOffsetsProduceExactlySixFullOpacitySymmetricSlots() {
        for (offset in listOf(-12f, -3f, -1f, 0f, 1f, 5f, 12f, 17f)) {
            val placements = RotaryArchMath.computePlacements(poolSize = 18, offset = offset)
            assertEquals("Expected 6 slots at snapped offset=$offset", 6, placements.size)
            val sorted = placements.sortedBy { it.slotPos }
            sorted.forEachIndexed { idx, p ->
                assertEquals(idx.toFloat(), p.slotPos, 0.001f)
                assertEquals(1f, p.alpha, 0.001f)
                assertEquals(1f, p.scale, 0.001f)
            }
        }
    }

    @Test
    fun midRotationProducesSmoothHorizonEntryAndExitWithoutOverlap() {
        val placements = RotaryArchMath.computePlacements(poolSize = 12, offset = 0.4f)
        // Slot 0 is at -0.4 (exiting left), slots 1..5 at 0.6..4.6, slot 6 at 5.6 (entering right)
        assertEquals(7, placements.size)
        val sorted = placements.sortedBy { it.slotPos }
        assertTrue(sorted.first().slotPos < 0f && sorted.first().alpha in 0.1f..0.9f)
        assertTrue(sorted.last().slotPos > 5f && sorted.last().alpha in 0.1f..0.9f)
        // Adjacent slots are strictly 1.0 slot apart (perfectly even spacing, zero collision)
        for (i in 0 until sorted.lastIndex) {
            assertEquals(1f, sorted[i + 1].slotPos - sorted[i].slotPos, 0.001f)
        }
    }

    @Test
    fun smallPoolsStayStaticWithoutWrapping() {
        val placements = RotaryArchMath.computePlacements(poolSize = 4, offset = 2.5f)
        assertEquals(4, placements.size)
        placements.forEachIndexed { idx, p ->
            assertEquals(idx, p.poolIndex)
            assertEquals(idx.toFloat(), p.slotPos, 0.001f)
            assertEquals(1f, p.alpha, 0.001f)
        }
    }
}
