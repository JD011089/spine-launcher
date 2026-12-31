package com.spinelauncher.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.spinelauncher.data.IconShapeStyle
import com.spinelauncher.data.RailSide
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke geometric icon shapes unique to Spine Launcher:
 * - CIRCLE: pure circular orb
 * - CHAMFERED: precision 45-degree beveled octagon
 * - SCULPTED_LEAF: asymmetric diagonal fin/leaf that mirrors with rail handedness
 * - SOFT_HEX: smoothly rounded vertical 6-sided gem hexagon
 * - SQUIRCLE: classic rounded square
 */
object SpineIconShapes {

    fun shapeFor(
        style: IconShapeStyle,
        railSide: RailSide,
        squircleCorner: Dp
    ): Shape = when (style) {
        IconShapeStyle.CIRCLE -> CircleShape
        IconShapeStyle.CHAMFERED -> ChamferedOctagonShape
        IconShapeStyle.SCULPTED_LEAF ->
            if (railSide == RailSide.RIGHT) SculptedLeafRightShape else SculptedLeafLeftShape
        IconShapeStyle.SOFT_HEX -> SoftHexagonShape
        IconShapeStyle.SQUIRCLE -> RoundedCornerShape(squircleCorner)
    }

    /**
     * Adaptive edge-to-edge bleed scale for Original Color / Icon Pack artwork so rounded-square
     * icons completely fill Circle, Leaf, Octagon, Hex, and Squircle masks with zero dark corner gaps.
     */
    fun fullBleedScaleFor(style: IconShapeStyle): Float = when (style) {
        IconShapeStyle.SQUIRCLE -> 1.03f
        IconShapeStyle.CHAMFERED -> 1.12f
        IconShapeStyle.SCULPTED_LEAF -> 1.14f
        IconShapeStyle.CIRCLE -> 1.16f
        IconShapeStyle.SOFT_HEX -> 1.16f
    }

    /** Precision 45-degree cut-corner octagon (machined watch bezel / keycap silhouette). */
    val ChamferedOctagonShape: Shape = GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val c = minOf(w, h) * 0.22f
        val r = c * 0.22f // subtle micro-softening at vertices so strokes render crisp

        moveTo(c + r, 0f)
        lineTo(w - c - r, 0f)
        quadraticTo(w - c, 0f, w - c + r * 0.7f, r * 0.7f)
        lineTo(w - r * 0.7f, c - r * 0.7f)
        quadraticTo(w, c, w, c + r)
        lineTo(w, h - c - r)
        quadraticTo(w, h - c, w - r * 0.7f, h - c + r * 0.7f)
        lineTo(w - c + r * 0.7f, h - r * 0.7f)
        quadraticTo(w - c, h, w - c - r, h)
        lineTo(c + r, h)
        quadraticTo(c, h, c - r * 0.7f, h - r * 0.7f)
        lineTo(r * 0.7f, h - c + r * 0.7f)
        quadraticTo(0f, h - c, 0f, h - c - r)
        lineTo(0f, c + r)
        quadraticTo(0f, c, r * 0.7f, c - r * 0.7f)
        lineTo(c - r * 0.7f, r * 0.7f)
        quadraticTo(c, 0f, c + r, 0f)
        close()
    }

    /** Asymmetric sculpted leaf/fin pointing diagonally toward the center canvas (Right rail). */
    val SculptedLeafRightShape: Shape = RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 5,
        bottomEndPercent = 50,
        bottomStartPercent = 5
    )

    /** Mirrored sculpted leaf/fin for Left rail handedness. */
    val SculptedLeafLeftShape: Shape = RoundedCornerShape(
        topStartPercent = 5,
        topEndPercent = 50,
        bottomEndPercent = 5,
        bottomStartPercent = 50
    )

    /** Smoothly rounded vertical 6-sided gem hexagon. */
    val SoftHexagonShape: Shape = GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.485f
        val ry = size.height * 0.495f

        val pts = Array(6) { i ->
            // Point-top vertical hexagon: -90°, -30°, 30°, 90°, 150°, 210°
            val angle = (-90.0 + i * 60.0) * PI / 180.0
            (cx + rx * cos(angle).toFloat()) to (cy + ry * sin(angle).toFloat())
        }

        val cornerRound = 0.24f
        for (i in 0 until 6) {
            val prev = pts[(i + 5) % 6]
            val curr = pts[i]
            val next = pts[(i + 1) % 6]

            val startX = curr.first + (prev.first - curr.first) * cornerRound
            val startY = curr.second + (prev.second - curr.second) * cornerRound
            val endX = curr.first + (next.first - curr.first) * cornerRound
            val endY = curr.second + (next.second - curr.second) * cornerRound

            if (i == 0) moveTo(startX, startY) else lineTo(startX, startY)
            quadraticTo(curr.first, curr.second, endX, endY)
        }
        close()
    }
}
