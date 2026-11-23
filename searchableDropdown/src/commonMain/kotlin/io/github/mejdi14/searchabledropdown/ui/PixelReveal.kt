package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.random.Random

private const val FieldEdge = 0.02f
private const val NoiseRate = 60f
private const val LightMix = 0.93f
private const val SeedRange = 1000
private const val MillisPerSecond = 1000f

private const val OpenDepthRate = 0.534f
private const val OpenSideRate = 0.282f
private const val OpenStretchX = 1.923f
private const val OpenStretchXTau = 0.269f
private const val OpenSquashY = 0.338f
private const val OpenSquashYTau = 0.088f
private const val OpenCoverStart = 0.177f
private const val OpenCoverEnd = 0.245f
private const val SettleDepthRate = 0.32f
private const val SettleSideRate = 0.215f
private const val OpenLightenStart = 0.345f
private const val OpenLightenEnd = 0.443f
private const val OpenContentStart = 0.43f
private const val OpenContentEnd = 0.53f

private const val CloseDepthRate = -0.255f
private const val CloseSideRate = -0.169f
private const val CloseSpreadX = 0.484f
private const val CloseSpreadXTau = 0.475f
private const val CloseContentStart = 0.228f
private const val CloseContentEnd = 0.304f
private const val CloseCoverStart = 0.327f
private const val CloseCoverEnd = 0.41f
private const val CloseDarkenStart = 0.24f
private const val CloseDarkenEnd = 0.307f

private val ShadeLevels = floatArrayOf(0f, 0.1f, 0.25f, 0.5f, 0.75f, 0.9f, 1f)
private val ShadeQuantiles = floatArrayOf(0f, 0.034f, 0.114f, 0.238f, 0.35f, 0.72f, 1f)

internal class PixelRevealUniforms(
    val width: Float,
    val height: Float,
    val cell: Float,
    val time: Float,
    val closing: Boolean,
    val fromBottom: Boolean,
    val seed: Float,
    val tint: Color,
    val surface: Color,
)

internal interface PixelRevealShader {
    fun effect(uniforms: PixelRevealUniforms): RenderEffect
}

internal expect fun createPixelRevealShader(source: String): PixelRevealShader?

private enum class CellState { Empty, Content, Particle }

private class CellSample(var state: CellState = CellState.Empty, var mix: Float = 0f)

private object PixelField {
    fun stretchX(time: Float, closing: Boolean) =
        if (closing) 1f + CloseSpreadX * (1f - exp(-time / CloseSpreadXTau)) else 1f + (OpenStretchX - 1f) * exp(-time / OpenStretchXTau)

    fun stretchY(time: Float, closing: Boolean) =
        if (closing) 1f else 1f + (OpenSquashY - 1f) * exp(-time / OpenSquashYTau)

    fun sample(column: Int, row: Int, u: PixelRevealUniforms, out: CellSample): Boolean {
        val centreX = (column + 0.5f) * u.cell
        val centreY = (row + 0.5f) * u.cell
        val flatX = (centreX - u.width / 2f) / u.width
        val flatDepth = (if (u.fromBottom) u.height - centreY else centreY) / u.width
        val x = flatX / stretchX(u.time, u.closing)
        val depth = flatDepth / stretchY(u.time, u.closing)
        if (abs(x) > 0.5f + FieldEdge || depth > u.height / u.width + FieldEdge || depth < -FieldEdge) return false
        val tick = floor(u.time * NoiseRate)
        val noise = hash(column.toFloat(), row.toFloat(), tick + u.seed)
        val pick = hash(column + 17f, row + 17f, tick * 1.37f + u.seed)
        if (u.closing) {
            val phase = u.time - (CloseDepthRate * depth + CloseSideRate * abs(x))
            val contentChance = 1f - smoothstep(CloseContentStart, CloseContentEnd, phase)
            val coverChance = 1f - smoothstep(CloseCoverStart, CloseCoverEnd, phase)
            out.mix = mixOf(LightMix, shadeAt(pick), smoothstep(CloseDarkenStart, CloseDarkenEnd, phase))
            out.state = pickState(noise, contentChance, coverChance)
        } else {
            val front = u.time - (OpenDepthRate * depth + OpenSideRate * abs(x))
            val settle = u.time - (SettleDepthRate * flatDepth + SettleSideRate * abs(flatX))
            val contentChance = smoothstep(OpenContentStart, OpenContentEnd, settle)
            val coverChance = smoothstep(OpenCoverStart, OpenCoverEnd, front)
            out.mix = mixOf(shadeAt(pick), LightMix, smoothstep(OpenLightenStart, OpenLightenEnd, settle))
            out.state = pickState(noise, contentChance, coverChance)
        }
        return true
    }

    private fun pickState(noise: Float, contentChance: Float, coverChance: Float) = when {
        noise < contentChance -> CellState.Content
        noise < coverChance -> CellState.Particle
        else -> CellState.Empty
    }

    private fun hash(a: Float, b: Float, c: Float): Float {
        var x = fract(a * 0.1031f)
        var y = fract(b * 0.1031f)
        var z = fract(c * 0.1031f)
        val d = x * (z + 31.32f) + y * (y + 31.32f) + z * (x + 31.32f)
        x += d
        y += d
        z += d
        return fract((x + y) * z)
    }

    private fun fract(v: Float) = v - floor(v)

    private fun smoothstep(from: Float, to: Float, v: Float): Float {
        val t = ((v - from) / (to - from)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun mixOf(a: Float, b: Float, t: Float) = a + (b - a) * t

    private fun shadeAt(level: Float): Float {
        for (i in 1 until ShadeLevels.size) {
            if (level < ShadeLevels[i]) {
                val span = (level - ShadeLevels[i - 1]) / (ShadeLevels[i] - ShadeLevels[i - 1])
                return mixOf(ShadeQuantiles[i - 1], ShadeQuantiles[i], span)
            }
        }
        return 1f
    }
}

private fun Float.sksl(): String = toString()

private fun shadeFunction(): String = buildString {
    append("float shadeAt(float u) {\n")
    for (i in 1 until ShadeLevels.size) {
        val from = ShadeLevels[i - 1].sksl()
        val to = ShadeLevels[i].sksl()
        append("    if (u < $to) return mix(${ShadeQuantiles[i - 1].sksl()}, ${ShadeQuantiles[i].sksl()}, (u - $from) / ($to - $from));\n")
    }
    append("    return 1.0;\n}\n")
}

internal val PixelRevealShaderSource: String = """
uniform shader content;
uniform float2 size;
uniform float cell;
uniform float time;
uniform float closing;
uniform float fromBottom;
uniform float seed;
uniform float4 tint;
uniform float4 surface;

float hash(float3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

${shadeFunction()}
half4 main(float2 coord) {
    float2 g = floor(coord / cell);
    float2 centre = (g + 0.5) * cell;
    float stretchX = closing > 0.5
        ? 1.0 + ${CloseSpreadX.sksl()} * (1.0 - exp(-time / ${CloseSpreadXTau.sksl()}))
        : 1.0 + (${OpenStretchX.sksl()} - 1.0) * exp(-time / ${OpenStretchXTau.sksl()});
    float stretchY = closing > 0.5 ? 1.0 : 1.0 + (${OpenSquashY.sksl()} - 1.0) * exp(-time / ${OpenSquashYTau.sksl()});
    float flatX = (centre.x - size.x * 0.5) / size.x;
    float flatDepth = (fromBottom > 0.5 ? size.y - centre.y : centre.y) / size.x;
    float x = flatX / stretchX;
    float depth = flatDepth / stretchY;
    if (abs(x) > 0.5 + ${FieldEdge.sksl()} || depth > size.y / size.x + ${FieldEdge.sksl()} || depth < -${FieldEdge.sksl()}) {
        return half4(0.0);
    }
    float tick = floor(time * ${NoiseRate.sksl()});
    float noise = hash(float3(g, tick + seed));
    float pick = hash(float3(g + 17.0, tick * 1.37 + seed));
    float contentChance;
    float coverChance;
    float mixAmount;
    if (closing > 0.5) {
        float phase = time - (${CloseDepthRate.sksl()} * depth + ${CloseSideRate.sksl()} * abs(x));
        contentChance = 1.0 - smoothstep(${CloseContentStart.sksl()}, ${CloseContentEnd.sksl()}, phase);
        coverChance = 1.0 - smoothstep(${CloseCoverStart.sksl()}, ${CloseCoverEnd.sksl()}, phase);
        mixAmount = mix(${LightMix.sksl()}, shadeAt(pick), smoothstep(${CloseDarkenStart.sksl()}, ${CloseDarkenEnd.sksl()}, phase));
    } else {
        float front = time - (${OpenDepthRate.sksl()} * depth + ${OpenSideRate.sksl()} * abs(x));
        float settle = time - (${SettleDepthRate.sksl()} * flatDepth + ${SettleSideRate.sksl()} * abs(flatX));
        contentChance = smoothstep(${OpenContentStart.sksl()}, ${OpenContentEnd.sksl()}, settle);
        coverChance = smoothstep(${OpenCoverStart.sksl()}, ${OpenCoverEnd.sksl()}, front);
        mixAmount = mix(shadeAt(pick), ${LightMix.sksl()}, smoothstep(${OpenLightenStart.sksl()}, ${OpenLightenEnd.sksl()}, settle));
    }
    if (noise < contentChance) return content.eval(coord);
    if (noise < coverChance) return half4(half3(mix(tint.rgb, surface.rgb, mixAmount)), 1.0);
    return half4(0.0);
}
"""

@Composable
internal fun AnimatedVisibilityScope.pixelRevealModifier(
    animation: PopupAnimation.Pixels,
    openAbove: Boolean,
    surface: Color,
    shape: Shape,
): Modifier {
    val progress = transition.animateFloat(
        transitionSpec = {
            val millis = if (targetState == EnterExitState.Visible) animation.enterMillis else animation.exitMillis
            tween(millis, easing = LinearEasing)
        },
        label = "popupPixels",
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    val closing = transition.targetState != EnterExitState.Visible
    val running = transition.currentState != transition.targetState
    val seed = remember(closing) { Random.nextInt(SeedRange).toFloat() }
    val shader = remember { createPixelRevealShader(PixelRevealShaderSource) }
    val clipped = Modifier.clip(shape)
    if (!running) return clipped
    fun uniforms(width: Float, height: Float, cell: Float) = PixelRevealUniforms(
        width = width,
        height = height,
        cell = cell,
        time = elapsedSeconds(progress, closing, animation),
        closing = closing,
        fromBottom = openAbove,
        seed = seed,
        tint = animation.tint,
        surface = surface,
    )
    return if (shader != null) {
        clipped.graphicsLayer {
            renderEffect = shader.effect(uniforms(size.width, size.height, animation.cellSize.toPx()))
        }
    } else {
        clipped
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val cell = animation.cellSize.toPx()
                val u = uniforms(size.width, size.height, cell)
                val square = Size(cell, cell)
                val sample = CellSample()
                for (row in 0 until ceil(size.height / cell).toInt()) {
                    for (column in 0 until ceil(size.width / cell).toInt()) {
                        val topLeft = Offset(column * cell, row * cell)
                        val inField = PixelField.sample(column, row, u, sample)
                        when {
                            !inField || sample.state == CellState.Empty ->
                                drawRect(Color.Black, topLeft, square, blendMode = BlendMode.Clear)
                            sample.state == CellState.Particle ->
                                drawRect(lerp(u.tint, u.surface, sample.mix), topLeft, square, blendMode = BlendMode.Src)
                        }
                    }
                }
            }
    }
}

private fun elapsedSeconds(progress: State<Float>, closing: Boolean, animation: PopupAnimation.Pixels): Float =
    if (closing) (1f - progress.value) * animation.exitMillis / MillisPerSecond
    else progress.value * animation.enterMillis / MillisPerSecond
