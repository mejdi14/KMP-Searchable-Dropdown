package io.github.mejdi14.sample

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.dp

actual fun Modifier.liquidGlassBody(
    shape: Shape,
    backdrop: GraphicsLayer,
    backdropOrigin: () -> Offset,
): Modifier = this

actual fun Modifier.liquidGlassBevel(
    shape: Shape,
    backdrop: GraphicsLayer,
    backdropOrigin: () -> Offset,
): Modifier = this

actual fun Modifier.liquidGlassLighting(shape: Shape): Modifier =
    this.border(1.5.dp, GlassRim, shape)
