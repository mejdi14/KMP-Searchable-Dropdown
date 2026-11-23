package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

internal actual fun createPixelRevealShader(source: String): PixelRevealShader? =
    runCatching { SkiaPixelRevealShader(RuntimeEffect.makeForShader(source)) }.getOrNull()

private class SkiaPixelRevealShader(private val runtimeEffect: RuntimeEffect) : PixelRevealShader {
    override fun effect(uniforms: PixelRevealUniforms): RenderEffect {
        val builder = RuntimeShaderBuilder(runtimeEffect)
        builder.uniform("size", uniforms.width, uniforms.height)
        builder.uniform("cell", uniforms.cell)
        builder.uniform("time", uniforms.time)
        builder.uniform("closing", if (uniforms.closing) 1f else 0f)
        builder.uniform("fromBottom", if (uniforms.fromBottom) 1f else 0f)
        builder.uniform("seed", uniforms.seed)
        builder.uniform("tint", uniforms.tint.red, uniforms.tint.green, uniforms.tint.blue, 1f)
        builder.uniform("surface", uniforms.surface.red, uniforms.surface.green, uniforms.surface.blue, 1f)
        return ImageFilter.makeRuntimeShader(builder, "content", null).asComposeRenderEffect()
    }
}
