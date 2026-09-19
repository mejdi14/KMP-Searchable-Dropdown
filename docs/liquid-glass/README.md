# Liquid Glass rectangle (Android, Jetpack Compose)

A translucent glass rectangle that you can drag around above a background image. It blurs the image, bends the light along its edges with a slight rainbow split, and has a thin bright rim. It is **not** a dropdown: there is no menu, no popup, no library dependency. Everything is in one Kotlin file (below).

## What you need

- Jetpack Compose UI 1.7 or newer (uses `GraphicsLayer` and `positionOnScreen`). No other libraries.
- Full effect: Android 13+ (API 33). Blur only: Android 12 (API 31-32). Older: flat tint and a border.
- The effect uses Android-only APIs (`RuntimeShader` / AGSL, `RenderEffect`). It will not work in a non-Android target as written.

## Quick start

1. Copy the file at the bottom into your app (package `liquidglass`, or change the package line).
2. Show the demo with any image:

```kotlin
DraggableLiquidGlassDemo(background = painterResource(R.drawable.my_photo))
```

3. Or build your own screen:

```kotlin
val backdrop = rememberGlassBackdrop()
Box(Modifier.fillMaxSize()) {
    Image(
        painter = painterResource(R.drawable.my_photo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().glassBackdropSource(backdrop),
    )
    LiquidGlass(
        backdrop = backdrop,
        modifier = Modifier.size(280.dp, 180.dp),
        cornerRadius = 22.dp,
    )
}
```

`LiquidGlass` takes an optional content lambda (a `BoxScope`), so text or icons can be placed on the glass.

## Rules that must be followed (the usual causes of a broken result)

1. **Mark only the background as the source.** `Modifier.glassBackdropSource(backdrop)` goes on the image or background node. The glass must be a sibling drawn after it, never a child of the source node, or it would sample itself.
2. **Move the glass with `Modifier.offset { IntOffset(...) }`.** Do not move it with `graphicsLayer { translationX = ... }`. The glass reads its position from `onGloballyPositioned`, which is only re-run when layout moves. With a layer-only move, the refraction stays stuck to the old spot.
3. **`cornerRadius` drives both the clip shape and the shader.** Pass it to `LiquidGlass`; do not clip the glass with a different shape.
4. **Do not edit the shader strings casually.** AGSL compile errors only appear at runtime (crash), never at build time. Test on an Android 13+ device or emulator.
5. **If the background scrolls or animates, make the source redraw.** Read the scroll or animation state inside the draw block of `glassBackdropSource`, for example `scrollState.value.let { backdrop.layer.record { ... } }`. A static image does not need this.
6. The glass can be used inside a `Popup` or `Dialog`: it uses `positionOnScreen()` for both the glass and the background, so the two windows agree.

## How it works

`LiquidGlass` stacks five layers inside a `Box` that has a soft shadow and is clipped to the rounded shape:

1. **Body:** draws the background again, blurred (3px) and saturated (x1.4). Needs API 31+.
2. **Tint:** a flat translucent white (`0x1AFFFFFF`).
3. **Bevel:** draws the background a third time through the refraction shader, but only in a band along the inside edge. Needs API 33+.
4. **Lighting:** a shader that adds a thin specular rim, an inner glow and a faint edge shade. Below API 33 this is a gradient border.
5. **Content:** whatever you pass in.

How the background gets into the glass: `glassBackdropSource` records the background into a `GraphicsLayer` and remembers where that layer sits on the screen. Each glass layer is a `graphicsLayer { clip = true; shape = ...; renderEffect = ... }` whose `drawBehind` draws the same recorded layer, shifted by `glassPosition - backdropOrigin`. Because the effect is a `renderEffect` on that layer, it post-processes the pixels of the shifted background.

The bevel shader works on the distance `d` from the rounded-rectangle edge (a signed distance field). `t = d / bevel` goes from 0 at the edge to 1 at the inner end of the band. Pixels with `d <= 0` or `d >= bevel` are transparent. Inside the band:

- The sample position is pushed inward along the edge normal by `refractAmount * (1 - t)^1.3 * (1 + 0.45 * sin(13 t))`. The sine gives the concentric ripple rings.
- A sideways (tangent) push of `0.4 * sin(9 t + 1.2)` adds the swirl.
- Red, green and blue are sampled at slightly different scales of that push (`dispersion`) for the rainbow split.
- The result is faded out toward the inside (`(1 - t)^0.55`) so it blends into the clear middle.

## Tuning knobs

| What | Where | Current value |
|---|---|---|
| Corner radius | `LiquidGlass(cornerRadius = ...)` | 22.dp |
| Blur strength | `glassBody` -> `buildBodyEffect(blurPx = ...)` | 3 |
| Saturation of the body | `glassBody` -> `saturation = ...` | 1.4 |
| Width of the warped edge band | `glassBevel` -> `bevelPx = radiusPx * ...` | 1.4 |
| Strength of the edge warp | `glassBevel` -> `refractPx = radiusPx * ...` | 0.65 |
| Rainbow split | `glassBevel` -> `dispersion = ...` | 0.3 |
| Rim and glow width | `glassLighting` -> `bevel` uniform | radius * 0.8 |
| Rim thickness | `glassLighting` -> `rimWidth` uniform | 1.6.dp |
| Frosted look | `LiquidGlass(tint = ...)` | `0x1AFFFFFF` |
| Drop shadow | `LiquidGlass` -> `shadow(elevation = ...)` | 16.dp |

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| Glass shows the image with no distortion | Device below API 33, or the glass is inside the `glassBackdropSource` node |
| Image inside the glass is offset or does not line up | Position was taken with `positionInWindow`, or the glass is moved by a layer transform (rule 2) |
| Refraction lags behind while dragging | The glass is moved in the layer phase instead of with `offset { }` |
| Crash on start with an AGSL / shader error | A shader string was edited and has a syntax error |
| Glass looks flat with only a border | Android below 13, this is the fallback |

## The code (`LiquidGlass.kt`, verified to compile in this project)

```kotlin
package liquidglass

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val RoundedRectSDF = """
float radiusAt(float2 coord, float4 radii) {
    if (coord.x >= 0.0) {
        if (coord.y <= 0.0) return radii.y;
        else return radii.z;
    } else {
        if (coord.y <= 0.0) return radii.x;
        else return radii.w;
    }
}
float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    float outside = length(max(cornerCoord, 0.0)) - radius;
    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);
    return outside + inside;
}
float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {
        return sign(coord) * normalize(max(cornerCoord, 0.0));
    } else {
        float gradX = step(cornerCoord.y, cornerCoord.x);
        return sign(coord) * float2(gradX, 1.0 - gradX);
    }
}
"""

private val BevelShader = """
uniform shader content;
uniform float2 size;
uniform float4 cornerRadii;
uniform float bevel;
uniform float refractAmount;
uniform float dispersion;
$RoundedRectSDF
half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - halfSize;
    float radius = radiusAt(coord, cornerRadii);
    float sd = sdRoundedRect(p, halfSize, radius);
    float d = -sd;
    if (d <= 0.0 || d >= bevel) return half4(0.0);

    float R = bevel;
    float t = d / R;
    float falloff = pow(1.0 - t, 1.3);
    float ripple = 1.0 + 0.45 * sin(t * 13.0);
    float amount = refractAmount * falloff * ripple;

    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 n = gradSdRoundedRect(p, halfSize, gradRadius);
    float2 tangent = float2(-n.y, n.x);
    float swirl = 0.4 * sin(t * 9.0 + 1.2);
    float2 base = -n * amount + tangent * amount * swirl;
    float disp = dispersion * (1.0 - t);

    half r = content.eval(coord + base * (1.0 + disp)).r;
    half g = content.eval(coord + base).g;
    half b = content.eval(coord + base * (1.0 - disp)).b;

    float weight = pow(1.0 - t, 0.55);
    half3 rgb = half3(r, g, b);
    return half4(rgb * weight, weight);
}
"""

private val LightingShader = """
uniform float2 size;
uniform float4 cornerRadii;
uniform float bevel;
uniform float rimWidth;
$RoundedRectSDF
half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - halfSize;
    float radius = radiusAt(coord, cornerRadii);
    float sd = sdRoundedRect(p, halfSize, radius);
    float d = -sd;
    if (d <= 0.0 || d >= bevel) return half4(0.0);

    float steep = 1.0 - d / bevel;
    float fres = pow(steep, 3.0);

    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 n = gradSdRoundedRect(p, halfSize, gradRadius);
    float facing = dot(n, normalize(float2(-0.55, -0.85)));

    float rim = (1.0 - smoothstep(0.0, rimWidth, d)) * smoothstep(0.0, 0.6, d);
    float rimStrength = 0.3 + 0.7 * max(facing, 0.0) + 0.45 * max(-facing, 0.0);

    float glow = fres * (0.22 + 0.3 * max(facing, 0.0));
    float shade = fres * 0.26 * (1.0 - abs(facing));

    float light = clamp(rim * rimStrength + glow, 0.0, 1.0);
    float a = clamp(light + shade, 0.0, 1.0);
    return half4(half3(light), a);
}
"""

private val FallbackRim = Brush.linearGradient(
    colors = listOf(Color(0xCCFFFFFF), Color(0x1AFFFFFF), Color(0x80FFFFFF)),
)

private fun cornerFloats(radiusPx: Float): FloatArray =
    floatArrayOf(radiusPx, radiusPx, radiusPx, radiusPx)

private fun buildBodyEffect(blurPx: Float, saturation: Float): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val blur = AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
    val matrix = ColorMatrix().apply { setSaturation(saturation) }
    val colorFilter = AndroidRenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix))
    return AndroidRenderEffect.createChainEffect(colorFilter, blur).asComposeRenderEffect()
}

private fun buildBevelEffect(
    size: Size,
    radiusPx: Float,
    bevelPx: Float,
    refractPx: Float,
    dispersion: Float,
): RenderEffect? {
    if (size.width <= 0f || size.height <= 0f) return null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    val shader = RuntimeShader(BevelShader).apply {
        setFloatUniform("size", size.width, size.height)
        setFloatUniform("cornerRadii", cornerFloats(radiusPx))
        setFloatUniform("bevel", bevelPx)
        setFloatUniform("refractAmount", refractPx)
        setFloatUniform("dispersion", dispersion)
    }
    return AndroidRenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
}

class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberGlassBackdrop(): GlassBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

fun Modifier.glassBackdropSource(backdrop: GlassBackdrop): Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionOnScreen() }
    .drawWithContent {
        backdrop.layer.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.layer)
    }

private fun Modifier.sampleBackdrop(
    shape: Shape,
    backdrop: GlassBackdrop,
    effect: (size: Size) -> RenderEffect?,
): Modifier = composed {
    var position by remember { mutableStateOf(Offset.Zero) }
    this
        .onGloballyPositioned { position = it.positionOnScreen() }
        .graphicsLayer {
            clip = true
            this.shape = shape
            renderEffect = effect(size)
        }
        .drawBehind {
            val offset = position - backdrop.origin
            translate(-offset.x, -offset.y) {
                drawLayer(backdrop.layer)
            }
        }
}

private fun Modifier.glassBody(shape: Shape, backdrop: GlassBackdrop): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    return sampleBackdrop(shape, backdrop) { _ ->
        buildBodyEffect(blurPx = 3f, saturation = 1.4f)
    }
}

private fun Modifier.glassBevel(
    shape: Shape,
    backdrop: GlassBackdrop,
    cornerRadius: Dp,
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    return composed {
        val radiusPx = with(androidx.compose.ui.platform.LocalDensity.current) { cornerRadius.toPx() }
        sampleBackdrop(shape, backdrop) { size ->
            buildBevelEffect(
                size = size,
                radiusPx = radiusPx,
                bevelPx = radiusPx * 1.4f,
                refractPx = radiusPx * 0.65f,
                dispersion = 0.3f,
            )
        }
    }
}

private fun Modifier.glassLighting(shape: Shape, cornerRadius: Dp): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this.border(1.5.dp, FallbackRim, shape)
    }
    return this
        .clip(shape)
        .drawWithCache {
            val radiusPx = cornerRadius.toPx()
            val shader = RuntimeShader(LightingShader).apply {
                setFloatUniform("size", size.width, size.height)
                setFloatUniform("cornerRadii", cornerFloats(radiusPx))
                setFloatUniform("bevel", radiusPx * 0.8f)
                setFloatUniform("rimWidth", 1.6.dp.toPx())
            }
            val brush = ShaderBrush(shader)
            onDrawBehind {
                drawRect(brush = brush)
            }
        }
}

@Composable
fun LiquidGlass(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    tint: Color = Color(0x1AFFFFFF),
    content: @Composable BoxScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color(0x33000000),
                spotColor = Color(0x40000000),
            )
            .clip(shape)
    ) {
        Box(Modifier.matchParentSize().glassBody(shape, backdrop))
        Box(Modifier.matchParentSize().background(tint))
        Box(Modifier.matchParentSize().glassBevel(shape, backdrop, cornerRadius))
        Box(Modifier.matchParentSize().glassLighting(shape, cornerRadius))
        content()
    }
}

@Composable
fun DraggableLiquidGlassDemo(background: Painter, modifier: Modifier = Modifier) {
    val backdrop = rememberGlassBackdrop()
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    Box(modifier.fillMaxSize()) {
        Image(
            painter = background,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().glassBackdropSource(backdrop),
        )
        LiquidGlass(
            backdrop = backdrop,
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                .size(280.dp, 180.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        dragOffset += dragAmount
                    }
                },
        )
    }
}
```
