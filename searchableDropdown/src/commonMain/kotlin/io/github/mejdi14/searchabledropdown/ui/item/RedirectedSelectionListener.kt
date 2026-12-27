package io.github.mejdi14.searchabledropdown.ui.item

import io.github.mejdi14.searchabledropdown.data.listener.MultipleSelectActionListener
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection

internal class RedirectedSelectionListener<T>(
    private val selection: MultipleSelection<T>,
    private val onActivate: () -> Unit,
) : MultipleSelectActionListener<T> {
    override fun onSelect(item: T) = onActivate()

    override fun onDeselect(item: T) = onActivate()

    override fun isSelected(item: T): Boolean = selection.isSelected(item)
}
