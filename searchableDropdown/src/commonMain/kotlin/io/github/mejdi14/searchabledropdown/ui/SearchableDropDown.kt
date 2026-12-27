package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.PopupPlacement
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.search.SearchLocation
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.helper.defaultSearchProperties
import io.github.mejdi14.searchabledropdown.helper.filterOperation
import io.github.mejdi14.searchabledropdown.helper.uniqueKeys
import io.github.mejdi14.searchabledropdown.ui.item.DefaultHeaderChip
import io.github.mejdi14.searchabledropdown.ui.item.DefaultSingleItemComposable
import io.github.mejdi14.searchabledropdown.ui.search.SearchArea
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsKeyboardNavigation
import io.github.mejdi14.searchabledropdown.ui.subitems.rememberSubItemsState
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

private const val DISABLED_ALPHA = 0.5f

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T : Any> SearchableDropdown(
    items: List<T>,
    itemContentConfig: ItemContentConfig<T>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    searchSettings: SearchSettings<T> = SearchSettings(),
    dropdownConfig: DropdownConfig<T> = DropdownConfig(),
    selectedItem: MutableState<T?> = remember { mutableStateOf<T?>(null) },
    selectedItems: SnapshotStateList<T> = remember { mutableStateListOf<T>() },
    expanded: MutableState<Boolean> = remember { mutableStateOf(false) },
) {
    val actionListener by rememberUpdatedState(dropdownConfig.dropdownActionListener)
    LaunchedEffect(expanded) {
        snapshotFlow { expanded.value }.drop(1).collect { actionListener.onExpandChange(it) }
    }
    LaunchedEffect(enabled) {
        if (!enabled) expanded.value = false
    }
    val toggleExpanded: () -> Unit = {
        if (enabled) expanded.value = !expanded.value
    }

    val selectionMaxCount = (itemContentConfig as? MultipleItemContentConfig<T>)?.itemOptions()?.selectionMaxCount
    val selection = remember(selectedItems, selectionMaxCount, dropdownConfig.dropdownActionListener) {
        MultipleSelection(selectedItems, selectionMaxCount, dropdownConfig.dropdownActionListener)
    }

    val anchorBounds = remember { mutableStateOf(IntRect.Zero) }
    val rootSize = remember { mutableStateOf(IntSize.Zero) }

    val density = LocalDensity.current
    val separationPx = with(density) { dropdownConfig.separationSpace.roundToPx() }
    val imeInsets = WindowInsets.ime
    val keyboardOpen by remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val popupReady = remember { mutableStateOf(false) }
    val openedAbove = remember { mutableStateOf(false) }

    LaunchedEffect(expanded.value, keyboardOpen) {
        if (!expanded.value) {
            popupReady.value = false
            return@LaunchedEffect
        }
        val anchor = anchorBounds.value
        val popupExtentPx = with(density) { dropdownConfig.maxHeight.roundToPx() } + separationPx

        if (anchor.width != 0 && !keyboardOpen) {
            val spaceBelow = rootSize.value.height - anchor.bottom - separationPx
            val spaceAbove = anchor.top - separationPx
            openedAbove.value = when (dropdownConfig.popupPlacement) {
                PopupPlacement.BELOW -> false
                PopupPlacement.ABOVE -> true
                PopupPlacement.AUTO -> when {
                    spaceBelow >= popupExtentPx -> false
                    spaceAbove >= popupExtentPx -> true
                    else -> spaceAbove > spaceBelow
                }
            }
        }

        if (dropdownConfig.autoScrollToFit && anchor.width != 0) {
            val widthPx = anchor.width.toFloat()
            val headerHeightPx = anchor.height.toFloat()
            val revealRect = if (!openedAbove.value) {
                Rect(0f, 0f, widthPx, headerHeightPx + popupExtentPx)
            } else {
                Rect(0f, -popupExtentPx.toFloat(), widthPx, headerHeightPx)
            }
            bringIntoViewRequester.bringIntoView(revealRect)
        }
        popupReady.value = true
    }

    val orderedItems = remember { mutableStateListOf<T>().apply { addAll(items) } }
    LaunchedEffect(items) {
        orderedItems.clear()
        orderedItems.addAll(items)
    }
    val displayedItems: List<T> = if (dropdownConfig.reorderEnabled) orderedItems else items
    val onMove: (Int, Int) -> Unit = { from, to ->
        if (from in orderedItems.indices && to in orderedItems.indices && from != to) {
            orderedItems.add(to, orderedItems.removeAt(from))
            dropdownConfig.onReorder(orderedItems.toList())
        }
    }

    val searchQuery = remember { mutableStateOf("") }
    LaunchedEffect(expanded.value) {
        if (!expanded.value) searchQuery.value = ""
    }
    val searchInHeader = searchSettings.searchEnabled && searchSettings.searchLocation == SearchLocation.HEADER
    val showHeaderSearch = searchInHeader && expanded.value

    val filteredItems by remember(displayedItems, searchSettings, itemContentConfig, dropdownConfig.subItemsConfig) {
        derivedStateOf {
            filterOperation(
                query = searchQuery.value,
                items = displayedItems,
                searchSettings = searchSettings,
                fallbackProperties = itemContentConfig.defaultSearchProperties(),
                subItems = dropdownConfig.subItemsConfig?.subItems,
            )
        }
    }
    val onItemActivate: (T) -> Unit = { item ->
        when (itemContentConfig) {
            is SingleItemContentConfig -> {
                selectedItem.value = item
                dropdownConfig.dropdownActionListener.onItemSelect(item)
                expanded.value = false
            }

            is MultipleItemContentConfig -> selection.toggle(item)
        }
    }

    val subItemsState = dropdownConfig.subItemsConfig?.let { subItemsConfig ->
        rememberSubItemsState(subItemsConfig, filteredItems, searchQuery.value, expanded.value)
    }
    val windowArea =
        if (subItemsState != null) safeWindowArea(rootSize.value) else IntRect.Zero
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val isSelectable: (T) -> Boolean = { item ->
        when (itemContentConfig) {
            is SingleItemContentConfig -> dropdownConfig.withItemSelection
            is MultipleItemContentConfig ->
                itemContentConfig.selectionAnimation !is SelectionAnimation.CircularTransfer ||
                    !selection.isSelected(item)
        }
    }

    val highlightedIndex = remember { mutableStateOf(NO_HIGHLIGHT) }
    LaunchedEffect(expanded.value, searchQuery.value) { highlightedIndex.value = NO_HIGHLIGHT }
    val onListKeyEvent: (KeyEvent) -> Boolean = { event ->
        when {
            !expanded.value -> false

            subItemsState != null -> SubItemsKeyboardNavigation(
                state = subItemsState,
                rootStartIndex = filteredItems.indexOf(selectedItem.value),
                isRtl = isRtl,
                isSelectable = { item, depth ->
                    if (depth == 0) isSelectable(item)
                    else itemContentConfig is MultipleItemContentConfig || dropdownConfig.withItemSelection
                },
                onActivate = onItemActivate,
                onDismiss = { expanded.value = false },
            ).onKeyEvent(event)

            else -> KeyboardNavigation(
                highlightedIndex = highlightedIndex,
                items = filteredItems,
                startIndex = filteredItems.indexOf(selectedItem.value),
                isReachable = isSelectable,
                onActivate = onItemActivate,
                onDismiss = { expanded.value = false },
            ).onKeyEvent(event)
        }
    }

    val headerColors = surfaceColors(dropdownConfig.headerBackgroundColor)

    Box(
        modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .onPreviewKeyEvent(onListKeyEvent)
    ) {
        CompositionLocalProvider(LocalContentColor provides headerColors.content) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(dropdownConfig.headerHeight)
                    .then(
                        if (dropdownConfig.dropdownShadow.showShadow) {
                            Modifier.shadow(
                                elevation = dropdownConfig.dropdownShadow.elevation,
                                shape = dropdownConfig.shape,
                            )
                        } else Modifier
                    )
                    .background(
                        color = headerColors.background,
                        shape = dropdownConfig.shape,
                    )
                    .then(
                        dropdownConfig.borderBrush?.let {
                            Modifier.border(dropdownConfig.borderWidth, it, dropdownConfig.shape)
                        } ?: Modifier
                    )
                    .bringIntoViewRequester(bringIntoViewRequester)
                    .onGloballyPositioned { coordinates ->
                        val position = coordinates.positionInWindow()
                        val left = position.x.roundToInt()
                        val top = position.y.roundToInt()
                        val bounds = IntRect(
                            left = left,
                            top = top,
                            right = left + coordinates.size.width,
                            bottom = top + coordinates.size.height,
                        )
                        if (anchorBounds.value != bounds) anchorBounds.value = bounds
                        val root = coordinates.findRootCoordinates().size
                        if (rootSize.value != root) rootSize.value = root
                    }
                    .padding(horizontal = dropdownConfig.horizontalPadding)
                    .then(
                        if (showHeaderSearch) Modifier
                        else Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.DropdownList,
                            onClick = toggleExpanded,
                        )
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showHeaderSearch) {
                    Box(Modifier.weight(1f)) {
                        SearchArea(searchQuery, searchSettings, showInlineClear = false)
                    }
                } else {
                    DropdownHeaderContent(
                        itemContentConfig = itemContentConfig,
                        selectedItem = selectedItem,
                        selectedItems = selectedItems,
                        selection = selection,
                        placeholder = dropdownConfig.headerPlaceholder,
                        itemKey = dropdownConfig.reorderKey,
                        popupOpen = expanded.value,
                    )
                }
                Spacer(Modifier.width(5.dp))

                val headerTrailing = dropdownConfig.headerTrailing
                if (headerTrailing != null) {
                    headerTrailing(expanded.value, toggleExpanded)
                    return@Row
                }

                val showClearInsteadOfChevron = showHeaderSearch && searchQuery.value.isNotEmpty()
                if (showClearInsteadOfChevron) {
                    Box(
                        modifier = Modifier.size(20.dp).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                        ) {
                            searchQuery.value = ""
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(searchSettings.clearSearchIcon.iconDrawable),
                            contentDescription = searchSettings.clearSearchIcon.contentDescription,
                            tint = dropdownConfig.toggleIcon.iconTintColor ?: LocalContentColor.current,
                            modifier = Modifier.size(dropdownConfig.toggleIcon.iconSize),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.size(20.dp).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                            onClick = toggleExpanded,
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ToggleIconComposable(expanded.value, dropdownConfig.toggleIcon)
                    }
                }
            }
        }

        if (expanded.value && popupReady.value && searchInHeader) {
            HeaderSearchDismissScrims(
                anchorBounds = anchorBounds.value,
                onDismiss = { expanded.value = false },
            )
        }
        DropdownContentPopUp(
            anchorBounds = anchorBounds.value,
            dropdownConfig = dropdownConfig,
            expanded = expanded,
            searchSettings = searchSettings,
            items = displayedItems,
            filteredItems = filteredItems,
            highlightedIndex = highlightedIndex.value,
            onItemActivate = onItemActivate,
            onKeyEvent = onListKeyEvent,
            selectedItem = selectedItem,
            itemContentConfig = itemContentConfig,
            selection = selection,
            onMove = onMove,
            searchQuery = searchQuery,
            windowHeightPx = rootSize.value.height,
            openAbove = openedAbove.value,
            visible = expanded.value && popupReady.value,
            subItemsState = subItemsState,
            windowArea = windowArea,
        )
    }
}

@Composable
private fun safeWindowArea(windowSize: IntSize): IntRect {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.safeDrawing
    val left = insets.getLeft(density, layoutDirection)
    val top = insets.getTop(density)
    return IntRect(
        left = left,
        top = top,
        right = (windowSize.width - insets.getRight(density, layoutDirection)).coerceAtLeast(left),
        bottom = (windowSize.height - insets.getBottom(density)).coerceAtLeast(top),
    )
}

@Composable
private fun <T : Any> RowScope.DropdownHeaderContent(
    itemContentConfig: ItemContentConfig<T>,
    selectedItem: MutableState<T?>,
    selectedItems: SnapshotStateList<T>,
    selection: MultipleSelection<T>,
    placeholder: @Composable () -> Unit,
    itemKey: (T) -> Any,
    popupOpen: Boolean,
) {
    when (itemContentConfig) {
        is SingleItemContentConfig -> {
            val selected = selectedItem.value
            Box(Modifier.weight(1f)) {
                if (selected == null) {
                    placeholder()
                } else when (itemContentConfig) {
                    is SingleItemContentConfig.Custom ->
                        itemContentConfig.header(selected, selected)

                    is SingleItemContentConfig.Default ->
                        DefaultSingleItemComposable(selected, itemContentConfig.defaultItem)
                }
            }
        }

        is MultipleItemContentConfig -> {
            if (selectedItems.isEmpty()) {
                Box(Modifier.weight(1f)) { placeholder() }
            } else {
                val transferAnimation = itemContentConfig.selectionAnimation as? SelectionAnimation.CircularTransfer
                val chipKeys by remember(selectedItems, itemKey) {
                    derivedStateOf { uniqueKeys(selectedItems, itemKey) }
                }
                val revealedKeys = remember { mutableSetOf<Any>() }
                LazyRow(
                    modifier = Modifier.weight(1f).padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    itemsIndexed(selectedItems, key = { index, _ -> chipKeys[index] }) { index, currentItem ->
                        val chip: @Composable () -> Unit = {
                            when (itemContentConfig) {
                                is MultipleItemContentConfig.Custom ->
                                    itemContentConfig.header(currentItem, null, selection)

                                is MultipleItemContentConfig.Default ->
                                    DefaultHeaderChip(
                                        currentItem,
                                        itemContentConfig.defaultItemCustomization,
                                        selection,
                                    )
                            }
                        }
                        if (transferAnimation != null) {
                            val key = chipKeys[index]
                            RevealChip(
                                animation = transferAnimation,
                                alreadyRevealed = key in revealedKeys,
                                delayMillis = if (popupOpen) transferAnimation.rowMillis else 0,
                                onRevealed = { revealedKeys.add(key) },
                                content = chip,
                            )
                        } else {
                            chip()
                        }
                    }
                }
            }
        }
    }
}
