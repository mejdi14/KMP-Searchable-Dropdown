package io.github.mejdi14.searchabledropdown.helper

import androidx.compose.runtime.snapshots.SnapshotStateList
import io.github.mejdi14.searchabledropdown.data.listener.DropdownActionListener
import io.github.mejdi14.searchabledropdown.data.listener.MultipleRemoveItemListener
import io.github.mejdi14.searchabledropdown.data.listener.MultipleSelectActionListener

internal class MultipleSelection<T>(
    private val selectedItems: SnapshotStateList<T>,
    private val maxCount: Int?,
    private val actionListener: DropdownActionListener<T>,
) : MultipleSelectActionListener<T>, MultipleRemoveItemListener<T> {

    override fun isSelected(item: T): Boolean = selectedItems.contains(item)

    fun isBlocked(item: T): Boolean =
        maxCount != null && selectedItems.size >= maxCount && !isSelected(item)

    override fun onSelect(item: T) {
        if (isSelected(item) || isBlocked(item)) return
        selectedItems.add(item)
        actionListener.onItemSelect(item)
    }

    override fun onDeselect(item: T) {
        if (selectedItems.remove(item)) actionListener.onItemDeselect(item)
    }

    override fun onRemove(item: T) = onDeselect(item)

    fun toggle(item: T) = if (isSelected(item)) onDeselect(item) else onSelect(item)
}
