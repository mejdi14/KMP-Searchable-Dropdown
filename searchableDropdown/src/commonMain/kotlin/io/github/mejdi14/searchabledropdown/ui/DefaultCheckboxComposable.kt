package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.Checkbox
import androidx.compose.material.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions

@Composable
internal fun <T : Any> DefaultCheckboxComposable(
    selection: MultipleSelection<T>,
    item: T,
    options: MultipleItemOptions
) {
    Checkbox(
        checked = selection.isSelected(item),
        onCheckedChange = { checked ->
            if (checked) selection.onSelect(item) else selection.onDeselect(item)
        },
        colors = CheckboxDefaults.colors(
            checkedColor = options.defaultCheckboxParams.checkedColor,
            uncheckedColor = options.defaultCheckboxParams.uncheckedColor,
            checkmarkColor = options.defaultCheckboxParams.checkmarkColor
        ),
        modifier = Modifier.size(options.defaultCheckboxParams.size)
    )
}
