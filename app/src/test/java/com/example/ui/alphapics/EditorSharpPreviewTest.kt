package com.example.ui.alphapics

import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.editor.*
import com.example.ui.alphapics.editor.InteractiveEditorPreview
import com.example.ui.alphapics.editor.rememberInteractiveEditorPreview
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class EditorSharpPreviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `tone drag retains sharp spatial cache rather than falling back to tiny raster`() {
        val source = Bitmap.createBitmap(768, 512, Bitmap.Config.ARGB_8888).apply { eraseColor(0xff609080.toInt()) }
        var state by mutableStateOf(EditorState(detail = DetailAdjustments(sharpen = 10f)))
        var dragging by mutableStateOf(false)
        var mounted by mutableStateOf(true)
        var preview: InteractiveEditorPreview? = null
        compose.setContent { if (mounted) preview = rememberInteractiveEditorPreview(source, state, null, null, dragging) }
        compose.waitUntil(15_000) { preview?.bitmap?.width == 768 && preview?.bitmap !== source }
        val sharp = preview!!.bitmap
        compose.runOnIdle { dragging = true; state = state.copy(light = LightAdjustments(exposure = 45f)) }
        compose.waitForIdle()
        assertSame(sharp, preview!!.bitmap)
        assertFalse(source.isRecycled)
        compose.runOnIdle { state = state.copy(color = ColorAdjustments(saturation = 50f)) }
        compose.waitForIdle()
        assertSame(sharp, preview!!.bitmap)
        compose.runOnIdle { mounted = false }
        compose.waitForIdle()
        source.recycle()
    }
}
