package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.MutableState
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

internal const val NO_HIGHLIGHT = -1

internal class KeyboardNavigation<T>(
    private val highlightedIndex: MutableState<Int>,
    private val items: List<T>,
    private val startIndex: Int,
    private val isReachable: (T) -> Boolean,
    private val onActivate: (T) -> Unit,
    private val onDismiss: () -> Unit,
) {
    fun onKeyEvent(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionDown -> moveOnKeyDown(event, step = 1)
        Key.DirectionUp -> moveOnKeyDown(event, step = -1)
        Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> activateOnKeyUp(event)
        Key.Escape -> dismissOnKeyDown(event)
        else -> false
    }

    private fun moveOnKeyDown(event: KeyEvent, step: Int): Boolean {
        if (items.none(isReachable)) return false
        if (event.type == KeyEventType.KeyDown) {
            val current = highlightedIndex.value.takeIf { it in items.indices } ?: startIndex
            nextReachableIndex(items, current, step, isReachable)?.let { highlightedIndex.value = it }
        }
        return true
    }

    private fun activateOnKeyUp(event: KeyEvent): Boolean {
        val item = items.getOrNull(highlightedIndex.value)?.takeIf(isReachable) ?: return false
        if (event.type == KeyEventType.KeyUp) onActivate(item)
        return true
    }

    private fun dismissOnKeyDown(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        onDismiss()
        return true
    }
}

internal fun <T> nextReachableIndex(
    items: List<T>,
    current: Int,
    step: Int,
    isReachable: (T) -> Boolean,
): Int? {
    var index = if (current == NO_HIGHLIGHT && step < 0) items.lastIndex else current + step
    while (index in items.indices) {
        if (isReachable(items[index])) return index
        index += step
    }
    return current.takeIf { it in items.indices && isReachable(items[it]) }
}

internal suspend fun LazyListState.scrollIntoView(index: Int) {
    val row = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
    if (row == null) {
        scrollToItem(index)
        return
    }
    val hiddenAbove = layoutInfo.viewportStartOffset - row.offset
    val hiddenBelow = row.offset + row.size - layoutInfo.viewportEndOffset
    when {
        hiddenAbove > 0 -> scrollBy(-hiddenAbove.toFloat())
        hiddenBelow > 0 -> scrollBy(hiddenBelow.toFloat())
    }
}
