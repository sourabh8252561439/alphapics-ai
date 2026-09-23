package com.example.ui.alphapics

import android.content.Context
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
import androidx.test.core.app.ApplicationProvider
import coil.imageLoader
import com.example.discovery.DiscoveryCatalog
import com.example.ui.alphapics.home.AlphaPicsHomeScreen
import com.example.ui.alphapics.home.AlphaPicsLaunchHost
import com.example.ui.alphapics.home.DiscoveryImagesReady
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
        compose.onNodeWithTag("see_more_trending").performClick()
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        val card = DiscoveryCatalog.trending.cards.first()
        awaitPreview(card.id)
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_category.png")
        compose.onNodeWithTag("template_${card.id}").performClick()
        compose.onNodeWithTag("inspiration_disclosure").assertDoesNotExist()
        compose.onNodeWithTag("apply_discovery_look").assertDoesNotExist()
        assertEquals(listOf(card.id), selected)
        compose.onNodeWithTag("discovery_category_trending").performScrollToNode(hasTestTag("template_next_chapter"))
        compose.onNodeWithTag("template_next_chapter").assertIsDisplayed().performClick()
        assertEquals(listOf(card.id, "next_chapter"), selected)
        compose.onNodeWithTag("discovery_nav_tools").assertIsDisplayed().performClick()
        compose.onNodeWithTag("alphapics_feature_collage").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_portrait").performClick()
        compose.onNodeWithTag("see_more_professional").assertIsDisplayed()
        // Retain the real touch-flow assertions above, then verify saved navigation and capture
        // a restored idle screen without Android RenderThread's transient native ripple state.
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("discovery_nav_portrait").assertIsSelected()
        compose.onNodeWithTag("see_more_professional").assertIsDisplayed()
        awaitPreview("founder_frame")
        awaitPreview("executive_poise")
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_portrait.png")
        compose.onNodeWithTag("discovery_nav_home").performClick()
        compose.onNodeWithTag("edit_photo_entry").assertIsDisplayed()
        compose.onNodeWithTag("edit_video_entry").assertDoesNotExist()
    }

    @Test fun `launch ends promptly and does not replay after recomposition`() {
        compose.mainClock.autoAdvance = false
        var revision by mutableIntStateOf(0)
        var readyCalls = 0
        compose.setContent { AlphaPicsLaunchHost(onReady = { readyCalls++ }) {
            Box(Modifier.fillMaxSize().testTag("ready_$revision"))
        } }
        compose.onNodeWithTag("alphapics_launch").assertIsDisplayed()
        assertEquals(0, readyCalls)
        compose.onRoot().captureRoboImage("src/test/screenshots/alphapics_launch.png")
        repeat(3) { compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("ready_0").assertExists()
        assertEquals(1, readyCalls)
        compose.runOnIdle { revision++ }
        // Snapshot invalidation and recomposition are separate frames with a paused clock.
        // Resume normal idling after the explicitly timed launch assertions.
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("ready_1").assertExists()
        assertEquals(1, readyCalls)
    }

    private fun awaitPreview(id: String) = compose.waitUntil(15_000) {
        compose.onAllNodes(hasTestTag("discovery_preview_$id") and discoveryImageIsReady,
            useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun awaitVisiblePreviews() = waitForDiscoveryPreviews(compose)

    @Test fun `AI cards dispatch directly and utility discovery never masquerades as filters`() {
        // Earlier category-grid tests can cache larger, differently sampled thumbnails.
        // Start this strict rail capture with the same real decoding path as an isolated run.
        ApplicationProvider.getApplicationContext<Context>().imageLoader.memoryCache?.clear()
        val selected = mutableListOf<String>()
        val restoration = StateRestorationTester(compose)
        home(selected, restoration)
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("discovery_nav_looks").assertIsSelected()
        // Preserve the touch/navigation assertion, then capture an idle restored screen:
        // native RenderThread ripple state can transiently erase glyphs in host captures.
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("discovery_nav_looks").assertIsSelected()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/premium_black_looks.png")
        compose.onNode(hasTestTag("template_emerald_evening") and
            hasAnyAncestor(hasTestTag("discovery_rail_trending"))).performClick()
        assertEquals(listOf("emerald_evening"), selected)
        compose.onNodeWithTag("inspiration_disclosure").assertDoesNotExist()
        compose.onNodeWithTag("discovery_nav_tools").performClick()
        compose.onNodeWithTag("alphapics_feature_compress-image").assertIsDisplayed()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/premium_black_tools.png")
        compose.onNodeWithTag("template_natural_color").assertDoesNotExist()
        compose.onNodeWithTag("apply_discovery_look").assertDoesNotExist()
        assertEquals(listOf("emerald_evening"), selected)
        compose.onNodeWithTag("discovery_nav_tools").assertIsSelected()
    }

    @Test fun `all curated categories and portrait collections remain reachable`() {
        home(mutableListOf())
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        DiscoveryCatalog.sections.forEach { section ->
            compose.onNodeWithTag("alphapics_discovery_looks").performScrollToNode(hasTestTag("see_more_${section.id}"))
            compose.onNodeWithTag("see_more_${section.id}").performClick()
            section.cards.forEach { card ->
                compose.onNodeWithTag("discovery_category_${section.id}")
                    .performScrollToNode(hasTestTag("template_${card.id}"))
                compose.onNodeWithTag("template_${card.id}").assertIsDisplayed()
            }
            compose.onNodeWithText("Back").performClick()
        }
        compose.onNodeWithTag("discovery_nav_portrait").performClick()
        DiscoveryCatalog.portraitSections.forEach { section ->
            compose.onNodeWithTag("alphapics_discovery_portrait").performScrollToNode(hasTestTag("see_more_${section.id}"))
            compose.onNodeWithTag("see_more_${section.id}").assertIsDisplayed()
        }
    }

    @Test @Config(qualifiers = "w851dp-h393dp-mdpi")
    fun `landscape category scrolls through every look`() {
        home(mutableListOf())
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_trending").performClick()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_landscape.png")
        compose.onNodeWithTag("discovery_category_trending").performScrollToNode(hasTestTag("template_next_chapter"))
        compose.onNodeWithTag("template_next_chapter").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-mdpi")
    fun `large type category keeps navigation and last look reachable`() {
        compose.setContent {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                androidx.compose.ui.unit.Density(1f, 1.5f)) { HomeForTest() }
        }
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_trending").performClick()
        awaitVisiblePreviews()
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_large_type.png")
        listOf("home", "looks", "portrait", "tools").forEach { id ->
            val tab = compose.onNodeWithTag("discovery_nav_$id").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            val label = compose.onNodeWithTag("discovery_nav_label_$id", useUnmergedTree = true)
            val bounds = label.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue("$id label must stay inside its tab", bounds.left >= tab.left && bounds.right <= tab.right)
            val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            label.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertEquals(1, layouts.size)
            assertFalse("$id label must not clip at large font size", layouts.single().hasVisualOverflow)
            assertTrue("$id label must fit within two lines", layouts.single().lineCount <= 2)
        }
        compose.onNodeWithTag("discovery_category_trending").performScrollToNode(hasTestTag("template_next_chapter"))
        compose.onNodeWithTag("template_next_chapter").assertIsDisplayed()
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
        compose.onNodeWithTag("see_more_trending").performClick()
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

internal val discoveryImageIsReady = SemanticsMatcher("decoded discovery image") {
    it.config.getOrNull(DiscoveryImagesReady)?.invoke() == true
}

/** Wait for actual bitmap publication, including Home samples, without UI snapshot writes. */
internal fun waitForDiscoveryPreviews(compose: androidx.compose.ui.test.junit4.ComposeContentTestRule) =
    compose.waitUntil(15_000) {
        compose.onAllNodes(SemanticsMatcher("unresolved discovery thumbnail") {
            it.config.getOrNull(DiscoveryImagesReady)?.invoke() == false
        }, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
    }
