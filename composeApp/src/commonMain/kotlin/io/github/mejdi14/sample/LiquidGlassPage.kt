package io.github.mejdi14.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mejdi14.sample.data.People
import io.github.mejdi14.sample.data.people
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import io.github.mejdi14.searchabledropdown.data.DropdownShadow
import io.github.mejdi14.searchabledropdown.data.PopupPlacement
import io.github.mejdi14.searchabledropdown.data.ToggleIcon
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown
import kmp_searchable_dropdown.composeapp.generated.resources.Res
import kmp_searchable_dropdown.composeapp.generated.resources.eucalyptus
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.painterResource

private val GlassInk = Color(0xFF16201B)
private val GlassTextShadow = Shadow(Color(0x80FFFFFF), Offset(0f, 1f), 6f)
private val GlassTextStyle = TextStyle(
    color = GlassInk,
    fontFamily = FontFamily.SansSerif,
    fontSize = 15.sp,
    fontWeight = FontWeight.Medium,
    letterSpacing = 0.15.sp,
    shadow = GlassTextShadow,
)

@Composable
fun LiquidGlassPage(index: String, total: Int) {
    val glassShape = RoundedCornerShape(GlassCornerRadius)
    val backdrop = rememberGraphicsLayer()
    var backdropOrigin by remember { mutableStateOf(Offset.Zero) }
    val scrollState = rememberScrollState()
    val selected = remember { mutableStateOf<People?>(null) }

    LaunchedEffect(scrollState) {
        val max = snapshotFlow { scrollState.maxValue }.first { it > 0 }
        scrollState.scrollTo((max * 0.62f).toInt())
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Box(
            modifier = Modifier
                .matchParentSize()
                .onGloballyPositioned { backdropOrigin = it.positionOnScreen() }
                .drawWithContent {
                    scrollState.value.let {
                        backdrop.record { this@drawWithContent.drawContent() }
                    }
                    drawLayer(backdrop)
                },
        ) {
            Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                Image(
                    painter = painterResource(Res.drawable.eucalyptus),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0.7f, 0f),
                    modifier = Modifier.fillMaxWidth().height(viewportHeight * 2f),
                )
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().padding(top = viewportHeight * 0.1f),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.width(128.dp)) {
                SearchableDropdown(
                    items = people.take(4),
                    searchSettings = SearchSettings(searchEnabled = false),
                    dropdownConfig = DropdownConfig(
            popupAnimation = PopupAnimation.Scale(),
                        headerBackgroundColor = Color.Transparent,
                        headerHeight = 44.dp,
                        shape = glassShape,
                        maxHeight = 260.dp,
                        dropdownShadow = DropdownShadow(showShadow = false, elevation = 0.dp, shape = glassShape),
                        horizontalPadding = 20.dp,
                        headerPlaceholder = { Text("Team", style = GlassTextStyle) },
                        separationSpace = 10,
                        popupPlacement = PopupPlacement.BELOW,
                        autoScrollToFit = false,
                        toggleIcon = ToggleIcon(iconTintColor = GlassInk, iconSize = 16.dp),
                        showScrollIndicator = false,
                        selectedItemBackgroundColor = Color(0x26FFFFFF),
                        dismissOnOutsideTap = false,
                        popupWidth = 240.dp,
                        popupHorizontalAlignment = Alignment.CenterHorizontally,
                        contentContainer = { containerModifier, content ->
                            LiquidGlassSurface(
                                modifier = containerModifier,
                                shape = glassShape,
                                backdrop = backdrop,
                                backdropOrigin = { backdropOrigin.also { scrollState.value } },
                            ) {
                                Column(Modifier.padding(vertical = 8.dp)) { content() }
                            }
                        },
                    ),
                    selectedItem = selected,
                    itemContentConfig = SingleItemContentConfig.Custom(
                        content = { person, _ ->
                            Text(
                                text = person.name,
                                style = GlassTextStyle,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            )
                        },
                        header = { person, _ -> Text(person.name, style = GlassTextStyle) },
                    ),
                )
            }
        }
    }
}
