package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.PopupPlacement
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.listener.MultipleRemoveItemListener
import io.github.mejdi14.searchabledropdown.data.search.SearchLocation
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.item.DefaultHeaderChip
import io.github.mejdi14.searchabledropdown.ui.item.DefaultSingleItemComposable
import io.github.mejdi14.searchabledropdown.ui.search.SearchArea
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T : Any> SearchableDropdown(
    items: List<T>,
    searchSettings: SearchSettings<T> = SearchSettings(),
    dropdownConfig: DropdownConfig<T> = DropdownConfig(),
    selectedItem: MutableState<T?> = remember { mutableStateOf<T?>(null) },
    itemContentConfig: ItemContentConfig<T>,
) {
    val expanded = remember { mutableStateOf(false) }
    val rotationAngle by animateDpAsState(targetValue = if (expanded.value) 0.dp else 180.dp)
    val selectedItemsList = remember { mutableStateListOf<T>() }

    val anchorBounds = remember { mutableStateOf(IntRect.Zero) }
    val rootSize = remember { mutableStateOf(IntSize.Zero) }

    val density = LocalDensity.current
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
        val popupExtentPx =
            with(density) { dropdownConfig.maxHeight.roundToPx() } + dropdownConfig.separationSpace

        if (anchor.width != 0 && !keyboardOpen) {
            val spaceBelowNat = rootSize.value.height - anchor.bottom - dropdownConfig.separationSpace
            val spaceAboveNat = anchor.top - dropdownConfig.separationSpace
            openedAbove.value = when (dropdownConfig.popupPlacement) {
                PopupPlacement.BELOW -> false
                PopupPlacement.ABOVE -> true
                PopupPlacement.AUTO -> when {
                    spaceBelowNat >= popupExtentPx -> false
                    spaceAboveNat >= popupExtentPx -> true
                    else -> spaceAboveNat > spaceBelowNat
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
    val showHeaderSearch = searchSettings.searchEnabled &&
            searchSettings.searchLocation == SearchLocation.HEADER && expanded.value

    Row(
        Modifier
            .fillMaxWidth()
            .height(dropdownConfig.headerHeight)
            .shadow(
                elevation = dropdownConfig.dropdownShadow.elevation,
                shape = dropdownConfig.shape
            )

            .background(
                color = dropdownConfig.headerBackgroundColor,
                shape = dropdownConfig.shape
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
                    indication = null
                ) {
                    expanded.value = !expanded.value
                }
            ),
        verticalAlignment = Alignment.CenterVertically

    ) {
        if (showHeaderSearch) {
            Box(Modifier.weight(1f)) {
                SearchArea(searchQuery, searchSettings, showInlineClear = false)
            }
        } else {
            DropdownHeaderContent(
                itemContentConfig = itemContentConfig,
                selectedItem = selectedItem,
                selectedItemsList = selectedItemsList,
                placeholder = dropdownConfig.headerPlaceholder,
                itemKey = dropdownConfig.reorderKey,
                popupOpen = expanded.value,
            )
        }
        Spacer(Modifier.width(5.dp))

        val headerTrailing = dropdownConfig.headerTrailing
        if (headerTrailing != null) {
            headerTrailing(expanded.value) { expanded.value = !expanded.value }
            return@Row
        }

        val showClearInsteadOfChevron = showHeaderSearch && searchQuery.value.isNotEmpty()
        if (showClearInsteadOfChevron) {
            Box(
                modifier = Modifier.size(20.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    searchQuery.value = ""
                },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(searchSettings.clearSearchIcon.iconDrawable),
                    contentDescription = "Clear search",
                    tint = dropdownConfig.toggleIcon.iconTintColor,
                    modifier = Modifier.size(dropdownConfig.toggleIcon.iconSize),
                )
            }
        } else {
            Box(
                modifier = Modifier.size(20.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    expanded.value = !expanded.value
                },
                contentAlignment = Alignment.Center,
            ) {
                ToggleIconComposable(
                    rotationAngle, expanded.value, dropdownConfig.toggleIcon, Modifier
                )
            }
        }
    }

    if (expanded.value && popupReady.value &&
        searchSettings.searchEnabled &&
        searchSettings.searchLocation == SearchLocation.HEADER
    ) {
        HeaderSearchDismissScrims(
            anchorBounds = anchorBounds.value,
            onDismiss = { expanded.value = false },
        )
    }
    DropdownContentPopUp(
        anchorBounds.value,
        dropdownConfig,
        expanded,
        searchSettings,
        displayedItems,
        selectedItem,
        itemContentConfig,
        selectedItemsList,
        onMove,
        searchQuery,
        rootSize.value.height,
        openedAbove.value,
        expanded.value && popupReady.value,
    )
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun <T : Any> RowScope.DropdownHeaderContent(
    itemContentConfig: ItemContentConfig<T>,
    selectedItem: MutableState<T?>,
    selectedItemsList: SnapshotStateList<T>,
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
                        itemContentConfig.header(selected, null)

                    is SingleItemContentConfig.Default ->
                        DefaultSingleItemComposable(selected, itemContentConfig.defaultItem)
                }
            }
        }

        is MultipleItemContentConfig -> {
            if (selectedItemsList.isEmpty()) {
                Box(Modifier.weight(1f)) { placeholder() }
            } else {
                val removeItemListener = remember(selectedItemsList) {
                    object : MultipleRemoveItemListener<T> {
                        override fun onRemove(item: T) {
                            selectedItemsList.remove(item)
                        }
                    }
                }
                val transferAnimation = itemContentConfig.selectionAnimation as? SelectionAnimation.CircularTransfer
                val revealedKeys = remember { mutableSetOf<Any>() }
                LazyRow(
                    modifier = Modifier.weight(1f).padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    items(selectedItemsList, key = { itemKey(it) }) { currentItem ->
                        val chip: @Composable () -> Unit = {
                            when (itemContentConfig) {
                                is MultipleItemContentConfig.Custom ->
                                    itemContentConfig.header(currentItem, null, removeItemListener)

                                is MultipleItemContentConfig.Default ->
                                    DefaultHeaderChip(
                                        currentItem,
                                        itemContentConfig.defaultItemCustomization,
                                        removeItemListener,
                                    )
                            }
                        }
                        if (transferAnimation != null) {
                            val key = itemKey(currentItem)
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
