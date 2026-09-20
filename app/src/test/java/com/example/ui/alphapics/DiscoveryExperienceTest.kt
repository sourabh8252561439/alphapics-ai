package com.example.ui.alphapics

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.ui.alphapics.editor.AlphaPicsEditorScreen
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.discovery.DiscoveryCatalog
import com.example.ui.alphapics.home.AlphaPicsHomeScreen
import com.example.ui.alphapics.home.AlphaPicsLaunchHost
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
class DiscoveryExperienceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `sections open full grids and real try callbacks while bottom navigation persists`() {
        val selected = mutableListOf<String>()
        val restoration = StateRestorationTester(compose)
        home(selected, restoration)
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_editorial").performClick()
        compose.onNodeWithTag("discovery_category_editorial").assertIsDisplayed()
        val card = DiscoveryCatalog.sections.first { it.id == "editorial" }.cards.first()
        awaitPreview(card.id)
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_category.png")
        compose.onNodeWithTag("template_${card.id}").performClick()
        assertEquals(listOf(card.id), selected)
        compose.onNodeWithTag("discovery_category_editorial").performScrollToNode(hasTestTag("template_editorial_10"))
        compose.onNodeWithTag("template_editorial_10").assertIsDisplayed().performClick()
        assertEquals(listOf(card.id, "editorial_10"), selected)
        compose.onNodeWithTag("discovery_nav_tools").assertIsDisplayed().performClick()
        compose.onNodeWithTag("alphapics_feature_collage").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_portrait").performClick()
        compose.onNodeWithTag("see_more_portrait").assertIsDisplayed()
        // Retain the real touch-flow assertions above, then verify saved navigation and capture
        // a restored idle screen without Android RenderThread's transient native ripple state.
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("discovery_nav_portrait").assertIsSelected()
        compose.onNodeWithTag("see_more_portrait").assertIsDisplayed()
        awaitPreview("portrait_1")
        awaitPreview("portrait_2")
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_portrait.png")
        compose.onNodeWithTag("discovery_nav_home").performClick()
        compose.onNodeWithTag("edit_photo_entry").assertIsDisplayed()
        compose.onNodeWithTag("edit_video_entry").assertDoesNotExist()
    }

    @Test fun `launch ends promptly and does not replay after recomposition`() {
        compose.mainClock.autoAdvance = false
        var revision by mutableIntStateOf(0)
        compose.setContent { AlphaPicsLaunchHost { Box(Modifier.fillMaxSize().testTag("ready_$revision")) } }
        compose.onNodeWithTag("alphapics_launch").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(160)
        compose.onRoot().captureRoboImage("src/test/screenshots/alphapics_launch.png")
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("ready_0").assertExists()
        compose.runOnIdle { revision++ }
        // Snapshot invalidation and recomposition are separate frames with a paused clock.
        // Resume normal idling after the explicitly timed launch assertions.
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("ready_1").assertExists()
    }

    private fun awaitPreview(id: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag("discovery_preview_$id", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun awaitVisiblePreviews() = waitForDiscoveryPreviews(compose)

    @Test @Config(qualifiers = "w851dp-h393dp-mdpi")
    fun `landscape category scrolls through every look`() {
        home(mutableListOf())
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_editorial").performClick()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_landscape.png")
        compose.onNodeWithTag("discovery_category_editorial").performScrollToNode(hasTestTag("template_editorial_10"))
        compose.onNodeWithTag("template_editorial_10").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `large type category keeps navigation and last look reachable`() {
        compose.setContent {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                androidx.compose.ui.unit.Density(1f, 1.5f)) { HomeForTest() }
        }
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_editorial").performClick()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_large_type.png")
        compose.onNodeWithTag("discovery_category_editorial").performScrollToNode(hasTestTag("template_editorial_10"))
        compose.onNodeWithTag("template_editorial_10").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_tools").assertIsDisplayed().performClick()
        compose.onNodeWithTag("discovery_tools").performScrollToNode(hasTestTag("alphapics_feature_product-studio"))
        compose.onNodeWithTag("alphapics_feature_product-studio").assertIsDisplayed()
    }

    @Test fun `launch stays dismissed through state restoration`() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { AlphaPicsLaunchHost { Box(Modifier.testTag("content")) } }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("content").assertExists()
    }

    @Test fun `discovery entry creates one real editor undo and never reapplies after undo`() {
        var revision by mutableIntStateOf(0)
        compose.setContent {
            Box(Modifier.testTag("revision_$revision")) {
                AlphaPicsEditorScreen(null, "filters", {}, {}, {},
                    initialDiscoveryPresetId = "p-film-4")
            }
        }
        compose.onNodeWithContentDescription("Undo").assertIsEnabled().performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").assertIsEnabled()
        compose.runOnIdle { revision++ }
        compose.onNodeWithTag("revision_1").assertExists()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsEnabled()
    }

    @Test fun `system back returns from category then tab without leaving home`() {
        lateinit var backDispatcher: OnBackPressedDispatcher
        compose.setContent {
            backDispatcher = checkNotNull(LocalOnBackPressedDispatcherOwner.current).onBackPressedDispatcher
            HomeForTest()
        }
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_editorial").performClick()
        compose.runOnIdle { backDispatcher.onBackPressed() }
        compose.onNodeWithTag("alphapics_discovery_looks").assertExists()
        compose.runOnIdle { backDispatcher.onBackPressed() }
        compose.onNodeWithTag("edit_photo_entry").assertIsDisplayed()
    }

    @Composable private fun HomeForTest() {
        AlphaPicsHomeScreen(onOpenFeature = {}, onChooseEnhancementPhoto = {}, onOpenEnhancementCamera = {},
            onOpenCompressor = {}, onOpenBatch = {}, onOpenHistory = {}, onOpenSettings = {},
            onChooseEditorPhoto = {}, onOpenEditorCamera = {})
    }

    private fun home(selected: MutableList<String>, restoration: StateRestorationTester? = null) {
        val content: @Composable () -> Unit = {
        AlphaPicsHomeScreen(onOpenFeature = {}, onChooseEnhancementPhoto = {}, onOpenEnhancementCamera = {},
            onOpenCompressor = {}, onOpenBatch = {}, onOpenHistory = {}, onOpenSettings = {},
            onChooseEditorPhoto = {}, onOpenEditorCamera = {}, onTryTemplate = { selected += it.id })
        }
        if (restoration == null) compose.setContent(content) else restoration.setContent(content)
    }
}

/** Wait for actual bitmap publication, never accept a loading card as a visual reference. */
internal fun waitForDiscoveryPreviews(compose: androidx.compose.ui.test.junit4.ComposeContentTestRule) =
    compose.waitUntil(15_000) {
        compose.onAllNodes(SemanticsMatcher("unresolved discovery thumbnail") {
            it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)
                ?.startsWith("discovery_loading_") == true
        }, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
    }
