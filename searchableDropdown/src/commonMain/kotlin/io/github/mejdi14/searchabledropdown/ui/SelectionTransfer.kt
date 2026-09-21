package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val IRIS_OVERSCAN = 1.05f

private class IrisShape(private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = hypot(size.width / 2f, size.height / 2f) * IRIS_OVERSCAN * progress
        return Outline.Generic(Path().apply { addOval(Rect(center = size.center, radius = radius)) })
    }
}

private fun Modifier.irisClip(progress: () -> Float): Modifier = graphicsLayer {
    val value = progress()
    clip = value < 1f
    shape = IrisShape(value)
}

internal val <T : Any> MultipleItemContentConfig<T>.selectionAnimation: SelectionAnimation
    get() = when (this) {
        is MultipleItemContentConfig.Custom -> options.selectionAnimation
        is MultipleItemContentConfig.Default -> options.selectionAnimation
    }

internal fun <T : Any> MultipleItemContentConfig<T>.itemOptions(): MultipleItemOptions = when (this) {
    is MultipleItemContentConfig.Custom -> options
    is MultipleItemContentConfig.Default -> options
}

internal val SelectionAnimation.CircularTransfer.rowMillis: Int
    get() = irisMillis + collapseMillis

@Composable
internal fun TransferRow(
    selected: Boolean,
    animation: SelectionAnimation.CircularTransfer,
    content: @Composable () -> Unit,
) {
    val iris = remember { Animatable(if (selected) 0f else 1f) }
    val collapse = remember { Animatable(if (selected) 0f else 1f) }

    LaunchedEffect(selected) {
        if (selected) {
            iris.animateTo(0f, tween(animation.irisMillis, easing = FastOutSlowInEasing))
            collapse.animateTo(0f, tween(animation.collapseMillis, easing = FastOutSlowInEasing))
        } else {
            collapse.animateTo(1f, tween(animation.collapseMillis, easing = FastOutSlowInEasing))
            iris.animateTo(1f, tween(animation.irisMillis, easing = FastOutSlowInEasing))
        }
    }

    Column(
        Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * collapse.value).roundToInt()
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .irisClip { iris.value }
    ) {
        content()
    }
}

@Composable
internal fun RevealChip(
    animation: SelectionAnimation.CircularTransfer,
    alreadyRevealed: Boolean,
    delayMillis: Int,
    onRevealed: () -> Unit,
    content: @Composable () -> Unit,
) {
    val reveal = remember { Animatable(if (alreadyRevealed) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (alreadyRevealed) return@LaunchedEffect
        delay(delayMillis.toLong())
        reveal.animateTo(1f, tween(animation.chipRevealMillis, easing = FastOutSlowInEasing))
        onRevealed()
    }

    Box(
        Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val widthFactor = (reveal.value * 2f).coerceAtMost(1f)
                val width = (placeable.width * widthFactor).roundToInt()
                layout(width, placeable.height) { placeable.place(0, 0) }
            }
            .irisClip { reveal.value }
    ) {
        content()
    }
}
