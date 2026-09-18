package com.example.ui.alphapics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.editor.*
import com.example.ui.alphapics.editor.directEditorGestures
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
class EditorDirectCanvasInteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `stroke stays live across recompositions and cancellation releases interaction`() {
        val session = EditorSession()
        var live by mutableStateOf<DrawOverlayStroke?>(null)
        var publishedFrame by mutableIntStateOf(0)
        var strokes = 0
        compose.setContent {
            // Frame changes recompose the canvas but never replace its pointer owner.
            val frame = publishedFrame
            Box(Modifier.size(300.dp).testTag("canvas").then(directEditorGestures(
                sourceKey = "same photo", aspect = 1f + frame*0f, viewport = EditorViewportState(),
                crop = TransformAdjustments(), overlays = session.workingState.overlays,
                cropEnabled = false, objectsEnabled = false, retouchEnabled = false,
                drawingEnabled = true, selectiveEnabled = false,
                retouch = RetouchAdjustments(), selective = SelectiveAdjustments(),
                onViewport = {}, onCrop = {}, onObjects = {}, onSelection = {},
                onRetouchPreview = {}, onDrawPreview = { live = it }, onSelectivePreview = {},
                onRetouch = {}, onDraw = { stroke ->
                    strokes++
                    session.updateWorkingState { it.copy(overlays = it.overlays.addDrawing(stroke)) }
                }, onSelective = {}, onStart = session::beginInteraction,
                onFinish = { session.finishInteraction("Stroke") }
            )))
        }
        val canvas = compose.onNodeWithTag("canvas")
        canvas.performTouchInput { down(center); moveTo(center + Offset(30f,20f)) }
        compose.runOnIdle { assertNotNull(live); assertTrue(session.isInteracting); publishedFrame++ }
        canvas.performTouchInput {
            repeat(600) { i -> moveTo(Offset(width * (.1f + .8f * i / 599f), height * .7f)) }
            up()
        }
        compose.runOnIdle {
            assertEquals(1, strokes); assertNull(live); assertFalse(session.isInteracting)
            assertEquals(2, session.historyEntries.size)
            assertTrue(session.state.overlays.drawing.single().points.size <= 512)
            assertEquals(.9f, session.state.overlays.drawing.single().points.last().x, .01f)
        }
        canvas.performTouchInput { down(center); moveTo(center + Offset(15f,0f)); cancel() }
        compose.runOnIdle { assertFalse(session.isInteracting); assertNull(live); assertEquals(1,strokes) }
    }

    @Test fun `selected text tracks a drag and a pinch without raster work`() {
        var objects by mutableStateOf(OverlayAdjustments().addText(TextOverlay("AlphaPics")))
        var finished = 0
        compose.setContent {
            Box(Modifier.size(300.dp).testTag("canvas").then(directEditorGestures(
                "photo",1f,EditorViewportState(),TransformAdjustments(),objects,
                false,true,false,false,false,RetouchAdjustments(),SelectiveAdjustments(),
                {},{}, { objects = it },{}, {},{}, {}, {},{}, {}, {}, { finished++ }
            )))
        }
        val canvas=compose.onNodeWithTag("canvas")
        canvas.performTouchInput { swipe(center,center+Offset(30f,30f),240) }
        compose.runOnIdle { assertTrue(objects.texts.first().x > .5f); assertEquals(1,finished) }
        val originalScale=objects.texts.first().scale
        canvas.performTouchInput {
            val anchor=Offset(width*objects.texts.first().x,height*objects.texts.first().y)
            pinch(anchor-Offset(8f,8f),anchor-Offset(25f,25f),anchor+Offset(8f,8f),anchor+Offset(25f,25f))
        }
        compose.runOnIdle { assertTrue(objects.texts.first().scale > originalScale); assertEquals(2,finished) }
    }
}
