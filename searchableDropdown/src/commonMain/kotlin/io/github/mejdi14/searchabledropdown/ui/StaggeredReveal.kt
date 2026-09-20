package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import io.github.mejdi14.searchabledropdown.data.PopupAnimation

internal const val MAX_STAGGERED_ITEMS = 6

private const val STAGGERED_EXIT_SPEED_UP = 0.7f

private val OvershootEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

internal val LocalPopupTransition = compositionLocalOf<Transition<EnterExitState>?> { null }

@Composable
internal fun rememberStaggeredProgress(
    animation: PopupAnimation.Staggered?,
    index: Int,
    lastIndex: Int,
): State<Float>? {
    val transition = LocalPopupTransition.current
    if (animation == null || transition == null) return null
    val cappedLast = lastIndex.coerceAtMost(MAX_STAGGERED_ITEMS - 1)
    val enterIndex = index.coerceAtMost(cappedLast)
    val exitIndex = cappedLast - enterIndex
    return transition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(
                    durationMillis = animation.itemDurationMillis,
                    delayMillis = enterIndex * animation.stepMillis,
                    easing = if (animation is PopupAnimation.Cascade) OvershootEasing else FastOutSlowInEasing,
                )
            } else {
                tween(
                    durationMillis = (animation.itemDurationMillis * STAGGERED_EXIT_SPEED_UP).toInt(),
                    delayMillis = exitIndex * animation.stepMillis,
                    easing = FastOutSlowInEasing,
                )
            }
        },
        label = "staggeredItem",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
}

internal fun Modifier.staggeredReveal(
    animation: PopupAnimation.Staggered?,
    progress: State<Float>?,
): Modifier {
    if (animation == null || progress == null) return this
    return graphicsLayer {
        val p = progress.value
        val remaining = 1f - p
        alpha = p.coerceIn(0f, 1f)
        when (animation) {
            is PopupAnimation.Stairs -> translationX = -remaining * animation.offset.toPx()
            is PopupAnimation.Cascade -> translationY = -remaining * animation.offset.toPx()
            is PopupAnimation.Flip -> {
                rotationX = -remaining * 90f
                cameraDistance = 12f * density
                transformOrigin = TransformOrigin(0.5f, 0f)
            }
        }
    }
}
