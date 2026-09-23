package com.example.ui.alphapics

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import com.example.ImageCompressorApp
import com.example.R
import com.example.ads.ShadowHostBannerAdView
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w393dp-h851dp-mdpi", shadows = [ShadowHostBannerAdView::class])
class DiscoveryPickerFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `destination switch removes outgoing content without a whole-screen crossfade`() {
        compose.setContent { ImageCompressorApp(true, {}) }
        compose.onNodeWithTag("alphapics_home").assertIsDisplayed()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("home_settings").performClick()
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithTag("alphapics_home").assertDoesNotExist()
        compose.onNodeWithTag("alphapics_settings").assertIsDisplayed()
        compose.onNodeWithTag("settings_back_button").performClick()
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithTag("alphapics_settings").assertDoesNotExist()
        compose.onNodeWithTag("alphapics_home").assertIsDisplayed()
    }

    @Test fun `editor picker cancellation and real local Looks retain their existing behavior`() {
        var launches = 0
        var lastRequest = 0
        val registry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>,
                input: I, options: ActivityOptionsCompat?) { launches++; lastRequest = requestCode }
        }
        val owner = object : ActivityResultRegistryOwner { override val activityResultRegistry = registry }
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { ImageCompressorApp(true, {}) }
        }
        compose.onNodeWithTag("edit_photo_entry").performClick()
        compose.runOnIdle { registry.dispatchResult(lastRequest, Activity.RESULT_CANCELED, null) }
        compose.onNodeWithTag("workspace_choose_photo").assertIsDisplayed().performClick()
        compose.runOnIdle {
            registry.dispatchResult(lastRequest, Activity.RESULT_OK,
                Intent().setData(Uri.parse("android.resource://com.aistudio.imagecompressor.qvzkw/${R.drawable.alphapics_studio_portrait}")))
        }
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("editor_bitmap_preview").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithTag("editor_tool_filters").performScrollTo().performClick()
        compose.onNodeWithTag("editor_context_filters").assertIsDisplayed()
        compose.onNodeWithTag("editor_preset_library").performScrollToNode(hasTestTag("editor_preset_natural"))
        compose.onNodeWithTag("editor_preset_natural").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsEnabled().performClick().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Redo").assertIsEnabled().performClick()
        compose.onNodeWithText("Intensity").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithTag("edit_photo_entry").performClick()
        assertEquals(3, launches)
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
    }

    @Test fun `AI card opens detail before picker and selection never reaches local editor or spends tokens`() {
        var launches = 0
        var lastRequest = 0
        val registry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I,
                options: ActivityOptionsCompat?) { launches++; lastRequest = requestCode }
        }
        val owner = object : ActivityResultRegistryOwner { override val activityResultRegistry = registry }
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val tokens = com.example.ads.DailyTokenManager.getAvailableTokens(context)
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { ImageCompressorApp(true, {}) }
        }
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("see_more_trending").performClick()
        compose.onNodeWithTag("template_emerald_evening").performClick()
        compose.onNodeWithTag("ai_template_detail").assertIsDisplayed()
        compose.onNodeWithTag("apply_discovery_look").assertDoesNotExist()
        assertEquals(0, launches)
        compose.onNodeWithTag("ai_choose_photo_0").performScrollTo().performClick()
        assertEquals(1, launches)
        compose.runOnIdle {
            registry.dispatchResult(lastRequest, Activity.RESULT_CANCELED, null)
        }
        compose.onNodeWithTag("ai_template_detail").assertIsDisplayed()
        compose.onNodeWithTag("ai_choose_photo_0").performClick()
        compose.runOnIdle {
            registry.dispatchResult(lastRequest, Activity.RESULT_OK,
                Intent().setData(Uri.parse("android.resource://com.aistudio.imagecompressor.qvzkw/${R.drawable.alphapics_studio_portrait}")))
        }
        compose.onNodeWithTag("ai_selected_photo_0").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Undo").assertDoesNotExist()
        compose.onNodeWithTag("ai_generate").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithTag("ai_pro_generate").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
        assertEquals(tokens, com.example.ads.DailyTokenManager.getAvailableTokens(context))
        assertEquals(2, launches)
        compose.onNodeWithTag("ai_template_back").performClick()
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_looks").assertIsSelected()
        compose.onNodeWithTag("discovery_nav_home").performClick()
        compose.onNodeWithTag("edit_photo_entry").performClick()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
    }
}
