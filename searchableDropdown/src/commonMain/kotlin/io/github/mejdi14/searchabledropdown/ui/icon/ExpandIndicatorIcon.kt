package io.github.mejdi14.searchabledropdown.ui.icon

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private const val COLLAPSED_ALPHA = 0.45f
private const val EXPANDED_ALPHA = 0.9f

@Composable
internal fun ExpandIndicatorIcon(expanded: Boolean) {
    val color = LocalContentColor.current
    val alpha by animateFloatAsState(
        targetValue = if (expanded) EXPANDED_ALPHA else COLLAPSED_ALPHA,
        label = "expandIndicatorAlpha",
    )
    Canvas(Modifier.size(width = 6.dp, height = 10.dp)) {
        val tip = if (layoutDirection == LayoutDirection.Ltr) size.width else 0f
        val chevron = Path().apply {
            moveTo(size.width - tip, 0f)
            lineTo(tip, size.height / 2f)
            lineTo(size.width - tip, size.height)
        }
        drawPath(
            path = chevron,
            color = color,
            alpha = alpha,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
