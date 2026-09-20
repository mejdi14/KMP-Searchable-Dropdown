package io.github.mejdi14.searchabledropdown.data

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

sealed class PopupAnimation {

    data object None : PopupAnimation()

    data class Fade(val durationMillis: Int = 350) : PopupAnimation()

    data class Slide(
        val offset: Dp = 48.dp,
        val durationMillis: Int = 400,
    ) : PopupAnimation()

    data class Scale(
        val initialScale: Float = 0.5f,
        val durationMillis: Int = 380,
    ) : PopupAnimation()

    data class Expand(val durationMillis: Int = 450) : PopupAnimation()

    data class Unfold(val durationMillis: Int = 380) : PopupAnimation()

    data class Circular(val durationMillis: Int = 520) : PopupAnimation()

    sealed class Staggered : PopupAnimation() {
        abstract val stepMillis: Int
        abstract val itemDurationMillis: Int
    }

    data class Stairs(
        override val stepMillis: Int = 80,
        override val itemDurationMillis: Int = 320,
        val offset: Dp = 36.dp,
    ) : Staggered()

    data class Cascade(
        override val stepMillis: Int = 70,
        override val itemDurationMillis: Int = 450,
        val offset: Dp = 40.dp,
    ) : Staggered()

    data class Flip(
        override val stepMillis: Int = 70,
        override val itemDurationMillis: Int = 380,
    ) : Staggered()

    data class Custom(
        val enter: EnterTransition,
        val exit: ExitTransition,
    ) : PopupAnimation()
}
