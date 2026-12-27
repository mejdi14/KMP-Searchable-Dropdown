package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.IntOffset

internal actual fun popupPositionInWindow(
    popupContent: LayoutCoordinates,
    requestedPosition: IntOffset,
): IntOffset = requestedPosition
