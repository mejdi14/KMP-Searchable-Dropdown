package io.github.mejdi14.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DemoScreen(demo: DropdownDemo, onBack: () -> Unit) {
    val theme = LocalDemoTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
    ) {
        DetailBar(label = "${demo.category} · ${demo.title}", dark = theme.dark, onBack = onBack, onToggleTheme = theme.toggle)
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            demo.screen()
        }
    }
}

@Composable
private fun DetailBar(label: String, dark: Boolean, onBack: () -> Unit, onToggleTheme: () -> Unit) {
    val colors = LocalDemoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onBack() },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(20.dp)) {
                val stroke = size.minDimension * 0.09f
                val tip = Offset(size.width * 0.12f, size.height / 2f)
                drawLine(colors.onSurface, tip, Offset(size.width * 0.9f, size.height / 2f), stroke, StrokeCap.Round)
                drawLine(colors.onSurface, tip, Offset(size.width * 0.48f, size.height * 0.14f), stroke, StrokeCap.Round)
                drawLine(colors.onSurface, tip, Offset(size.width * 0.48f, size.height * 0.86f), stroke, StrokeCap.Round)
            }
        }
        Text(
            text = label.uppercase(),
            color = colors.muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
        )
        ThemeToggle(dark = dark, onToggle = onToggleTheme)
    }
}

@Composable
private fun ThemeToggle(dark: Boolean, onToggle: () -> Unit) {
    val colors = LocalDemoColors.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onToggle() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = if (dark) "☾" else "☀", color = colors.muted, fontSize = 13.sp)
        Text(
            text = if (dark) "Dark" else "Light",
            color = colors.muted,
            fontSize = 11.sp,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
fun DemoPage(
    kicker: String,
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    val colors = LocalDemoColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.widthIn(max = 520.dp)) {
            content()
        }
        Spacer(Modifier.height(44.dp))
        Text(
            text = kicker.uppercase(),
            color = colors.muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = colors.onSurface,
            fontFamily = FontFamily.Serif,
            fontSize = 30.sp,
            letterSpacing = (-0.4).sp,
            lineHeight = 34.sp,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = description,
            color = colors.muted,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            modifier = Modifier.widthIn(max = 420.dp),
        )
    }
}
