package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import io.github.mejdi14.searchabledropdown.data.SubItemsConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class SubItemsLevel<T>(val path: List<Int>, val items: List<T>)

private data class HoveredRow(val depth: Int, val index: Int?)

private class PendingChange(val depth: Int, val opens: Boolean, val path: List<Int>, val job: Job)

internal class SubItemsState<T : Any>(
    private val currentConfig: State<SubItemsConfig<T>>,
    private val currentRootItems: State<List<T>>,
    private val scope: CoroutineScope,
) {
    var openPath by mutableStateOf<List<Int>>(emptyList())
        private set

    var highlightedPath by mutableStateOf<List<Int>?>(null)
        private set

    private var highlightedByKeyboard by mutableStateOf(false)

    private var hoveredRow: HoveredRow? = null
    private var pendingChange: PendingChange? = null
    private var lastPressWasMouse = false

    val levels: List<SubItemsLevel<T>> by derivedStateOf {
        buildList {
            add(SubItemsLevel(emptyList(), currentRootItems.value))
            for (depth in openPath.indices) {
                val parent = last().items.getOrNull(openPath[depth]) ?: break
                val children = childrenOf(parent)
                if (children.isEmpty()) break
                add(SubItemsLevel(openPath.take(depth + 1), children))
            }
        }
    }

    fun childrenOf(item: T): List<T> = currentConfig.value.subItems(item)

    fun isParent(item: T): Boolean = childrenOf(item).isNotEmpty()

    fun isEnabled(item: T): Boolean = currentConfig.value.itemEnabled(item)

    fun isOpen(depth: Int, index: Int): Boolean = openPath.getOrNull(depth) == index

    fun highlightedIndex(depth: Int): Int? =
        highlightedPath?.takeIf { it.size == depth + 1 }?.last() ?: openPath.getOrNull(depth)

    fun keyboardIndex(depth: Int): Int? =
        highlightedPath?.takeIf { highlightedByKeyboard && it.size == depth + 1 }?.last()

    fun closeAll() {
        cancelPendingChange()
        hoveredRow = null
        highlightedPath = null
        openPath = emptyList()
    }

    fun closeFrom(depth: Int) {
        if (openPath.size <= depth) return
        cancelPendingChange()
        changeOpenPath(openPath.take(depth))
    }

    fun moveByKeyboard(openPath: List<Int>, highlightedPath: List<Int>?) {
        cancelPendingChange()
        hoveredRow = null
        highlightedByKeyboard = true
        this.openPath = openPath
        this.highlightedPath = highlightedPath
    }

    fun onPointerPressed(isMouse: Boolean) {
        lastPressWasMouse = isMouse
    }

    fun onParentClicked(depth: Int, index: Int) {
        if (isOpen(depth, index) && !lastPressWasMouse) {
            collapse(depth)
        } else {
            expand(depth, index)
        }
    }

    fun expand(depth: Int, index: Int) {
        if (openPath.size < depth) return
        cancelPendingChange()
        if (!lastPressWasMouse) highlightedPath = null
        changeOpenPath(openPath.take(depth) + index)
    }

    fun collapse(depth: Int) {
        if (!lastPressWasMouse) highlightedPath = null
        closeFrom(depth)
    }

    fun onPointerMoved(depth: Int, index: Int?) {
        val row = HoveredRow(depth, index)
        if (row == hoveredRow || openPath.size < depth) return
        hoveredRow = row
        highlightedByKeyboard = false
        pendingChange?.let { if (it.opens || it.depth < depth) cancelPendingChange() }

        val item = index?.let { levels.getOrNull(depth)?.items?.getOrNull(it) }
        if (index == null || item == null) {
            highlightedPath = null
            return
        }
        val panelPath = openPath.take(depth)
        val rowPath = panelPath + index
        val enabled = isEnabled(item)
        highlightedPath = if (enabled) rowPath else null
        when {
            !enabled || !isParent(item) -> closeLater(depth, panelPath)
            isOpen(depth, index) -> closeLater(depth, rowPath)
            else -> schedule(depth, opens = true, currentConfig.value.openDelayMillis, rowPath)
        }
    }

    fun onPointerLeft(depth: Int) {
        if (hoveredRow?.depth != depth) return
        hoveredRow = null
        pendingChange?.let { if (it.opens && it.depth == depth) cancelPendingChange() }
        if (!highlightedByKeyboard && highlightedPath?.size == depth + 1) highlightedPath = null
    }

    private fun closeLater(depth: Int, path: List<Int>) {
        if (openPath == path) {
            cancelPendingChange()
            return
        }
        if (pendingChange?.path != path) {
            schedule(depth, opens = false, currentConfig.value.closeDelayMillis, path)
        }
    }

    private fun schedule(depth: Int, opens: Boolean, delayMillis: Int, path: List<Int>) {
        cancelPendingChange()
        val job = scope.launch {
            delay(delayMillis.toLong())
            pendingChange = null
            changeOpenPath(path)
        }
        pendingChange = PendingChange(depth, opens, path, job)
    }

    private fun cancelPendingChange() {
        pendingChange?.job?.cancel()
        pendingChange = null
    }

    private fun changeOpenPath(path: List<Int>) {
        openPath = path
        val highlighted = highlightedPath ?: return
        if (highlighted.dropLast(1) != path.take(highlighted.size - 1)) highlightedPath = null
    }
}

@Composable
internal fun <T : Any> rememberSubItemsState(
    config: SubItemsConfig<T>,
    rootItems: List<T>,
    query: String,
    expanded: Boolean,
): SubItemsState<T> {
    val currentConfig = rememberUpdatedState(config)
    val currentRootItems = rememberUpdatedState(rootItems)
    val scope = rememberCoroutineScope()
    return remember(rootItems.toList(), query, expanded) {
        SubItemsState(currentConfig, currentRootItems, scope)
    }
}
