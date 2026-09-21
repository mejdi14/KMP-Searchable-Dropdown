package io.github.mejdi14.searchabledropdown.data

sealed class SelectionAnimation {

    data object None : SelectionAnimation()

    data class CircularTransfer(
        val irisMillis: Int = 380,
        val collapseMillis: Int = 260,
        val chipRevealMillis: Int = 380,
    ) : SelectionAnimation()
}
