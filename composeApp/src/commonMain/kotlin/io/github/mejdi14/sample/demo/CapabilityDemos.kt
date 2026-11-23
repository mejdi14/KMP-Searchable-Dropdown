package io.github.mejdi14.sample.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mejdi14.sample.LocalDemoColors
import io.github.mejdi14.sample.data.Country
import io.github.mejdi14.sample.data.Foodie
import io.github.mejdi14.sample.data.Hero
import io.github.mejdi14.sample.data.Mood
import io.github.mejdi14.sample.data.countries
import io.github.mejdi14.sample.data.foodies
import io.github.mejdi14.sample.data.heroes
import io.github.mejdi14.sample.data.moods
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import io.github.mejdi14.searchabledropdown.data.ToggleIcon
import io.github.mejdi14.searchabledropdown.data.search.SearchIcon
import io.github.mejdi14.searchabledropdown.data.search.SearchInput
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.CheckboxParams
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import io.github.mejdi14.searchabledropdown.ui.item.MultipleItemOptions
import org.jetbrains.compose.resources.painterResource

@Composable
private fun <T> demoDropdownConfig(
    placeholder: String,
    popupAnimation: PopupAnimation = PopupAnimation.None,
): DropdownConfig<T> {
    val c = LocalDemoColors.current
    return DropdownConfig(
        popupAnimation = popupAnimation,
        shape = RoundedCornerShape(18.dp),
        horizontalPadding = 18.dp,
        borderBrush = SolidColor(c.outline),
        headerBackgroundColor = c.surface,
        contentBackgroundColor = c.surface,
        selectedItemBackgroundColor = c.accentSoft,
        toggleIcon = ToggleIcon(iconTintColor = c.muted),
        headerPlaceholder = {
            Text(
                text = placeholder,
                color = c.onSurface,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        },
    )
}

@Composable
fun NoSearchDemo() {
    SearchableDropdown(
        items = moods,
        searchSettings = SearchSettings(searchEnabled = false),
        dropdownConfig = demoDropdownConfig("How are you feeling?"),
        itemContentConfig = SingleItemContentConfig.Default(
            DefaultDropdownItem(
                title = Mood::name,
                subtitle = Mood::hint,
                icon = { mood -> AvatarImage(mood.avatar, 34.dp) },
            )
        ),
    )
}

@Composable
fun SearchPopupDemo() {
    val c = LocalDemoColors.current
    SearchableDropdown(
        items = countries,
        searchSettings = SearchSettings(
            searchProperties = listOf(Country::name, Country::iso, Country::phoneCode),
            searchIcon = SearchIcon(iconTintColor = c.muted),
            searchInput = SearchInput(
                placeholder = { Text("Search countries…", color = c.muted) },
                inputTextColor = c.onSurface,
            ),
        ),
        dropdownConfig = demoDropdownConfig("Select a country"),
        itemContentConfig = SingleItemContentConfig.Custom(
            content = { country, _ ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painterResource(country.flagResources),
                        modifier = Modifier.size(28.dp),
                        contentDescription = "",
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = country.name,
                        color = c.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(text = country.phoneCode, color = c.muted, fontSize = 13.sp)
                }
            },
        ),
    )
}

@Composable
fun SelectionLimitDemo() {
    val c = LocalDemoColors.current
    SearchableDropdown(
        items = heroes,
        searchSettings = SearchSettings(searchEnabled = false),
        dropdownConfig = demoDropdownConfig("Pick 3 heroes for your party"),
        itemContentConfig = MultipleItemContentConfig.Default(
            defaultItemCustomization = DefaultDropdownItem(
                title = Hero::name,
                subtitle = Hero::role,
                icon = { hero -> AvatarImage(hero.avatar, 34.dp) },
            ),
            options = MultipleItemOptions(
                selectionMaxCount = 3,
                useDefaultSelector = true,
                defaultCheckboxParams = CheckboxParams(
                    checkedColor = c.accent,
                    uncheckedColor = c.muted,
                    checkmarkColor = Color.White,
                ),
            ),
        ),
    )
}

private val animationOptions: List<Pair<String, PopupAnimation>> = listOf(
    "None" to PopupAnimation.None,
    "Fade" to PopupAnimation.Fade(),
    "Slide" to PopupAnimation.Slide(),
    "Scale" to PopupAnimation.Scale(),
    "Expand" to PopupAnimation.Expand(),
    "Unfold" to PopupAnimation.Unfold(),
    "Circular" to PopupAnimation.Circular(),
    "Pixels" to PopupAnimation.Pixels(),
    "Stairs" to PopupAnimation.Stairs(),
    "Cascade" to PopupAnimation.Cascade(),
    "Flip" to PopupAnimation.Flip(),
)

@Composable
fun AnimationsDemo() {
    val colors = LocalDemoColors.current
    var selectedIndex by remember { mutableStateOf(1) }
    Column {
        AnimationPicker(selectedIndex = selectedIndex, onSelect = { selectedIndex = it })
        Spacer(Modifier.height(20.dp))
        SearchableDropdown(
            items = foodies,
            searchSettings = SearchSettings(searchEnabled = false),
            dropdownConfig = demoDropdownConfig(
                placeholder = "Open me — ${animationOptions[selectedIndex].first}",
                popupAnimation = animationOptions[selectedIndex].second.let { animation ->
                    if (animation is PopupAnimation.Pixels) animation.copy(tint = colors.accent) else animation
                },
            ),
            itemContentConfig = SingleItemContentConfig.Default(
                DefaultDropdownItem(
                    title = Foodie::name,
                    subtitle = Foodie::favorite,
                    icon = { foodie -> AvatarImage(foodie.avatar, 34.dp) },
                )
            ),
        )
    }
}

@Composable
private fun AnimationPicker(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val c = LocalDemoColors.current
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        animationOptions.forEachIndexed { index, (name, _) ->
            val active = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) c.onSurface else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (active) c.onSurface else c.outline,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(index) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = name,
                    color = if (active) c.surface else c.muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                )
            }
        }
    }
}
