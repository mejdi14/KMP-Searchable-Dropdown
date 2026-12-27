package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.toSize

internal class SubItemsPanelGeometry {
    var panelLeft by mutableStateOf(0)
    var panelWidth by mutableStateOf(0)
    var side by mutableStateOf(PanelSide.END)
    var frameOrigin by mutableStateOf<IntOffset?>(null)
    var frame by mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy())
    var listState by mutableStateOf<LazyListState?>(null)
    var list: LayoutCoordinates? = null

    private val rows = mutableStateMapOf<Int, LayoutCoordinates>()

    fun placeRow(index: Int, coordinates: LayoutCoordinates) {
        rows[index] = coordinates
    }

    fun removeRow(index: Int, coordinates: LayoutCoordinates?) {
        if (rows[index] === coordinates) rows.remove(index)
    }

    fun rowBoundsInWindow(index: Int): IntRect? {
        listState?.layoutInfo
        val origin = frameOrigin ?: return null
        val container = frame?.takeIf { it.isAttached } ?: return null
        val row = rows[index]?.takeIf { it.isAttached } ?: return null
        return IntRect(origin + container.localPositionOf(row, Offset.Zero).round(), row.size)
    }

    fun rowBoundsInList(index: Int): Rect? {
        val row = rows[index]?.takeIf { it.isAttached } ?: return null
        return boundsInList(row)
    }

    fun rowIndexAt(y: Float): Int? = rows.entries.firstOrNull { (_, row) ->
        val bounds = if (row.isAttached) boundsInList(row) else null
        bounds != null && y >= bounds.top && y < bounds.bottom
    }?.key

    private fun boundsInList(row: LayoutCoordinates): Rect? {
        val container = list?.takeIf { it.isAttached } ?: return null
        return Rect(container.localPositionOf(row, Offset.Zero), row.size.toSize())
    }
}
