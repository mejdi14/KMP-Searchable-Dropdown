package io.github.mejdi14.sample.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mejdi14.sample.DropdownDemo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private class HomeColors(
    val background: Color,
    val ink: Color,
    val muted: Color,
    val hairline: Color,
)

private val LightHome = HomeColors(
    background = Color(0xFFF4F1E8),
    ink = Color(0xFF1B1A16),
    muted = Color(0xFF6E6A61),
    hairline = Color(0x141B1A16),
)

private val DarkHome = HomeColors(
    background = Color(0xFF16150F),
    ink = Color(0xFFF2EFE6),
    muted = Color(0xFF9A958A),
    hairline = Color(0x1AF2EFE6),
)

@Composable
fun HomeScreen(
    demos: List<DropdownDemo>,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenDemo: (DropdownDemo) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val colors = if (dark) DarkHome else LightHome
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = insets.calculateTopPadding() + 8.dp,
                bottom = insets.calculateBottomPadding() + 40.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Masthead(count = demos.size, colors = colors)
            }
            itemsIndexed(demos, key = { _, demo -> demo.route }) { index, demo ->
                ArtTile(demo = demo, index = index, colors = colors, onClick = { onOpenDemo(demo) })
            }
        }
        ThemeToggle(
            dark = dark,
            colors = colors,
            onToggle = onToggleTheme,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = insets.calculateTopPadding() + 14.dp, end = 20.dp),
        )
    }
}

@Composable
private fun Masthead(count: Int, colors: HomeColors) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Everything a dropdown\ncan do.",
            color = colors.ink,
            fontFamily = FontFamily.Serif,
            fontSize = 40.sp,
            lineHeight = 46.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "$count capabilities of a Compose Multiplatform dropdown. Each one is\nlive — tap to try it, then take the config home.",
            color = colors.muted,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ArtTile(demo: DropdownDemo, index: Int, colors: HomeColors, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.hairline),
        ) {
            DemoArtwork(route = demo.route, index = index, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${demo.category} · ${demo.title}",
            color = colors.ink,
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = demo.subtitle,
            color = colors.muted,
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ThemeToggle(dark: Boolean, colors: HomeColors, onToggle: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val r = size.minDimension / 2f
            if (dark) {
                drawCircle(colors.ink, radius = r * 0.6f)
                repeat(8) { i ->
                    val angle = i * PI.toFloat() / 4f
                    val dir = Offset(cos(angle), sin(angle))
                    drawLine(
                        color = colors.ink,
                        start = center + dir * (r * 0.78f),
                        end = center + dir * r,
                        strokeWidth = size.minDimension * 0.08f,
                        cap = StrokeCap.Round,
                    )
                }
            } else {
                drawCircle(colors.ink, radius = r)
                drawCircle(colors.background, radius = r * 0.88f, center = center + Offset(r * 0.42f, -r * 0.28f))
            }
        }
    }
}
