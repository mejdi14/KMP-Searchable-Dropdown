package io.github.mejdi14.searchabledropdown.ui.item

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.enum.DefaultSelectorPosition
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import io.github.mejdi14.searchabledropdown.ui.DefaultCheckboxComposable

@Composable
internal fun <T : Any> DefaultMultipleItemComposable(
    item: T,
    defaultDropdownItem: DefaultDropdownItem<T>,
    options: MultipleItemOptions,
    selection: MultipleSelection<T>,
    isEnabled: Boolean = true,
    isParent: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isParent) Modifier
                else Modifier.toggleable(
                    value = selection.isSelected(item),
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isEnabled,
                    role = Role.Checkbox,
                    onValueChange = { selection.toggle(item) },
                )
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (options.defaultSelectorPosition == DefaultSelectorPosition.START) {
            SelectorSlot(isHidden = isParent) { DefaultCheckboxComposable(selection, item, options) }
            Spacer(Modifier.width(14.dp))
        }
        DefaultItemBodyComposable<T>(item, defaultDropdownItem)
        if (options.defaultSelectorPosition == DefaultSelectorPosition.END) {
            Spacer(Modifier.width(14.dp))
            SelectorSlot(isHidden = isParent) { DefaultCheckboxComposable(selection, item, options) }
        }
    }
}
