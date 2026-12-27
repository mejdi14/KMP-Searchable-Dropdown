package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val HIGHLIGHT_SLIDE_MILLIS = 160
private const val HIGHLIGHT_FADE_MILLIS = 120

private class HighlightMotion {
    var index by mutableStateOf<Int?>(null)
        private set
    var drawnBounds: Rect? = null
    var drawnColor: Color = Color.Transparent

    private var startBounds: Rect? = null
    private var startColor: Color = Color.Transparent
    private val slide = Animatable(1f)
    private val fade = Animatable(0f)

    val alpha: Float get() = fade.value

    fun boundsTowards(target: Rect): Rect = startBounds?.let { lerp(it, target, slide.value) } ?: target

    fun colorTowards(target: Color): Color =
        if (startBounds == null) target else lerp(startColor, target, slide.value)

    suspend fun moveTo(newIndex: Int?) {
        if (newIndex == null) {
            fade.animateTo(0f, tween(HIGHLIGHT_FADE_MILLIS))
            index = null
            return
        }
        if (newIndex != index) {
            startBounds = drawnBounds.takeIf { index != null && fade.value > 0f }
            startColor = drawnColor
            index = newIndex
            slide.snapTo(if (startBounds == null) 1f else 0f)
        }
        coroutineScope {
            launch { fade.animateTo(1f, tween(HIGHLIGHT_FADE_MILLIS)) }
            launch { slide.animateTo(1f, tween(HIGHLIGHT_SLIDE_MILLIS, easing = FastOutSlowInEasing)) }
        }
    }
}

@Composable
internal fun Modifier.slidingHighlight(
    highlightedIndex: Int?,
    geometry: SubItemsPanelGeometry,
    listState: LazyListState,
    shape: Shape,
    colorOf: (Int) -> Color,
): Modifier {
    val motion = remember { HighlightMotion() }
    LaunchedEffect(highlightedIndex) { motion.moveTo(highlightedIndex) }
    return drawBehind {
        listState.layoutInfo
        val index = motion.index ?: return@drawBehind
        val row = geometry.rowBoundsInList(index) ?: return@drawBehind
        val bounds = motion.boundsTowards(row)
        val color = motion.colorTowards(colorOf(index))
        motion.drawnBounds = bounds
        motion.drawnColor = color

        val inset = SubItemsHighlightInset.toPx()
        val listPadding = SubItemsListPadding.toPx()
        val highlightSize = Size((size.width - inset * 2).coerceAtLeast(0f), bounds.height)
        clipRect(top = listPadding, bottom = size.height - listPadding) {
            translate(left = inset, top = bounds.top) {
                drawOutline(
                    outline = shape.createOutline(highlightSize, layoutDirection, this),
                    color = color,
                    alpha = motion.alpha,
                )
            }
        }
    }
}
