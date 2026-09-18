package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.*

/** Local, feathered manual 2D foundation. All coordinates scale with the original export image. */
internal object EditorPortraitFoundation {
    fun applyInPlace(bitmap: Bitmap, portrait: PortraitAdjustments, checkpoint: () -> Unit) {
        val shape = portrait.reshape
        val beauty = portrait.beauty
        val makeup = portrait.makeup
        val reshapeActive = !shape.isNeutral
        val beautyActive = !beauty.isNeutral
        val makeupActive = !makeup.isNeutral
        if (!reshapeActive && !beautyActive && !makeupActive) return
        val source = requireNotNull(bitmap.copy(Bitmap.Config.ARGB_8888, false))
        try {
            val reader = Reader(source)
            val frame = portrait.frame
            val row = IntArray(bitmap.width)
            val cosine = cos(shape.rotate / 100f * .18f)
            val sine = sin(shape.rotate / 100f * .18f)
            val radius = max(1, (min(bitmap.width, bitmap.height) * .006f).roundToInt())
            val style = makeup.blushStyle
            val blushX = BLUSH_X[style]
            val blushY = BLUSH_Y[style]
            val blushRadiusX = if (style == 6) .10f else .14f + (style % 3) * .015f
            val blushRadiusY = if (style == 10) .065f else .10f + (style % 4) * .01f
            for (y in 0 until bitmap.height) {
                if (y % 8 == 0) checkpoint()
                for (x in 0 until bitmap.width) {
                    val nx = (x + .5f) / bitmap.width
                    val ny = (y + .5f) / bitmap.height
                    val fx = (nx - frame.centerX) / frame.width
                    val fy = (ny - frame.centerY) / frame.height
                    val face = mask(fx, fy, 0f, 0f, .5f, .5f)
                    val original = reader.pixel(x, y)
                    if (face == 0f || Color.alpha(original) == 0) { row[x] = original; continue }
                    var color = original
                    if (reshapeActive) {
                        var dx = fx * shape.slim * .0016f * face
                        var dy = 0f
                        val jaw = mask(fx, fy, 0f, .25f, .4f, .25f)
                        dx += fx * shape.jaw * .0018f * jaw
                        dy -= shape.chin * .0008f * mask(fx, fy, 0f, .38f, .23f, .17f)
                        val cheeks = max(mask(fx, fy, -.24f, .08f, .2f, .2f), mask(fx, fy, .24f, .08f, .2f, .2f))
                        dx -= fx * shape.plump * .0017f * cheeks
                        for (eyeX in EYE_CENTERS) {
                            val eye = mask(fx, fy, eyeX, -.12f, .17f, .105f)
                            dx -= (fx-eyeX) * shape.eyes * .0028f * eye
                            dy -= (fy+.12f) * shape.eyes * .0028f * eye
                        }
                        dx -= fx * shape.nose * .003f * mask(fx, fy, 0f, .04f, .14f, .22f)
                        dx -= fx * shape.mouth * .0028f * mask(fx, fy, 0f, .22f, .23f, .1f)
                        dx += (fx * cosine - fy * sine - fx - shape.horizontal * .001f) * face
                        dy += (fx * sine + fy * cosine - fy - shape.vertical * .001f) * face
                        color = reader.bilinear((nx + dx * frame.width) * bitmap.width - .5f,
                            (ny + dy * frame.height) * bitmap.height - .5f, Color.alpha(original))
                    }
                    val eyes = max(mask(fx, fy, -.22f, -.12f, .12f, .07f), mask(fx, fy, .22f, -.12f, .12f, .07f))
                    val mouth = mask(fx, fy, 0f, .22f, .18f, .075f)
                    val skin = face * (1f - max(eyes, mouth))
                    if (beautyActive && skin > 0f) {
                        val mean = (Color.red(color) + Color.green(color) + Color.blue(color)) / 3f
                        var smooth = color
                        if (beauty.texture != 0f || beauty.conceal != 0f) {
                            smooth = average(reader.pixel(x-radius, y), reader.pixel(x+radius, y),
                                reader.pixel(x, y-radius), reader.pixel(x, y+radius))
                        }
                        fun beautify(value: Int, smoothValue: Int): Int {
                            var v = value.toFloat()
                            v += (value - smoothValue) * beauty.texture / 100f * .65f * skin
                            v += (smoothValue - value) * beauty.conceal / 100f * .48f * skin
                            v -= v * (mean / 255f).pow(2) * beauty.matte / 100f * .24f * skin
                            v += (255f-v) * beauty.glow / 100f * .13f * skin
                            v += (v-mean) * beauty.vibrance / 100f * .4f * skin
                            return v.roundToInt().coerceIn(0,255)
                        }
                        color = Color.argb(Color.alpha(color), beautify(Color.red(color), Color.red(smooth)),
                            beautify(Color.green(color), Color.green(smooth)), beautify(Color.blue(color), Color.blue(smooth)))
                    }
                    if (makeupActive) {
                        val weight = makeup.strength / 100f
                        color = tint(color, PortraitMakeupCatalog.foundations[makeup.foundationTone].argb,
                            makeup.foundation / 100f * weight * skin * .34f)
                        // Distinct normalized placements: cheek, lifted, under-eye, bridge, and sun-kissed styles.
                        val cheeks = max(mask(fx,fy,-blushX,blushY,blushRadiusX,blushRadiusY),
                            mask(fx,fy,blushX,blushY,blushRadiusX,blushRadiusY)) * skin
                        color = tint(color, 0xFFCE6373.toInt(), makeup.blush / 100f * weight * cheeks * .48f)
                        // Preserve the central mouth opening/teeth. This remains a manual guide, not lip segmentation.
                        val opening = mask(fx,fy,0f,.22f,.15f,.024f)
                        val lip = mouth * (1f-opening)
                        color = tint(color, PortraitMakeupCatalog.lips[makeup.lipColor].argb,
                            makeup.lip / 100f * weight * lip * .78f)
                        val contour = max(mask(fx,fy,-.35f,.16f,.105f,.19f),mask(fx,fy,.35f,.16f,.105f,.19f)) * skin
                        color = tint(color, 0xFF654133.toInt(), makeup.contour / 100f * weight * contour * .36f)
                        val highlight = max(mask(fx,fy,0f,.01f,.04f,.18f),
                            max(mask(fx,fy,-.26f,-.015f,.14f,.045f),mask(fx,fy,.26f,-.015f,.14f,.045f))) * skin
                        color = tint(color, 0xFFFFEACF.toInt(), makeup.highlight / 100f * weight * highlight * .4f)
                    }
                    row[x] = color
                }
                bitmap.setPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
            }
            checkpoint()
        } finally { source.recycle() }
    }

    private val EYE_CENTERS = floatArrayOf(-.22f, .22f)
    private val BLUSH_X = floatArrayOf(.23f,.25f,.32f,.3f,.22f,.18f,0f,.24f,.29f,.28f,.23f,.25f)
    private val BLUSH_Y = floatArrayOf(.08f,.03f,.06f,.15f,-.01f,.02f,.04f,.10f,.02f,-.04f,.01f,.08f)

    private fun mask(x: Float, y: Float, cx: Float, cy: Float, rx: Float, ry: Float): Float {
        val dx = (x-cx)/rx; val dy = (y-cy)/ry
        val r = dx*dx + dy*dy
        if (r >= 1f) return 0f
        val t = ((r - .30f)/.70f).coerceIn(0f,1f)
        return 1f - t*t*(3f-2f*t)
    }
    private fun tint(color: Int, target: Int, amount: Float): Int {
        if (amount == 0f) return color
        // Retain the source's local lighting/texture instead of laying down flat opaque paint.
        val luminance = (.2126f*Color.red(color)+.7152f*Color.green(color)+.0722f*Color.blue(color))/128f
        val light = (.55f + luminance*.45f).coerceIn(.55f,1.5f)
        fun channel(v: Int, t: Int) = (v+(t*light-v)*amount.coerceIn(0f,1f)).roundToInt().coerceIn(0,255)
        return Color.argb(Color.alpha(color), channel(Color.red(color),Color.red(target)),
            channel(Color.green(color),Color.green(target)),channel(Color.blue(color),Color.blue(target)))
    }
    private fun average(a: Int,b: Int,c: Int,d: Int): Int = Color.rgb(
        (Color.red(a)+Color.red(b)+Color.red(c)+Color.red(d))/4,
        (Color.green(a)+Color.green(b)+Color.green(c)+Color.green(d))/4,
        (Color.blue(a)+Color.blue(b)+Color.blue(c)+Color.blue(d))/4)

    private class Reader(private val bitmap: Bitmap) {
        private val rows = object : LinkedHashMap<Int, IntArray>(64,.75f,true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, IntArray>?) = size > 64
        }
        fun pixel(x: Int,y: Int): Int {
            val sy = y.coerceIn(0,bitmap.height-1)
            val row = rows.getOrPut(sy) { IntArray(bitmap.width).also { bitmap.getPixels(it,0,bitmap.width,0,sy,bitmap.width,1) } }
            return row[x.coerceIn(0,bitmap.width-1)]
        }
        fun bilinear(x: Float,y: Float,alpha: Int): Int {
            val ix = floor(x).toInt(); val iy = floor(y).toInt(); val tx = x-ix; val ty = y-iy
            val a=pixel(ix,iy); val b=pixel(ix+1,iy); val c=pixel(ix,iy+1); val d=pixel(ix+1,iy+1)
            val wa=(1f-tx)*(1f-ty)*Color.alpha(a); val wb=tx*(1f-ty)*Color.alpha(b)
            val wc=(1f-tx)*ty*Color.alpha(c); val wd=tx*ty*Color.alpha(d)
            val total=(wa+wb+wc+wd).coerceAtLeast(.0001f)
            fun channel(shift: Int): Int {
                fun v(pixel: Int) = ((pixel ushr shift) and 255).toFloat()
                return ((v(a)*wa+v(b)*wb+v(c)*wc+v(d)*wd)/total).roundToInt().coerceIn(0,255)
            }
            return Color.argb(alpha,channel(16),channel(8),channel(0))
        }
    }
}
