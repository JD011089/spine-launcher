package com.spinelauncher.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThumbArcGeometryTest {
    @Test fun shortcutColumnsClearTheDomeAndHalo() {
        for (width in 320..480) {
            val m = ThumbArcGeometry.computeMetrics(width.toFloat(), 48f)
            val tools = m.toolSidePaddingDp + 2 * (m.toolButtonSizeDp + 4f) + m.toolGapDp
            val gap = (width - m.domeDiameterDp) / 2 - tools
            assertTrue("Only $gap dp at $width dp", gap >= 18f)
        }
    }

    @Test fun navigationInsetMovesDockAndArcTogether() {
        val base = ThumbArcGeometry.computeMetrics(360f, 48f)
        val inset = ThumbArcGeometry.computeMetrics(360f, 48f, navBottomPadDp = 32f)
        assertEquals(base.domeBottomPadDp + 32f, inset.domeBottomPadDp, 0.01f)
        assertEquals(base.containerHeightDp + 32f, inset.containerHeightDp, 0.01f)
        assertEquals(base.slotOffsets, inset.slotOffsets)
    }
}
