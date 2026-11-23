package io.github.mejdi14.searchabledropdown.ui

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

internal actual fun createPixelRevealShader(source: String): PixelRevealShader? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching { AgslPixelRevealShader(source) }.getOrNull()
    } else {
        null
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class AgslPixelRevealShader(source: String) : PixelRevealShader {
    private val shader = RuntimeShader(source)

    override fun effect(uniforms: PixelRevealUniforms): RenderEffect {
        shader.setFloatUniform("size", uniforms.width, uniforms.height)
        shader.setFloatUniform("cell", uniforms.cell)
        shader.setFloatUniform("time", uniforms.time)
        shader.setFloatUniform("closing", if (uniforms.closing) 1f else 0f)
        shader.setFloatUniform("fromBottom", if (uniforms.fromBottom) 1f else 0f)
        shader.setFloatUniform("seed", uniforms.seed)
        shader.setFloatUniform("tint", uniforms.tint.red, uniforms.tint.green, uniforms.tint.blue, 1f)
        shader.setFloatUniform("surface", uniforms.surface.red, uniforms.surface.green, uniforms.surface.blue, 1f)
        return AndroidRenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }
}
