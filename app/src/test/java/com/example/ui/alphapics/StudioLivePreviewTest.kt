package com.example.ui.alphapics

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ui.alphapics.components.BitmapPreviewState
import com.example.ui.alphapics.components.rememberLatestBitmapPreview
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudioLivePreviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `live studio finishes a frame during changing input then settles on latest`() {
        var input by mutableIntStateOf(0)
        var interactive by mutableStateOf(true)
        lateinit var preview: BitmapPreviewState
        val started = ConcurrentLinkedQueue<Int>()
        val gates = List(3) { CompletableDeferred<Unit>() }
        compose.setContent {
            preview = rememberLatestBitmapPreview("source", input, interactive) { value ->
                started.add(value)
                gates[value].await()
                Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply { eraseColor(0xff000000.toInt() or value) }
            }
        }
        compose.waitUntil(5_000) { started.contains(0) }
        compose.runOnIdle { input = 1 }
        compose.waitForIdle()
        gates[0].complete(Unit)
        // Input 1 is still blocked: publishing 0 proves live rendering was not starved by input.
        compose.waitUntil(5_000) { preview.bitmap?.getPixel(0, 0) == 0xff000000.toInt() }
        compose.waitUntil(5_000) { started.contains(1) }
        compose.runOnIdle { input = 2; interactive = false }
        compose.waitForIdle()
        gates[2].complete(Unit)
        compose.waitUntil(5_000) { preview.bitmap?.getPixel(0, 0) == (0xff000000.toInt() or 2) }
        gates[1].complete(Unit)
        compose.waitForIdle()
        assertEquals(0xff000000.toInt() or 2, preview.bitmap!!.getPixel(0, 0))
        assertFalse(preview.pending)
        assertNull(preview.error)
    }
}
