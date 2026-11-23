package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import kotlin.math.hypot
import kotlin.math.max

private const val EXIT_SPEED_UP = 0.75f

private const val STAGGERED_CARD_FADE = 180

private const val STAGGERED_ITEMS_EXIT_SPEED = 0.7f

private fun exitDuration(durationMillis: Int): Int = (durationMillis * EXIT_SPEED_UP).toInt()

internal fun PopupAnimation.enterTransition(
    openAbove: Boolean,
    density: Density,
    itemCount: Int,
): EnterTransition =
    when (this) {
        PopupAnimation.None -> EnterTransition.None
        is PopupAnimation.Fade -> fadeIn(tween(durationMillis))
        is PopupAnimation.Slide -> {
            val offsetPx = with(density) { offset.roundToPx() }
            slideInVertically(tween(durationMillis)) { if (openAbove) offsetPx else -offsetPx } +
                    fadeIn(tween(durationMillis))
        }
        is PopupAnimation.Scale -> scaleIn(
            animationSpec = tween(durationMillis),
            initialScale = initialScale,
            transformOrigin = scaleOrigin(openAbove),
        ) + fadeIn(tween(durationMillis))
        is PopupAnimation.Expand -> expandVertically(
            animationSpec = tween(durationMillis),
            expandFrom = if (openAbove) Alignment.Bottom else Alignment.Top,
        ) + fadeIn(tween(durationMillis))
        is PopupAnimation.Unfold -> fadeIn(tween(durationMillis))
        is PopupAnimation.Circular -> EnterTransition.None
        is PopupAnimation.Pixels -> EnterTransition.None
        is PopupAnimation.Staggered -> fadeIn(tween(STAGGERED_CARD_FADE))
        is PopupAnimation.Custom -> enter
    }

internal fun PopupAnimation.exitTransition(
    openAbove: Boolean,
    density: Density,
    itemCount: Int,
): ExitTransition =
    when (this) {
        PopupAnimation.None -> ExitTransition.None
        is PopupAnimation.Fade -> fadeOut(tween(exitDuration(durationMillis)))
        is PopupAnimation.Slide -> {
            val offsetPx = with(density) { offset.roundToPx() }
            slideOutVertically(tween(exitDuration(durationMillis))) { if (openAbove) offsetPx else -offsetPx } +
                    fadeOut(tween(exitDuration(durationMillis)))
        }
        is PopupAnimation.Scale -> scaleOut(
            animationSpec = tween(exitDuration(durationMillis)),
            targetScale = initialScale,
            transformOrigin = scaleOrigin(openAbove),
        ) + fadeOut(tween(exitDuration(durationMillis)))
        is PopupAnimation.Expand -> shrinkVertically(
            animationSpec = tween(exitDuration(durationMillis)),
            shrinkTowards = if (openAbove) Alignment.Bottom else Alignment.Top,
        ) + fadeOut(tween(exitDuration(durationMillis)))
        is PopupAnimation.Unfold -> fadeOut(tween(exitDuration(durationMillis)))
        is PopupAnimation.Circular -> ExitTransition.None
        is PopupAnimation.Pixels -> ExitTransition.None
        is PopupAnimation.Staggered -> {
            val steps = itemCount.coerceIn(1, MAX_STAGGERED_ITEMS) - 1
            val itemsFinish = steps * stepMillis + (itemDurationMillis * STAGGERED_ITEMS_EXIT_SPEED).toInt()
            fadeOut(tween(STAGGERED_CARD_FADE, delayMillis = (itemsFinish - STAGGERED_CARD_FADE / 2).coerceAtLeast(0)))
        }
        is PopupAnimation.Custom -> exit
    }

internal fun scaleOrigin(openAbove: Boolean): TransformOrigin =
    TransformOrigin(0.5f, if (openAbove) 1f else 0f)

@Composable
internal fun AnimatedVisibilityScope.popupRevealModifier(
    animation: PopupAnimation,
    openAbove: Boolean,
    surface: Color,
    popupShape: Shape,
): Modifier {
    if (animation is PopupAnimation.Pixels) return pixelRevealModifier(animation, openAbove, surface, popupShape)
    val unfoldProgress = (animation as? PopupAnimation.Unfold)?.let { unfold ->
        transition.animateFloat(
            transitionSpec = { tween(unfold.durationMillis) },
            label = "popupUnfold",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    }
    val circularProgress = (animation as? PopupAnimation.Circular)?.let { circular ->
        transition.animateFloat(
            transitionSpec = { tween(circular.durationMillis, easing = FastOutSlowInEasing) },
            label = "popupCircular",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    }
    if (unfoldProgress == null && circularProgress == null) return Modifier
    return Modifier.graphicsLayer {
        if (unfoldProgress != null) {
            val direction = if (openAbove) -1f else 1f
            rotationX = (1f - unfoldProgress.value) * 90f * direction
            cameraDistance = 16f * density
            transformOrigin = scaleOrigin(openAbove)
        }
        if (circularProgress != null) {
            clip = true
            shape = CircularRevealShape(circularProgress.value, openAbove)
        }
    }
}

private class CircularRevealShape(
    private val progress: Float,
    private val openAbove: Boolean,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val origin = Offset(size.width * 0.9f, if (openAbove) size.height else 0f)
        val farthestX = max(origin.x, size.width - origin.x)
        val farthestY = max(origin.y, size.height - origin.y)
        val maxRadius = hypot(farthestX, farthestY)
        val path = Path().apply {
            addOval(Rect(center = origin, radius = maxRadius * progress))
        }
        return Outline.Generic(path)
    }
}
