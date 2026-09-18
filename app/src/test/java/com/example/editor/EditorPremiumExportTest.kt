package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorPremiumExportTest {
    private fun pixels(bitmap: Bitmap) = IntArray(bitmap.width * bitmap.height).also {
        bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    @Test fun `every phase B category survives original resolution PNG export`() = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val width = 400
        val height = 820 // Deliberately larger than the renderer's default preview edge.
        val colors = IntArray(width * height) { i ->
            val x = i % width; val y = i / width
            Color.rgb(65 + x % 150, 35 + y % 160, 30 + (x + y) % 120)
        }
        val source = Bitmap.createBitmap(colors, width, height, Bitmap.Config.ARGB_8888)
        val file = File.createTempFile("premium_export_", ".png", context.cacheDir)
        val states = linkedMapOf(
            "Filters" to EditorState(filter = FilterAdjustment("p-film-4")),
            "Portrait" to EditorState(portrait = PortraitAdjustments(faceBrightness = 30f)),
            "Skin" to EditorState(portrait = PortraitAdjustments(skinSmooth = 70f, faceTone = 25f)),
            "Face" to EditorState(portrait = PortraitAdjustments(reshape = FaceReshape(slim = 70f))),
            "Reshape" to EditorState(portrait = PortraitAdjustments(reshape = FaceReshape(nose = 65f, rotate = 40f))),
            "Beauty" to EditorState(portrait = PortraitAdjustments(beauty = BeautyAdjustments(matte = 60f, texture = 45f, glow = 25f))),
            "Makeup" to EditorState(portrait = PortraitAdjustments(makeup = PortraitMakeupCatalog.looks[16].adjustments))
        )
        try {
            file.outputStream().use { assertTrue(source.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            for ((category, state) in states) {
                val expected = EditorBitmapRenderer.renderAll(source, state)
                try {
                    val expectedPixels = pixels(expected)
                    assertFalse("$category must genuinely process pixels", colors.contentEquals(expectedPixels))
                    val result = EditorExportManager.exportImage(context, Uri.fromFile(file), state,
                        format = ExportFormat.PNG).getOrThrow()
                    try {
                        assertEquals(category, width, result.width)
                        assertEquals(category, height, result.height)
                        val decoded = context.contentResolver.openInputStream(result.uri)!!.use { BitmapFactory.decodeStream(it)!! }
                        try { assertArrayEquals("$category export must replay the production result", expectedPixels, pixels(decoded)) }
                        finally { decoded.recycle() }
                    } finally { context.contentResolver.delete(result.uri, null, null) }
                } finally { expected.recycle() }
            }
            assertFalse(source.isRecycled)
        } finally { source.recycle(); file.delete() }
    }

    @Test fun `individual makeup gain retains the existing visible effect`() {
        val look = PortraitMakeupCatalog.looks[22].adjustments.copy(strength = 37f)
        val effective = look.forIndividualEditing()
        assertEquals(100f, effective.strength)
        val source = Bitmap.createBitmap(100, 140, Bitmap.Config.ARGB_8888).apply { eraseColor(0xffb48a72.toInt()) }
        val a = EditorBitmapRenderer.renderAll(source, EditorState(portrait = PortraitAdjustments(makeup = look)))
        val b = EditorBitmapRenderer.renderAll(source, EditorState(portrait = PortraitAdjustments(makeup = effective)))
        try {
            val left = pixels(a); val right = pixels(b)
            assertTrue(left.indices.all { i -> (0..2).all { c ->
                kotlin.math.abs((left[i] ushr (c * 8) and 255) - (right[i] ushr (c * 8) and 255)) <= 1
            } })
        } finally { a.recycle(); b.recycle(); source.recycle() }
    }
}
