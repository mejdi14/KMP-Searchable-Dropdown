package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.SubItemsConfig
import io.github.mejdi14.searchabledropdown.ui.scrollIntoView
import kotlinx.coroutines.flow.first

internal val SubItemsListPadding = 6.dp
internal val SubItemsHighlightInset = 8.dp

internal class SubItemsListContext<T : Any>(
    val state: SubItemsState<T>,
    val config: SubItemsConfig<T>,
    val depth: Int,
    val geometry: SubItemsPanelGeometry,
    val isInteractive: Boolean = true,
    val showGroupDividers: Boolean = true,
    val rowReveal: ((position: Int) -> Float)? = null,
)

@Composable
internal fun <T : Any> Modifier.subItemsList(
    context: SubItemsListContext<T>,
    items: List<T>,
    listState: LazyListState,
    defaultHighlightColor: Color,
): Modifier {
    val state = context.state
    val depth = context.depth
    val geometry = context.geometry
    val currentItems by rememberUpdatedState(items)

    if (context.isInteractive) {
        CloseWhenParentScrollsAway(state, depth, listState)
        val keyboardIndex = state.keyboardIndex(depth)
        LaunchedEffect(keyboardIndex, listState) {
            if (keyboardIndex == null) return@LaunchedEffect
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > keyboardIndex }
            listState.scrollIntoView(keyboardIndex)
        }
    }

    return this
        .onPlaced { geometry.list = it }
        .slidingHighlight(
            highlightedIndex = if (context.isInteractive) state.highlightedIndex(depth) else null,
            geometry = geometry,
            listState = listState,
            shape = context.config.highlightShape,
            colorOf = { index ->
                currentItems.getOrNull(index)?.let(context.config.highlightColor) ?: defaultHighlightColor
            },
        )
        .then(if (context.isInteractive) Modifier.trackPointer(state, depth, geometry) else Modifier)
}

@Composable
private fun <T : Any> CloseWhenParentScrollsAway(
    state: SubItemsState<T>,
    depth: Int,
    listState: LazyListState,
) {
    val openIndex = state.openPath.getOrNull(depth) ?: return
    LaunchedEffect(state, openIndex, listState) {
        snapshotFlow { listState.showsItem(openIndex) }.first { isShown -> !isShown }
        state.closeFrom(depth)
    }
}

private fun LazyListState.showsItem(index: Int): Boolean {
    val info = layoutInfo
    return info.visibleItemsInfo.any {
        it.index == index &&
            it.offset + it.size > info.viewportStartOffset &&
            it.offset < info.viewportEndOffset
    }
}

private fun <T : Any> Modifier.trackPointer(
    state: SubItemsState<T>,
    depth: Int,
    geometry: SubItemsPanelGeometry,
): Modifier = pointerInput(state, depth, geometry) {
    awaitPointerEventScope {
        var lastPosition: Offset? = null
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            when (event.type) {
                PointerEventType.Press -> state.onPointerPressed(isMouse = change.type == PointerType.Mouse)

                PointerEventType.Scroll -> lastPosition = null

                PointerEventType.Exit -> {
                    lastPosition = null
                    state.onPointerLeft(depth)
                }

                PointerEventType.Enter, PointerEventType.Move -> {
                    val isHovering = change.type != PointerType.Touch && !change.pressed
                    if (isHovering && change.position != lastPosition) {
                        lastPosition = change.position
                        state.onPointerMoved(depth, geometry.rowIndexAt(change.position.y))
                    }
                }
            }
        }
    }
}
