package io.github.mejdi14.sample

import androidx.compose.runtime.Composable
import io.github.mejdi14.sample.demo.AnimationsDemo
import io.github.mejdi14.sample.demo.NoSearchDemo
import io.github.mejdi14.sample.demo.SearchPopupDemo
import io.github.mejdi14.sample.demo.SelectionLimitDemo
import io.github.mejdi14.sample.multipleDemo.MultipleAgentDemo
import io.github.mejdi14.sample.multipleDemo.MultipleCountryDemo
import io.github.mejdi14.sample.multipleDemo.MultiplePeopleDemo

data class DropdownDemo(
    val route: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val screen: @Composable () -> Unit,
)

private fun cardDemo(
    route: String,
    category: String,
    title: String,
    subtitle: String,
    description: String,
    content: @Composable () -> Unit,
) = DropdownDemo(route, category, title, subtitle) {
    DemoPage(kicker = category, title = title, description = description, content = content)
}

val dropdownDemos: List<DropdownDemo> = listOf(
    DropdownDemo(
        route = "liquid_glass",
        category = "Custom",
        title = "Liquid glass",
        subtitle = "A refracting glass panel over a scrolling photo",
        screen = { LiquidGlassPage() },
    ),
    cardDemo(
        route = "animations",
        category = "Motion",
        title = "Reveal animations",
        subtitle = "Ten ways to reveal and hide the popup",
        description = "Pick a reveal and hide animation, then open the field to see it. Rows can stagger in one by one, and any Compose enter and exit transition works too.",
        content = { AnimationsDemo() },
    ),
    cardDemo(
        route = "search_header",
        category = "Search",
        title = "Search in the header",
        subtitle = "Type straight into the field itself",
        description = "The search field is hosted in the header, so opening the dropdown turns it into a command-palette style input.",
        content = { MultipleCountryDemo() },
    ),
    cardDemo(
        route = "search_popup",
        category = "Search",
        title = "Search in the popup",
        subtitle = "A search bar above the results",
        description = "The default: a search bar sits at the top of the popup and filters by name, ISO code and phone code.",
        content = { SearchPopupDemo() },
    ),
    cardDemo(
        route = "no_search",
        category = "Search",
        title = "No search",
        subtitle = "A plain, fast picker for short lists",
        description = "Turn search off entirely for short lists. Default items render a title, a subtitle and an initials avatar for free.",
        content = { NoSearchDemo() },
    ),
    cardDemo(
        route = "multi_select",
        category = "Selection",
        title = "Multi-select",
        subtitle = "Chips in the header, checkboxes in the list",
        description = "Select several items at once. Selected rows show a soft checkbox and the header collects them as removable chips.",
        content = { MultipleAgentDemo() },
    ),
    cardDemo(
        route = "selection_limit",
        category = "Selection",
        title = "Selection limit",
        subtitle = "Cap how many items can be picked",
        description = "Set a maximum selection count. Once the limit is reached, the remaining rows stop accepting new picks.",
        content = { SelectionLimitDemo() },
    ),
    cardDemo(
        route = "reorder",
        category = "Selection",
        title = "Drag to reorder",
        subtitle = "Long-press a row and drag it into place",
        description = "Search people by name or role, then long-press any result to drag it into the order you want.",
        content = { MultiplePeopleDemo() },
    ),
    DropdownDemo(
        route = "placement",
        category = "Layout",
        title = "Auto placement",
        subtitle = "Opens above or below, whichever fits",
        screen = { PlaygroundPage() },
    ),
    DropdownDemo(
        route = "profile_menu",
        category = "Custom",
        title = "Profile menu",
        subtitle = "A themed avatar menu with staggered items",
        screen = { ProfileMenuPage() },
    ),
)
