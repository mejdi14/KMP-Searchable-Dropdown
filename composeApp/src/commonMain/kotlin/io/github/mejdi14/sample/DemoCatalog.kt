package io.github.mejdi14.sample

import androidx.compose.runtime.Composable
import io.github.mejdi14.sample.demo.AnimationsDemo
import io.github.mejdi14.sample.demo.NoSearchDemo
import io.github.mejdi14.sample.demo.SearchPopupDemo
import io.github.mejdi14.sample.demo.SelectionLimitDemo
import io.github.mejdi14.sample.multipleDemo.BotSquadDemo
import io.github.mejdi14.sample.multipleDemo.MultipleCountryDemo
import io.github.mejdi14.sample.multipleDemo.PetRankingDemo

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
        subtitle = "Eleven ways to reveal and hide the popup",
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
        subtitle = "A mood picker for a short list",
        description = "Turn search off for short lists. Default items still take a custom avatar, a title and a subtitle.",
        content = { NoSearchDemo() },
    ),
    cardDemo(
        route = "multi_select",
        category = "Selection",
        title = "Multi-select",
        subtitle = "Picked bots iris out and land in the header",
        description = "Pick several bots. Each row closes like an iris, the gap collapses, and the bot reappears in the header with a circle opening outward. Remove a chip to send it back.",
        content = { BotSquadDemo() },
    ),
    cardDemo(
        route = "selection_limit",
        category = "Selection",
        title = "Selection limit",
        subtitle = "Choose three heroes for your party",
        description = "Set a maximum selection count. Once your party of three is full, the remaining heroes stop accepting picks.",
        content = { SelectionLimitDemo() },
    ),
    cardDemo(
        route = "reorder",
        category = "Selection",
        title = "Drag to reorder",
        subtitle = "Rank your favourite pets by dragging",
        description = "Search the pets by name or quirk, then long-press any result to drag it into your personal ranking.",
        content = { PetRankingDemo() },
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
    DropdownDemo(
        route = "file_menu",
        category = "Custom",
        title = "File menu",
        subtitle = "Nested items open in flyout panels",
        screen = { FileMenuPage() },
    ),
    DropdownDemo(
        route = "command_palette",
        category = "Custom",
        title = "Command palette",
        subtitle = "Key caps, grouped sections and file search",
        screen = { CommandPalettePage() },
    ),
    DropdownDemo(
        route = "pill_navbar",
        category = "Custom",
        title = "Pill navbar",
        subtitle = "A capsule that expands into a menu panel",
        screen = { PillNavbarPage() },
    ),
    DropdownDemo(
        route = "stack_picker",
        category = "Motion",
        title = "Stacked picker",
        subtitle = "Rows fan out from behind the selection",
        screen = { StackPickerPage() },
    ),
)
