package io.github.mejdi14.searchabledropdown.data.listener

open class DropdownActionListener<T> {
    open fun onExpandChange(expanded: Boolean) {}

    open fun onItemSelect(item: T) {}

    open fun onItemDeselect(item: T) {}

    open fun onDragStart(item: T) {}
}
