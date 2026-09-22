package com.example.ui.alphapics

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.example.discovery.*
import com.example.ui.alphapics.discovery.AlphaPicsAiTemplateDetailScreen
import com.example.ui.alphapics.discovery.AiTemplateDetailContent
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w393dp-h851dp-mdpi")
class AiTemplateDetailTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `detail renders real sample outcome selection and unavailable actions`() {
        var back = 0
        compose.setContent { AlphaPicsAiTemplateDetailScreen("founder_frame", { back++ }) }
        awaitSample()
        compose.onNodeWithText("Founder").assertIsDisplayed()
        compose.onNodeWithText("Create a polished professional portrait.").assertIsDisplayed()
        compose.onNodeWithTag("ai_choose_photo_0").assertIsDisplayed()
        compose.onNodeWithTag("apply_discovery_look").assertDoesNotExist()
        compose.onRoot().captureRoboImage("src/test/screenshots/ai_template_detail.png")
        verifyDisabledActions()
        compose.onRoot().captureRoboImage("src/test/screenshots/ai_template_actions.png")
        compose.onNodeWithTag("ai_template_back").performClick()
        assertEquals(1, back)
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `narrow phone keeps full CTA copy within bounds`() {
        compose.setContent { AlphaPicsAiTemplateDetailScreen("emerald_evening", {}) }
        awaitSample()
        verifyDisabledActions()
        assertCtaBounds()
        compose.onRoot().captureRoboImage("src/test/screenshots/ai_template_narrow.png")
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `large type scrolls to both generation choices without clipping controls`() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.5f)) {
                AlphaPicsAiTemplateDetailScreen("garden_romance", {})
            }
        }
        awaitSample()
        compose.onNodeWithTag("ai_choose_photo_1").performScrollTo().assertIsDisplayed()
        verifyDisabledActions()
        assertCtaBounds()
        compose.onRoot().captureRoboImage("src/test/screenshots/ai_template_large_type.png")
    }

    @Test fun `loading state disables both generation and photo changes`() {
        var submissions = 0
        compose.setContent {
            AiTemplateDetailContent(DiscoveryCatalog.cards.first(), listOf(null), setOf(0), true,
                GenerationOption.entries.toSet(), null, {}, {}, { _, _, _ -> }, { submissions++ })
        }
        awaitSample()
        compose.onNodeWithTag("ai_generation_loading").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("ai_choose_photo_0").assertIsNotEnabled()
        compose.onNodeWithTag("ai_generate").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithTag("ai_pro_generate").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
        assertEquals(0, submissions)
    }

    @Test fun `unavailable view cannot submit even with ready photos`() {
        var submissions = 0
        compose.setContent {
            AiTemplateDetailContent(DiscoveryCatalog.cards.first(), listOf("content://missing"), setOf(0), false,
                emptySet(), null, {}, {}, { _, _, _ -> }, { submissions++ })
        }
        awaitSample()
        verifyDisabledActions()
        compose.onNodeWithTag("ai_generate").performScrollTo().performTouchInput { click() }
        compose.onNodeWithTag("ai_pro_generate").performScrollTo().performTouchInput { click() }
        assertEquals(0, submissions)
        compose.onNodeWithText("AI generation is coming soon").assertExists()
    }

    @Test fun `invalid template has recovery and no generation or editor action`() {
        var back = 0
        compose.setContent { AlphaPicsAiTemplateDetailScreen("missing", { back++ }) }
        compose.onNodeWithTag("ai_template_missing").assertIsDisplayed()
        compose.onNodeWithTag("ai_generate").assertDoesNotExist()
        compose.onNodeWithTag("apply_discovery_look").assertDoesNotExist()
        compose.onNodeWithTag("ai_template_back").performClick()
        assertEquals(1, back)
    }

    @Test fun `photo load failure stays recoverable without enabling generation`() {
        compose.setContent {
            AiTemplateDetailContent(DiscoveryCatalog.cards.first(), listOf("content://missing/photo"), emptySet(), false,
                emptySet(), "Couldn't generate this photo. Please try again.", {}, {}, { _, _, _ -> }, {})
        }
        awaitSample()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("ai_photo_error_0").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("ai_photo_error_0").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("ai_choose_photo_0").assertIsEnabled()
        compose.onNodeWithTag("ai_generation_message").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("ai_generate").performScrollTo().assertIsNotEnabled()
    }

    private fun awaitSample() = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag("ai_template_sample_ready").fetchSemanticsNodes().isNotEmpty()
    }

    private fun verifyDisabledActions() {
        compose.onNodeWithTag("ai_generate").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithText("Generate").assertExists()
        compose.onNodeWithText("Watch an ad").assertExists()
        compose.onNodeWithTag("ai_pro_generate").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithText("Pro Generate").assertExists()
        compose.onNodeWithText("Unlock all effects & no ads").assertExists()
    }

    private fun assertCtaBounds() {
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        listOf("ai_generate", "ai_pro_generate", "ai_template_back").forEach { tag ->
            val node = compose.onNodeWithTag(tag)
            if (tag != "ai_template_back") node.performScrollTo()
            val bounds = node.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(bounds.left >= root.left && bounds.right <= root.right)
            assertTrue("$tag touch target is ${bounds.height}px, expected at least 48px", bounds.height >= 48f)
        }
    }
}
