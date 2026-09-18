package com.example.editor

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.annotation.RequiresApi
import kotlin.math.max
import kotlin.math.roundToInt

/** Preview policy is independent from the original-resolution export contract. */
data class EditorPreviewPolicy(val sourceEdge: Int, val interactiveEdge: Int) {
    companion object {
        fun liveEdge(expensive: Boolean): Int = if (expensive) 512 else 768
        fun choose(memoryMb: Int, viewportEdge: Int, expensive: Boolean = false): EditorPreviewPolicy {
            val budget = when { memoryMb <= 128 -> 768; memoryMb <= 256 -> 1024; else -> 1440 }
            return EditorPreviewPolicy(viewportEdge.coerceIn(512, budget), liveEdge(expensive))
        }

        fun forDevice(context: Context): EditorPreviewPolicy {
            val memory = (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).memoryClass
            val metrics = context.resources.displayMetrics
            return choose(memory, max(metrics.widthPixels, metrics.heightPixels))
        }
    }
}

/** The color cube is generated from the production pixel math, not a substitute look. */
object EditorColorCube {
    const val EDGE = 17
    const val WIDTH = EDGE * EDGE
    private val identity = IntArray(EDGE * EDGE * EDGE) { index ->
        val red = index % EDGE
        val green = index / WIDTH
        val blue = index / EDGE % EDGE
        fun channel(value: Int) = (value * 255f / (EDGE - 1)).roundToInt()
        (0xff shl 24) or (channel(red) shl 16) or (channel(green) shl 8) or channel(blue)
    }

    fun pixels(state: EditorState): IntArray = identity.clone().also {
        EditorPixelEngine.processPixelsInPlace(it, state)
    }

    fun toneState(state: EditorState) = EditorState(
        light = state.light, color = state.color, colorMix = state.colorMix,
        splitTone = state.splitTone, colorGrading = state.colorGrading,
        hsl = state.hsl, curves = state.curves, filter = state.filter
    )

    fun withoutTone(state: EditorState) = state.copy(
        effects = PremiumFilterCatalog.effects(state),
        light = LightAdjustments(), color = ColorAdjustments(), colorMix = ColorMixAdjustments(),
        splitTone = SplitToneAdjustments(), colorGrading = ColorGradingAdjustments(),
        hsl = HslAdjustments(), curves = CurvesAdjustments(), filter = FilterAdjustment(),
        overlays = OverlayAdjustments(frame = state.overlays.frame)
    )
}

/** One platform shader on Android 13+. Eight bounded LUT reads, no source upload per slider event. */
@RequiresApi(33)
class EditorToneShader {
    val shader = RuntimeShader(SOURCE)
    // Each published cube is immutable. Never mutate/recycle a texture the render thread can read.
    private var cube: Bitmap? = null

    fun setCube(pixels: IntArray) {
        val next = Bitmap.createBitmap(pixels, EditorColorCube.WIDTH, EditorColorCube.EDGE, Bitmap.Config.ARGB_8888)
        cube = next
        shader.setInputShader("cube", BitmapShader(next, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
    }

    companion object {
        const val SOURCE = """
            uniform shader image;
            uniform shader cube;
            half3 sampleCube(float3 p) {
                return cube.eval(float2(p.z * 17.0 + p.x + 0.5, p.y + 0.5)).rgb;
            }
            half4 main(float2 p) {
                half4 original = image.eval(p);
                float alpha = float(original.a);
                float3 c = clamp(float3(original.rgb) / max(alpha, 0.00001), 0.0, 1.0) * 16.0;
                float3 a = floor(c);
                float3 b = min(a + 1.0, 16.0);
                float3 t = c - a;
                half3 low = mix(mix(sampleCube(a), sampleCube(float3(b.x,a.y,a.z)), t.x),
                    mix(sampleCube(float3(a.x,b.y,a.z)), sampleCube(float3(b.x,b.y,a.z)), t.x), t.y);
                half3 high = mix(mix(sampleCube(float3(a.x,a.y,b.z)), sampleCube(float3(b.x,a.y,b.z)), t.x),
                    mix(sampleCube(float3(a.x,b.y,b.z)), sampleCube(b), t.x), t.y);
                return half4(mix(low, high, t.z) * original.a, original.a);
            }
        """
    }
}
