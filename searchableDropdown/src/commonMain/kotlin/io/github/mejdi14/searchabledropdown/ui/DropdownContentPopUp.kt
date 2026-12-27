package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.search.SearchLocation
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.ui.search.SearchArea
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsListContext
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsPanelGeometry
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsPanels
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsPanelsScope
import io.github.mejdi14.searchabledropdown.ui.subitems.SubItemsState
import io.github.mejdi14.searchabledropdown.ui.subitems.popupPositionInWindow

@Composable
internal fun <T : Any> DropdownContentPopUp(
    anchorBounds: IntRect,
    dropdownConfig: DropdownConfig<T>,
    expanded: MutableState<Boolean>,
    searchSettings: SearchSettings<T>,
    items: List<T>,
    filteredItems: List<T>,
    highlightedIndex: Int,
    onItemActivate: (T) -> Unit,
    onKeyEvent: (KeyEvent) -> Boolean,
    selectedItem: MutableState<T?>,
    itemContentConfig: ItemContentConfig<T>,
    selection: MultipleSelection<T>,
    onMove: (Int, Int) -> Unit,
    searchQuery: MutableState<String>,
    windowHeightPx: Int,
    openAbove: Boolean,
    visible: Boolean,
    subItemsState: SubItemsState<T>? = null,
    windowArea: IntRect = IntRect.Zero,
) {
    val colors = surfaceColors(
        configuredBackground = dropdownConfig.contentBackgroundColor,
        drawnByCaller = dropdownConfig.contentContainer != null,
    )
    val visibleState = remember { MutableTransitionState(false) }
    visibleState.targetState = visible

    val anchorLeft = anchorBounds.left
    val anchorTop = anchorBounds.top
    val anchorBottom = anchorBounds.bottom
    val anchorHeight = anchorBounds.height
    val density = LocalDensity.current
    val sep = with(density) { dropdownConfig.separationSpace.roundToPx() }

    val searchInHeader =
        searchSettings.searchEnabled && searchSettings.searchLocation == SearchLocation.HEADER

    val searchInPopup =
        searchSettings.searchEnabled && searchSettings.searchLocation == SearchLocation.POPUP

    LaunchedEffect(filteredItems, searchSettings.searchActionListener) {
        searchSettings.searchActionListener.onSearchResults(filteredItems)
    }

    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val imeVisible = imeBottomPx > 0

    val maxHeightPx = with(density) { dropdownConfig.maxHeight.roundToPx() }
    val spaceAbovePx = (anchorTop - sep).coerceAtLeast(0)
    val spaceBelowPx = if (windowHeightPx > 0) {
        (windowHeightPx - imeBottomPx - anchorBottom - sep).coerceAtLeast(0)
    } else {
        maxHeightPx
    }

    val availablePx = when {
        !imeVisible -> maxHeightPx
        openAbove -> spaceAbovePx
        else -> spaceBelowPx
    }
    val fixedWindowHeightPx =
        if (imeVisible && !openAbove && dropdownConfig.fillHeightWhenKeyboardOpen) {
            availablePx
        } else {
            minOf(maxHeightPx, availablePx)
        }
    val animatedHeightPx by animateIntAsState(
        targetValue = fixedWindowHeightPx,
        animationSpec = tween(durationMillis = 160),
        label = "popupHeight",
    )
    val maxContentHeight = with(density) { animatedHeightPx.toDp() }

    val popupWidth = dropdownConfig.popupWidth ?: with(density) {
        if (anchorBounds.width > 0) anchorBounds.width.toDp() else 300.dp
    }
    val popupWidthPx = with(density) { popupWidth.roundToPx() }
    val popupOffsetPx = with(density) {
        IntOffset(
            dropdownConfig.popupOffset.x.roundToPx(),
            dropdownConfig.popupOffset.y.roundToPx(),
        )
    }

    val subItemsConfig = dropdownConfig.subItemsConfig
    val rootGeometry = remember { SubItemsPanelGeometry() }
    val requestedPosition = remember { mutableStateOf(IntOffset.Zero) }
    val trackPopupFrame = remember { Modifier.onGloballyPositioned { rootGeometry.frame = it } }
    val popupParent = remember { { rootGeometry.frame } }

    val positionProvider = remember(
        anchorLeft, anchorTop, anchorBottom, anchorHeight, sep, imeVisible, openAbove,
        animatedHeightPx, anchorBounds.width, popupWidthPx, popupOffsetPx,
        dropdownConfig.popupHorizontalAlignment,
    ) {
        DropdownPopupPositionProvider(
            anchorLeftPx = anchorLeft,
            anchorTopPx = anchorTop,
            anchorWidthPx = anchorBounds.width,
            anchorHeightPx = anchorHeight,
            separationPx = sep,
            above = openAbove,
            fixedHeightPx = animatedHeightPx,
            forceFixedHeight = imeVisible,
            popupWidthPx = popupWidthPx,
            horizontalAlignment = dropdownConfig.popupHorizontalAlignment,
            offsetPx = popupOffsetPx,
            onPositionRequested = { requestedPosition.value = it },
        )
    }

    val cardBody: @Composable ColumnScope.() -> Unit = {
        if (searchInPopup) {
            Column(Modifier.padding(horizontal = dropdownConfig.horizontalPadding)) {
                SearchArea(searchQuery, searchSettings)
                searchSettings.separator()
            }
        }

        val canReorder = dropdownConfig.reorderEnabled && searchQuery.value.isEmpty()
        Box(Modifier.weight(1f, fill = false)) {
            if (filteredItems.isEmpty())
                dropdownConfig.emptySearchPlaceholder()
            else
                DropdownItemsList(
                    filteredItems = filteredItems,
                    selectedItem = selectedItem,
                    highlightedIndex = highlightedIndex,
                    onItemActivate = onItemActivate,
                    itemContentConfig = itemContentConfig,
                    dropdownConfig = dropdownConfig,
                    selection = selection,
                    surfaceColor = colors.background,
                    canReorder = canReorder,
                    onMove = onMove,
                    subItems = if (subItemsState != null && subItemsConfig != null) {
                        SubItemsListContext(
                            state = subItemsState,
                            config = subItemsConfig,
                            depth = 0,
                            geometry = rootGeometry,
                            showGroupDividers = searchQuery.value.isEmpty(),
                        )
                    } else {
                        null
                    },
                )
        }
        dropdownConfig.footer()
    }

    val card: @Composable () -> Unit = {
        val contentContainer = dropdownConfig.contentContainer
        if (contentContainer != null) {
            contentContainer(
                Modifier
                    .heightIn(max = maxContentHeight)
                    .width(popupWidth)
            ) {
                Column { cardBody() }
            }
        } else {
            Column(
                Modifier
                    .heightIn(max = maxContentHeight)
                    .width(popupWidth)
                    .dropdownSurface(dropdownConfig, colors.background)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {}
            ) {
                cardBody()
            }
        }
    }

    if (!visibleState.currentState && !visibleState.targetState) return

    val popupFocusable = !searchInHeader && (dropdownConfig.dismissOnOutsideTap || searchInPopup)
    val searchTakesFocus = searchInPopup && searchSettings.focusSearchOnOpen

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = {
            if (!searchInHeader) expanded.value = false
        },
        properties = PopupProperties(
            focusable = popupFocusable,
            dismissOnClickOutside = !searchInHeader && dropdownConfig.dismissOnOutsideTap,
        )
    ) {
        val dismissInteraction = remember { MutableInteractionSource() }
        val popupFocusRequester = remember { FocusRequester() }
        if (popupFocusable && !searchTakesFocus) {
            LaunchedEffect(popupFocusRequester) { popupFocusRequester.requestFocus() }
        }
        Box(
            modifier = Modifier
                .then(if (subItemsState != null) trackPopupFrame else Modifier)
                .focusRequester(popupFocusRequester)
                .onPreviewKeyEvent(onKeyEvent)
                .focusTarget()
                .width(popupWidth)
                .then(
                    if (imeVisible) {
                        Modifier
                            .height(maxContentHeight)
                            .clickable(
                                interactionSource = dismissInteraction,
                                indication = null,
                            ) { expanded.value = false }
                    } else Modifier
                ),
            contentAlignment = if (imeVisible && openAbove) Alignment.BottomStart else Alignment.TopStart,
        ) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = dropdownConfig.popupAnimation.enterTransition(openAbove, density, items.size),
                exit = dropdownConfig.popupAnimation.exitTransition(openAbove, density, items.size),
            ) {
                CompositionLocalProvider(
                    LocalPopupTransition provides transition,
                    LocalContentColor provides colors.content,
                ) {
                    Box(
                        popupRevealModifier(
                            animation = dropdownConfig.popupAnimation,
                            openAbove = openAbove,
                            surface = colors.background,
                            popupShape = dropdownConfig.shape,
                        ),
                    ) {
                        card()
                    }
                }
            }
            if (subItemsState != null && subItemsConfig != null) {
                val rootOrigin = rootGeometry.frame?.takeIf { it.isAttached }
                    ?.let { popupPositionInWindow(it, requestedPosition.value) }
                SideEffect {
                    rootGeometry.frameOrigin = rootOrigin
                    rootGeometry.panelLeft = rootOrigin?.x ?: 0
                    rootGeometry.panelWidth = popupWidthPx
                }
                SubItemsPanels(
                    scope = SubItemsPanelsScope(
                        state = subItemsState,
                        config = subItemsConfig,
                        dropdownConfig = dropdownConfig,
                        itemContentConfig = itemContentConfig,
                        selection = selection,
                        selectedItem = selectedItem,
                        onItemActivate = onItemActivate,
                        colors = colors,
                        windowArea = windowArea,
                        canOpen = visible && visibleState.isIdle && rootOrigin != null,
                        popupParent = popupParent,
                    ),
                    parent = rootGeometry,
                )
            }
        }
    }
}

internal fun Modifier.dropdownSurface(dropdownConfig: DropdownConfig<*>, background: Color): Modifier = this
    .then(
        if (dropdownConfig.dropdownShadow.showShadow) {
            Modifier.shadow(
                elevation = dropdownConfig.dropdownShadow.elevation,
                shape = dropdownConfig.dropdownShadow.shape
            )
        } else Modifier
    )
    .background(background, dropdownConfig.shape)
    .then(
        dropdownConfig.borderBrush?.let {
            Modifier.border(dropdownConfig.borderWidth, it, dropdownConfig.shape)
        } ?: Modifier
    )
    .clip(dropdownConfig.shape)

private class DropdownPopupPositionProvider(
    private val anchorLeftPx: Int,
    private val anchorTopPx: Int,
    private val anchorWidthPx: Int,
    private val anchorHeightPx: Int,
    private val separationPx: Int,
    private val above: Boolean = false,
    private val fixedHeightPx: Int = 0,
    private val forceFixedHeight: Boolean = false,
    private val popupWidthPx: Int,
    private val horizontalAlignment: Alignment.Horizontal,
    private val offsetPx: IntOffset,
    private val onPositionRequested: (IntOffset) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val y = if (above) {
            val height = if (forceFixedHeight) fixedHeightPx else popupContentSize.height
            (anchorTopPx - separationPx - height).coerceAtLeast(0)
        } else {
            anchorTopPx + anchorHeightPx + separationPx
        }
        val alignedX = anchorLeftPx +
                horizontalAlignment.align(popupWidthPx, anchorWidthPx, layoutDirection)
        val position = IntOffset(x = alignedX + offsetPx.x, y = y + offsetPx.y)
        onPositionRequested(position)
        return position
    }
}
