package io.github.mejdi14.searchabledropdown

import androidx.compose.material.Text
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.runComposeUiTest
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SelectionSemanticsTest {

    @Test
    fun singleSelectRowsExposeWhetherTheyAreSelected() = runComposeUiTest {
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = SingleItemContentConfig.Default(
                    DefaultDropdownItem(title = Fruit::name, withIcon = false)
                ),
                selectedItem = mutableStateOf(banana),
                expanded = mutableStateOf(true),
            )
        }
        waitForIdle()

        onNode(hasText("Banana") and isSelectable()).assertIsSelected()
        onNode(hasText("Apple") and isSelectable()).assertIsNotSelected()
    }

    @Test
    fun customMultiSelectRowsWithTheDefaultSelectorExposeWhetherTheyAreChecked() = runComposeUiTest {
        setContent {
            SearchableDropdown(
                items = fruits,
                itemContentConfig = MultipleItemContentConfig.Custom(
                    content = { fruit, _, _ -> Text(fruit.name) },
                    header = { fruit, _, _ -> Text(fruit.name) },
                    options = MultipleItemOptions(useDefaultSelector = true),
                ),
                selectedItems = mutableStateListOf(banana),
                expanded = mutableStateOf(true),
            )
        }
        waitForIdle()

        onNode(hasText("Banana") and isToggleable()).assertIsOn()
        onNode(hasText("Apple") and isToggleable()).assertIsOff()
    }
}
