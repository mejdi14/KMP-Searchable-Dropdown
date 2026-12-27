package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import io.github.mejdi14.searchabledropdown.ui.NO_HIGHLIGHT
import io.github.mejdi14.searchabledropdown.ui.nextReachableIndex

internal class SubItemsKeyboardNavigation<T : Any>(
    private val state: SubItemsState<T>,
    private val rootStartIndex: Int,
    private val isRtl: Boolean,
    private val isSelectable: (item: T, depth: Int) -> Boolean,
    private val onActivate: (T) -> Unit,
    private val onDismiss: () -> Unit,
) {
    fun onKeyEvent(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionDown -> moveOnKeyDown(event, step = 1)
        Key.DirectionUp -> moveOnKeyDown(event, step = -1)
        Key.DirectionRight -> if (isRtl) closeLevelOnKeyDown(event) else openOnKeyDown(event)
        Key.DirectionLeft -> if (isRtl) openOnKeyDown(event) else closeLevelOnKeyDown(event)
        Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> activateOnKeyUp(event)
        Key.Escape -> escapeOnKeyDown(event)
        else -> false
    }

    private fun moveOnKeyDown(event: KeyEvent, step: Int): Boolean {
        val depth = activeDepth()
        val items = itemsAt(depth)
        val isReachable = { item: T -> isReachable(item, depth) }
        if (items.none(isReachable)) return false
        if (event.type == KeyEventType.KeyDown) {
            val current = state.highlightedPath?.takeIf { it.size == depth + 1 }?.last()
                ?: if (depth == 0) rootStartIndex else NO_HIGHLIGHT
            nextReachableIndex(items, current, step, isReachable)?.let { index ->
                val panelPath = state.openPath.take(depth)
                state.moveByKeyboard(panelPath, panelPath + index)
            }
        }
        return true
    }

    private fun activeDepth(): Int {
        val deepest = state.levels.lastIndex
        val highlighted = state.highlightedPath ?: return deepest
        return if (state.openPath.take(highlighted.size) == highlighted) deepest else highlighted.lastIndex
    }

    private fun openOnKeyDown(event: KeyEvent): Boolean {
        val rowPath = state.highlightedPath ?: return false
        val item = highlightedItem()?.takeIf { isEnabledParent(it) } ?: return false
        if (event.type == KeyEventType.KeyDown) openPanel(rowPath, item)
        return true
    }

    private fun closeLevelOnKeyDown(event: KeyEvent): Boolean {
        val highlighted = state.highlightedPath ?: return false
        val openPath = state.openPath
        val isInsidePanel = highlighted.size == openPath.size + 1 && openPath.isNotEmpty()
        if (!isInsidePanel && highlighted != openPath) return false
        if (event.type == KeyEventType.KeyDown) closeLevel()
        return true
    }

    private fun activateOnKeyUp(event: KeyEvent): Boolean {
        val rowPath = state.highlightedPath ?: return false
        val item = highlightedItem()?.takeIf { isReachable(it, rowPath.lastIndex) } ?: return false
        if (event.type == KeyEventType.KeyUp) {
            if (state.isParent(item)) openPanel(rowPath, item) else onActivate(item)
        }
        return true
    }

    private fun escapeOnKeyDown(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        if (state.openPath.isEmpty()) onDismiss() else closeLevel()
        return true
    }

    private fun openPanel(parentPath: List<Int>, parent: T) {
        val firstChild = state.childrenOf(parent).indexOfFirst { isReachable(it, parentPath.size) }
        val highlighted = if (firstChild == NO_HIGHLIGHT) parentPath else parentPath + firstChild
        state.moveByKeyboard(parentPath, highlighted)
    }

    private fun closeLevel() {
        val parentPath = state.openPath
        state.moveByKeyboard(parentPath.dropLast(1), parentPath)
    }

    private fun highlightedItem(): T? =
        state.highlightedPath?.let { path -> itemsAt(path.lastIndex).getOrNull(path.last()) }

    private fun itemsAt(depth: Int): List<T> = state.levels.getOrNull(depth)?.items.orEmpty()

    private fun isEnabledParent(item: T): Boolean = state.isEnabled(item) && state.isParent(item)

    private fun isReachable(item: T, depth: Int): Boolean =
        state.isEnabled(item) && (state.isParent(item) || isSelectable(item, depth))
}
