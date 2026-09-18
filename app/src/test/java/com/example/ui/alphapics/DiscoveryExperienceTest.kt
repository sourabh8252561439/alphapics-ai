package com.example.ui.alphapics

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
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
        home(selected)
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_editorial").performClick()
        compose.onNodeWithTag("discovery_category_editorial").assertIsDisplayed()
        val card = DiscoveryCatalog.sections.first { it.id == "editorial" }.cards.first()
        awaitPreview(card.id)
        compose.onRoot().captureRoboImage("src/test/screenshots/discovery_category.png")
        compose.onNodeWithTag("template_${card.id}").performClick()
        assertEquals(listOf(card.id), selected)
        compose.onNodeWithTag("discovery_nav_tools").assertIsDisplayed().performClick()
        compose.onNodeWithTag("alphapics_feature_collage").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_portrait").performClick()
        compose.onNodeWithTag("see_more_portrait").assertIsDisplayed()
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
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.onNodeWithTag("alphapics_launch").assertDoesNotExist()
        compose.onNodeWithTag("ready_1").assertExists()
    }

    private fun awaitPreview(id: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag("discovery_preview_$id").fetchSemanticsNodes().isNotEmpty()
    }

    private fun home(selected: MutableList<String>) = compose.setContent {
        AlphaPicsHomeScreen(onOpenFeature = {}, onChooseEnhancementPhoto = {}, onOpenEnhancementCamera = {},
            onOpenCompressor = {}, onOpenBatch = {}, onOpenHistory = {}, onOpenSettings = {},
            onChooseEditorPhoto = {}, onOpenEditorCamera = {}, onTryTemplate = { selected += it.id })
    }
}
