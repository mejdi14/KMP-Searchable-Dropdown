package io.github.mejdi14.searchabledropdown

import io.github.mejdi14.searchabledropdown.data.listener.DropdownActionListener

data class Fruit(val name: String, val color: String)

val apple = Fruit("Apple", "Red")
val banana = Fruit("Banana", "Yellow")
val cherry = Fruit("Cherry", "Red")
val blueberry = Fruit("Blueberry", "Blue")

val fruits = listOf(apple, banana, cherry, blueberry)

class RecordingListener : DropdownActionListener<Fruit>() {
    val events = mutableListOf<String>()

    override fun onExpandChange(expanded: Boolean) {
        events += "expanded=$expanded"
    }

    override fun onItemSelect(item: Fruit) {
        events += "select ${item.name}"
    }

    override fun onItemDeselect(item: Fruit) {
        events += "deselect ${item.name}"
    }
}
