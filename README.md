<h1 align="center">Welcome to KMP Searchable Dropdown 👋</h1>

<p align="center">
  <a href="https://developer.android.com/guide/topics/manifest/uses-sdk-element">
    <img src="https://img.shields.io/badge/API-15%2B-blue.svg?style=flat" alt="Minimum API Level" />
  </a>
  <a href="https://maven-badges.herokuapp.com/maven-central/com.example/your-library">
    <img src="https://maven-badges.herokuapp.com/maven-central/com.example/your-library/badge.svg" alt="Maven Central" />
  </a>
  <a href="https://opensource.org/licenses/MIT">
    <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License: MIT" />
  </a>
  <a href="https://android-arsenal.com/">
    <img src="https://img.shields.io/badge/Android%20Arsenal-Searchable%20Dropdown-green.svg?style=flat" alt="Android Arsenal" />
  </a>
</p>

A searchable dropdown for **Compose Multiplatform** — Android, iOS, Desktop (JVM) and Web (wasmJs).
Single or multi select, search in the header or in the popup, drag to reorder, ten reveal animations,
and enough styling hooks to rebuild the dropdown from scratch.

## ✨ Demo

<div style="display: flex; justify-content: center; align-items: center;">
  <img 
    src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/banner.webp"
    height="500"
    width="645"
    style="margin-right: 20px;"
  />

</div>



## Installation

Add this to your module's `build.gradle` file (make sure the version matches the JitPack badge
above):

```gradle
dependencies {
	...
	implementation("io.github.mejdi14:KMP-Searchable-Dropdown:1.1.0")
}
```

## :fire:How to use

``` kotlin
/* use your own list of objects
here I used this Data Class as an example:
data class People(
    val name: String,
    val photo: DrawableResource,
    val job: String
)
*/
val people = listOf(
    People("Arij", Res.drawable.student2, "Software engineer"),
    People("Mejdi", Res.drawable.student1, "Software engineer"),
    People("Sami", Res.drawable.student3, "Designer"),
    )
    SearchableDropdown(
        items = people,
        searchSettings = SearchSettings(
            searchProperties = listOf(
                People::name,
                People::job,
            )
        ),
        dropdownConfig = DropdownConfig(shape = RoundedCornerShape(8.dp)),
        itemContentConfig = ItemContentConfig.Default(DefaultDropdownItem<Student>(title = Student::name)),
        ),
    )
```

---

# 🎬 Demos

The sample app (`composeApp`) ships a gallery of demos — run it on any target to try them live.

> **📹 Adding a demo video:** drop the file into `demo/` and replace the placeholder line under the
> matching heading with either
> `<img src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/<file>.gif" width="300" />`
> for a GIF, or a `<video src="..." width="300" controls></video>` tag for an mp4.
> The `<!-- demo-video: <route> -->` comments mark each slot.

## Search

### Search in the popup
A search bar sits at the top of the popup and filters as you type.

<!-- demo-video: search_popup -->
_🎥 Video coming soon_

### Search in the header
The search field is hosted in the header itself, turning the dropdown into a command-palette style input.

<!-- demo-video: search_header -->
_🎥 Video coming soon_

### No search
Turn search off entirely for short lists.

<!-- demo-video: no_search -->
_🎥 Video coming soon_

## Selection

### Multi-select
Picked items animate out of the list and land in the header as chips.

<!-- demo-video: multi_select -->
_🎥 Video coming soon_

### Selection limit
Cap how many items can be chosen; the rest stop accepting picks once the limit is reached.

<!-- demo-video: selection_limit -->
_🎥 Video coming soon_

### Drag to reorder
Long-press any row to drag it into a new position, with auto-scroll at the edges.

<!-- demo-video: reorder -->
_🎥 Video coming soon_

## Motion

### Reveal animations
Ten ways to reveal and hide the popup, including staggered item entrances.

<!-- demo-video: animations -->
_🎥 Video coming soon_

## Layout

### Auto placement
Opens above or below the field — whichever fits — and scrolls itself into view when space is tight.

<!-- demo-video: placement -->
_🎥 Video coming soon_

## Custom

### Liquid glass
A refracting glass panel over a photo backdrop (real backdrop refraction on Android via AGSL).

<!-- demo-video: liquid_glass -->
_🎥 Video coming soon_

### Profile menu
A themed avatar menu with staggered items and a sun/moon theme toggle.

<!-- demo-video: profile_menu -->
_🎥 Video coming soon_

### Command palette
Grouped sections, live file search and a toast on run.

<!-- demo-video: command_palette -->
_🎥 Video coming soon_

### Pill navbar
A compact capsule that expands into a searchable list.

<!-- demo-video: pill_navbar -->
_🎥 Video coming soon_

---

Search Settings
-----

## Fields Table for `SearchSettings`

| Field                  | Type                        | Default Value                              | Description                                                                 |
|------------------------|-----------------------------|--------------------------------------------|-----------------------------------------------------------------------------|
| `searchEnabled`        | `Boolean`                   | `true`                                     | Whether search is enabled (also controls its visibility).                   |
| `searchProperties`     | `List<KProperty1<T, *>>`    | `emptyList()`                              | The properties of your object that are searched.                            |
| `separator`            | `@Composable () -> Unit`    | `{ SearchSeparator() }`                    | Separator drawn between the search field and the items.                     |
| `searchIcon`           | `SearchIcon`                | `SearchIcon()`                             | The magnifier icon (drawable, tint, size).                                  |
| `clearSearchIcon`      | `SearchIcon`                | `SearchIcon(cross_icon, Color(0xFF9E9E9E))` | The icon that clears the current query.                                     |
| `searchInput`          | `SearchInput`               | `SearchInput()`                            | Placeholder, text colour, keyboard options for the input.                   |
| `searchType`           | `SearchType`                | `SearchType.CONTAINS`                      | Matching strategy (`CONTAINS`, `STARTS_WITH`, …).                           |
| `ignoreCase`           | `Boolean`                   | `true`                                     | Whether matching is case-insensitive.                                       |
| `searchLocation`       | `SearchLocation`            | `SearchLocation.POPUP`                     | `POPUP` puts the field above the results, `HEADER` puts it in the field.     |
| `searchActionListener` | `SearchActionListener<T>`   | no-op                                      | Callbacks for query changes and match results.                              |

Dropdown Config
-----

## Fields Table for `DropdownConfig`

| Field                        | Type                                                        | Default                       | Description                                                            |
|------------------------------|-------------------------------------------------------------|-------------------------------|------------------------------------------------------------------------|
| `headerBackgroundColor`      | `Color`                                                     | `Color.White`                 | Background of the closed header.                                       |
| `headerHeight`               | `Dp`                                                        | `60.dp`                       | Height of the header row.                                              |
| `contentBackgroundColor`     | `Color`                                                     | `Color.White`                 | Background of the popup card.                                          |
| `shape`                      | `Shape`                                                     | `RoundedCornerShape(20.dp)`   | Shape of both the header and the popup.                                |
| `maxHeight`                  | `Dp`                                                        | `300.dp`                      | Maximum height of the popup.                                           |
| `dropdownShadow`             | `DropdownShadow`                                            | `DropdownShadow(shape)`       | Shadow elevation and shape.                                            |
| `horizontalPadding`          | `Dp`                                                        | `30.dp`                       | Horizontal padding inside the header and the rows.                     |
| `headerPlaceholder`          | `@Composable () -> Unit`                                    | `{ Text(…) }`                 | Shown while nothing is selected.                                       |
| `withItemSelection`          | `Boolean`                                                   | `true`                        | Whether tapping a row selects it (single select).                      |
| `separationSpace`            | `Int`                                                       | `20`                          | Gap in **pixels** between the header and the popup.                    |
| `popupPlacement`             | `PopupPlacement`                                            | `AUTO`                        | `AUTO`, `BELOW` or `ABOVE`.                                            |
| `autoScrollToFit`            | `Boolean`                                                   | `true`                        | Scrolls the header into view so the popup has room.                    |
| `fillHeightWhenKeyboardOpen` | `Boolean`                                                   | `false`                       | Let the popup fill the space left above the keyboard.                  |
| `toggleIcon`                 | `ToggleIcon`                                                | `ToggleIcon()`                | The chevron, including its rotation animation.                         |
| `itemSeparator`              | `DropdownItemSeparator`                                     | `DropdownItemSeparator()`     | Divider drawn between rows.                                            |
| `showScrollIndicator`        | `Boolean`                                                   | `true`                        | Thin scroll indicator inside the list.                                 |
| `scrollIndicatorColor`       | `Color`                                                     | `Color(0x66888888)`           | Colour of the indicator thumb.                                         |
| `borderBrush`                | `Brush?`                                                    | `null`                        | Optional gradient border on the header and the popup.                  |
| `borderWidth`                | `Dp`                                                        | `1.dp`                        | Width of that border.                                                  |
| `emptySearchPlaceholder`     | `@Composable () -> Unit`                                    | `{ EmptySearchPlaceholder() }`| Shown when the search returns nothing.                                 |
| `footer`                     | `@Composable () -> Unit`                                    | `{}`                          | Pinned footer at the bottom of the popup.                              |
| `headerTrailing`             | `(@Composable (expanded, onToggle) -> Unit)?`               | `null`                        | Replaces the default chevron / clear slot.                             |
| `dropdownActionListener`     | `DropdownActionListener`                                    | default                       | Open, close and item-select callbacks.                                 |
| `reorderEnabled`             | `Boolean`                                                   | `false`                       | Long-press drag to reorder the list.                                   |
| `dragTintColor`              | `Color?`                                                    | `null`                        | Row tint while a row is being dragged.                                 |
| `showDragIcon`               | `Boolean`                                                   | `false`                       | Show a drag handle on the dragged row.                                 |
| `dragIndicatorIcon`          | `@Composable () -> Unit`                                    | `{ DragHandleIcon() }`        | That drag handle.                                                      |
| `reorderKey`                 | `(T) -> Any`                                                | `{ it.hashCode() }`           | Stable key used while reordering.                                      |
| `onReorder`                  | `(List<T>) -> Unit`                                         | `{}`                          | Called with the new order after a drag.                                |
| `popupWidth`                 | `Dp?`                                                       | `null`                        | Fixed popup width; defaults to the header width.                       |
| `popupHorizontalAlignment`   | `Alignment.Horizontal`                                      | `Start`                       | Aligns the popup against the header.                                   |
| `popupOffset`                | `DpOffset`                                                  | `DpOffset.Zero`               | Nudges the popup from its computed position.                           |
| `selectedItemBackgroundColor`| `Color`                                                     | `Color.Gray`                  | Highlight behind the selected row.                                     |
| `dismissOnOutsideTap`        | `Boolean`                                                   | `true`                        | Tapping outside closes the popup.                                      |
| `popupAnimation`             | `PopupAnimation`                                            | `PopupAnimation.None`         | How the popup reveals and hides.                                       |
| `contentContainer`           | `(@Composable (Modifier, content) -> Unit)?`                | `null`                        | Wrap the popup card in your own container.                             |

Popup Animations
-----

Set `DropdownConfig(popupAnimation = …)` to pick how the popup appears and disappears.

| Animation                 | Effect                                                            |
|---------------------------|-------------------------------------------------------------------|
| `PopupAnimation.None`     | No transition.                                                     |
| `Fade(durationMillis)`    | Cross-fades in and out.                                            |
| `Slide(offset, duration)` | Slides in from the anchored edge.                                  |
| `Scale(initialScale, …)`  | Scales out of the field.                                           |
| `Expand(duration)`        | Expands vertically.                                                |
| `Unfold(duration)`        | Folds open around the X axis.                                      |
| `Circular(duration)`      | Circular clip reveal.                                              |
| `Pixels(tint, cellSize, …)` | Tinted pixels sweep in from the field and resolve into the popup (AGSL shader on Android 13+, Skia on desktop). |
| `Stairs(…)`               | Items step in one after another.                                   |
| `Cascade(…)`              | Items cascade in with a longer offset.                             |
| `Flip(…)`                 | Items flip in one by one.                                          |
| `Custom(enter, exit)`     | Any Compose `EnterTransition` / `ExitTransition` you like.         |

```kotlin
DropdownConfig(
    popupAnimation = PopupAnimation.Cascade(stepMillis = 70, itemDurationMillis = 450)
)
```

ItemContentConfig Guide
-----


The ItemContentConfig class (and its subtypes) allows you to configure how items in your dropdown are displayed. Depending on your use case, you can choose:

Single Item Selection – Only one item can be chosen.
Multi-Item Selection – Multiple items can be chosen at once.
Within each selection mode, there are two approaches to rendering items:

Default Content: Use a predefined layout with minimal setup.
Custom Content: Fully control the composable layout of your items (and optionally the header).
Below, you’ll find an overview of each approach in a format similar to the one shown for single-item usage.

## Single Item Selection
### Default Content
If you want a quick, predefined appearance (title, optional subtitle, and optional icon), you can pass a DefaultDropdownItem to a Default configuration. This is the easiest way to get started—just map the fields (e.g., title, subtitle) to your data’s properties.
<img 
    src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/output_demo.gif"
    height="500"
    width="255"
    style="margin-right: 20px;"
  />

``` kotlin
val defaultConfig = SingleItemContentConfig.Default(
    defaultItem = DefaultDropdownItem(
        title = Person::name,
        subtitle = Person::job,
        withIcon = true
    )
)
```
<p align="center"> <img src="https://github.com/mejdi14/KMP-Searchable-Dropdown/blob/main/demo/demo_image.jpg" alt="Default Content Demo" width="400" /> </p>
Tip: You can hide the subtitle or the icon if you don’t need them by simply not providing those properties.

### Custom Content
For maximum flexibility, use Custom. You’ll define a composable function for the content (how each item appears) and optionally a separate header layout (how the selected item is shown in the closed dropdown state).

``` kotlin
val customConfig = SingleItemContentConfig.Custom(
    content = { person, _ ->
        // Define each item's row layout here
    },
    header = { person, _ ->
        // Define how to show the selected item in the header
    }
)
```

Key Point: If you omit the header parameter, it will use the same composable as content. This is perfect when you want both the dropdown items and the header to look the same.

## Multi-Item Selection
###  Default Content (Multi)
Multi-selection also supports a Default approach. You can still provide something like a DefaultDropdownItem for consistency, but with multiple selections in mind. Additionally, you can tweak multi-selection options—such as the maximum number of items a user can select or whether to show a built-in checkbox.

<img 
    src="https://raw.githubusercontent.com/mejdi14/KMP-Searchable-Dropdown/main/demo/output.gif"
    height="500"
    width="455"
    style="margin-right: 20px;"
  />

``` kotlin
val multipleDefaultConfig = MultipleItemContentConfig.Default(
    defaultItemCustomization = DefaultDropdownItem(
        title = Person::name,
        subtitle = Person::job,
        withIcon = true
    ),
    options = MultipleItemOptions(
        selectionMaxCount = 3,       // For example, limit to 3 selections
        useDefaultSelector = true    // Enable built-in checkboxes/icons
    )
)
```

Info: This gives you a quick setup where each selected item is managed automatically, and the dropdown shows a checkbox or icon by default.

###  Custom Content (Multi)
When you need full control over each item’s layout (including how you indicate “selected” vs. “not selected”), as well as how selected items appear in the header, choose Custom.

``` kotlin
val multipleCustomConfig = MultipleItemContentConfig.Custom(
    content = { person, isSelected, multipleSelectActionListener ->
        // Define how each item row should look,
        // and call `onSelect` or `onDeselect` on click.
    },
    header = { person, selectedPerson, removeItemListener ->
        // Define how each selected item appears
        // in the header (e.g. chips or horizontal list).
    },
    options = MultipleItemOptions(
        selectionMaxCount = 5,
        useDefaultSelector = false
    )
)
```



You receive isSelected for each item, so you can visually reflect the selection state.

The multipleSelectActionListener helps you handle toggling (select/deselect) with a simple function call.

The header composable is called for each selected item if you want to display them (like chips or icons) above the list.

### Extras: `MultipleItemOptions`

| Field                        | Type                                      | Default                     | Description                                               |
|------------------------------|-------------------------------------------|-----------------------------|-----------------------------------------------------------|
| `selectionMaxCount`          | `Int?`                                    | `null`                      | Caps how many items can be selected.                      |
| `useDefaultSelector`         | `Boolean`                                 | `false`                     | Shows the built-in selector next to each row.             |
| `defaultSelectorPosition`    | `DefaultSelectorPosition`                 | `START`                     | Puts that selector at the start or the end of the row.    |
| `defaultCheckboxParams`      | `CheckboxParams`                          | `CheckboxParams()`          | Colours and size of the default selector.                 |
| `selectedIcon`               | `(@Composable (selected: Boolean) -> Unit)?` | `null`                   | Use your own icon instead of the default selector.        |
| `highlightSelectedBackground`| `Boolean`                                 | `true`                      | Whether selected rows get a background.                   |
| `selectedBackgroundColor`    | `Color`                                   | `Color(0x1F808080)`         | That background colour.                                   |
| `selectedBackgroundShape`    | `Shape`                                   | `RoundedCornerShape(14.dp)` | Shape of the selected-row highlight.                      |
| `selectionAnimation`         | `SelectionAnimation`                      | `SelectionAnimation.None`   | How an item animates as it moves into the header.         |

## Upcoming Features

Here's what's coming next:

If you have suggestions or feature requests, feel free to open an issue or contribute to the repository.


## 🤝 Contributing

Contributions, issues and feature requests are welcome.<br />
Feel free to check [issues page] if you want to contribute.<br />

## Author

👤 **Mejdi Hafiane**

- profile: [@MejdiHafiane](https://twitter.com/mejdi141)

## Show your support

Please ⭐️ this repository if this project helped you!

## 📝 License

Copyright © 2019 [Mejdi Hafiane](https://github.com/mejdi14).<br />
This project is [MIT](https://github.com/mejdi14/readme-md-generator/blob/master/LICENSE) licensed.
