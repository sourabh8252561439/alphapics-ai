package com.example.ui.alphapics

import androidx.compose.ui.test.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.destinationForAlphaPicsFeature
import com.example.ui.alphapics.home.AlphaPicsHomeScreen
import com.example.ui.alphapics.navigation.*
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
class PremiumPhaseDHomeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `visible studio tools have real destinations not placeholders`() {
        assertEquals(AlphaPicsDestination.Editor("filters"), destinationForAlphaPicsFeature(AlphaPicsFeatureCatalog.Filters))
        assertEquals(AlphaPicsDestination.Editor("crop"), destinationForAlphaPicsFeature(AlphaPicsFeatureCatalog.Crop))
        assertEquals(AlphaPicsDestination.Collage, destinationForAlphaPicsFeature(AlphaPicsFeatureCatalog.Collage))
        assertEquals(AlphaPicsDestination.ProductStudio, destinationForAlphaPicsFeature(AlphaPicsFeatureCatalog.ProductStudio))
        listOf(AlphaPicsFeatureCatalog.Resize, AlphaPicsFeatureCatalog.Convert).forEach {
            assertEquals("OFFLINE", it.badge)
            assertFalse(it.description.contains("coming", true))
        }
    }

    @Test fun `home photo camera tools and protected essentials dispatch exact callbacks`() {
        val events = mutableListOf<String>()
        content(events)
        compose.onNodeWithTag("edit_photo_entry").performClick()
        compose.onNodeWithTag("home_editor_camera").performClick()
        compose.onNodeWithTag("alphapics_feature_filters").performClick()
        homeNode("alphapics_tool_compress-image").performClick()
        compose.onNodeWithTag("alphapics_tool_batch-compress").performClick()
        compose.onNodeWithTag("alphapics_tool_compression-history").performClick()
        homeNode("alphapics_feature_collage").performClick()
        assertEquals(listOf("photo", "camera", "filters", "compress", "batch", "history", "collage"), events)
        compose.onNodeWithTag("edit_video_entry").assertDoesNotExist()
        compose.onNodeWithTag("home_marketing_banner").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun `narrow home keeps primary photo and camera actions accessible`() {
        content(mutableListOf())
        awaitPhoto()
        compose.onNodeWithTag("edit_photo_entry").assertIsDisplayed()
        compose.onNodeWithTag("home_editor_camera").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/phase_d_home_narrow.png")
        homeNode("alphapics_feature_product-studio").assertIsDisplayed()
        compose.onNodeWithTag("alphapics_home").performScrollToNode(hasText("AI enhancement · coming soon"))
        compose.onNodeWithText("AI enhancement · coming soon").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w851dp-h393dp-mdpi")
    fun `landscape home scrolls to every working studio action`() {
        content(mutableListOf())
        awaitPhoto()
        homeNode("edit_photo_entry").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/phase_d_home_landscape.png")
        homeNode("alphapics_feature_product-studio").assertIsDisplayed()
    }

    private fun homeNode(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("alphapics_home").performScrollToNode(hasTestTag(tag))
        return compose.onNodeWithTag(tag)
    }

    private fun awaitPhoto() {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag("home_photo_ready").fetchSemanticsNodes().isNotEmpty()
        }
        waitForDiscoveryPreviews(compose)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun `large type keeps settings and primary actions within screen bounds`() {
        content(mutableListOf(), 1.5f)
        awaitPhoto()
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val settings = compose.onNodeWithTag("home_settings").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(settings.right <= root.right)
        assertTrue(settings.width >= 48f)
        homeNode("home_editor_camera").assertIsDisplayed().assertWidthIsAtLeast(200.dp)
        compose.onRoot().captureRoboImage("src/test/screenshots/phase_d_home_large_type.png")
    }

    private fun content(events: MutableList<String>, fontScale: Float = 1f) = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        AlphaPicsHomeScreen(
            onOpenFeature = { events += it.id }, onChooseEnhancementPhoto = {}, onOpenEnhancementCamera = {},
            onChooseEditorPhoto = { events += "photo" }, onOpenEditorCamera = { events += "camera" },
            onOpenCompressor = { events += "compress" }, onOpenBatch = { events += "batch" },
            onOpenHistory = { events += "history" }, onOpenSettings = {})
        }
    }
}
