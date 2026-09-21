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

    @Test fun `picker cancellation consumes pending look and successful entry preserves discovery navigation`() {
        var launches = 0
        var lastRequest = 0
        val registry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>,
                input: I, options: ActivityOptionsCompat?) {
                launches++
                lastRequest = requestCode
            }
        }
        val owner = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = registry
        }
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                ImageCompressorApp(true, {})
            }
        }
        fun chooseLook() {
            compose.onNodeWithTag("discovery_nav_looks").performClick()
            compose.onNodeWithTag("see_more_trending").performClick()
            compose.onNodeWithTag("template_emerald_evening").performClick()
            compose.onNodeWithTag("inspiration_disclosure").assertIsDisplayed()
            compose.onNodeWithTag("apply_discovery_look").performClick()
        }
        fun deliverPhoto() = compose.runOnIdle {
            registry.dispatchResult(lastRequest, Activity.RESULT_OK,
                Intent().setData(Uri.parse("android.resource://com.aistudio.imagecompressor.qvzkw/${R.drawable.alphapics_studio_portrait}")))
        }
        chooseLook()
        assertEquals(1, launches)
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        compose.runOnIdle { registry.dispatchResult(lastRequest, Activity.RESULT_CANCELED, null) }
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_home").performClick()
        compose.onNodeWithTag("edit_photo_entry").performClick()
        deliverPhoto()
        compose.onNodeWithContentDescription("Undo").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Back").performClick()
        chooseLook()
        assertEquals(3, launches) // A selected photo must not bypass a new Try picker.
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        deliverPhoto()
        compose.onNodeWithContentDescription("Undo").assertIsEnabled()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithTag("discovery_category_trending").assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_looks").assertIsSelected()
    }
}
