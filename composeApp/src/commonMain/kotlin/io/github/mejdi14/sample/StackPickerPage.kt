package io.github.mejdi14.sample

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign

private const val TranslationDamping = 0.52f
private const val TranslationStiffness = 102.5f
private const val ScaleDamping = 0.80f
private const val ScaleStiffness = 224f
private const val TranslationDelayMillis = 64L
private const val RingStaggerMillis = 53L
private const val ScaleDelayMillis = 230L
private const val ScaleRingStaggerMillis = 34L
private const val ContentOutMillis = 117
private const val ContentInDelayMillis = 133L
private const val ContentInMillis = 150
private const val CollapsedScaleStep = 0.25f
private const val MinCollapsedScale = 0.25f
private const val LiftPerRowHeight = 0.19f
private const val MaxRing = 3
private const val VisibleRows = 5
private const val InitialSelection = 2
private const val WheelScaleStep = 0.07f
private const val WheelFadeStep = 0.3f
private const val SnapIdleMillis = 140L
private const val CentreScrollMillis = 340
private const val SelectionMillis = 220

private val RowHeight = 64.dp
private val RowGap = 6.dp
private val RowCorner = 14.dp
private val EdgeMargin = 40.dp
private val EdgeFade = 48.dp
private val ShadowRoom = 24.dp
private val SelectedLift = 8.dp
private val BadgeSize = 16.dp
private val ContentBlur = 8.dp

private val OpenTranslationSpring = spring(
    dampingRatio = TranslationDamping,
    stiffness = TranslationStiffness,
    visibilityThreshold = 0.001f,
)
private val OpenScaleSpring = spring(
    dampingRatio = ScaleDamping,
    stiffness = ScaleStiffness,
    visibilityThreshold = 0.001f,
)
private val CloseSpring = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = 0.001f,
)

private data class Holding(
    val ticker: String,
    val company: String,
    val value: String,
    val change: String,
    val up: Boolean,
    val tile: Color,
    val tileInk: Color,
    val glyph: String,
)

private val Holdings = listOf(
    Holding("NVDA", "NVIDIA Corporation", "$22,328.03", "+$6,356.81 · +39.90%", true, Color(0xFF76B900), Color(0xFF0B1400), "N"),
    Holding("GOOG", "Alphabet Inc.", "$7,848.54", "−$295.25 · −3.63%", false, Color(0xFFFFFFFF), Color(0xFF4285F4), "G"),
    Holding("NFLX", "Netflix Inc.", "$8,922.83", "+$1,578.78 · +21.50%", true, Color(0xFF141414), Color(0xFFE50914), "N"),
    Holding("ASML", "ASML Holding NV", "$9,332.50", "+$617.65 · +7.04%", true, Color(0xFF1F1BB4), Color(0xFFFFFFFF), "A"),
    Holding("SNAP", "Snap Inc.", "$1,955.39", "+$79.26 · +4.22%", true, Color(0xFFFFFC00), Color(0xFF111111), "S"),
    Holding("AAPL", "Apple Inc.", "$12,410.20", "+$842.11 · +7.28%", true, Color(0xFFE5E5EA), Color(0xFF111111), "A"),
    Holding("MSFT", "Microsoft Corp.", "$10,982.67", "+$1,104.90 · +11.19%", true, Color(0xFF00A4EF), Color(0xFFFFFFFF), "M"),
    Holding("TSLA", "Tesla Inc.", "$4,215.08", "−$612.44 · −12.69%", false, Color(0xFFCC0000), Color(0xFFFFFFFF), "T"),
    Holding("AMZN", "Amazon.com Inc.", "$6,733.91", "+$402.37 · +6.36%", true, Color(0xFFFF9900), Color(0xFF111111), "a"),
    Holding("META", "Meta Platforms", "$5,120.55", "+$988.02 · +23.91%", true, Color(0xFF0866FF), Color(0xFFFFFFFF), "M"),
    Holding("SPOT", "Spotify Technology", "$2,604.12", "−$41.80 · −1.58%", false, Color(0xFF1DB954), Color(0xFF0B0B0B), "S"),
)

private data class StackTokens(
    val pageBg: Color,
    val title: Color,
    val subtitle: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorder: Color,
    val selectedBorder: Color,
    val ink: Color,
    val inkMuted: Color,
    val positive: Color,
    val negative: Color,
    val shadow: Dp,
)

private val DarkStackTokens = StackTokens(
    pageBg = Color(0xFF000000),
    title = Color(0xFFF2F2F2),
    subtitle = Color(0x8CFFFFFF),
    cardTop = Color(0xFF1F1F21),
    cardBottom = Color(0xFF141415),
    cardBorder = Color(0x14FFFFFF),
    selectedBorder = Color(0xD9FFFFFF),
    ink = Color(0xFFF5F5F5),
    inkMuted = Color(0x99FFFFFF),
    positive = Color(0xFF3DD68C),
    negative = Color(0xFFFF5A5F),
    shadow = 0.dp,
)

private val LightStackTokens = StackTokens(
    pageBg = Color(0xFFF2F1EE),
    title = Color(0xFF111111),
    subtitle = Color(0x99111111),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF7F7F6),
    cardBorder = Color(0x14000000),
    selectedBorder = Color(0xE6111111),
    ink = Color(0xFF111111),
    inkMuted = Color(0x8C111111),
    positive = Color(0xFF13A065),
    negative = Color(0xFFD9363E),
    shadow = 10.dp,
)

@Composable
fun StackPickerPage() {
    val tokens = if (LocalDemoTheme.current.dark) DarkStackTokens else LightStackTokens
    var selected by remember { mutableIntStateOf(InitialSelection) }
    var dismissRequests by remember { mutableIntStateOf(0) }
    val viewportHeight = (RowHeight + RowGap) * VisibleRows - RowGap + EdgeMargin * 2
    val marginOverlap = EdgeMargin - 8.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBg)
            .pointerInput(Unit) { detectTapGestures { dismissRequests++ } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Your portfolio,\nbeautifully reimagined.",
                color = tokens.title,
                fontSize = 26.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = marginOverlap),
            )
            StackPicker(
                holdings = Holdings,
                selected = selected,
                tokens = tokens,
                dismissRequests = dismissRequests,
                onSelected = { selected = it },
                modifier = Modifier
                    .zIndex(1f)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .height(viewportHeight),
            )
            Text(
                "Tap to open · scroll or tap a row to pick",
                color = tokens.subtitle,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StackPicker(
    holdings: List<Holding>,
    selected: Int,
    tokens: StackTokens,
    dismissRequests: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(selected)
    var expanded by remember { mutableStateOf(false) }
    var anchor by remember { mutableIntStateOf(selected) }
    var motion by remember { mutableStateOf<Job?>(null) }
    val spread = remember { List(MaxRing + 1) { Animatable(0f) } }
    val grow = remember { List(MaxRing + 1) { Animatable(0f) } }
    val headerContent = remember { Animatable(1f) }
    val rowContent = remember { Animatable(0f) }
    val sideContent = remember { Animatable(0f) }

    val focused by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - centre) }?.index ?: anchor
        }
    }

    fun open() {
        if (expanded) return
        motion?.cancel()
        motion = scope.launch {
            anchor = selected
            listState.requestScrollToItem(selected)
            headerContent.snapTo(1f)
            rowContent.snapTo(0f)
            sideContent.snapTo(0f)
            spread.forEach { it.snapTo(0f) }
            grow.forEach { it.snapTo(0f) }
            expanded = true
            launch { headerContent.animateTo(0f, tween(ContentOutMillis, easing = LinearOutSlowInEasing)) }
            launch {
                delay(ContentInDelayMillis)
                launch { sideContent.animateTo(1f, tween(ContentInMillis, easing = FastOutSlowInEasing)) }
                rowContent.animateTo(1f, tween(ContentInMillis, easing = FastOutSlowInEasing))
            }
            spread.forEachIndexed { ring, progress ->
                launch {
                    delay(TranslationDelayMillis + ring * RingStaggerMillis)
                    progress.animateTo(1f, OpenTranslationSpring)
                }
            }
            (1..MaxRing).forEach { ring ->
                launch {
                    delay(ScaleDelayMillis + (ring - 1) * ScaleRingStaggerMillis)
                    grow[ring].animateTo(1f, OpenScaleSpring)
                }
            }
        }
    }

    fun close(target: Int) {
        if (!expanded) return
        motion?.cancel()
        motion = scope.launch {
            val targetRow = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == target }
            when {
                targetRow == null -> listState.animateScrollToItem(target)
                targetRow.offset != 0 -> listState.animateScrollBy(
                    targetRow.offset.toFloat(),
                    tween(CentreScrollMillis, easing = FastOutSlowInEasing),
                )
            }
            anchor = target
            val steps = mutableListOf<Job>()
            steps += launch { rowContent.animateTo(0f, tween(ContentOutMillis)) }
            (MaxRing downTo 1).forEach { ring ->
                val wait = (MaxRing - ring) * RingStaggerMillis
                steps += launch {
                    delay(wait)
                    spread[ring].animateTo(0f, CloseSpring)
                }
                steps += launch {
                    delay(wait)
                    grow[ring].animateTo(0f, CloseSpring)
                }
            }
            steps += launch {
                delay(MaxRing * RingStaggerMillis)
                spread[0].animateTo(0f, CloseSpring)
            }
            steps += launch {
                delay(ContentOutMillis.toLong())
                headerContent.animateTo(1f, tween(ContentInMillis, easing = FastOutSlowInEasing))
            }
            steps.joinAll()
            onSelected(target)
            expanded = false
        }
    }

    LaunchedEffect(dismissRequests) {
        if (dismissRequests > 0) close(focused)
    }

    LaunchedEffect(expanded) {
        if (!expanded) return@LaunchedEffect
        snapshotFlow { listState.isScrollInProgress }.collectLatest { scrolling ->
            if (scrolling || motion?.isActive == true) return@collectLatest
            delay(SnapIdleMillis)
            val centred = focused
            val offCentre = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == centred }?.offset ?: 0
            if (offCentre != 0) listState.animateScrollToItem(centred)
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (expanded) {
            LazyColumn(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState),
                verticalArrangement = Arrangement.spacedBy(RowGap),
                contentPadding = PaddingValues(
                    horizontal = ShadowRoom,
                    vertical = (RowHeight + RowGap) * 2 + EdgeMargin,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .layout { measurable, constraints ->
                        val room = ShadowRoom.roundToPx()
                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = constraints.minWidth + room * 2,
                                maxWidth = constraints.maxWidth + room * 2,
                            ),
                        )
                        layout(constraints.maxWidth, placeable.height) { placeable.place(-room, 0) }
                    }
                    .graphicsLayer {
                        translationY = -LiftPerRowHeight * RowHeight.toPx() * spread[0].value
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val fade = EdgeFade.toPx() / size.height
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.Transparent,
                                fade to Color.Black,
                                1f - fade to Color.Black,
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                itemsIndexed(holdings) { index, holding ->
                    val distance = index - anchor
                    val ring = min(abs(distance), MaxRing)
                    val centred = index == focused
                    val selection by animateFloatAsState(
                        targetValue = if (centred && rowContent.value > 0.5f) 1f else 0f,
                        animationSpec = tween(SelectionMillis, easing = FastOutSlowInEasing),
                    )
                    val rowPitch = with(LocalDensity.current) { (RowHeight + RowGap).toPx() }
                    HoldingCard(
                        holding = holding,
                        tokens = tokens,
                        headerAlpha = if (distance == 0) headerContent.value else 0f,
                        rowAlpha = if (distance == 0) rowContent.value else sideContent.value,
                        selection = selection,
                        contentFade = {
                            val rowsAway = listState.rowsFromCentre(index, rowPitch)
                            (1f - WheelFadeStep * rowsAway).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .zIndex(-abs(distance).toFloat())
                            .graphicsLayer {
                                val rowsAway = listState.rowsFromCentre(index, rowPitch)
                                val wheelScale = 1f - WheelScaleStep * rowsAway
                                scaleX = wheelScale
                                scaleY = wheelScale
                                if (distance != 0) {
                                    val rowHeight = RowHeight.toPx()
                                    val restOffset = abs(distance) * (RowHeight + RowGap).toPx()
                                    val collapsedScale = (1f - CollapsedScaleStep * abs(distance))
                                        .coerceAtLeast(MinCollapsedScale)
                                    val collapsedOffset = if (abs(distance) == 1) (1f - collapsedScale) * rowHeight / 2f else 0f
                                    val offset = collapsedOffset + (restOffset - collapsedOffset) * spread[ring].value
                                    translationY = sign(distance.toFloat()) * (offset - restOffset)
                                    val scale = collapsedScale + (1f - collapsedScale) * grow[ring].value
                                    scaleX = scale * wheelScale
                                    scaleY = scale * wheelScale
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { close(index) },
                    )
                }
            }
        } else {
            HoldingCard(
                holding = holdings[selected],
                tokens = tokens,
                headerAlpha = headerContent.value,
                rowAlpha = 0f,
                selection = 0f,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { open() },
            )
        }
    }
}

private fun LazyListState.rowsFromCentre(index: Int, rowPitch: Float): Float {
    val info = layoutInfo
    val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return MaxRing.toFloat()
    return min(abs(item.offset + item.size / 2f - centre) / rowPitch, MaxRing.toFloat())
}

@Composable
private fun HoldingCard(
    holding: Holding,
    tokens: StackTokens,
    headerAlpha: Float,
    rowAlpha: Float,
    selection: Float,
    modifier: Modifier = Modifier,
    contentFade: () -> Float = { 1f },
) {
    val shape = RoundedCornerShape(RowCorner)
    val elevation = if (tokens.shadow > 0.dp) tokens.shadow + SelectedLift * selection else 0.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(RowHeight)
            .shadow(elevation, shape, clip = false)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(tokens.cardTop, tokens.cardBottom)))
            .border(
                width = 1.dp + 0.5.dp * selection,
                color = lerp(tokens.cardBorder, tokens.selectedBorder, selection),
                shape = shape,
            ),
    ) {
        if (headerAlpha > 0.01f) {
            CollapsedContent(
                holding = holding,
                tokens = tokens,
                modifier = Modifier
                    .graphicsLayer { alpha = headerAlpha }
                    .blur(ContentBlur * (1f - headerAlpha)),
            )
        }
        if (rowAlpha > 0.01f) {
            ExpandedContent(
                holding = holding,
                tokens = tokens,
                selection = selection,
                modifier = Modifier
                    .graphicsLayer { alpha = rowAlpha * maxOf(contentFade(), selection) }
                    .blur(ContentBlur * (1f - rowAlpha)),
            )
        }
    }
}

@Composable
private fun CollapsedContent(holding: Holding, tokens: StackTokens, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TickerTile(holding, size = 28.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            holding.ticker,
            color = tokens.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "  ·  ${holding.company}",
            color = tokens.inkMuted,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text("Switch", color = tokens.inkMuted, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        UpDownChevrons(tokens.inkMuted)
    }
}

@Composable
private fun ExpandedContent(
    holding: Holding,
    tokens: StackTokens,
    selection: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            TickerTile(holding, size = 36.dp)
            if (selection > 0.01f) {
                SelectedBadge(
                    tokens = tokens,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 5.dp, y = 5.dp)
                        .graphicsLayer {
                            scaleX = selection
                            scaleY = selection
                            alpha = selection
                        },
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(holding.ticker, color = tokens.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                holding.company,
                color = tokens.inkMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(holding.value, color = tokens.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                holding.change,
                color = if (holding.up) tokens.positive else tokens.negative,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TickerTile(holding: Holding, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(holding.tile),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            holding.glyph,
            color = holding.tileInk,
            fontSize = (size.value * 0.5f).sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SelectedBadge(tokens: StackTokens, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(BadgeSize)) {
        val radius = size.minDimension / 2f
        drawCircle(tokens.cardTop, radius)
        drawCircle(tokens.ink, radius - 1.5.dp.toPx())
        val stroke = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tokens.cardTop, Offset(w * 0.3f, h * 0.52f), Offset(w * 0.45f, h * 0.66f), stroke, StrokeCap.Round)
        drawLine(tokens.cardTop, Offset(w * 0.45f, h * 0.66f), Offset(w * 0.71f, h * 0.38f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun UpDownChevrons(color: Color) {
    Canvas(modifier = Modifier.size(width = 10.dp, height = 16.dp)) {
        val stroke = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * 0.1f, h * 0.38f), Offset(w * 0.5f, h * 0.12f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.12f), Offset(w * 0.9f, h * 0.38f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.1f, h * 0.62f), Offset(w * 0.5f, h * 0.88f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.88f), Offset(w * 0.9f, h * 0.62f), stroke, StrokeCap.Round)
    }
}
