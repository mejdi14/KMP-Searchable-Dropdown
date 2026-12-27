package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val WIDTH_PHASE_END = 0.55f
private const val HEIGHT_PHASE_START = 0.35f
private const val ROWS_START = 0.3f
private const val ROW_STEP = 0.07f
private const val ROW_DURATION = 0.35f
private const val MAX_STAGGERED_ROWS = 5

internal class SubItemsPanelContent<T : Any>(val path: List<Int>, items: List<T>) {
    val geometry = SubItemsPanelGeometry()
    val listState = LazyListState()
    var items by mutableStateOf(items)
    var measuredHeight by mutableStateOf<Int?>(null)
    var placement by mutableStateOf<SubItemsPlacement?>(null)

    init {
        geometry.listState = listState
    }
}

internal class SubItemsPanelMotion<T : Any> {
    var displayed by mutableStateOf<SubItemsPanelContent<T>?>(null)
        private set
    var outgoing by mutableStateOf<SubItemsPanelContent<T>?>(null)
        private set

    var containerSize = IntSize.Zero
    var containerOffset by mutableStateOf(IntOffset.Zero)

    private var glideStart by mutableStateOf<IntRect?>(null)
    private val glide = Animatable(1f)
    private val reveal = Animatable(0f)

    val isVisible: Boolean
        get() = glideStart != null || displayed?.placement?.isMeasured == true

    val restingBounds: IntRect?
        get() {
            val target = displayed?.placement?.bounds
            val start = glideStart
            return when {
                target == null -> start
                start == null -> target
                else -> target.union(start)
            }
        }

    val contentBounds: IntRect?
        get() {
            val target = displayed?.placement
            val start = glideStart ?: return target?.bounds
            if (target == null || !target.isMeasured) return start
            return lerp(start, target.bounds, FastOutSlowInEasing.transform(glide.value))
        }

    val visibleBounds: IntRect?
        get() {
            val bounds = contentBounds ?: return null
            val placement = displayed?.placement ?: return bounds
            if (!placement.isMeasured) return bounds
            val collapsed = placement.collapsedBounds
            val width = phase(reveal.value, 0f, WIDTH_PHASE_END)
            val height = phase(reveal.value, HEIGHT_PHASE_START, 1f)
            return IntRect(
                left = lerp(collapsed.left, bounds.left, width),
                top = lerp(collapsed.top, bounds.top, height),
                right = lerp(collapsed.right, bounds.right, width),
                bottom = lerp(collapsed.bottom, bounds.bottom, height),
            )
        }

    fun contentAlpha(content: SubItemsPanelContent<T>): Float = when {
        glideStart == null -> 1f
        content === displayed -> if (content.placement?.isMeasured == true) glide.value else 0f
        else -> 1f - glide.value
    }

    fun rowProgress(position: Int): Float {
        val start = ROWS_START + position.coerceIn(0, MAX_STAGGERED_ROWS) * ROW_STEP
        return phase(reveal.value, start, start + ROW_DURATION)
    }

    fun contentFor(level: SubItemsLevel<T>): SubItemsPanelContent<T> =
        displayed?.takeIf { it.path == level.path } ?: SubItemsPanelContent(level.path, level.items)

    suspend fun show(content: SubItemsPanelContent<T>, durationMillis: Int) {
        if (displayed !== content) {
            val currentBounds = visibleBounds.takeIf { isVisible }
            glideStart = currentBounds
            outgoing = displayed.takeIf { currentBounds != null }
            displayed = content
            glide.snapTo(if (currentBounds != null) 0f else 1f)
            reveal.snapTo(if (currentBounds != null) 1f else 0f)
        }
        snapshotFlow { content.placement?.isMeasured == true }.first { it }
        coroutineScope {
            launch { reveal.animateTo(1f, remaining(durationMillis, 1f - reveal.value)) }
            launch { glide.animateTo(1f, remaining(durationMillis, 1f - glide.value)) }
        }
        outgoing = null
        glideStart = null
    }

    suspend fun hide(durationMillis: Int) {
        if (displayed == null) return
        if (isVisible) reveal.animateTo(0f, remaining(durationMillis, reveal.value))
        displayed = null
        outgoing = null
        glideStart = null
        glide.snapTo(1f)
        reveal.snapTo(0f)
    }

    private fun remaining(durationMillis: Int, fraction: Float) =
        tween<Float>((durationMillis * fraction).roundToInt().coerceAtLeast(0), easing = LinearEasing)
}

private fun phase(progress: Float, start: Float, end: Float): Float =
    FastOutSlowInEasing.transform(((progress - start) / (end - start)).coerceIn(0f, 1f))

private fun lerp(start: IntRect, stop: IntRect, fraction: Float): IntRect = IntRect(
    left = lerp(start.left, stop.left, fraction),
    top = lerp(start.top, stop.top, fraction),
    right = lerp(start.right, stop.right, fraction),
    bottom = lerp(start.bottom, stop.bottom, fraction),
)

private fun IntRect.union(other: IntRect): IntRect = IntRect(
    left = minOf(left, other.left),
    top = minOf(top, other.top),
    right = maxOf(right, other.right),
    bottom = maxOf(bottom, other.bottom),
)
