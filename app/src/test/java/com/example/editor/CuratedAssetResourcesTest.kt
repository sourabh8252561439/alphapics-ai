package com.example.editor

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.VectorDrawable
import androidx.test.core.app.ApplicationProvider
import com.example.MainActivity
import com.example.R
import com.example.discovery.DiscoveryCatalog
import com.example.ui.alphapics.theme.AlphaPicsColors
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CuratedAssetResourcesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun `all exact curated images decode within the APK and memory budget`() {
        assertEquals(29, DiscoveryCatalog.cards.map { it.imageRes }.distinct().size)
        var encodedBytes = 0L
        DiscoveryCatalog.cards.forEach { card ->
            val name = context.resources.getResourceEntryName(card.imageRes)
            assertEquals("curated_${card.id}", name)
            context.resources.openRawResource(card.imageRes).use { encodedBytes += it.readBytes().size }
            val image = requireNotNull(BitmapFactory.decodeResource(context.resources, card.imageRes))
            try {
                assertTrue(image.width in 400..480)
                assertTrue(image.height in 600..720)
                assertTrue(card.imageDescription.isNotBlank())
            } finally { image.recycle() }
        }
        assertTrue(encodedBytes < 2_000_000)
        assertEquals(androidx.compose.ui.graphics.Color.Black, AlphaPicsColors.Void)
        assertEquals(29, DiscoveryCatalog.sections.flatMap { it.cards }.map { it.id }.distinct().size)
        assertTrue(DiscoveryCatalog.portraitSections.size >= 6)
    }

    @Test fun `launcher uses text free adaptive vector while identity stays intact`() {
        assertEquals("com.aistudio.imagecompressor.qvzkw", context.packageName)
        val activity = context.packageManager.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)
        assertEquals("AlphaPics", activity.loadLabel(context.packageManager).toString())
        assertEquals("AlphaPics AI", context.getString(R.string.app_name))
        val icon = requireNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertTrue(icon is AdaptiveIconDrawable)
        assertTrue((icon as AdaptiveIconDrawable).foreground is VectorDrawable)
        val frame = Bitmap.createBitmap(216, 216, Bitmap.Config.ARGB_8888)
        try {
            icon.setBounds(0, 0, 216, 216)
            icon.draw(Canvas(frame))
            frame.captureRoboImage("src/test/screenshots/premium_black_icon.png")
        } finally { frame.recycle() }
    }

    @Test @Config(sdk = [25]) fun `legacy launcher resolves without the old text bitmap`() {
        val icon = requireNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertTrue(icon is android.graphics.drawable.LayerDrawable)
        val layers = icon as android.graphics.drawable.LayerDrawable
        assertEquals(2, layers.numberOfLayers)
        assertTrue(layers.getDrawable(1) is VectorDrawable)
        // Robolectric API 25 does not rasterize this native Canvas. Assert its actual resource
        // contract here; the identical legacy layers are pixel-checked on the native API 36 host.
        val background = layers.getDrawable(0) as android.graphics.drawable.GradientDrawable
        assertEquals(android.graphics.Color.BLACK, requireNotNull(background.color).defaultColor)
    }

    @Test fun `legacy layer pixels have a black background and a symbol only foreground`() {
        val icon = android.graphics.drawable.LayerDrawable(arrayOf(
            requireNotNull(context.getDrawable(R.drawable.ic_launcher_background)),
            requireNotNull(context.getDrawable(R.drawable.ic_launcher_foreground))))
        val frame = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
        try {
            icon.setBounds(0, 0, 108, 108)
            icon.draw(Canvas(frame))
            assertEquals(android.graphics.Color.BLACK, frame.getPixel(5, 5))
            frame.captureRoboImage("src/test/screenshots/premium_black_icon_legacy.png")
        } finally { frame.recycle() }
    }
}
