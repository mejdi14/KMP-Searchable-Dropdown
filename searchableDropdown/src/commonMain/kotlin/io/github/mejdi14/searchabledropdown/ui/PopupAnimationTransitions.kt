package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Density
import io.github.mejdi14.searchabledropdown.data.PopupAnimation

private const val EXIT_SPEED_UP = 0.75f

private fun exitDuration(durationMillis: Int): Int = (durationMillis * EXIT_SPEED_UP).toInt()

internal fun PopupAnimation.enterTransition(openAbove: Boolean, density: Density): EnterTransition =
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
        is PopupAnimation.Custom -> enter
    }

internal fun PopupAnimation.exitTransition(openAbove: Boolean, density: Density): ExitTransition =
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
        is PopupAnimation.Custom -> exit
    }

internal fun scaleOrigin(openAbove: Boolean): TransformOrigin =
    TransformOrigin(0.5f, if (openAbove) 1f else 0f)
