package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.round

internal actual fun popupPositionInWindow(
    popupContent: LayoutCoordinates,
    requestedPosition: IntOffset,
): IntOffset = popupContent.positionInWindow().round()
