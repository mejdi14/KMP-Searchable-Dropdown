<h1 align="center">KMP Searchable Dropdown</h1>

<p align="center">
  <a href="https://central.sonatype.com/artifact/io.github.mejdi14/KMP-Searchable-Dropdown">
    <img src="https://img.shields.io/maven-central/v/io.github.mejdi14/KMP-Searchable-Dropdown" alt="Maven Central" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="License: Apache 2.0" />
  </a>
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.7-4285F4" alt="Compose Multiplatform 1.7" />
  <img src="https://img.shields.io/badge/platforms-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web-lightgrey" alt="Platforms" />
</p>

A searchable dropdown for **Compose Multiplatform**: Android, iOS, Desktop (JVM) and Web (wasmJs).
Single or multi select, search in the header or in the popup, drag to reorder, eleven reveal animations,
and enough styling hooks to rebuild the dropdown from scratch.

<p align="center">
  <img src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/banner.webp" width="645" />
</p>

**[Try the demos in your browser →](https://mejdi14.github.io/KMP-Searchable-Dropdown/)**

## Installation

The library is published to Maven Central. Add it to your shared module:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.mejdi14:KMP-Searchable-Dropdown:2.0.0")
        }
    }
}
```

Requirements: Kotlin 2.1+, Compose Multiplatform 1.7+, Android `minSdk` 24.

| Target | Artifact |
|---|---|
| Android | `KMP-Searchable-Dropdown-android` |
| iOS (`iosArm64`, `iosSimulatorArm64`, `iosX64`) | `KMP-Searchable-Dropdown-ios*` |
| Desktop (JVM) | `KMP-Searchable-Dropdown-desktop` |
| Web (`wasmJs`) | `KMP-Searchable-Dropdown-wasm-js` |

Gradle picks the right artifact per target from the root coordinate above.

## Quick start

```kotlin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown

data class Person(val name: String, val job: String)

val people = listOf(
    Person("Arij", "Software engineer"),
    Person("Mejdi", "Software engineer"),
    Person("Sami", "Designer"),
)

@Composable
fun PersonPicker() {
    val selected = remember { mutableStateOf<Person?>(null) }

    SearchableDropdown(
        items = people,
        itemContentConfig = SingleItemContentConfig.Default(
            DefaultDropdownItem(title = Person::name, subtitle = Person::job)
        ),
        modifier = Modifier.fillMaxWidth(),
        searchSettings = SearchSettings(searchProperties = listOf(Person::name, Person::job)),
        selectedItem = selected,
    )
}
```

If you leave `searchProperties` empty, the default item's `title` and `subtitle` are searched.

## State and events

`SearchableDropdown` hoists its state, so you can read it and drive it from your own code:

| Parameter | Type | Purpose |
|---|---|---|
| `items` | `List<T>` | What the list shows. |
| `itemContentConfig` | `ItemContentConfig<T>` | Single or multi select, default or custom rows (see below). |
| `modifier` | `Modifier` | Applied to the header. The popup width follows the header width. |
| `enabled` | `Boolean` | When `false`, the header is dimmed and won't open. |
| `searchSettings` | `SearchSettings<T>` | Search behaviour and styling. |
| `dropdownConfig` | `DropdownConfig<T>` | Everything else: colours, shape, popup, animation, listeners. |
| `selectedItem` | `MutableState<T?>` | Single-select selection. |
| `selectedItems` | `SnapshotStateList<T>` | Multi-select selection. |
| `expanded` | `MutableState<Boolean>` | Whether the popup is open. Set it to open or close the dropdown yourself. |

For callbacks, pass a `DropdownActionListener` through `DropdownConfig`:

```kotlin
DropdownConfig(
    dropdownActionListener = object : DropdownActionListener<Person>() {
        override fun onExpandChange(expanded: Boolean) {}
        override fun onItemSelect(item: Person) {}
        override fun onItemDeselect(item: Person) {}
        override fun onDragStart(item: Person) {}
    },
    onReorder = { newOrder -> },
)
```

`SearchSettings.searchActionListener` reports the query as it is typed (`onSearchTextWatcher`) and the
matching items (`onSearchResults`).

## Keyboard

While the dropdown is open, the up and down arrows move through the items, Enter picks the highlighted one
and Escape closes the popup. This works from the search field as well as without search. Multi-select stays
open so you can keep picking.

With [sub items](#sub-items), Right or Enter opens the highlighted item's panel, Left goes back to the parent
and Escape closes one level at a time. Left and Right are mirrored in right-to-left layouts.

## Platform notes

- Everything works on all four targets.
- The `PopupAnimation.Pixels` reveal runs as a GPU shader on Android 13+, desktop and iOS. On web and on
  older Android versions it falls back to drawing the cells on the CPU.
- The Liquid glass page in the sample app is a demo, not part of the library.

## Migrating from 1.x

2.0 is a breaking release:

- The package moved from `org.example.dropdown` to `io.github.mejdi14.searchabledropdown`. Update your imports.
- `itemContentConfig` is now the second parameter, followed by the new `modifier`, `enabled`,
  `selectedItems` and `expanded` parameters. Call sites that use named arguments keep compiling.
- `DropdownActionListener` is generic (`DropdownActionListener<T>()`). `onExpandListener` is now
  `onExpandChange`, `onItemSelect` receives a typed item, `onItemDeselect` and `onDragStart(item)` were
  added, and the never-called `onLongPress` was removed.
- Colours you don't set now follow the Material theme instead of being fixed to white and black. The matching
  `Color` properties are nullable, and `null` means "follow the theme".
- `DropdownConfig.separationSpace` is a `Dp` (default `8.dp`) rather than raw pixels.
- The dropdown no longer adds a 10 dp spacer below itself.
- The chevron only pulses when `ToggleIcon.animateScale = true`, and `animateRotation = false` now snaps
  instead of animating.
- `SearchSettings.separator` is now drawn between the popup search field and the list. Pass
  `separator = {}` to hide it.
- Custom single-select rows receive the current selection as their second argument (it was always `null`).
- 1.1.0's Android artifact merged a stray launcher activity into apps. That is fixed.

---

# Demos

The sample app (`composeApp`) ships a gallery of demos. Run it on any target, or
[open it in the browser](https://mejdi14.github.io/KMP-Searchable-Dropdown/).

<!--
Adding a demo video: drop the file into demo/ and put
<img src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/<file>.gif" width="300" />
or a <video src="..." width="300" controls></video> tag on the line after the matching
demo-video marker.
-->

## Search

### Search in the popup
A search bar sits at the top of the popup and filters as you type.

<!-- demo-video: search_popup -->

### Search in the header
The search field lives in the header and takes focus when the dropdown opens, like a command palette.

<!-- demo-video: search_header -->

### No search
Turn search off entirely for short lists.

<!-- demo-video: no_search -->

## Selection

### Multi-select
Picked items animate out of the list and land in the header as chips.

<!-- demo-video: multi_select -->

### Selection limit
Cap how many items can be chosen. Once the limit is reached, the other rows stop accepting picks.

<!-- demo-video: selection_limit -->

### Drag to reorder
Long-press a row to drag it into a new position, with auto-scroll at the edges.

<!-- demo-video: reorder -->

## Motion

### Reveal animations
Eleven ways to reveal and hide the popup, including staggered item entrances.

<!-- demo-video: animations -->

### Stacked picker
Rows fan out from behind the selected card.

<!-- demo-video: stack_picker -->

## Layout

### Auto placement
Opens above or below the field, whichever fits, and scrolls itself into view when space is tight.

<!-- demo-video: placement -->

## Custom

### Liquid glass
A refracting glass panel over a photo backdrop (real backdrop refraction on Android via AGSL).

<!-- demo-video: liquid_glass -->

### Profile menu
A themed avatar menu with staggered items and a sun/moon theme toggle.

<!-- demo-video: profile_menu -->

### File menu
A compact File button whose Share and Export items open nested flyout panels.

<!-- demo-video: file_menu -->

### Command palette
Grouped sections, live file search and a toast on run.

<!-- demo-video: command_palette -->

### Pill navbar
A compact capsule that expands into a searchable list.

<!-- demo-video: pill_navbar -->

---

# Configuration reference

## `SearchSettings`

| Field | Type | Default | Description |
|---|---|---|---|
| `searchEnabled` | `Boolean` | `true` | Whether search is shown at all. |
| `searchProperties` | `List<KProperty1<T, *>>` | `emptyList()` | Properties matched against the query. Empty falls back to the default item's title and subtitle, then `toString()`. |
| `separator` | `@Composable () -> Unit` | hairline | Drawn between the popup search field and the list. |
| `searchIcon` | `SearchIcon` | `SearchIcon()` | The magnifier icon (drawable, tint, size). |
| `clearSearchIcon` | `SearchIcon` | cross icon | The icon that clears the query. |
| `searchInput` | `SearchInput` | `SearchInput()` | Placeholder, text colour and keyboard options. |
| `searchType` | `SearchType` | `CONTAINS` | `CONTAINS`, `EXACT`, `STARTS_WITH`, `ENDS_WITH` or `REGEX`. An invalid regex matches nothing. |
| `ignoreCase` | `Boolean` | `true` | Case-insensitive matching. |
| `searchLocation` | `SearchLocation` | `POPUP` | `POPUP` puts the field above the results, `HEADER` puts it in the header. |
| `searchActionListener` | `SearchActionListener<T>` | no-op | Query and result callbacks. |
| `focusSearchOnOpen` | `Boolean` | `true` for `HEADER`, `false` for `POPUP` | Focus the search field as soon as the dropdown opens. |

## `DropdownConfig`

| Field | Type | Default | Description |
|---|---|---|---|
| `headerBackgroundColor` | `Color?` | theme surface | Background of the header. |
| `headerHeight` | `Dp` | `60.dp` | Height of the header row. |
| `contentBackgroundColor` | `Color?` | theme surface | Background of the popup card. |
| `shape` | `Shape` | `RoundedCornerShape(20.dp)` | Shape of the header and the popup. |
| `maxHeight` | `Dp` | `300.dp` | Maximum popup height. |
| `dropdownShadow` | `DropdownShadow` | `DropdownShadow(shape)` | Shadow on/off, elevation and shape. |
| `horizontalPadding` | `Dp` | `30.dp` | Horizontal padding in the header and the rows. |
| `headerPlaceholder` | `@Composable () -> Unit` | "Select an item" | Shown while nothing is selected. |
| `withItemSelection` | `Boolean` | `true` | Whether tapping a row selects it (single select). |
| `separationSpace` | `Dp` | `8.dp` | Gap between the header and the popup. |
| `popupPlacement` | `PopupPlacement` | `AUTO` | `AUTO`, `BELOW` or `ABOVE`. |
| `autoScrollToFit` | `Boolean` | `true` | Scrolls the header into view so the popup has room. |
| `fillHeightWhenKeyboardOpen` | `Boolean` | `false` | Let the popup fill the space above the keyboard. |
| `toggleIcon` | `ToggleIcon` | `ToggleIcon()` | The chevron and its rotation and pulse animations. |
| `itemSeparator` | `DropdownItemSeparator` | hidden | Divider between rows. |
| `showScrollIndicator` | `Boolean` | `true` | Thin scroll indicator inside the list. |
| `scrollIndicatorColor` | `Color` | `Color(0x66888888)` | Colour of that indicator. |
| `borderBrush` | `Brush?` | `null` | Optional border on the header and the popup. |
| `borderWidth` | `Dp` | `1.dp` | Width of that border. |
| `emptySearchPlaceholder` | `@Composable () -> Unit` | "No results found" | Shown when the search matches nothing. |
| `footer` | `@Composable () -> Unit` | `{}` | Pinned footer at the bottom of the popup. |
| `headerTrailing` | `(@Composable (expanded, onToggle) -> Unit)?` | `null` | Replaces the chevron / clear slot. |
| `dropdownActionListener` | `DropdownActionListener<T>` | no-op | Open, close, select, deselect and drag callbacks. |
| `reorderEnabled` | `Boolean` | `false` | Long-press drag to reorder. |
| `dragTintColor` | `Color?` | `null` | Row tint while dragging. Defaults to a shade of the popup colour. |
| `showDragIcon` | `Boolean` | `false` | Show a drag handle on the dragged row. |
| `dragIndicatorIcon` | `@Composable () -> Unit` | `DragHandleIcon()` | That drag handle. |
| `reorderKey` | `(T) -> Any` | `hashCode()` | Stable key per item, used for reordering and animations. Repeated keys are told apart automatically. |
| `onReorder` | `(List<T>) -> Unit` | `{}` | Called with the new order after a drag. |
| `popupWidth` | `Dp?` | `null` | Fixed popup width. Defaults to the header width. |
| `popupHorizontalAlignment` | `Alignment.Horizontal` | `Start` | Aligns the popup against the header. |
| `popupOffset` | `DpOffset` | `DpOffset.Zero` | Nudges the popup from its computed position. |
| `selectedItemBackgroundColor` | `Color` | `Color(0x1F808080)` | Highlight behind the selected row. |
| `highlightedItemBackgroundColor` | `Color?` | 10% of the content colour | Highlight behind the row reached with the arrow keys. |
| `dismissOnOutsideTap` | `Boolean` | `true` | Tapping outside closes the popup. |
| `popupAnimation` | `PopupAnimation` | `None` | How the popup reveals and hides. |
| `contentContainer` | `(@Composable (Modifier, content) -> Unit)?` | `null` | Wrap the popup card in your own container. |
| `subItemsConfig` | `SubItemsConfig<T>?` | `null` | Lets items open nested panels. See [Sub items](#sub-items). |

## Colours and dark themes

Colours you leave unset come from the Material (`androidx.compose.material`) theme: the header and the popup
use its `surface` colour, and text, icons and separators pick a colour that is readable on top. If you set
a background yourself, the content colour adapts to it. Material 3 apps should set
`headerBackgroundColor` and `contentBackgroundColor`, for example to `MaterialTheme.colorScheme.surface`.

## Popup animations

Set `DropdownConfig(popupAnimation = …)`:

| Animation | Effect |
|---|---|
| `PopupAnimation.None` | No transition. |
| `Fade(durationMillis)` | Cross-fades in and out. |
| `Slide(offset, durationMillis)` | Slides in from the anchored edge. |
| `Scale(initialScale, durationMillis)` | Scales out of the field. |
| `Expand(durationMillis)` | Expands vertically. |
| `Unfold(durationMillis)` | Folds open around the X axis. |
| `Circular(durationMillis)` | Circular clip reveal. |
| `Pixels(tint, cellSize, enterMillis, exitMillis)` | Tinted pixels sweep in from the field and resolve into the popup. |
| `Stairs(…)` | Items step in one after another. |
| `Cascade(…)` | Items cascade in with a longer offset. |
| `Flip(…)` | Items flip in one by one. |
| `Custom(enter, exit)` | Any Compose `EnterTransition` / `ExitTransition`. |

```kotlin
DropdownConfig(
    popupAnimation = PopupAnimation.Cascade(stepMillis = 70, itemDurationMillis = 450)
)
```

## Sub items

Set `DropdownConfig(subItemsConfig = …)` to let items open more items in flyout panels, to any depth. Tell the
library where an item's children are, and it handles the rest:

```kotlin
data class MenuEntry(
    val label: String,
    val enabled: Boolean = true,
    val children: List<MenuEntry> = emptyList(),
)

val menuEntries = listOf(
    MenuEntry("New file"),
    MenuEntry("Share", children = listOf(MenuEntry("Copy link"), MenuEntry("Message", enabled = false))),
    MenuEntry("Export", children = listOf(MenuEntry("PDF"), MenuEntry("Markdown"))),
)

@Composable
fun FileMenu() {
    SearchableDropdown(
        items = menuEntries,
        itemContentConfig = SingleItemContentConfig.Default(DefaultDropdownItem(title = MenuEntry::label)),
        dropdownConfig = DropdownConfig(
            popupWidth = 220.dp,
            subItemsConfig = SubItemsConfig(
                subItems = { it.children },
                itemEnabled = { it.enabled },
                panelWidth = 220.dp,
            ),
        ),
    )
}
```

Panels open on hover with a mouse, on tap with touch, and from the [keyboard](#keyboard).

| Field | Type | Default | Description |
|---|---|---|---|
| `subItems` | `(T) -> List<T>` | required | The children of an item. An empty list makes it a regular item. |
| `itemEnabled` | `(T) -> Boolean` | `{ true }` | Disabled rows are dimmed and can't be picked or opened. |
| `startsGroup` | `(T) -> Boolean` | `{ false }` | Draws a divider above the item. Hidden while searching. |
| `highlightColor` | `(T) -> Color?` | `{ null }` | Highlight colour for an item. `null` uses `highlightedItemBackgroundColor`. |
| `highlightShape` | `Shape` | `RoundedCornerShape(10.dp)` | Shape of the highlight that slides between rows. |
| `panelWidth` | `Dp?` | `null` | Width of the nested panels. Defaults to the parent panel's width. |
| `panelSpacing` | `Dp` | `4.dp` | Gap between a panel and its parent. |
| `openDelayMillis` | `Int` | `80` | How long to hover an item before its panel opens. |
| `closeDelayMillis` | `Int` | `250` | How long a panel stays open after the pointer moves to another row. |
| `animationMillis` | `Int` | `260` | Duration of the panel animation. |
| `expandIndicator` | `@Composable (item: T, expanded: Boolean) -> Unit` | chevron | Drawn at the end of rows that have children. |

- Items with children only open their panel. They are never selected.
- Search covers every level and lists the matches together.
- Panels open beside their parent, flip to the other side when there is no room, and overlay the parent when
  neither side fits. If the header is wide, set `popupWidth` and `panelWidth` to leave room beside the popup.
- `maxHeight` caps each panel as well as the popup.
- Selection compares items by equality, so equal items under two parents share their selected state. Give them
  an id to tell them apart.
- Keep the `items` list stable, for example with `remember` or data classes. Changing it closes the open panels.

## Item content

`ItemContentConfig` picks the selection mode and how rows are drawn.

### Single select, default rows

```kotlin
SingleItemContentConfig.Default(
    defaultItem = DefaultDropdownItem(
        title = Person::name,
        subtitle = Person::job,
        withIcon = true,
    )
)
```

<img src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/output_demo.gif" height="500" />

### Single select, custom rows

```kotlin
SingleItemContentConfig.Custom(
    content = { person, selected -> },
    header = { person, selected -> },
)
```

`selected` is the current selection, so a row can compare itself with it. If you omit `header`, the header
reuses `content`.

### Multi select, default rows

```kotlin
MultipleItemContentConfig.Default(
    defaultItemCustomization = DefaultDropdownItem(title = Person::name, subtitle = Person::job),
    options = MultipleItemOptions(selectionMaxCount = 3),
)
```

The whole row toggles selection. Selected items show up as removable chips in the header, and are
available in `selectedItems`.

<img src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/output.gif" height="500" />

### Multi select, custom rows

```kotlin
MultipleItemContentConfig.Custom(
    content = { person, isSelected, selectListener ->
        // call selectListener.onSelect(person) or onDeselect(person)
    },
    header = { person, _, removeListener ->
        // call removeListener.onRemove(person) from your chip
    },
    options = MultipleItemOptions(selectionMaxCount = 5),
)
```

### `MultipleItemOptions`

| Field | Type | Default | Description |
|---|---|---|---|
| `selectionMaxCount` | `Int?` | `null` | Caps how many items can be selected. |
| `useDefaultSelector` | `Boolean` | `false` | For custom rows: wrap them with the built-in selector and make the row toggle. |
| `defaultSelectorPosition` | `DefaultSelectorPosition` | `START` | Puts the selector at the start or the end of the row. |
| `defaultCheckboxParams` | `CheckboxParams` | `CheckboxParams()` | Colours and size of the default selector. |
| `selectedIcon` | `(@Composable (selected: Boolean) -> Unit)?` | `null` | Your own selector icon. |
| `highlightSelectedBackground` | `Boolean` | `true` | Whether selected rows get a background. |
| `selectedBackgroundColor` | `Color` | `Color(0x1F808080)` | That background colour. |
| `selectedBackgroundShape` | `Shape` | `RoundedCornerShape(14.dp)` | Shape of that background. |
| `selectionAnimation` | `SelectionAnimation` | `None` | `CircularTransfer()` irises the picked row into a header chip. |

---

## Running the sample

| Target | How |
|---|---|
| Android | Run the `composeApp` configuration from Android Studio. |
| iOS | Open `iosApp/iosApp.xcodeproj` in Xcode and run. |
| Desktop | `./gradlew :composeApp:run` |
| Web | `./gradlew :composeApp:wasmJsBrowserDevelopmentRun` |

The build uses Gradle 8.9, which needs JDK 17 or 21. If your default JDK is newer, point `JAVA_HOME`
at Android Studio's bundled JDK. The Xcode build phase does this automatically when `JAVA_HOME` is unset.

Library tests: `./gradlew :searchableDropdown:desktopTest`.

## Contributing

Issues and pull requests are welcome on the
[issue tracker](https://github.com/mejdi14/KMP-Searchable-Dropdown/issues).
Release steps are in [RELEASING.md](RELEASING.md).

## Author

**Mejdi Hafiane**: [GitHub](https://github.com/mejdi14) · [Twitter](https://twitter.com/mejdi141)

If this library helped you, please ⭐️ the repository.

## License

```
Copyright 2025 Mejdi Hafiane

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
