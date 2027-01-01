package com.spinelauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.AppEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure placement result for a single orb on a 6-slot Continuous Orbital Carousel.
 * [slotPos] in [0f, 5f] maps to the 6 primary visible slots; values in [-0.85f, 0f)
 * and (5f, 5.85f] represent orbs smoothly entering/exiting the left and right horizons.
 */
data class RotarySlotPlacement(
    val poolIndex: Int,
    val slotPos: Float,
    val alpha: Float,
    val scale: Float
)

object RotaryArchMath {
    const val VISIBLE_SLOTS = 6
    const val HORIZON_MARGIN = 0.85f

    /**
     * Wraps [value] cleanly into [0f, mod).
     */
    fun positiveMod(value: Float, mod: Int): Float {
        if (mod <= 0) return 0f
        val r = value % mod
        return if (r < 0f) r + mod else r
    }

    /**
     * Computes every visible orb's exact continuous [slotPos], [alpha], and [scale]
     * for a circular wheel of [poolSize] apps at continuous rotation [offset].
     *
     * Guarantees:
     * - When [offset] is an integer (snapped), exactly 6 orbs sit at slotPos = 0, 1, 2, 3, 4, 5
     *   with alpha = 1f and scale = 1f (100% symmetrical, zero overlap, zero edge ghosts).
     * - When [poolSize] <= 6, returns static centered slots 0 until poolSize with zero rotation.
     */
    fun computePlacements(
        poolSize: Int,
        offset: Float,
        visibleSlots: Int = VISIBLE_SLOTS
    ): List<RotarySlotPlacement> {
        if (poolSize <= 0) return emptyList()
        if (poolSize <= visibleSlots) {
            return List(poolSize) { idx ->
                RotarySlotPlacement(poolIndex = idx, slotPos = idx.toFloat(), alpha = 1f, scale = 1f)
            }
        }

        val maxSlot = (visibleSlots - 1).toFloat()
        val half = poolSize / 2f
        val base = positiveMod(offset, poolSize)
        val out = ArrayList<RotarySlotPlacement>(visibleSlots + 2)

        for (i in 0 until poolSize) {
            var rel = i - base
            if (rel > half) rel -= poolSize
            if (rel < -half) rel += poolSize

            // Keep slots whose circular distance falls inside the visible + horizon fade window
            if (rel >= -HORIZON_MARGIN && rel <= maxSlot + HORIZON_MARGIN) {
                val edgeDist = when {
                    rel < 0f -> -rel
                    rel > maxSlot -> rel - maxSlot
                    else -> 0f
                }
                val alpha = (1f - edgeDist / HORIZON_MARGIN).coerceIn(0f, 1f)
                if (alpha > 0.01f) {
                    val scale = (1f - edgeDist * 0.36f).coerceIn(0.64f, 1f)
                    out.add(
                        RotarySlotPlacement(
                            poolIndex = i,
                            slotPos = rel,
                            alpha = alpha,
                            scale = scale
                        )
                    )
                }
            }
        }
        return out
    }

    /**
     * Smoothly interpolates (or gently extrapolates at the horizons) a continuous [slotPos]
     * along an ordered list of resting slot coordinates [(x0, y0), (x1, y1), ...].
     * At integer [slotPos], returns the exact resting slot coordinate with zero error.
     */
    fun interpolateSlotPoint(points: List<Pair<Float, Float>>, slotPos: Float): Pair<Float, Float> {
        if (points.isEmpty()) return 0f to 0f
        if (points.size == 1) return points[0]
        val lastIdx = points.lastIndex
        return when {
            slotPos <= 0f -> {
                val (x0, y0) = points[0]
                val (x1, y1) = points[1]
                (x0 + (x1 - x0) * slotPos) to (y0 + (y1 - y0) * slotPos)
            }
            slotPos >= lastIdx.toFloat() -> {
                val (xPrev, yPrev) = points[lastIdx - 1]
                val (xLast, yLast) = points[lastIdx]
                val extra = slotPos - lastIdx
                (xLast + (xLast - xPrev) * extra) to (yLast + (yLast - yPrev) * extra)
            }
            else -> {
                val lo = slotPos.toInt().coerceIn(0, lastIdx - 1)
                val frac = slotPos - lo
                val (x0, y0) = points[lo]
                val (x1, y1) = points[lo + 1]
                (x0 + (x1 - x0) * frac) to (y0 + (y1 - y0) * frac)
            }
        }
    }
}

/**
 * Builds the continuous orbital wheel pool for arched layouts:
 * 1) Starts with the active deck's curated apps in exact order (so offset = 0 matches default 1:1).
 * 2) Appends unique non-hidden apps from other decks + frequent apps + remaining apps by launch count
 *    up to [maxApps] so every user can immediately spin into more apps.
 */
internal fun buildRotaryArchPool(
    state: LauncherUiState,
    enabled: Boolean,
    maxApps: Int = 18
): List<AppEntry> {
    if (!enabled) return state.activeDeckApps.take(RotaryArchMath.VISIBLE_SLOTS)
    val hidden = state.prefs.hiddenAppIds
    val seen = LinkedHashSet<String>()
    val result = ArrayList<AppEntry>(maxApps)

    fun addIfEligible(app: AppEntry) {
        if (result.size >= maxApps) return
        if (app.id in hidden) return
        if (seen.add(app.id)) result.add(app)
    }

    // 1. Active deck apps first (exact resting order at offset = 0)
    state.activeDeckApps.forEach(::addIfEligible)

    // 2. Other decks' curated apps in order
    val byId = state.allApps.associateBy { it.id }
    state.decks.forEachIndexed { idx, deck ->
        if (idx != state.activeDeckIndex) {
            deck.appIds.mapNotNull { byId[it] }.forEach(::addIfEligible)
        }
    }

    // 3. Frequent apps
    state.frequentApps.forEach(::addIfEligible)

    // 4. Fill remaining wheel slots by launch frequency, then alphabetical
    if (result.size < maxApps) {
        val counts = state.prefs.launchCounts
        state.allApps
            .sortedWith(compareByDescending<AppEntry> { counts[it.id] ?: 0 }.thenBy { it.label.lowercase() })
            .forEach(::addIfEligible)
    }

    return result
}

@Stable
internal class RotaryArchState(
    private val scope: CoroutineScope
) {
    val offsetAnim = Animatable(0f)
    var lastDetentSlot by mutableIntStateOf(0)

    val offset: Float get() = offsetAnim.value

    fun snapReset() {
        scope.launch {
            offsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            lastDetentSlot = 0
        }
    }

    fun dragBy(deltaSlots: Float, onDetent: () -> Unit) {
        scope.launch {
            val next = offsetAnim.value + deltaSlots
            offsetAnim.snapTo(next)
            val rounded = next.roundToInt()
            if (rounded != lastDetentSlot) {
                lastDetentSlot = rounded
                onDetent()
            }
        }
    }

    fun settleWithMomentum(lastDeltaSlots: Float) {
        scope.launch {
            val momentum = (lastDeltaSlots * 2.2f).coerceIn(-2.4f, 2.4f)
            val target = (offsetAnim.value + momentum).roundToInt().toFloat()
            offsetAnim.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            lastDetentSlot = target.roundToInt()
        }
    }
}

@Composable
internal fun rememberRotaryArchState(resetKey: Any?): RotaryArchState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) { RotaryArchState(scope) }
    LaunchedEffect(resetKey) {
        if (abs(state.offset) > 0.01f) {
            state.snapReset()
        }
    }
    return state
}

/**
 * Attaches smooth clockwise/counterclockwise rotary wheel drag physics to an arched icon container.
 * Dragging right spins the wheel clockwise (icons move right along the top curve);
 * dragging left spins counterclockwise (icons move left along the top curve).
 */
@Composable
internal fun Modifier.rotaryArchDrag(
    rotaryState: RotaryArchState,
    enabled: Boolean,
    poolSize: Int,
    pxPerSlot: Float = 132f
): Modifier {
    if (!enabled || poolSize <= RotaryArchMath.VISIBLE_SLOTS) return this
    val view = LocalView.current
    return this.pointerInput(enabled, poolSize, pxPerSlot) {
        var lastDeltaSlots = 0f
        detectHorizontalDragGestures(
            onDragStart = { lastDeltaSlots = 0f },
            onDragEnd = { rotaryState.settleWithMomentum(lastDeltaSlots) },
            onDragCancel = { rotaryState.settleWithMomentum(0f) },
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                val deltaSlots = -dragAmount / pxPerSlot.coerceAtLeast(60f)
                lastDeltaSlots = deltaSlots
                rotaryState.dragBy(deltaSlots) {
                    SpineHaptics.tick(view)
                }
            }
        )
    }
}
