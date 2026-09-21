package io.github.mejdi14.searchabledropdown.ui.item

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.enum.DefaultSelectorPosition
import io.github.mejdi14.searchabledropdown.data.selection.CheckboxParams

data class MultipleItemOptions(
    val selectionMaxCount: Int? = null,
    val useDefaultSelector: Boolean = false,
    val defaultSelectorPosition: DefaultSelectorPosition = DefaultSelectorPosition.START,
    val defaultCheckboxParams: CheckboxParams = CheckboxParams(),
    val selectedIcon: (@Composable (selected: Boolean) -> Unit)? = null,
    val highlightSelectedBackground: Boolean = true,
    val selectedBackgroundColor: Color = Color(0x1F808080),
    val selectedBackgroundShape: Shape = RoundedCornerShape(14.dp),
    val selectionAnimation: SelectionAnimation = SelectionAnimation.None,
)
