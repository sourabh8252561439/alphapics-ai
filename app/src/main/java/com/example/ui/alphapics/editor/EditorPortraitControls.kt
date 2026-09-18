package com.example.ui.alphapics.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.ui.alphapics.components.LocalAlphaPicsInteractionFinished
import com.example.ui.alphapics.theme.AlphaPicsColors

@Composable
internal fun PortraitFrameControls(frame: PortraitFrame, onChange: (PortraitFrame) -> Unit) {
    var parameter by remember { mutableStateOf("Center X") }
    val value = when(parameter) { "Center X" -> frame.centerX; "Center Y" -> frame.centerY; "Width" -> frame.width; else -> frame.height }
    Column {
        LazyRow { items(listOf("Center X", "Center Y", "Width", "Height")) { label ->
            EditorCompactTab(label, label == parameter, { parameter = label })
        } }
        AlphaPicsValueSlider(parameter, value*100f, onValueChange = { v -> onChange(when(parameter) {
            "Center X" -> frame.copy(centerX=v/100f); "Center Y" -> frame.copy(centerY=v/100f)
            "Width" -> frame.copy(width=v/100f); else -> frame.copy(height=v/100f)
        }) }, valueRange = when(parameter) { "Width" -> 16f..90f; "Height" -> 20f..92f; else -> 0f..100f })
    }
}

@Composable
internal fun PortraitSkinControls(portrait: PortraitAdjustments, onChange: (PortraitAdjustments) -> Unit) {
    var parameter by remember { mutableStateOf("Smooth") }
    Column {
        LazyRow { items(listOf("Smooth", "Face light", "Tone")) { label ->
            EditorCompactTab(label, label == parameter, { parameter = label })
        } }
        AlphaPicsValueSlider(parameter, when (parameter) { "Smooth" -> portrait.skinSmooth; "Tone" -> portrait.faceTone; else -> portrait.faceBrightness },
            onValueChange = { onChange(when(parameter) { "Smooth" -> portrait.copy(skinSmooth = it)
                "Tone" -> portrait.copy(faceTone = it); else -> portrait.copy(faceBrightness = it) }) },
            valueRange = when(parameter) { "Smooth" -> 0f..100f; "Tone" -> -100f..100f; else -> -50f..50f })
    }
}

@Composable
internal fun PortraitReshapeControls(portrait: PortraitAdjustments, onChange: (PortraitAdjustments) -> Unit) {
    var control by remember { mutableStateOf(FaceReshapeControl.SLIM) }
    Column {
        LazyRow(Modifier.testTag("portrait_face_parameters")) {
            items(FaceReshapeControl.entries) { candidate ->
                EditorCompactTab(candidate.label, candidate == control, { control = candidate },
                    Modifier.testTag("portrait_face_${candidate.name}"))
            }
        }
        AlphaPicsValueSlider(control.label, portrait.reshape[control],
            onValueChange = { onChange(portrait.copy(reshape = portrait.reshape.update(control, it))) },
            valueRange = -100f..100f, header = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(control.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Text("${portrait.reshape[control].toInt()} · Manual 2D", color = AlphaPicsColors.TextTertiary, style = MaterialTheme.typography.labelSmall)
                }
            })
    }
}

@Composable
internal fun PortraitBeautyControls(portrait: PortraitAdjustments, onChange: (PortraitAdjustments) -> Unit) {
    var control by remember { mutableStateOf(BeautyControl.MATTE) }
    Column {
        LazyRow { items(BeautyControl.entries) { candidate ->
            EditorCompactTab(candidate.label, candidate == control, { control = candidate },
                Modifier.testTag("portrait_beauty_${candidate.name}"))
        } }
        AlphaPicsValueSlider(control.label, portrait.beauty[control],
            onValueChange = { onChange(portrait.copy(beauty = portrait.beauty.update(control, it))) }, valueRange = 0f..100f)
    }
}

@Composable
internal fun PortraitMakeupControls(portrait: PortraitAdjustments, onChange: (PortraitAdjustments) -> Unit) {
    var section by remember { mutableStateOf("Looks") }
    // Merely navigating does not change history. A subsequent individual edit bakes the
    // look's effective gain so a hidden zero master cannot defeat the visible slider.
    val makeup = if (section == "Looks") portrait.makeup else portrait.makeup.forIndividualEditing()
    val finish = LocalAlphaPicsInteractionFinished.current
    fun apply(next: MakeupAdjustments) { finish(); onChange(portrait.copy(makeup = next)); finish() }
    Column {
        LazyRow(Modifier.testTag("portrait_makeup_sections")) {
            items(listOf("Looks", "Foundation", "Blush", "Lips", "Contour", "Highlight")) { label ->
                EditorCompactTab(label, section == label, { section = label }, Modifier.testTag("portrait_makeup_$label"))
            }
        }
        when (section) {
            "Looks" -> LazyRow(Modifier.height(48.dp).testTag("portrait_makeup_looks")) {
                items(PortraitMakeupCatalog.looks, key = { it.id }) { look ->
                    val matches = makeup.copy(strength = 100f) == look.adjustments
                    EditorCompactTab(look.label, matches, { apply(look.adjustments) }, Modifier.testTag(look.id))
                }
            }
            "Foundation", "Lips" -> {
                val options = if(section == "Foundation") PortraitMakeupCatalog.foundations else PortraitMakeupCatalog.lips
                LazyRow(Modifier.height(48.dp).testTag("portrait_makeup_palette")) {
                    items(options.indices.toList()) { index ->
                        val swatch = options[index]
                        val selected = index == if(section == "Foundation") makeup.foundationTone else makeup.lipColor
                        Box(Modifier.size(48.dp).selectable(selected, role = Role.Tab) {
                            apply(if (section == "Foundation") makeup.copy(foundationTone = index, foundation = makeup.foundation.takeIf { it > 0f } ?: 35f)
                                else makeup.copy(lipColor = index, lip = makeup.lip.takeIf { it > 0f } ?: 65f))
                        }.semantics { contentDescription = "${swatch.name} ${if(section == "Lips") "lip color" else "foundation"}" },
                            contentAlignment = Alignment.Center) {
                            Box(Modifier.size(32.dp).border(if(selected) 2.dp else 0.dp,
                                if(selected) Color.White else Color.Transparent, CircleShape).padding(4.dp)
                                .background(Color(swatch.argb), CircleShape))
                        }
                    }
                }
            }
            "Blush" -> LazyRow(Modifier.height(48.dp)) {
                items(PortraitMakeupCatalog.blushStyles.indices.toList()) { index ->
                    EditorCompactTab(PortraitMakeupCatalog.blushStyles[index], makeup.blushStyle == index,
                        { apply(makeup.copy(blushStyle = index, blush = makeup.blush.takeIf { it > 0f } ?: 45f)) })
                }
            }
        }
        val value = when(section) { "Foundation" -> makeup.foundation; "Blush" -> makeup.blush; "Lips" -> makeup.lip
            "Contour" -> makeup.contour; "Highlight" -> makeup.highlight; else -> makeup.strength }
        AlphaPicsValueSlider(if(section == "Looks") "Look intensity" else section, value,
            onValueChange = { v -> onChange(portrait.copy(makeup = when(section) {
                "Foundation" -> makeup.copy(foundation = v); "Blush" -> makeup.copy(blush = v)
                "Lips" -> makeup.copy(lip = v); "Contour" -> makeup.copy(contour = v)
                "Highlight" -> makeup.copy(highlight = v); else -> makeup.copy(strength = v)
            })) }, valueRange = 0f..100f)
    }
}
