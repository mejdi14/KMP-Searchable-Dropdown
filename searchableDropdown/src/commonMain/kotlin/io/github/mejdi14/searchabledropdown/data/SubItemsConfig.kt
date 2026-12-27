package io.github.mejdi14.searchabledropdown.data

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mejdi14.searchabledropdown.ui.icon.ExpandIndicatorIcon

data class SubItemsConfig<T>(
    val subItems: (T) -> List<T>,
    val itemEnabled: (T) -> Boolean = { true },
    val startsGroup: (T) -> Boolean = { false },
    val highlightColor: (T) -> Color? = { null },
    val highlightShape: Shape = RoundedCornerShape(10.dp),
    val panelWidth: Dp? = null,
    val panelSpacing: Dp = 4.dp,
    val openDelayMillis: Int = 80,
    val closeDelayMillis: Int = 250,
    val animationMillis: Int = 260,
    val expandIndicator: @Composable (item: T, expanded: Boolean) -> Unit = { _, expanded ->
        ExpandIndicatorIcon(expanded)
    },
)
