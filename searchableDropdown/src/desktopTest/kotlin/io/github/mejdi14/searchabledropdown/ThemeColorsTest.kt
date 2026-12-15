package io.github.mejdi14.searchabledropdown

import androidx.compose.material.Colors
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ThemeColorsTest {

    @Test
    fun unsetColorsFollowTheTheme() {
        assertEquals(RenderedColors(Color.White, Color.White), renderedColors(darkColors(), DropdownConfig()))
        assertEquals(RenderedColors(Color.Black, Color.Black), renderedColors(lightColors(), DropdownConfig()))
    }

    @Test
    fun contentStaysReadableOnExplicitBackgrounds() {
        val lightHeaderDarkPopup = DropdownConfig<Fruit>(
            headerBackgroundColor = Color(0xFFFAFAFA),
            contentBackgroundColor = Color(0xFF292929),
        )

        val expected = RenderedColors(header = Color.Black, row = Color.White)
        assertEquals(expected, renderedColors(darkColors(), lightHeaderDarkPopup))
        assertEquals(expected, renderedColors(lightColors(), lightHeaderDarkPopup))
    }

    @Test
    fun transparentBackgroundsKeepTheSurroundingContentColor() {
        val transparent = DropdownConfig<Fruit>(
            headerBackgroundColor = Color.Transparent,
            contentBackgroundColor = Color.Transparent,
        )

        assertEquals(RenderedColors(Color.White, Color.White), renderedColors(darkColors(), transparent))
    }

    private data class RenderedColors(val header: Color, val row: Color)

    private fun renderedColors(theme: Colors, config: DropdownConfig<Fruit>): RenderedColors {
        var header = Color.Unspecified
        var row = Color.Unspecified
        runComposeUiTest {
            setContent {
                MaterialTheme(theme) {
                    Surface {
                        SearchableDropdown(
                            items = listOf(apple),
                            itemContentConfig = SingleItemContentConfig.Custom(
                                content = { fruit, _ ->
                                    row = LocalContentColor.current
                                    Text(fruit.name)
                                },
                                header = { fruit, _ ->
                                    header = LocalContentColor.current
                                    Text(fruit.name)
                                },
                            ),
                            dropdownConfig = config,
                            selectedItem = mutableStateOf(apple),
                            expanded = mutableStateOf(true),
                        )
                    }
                }
            }
            waitForIdle()
        }
        return RenderedColors(header, row)
    }
}
