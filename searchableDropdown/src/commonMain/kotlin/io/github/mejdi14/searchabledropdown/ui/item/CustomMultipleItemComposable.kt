package io.github.mejdi14.searchabledropdown.ui.item

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.enum.DefaultSelectorPosition
import io.github.mejdi14.searchabledropdown.data.selection.CheckboxParams
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection

@Composable
internal fun <T : Any> CustomMultipleItemComposable(
    item: T,
    options: MultipleItemOptions,
    selection: MultipleSelection<T>,
    isEnabled: Boolean = true,
    isParent: Boolean = false,
    bodyContent: @Composable () -> Unit
) {
    val selected = !isParent && selection.isSelected(item)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(options.selectedBackgroundShape)
            .then(
                if (selected && options.highlightSelectedBackground)
                    Modifier.background(options.selectedBackgroundColor)
                else Modifier
            )
            .then(
                if (isParent) Modifier
                else Modifier.toggleable(
                    value = selected,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isEnabled,
                    role = Role.Checkbox,
                    onValueChange = { selection.toggle(item) },
                )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (options.defaultSelectorPosition == DefaultSelectorPosition.START) {
            SelectorSlot(isHidden = isParent) { SelectorIndicator(selected, options) }
            Spacer(Modifier.width(14.dp))
        }
        Box(Modifier.weight(1f)) { bodyContent() }
        if (options.defaultSelectorPosition == DefaultSelectorPosition.END) {
            Spacer(Modifier.width(14.dp))
            SelectorSlot(isHidden = isParent) { SelectorIndicator(selected, options) }
        }
    }
}

@Composable
private fun SelectorIndicator(selected: Boolean, options: MultipleItemOptions) {
    val custom = options.selectedIcon
    if (custom != null) {
        custom(selected)
    } else {
        DefaultSelectedIndicator(selected, options.defaultCheckboxParams)
    }
}

@Composable
private fun DefaultSelectedIndicator(selected: Boolean, params: CheckboxParams) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = Modifier
            .size(params.size)
            .clip(shape)
            .background(if (selected) params.checkedColor else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (selected) params.checkedColor else params.uncheckedColor,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Canvas(Modifier.size(params.size * 0.5f)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.12f, h * 0.55f)
                    lineTo(w * 0.42f, h * 0.82f)
                    lineTo(w * 0.9f, h * 0.2f)
                }
                drawPath(
                    path = path,
                    color = params.checkmarkColor,
                    style = Stroke(
                        width = size.minDimension * 0.16f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
