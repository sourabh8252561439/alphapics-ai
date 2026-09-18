package com.example.ads

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], shadows = [ShadowHostBannerAdView::class])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BannerAdViewLifecycleTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `banner requests once preserves configuration and destroys the view on removal`() {
        val visible = mutableStateOf(true)
        ShadowHostBannerAdView.slotHeightPx = 120
        compose.setContent { if (visible.value) BannerAdView() }
        compose.waitUntil(10_000) { ShadowHostBannerAdView.requests.size == 1 }
        compose.runOnIdle {
            val view = ShadowHostBannerAdView.requests.single().first
            assertEquals(AdConfig.BANNER_AD_UNIT_ID, view.adUnitId)
            assertNotNull(view.adSize)
            assertTrue(view.adSize!!.width > 0)
            assertEquals(120, view.measuredHeight)
            assertTrue(ShadowHostBannerAdView.destroyed.isEmpty())
            visible.value = false
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(1, ShadowHostBannerAdView.requests.size)
            assertSame(ShadowHostBannerAdView.requests.single().first, ShadowHostBannerAdView.destroyed.single())
        }
    }
}
