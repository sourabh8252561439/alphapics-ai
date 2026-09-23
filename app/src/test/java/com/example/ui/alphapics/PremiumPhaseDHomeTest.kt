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

    @Test fun `Home quick actions and canonical utilities dispatch without duplicate inventories`() {
        val events = mutableListOf<String>()
        content(events)
        compose.onNodeWithTag("edit_photo_entry").performClick()
        compose.onNodeWithTag("home_editor_camera").performClick()
        compose.onNodeWithTag("alphapics_feature_portrait").performClick()
        compose.onNodeWithTag("alphapics_feature_background").performClick()
        compose.onNodeWithTag("alphapics_feature_collage").performClick()
        homeNode("home_browse_tools").performClick()
        assertEquals(listOf("photo", "camera", "portrait", "background", "collage", "browse-tools"), events)
        listOf("compress-image", "batch-compress", "photo-utilities", "compression-history", "product-studio", "batch-studio").forEach {
            compose.onNodeWithTag("alphapics_feature_$it").assertDoesNotExist()
        }
        compose.onNodeWithTag("discovery_nav_tools").performClick()
        AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.LOCAL_UTILITIES).forEach {
            compose.onNodeWithTag("discovery_tools").performScrollToNode(hasTestTag("alphapics_feature_${it.id.value}"))
            compose.onAllNodesWithTag("alphapics_feature_${it.id.value}").assertCountEquals(1)
            compose.onNodeWithTag("alphapics_feature_${it.id.value}").assertIsDisplayed().performClick()
        }
        assertEquals(AlphaPicsCapabilities.capabilitiesFor(AlphaPicsSurface.LOCAL_UTILITIES).map { it.id.value }, events.takeLast(7))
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
        homeNode("home_browse_tools").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_tools").performClick()
        compose.onNodeWithTag("discovery_tools").performScrollToNode(hasTestTag("alphapics_feature_product-studio"))
        compose.onNodeWithTag("alphapics_feature_product-studio").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w851dp-h393dp-mdpi")
    fun `landscape home scrolls to every working studio action`() {
        content(mutableListOf())
        awaitPhoto()
        homeNode("edit_photo_entry").assertIsDisplayed()
        compose.onRoot().captureRoboImage("src/test/screenshots/phase_d_home_landscape.png")
        homeNode("home_browse_tools").assertIsDisplayed()
    }

    private fun homeNode(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("alphapics_home").performScrollToNode(hasTestTag(tag))
        return compose.onNodeWithTag(tag)
    }

    private fun awaitPhoto() {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("home_photo_status") and discoveryImageIsReady,
                useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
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
