package com.example.ui.alphapics

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.editor.EditorSession
import com.example.ui.alphapics.components.AlphaPicsInteractionTheme
import com.example.ui.alphapics.components.AlphaPicsValueSlider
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
class P0SliderInteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `thumb and value update during drag and cancellation ends one history operation`() {
        val session = EditorSession()
        compose.setContent {
            AlphaPicsInteractionTheme(session::beginInteraction, { session.finishInteraction("Exposure") }) {
                AlphaPicsValueSlider("Exposure", session.workingState.light.exposure,
                    { value -> session.updateWorkingState { it.copy(light = it.light.copy(exposure = value)) } })
            }
        }
        val slider = compose.onNodeWithContentDescription("Exposure")
        slider.performTouchInput { down(center); moveTo(Offset(width * .8f, centerY)) }
        compose.runOnIdle {
            assertTrue(session.isInteracting)
            assertTrue(session.workingState.light.exposure > 30f)
            assertEquals(1, session.historyEntries.size)
        }
        slider.performTouchInput { moveTo(Offset(width * .6f, centerY)); cancel() }
        compose.runOnIdle {
            assertFalse(session.isInteracting)
            assertEquals(2, session.historyEntries.size)
            assertTrue(session.undo())
            assertEquals(0f, session.state.light.exposure, 0f)
            assertTrue(session.redo())
        }
    }

    @Test fun `removing an active inspector cannot strand its gesture`() {
        val session = EditorSession()
        var visible by mutableStateOf(true)
        compose.setContent {
            AlphaPicsInteractionTheme(session::beginInteraction, { session.finishInteraction("Contrast") }) {
                if (visible) AlphaPicsValueSlider("Contrast", session.workingState.light.contrast,
                    { value -> session.updateWorkingState { it.copy(light = it.light.copy(contrast = value)) } })
            }
        }
        compose.onNodeWithContentDescription("Contrast").performTouchInput {
            down(center); moveTo(Offset(width * .7f, centerY))
        }
        compose.runOnIdle { assertTrue(session.isInteracting); visible = false }
        compose.runOnIdle { assertFalse(session.isInteracting); assertEquals(2, session.historyEntries.size) }
    }
}
