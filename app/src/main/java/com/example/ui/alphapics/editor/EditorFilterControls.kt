package com.example.ui.alphapics.editor

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.editor.*
import com.example.ui.alphapics.components.AlphaPicsAvailabilityCard
import com.example.ui.alphapics.components.AlphaPicsValueSlider
import com.example.ui.alphapics.components.LocalAlphaPicsInteractionFinished
import com.example.ui.alphapics.theme.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class FilterDisplay(val preset: FilterPreset, val custom: EditorCustomPreset? = null) {
    val thumbnailState: EditorState
        get() = custom?.applyTo(EditorState()) ?: EditorState(filter = FilterAdjustment(preset.id))
}

/** One small source, one worker, bounded published frames. Never recycle a Compose-owned frame. */
@Composable
private fun filterThumbnails(model: Any, displays: List<FilterDisplay>): FilterThumbnailState {
    val context = LocalContext.current
    val cache = remember(model) { mutableStateMapOf<String, Bitmap>() }
    val failures = remember(model) { mutableStateMapOf<String, Boolean>() }
    var sourceFailed by remember(model) { mutableStateOf(false) }
    val requests = remember(model) { Channel<List<FilterDisplay>>(Channel.CONFLATED) }
    val current by rememberUpdatedState(displays)
    LaunchedEffect(model, displays) { requests.trySend(displays) }
    LaunchedEffect(model) {
        val source = EditorPreviewRenderer.loadSource(context, model, 96).getOrNull()
        if (source == null) { sourceFailed = true; return@LaunchedEffect }
        try {
            for (request in requests) {
                for (display in request) {
                    if (display !in current) break
                    if (cache.containsKey(display.preset.id)) continue
                    var unpublished: Bitmap? = null
                    try {
                        // Assign ownership before the dispatcher return: prompt cancellation may
                        // discard that return value even after native rendering has completed.
                        val bitmap = try {
                            withContext(Dispatchers.Default) {
                                EditorPreviewRenderer.render(source, display.thumbnailState).also { unpublished = it }
                            }
                        } catch (cancelled: CancellationException) { throw cancelled }
                        catch (_: Exception) { failures[display.preset.id] = true; continue }
                        // A switched family may finish rendering, but may not publish an obsolete thumbnail.
                        if (display !in current) break
                        cache[display.preset.id] = bitmap
                        unpublished = null
                        while (cache.size > 48) {
                            val old = cache.keys.firstOrNull { id -> current.none { it.preset.id == id } }
                                ?: cache.keys.first()
                            cache.remove(old) // Published bitmaps are released by the graphics runtime/GC.
                        }
                        coroutineContext.ensureActive()
                    } finally { unpublished?.recycle() }
                }
            }
        } finally {
            requests.close()
            source.recycle()
            cache.clear()
        }
    }
    return FilterThumbnailState(cache, failures.keys, sourceFailed)
}

private data class FilterThumbnailState(val images: Map<String, Bitmap>, val failedIds: Set<String>, val sourceFailed: Boolean)

@Composable
internal fun FilterPresetsPanel(
    imageModel: Any?, state: EditorState, onStateChange: (EditorState) -> Unit,
    modifier: Modifier = Modifier
) {
    if (imageModel == null) {
        AlphaPicsAvailabilityCard("Filters", "Choose a photo to explore your looks.", badge = "Choose photo",
            accent = AlphaPicsColors.Violet, modifier = modifier)
        return
    }
    val finish = LocalAlphaPicsInteractionFinished.current
    val context = LocalContext.current
    var library by remember { mutableStateOf(EditorPresetStore.load(context)) }
    var family by remember { mutableStateOf(FilterPresetCatalog.find(state.filter.presetId).familyId) }
    var customId by remember { mutableStateOf<String?>(null) }
    var customIntensity by remember { mutableFloatStateOf(100f) }
    var showSaveForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("My look") }
    val all = remember(library) {
        FilterPresetCatalog.Presets.map { FilterDisplay(it) } +
            library.customPresets.map { FilterDisplay(it.previewPreset(), it) }
    }
    val custom = library.customPresets.find { it.id == customId }?.takeIf {
        val expected = it.applyTo(state, customIntensity)
        expected.light == state.light && expected.color == state.color && expected.filter == state.filter
    }
    val selectedId = custom?.id ?: state.filter.presetId
    val displays = remember(family, all, library.favoriteIds) {
        all.filter { when (family) {
            "favorites" -> it.preset.id in library.favoriteIds
            "saved" -> it.custom != null
            else -> it.custom == null && it.preset.familyId == family
        } }
    }
    val thumbnailRow = rememberLazyListState()
    val thumbnailDemand by remember(displays, thumbnailRow) {
        derivedStateOf {
            // Favorites can exceed the 48-frame cache. Request the actual viewport plus a
            // small neighbor window, so returning to an evicted look schedules it again.
            // Ignore layout keys from the preceding family until the new row is measured.
            val visible = thumbnailRow.layoutInfo.visibleItemsInfo.mapNotNull { item ->
                item.index.takeIf { displays.getOrNull(it)?.preset?.id == item.key }
            }
            if (visible.isEmpty()) displays.take(12)
            else displays.subList(
                (visible.min() - 4).coerceAtLeast(0),
                (visible.max() + 5).coerceAtMost(displays.size)
            ).take(48)
        }
    }
    val thumbnails = filterThumbnails(imageModel, thumbnailDemand)
    val families = remember { listOf("classic" to "Classic", "favorites" to "Favorites", "saved" to "Saved") +
        PremiumFilterCatalog.families.map { it.id to it.label } }
    Column(modifier) {
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            LazyRow(Modifier.weight(1f).testTag("editor_filter_families")) {
                items(families, key = { it.first }) { (id, label) ->
                    EditorCompactTab(label, family == id, { family = id }, Modifier.testTag("editor_family_$id"))
                }
            }
            IconButton(onClick = { library = EditorPresetStore.toggleFavorite(context, selectedId) },
                modifier = Modifier.size(44.dp).testTag("editor_preset_favorite")) {
                val favorite = selectedId in library.favoriteIds
                Icon(Icons.Default.Star, if (favorite) "Remove favorite" else "Add favorite",
                    tint = if (favorite) AlphaPicsColors.Cyan else AlphaPicsColors.TextTertiary,
                    modifier = Modifier.size(20.dp))
            }
            if (custom != null) IconButton(onClick = {
                library = EditorPresetStore.deleteCustom(context, custom.id); customId = null
            }, modifier = Modifier.size(44.dp).testTag("editor_preset_delete")) {
                Icon(Icons.Default.Delete, "Delete saved look", Modifier.size(20.dp))
            }
            TextButton(onClick = { finish(); showSaveForm = !showSaveForm },
                modifier = Modifier.testTag("editor_preset_save_toggle"), contentPadding = PaddingValues(6.dp)) {
                Text(if (showSaveForm) "Close" else "Save look", style = MaterialTheme.typography.labelMedium)
            }
        }
        if (displays.isEmpty()) Box(Modifier.fillMaxWidth().height(68.dp), contentAlignment = Alignment.Center) {
            Text(if (family == "saved") "Save a look to keep it here." else "Star a look to find it here.",
                style = MaterialTheme.typography.bodySmall, color = AlphaPicsColors.TextSecondary)
        } else LazyRow(Modifier.fillMaxWidth().height(68.dp).testTag("editor_preset_library"),
            state = thumbnailRow,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(displays, key = { it.preset.id }) { display ->
                val preset = display.preset
                val selected = selectedId == preset.id
                Column(Modifier.width(60.dp).fillMaxHeight().clickable(role = Role.Tab) {
                    finish()
                    customId = display.custom?.id; customIntensity = 100f
                    onStateChange(display.custom?.applyTo(state) ?: state.copy(filter = state.filter.copy(
                        presetId = preset.id, intensity = if (state.filter.intensity == 0f) 100f else state.filter.intensity)))
                    finish()
                }.semantics { this.selected = selected }.testTag("editor_preset_${preset.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    val bitmap = thumbnails.images[preset.id]
                    Box(Modifier.size(48.dp).clip(AlphaPicsShapes.Medium).background(AlphaPicsColors.Surface)
                        .border(if (selected) 2.dp else 0.dp, if (selected) AlphaPicsColors.Cyan else androidx.compose.ui.graphics.Color.Transparent,
                            AlphaPicsShapes.Medium), contentAlignment = Alignment.Center) {
                        if (bitmap != null) Image(bitmap.asImageBitmap(), "${preset.label} filter preview",
                            Modifier.fillMaxSize().testTag("editor_filter_thumbnail_${preset.id}"), contentScale = ContentScale.Crop)
                        else if (thumbnails.sourceFailed || preset.id in thumbnails.failedIds) Text("No preview",
                            style = MaterialTheme.typography.labelSmall, color = AlphaPicsColors.TextTertiary)
                        else CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 1.dp, color = AlphaPicsColors.TextTertiary)
                    }
                    Text(preset.label, color = if (selected) AlphaPicsColors.TextPrimary else AlphaPicsColors.TextSecondary,
                        style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (showSaveForm) Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(name, { name = it.take(32) }, Modifier.weight(1f).height(40.dp)
                .background(AlphaPicsColors.Surface, AlphaPicsShapes.Medium).padding(10.dp).testTag("editor_preset_name"),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = AlphaPicsColors.TextPrimary),
                cursorBrush = SolidColor(AlphaPicsColors.Cyan), singleLine = true)
            TextButton(onClick = {
                library = EditorPresetStore.saveCustom(context, name, state)
                customId = library.customPresets.lastOrNull()?.id; customIntensity = 100f
                family = "saved"; showSaveForm = false
            }, modifier = Modifier.testTag("editor_preset_save")) { Text("Save") }
        } else AlphaPicsValueSlider(if (custom == null) "Intensity" else "Custom intensity",
            if (custom == null) state.filter.intensity else customIntensity,
            onValueChange = { value ->
                if (custom == null) onStateChange(state.copy(filter = state.filter.copy(intensity = value)))
                else { customIntensity = value; onStateChange(custom.applyTo(state, value)) }
            }, valueRange = 0f..100f, valueFormatter = { "${it.toInt()}%" },
            modifier = Modifier.testTag("editor_preset_intensity"))
    }
}
