package com.example.ui.alphapics

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.test.core.app.ApplicationProvider
import coil.imageLoader
import com.example.discovery.DiscoveryCatalog
import com.example.ui.alphapics.home.AlphaPicsHomeScreen
import com.example.ui.alphapics.home.DiscoveryImageReadiness
import com.example.ui.alphapics.home.DiscoveryTemplateCard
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
class HomePerformanceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `successful image readiness does not write Compose snapshot state`() {
        val readiness = DiscoveryImageReadiness()
        var snapshotWrites = 0
        assertFalse(readiness.probe())
        Snapshot.observe(readObserver = null, writeObserver = { snapshotWrites++ }) {
            readiness.ready = true
        }
        assertTrue(readiness.probe())
        assertEquals(0, snapshotWrites)
    }

    @Test fun `real card decode follows displayed bounds without loading full artwork`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cache = requireNotNull(context.imageLoader.memoryCache)
        cache.clear()
        val card = DiscoveryCatalog.trending.cards.first()
        compose.setContent { DiscoveryTemplateCard(card, {}, Modifier.width(154.dp)) }
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag("discovery_preview_${card.id}") and discoveryImageIsReady,
                useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        val decoded = cache.keys.mapNotNull { cache[it]?.bitmap }
        assertEquals("The one real card should be cached", 1, decoded.size)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, card.imageRes, bounds)
        assertTrue("Decode must cover the displayed pixels", decoded.single().width >= 154)
        assertTrue("Small cards must not decode the full artwork", decoded.single().width < bounds.outWidth)
        assertTrue(decoded.single().height < bounds.outHeight)
    }

    @Test fun `failed card remains honest and never signals a decoded image`() {
        val card = DiscoveryCatalog.trending.cards.first().copy(imageRes = 0)
        compose.setContent { DiscoveryTemplateCard(card, {}, Modifier.width(154.dp)) }
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Photo unavailable").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Photo unavailable").assertIsDisplayed()
        compose.onAllNodes(discoveryImageIsReady, useUnmergedTree = true).assertCountEquals(0)
        compose.onNodeWithTag("template_${card.id}").assertHasClickAction()
    }

    @Test fun `horizontal rail offset survives bottom tab switches`() {
        compose.setContent {
            AlphaPicsHomeScreen(onOpenFeature = {}, onChooseEnhancementPhoto = {}, onOpenEnhancementCamera = {},
                onOpenCompressor = {}, onOpenBatch = {}, onOpenHistory = {}, onOpenSettings = {},
                onChooseEditorPhoto = {}, onOpenEditorCamera = {})
        }
        compose.onNodeWithTag("discovery_nav_looks").performClick()
        compose.onNodeWithTag("discovery_rail_trending").performScrollToIndex(3)
        val card = DiscoveryCatalog.trending.cards[3]
        val selectedCard = hasTestTag("template_${card.id}") and
            hasAnyAncestor(hasTestTag("discovery_rail_trending"))
        compose.onNode(selectedCard).assertIsDisplayed()
        compose.onNodeWithTag("discovery_nav_portrait").performClick().assertIsSelected()
        compose.onNodeWithTag("discovery_nav_looks").performClick().assertIsSelected()
        compose.onNode(selectedCard).assertIsDisplayed()
    }
}
