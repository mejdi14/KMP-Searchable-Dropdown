package io.github.mejdi14.sample.home

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.random.Random

class ArtPalette(val base: Color, val a1: Color, val a2: Color, val a3: Color, val ink: Color)

private fun palette(base: Long, a1: Long, a2: Long, a3: Long, ink: Long) =
    ArtPalette(Color(base), Color(a1), Color(a2), Color(a3), Color(ink))

private val palettes = listOf(
    palette(0xFFF6DDE4, 0xFFE46D96, 0xFFA7C39C, 0xFFF3C4D3, 0xFF7A3550),
    palette(0xFFF3DCE2, 0xFFC3A4D6, 0xFF8FB6D6, 0xFFEFC9C0, 0xFF5B4A70),
    palette(0xFF9FB7D3, 0xFF2F5D4F, 0xFFDCE8F0, 0xFF5E86AE, 0xFF223B52),
    palette(0xFFE9E4A6, 0xFF9A7AC3, 0xFFA7C39C, 0xFFD8CE86, 0xFF4F3F6B),
    palette(0xFFEFD2C0, 0xFFC4663F, 0xFF6B4E7A, 0xFFE0A984, 0xFF6B3826),
    palette(0xFFD9E6DE, 0xFF2E7D74, 0xFFE8C98D, 0xFF8FC0B5, 0xFF1F5049),
)

@Composable
fun DemoArtwork(route: String, index: Int, modifier: Modifier = Modifier) {
    val palette = palettes[index % palettes.size]
    Canvas(modifier) {
        painterlyBase(palette, route.hashCode())
        motif(route, palette)
    }
}

private fun DrawScope.painterlyBase(p: ArtPalette, seed: Int) {
    drawRect(p.base)
    val rnd = Random(seed)
    val accents = listOf(p.a1, p.a2, p.a3)
    repeat(6) {
        val r = size.minDimension * (0.22f + rnd.nextFloat() * 0.38f)
        drawCircle(
            color = accents[rnd.nextInt(accents.size)].copy(alpha = 0.15f),
            radius = r,
            center = Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height),
        )
    }
}

private fun DrawScope.motif(route: String, p: ArtPalette) {
    when (route) {
        "liquid_glass" -> lens(p)
        "animations" -> cascade(p)
        "search_header" -> searchHeader(p)
        "search_popup" -> searchPopup(p)
        "no_search" -> noSearch(p)
        "multi_select" -> multiSelect(p)
        "selection_limit" -> selectionLimit(p)
        "reorder" -> reorder(p)
        "placement" -> placement(p)
        "profile_menu" -> profileMenu(p)
        "file_menu" -> fileMenu(p)
        "command_palette" -> commandPalette(p)
        "pill_navbar" -> pillNavbar(p)
        "stack_picker" -> stackPicker(p)
        else -> noSearch(p)
    }
}

private fun DrawScope.headerRect() = Rect(
    offset = Offset(size.width * 0.14f, size.height * 0.16f),
    size = Size(size.width * 0.72f, size.height * 0.17f),
)

private fun DrawScope.cardRect() = Rect(
    offset = Offset(size.width * 0.14f, size.height * 0.38f),
    size = Size(size.width * 0.72f, size.height * 0.46f),
)

private fun DrawScope.paper(rect: Rect, alpha: Float = 0.92f) {
    drawRoundRect(
        color = Color.White.copy(alpha = alpha),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(size.height * 0.05f),
    )
}

private fun DrawScope.bar(p: ArtPalette, topLeft: Offset, width: Float, alpha: Float = 0.55f, color: Color = p.ink) {
    val height = size.height * 0.03f
    drawRoundRect(
        color = color.copy(alpha = alpha),
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(height / 2f),
    )
}

private fun DrawScope.chevron(p: ArtPalette, center: Offset, s: Float) {
    val stroke = s * 0.4f
    drawLine(p.ink, center + Offset(-s, -s * 0.5f), center + Offset(0f, s * 0.5f), stroke, StrokeCap.Round)
    drawLine(p.ink, center + Offset(0f, s * 0.5f), center + Offset(s, -s * 0.5f), stroke, StrokeCap.Round)
}

private fun DrawScope.magnifier(p: ArtPalette, center: Offset, r: Float) {
    drawCircle(p.ink, radius = r, center = center, style = Stroke(r * 0.35f))
    val start = center + Offset(r * 0.72f, r * 0.72f)
    drawLine(p.ink, start, start + Offset(r * 0.8f, r * 0.8f), r * 0.4f, StrokeCap.Round)
}

private fun DrawScope.rows(p: ArtPalette, card: Rect, count: Int, top: Float = 0.16f, span: Float = 0.68f) {
    repeat(count) { i ->
        val y = card.top + card.height * (top + i * span / count)
        val width = card.width * (0.5f + (i % 2) * 0.16f)
        bar(p, Offset(card.left + card.width * 0.12f, y), width)
    }
}

private fun DrawScope.headerWithLabel(p: ArtPalette): Rect {
    val header = headerRect()
    paper(header)
    bar(p, Offset(header.left + header.width * 0.08f, header.center.y - size.height * 0.015f), header.width * 0.4f)
    chevron(p, Offset(header.right - header.width * 0.1f, header.center.y), size.height * 0.025f)
    return header
}

private fun DrawScope.lens(p: ArtPalette) {
    val c = center
    val r = size.minDimension * 0.3f
    drawCircle(p.a2.copy(alpha = 0.55f), radius = r * 1.35f, center = c + Offset(-r * 0.5f, r * 0.4f))
    drawCircle(p.a1.copy(alpha = 0.4f), radius = r * 0.8f, center = c + Offset(r * 0.9f, -r * 0.7f))
    drawCircle(Color.White.copy(alpha = 0.35f), radius = r, center = c)
    drawCircle(Color.White.copy(alpha = 0.85f), radius = r, center = c, style = Stroke(size.minDimension * 0.012f))
    drawCircle(p.ink.copy(alpha = 0.35f), radius = r * 0.88f, center = c, style = Stroke(size.minDimension * 0.02f))
    drawCircle(Color.White.copy(alpha = 0.9f), radius = size.minDimension * 0.025f, center = c + Offset(-r * 0.45f, -r * 0.5f))
}

private fun DrawScope.cascade(p: ArtPalette) {
    for (step in 3 downTo 0) {
        val scale = 1f - step * 0.08f
        val cardSize = Size(size.width * 0.52f * scale, size.height * 0.3f * scale)
        val cardCenter = Offset(size.width / 2f, size.height * 0.5f - step * size.height * 0.07f)
        val alpha = if (step == 0) 0.95f else 0.7f - step * 0.15f
        drawRoundRect(
            color = if (step == 0) Color.White.copy(alpha = alpha) else p.a1.copy(alpha = alpha),
            topLeft = cardCenter - Offset(cardSize.width / 2f, cardSize.height / 2f),
            size = cardSize,
            cornerRadius = CornerRadius(size.height * 0.04f),
        )
    }
    bar(p, Offset(size.width * 0.32f, size.height * 0.5f - size.height * 0.02f), size.width * 0.3f)
    bar(p, Offset(size.width * 0.32f, size.height * 0.5f + size.height * 0.04f), size.width * 0.2f, alpha = 0.35f)
}

private fun DrawScope.searchHeader(p: ArtPalette) {
    val header = headerRect()
    paper(header)
    magnifier(p, Offset(header.left + header.height * 0.5f, header.center.y), header.height * 0.2f)
    bar(p, Offset(header.left + header.height * 0.95f, header.center.y - size.height * 0.015f), header.width * 0.4f)
    val card = cardRect()
    paper(card, alpha = 0.8f)
    rows(p, card, 4)
}

private fun DrawScope.pillNavbar(p: ArtPalette) {
    val shell = Rect(
        offset = Offset(size.width * 0.16f, size.height * 0.2f),
        size = Size(size.width * 0.68f, size.height * 0.56f),
    )
    paper(shell)
    val control = Rect(
        offset = Offset(shell.left + shell.width * 0.06f, shell.top + shell.height * 0.07f),
        size = Size(shell.width * 0.88f, shell.height * 0.26f),
    )
    drawRoundRect(
        color = p.ink.copy(alpha = 0.88f),
        topLeft = control.topLeft,
        size = control.size,
        cornerRadius = CornerRadius(control.height / 2.4f),
    )
    val lineX = control.left + control.width * 0.1f
    repeat(2) { i ->
        drawRoundRect(
            color = Color.White.copy(alpha = 0.9f),
            topLeft = Offset(lineX, control.center.y - control.height * (0.16f - i * 0.32f)),
            size = Size(control.width * 0.14f, size.height * 0.012f),
            cornerRadius = CornerRadius(size.height * 0.006f),
        )
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = control.height * 0.26f,
        center = Offset(control.right - control.width * 0.12f, control.center.y),
        style = Stroke(size.minDimension * 0.008f),
    )
    repeat(3) { i ->
        bar(
            p,
            Offset(shell.left + shell.width * 0.1f, shell.top + shell.height * (0.45f + i * 0.16f)),
            shell.width * (0.46f - i * 0.08f),
        )
    }
}

private fun DrawScope.stackPicker(p: ArtPalette) {
    val rowWidth = size.width * 0.66f
    val rowHeight = size.height * 0.13f
    val pitch = rowHeight * 1.12f
    for (ring in 2 downTo 0) {
        val scale = 1f - ring * 0.08f
        val width = rowWidth * scale
        val height = rowHeight * scale
        for (side in if (ring == 0) listOf(0) else listOf(-1, 1)) {
            val cy = center.y + side * ring * pitch
            val rect = Rect(Offset(center.x - width / 2f, cy - height / 2f), Size(width, height))
            paper(rect, alpha = 0.95f - ring * 0.18f)
            drawRoundRect(
                color = p.ink.copy(alpha = 0.7f - ring * 0.15f),
                topLeft = Offset(rect.left + height * 0.25f, rect.top + height * 0.25f),
                size = Size(height * 0.5f, height * 0.5f),
                cornerRadius = CornerRadius(height * 0.14f),
            )
            bar(p, Offset(rect.left + height * 0.95f, rect.center.y - size.height * 0.015f), width * 0.36f, alpha = 0.5f - ring * 0.12f)
        }
    }
}

private fun DrawScope.commandPalette(p: ArtPalette) {
    val shell = Rect(
        offset = Offset(size.width * 0.12f, size.height * 0.2f),
        size = Size(size.width * 0.76f, size.height * 0.6f),
    )
    drawRoundRect(
        color = p.ink.copy(alpha = 0.1f),
        topLeft = shell.topLeft,
        size = shell.size,
        cornerRadius = CornerRadius(size.height * 0.07f),
    )
    val card = Rect(
        offset = Offset(shell.left + shell.width * 0.05f, shell.top + shell.height * 0.07f),
        size = Size(shell.width * 0.9f, shell.height * 0.74f),
    )
    paper(card)
    val field = Rect(
        offset = Offset(card.left + card.width * 0.07f, card.top + card.height * 0.09f),
        size = Size(card.width * 0.86f, card.height * 0.19f),
    )
    drawRoundRect(p.ink.copy(alpha = 0.08f), field.topLeft, field.size, CornerRadius(size.height * 0.02f))
    magnifier(p, Offset(field.left + field.height * 0.6f, field.center.y), field.height * 0.22f)
    bar(p, Offset(field.left + field.height * 1.15f, field.center.y - size.height * 0.015f), field.width * 0.4f, alpha = 0.3f)

    val capW = card.width * 0.07f
    val capH = size.height * 0.042f
    repeat(3) { i ->
        val y = card.top + card.height * (0.42f + i * 0.19f)
        bar(p, Offset(card.left + card.width * 0.09f, y), card.width * (0.44f - i * 0.05f))
        repeat(2) { k ->
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(card.right - card.width * 0.09f - capW * (2 - k) - capW * 0.25f * (1 - k), y - capH * 0.3f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(size.height * 0.012f),
            )
            drawRoundRect(
                color = p.ink.copy(alpha = 0.3f),
                topLeft = Offset(card.right - card.width * 0.09f - capW * (2 - k) - capW * 0.25f * (1 - k), y - capH * 0.3f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(size.height * 0.012f),
                style = Stroke(size.minDimension * 0.006f),
            )
        }
    }
    bar(p, Offset(shell.left + shell.width * 0.07f, shell.bottom - shell.height * 0.1f), shell.width * 0.3f, alpha = 0.3f)
}

private fun DrawScope.searchPopup(p: ArtPalette) {
    headerWithLabel(p)
    val card = cardRect()
    paper(card, alpha = 0.85f)
    val field = Rect(
        offset = Offset(card.left + card.width * 0.08f, card.top + card.height * 0.08f),
        size = Size(card.width * 0.84f, card.height * 0.2f),
    )
    drawRoundRect(p.ink.copy(alpha = 0.08f), field.topLeft, field.size, CornerRadius(field.height / 2f))
    magnifier(p, Offset(field.left + field.height * 0.55f, field.center.y), field.height * 0.2f)
    bar(p, Offset(field.left + field.height * 1.05f, field.center.y - size.height * 0.015f), field.width * 0.35f, alpha = 0.35f)
    rows(p, card, 3, top = 0.42f, span = 0.5f)
}

private fun DrawScope.noSearch(p: ArtPalette) {
    headerWithLabel(p)
    val card = cardRect()
    paper(card, alpha = 0.85f)
    drawRoundRect(
        color = p.a1.copy(alpha = 0.3f),
        topLeft = Offset(card.left + card.width * 0.05f, card.top + card.height * 0.32f),
        size = Size(card.width * 0.9f, card.height * 0.2f),
        cornerRadius = CornerRadius(size.height * 0.03f),
    )
    rows(p, card, 4)
}

private fun DrawScope.multiSelect(p: ArtPalette) {
    val header = headerRect()
    paper(header)
    repeat(2) { i ->
        drawRoundRect(
            color = p.a1.copy(alpha = 0.75f),
            topLeft = Offset(header.left + header.width * (0.07f + i * 0.28f), header.center.y - header.height * 0.22f),
            size = Size(header.width * 0.24f, header.height * 0.44f),
            cornerRadius = CornerRadius(header.height * 0.22f),
        )
    }
    val card = cardRect()
    paper(card, alpha = 0.85f)
    repeat(3) { i ->
        val y = card.top + card.height * (0.22f + i * 0.26f)
        val dot = Offset(card.left + card.width * 0.14f, y + size.height * 0.015f)
        val r = size.height * 0.03f
        if (i % 2 == 0) drawCircle(p.a1, radius = r, center = dot)
        else drawCircle(p.ink.copy(alpha = 0.4f), radius = r, center = dot, style = Stroke(r * 0.3f))
        bar(p, Offset(card.left + card.width * 0.26f, y), card.width * (0.4f + i * 0.08f))
    }
}

private fun DrawScope.selectionLimit(p: ArtPalette) {
    val header = headerRect()
    paper(header)
    bar(p, Offset(header.left + header.width * 0.08f, header.center.y - size.height * 0.015f), header.width * 0.36f)
    drawRoundRect(
        color = p.ink.copy(alpha = 0.85f),
        topLeft = Offset(header.right - header.width * 0.26f, header.center.y - header.height * 0.24f),
        size = Size(header.width * 0.2f, header.height * 0.48f),
        cornerRadius = CornerRadius(header.height * 0.24f),
    )
    val card = cardRect()
    paper(card, alpha = 0.85f)
    val r = size.width * 0.045f
    repeat(5) { i ->
        val c = Offset(card.left + card.width * (0.14f + i * 0.18f), card.center.y - card.height * 0.08f)
        if (i < 3) drawCircle(p.a1, radius = r, center = c)
        else drawCircle(p.ink.copy(alpha = 0.4f), radius = r, center = c, style = Stroke(r * 0.3f))
    }
    bar(p, Offset(card.left + card.width * 0.14f, card.center.y + card.height * 0.2f), card.width * 0.44f, alpha = 0.4f)
}

private fun DrawScope.reorder(p: ArtPalette) {
    val card = Rect(
        offset = Offset(size.width * 0.14f, size.height * 0.16f),
        size = Size(size.width * 0.72f, size.height * 0.68f),
    )
    paper(card, alpha = 0.6f)
    val rowHeight = card.height * 0.24f
    repeat(3) { i ->
        val lifted = i == 1
        val top = card.top + card.height * (0.08f + i * 0.3f)
        val left = card.left + card.width * (if (lifted) 0.02f else 0.06f)
        val width = card.width * (if (lifted) 0.98f else 0.88f)
        if (lifted) {
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.16f),
                topLeft = Offset(left, top + size.height * 0.02f),
                size = Size(width, rowHeight),
                cornerRadius = CornerRadius(size.height * 0.04f),
            )
        }
        drawRoundRect(
            color = Color.White.copy(alpha = if (lifted) 1f else 0.9f),
            topLeft = Offset(left, top),
            size = Size(width, rowHeight),
            cornerRadius = CornerRadius(size.height * 0.04f),
        )
        bar(p, Offset(left + width * 0.1f, top + rowHeight / 2f - size.height * 0.015f), width * 0.42f)
        repeat(6) { dot ->
            drawCircle(
                color = p.ink.copy(alpha = 0.45f),
                radius = size.height * 0.011f,
                center = Offset(left + width * (0.82f + (dot % 2) * 0.06f), top + rowHeight * (0.3f + (dot / 2) * 0.2f)),
            )
        }
    }
}

private fun DrawScope.placement(p: ArtPalette) {
    val header = Rect(
        offset = Offset(size.width * 0.14f, size.height * 0.42f),
        size = Size(size.width * 0.72f, size.height * 0.15f),
    )
    val dashed = Stroke(size.height * 0.008f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(size.height * 0.03f, size.height * 0.02f)))
    val ghost = Rect(
        offset = Offset(header.left, size.height * 0.08f),
        size = Size(header.width, size.height * 0.28f),
    )
    drawRoundRect(
        color = p.ink.copy(alpha = 0.45f),
        topLeft = ghost.topLeft,
        size = ghost.size,
        cornerRadius = CornerRadius(size.height * 0.04f),
        style = dashed,
    )
    paper(header)
    bar(p, Offset(header.left + header.width * 0.08f, header.center.y - size.height * 0.015f), header.width * 0.36f)
    val below = Rect(
        offset = Offset(header.left, size.height * 0.62f),
        size = Size(header.width, size.height * 0.28f),
    )
    paper(below, alpha = 0.88f)
    rows(p, below, 2, top = 0.22f, span = 0.56f)
    chevron(p, Offset(size.width * 0.5f, size.height * 0.055f), size.height * 0.02f)
}

private fun DrawScope.profileMenu(p: ArtPalette) {
    val avatar = Offset(size.width * 0.74f, size.height * 0.2f)
    val r = size.minDimension * 0.1f
    drawCircle(p.a1, radius = r * 1.2f, center = avatar, style = Stroke(r * 0.22f))
    drawCircle(Color.White.copy(alpha = 0.95f), radius = r, center = avatar)
    drawCircle(p.ink.copy(alpha = 0.6f), radius = r * 0.32f, center = avatar + Offset(0f, -r * 0.2f))
    val card = Rect(
        offset = Offset(size.width * 0.34f, size.height * 0.38f),
        size = Size(size.width * 0.52f, size.height * 0.46f),
    )
    paper(card, alpha = 0.9f)
    rows(p, card, 3, top = 0.2f, span = 0.66f)
    drawRoundRect(
        color = p.a1.copy(alpha = 0.85f),
        topLeft = Offset(card.right - card.width * 0.28f, card.top + card.height * 0.18f),
        size = Size(card.width * 0.2f, size.height * 0.04f),
        cornerRadius = CornerRadius(size.height * 0.02f),
    )
}

private fun DrawScope.fileMenu(p: ArtPalette) {
    val button = Rect(
        offset = Offset(size.width * 0.1f, size.height * 0.16f),
        size = Size(size.width * 0.22f, size.height * 0.12f),
    )
    paper(button)
    bar(p, Offset(button.left + button.width * 0.25f, button.center.y - size.height * 0.015f), button.width * 0.5f)

    val menu = Rect(
        offset = Offset(button.left, size.height * 0.33f),
        size = Size(size.width * 0.4f, size.height * 0.46f),
    )
    paper(menu, alpha = 0.9f)
    val openRow = Rect(
        offset = Offset(menu.left + menu.width * 0.06f, menu.top + menu.height * 0.32f),
        size = Size(menu.width * 0.88f, menu.height * 0.2f),
    )
    drawRoundRect(
        color = p.a1.copy(alpha = 0.35f),
        topLeft = openRow.topLeft,
        size = openRow.size,
        cornerRadius = CornerRadius(size.height * 0.025f),
    )
    repeat(4) { i ->
        val y = menu.top + menu.height * (0.16f + i * 0.22f)
        bar(p, Offset(menu.left + menu.width * 0.14f, y), menu.width * (0.42f + (i % 2) * 0.1f))
    }
    val chevronReach = size.height * 0.016f
    val chevronTip = Offset(openRow.right - openRow.width * 0.08f, openRow.center.y)
    repeat(2) { i ->
        val end = chevronTip + Offset(-chevronReach, if (i == 0) -chevronReach else chevronReach)
        drawLine(p.ink, chevronTip, end, chevronReach * 0.6f, StrokeCap.Round)
    }

    val flyout = Rect(
        offset = Offset(menu.right + size.width * 0.03f, openRow.top),
        size = Size(size.width * 0.36f, size.height * 0.36f),
    )
    paper(flyout, alpha = 0.9f)
    rows(p, flyout, 3, top = 0.2f, span = 0.72f)
}
