package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse

private const val OPAQUE_ENOUGH_ALPHA = 0.5f
private const val EQUAL_CONTRAST_LUMINANCE = 0.18f

internal class SurfaceColors(val background: Color, val content: Color)

@Composable
internal fun surfaceColors(
    configuredBackground: Color?,
    drawnByCaller: Boolean = false,
): SurfaceColors {
    val background = configuredBackground ?: MaterialTheme.colors.surface
    val inheritsContent =
        background.alpha < OPAQUE_ENOUGH_ALPHA || (configuredBackground == null && drawnByCaller)
    val content = if (inheritsContent) {
        LocalContentColor.current
    } else {
        MaterialTheme.colors.contentColorFor(background).takeOrElse { readableColorOn(background) }
    }
    return SurfaceColors(background, content)
}

private fun readableColorOn(background: Color): Color =
    if (background.luminance() > EQUAL_CONTRAST_LUMINANCE) Color.Black else Color.White
