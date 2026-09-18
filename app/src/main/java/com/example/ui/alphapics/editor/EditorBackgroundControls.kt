package com.example.ui.alphapics.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.editor.*
import com.example.ui.alphapics.components.AlphaPicsValueSlider
import kotlin.math.roundToInt

@Composable
internal fun EditorBackgroundFormats(background: BackgroundAdjustments, onChange: (BackgroundAdjustments) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        BackgroundFormat.entries.forEach { format ->
            EditorCompactTab(format.label, background.format == format, { onChange(background.copy(format = format)) },
                Modifier.testTag("editor_background_format_${format.name.lowercase()}"))
        }
    }
}

private enum class BackgroundContext { Original, Transparent, Format, Color, Photo, Edges }

@Composable
internal fun EditorBackgroundControls(background: BackgroundAdjustments,
    onChange: (BackgroundAdjustments) -> Unit, onChoosePhoto: () -> Unit) {
    var selected by remember(background.mode) { mutableStateOf(when (background.mode) {
        BackgroundMode.SOLID -> BackgroundContext.Color
        BackgroundMode.IMAGE -> BackgroundContext.Photo
        BackgroundMode.TRANSPARENT -> BackgroundContext.Transparent
        else -> BackgroundContext.Original
    }) }
    val tabs = BackgroundContext.entries
    val rail = rememberLazyListState(initialFirstVisibleItemIndex = (tabs.indexOf(selected) - 3).coerceAtLeast(0))
    LaunchedEffect(selected) { rail.animateScrollToItem((tabs.indexOf(selected) - 3).coerceAtLeast(0)) }
    Column {
        LazyRow(Modifier.fillMaxWidth(), state = rail) {
            itemsIndexed(tabs) { _, tab ->
                val tag = when (tab) {
                    BackgroundContext.Original -> "editor_background_mode_original"
                    BackgroundContext.Transparent -> "editor_background_mode_transparent"
                    BackgroundContext.Color -> "editor_background_mode_solid"
                    BackgroundContext.Photo -> "editor_background_mode_image"
                    else -> "editor_background_tab_${tab.name.lowercase()}"
                }
                EditorCompactTab(tab.name, selected == tab, {
                    selected = tab
                    when (tab) {
                        BackgroundContext.Original -> onChange(background.copy(mode = BackgroundMode.ORIGINAL))
                        BackgroundContext.Transparent -> onChange(background.copy(mode = BackgroundMode.TRANSPARENT))
                        BackgroundContext.Color -> onChange(background.copy(mode = BackgroundMode.SOLID))
                        BackgroundContext.Photo -> if (background.customImageUri == null) onChoosePhoto()
                            else onChange(background.copy(mode = BackgroundMode.IMAGE))
                        else -> Unit
                    }
                }, Modifier.testTag(tag))
            }
        }
        when (selected) {
            BackgroundContext.Original, BackgroundContext.Format -> {
                EditorBackgroundFormats(background, onChange)
                Text("Fit the full photo · no cropping", color = Color(0xFF9BA4B6),
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 6.dp))
            }
            BackgroundContext.Color -> LazyRow(Modifier.fillMaxWidth().height(96.dp).testTag("editor_background_palette")) {
                itemsIndexed(EditorBackgroundPalette.swatches.chunked(2)) { column, swatches ->
                    Column {
                        swatches.forEachIndexed { row, swatch ->
                            val active = background.solidColorArgb == swatch.argb
                            Box(Modifier.size(48.dp).selectable(active, role = Role.RadioButton) {
                                onChange(background.copy(mode = BackgroundMode.SOLID, solidColorArgb = swatch.argb))
                            }.semantics { contentDescription = swatch.name }
                                .testTag("editor_background_color_${column * 2 + row}"), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(30.dp).border(if (active) 2.dp else 1.dp,
                                    if (active) Color.White else Color(0xFF555555), CircleShape).padding(3.dp)
                                    .background(Color(swatch.argb), CircleShape))
                            }
                        }
                    }
                }
            }
            BackgroundContext.Photo -> {
                EditorCompactTab(if (background.customImageUri == null) "Choose background photo" else "Choose another photo",
                    false, onChoosePhoto, Modifier.testTag("editor_background_choose_photo"))
                if (background.customImageUri != null) AlphaPicsValueSlider("Background blur", background.photoBlur,
                    { onChange(background.copy(photoBlur = it)) }, valueRange = 0f..100f,
                    modifier = Modifier.testTag("editor_background_blur"))
            }
            BackgroundContext.Transparent, BackgroundContext.Edges -> {
                var softness by remember { mutableStateOf(false) }
                key(softness) {
                    AlphaPicsValueSlider(if (softness) "Edge softness" else "Cutout",
                        if (softness) background.edgeSoftness * 100f else background.threshold * 100f,
                        { onChange(if (softness) background.copy(edgeSoftness = it / 100f)
                            else background.copy(threshold = it / 100f)) },
                        valueRange = if (softness) 0f..40f else 10f..90f, header = {
                            Row(Modifier.fillMaxWidth()) {
                                EditorCompactTab("Cutout", !softness, { softness = false }, Modifier.weight(1f))
                                EditorCompactTab("Edge softness", softness, { softness = true }, Modifier.weight(1f))
                                Text((if (softness) background.edgeSoftness * 100 else background.threshold * 100).roundToInt().toString(),
                                    color = Color.White, style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 8.dp))
                            }
                        })
                }
            }
        }
    }
}
