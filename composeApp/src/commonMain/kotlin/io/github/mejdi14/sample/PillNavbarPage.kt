package io.github.mejdi14.sample

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Expo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private data class PillTokens(
    val pageBg: Color,
    val shellBg: Color,
    val controlBg: Color,
    val controlFg: Color,
    val controlFgDim: Color,
    val border: Color,
    val panelFg: Color,
    val panelTag: Color,
    val panelDivider: Color,
)

private val LightTokens = PillTokens(
    pageBg = Color(0xFFF4F2ED),
    shellBg = Color(0xFFFFFFFF),
    controlBg = Color(0xFF0A0A0A),
    controlFg = Color(0xFFFFFFFF),
    controlFgDim = Color(0x8CFFFFFF),
    border = Color(0x47FFFFFF),
    panelFg = Color(0xFF0A0A0A),
    panelTag = Color(0x66000000),
    panelDivider = Color(0x14000000),
)

private val DarkTokens = PillTokens(
    pageBg = Color(0xFF1A1A1C),
    shellBg = Color(0xFF0A0A0A),
    controlBg = Color(0xFFF7F6F3),
    controlFg = Color(0xFF0A0A0A),
    controlFgDim = Color(0x800A0A0A),
    border = Color(0x33000000),
    panelFg = Color(0xFFFFFFFF),
    panelTag = Color(0x66FFFFFF),
    panelDivider = Color(0x14FFFFFF),
)

private fun strokeVector(data: String, width: Float = 1.7f): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

private val IconSearchPill =
    strokeVector("M11 3a8 8 0 1 0 0 16a8 8 0 1 0 0 -16 M21 21l-4.35 -4.35")

private val IconClosePill = strokeVector("M18 6L6 18 M6 6l12 12")

private val SearchItems = listOf(
    "About",
    "Pricing",
    "Resources",
    "Our features",
    "Changelog",
    "Customers",
    "Integrations",
    "Documentation",
    "Careers",
    "Blog",
    "Security",
    "Support",
    "Community",
    "Roadmap",
    "Status page",
    "Partners",
)

@Composable
fun PillNavbarPage() {
    var open by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val tokens = if (LocalDemoTheme.current.dark) DarkTokens else LightTokens

    LaunchedEffect(open) {
        if (!open) query = ""
    }

    Box(modifier = Modifier.fillMaxSize().background(tokens.pageBg)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Minimal Pill Search",
                color = tokens.panelFg,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "A compact capsule that expands into a searchable list.",
                color = tokens.panelFg.copy(alpha = 0.6f),
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp),
        ) {
            SearchShell(
                open = open,
                query = query,
                tokens = tokens,
                onQuery = { query = it },
                onOpen = { open = true },
                onClose = { open = false },
            )
        }
    }
}

@Composable
private fun SearchShell(
    open: Boolean,
    query: String,
    tokens: PillTokens,
    onQuery: (String) -> Unit,
    onOpen: () -> Unit,
    onClose: () -> Unit,
) {
    val width by animateDpAsState(if (open) 360.dp else 280.dp, tween(600, easing = Expo), label = "shellWidth")
    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(24.dp))
            .background(tokens.shellBg)
            .padding(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(tokens.controlBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !open,
                ) { onOpen() }
                .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                Icon(IconSearchPill, null, tint = tokens.controlFg, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f).height(36.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (open) {
                    if (query.isEmpty()) {
                        Text(
                            "Search",
                            color = tokens.controlFgDim,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQuery,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = tokens.controlFg,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(tokens.controlFg),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        "Search",
                        color = tokens.controlFg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            if (open) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(IconClosePill, null, tint = tokens.controlFg, modifier = Modifier.size(16.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(600, easing = Expo)),
            exit = shrinkVertically(tween(600, easing = Expo)),
        ) {
            val reveal by animateFloatAsState(
                targetValue = if (open) 1f else 0f,
                animationSpec = tween(550, delayMillis = 100, easing = Expo),
                label = "panelReveal",
            )
            val results = SearchItems.filter {
                query.isBlank() || it.contains(query.trim(), ignoreCase = true)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = reveal
                        translationY = (1f - reveal) * 6.dp.toPx()
                    }
                    .padding(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 24.dp),
            ) {
                if (results.isEmpty()) {
                    Text(
                        text = "No results for “${query.trim()}”",
                        color = tokens.panelTag,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        results.forEach { label ->
                            Text(
                                text = label,
                                color = tokens.panelFg,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = (-0.16).sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {}
                                    .padding(vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

