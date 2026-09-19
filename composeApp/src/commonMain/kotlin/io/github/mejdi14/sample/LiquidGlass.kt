package io.github.mejdi14.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.dp

val GlassRim: Brush = Brush.linearGradient(
    colors = listOf(Color(0xCCFFFFFF), Color(0x1AFFFFFF), Color(0x80FFFFFF)),
)

val GlassCornerRadius = 22.dp

private val GlassTint = Color(0x1AFFFFFF)

expect fun Modifier.liquidGlassBody(
    shape: Shape,
    backdrop: GraphicsLayer,
    backdropOrigin: () -> Offset,
): Modifier

expect fun Modifier.liquidGlassBevel(
    shape: Shape,
    backdrop: GraphicsLayer,
    backdropOrigin: () -> Offset,
): Modifier

expect fun Modifier.liquidGlassLighting(shape: Shape): Modifier

@Composable
fun LiquidGlassSurface(
    modifier: Modifier,
    shape: Shape,
    backdrop: GraphicsLayer,
    backdropOrigin: () -> Offset,
    tint: Color = GlassTint,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color(0x33000000),
                spotColor = Color(0x40000000),
            )
            .clip(shape)
    ) {
        Box(Modifier.matchParentSize().liquidGlassBody(shape, backdrop, backdropOrigin))
        Box(Modifier.matchParentSize().background(tint))
        Box(Modifier.matchParentSize().liquidGlassBevel(shape, backdrop, backdropOrigin))
        Box(Modifier.matchParentSize().liquidGlassLighting(shape))
        content()
    }
}
