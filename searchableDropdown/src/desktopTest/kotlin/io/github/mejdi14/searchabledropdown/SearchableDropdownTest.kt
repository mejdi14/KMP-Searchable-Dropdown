package io.github.mejdi14.searchabledropdown

import androidx.compose.material.Text
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.search.SearchLocation
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class SearchableDropdownTest {

    private val singleDefault = SingleItemContentConfig.Default(
        DefaultDropdownItem(title = Fruit::name, withIcon = false)
    )

    @Test
    fun selectingAnItemUpdatesStateClosesThePopupAndNotifies() = runComposeUiTest {
        val selected = mutableStateOf<Fruit?>(null)
        val expanded = mutableStateOf(false)
        val listener = RecordingListener()
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = singleDefault,
                dropdownConfig = DropdownConfig(dropdownActionListener = listener),
                selectedItem = selected,
                expanded = expanded,
            )
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()
        onNodeWithText("Banana").performClick()
        waitForIdle()

        assertEquals(banana, selected.value)
        assertFalse(expanded.value)
        onNodeWithText("Apple").assertDoesNotExist()
        assertEquals(listOf("expanded=true", "select Banana", "expanded=false"), listener.events)
    }

    @Test
    fun disabledDropdownDoesNotOpen() = runComposeUiTest {
        val expanded = mutableStateOf(false)
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = singleDefault,
                enabled = false,
                expanded = expanded,
            )
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()

        assertFalse(expanded.value)
        onNodeWithText("Apple").assertDoesNotExist()
    }

    @Test
    fun typingInThePopupSearchFiltersByTheDefaultTitle() = runComposeUiTest {
        setContent {
            SearchableDropdown(items = fruits, itemContentConfig = singleDefault)
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()
        onNode(hasSetTextAction()).performTextInput("berry")
        waitForIdle()

        onNodeWithText("Blueberry").assertExists()
        onNodeWithText("Apple").assertDoesNotExist()
    }

    @Test
    fun headerSearchIsFocusedAsSoonAsTheDropdownOpens() = runComposeUiTest {
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = singleDefault,
                searchSettings = SearchSettings(searchLocation = SearchLocation.HEADER),
            )
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()
        onNode(hasSetTextAction()).assertIsFocused()
        onNode(hasSetTextAction()).performTextInput("che")
        waitForIdle()

        onNodeWithText("Cherry").assertExists()
        onNodeWithText("Banana").assertDoesNotExist()
    }

    @Test
    fun popupSearchIsNotFocusedByDefault() = runComposeUiTest {
        setContent {
            SearchableDropdown(items = fruits, itemContentConfig = singleDefault)
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()

        onNode(hasSetTextAction()).assertIsNotFocused()
    }

    @Test
    fun customRowsReceiveTheCurrentSelection() = runComposeUiTest {
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = SingleItemContentConfig.Custom(
                    content = { fruit, selected ->
                        Text(if (fruit == selected) "${fruit.name} selected" else fruit.name)
                    },
                ),
                selectedItem = mutableStateOf(banana),
            )
        }

        onNodeWithText("Banana selected").performClick()
        waitForIdle()

        onAllNodesWithText("Banana selected").assertCountEquals(2)
    }

    @Test
    fun tappingDefaultMultiSelectRowsFillsTheHoistedListUpToTheLimit() = runComposeUiTest {
        val selectedItems = mutableStateListOf<Fruit>()
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = MultipleItemContentConfig.Default(
                    defaultItemCustomization = DefaultDropdownItem(title = Fruit::name, withIcon = false),
                    options = MultipleItemOptions(selectionMaxCount = 1),
                ),
                searchSettings = SearchSettings(searchEnabled = false),
                selectedItems = selectedItems,
            )
        }

        onNodeWithText("Select an item").performClick()
        waitForIdle()
        onNodeWithText("Apple").performClick()
        waitForIdle()
        onNodeWithText("Banana").performClick()
        waitForIdle()

        assertEquals(listOf(apple), selectedItems)
    }
}
