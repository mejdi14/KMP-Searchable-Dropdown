package io.github.mejdi14.searchabledropdown

import androidx.compose.runtime.mutableStateListOf
import io.github.mejdi14.searchabledropdown.helper.MultipleSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MultipleSelectionTest {

    @Test
    fun selectionLimitBlocksExtraItemsUntilOneIsRemoved() {
        val selected = mutableStateListOf<Fruit>()
        val listener = RecordingListener()
        val selection = MultipleSelection(selected, maxCount = 2, actionListener = listener)

        selection.onSelect(apple)
        selection.onSelect(apple)
        selection.onSelect(banana)
        assertTrue(selection.isBlocked(cherry))
        selection.onSelect(cherry)
        assertEquals(listOf(apple, banana), selected)

        selection.toggle(apple)
        assertFalse(selection.isBlocked(cherry))
        selection.onSelect(cherry)
        assertEquals(listOf(banana, cherry), selected)

        assertEquals(
            listOf("select Apple", "select Banana", "deselect Apple", "select Cherry"),
            listener.events,
        )
    }

    @Test
    fun removingAnUnselectedItemDoesNotNotify() {
        val listener = RecordingListener()
        val selection = MultipleSelection(mutableStateListOf(), maxCount = null, actionListener = listener)

        selection.onRemove(apple)

        assertEquals(emptyList(), listener.events)
    }
}
