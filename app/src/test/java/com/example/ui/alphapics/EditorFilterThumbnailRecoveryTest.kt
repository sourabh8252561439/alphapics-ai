package com.example.ui.alphapics

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.editor.EditorPresetStore
import com.example.editor.EditorState
import com.example.editor.FilterPresetCatalog
import com.example.ui.alphapics.editor.FilterPresetsPanel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-port", sdk = [36])
class EditorFilterThumbnailRecoveryTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `more than 48 favorites remain available when scrolling back to the first look`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        EditorPresetStore.clear(context)
        val favorites = FilterPresetCatalog.Presets.take(80)
        favorites.forEach { EditorPresetStore.toggleFavorite(context, it.id) }
        val photo = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF9B715F.toInt()) }
        val state = mutableStateOf(EditorState())
        compose.setContent { FilterPresetsPanel(photo, state.value, { state.value = it }) }
        compose.onNodeWithTag("editor_family_favorites").performClick()
        val row = compose.onNodeWithTag("editor_preset_library")
        // Cross the cache capacity using actual viewport changes, then return to evicted looks.
        for (index in listOf(0, 12, 24, 36, 48, 60, 79, 0)) {
            val id = favorites[index].id
            row.performScrollToIndex(index)
            compose.waitUntil(15_000) {
                compose.onAllNodesWithTag("editor_filter_thumbnail_$id", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("editor_filter_thumbnail_$id", useUnmergedTree = true).assertIsDisplayed()
        }
        compose.onNodeWithTag("editor_preset_${favorites.first().id}").performClick().assertIsSelected()
    }
}
