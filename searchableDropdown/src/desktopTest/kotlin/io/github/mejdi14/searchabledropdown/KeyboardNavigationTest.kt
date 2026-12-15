package io.github.mejdi14.searchabledropdown

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.SelectionAnimation
import io.github.mejdi14.searchabledropdown.data.search.SearchLocation
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class KeyboardNavigationTest {

    private val selected = mutableStateOf<Fruit?>(null)
    private val selectedItems = mutableStateListOf<Fruit>()
    private val expanded = mutableStateOf(false)
    private val defaultItem = DefaultDropdownItem(title = Fruit::name, withIcon = false)
    private val popupSearch = SearchSettings<Fruit>(focusSearchOnOpen = true)
    private val headerSearch = SearchSettings<Fruit>(searchLocation = SearchLocation.HEADER)

    @Test
    fun arrowsAndEnterPickAnItemFromThePopupSearch() = runComposeUiTest {
        showSingleSelect(popupSearch)
        open()

        pressInSearch(listOf(Key.DirectionDown, Key.DirectionDown, Key.DirectionUp, Key.DirectionDown, Key.Enter))

        assertEquals(banana, selected.value)
        assertFalse(expanded.value)
    }

    @Test
    fun arrowsAndEnterPickAFilteredItemFromTheHeaderSearch() = runComposeUiTest {
        showSingleSelect(headerSearch)
        open()
        onNode(hasSetTextAction()).performTextInput("berry")
        waitForIdle()

        pressInSearch(listOf(Key.DirectionDown, Key.Enter))

        assertEquals(blueberry, selected.value)
        assertFalse(expanded.value)
    }

    @Test
    fun arrowsAndEnterWorkWhenSearchIsDisabled() = runComposeUiTest {
        showSingleSelect(SearchSettings(searchEnabled = false))
        open()

        onNode(isPopup()).performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.Enter) }
        waitForIdle()

        assertEquals(apple, selected.value)
    }

    @Test
    fun navigationStartsFromTheSelectedItem() = runComposeUiTest {
        selected.value = banana
        showSingleSelect(popupSearch)
        onNodeWithText("Banana").performClick()
        waitForIdle()

        pressInSearch(listOf(Key.DirectionDown, Key.Enter))

        assertEquals(cherry, selected.value)
    }

    @Test
    fun enterWithoutAHighlightSelectsNothing() = runComposeUiTest {
        showSingleSelect(popupSearch)
        open()

        pressInSearch(listOf(Key.Enter))

        assertEquals(null, selected.value)
        assertTrue(expanded.value)
    }

    @Test
    fun escapeClosesTheHeaderSearch() = runComposeUiTest {
        showSingleSelect(headerSearch)
        open()

        pressInSearch(listOf(Key.Escape))

        assertFalse(expanded.value)
    }

    @Test
    fun rowsThatCannotBeSelectedAreNotActivated() = runComposeUiTest {
        showSingleSelect(popupSearch, DropdownConfig(withItemSelection = false))
        open()

        pressInSearch(listOf(Key.DirectionDown, Key.Enter))

        assertEquals(null, selected.value)
        assertTrue(expanded.value)
    }

    @Test
    fun multiSelectTogglesAndStaysOpen() = runComposeUiTest {
        showMultiSelect(SelectionAnimation.None)
        open()

        pressInSearch(listOf(Key.DirectionDown, Key.Enter, Key.DirectionDown, Key.Enter, Key.DirectionUp, Key.Enter))

        assertEquals(listOf(banana), selectedItems.toList())
        assertTrue(expanded.value)
    }

    @Test
    fun itemsTransferredToTheHeaderAreSkipped() = runComposeUiTest {
        selectedItems.add(apple)
        showMultiSelect(SelectionAnimation.CircularTransfer())
        expanded.value = true
        waitForIdle()

        pressInSearch(listOf(Key.DirectionDown, Key.Enter))

        assertEquals(listOf(apple, banana), selectedItems.toList())
    }

    @Test
    fun theHighlightedItemIsScrolledIntoView() = runComposeUiTest {
        val manyFruits = List(40) { Fruit("Fruit $it", "Red") }
        showSingleSelect(popupSearch, items = manyFruits)
        open()

        repeat(30) { pressInSearch(listOf(Key.DirectionDown)) }
        onNodeWithText("Fruit 29").assertIsDisplayed()

        repeat(25) { pressInSearch(listOf(Key.DirectionUp)) }
        onNodeWithText("Fruit 4").assertIsDisplayed()
    }

    @Test
    fun enterOpensAndPicksWithoutReopening() = runComposeUiTest {
        showSingleSelect(SearchSettings(searchEnabled = false))
        onRoot().performKeyInput { pressKey(Key.Tab); pressKey(Key.Enter) }
        waitForIdle()
        assertTrue(expanded.value)

        onNode(isPopup()).performKeyInput { pressKey(Key.DirectionDown); pressKey(Key.Enter) }
        waitForIdle()

        assertEquals(apple, selected.value)
        assertFalse(expanded.value)
    }

    private fun ComposeUiTest.showSingleSelect(
        searchSettings: SearchSettings<Fruit>,
        dropdownConfig: DropdownConfig<Fruit> = DropdownConfig(),
        items: List<Fruit> = fruits,
    ) = setContent {
        SearchableDropdown(
            items = items,
            itemContentConfig = SingleItemContentConfig.Default(defaultItem),
            searchSettings = searchSettings,
            dropdownConfig = dropdownConfig,
            selectedItem = selected,
            expanded = expanded,
        )
    }

    private fun ComposeUiTest.showMultiSelect(animation: SelectionAnimation) = setContent {
        SearchableDropdown(
            items = fruits,
            itemContentConfig = MultipleItemContentConfig.Default(
                defaultItem,
                MultipleItemOptions(selectionAnimation = animation),
            ),
            searchSettings = popupSearch,
            selectedItems = selectedItems,
            expanded = expanded,
        )
    }

    private fun ComposeUiTest.open() {
        onNodeWithText("Select an item").performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.pressInSearch(keys: List<Key>) {
        onNode(hasSetTextAction()).performKeyInput { keys.forEach { pressKey(it) } }
        waitForIdle()
    }
}
