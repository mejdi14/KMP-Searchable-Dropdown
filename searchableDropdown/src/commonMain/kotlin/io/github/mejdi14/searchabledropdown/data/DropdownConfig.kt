package io.github.mejdi14.searchabledropdown.data

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.listener.DropdownActionListener
import io.github.mejdi14.searchabledropdown.ui.EmptySearchPlaceholder
import io.github.mejdi14.searchabledropdown.ui.icon.DragHandleIcon

data class DropdownConfig<T>(
    val headerBackgroundColor: Color? = null,
    val headerHeight: Dp = 60.dp,
    val contentBackgroundColor: Color? = null,
    val shape: Shape = RoundedCornerShape(20.dp),
    val maxHeight: Dp = 300.dp,
    val dropdownShadow: DropdownShadow = DropdownShadow(shape = shape),
    val horizontalPadding: Dp = 30.dp,
    val headerPlaceholder: @Composable ()-> Unit = {
        Text(
            text = "Select an item",
            color = LocalContentColor.current,
            modifier = Modifier
                .padding(vertical = 16.dp)
        )
    },
    val withItemSelection: Boolean = true,
    val separationSpace: Dp = 8.dp,
    val popupPlacement: PopupPlacement = PopupPlacement.AUTO,
    val autoScrollToFit: Boolean = true,
    val fillHeightWhenKeyboardOpen: Boolean = false,
    val toggleIcon: ToggleIcon = ToggleIcon(),
    val itemSeparator: DropdownItemSeparator = DropdownItemSeparator(),
    val showScrollIndicator: Boolean = true,
    val scrollIndicatorColor: Color = Color(0x66888888),
    val borderBrush: Brush? = null,
    val borderWidth: Dp = 1.dp,
    val emptySearchPlaceholder: @Composable () -> Unit = {
        EmptySearchPlaceholder()
    },
    val footer: @Composable () -> Unit = {},
    val headerTrailing: (@Composable (expanded: Boolean, onToggle: () -> Unit) -> Unit)? = null,
    val dropdownActionListener: DropdownActionListener<T> = DropdownActionListener(),

    val reorderEnabled: Boolean = false,

    val dragTintColor: Color? = null,

    val showDragIcon: Boolean = false,

    val dragIndicatorIcon: @Composable () -> Unit = { DragHandleIcon() },

    val reorderKey: (T) -> Any = { it.hashCode() },

    val onReorder: (List<T>) -> Unit = {},

    val popupWidth: Dp? = null,

    val popupHorizontalAlignment: Alignment.Horizontal = Alignment.Start,

    val popupOffset: DpOffset = DpOffset.Zero,

    val selectedItemBackgroundColor: Color = Color(0x1F808080),

    val highlightedItemBackgroundColor: Color? = null,

    val dismissOnOutsideTap: Boolean = true,

    val popupAnimation: PopupAnimation = PopupAnimation.None,

    val contentContainer: (@Composable (modifier: Modifier, content: @Composable () -> Unit) -> Unit)? = null,

    val subItemsConfig: SubItemsConfig<T>? = null,
)
