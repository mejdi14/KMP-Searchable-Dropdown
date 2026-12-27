package io.github.mejdi14.searchabledropdown.ui.subitems

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.round
import androidx.compose.ui.window.PopupPositionProvider

internal enum class PanelSide { END, START, OVERLAY }

internal data class SubItemsPlacement(
    val bounds: IntRect,
    val collapsedBounds: IntRect,
    val maxHeight: Int,
    val side: PanelSide,
    val isMeasured: Boolean,
)

internal class SubItemsPlacer(
    private val area: IntRect,
    private val configuredWidth: Int?,
    private val spacing: Int,
    private val overlayInset: Int,
    private val maxHeight: Int,
    private val isRtl: Boolean,
) {
    fun place(
        parentLeft: Int,
        parentWidth: Int,
        parentSide: PanelSide,
        row: IntRect,
        contentHeight: Int?,
    ): SubItemsPlacement {
        val width = (configuredWidth ?: parentWidth).coerceAtMost(area.width)
        val sides = if (parentSide == PanelSide.START) {
            listOf(PanelSide.START, PanelSide.END)
        } else {
            listOf(PanelSide.END, PanelSide.START)
        }
        for (side in sides) {
            val opensRight = (side == PanelSide.END) != isRtl
            val left = if (opensRight) parentLeft + parentWidth + spacing else parentLeft - spacing - width
            if (left >= area.left && left + width <= area.right) {
                return placeBeside(side, opensRight, left, width, row, contentHeight)
            }
        }
        return placeOverParent(parentLeft, parentWidth, row, contentHeight)
    }

    private fun placeBeside(
        side: PanelSide,
        opensRight: Boolean,
        left: Int,
        width: Int,
        row: IntRect,
        contentHeight: Int?,
    ): SubItemsPlacement {
        val availableHeight = maxHeight.coerceAtMost(area.height)
        val height = (contentHeight ?: availableHeight).coerceAtMost(availableHeight)
        val top = row.top.coerceIn(area.top, (area.bottom - height).coerceAtLeast(area.top))
        val rowEdge = if (opensRight) left else left + width
        val rowTop = row.top.coerceIn(top, top + height)
        val rowBottom = (rowTop + row.height).coerceAtMost(top + height)
        return SubItemsPlacement(
            bounds = IntRect(left, top, left + width, top + height),
            collapsedBounds = IntRect(rowEdge, rowTop, rowEdge, rowBottom),
            maxHeight = availableHeight,
            side = side,
            isMeasured = contentHeight != null,
        )
    }

    private fun placeOverParent(
        parentLeft: Int,
        parentWidth: Int,
        row: IntRect,
        contentHeight: Int?,
    ): SubItemsPlacement {
        val width = (configuredWidth ?: (parentWidth - overlayInset)).coerceIn(0, area.width)
        val insetLeft = if (isRtl) parentLeft + parentWidth - overlayInset - width else parentLeft + overlayInset
        val left = insetLeft.coerceIn(area.left, area.right - width)

        val spaceBelow = (area.bottom - row.bottom - spacing).coerceAtLeast(0)
        val spaceAbove = (row.top - spacing - area.top).coerceAtLeast(0)
        val wantedHeight = (contentHeight ?: maxHeight).coerceAtMost(maxHeight)
        val opensBelow = wantedHeight <= spaceBelow || spaceBelow >= spaceAbove
        val availableHeight = maxHeight.coerceAtMost(if (opensBelow) spaceBelow else spaceAbove)
        val height = wantedHeight.coerceAtMost(availableHeight)
        val top = if (opensBelow) row.bottom + spacing else row.top - spacing - height
        val rowEdge = if (opensBelow) top else top + height
        return SubItemsPlacement(
            bounds = IntRect(left, top, left + width, top + height),
            collapsedBounds = IntRect(left, rowEdge, left + width, rowEdge),
            maxHeight = availableHeight,
            side = PanelSide.OVERLAY,
            isMeasured = contentHeight != null,
        )
    }
}

internal class SubItemsPopupPositionProvider(
    private val positionInWindow: IntOffset,
    private val popupParent: () -> LayoutCoordinates?,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val parent = popupParent()?.takeIf { it.isAttached } ?: return positionInWindow
        val coordinateShift = parent.positionInWindow().round() - anchorBounds.topLeft
        return positionInWindow - coordinateShift
    }
}
