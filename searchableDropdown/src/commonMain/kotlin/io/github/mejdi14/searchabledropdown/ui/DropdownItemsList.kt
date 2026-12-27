package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.helper.uniqueKeys
import io.github.mejdi14.searchabledropdown.ui.item.CustomMultipleItemComposable
import io.github.mejdi14.searchabledropdown.ui.item.DefaultMultipleItemComposable
import io.github.mejdi14.searchabledropdown.ui.item.DefaultSingleItemComposable
import io.github.mejdi14.searchabledropdown.ui.item.RedirectedSelectionListener
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsGroupDivider
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsListContext
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsListPadding
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsRow
import io.github.mejdi14.searchabledropdown.ui.subitems.hasDividerBefore
import io.github.mejdi14.searchabledropdown.ui.subitems.subItemsList

private const val MAX_AUTO_SCROLL = 20f

private const val LIMIT_REACHED_ALPHA = 0.4f

private const val HIGHLIGHT_ALPHA = 0.1f

private fun draggedRowTint(background: Color): Color {
    val overlay = if (background.luminance() > 0.5f) Color.Black else Color.White
    return lerp(background, overlay, 0.10f)
}

@Composable
internal fun DropdownConfig<*>.highlightedRowColor(): Color =
    highlightedItemBackgroundColor ?: LocalContentColor.current.copy(alpha = HIGHLIGHT_ALPHA)

@Composable
internal fun <T : Any> DropdownItemsList(
    filteredItems: List<T>,
    selectedItem: MutableState<T?>,
    highlightedIndex: Int,
    onItemActivate: (T) -> Unit,
    itemContentConfig: ItemContentConfig<T>,
    dropdownConfig: DropdownConfig<T>,
    selection: MultipleSelection<T>,
    surfaceColor: Color,
    canReorder: Boolean = false,
    onMove: (from: Int, to: Int) -> Unit = { _, _ -> },
    subItems: SubItemsListContext<T>? = null,
) {
    val listState = rememberLazyListState()
    val currentSubItems by rememberUpdatedState(subItems)
    if (subItems != null) {
        SideEffect { subItems.geometry.listState = listState }
    }
    val currentItems by rememberUpdatedState(filteredItems)
    val currentListener by rememberUpdatedState(dropdownConfig.dropdownActionListener)

    val dragTint = dropdownConfig.dragTintColor ?: draggedRowTint(surfaceColor)

    val highlightColor = dropdownConfig.highlightedRowColor()
    LaunchedEffect(highlightedIndex) {
        if (highlightedIndex in filteredItems.indices) listState.scrollIntoView(highlightedIndex)
    }

    val draggingItem = remember { mutableStateOf<T?>(null) }
    val draggingIndex = remember { mutableStateOf(-1) }
    val pointerY = remember { mutableStateOf(0f) }
    val autoScrollSpeed = remember { mutableStateOf(0f) }

    val grabOffset = remember { mutableStateOf(0f) }

    val transferAnimation = (itemContentConfig as? MultipleItemContentConfig<T>)
        ?.selectionAnimation as? SelectionAnimation.CircularTransfer

    val itemKeys by remember(filteredItems, dropdownConfig.reorderKey) {
        derivedStateOf { uniqueKeys(filteredItems, dropdownConfig.reorderKey) }
    }
    val itemKey: ((Int, T) -> Any)? =
        if (canReorder || transferAnimation != null) { index, _ -> itemKeys[index] } else null

    fun resetDrag() {
        draggingItem.value = null
        draggingIndex.value = -1
        autoScrollSpeed.value = 0f
    }

    fun draggedRowCenter(): Float = pointerY.value - grabOffset.value

    suspend fun checkSwap() {
        val from = draggingIndex.value
        if (from < 0) return
        val visible = listState.layoutInfo.visibleItemsInfo
        val draggedSize = (visible.firstOrNull { it.index == from }?.size
            ?: visible.firstOrNull()?.size ?: return).toFloat()
        val center = draggedRowCenter()
        val draggedTop = center - draggedSize / 2f
        val draggedBottom = center + draggedSize / 2f

        fun overlapWith(c: LazyListItemInfo): Float =
            minOf(draggedBottom, (c.offset + c.size).toFloat()) - maxOf(draggedTop, c.offset.toFloat())

        val target = visible.filter { it.index != from }.maxByOrNull { overlapWith(it) } ?: return
        if (overlapWith(target) <= target.size / 2f) return

        val to = target.index

        val firstIndex = listState.firstVisibleItemIndex
        val firstOffset = listState.firstVisibleItemScrollOffset
        onMove(from, to)
        draggingIndex.value = to
        if (from == firstIndex || to == firstIndex) {
            listState.scrollToItem(firstIndex, firstOffset)
        }
    }

    fun updateAutoScrollSpeed() {
        if (draggingIndex.value < 0) {
            autoScrollSpeed.value = 0f
            return
        }
        val info = listState.layoutInfo
        val edge = (info.visibleItemsInfo.firstOrNull()?.size ?: 0).toFloat().coerceAtLeast(1f)
        val topZone = info.viewportStartOffset + edge
        val bottomZone = info.viewportEndOffset - edge
        val y = draggedRowCenter()
        autoScrollSpeed.value = when {
            y < topZone -> -((topZone - y) / edge).coerceIn(0f, 1f) * MAX_AUTO_SCROLL
            y > bottomZone -> ((y - bottomZone) / edge).coerceIn(0f, 1f) * MAX_AUTO_SCROLL
            else -> 0f
        }
    }

    LaunchedEffect(draggingItem.value) {
        if (draggingItem.value == null) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            checkSwap()
            val speed = autoScrollSpeed.value
            if (speed != 0f) {
                listState.scrollBy(speed)
            }
        }
    }

    val reorderModifier = if (canReorder) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)

                val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                val hit = listState.layoutInfo.visibleItemsInfo.firstOrNull {
                    longPress.position.y.toInt() in it.offset..(it.offset + it.size)
                } ?: return@awaitEachGesture

                val grabbedItem = currentItems.getOrNull(hit.index) ?: return@awaitEachGesture
                draggingIndex.value = hit.index
                draggingItem.value = grabbedItem
                currentSubItems?.state?.closeAll()
                currentListener.onDragStart(grabbedItem)
                pointerY.value = longPress.position.y

                grabOffset.value = longPress.position.y - (hit.offset + hit.size / 2f)

                var dragging = true
                while (dragging) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change != null && !change.changedToUpIgnoreConsumed()) {
                        pointerY.value += change.positionChange().y
                        updateAutoScrollSpeed()
                    } else {
                        dragging = false
                    }
                    event.changes.forEach { it.consume() }
                }
                resetDrag()
            }
        }
    } else {
        Modifier
    }

    val subItemsModifier =
        if (subItems != null) Modifier.subItemsList(subItems, filteredItems, listState, highlightColor) else Modifier
    val listPadding = if (subItems != null) Modifier.padding(vertical = SubItemsListPadding) else Modifier

    Box(Modifier.fillMaxWidth().then(subItemsModifier)) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth().then(listPadding).then(reorderModifier),
    ) {
        itemsIndexed(filteredItems, key = itemKey) { index, item ->
            val isSelected = item == selectedItem.value
            val isDragging = canReorder && item == draggingItem.value

            val clickModifier =
                if (subItems == null && dropdownConfig.withItemSelection && itemContentConfig is SingleItemContentConfig) {
                    Modifier.selectable(selected = isSelected) { onItemActivate(item) }
                } else {
                    Modifier
                }

            val staggered = dropdownConfig.popupAnimation as? PopupAnimation.Staggered
            val staggeredProgress = rememberStaggeredProgress(staggered, index, filteredItems.lastIndex)

            val rowContent: @Composable () -> Unit = {
                if (subItems?.hasDividerBefore(item, index) == true) {
                    SubItemsGroupDivider(dropdownConfig.horizontalPadding)
                }
                Box(
                    Modifier
                        .staggeredReveal(staggered, staggeredProgress)
                        .then(
                            if (canReorder && !isDragging)
                                Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                            else Modifier
                        )
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            if (isDragging) {

                                val info = listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { it.index == draggingIndex.value }
                                translationY =
                                    if (info != null)
                                        pointerY.value - (info.offset + info.size / 2f) - grabOffset.value
                                    else 0f
                                scaleX = 1.02f
                                scaleY = 1.02f
                            }
                        }
                        .fillMaxWidth()
                        .background(
                            when {
                                isDragging -> dragTint
                                isSelected && subItems == null -> dropdownConfig.selectedItemBackgroundColor
                                else -> Color.Transparent
                            }
                        )
                        .background(if (index == highlightedIndex) highlightColor else Color.Transparent)
                        .then(clickModifier)
                ) {

                    if (subItems != null) {
                        SubItemsRow(
                            item = item,
                            index = index,
                            context = subItems,
                            itemContentConfig = itemContentConfig,
                            dropdownConfig = dropdownConfig,
                            selection = selection,
                            selectedItem = selectedItem,
                            onItemActivate = onItemActivate,
                        )
                    } else {
                        Box(Modifier.padding(horizontal = dropdownConfig.horizontalPadding)) {
                            when (itemContentConfig) {
                                is SingleItemContentConfig ->
                                    SingleItemRow(item, selectedItem.value, itemContentConfig)

                                is MultipleItemContentConfig ->
                                    MultipleItemRow(item, itemContentConfig, selection)
                            }
                        }
                    }
                    if (isDragging && dropdownConfig.showDragIcon) {
                        Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)) {
                            dropdownConfig.dragIndicatorIcon()
                        }
                    }
                }
                if (index != filteredItems.lastIndex && dropdownConfig.itemSeparator.showSeparator) {
                    HorizontalDivider(dropdownConfig.itemSeparator)
                }
            }
            if (transferAnimation != null) {
                TransferRow(
                    selected = selection.isSelected(item),
                    animation = transferAnimation,
                    content = rowContent,
                )
            } else {
                rowContent()
            }
        }
    }
        if (dropdownConfig.showScrollIndicator) {
            VerticalScrollIndicator(
                listState = listState,
                color = dropdownConfig.scrollIndicatorColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            )
        }
    }
}

@Composable
internal fun VerticalScrollIndicator(
    listState: LazyListState,
    color: Color,
    modifier: Modifier,
) {
    val metrics by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItemsInfo
            if (total == 0 || visible.isEmpty()) return@derivedStateOf null
            val avg = visible.sumOf { it.size }.toFloat() / visible.size
            val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
            val content = avg * total
            if (viewport <= 0f || content <= viewport) return@derivedStateOf null
            val scrolled = listState.firstVisibleItemIndex * avg + listState.firstVisibleItemScrollOffset
            val heightFrac = (viewport / content).coerceIn(0.08f, 1f)
            val topFrac = (scrolled / content).coerceIn(0f, 1f - heightFrac)
            topFrac to heightFrac
        }
    }
    val bar = metrics ?: return
    val (topFrac, heightFrac) = bar
    Column(modifier = modifier.width(4.dp)) {
        Spacer(Modifier.weight(topFrac.coerceAtLeast(0.0001f)))
        Box(
            Modifier
                .weight(heightFrac)
                .fillMaxWidth()
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.weight((1f - topFrac - heightFrac).coerceAtLeast(0.0001f)))
    }
}

@Composable
internal fun <T : Any> SingleItemRow(
    item: T,
    selected: T?,
    config: SingleItemContentConfig<T>,
) {
    when (config) {
        is SingleItemContentConfig.Custom -> config.content(item, selected)
        is SingleItemContentConfig.Default -> DefaultSingleItemComposable(item, config.defaultItem)
    }
}

@Composable
internal fun <T : Any> MultipleItemRow(
    item: T,
    config: MultipleItemContentConfig<T>,
    selection: MultipleSelection<T>,
    isEnabled: Boolean = true,
    onParentClick: (() -> Unit)? = null,
) {
    val isParent = onParentClick != null
    val isLimitReached = !isParent && selection.isBlocked(item)
    Box(Modifier.alpha(if (isLimitReached) LIMIT_REACHED_ALPHA else 1f)) {
        when (config) {
            is MultipleItemContentConfig.Custom -> {
                val listener = if (isEnabled && !isParent) {
                    selection
                } else {
                    RedirectedSelectionListener(selection) { if (isEnabled) onParentClick?.invoke() }
                }
                val bodyContent = @Composable {
                    config.content(item, selection.isSelected(item), listener)
                }
                if (config.options.useDefaultSelector) {
                    CustomMultipleItemComposable(
                        item = item,
                        options = config.options,
                        selection = selection,
                        isEnabled = isEnabled,
                        isParent = isParent,
                        bodyContent = bodyContent,
                    )
                } else {
                    bodyContent()
                }
            }

            is MultipleItemContentConfig.Default -> DefaultMultipleItemComposable(
                item,
                config.defaultItemCustomization,
                config.options,
                selection,
                isEnabled = isEnabled,
                isParent = isParent,
            )
        }
    }
}
