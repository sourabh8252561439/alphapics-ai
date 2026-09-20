package com.example.editor

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.discovery.DiscoveryThumbnailStore
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DiscoveryThumbnailTest {
    private fun source() = Bitmap.createBitmap(48, 32, Bitmap.Config.ARGB_8888).apply {
        for (y in 0 until height) for (x in 0 until width) {
            setPixel(x, y, Color.rgb(x * 5, y * 7, (x * 3 + y * 2) % 256))
        }
    }

    @Test fun `thumbnail pixels match the actual filter processor and differ by recipe`() = runBlocking {
        val original = source()
        val store = DiscoveryThumbnailStore(ApplicationProvider.getApplicationContext(), original)
        val film = store.thumbnail("p-film-4")
        val mono = store.thumbnail("p-bw-4")
        val expected = original.copy(Bitmap.Config.ARGB_8888, true)
        EditorBitmapRenderer.applyAllInPlace(expected, EditorState(filter = FilterAdjustment("p-film-4", 100f)))
        assertTrue(expected.sameAs(film))
        assertFalse(film.sameAs(mono))
        assertSame(film, store.thumbnail("p-film-4"))
        assertFalse(original.isRecycled)
        expected.recycle()
        original.recycle()
    }

    @Test fun `cache is bounded and eviction never recycles a displayed bitmap`() = runBlocking {
        val original = source()
        val store = DiscoveryThumbnailStore(ApplicationProvider.getApplicationContext(), original, capacity = 2)
        val displayed = store.thumbnail("p-film-1")
        store.thumbnail("p-film-2")
        store.thumbnail("p-film-3")
        assertEquals(2, store.cachedCount())
        assertFalse(displayed.isRecycled)
        displayed.getPixel(0, 0)
        assertNotSame(displayed, store.thumbnail("p-film-1"))
        original.recycle()
    }

    @Test fun `cancelled thumbnail request cannot poison future requests`() = runBlocking {
        val original = source()
        val store = DiscoveryThumbnailStore(ApplicationProvider.getApplicationContext(), original)
        val cancelled = launch(start = CoroutineStart.LAZY) { store.thumbnail("p-film-2") }
        cancelled.cancelAndJoin()
        assertEquals(0, store.cachedCount())
        assertFalse(store.thumbnail("p-film-2").isRecycled)
        original.recycle()
    }
}
