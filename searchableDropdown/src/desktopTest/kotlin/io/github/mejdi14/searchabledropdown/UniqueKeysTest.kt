package io.github.mejdi14.searchabledropdown

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.helper.uniqueKeys
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class UniqueKeysTest {

    private val first = SameHash("First")
    private val second = SameHash("Second")
    private val defaultItem = DefaultDropdownItem(title = SameHash::name, withIcon = false)

    @Test
    fun distinctKeysAreKeptAndRepeatedKeysAreNumbered() {
        assertEquals(listOf<Any>(1, 2, 3), uniqueKeys(listOf(1, 2, 3)) { it })
        assertEquals(listOf<Any>("a", "a#1", "a#2"), uniqueKeys(listOf("a", "a", "a")) { it })
        assertEquals(listOf<Any>("a#1", "a", "a#2"), uniqueKeys(listOf("a#1", "a", "a")) { it })
    }

    @Test
    fun itemsWithEqualHashesCanBeSelectedTogetherAndRemoved() = runComposeUiTest {
        val selectedItems = mutableStateListOf(first, second)
        val expanded = mutableStateOf(true)
        setContent {
            SearchableDropdown(
                items = listOf(first, second),
                itemContentConfig = MultipleItemContentConfig.Default(
                    defaultItem,
                    MultipleItemOptions(selectionAnimation = SelectionAnimation.CircularTransfer()),
                ),
                selectedItems = selectedItems,
                expanded = expanded,
            )
        }
        waitForIdle()
        expanded.value = false
        waitForIdle()

        onAllNodesWithContentDescription("Remove").onFirst().performClick()
        waitForIdle()

        assertEquals(listOf(second), selectedItems.toList())
    }

    @Test
    fun repeatedItemsCanBeShownInAReorderableList() = runComposeUiTest {
        setContent {
            SearchableDropdown(
                items = listOf(first, first, second),
                itemContentConfig = SingleItemContentConfig.Default(defaultItem),
                dropdownConfig = DropdownConfig(reorderEnabled = true),
                expanded = mutableStateOf(true),
            )
        }
        waitForIdle()

        onAllNodesWithText("First").assertCountEquals(2)
        onNodeWithText("Second").assertExists()
    }

    private data class SameHash(val name: String) {
        override fun hashCode(): Int = 1
    }
}
