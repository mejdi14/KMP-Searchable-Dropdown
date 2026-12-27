package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.ui.MultipleItemRow
import io.github.mejdi14.searchabledropdown.ui.SingleItemRow

private const val DISABLED_ROW_ALPHA = 0.4f
private const val GROUP_DIVIDER_ALPHA = 0.12f

private val RowRevealOffset = 8.dp
private val RowRevealBlur = 6.dp

@Composable
internal fun <T : Any> SubItemsRow(
    item: T,
    index: Int,
    context: SubItemsListContext<T>,
    itemContentConfig: ItemContentConfig<T>,
    dropdownConfig: DropdownConfig<T>,
    selection: MultipleSelection<T>,
    selectedItem: MutableState<T?>,
    onItemActivate: (T) -> Unit,
) {
    val state = context.state
    val depth = context.depth
    val geometry = context.geometry
    val isEnabled = state.isEnabled(item)
    val isParent = state.isParent(item)
    val isExpanded = context.isInteractive && isParent && state.isOpen(depth, index)
    val isSelected =
        !isParent && itemContentConfig is SingleItemContentConfig && item == selectedItem.value
    val acceptsInput = isEnabled && context.isInteractive
    val onParentClick = { state.onParentClicked(depth, index) }

    val placedRow = remember(geometry, index) { LayoutCoordinatesHolder() }
    DisposableEffect(placedRow) {
        onDispose { geometry.removeRow(index, placedRow.coordinates) }
    }

    val interaction = when {
        isParent -> Modifier.parentRow(
            isEnabled = acceptsInput,
            isExpanded = isExpanded,
            onClick = onParentClick,
            onExpand = { state.expand(depth, index) },
            onCollapse = { state.collapse(depth) },
        )

        itemContentConfig is SingleItemContentConfig && dropdownConfig.withItemSelection ->
            Modifier.selectable(
                selected = isSelected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = acceptsInput,
                onClick = { onItemActivate(item) },
            )

        !acceptsInput -> Modifier.semantics(mergeDescendants = true) { disabled() }

        itemContentConfig is MultipleItemContentConfig && itemContentConfig.isToggledByLibrary() ->
            Modifier.onUnhandledTap { onItemActivate(item) }

        else -> Modifier
    }

    Box(
        Modifier
            .fillMaxWidth()
            .onPlaced {
                placedRow.coordinates = it
                geometry.placeRow(index, it)
            }
            .then(interaction)
    ) {
        if (isSelected) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(horizontal = SubItemsHighlightInset)
                    .background(dropdownConfig.selectedItemBackgroundColor, context.config.highlightShape)
            )
        }
        Row(
            modifier = Modifier
                .rowReveal(context.rowReveal, index, geometry)
                .alpha(if (isEnabled) 1f else DISABLED_ROW_ALPHA)
                .padding(horizontal = dropdownConfig.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                when (itemContentConfig) {
                    is SingleItemContentConfig ->
                        SingleItemRow(item, selectedItem.value, itemContentConfig)

                    is MultipleItemContentConfig -> MultipleItemRow(
                        item = item,
                        config = itemContentConfig,
                        selection = selection,
                        isEnabled = isEnabled,
                        onParentClick = onParentClick.takeIf { isParent },
                    )
                }
            }
            if (isParent) {
                Spacer(Modifier.width(10.dp))
                context.config.expandIndicator(item, isExpanded)
            }
        }
        if (isParent || !acceptsInput) {
            Box(Modifier.matchParentSize().shieldContentFromPointer())
        }
    }
}

@Composable
internal fun SubItemsGroupDivider(horizontalPadding: Dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp)
            .height(1.dp)
            .background(LocalContentColor.current.copy(alpha = GROUP_DIVIDER_ALPHA))
    )
}

internal fun <T : Any> SubItemsListContext<T>.hasDividerBefore(item: T, index: Int): Boolean =
    showGroupDividers && index > 0 && config.startsGroup(item)

private fun <T : Any> MultipleItemContentConfig<T>.isToggledByLibrary(): Boolean = when (this) {
    is MultipleItemContentConfig.Default -> true
    is MultipleItemContentConfig.Custom -> options.useDefaultSelector
}

@Composable
private fun Modifier.parentRow(
    isEnabled: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onExpand: () -> Unit,
    onCollapse: () -> Unit,
): Modifier = this
    .semantics {
        stateDescription = if (isExpanded) "Expanded" else "Collapsed"
        when {
            !isEnabled -> Unit
            isExpanded -> collapse { onCollapse(); true }
            else -> expand { onExpand(); true }
        }
    }
    .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        enabled = isEnabled,
        role = Role.Button,
        onClick = onClick,
    )

@Composable
private fun Modifier.onUnhandledTap(onTap: () -> Unit): Modifier {
    val currentOnTap by rememberUpdatedState(onTap)
    return pointerInput(Unit) { detectTapGestures { currentOnTap() } }
}

private fun Modifier.shieldContentFromPointer(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent()
    }
}

private fun Modifier.rowReveal(
    progressOf: ((position: Int) -> Float)?,
    index: Int,
    geometry: SubItemsPanelGeometry,
): Modifier {
    if (progressOf == null) return this
    return graphicsLayer {
        val firstVisibleIndex = geometry.listState?.firstVisibleItemIndex ?: 0
        val progress = progressOf(index - firstVisibleIndex)
        if (progress < 1f) {
            val hidden = 1f - progress
            val blur = hidden * RowRevealBlur.toPx()
            alpha = progress
            translationY = -hidden * RowRevealOffset.toPx()
            renderEffect = if (blur > 0f) BlurEffect(blur, blur, TileMode.Decal) else null
        }
    }
}
