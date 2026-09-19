package io.github.mejdi14.searchabledropdown.data

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

sealed class PopupAnimation {

    data object None : PopupAnimation()

    data class Fade(val durationMillis: Int = 180) : PopupAnimation()

    data class Slide(
        val offset: Dp = 16.dp,
        val durationMillis: Int = 240,
    ) : PopupAnimation()

    data class Scale(
        val initialScale: Float = 0.85f,
        val durationMillis: Int = 220,
    ) : PopupAnimation()

    data class Expand(val durationMillis: Int = 260) : PopupAnimation()

    data class Unfold(val durationMillis: Int = 320) : PopupAnimation()

    data class Custom(
        val enter: EnterTransition,
        val exit: ExitTransition,
    ) : PopupAnimation()
}
