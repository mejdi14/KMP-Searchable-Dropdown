package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.SubItemsConfig
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.ui.HorizontalDivider
import io.github.mejdi14.searchabledropdown.ui.SurfaceColors
import io.github.mejdi14.searchabledropdown.ui.VerticalScrollIndicator
import io.github.mejdi14.searchabledropdown.ui.dropdownSurface
import io.github.mejdi14.searchabledropdown.ui.highlightedRowColor

private val OverlayInset = 24.dp

internal class SubItemsPanelsScope<T : Any>(
    val state: SubItemsState<T>,
    val config: SubItemsConfig<T>,
    val dropdownConfig: DropdownConfig<T>,
    val itemContentConfig: ItemContentConfig<T>,
    val selection: MultipleSelection<T>,
    val selectedItem: MutableState<T?>,
    val onItemActivate: (T) -> Unit,
    val colors: SurfaceColors,
    val windowArea: IntRect,
    val canOpen: Boolean,
    val popupParent: () -> LayoutCoordinates?,
)

@Composable
internal fun <T : Any> SubItemsPanels(
    scope: SubItemsPanelsScope<T>,
    parent: SubItemsPanelGeometry,
    depth: Int = 1,
) {
    val level = if (scope.canOpen) scope.state.levels.getOrNull(depth) else null
    val motion = remember { SubItemsPanelMotion<T>() }
    val target = remember(level?.path) { level?.let(motion::contentFor) }

    if (level != null && target != null) {
        PlacePanel(scope, parent, motion, level, target)
    }
    LaunchedEffect(target) {
        val durationMillis = scope.config.animationMillis
        if (target == null) motion.hide(durationMillis) else motion.show(target, durationMillis)
    }

    val displayed = motion.displayed ?: return
    val bounds = motion.restingBounds ?: return
    val positionProvider = remember(bounds.topLeft, scope.popupParent) {
        SubItemsPopupPositionProvider(bounds.topLeft, scope.popupParent)
    }
    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            clippingEnabled = false,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides scope.colors.content) {
            SubItemsPanel(scope, motion, bounds, depth, target)
        }
    }
    SubItemsPanels(scope, (target ?: displayed).geometry, depth + 1)
}

@Composable
private fun <T : Any> PlacePanel(
    scope: SubItemsPanelsScope<T>,
    parent: SubItemsPanelGeometry,
    motion: SubItemsPanelMotion<T>,
    level: SubItemsLevel<T>,
    target: SubItemsPanelContent<T>,
) {
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val placer = with(density) {
        SubItemsPlacer(
            area = scope.windowArea,
            configuredWidth = scope.config.panelWidth?.roundToPx(),
            spacing = scope.config.panelSpacing.roundToPx(),
            overlayInset = OverlayInset.roundToPx(),
            maxHeight = scope.dropdownConfig.maxHeight.roundToPx(),
            isRtl = isRtl,
        )
    }
    val rowIndex = level.path.last()
    val row by remember(parent, rowIndex) { derivedStateOf { parent.rowBoundsInWindow(rowIndex) } }
    val placement = row?.let {
        placer.place(
            parentLeft = parent.panelLeft,
            parentWidth = parent.panelWidth,
            parentSide = parent.side,
            row = it,
            contentHeight = target.measuredHeight,
        )
    }
    val containerOffset = motion.containerOffset
    SideEffect {
        target.items = level.items
        if (placement != null) {
            target.placement = placement
            target.geometry.panelLeft = placement.bounds.left
            target.geometry.panelWidth = placement.bounds.width
            target.geometry.side = placement.side
            target.geometry.frameOrigin = placement.bounds.topLeft + containerOffset
        }
    }
}

@Composable
private fun <T : Any> SubItemsPanel(
    scope: SubItemsPanelsScope<T>,
    motion: SubItemsPanelMotion<T>,
    bounds: IntRect,
    depth: Int,
    target: SubItemsPanelContent<T>?,
) {
    val surface = remember { LayoutCoordinatesHolder() }
    val contents: @Composable () -> Unit = {
        SubItemsPanelContents(scope, motion, surface, depth, target)
    }
    Layout(
        modifier = Modifier.graphicsLayer { alpha = if (motion.isVisible) 1f else 0f },
        content = {
            Box(Modifier.onPlaced { surface.coordinates = it }, propagateMinConstraints = true) {
                val contentContainer = scope.dropdownConfig.contentContainer
                if (contentContainer != null) {
                    contentContainer(Modifier.fillMaxSize(), contents)
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .dropdownSurface(scope.dropdownConfig, scope.colors.background)
                    ) {
                        contents()
                    }
                }
            }
        },
    ) { measurables, _ ->
        val visible = motion.visibleBounds ?: bounds
        val panel = measurables.first().measure(Constraints.fixed(visible.width, visible.height))
        layout(bounds.width, bounds.height) {
            panel.place(visible.topLeft - bounds.topLeft)
        }
    }
}

@Composable
private fun <T : Any> SubItemsPanelContents(
    scope: SubItemsPanelsScope<T>,
    motion: SubItemsPanelMotion<T>,
    surface: LayoutCoordinatesHolder,
    depth: Int,
    target: SubItemsPanelContent<T>?,
) {
    val contents = listOfNotNull(motion.outgoing, motion.displayed)
    Layout(
        modifier = Modifier
            .clipToBounds()
            .onPlaced { coordinates ->
                val container = surface.coordinates?.takeIf { it.isAttached } ?: return@onPlaced
                motion.containerOffset = container.localPositionOf(coordinates, Offset.Zero).round()
            },
        content = {
            contents.forEach { content ->
                key(content) {
                    SubItemsPanelList(scope, motion, content, depth, isInteractive = content === target)
                }
            }
        },
    ) { measurables, constraints ->
        val visible = motion.visibleBounds ?: IntRect.Zero
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else visible.width
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else visible.height
        if (width > 0 && height > 0) {
            motion.containerSize = IntSize(visible.width - width, visible.height - height)
        }
        val container = motion.containerSize

        val lists = measurables.mapIndexed { index, measurable ->
            val content = contents[index]
            val placement = content.placement
            if (placement == null) {
                measurable.measure(Constraints.fixed(0, 0))
            } else {
                val listWidth = (placement.bounds.width - container.width).coerceAtLeast(0)
                val maxListHeight = (placement.maxHeight - container.height).coerceAtLeast(0)
                measurable.measure(
                    Constraints(minWidth = listWidth, maxWidth = listWidth, maxHeight = maxListHeight)
                ).also { content.measuredHeight = it.height + container.height }
            }
        }
        val contentOffset = (motion.contentBounds ?: visible).topLeft - visible.topLeft
        layout(width, height) {
            lists.forEach { it.place(contentOffset) }
        }
    }
}

@Composable
private fun <T : Any> SubItemsPanelList(
    scope: SubItemsPanelsScope<T>,
    motion: SubItemsPanelMotion<T>,
    content: SubItemsPanelContent<T>,
    depth: Int,
    isInteractive: Boolean,
) {
    val dropdownConfig = scope.dropdownConfig
    val items = content.items
    val context = SubItemsListContext(
        state = scope.state,
        config = scope.config,
        depth = depth,
        geometry = content.geometry,
        isInteractive = isInteractive,
        rowReveal = motion::rowProgress,
    )
    Box(
        Modifier
            .graphicsLayer { alpha = motion.contentAlpha(content) }
            .fillMaxWidth()
            .onGloballyPositioned { content.geometry.frame = it }
            .subItemsList(context, items, content.listState, dropdownConfig.highlightedRowColor())
    ) {
        LazyColumn(
            state = content.listState,
            modifier = Modifier.fillMaxWidth().padding(vertical = SubItemsListPadding),
        ) {
            itemsIndexed(items) { index, item ->
                if (context.hasDividerBefore(item, index)) {
                    SubItemsGroupDivider(dropdownConfig.horizontalPadding)
                }
                SubItemsRow(
                    item = item,
                    index = index,
                    context = context,
                    itemContentConfig = scope.itemContentConfig,
                    dropdownConfig = dropdownConfig,
                    selection = scope.selection,
                    selectedItem = scope.selectedItem,
                    onItemActivate = scope.onItemActivate,
                )
                if (index != items.lastIndex && dropdownConfig.itemSeparator.showSeparator) {
                    HorizontalDivider(dropdownConfig.itemSeparator)
                }
            }
        }
        if (dropdownConfig.showScrollIndicator) {
            VerticalScrollIndicator(
                listState = content.listState,
                color = dropdownConfig.scrollIndicatorColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            )
        }
    }
}
