package io.github.mejdi14.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kmp_searchable_dropdown.composeapp.generated.resources.Res
import kmp_searchable_dropdown.composeapp.generated.resources.student1
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

private data class ProfilePalette(
    val cardBg: Color,
    val textMain: Color,
    val textSecondary: Color,
    val hoverBg: Color,
    val border: Color,
    val proBg: Color,
    val proText: Color,
    val toggleBg: Color,
    val toggleBgHover: Color,
)

private val LightProfile = ProfilePalette(
    cardBg = Color(0xFFFFFFFF),
    textMain = Color(0xFF111111),
    textSecondary = Color(0xFF555555),
    hoverBg = Color(0xFFF4F4F5),
    border = Color(0xFFE5E5E5),
    proBg = Color(0xFFFDF4FF),
    proText = Color(0xFFD946EF),
    toggleBg = Color(0xFFEAEAEA),
    toggleBgHover = Color(0xFFE0E0E0),
)

private val DarkProfile = ProfilePalette(
    cardBg = Color(0xFF17171A),
    textMain = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA0A0A8),
    hoverBg = Color(0xFF23232A),
    border = Color(0xFF2A2A31),
    proBg = Color(0xFF2A1132),
    proText = Color(0xFFE879F9),
    toggleBg = Color(0xFF23232A),
    toggleBgHover = Color(0xFF2E2E36),
)

private fun strokeIcon(data: String, strokeWidth: Float = 1.5f): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

private fun fillIcon(data: String): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        fill = SolidColor(Color.Black),
    ).build()

private val IconProfile = strokeIcon("M20 21v-2a4 4 0 0 0 -4 -4H8a4 4 0 0 0 -4 4v2 M12 3a4 4 0 1 0 0 8a4 4 0 1 0 0 -8")
private val IconCommunity = strokeIcon("M14 9a2 2 0 0 1 -2 2H6l-4 4V4c0 -1.1 .9 -2 2 -2h8a2 2 0 0 1 2 2z M18 9h2a2 2 0 0 1 2 2v11l-4 -4h-6a2 2 0 0 1 -2 -2v-1")
private val IconSubscription = strokeIcon("M3 4h18a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2H3a2 2 0 0 1 -2 -2V6a2 2 0 0 1 2 -2z M1 10h22")
private val IconSettings = strokeIcon("M7 7h10a5 5 0 0 1 0 10H7a5 5 0 0 1 0 -10z M8 10a2 2 0 1 0 0 4a2 2 0 1 0 0 -4")
private val IconHelp = strokeIcon("M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0 -20 M12 16v-4 M12 8h.01")
private val IconSignOut = strokeIcon("M9 21H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2h4 M16 17l5 -5l-5 -5 M21 12H9")
private val IconSun = strokeIcon(
    "M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0 -8 M12 2v2 M12 20v2 M4.93 4.93l1.41 1.41 " +
        "M17.66 17.66l1.41 1.41 M2 12h2 M20 12h2 M4.93 19.07l1.41 -1.41 M17.66 6.34l1.41 -1.41",
    strokeWidth = 1.8f,
)
private val IconMoon = strokeIcon("M21 12.79A9 9 0 1 1 11.21 3A7 7 0 0 0 21 12.79z", strokeWidth = 1.8f)
private val IconBolt = fillIcon("M13 2L3 14L12 14L11 22L21 10L12 10L13 2z")

private val Springy = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
private val SmoothOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun ProfileMenuPage(
    index: String,
    total: Int,
    dark: Boolean,
    onToggleTheme: () -> Unit,
) {
    val demoColors = LocalDemoColors.current
    val palette = if (demoColors.isDark) DarkProfile else LightProfile

    var open by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThemeToggleRound(dark = dark, palette = palette, onToggle = onToggleTheme)
            ProfileAvatar(
                open = open,
                cardBg = palette.cardBg,
                onToggle = { open = !open },
                palette = palette,
                onDismiss = { open = false },
            )
        }

        Spacer(Modifier.height(56.dp))
        Text(
            text = "$index — ${total.toString().padStart(2, '0')}",
            color = demoColors.muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Profile menu",
            color = demoColors.onSurface,
            fontFamily = FontFamily.Serif,
            fontSize = 30.sp,
            letterSpacing = (-0.4).sp,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "A gradient-ring avatar with a themed hover menu — staggered items, an inline PRO badge and a round sun/moon toggle.",
            color = demoColors.muted,
            fontSize = 15.sp,
            lineHeight = 23.sp,
        )
    }
}

@Composable
private fun ThemeToggleRound(dark: Boolean, palette: ProfilePalette, onToggle: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val d by animateFloatAsState(
        targetValue = if (dark) 1f else 0f,
        animationSpec = tween(500, easing = Springy),
        label = "themeToggle",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (hovered) palette.toggleBgHover else palette.toggleBg)
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) { onToggle() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = IconSun,
            contentDescription = null,
            tint = palette.textMain,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    alpha = d
                    val s = lerp(0.6f, 1f, d)
                    scaleX = s
                    scaleY = s
                    rotationZ = lerp(-90f, 0f, d)
                },
        )
        Icon(
            imageVector = IconMoon,
            contentDescription = null,
            tint = palette.textMain,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer {
                    alpha = 1f - d
                    val s = lerp(1f, 0.6f, d)
                    scaleX = s
                    scaleY = s
                    rotationZ = lerp(0f, 90f, d)
                },
        )
    }
}

@Composable
private fun ProfileAvatar(
    open: Boolean,
    cardBg: Color,
    palette: ProfilePalette,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
) {
    val density = LocalDensity.current
    var anchor by remember { mutableStateOf(IntRect.Zero) }
    val ringScale by animateFloatAsState(
        targetValue = if (open) 1.05f else 1f,
        animationSpec = tween(300, easing = Springy),
        label = "ring",
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .onGloballyPositioned {
                val p = it.positionInWindow()
                anchor = IntRect(
                    left = p.x.roundToInt(),
                    top = p.y.roundToInt(),
                    right = p.x.roundToInt() + it.size.width,
                    bottom = p.y.roundToInt() + it.size.height,
                )
            }
            .graphicsLayer { scaleX = ringScale; scaleY = ringScale }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onToggle() },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFF9A9E), Color(0xFFFECFEF), Color(0xFFA1C4FD)),
                        start = Offset(0f, 0f),
                        end = Offset(140f, 140f),
                    )
                )
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(cardBg)
                .padding(2.5.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.student1),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        }
    }

    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(open) {
        if (open) mounted = true
    }
    val progress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(300, easing = SmoothOut),
        label = "menu",
        finishedListener = { if (it == 0f) mounted = false },
    )

    if (mounted) {
        val gapPx = with(density) { 14.dp.roundToPx() }
        val provider = remember(anchor, gapPx) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: androidx.compose.ui.unit.IntSize,
                    layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                    popupContentSize: androidx.compose.ui.unit.IntSize,
                ): IntOffset = IntOffset(
                    x = (anchor.right - popupContentSize.width).coerceAtLeast(0),
                    y = anchor.bottom + gapPx,
                )
            }
        }
        Popup(
            popupPositionProvider = provider,
            onDismissRequest = onDismiss,
            properties = PopupProperties(focusable = true),
        ) {
            DropdownMenuContent(open = open, progress = progress, palette = palette)
        }
    }
}

@Composable
private fun DropdownMenuContent(open: Boolean, progress: Float, palette: ProfilePalette) {
    val density = LocalDensity.current
    val ty = with(density) { (-10).dp.toPx() }
    Column(
        modifier = Modifier
            .width(250.dp)
            .graphicsLayer {
                alpha = progress
                val s = lerp(0.96f, 1f, progress)
                scaleX = s
                scaleY = s
                translationY = ty * (1f - progress)
                transformOrigin = TransformOrigin(1f, 0f)
            }
            .shadow(22.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBg)
            .padding(8.dp),
    ) {
        MenuItemRow(IconProfile, "Profile", palette, open, 0)
        MenuItemRow(IconCommunity, "Community", palette, open, 1)
        MenuItemRow(IconSubscription, "Subscription", palette, open, 2, pro = true)
        MenuItemRow(IconSettings, "Settings", palette, open, 3)

        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .height(1.dp)
                .background(palette.border)
        )

        MenuItemRow(IconHelp, "Help center", palette, open, 4)
        MenuItemRow(IconSignOut, "Sign out", palette, open, 5)
    }
}

@Composable
private fun MenuItemRow(
    icon: ImageVector,
    label: String,
    palette: ProfilePalette,
    open: Boolean,
    order: Int,
    pro: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val itemProgress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(400, delayMillis = 30 + order * 30, easing = SmoothOut),
        label = "item$order",
    )
    val tx = with(LocalDensity.current) { (-6).dp.toPx() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = itemProgress
                translationX = tx * (1f - itemProgress)
            }
            .clip(RoundedCornerShape(10.dp))
            .background(if (hovered) palette.hoverBg else Color.Transparent)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null) {}
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (hovered) palette.textMain else palette.textSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = palette.textMain,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
        )
        if (pro) {
            Spacer(Modifier.weight(1f))
            ProBadge(palette)
        }
    }
}

@Composable
private fun ProBadge(palette: ProfilePalette) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(palette.proBg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = IconBolt,
            contentDescription = null,
            tint = palette.proText,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = "PRO",
            color = palette.proText,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
        )
    }
}
