package com.example.ui.alphapics.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.editor.*
import com.example.ui.alphapics.components.AlphaPicsValueSlider
import com.example.ui.alphapics.components.LocalAlphaPicsInteractionFinished
import kotlin.math.roundToInt

/** Compact visual selection only; choosing a parameter is not a document edit. */
@Composable
internal fun EditorCompactTab(
    label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    val finish = LocalAlphaPicsInteractionFinished.current
    Box(modifier.heightIn(min = 40.dp).selectable(selected, role = Role.Tab) {
        finish(); onClick()
    }.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) Color.White else Color(0xFF9BA4B6),
            style = MaterialTheme.typography.labelMedium, maxLines = 1)
        if (selected) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp)
            .width(18.dp).height(2.dp).background(Color(0xFF55CFEF), CircleShape))
    }
}

private enum class ColorParameter { Hue, Saturation, Luminance }

@Composable
internal fun HslAdjustPanel(hsl: HslAdjustments, onChange: (HslAdjustments) -> Unit) {
    var channel by remember { mutableStateOf(HslColorChannel.RED) }
    val finish = LocalAlphaPicsInteractionFinished.current
    val adjustment = hsl[channel]
    Column {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            HslColorChannel.entries.forEach { candidate ->
                val selected = candidate == channel
                Box(Modifier.size(48.dp).selectable(selected, role = Role.Tab) { finish(); channel = candidate }
                    .semantics { contentDescription = "${candidate.label} channel" }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(28.dp).border(if (selected) 2.dp else 0.dp,
                        if (selected) Color.White else Color.Transparent, CircleShape).padding(4.dp)
                        .background(Color.hsl(candidate.centerHue, .72f, .55f), CircleShape))
                }
            }
        }
        ColorParameterSlider("hsl", adjustment.hue, adjustment.saturation, adjustment.luminance,
            hueRange = -100f..100f, saturationRange = -100f..100f, default = ColorParameter.Hue,
            onChange = { parameter, value ->
                val next = when (parameter) {
                    ColorParameter.Hue -> adjustment.copy(hue = value)
                    ColorParameter.Saturation -> adjustment.copy(saturation = value)
                    ColorParameter.Luminance -> adjustment.copy(luminance = value)
                }
                onChange(hsl.update(channel, next))
            })
    }
}

@Composable
internal fun ColorGradingPanel(colorGrading: ColorGradingAdjustments, onChange: (ColorGradingAdjustments) -> Unit) {
    var region by remember { mutableStateOf(ColorGradeRegion.MIDTONES) }
    val range = colorGrading[region]
    Column {
        Row(Modifier.fillMaxWidth().height(48.dp)) {
            ColorGradeRegion.entries.forEach { candidate ->
                EditorCompactTab(candidate.label, candidate == region, { region = candidate }, Modifier.weight(1f))
            }
        }
        ColorParameterSlider("grade", range.hue, range.saturation, range.luminance,
            hueRange = 0f..360f, saturationRange = 0f..100f, default = ColorParameter.Saturation,
            onChange = { parameter, value ->
                val next = when (parameter) {
                    ColorParameter.Hue -> range.copy(hue = value)
                    ColorParameter.Saturation -> range.copy(saturation = value)
                    ColorParameter.Luminance -> range.copy(luminance = value)
                }
                onChange(colorGrading.update(region, next))
            })
    }
}

@Composable
private fun ColorParameterSlider(
    tag: String, hue: Float, saturation: Float, luminance: Float,
    hueRange: ClosedFloatingPointRange<Float>, saturationRange: ClosedFloatingPointRange<Float>,
    default: ColorParameter, onChange: (ColorParameter, Float) -> Unit
) {
    var selected by remember { mutableStateOf(default) }
    val value = when (selected) {
        ColorParameter.Hue -> hue; ColorParameter.Saturation -> saturation; ColorParameter.Luminance -> luminance
    }
    val range = when (selected) {
        ColorParameter.Hue -> hueRange; ColorParameter.Saturation -> saturationRange; ColorParameter.Luminance -> -100f..100f
    }
    val showTintHint = tag == "grade" && selected == ColorParameter.Hue && saturation == 0f
    // A new slider owner closes any cancelled gesture before another parameter can be changed.
    key(selected) {
        AlphaPicsValueSlider(label = selected.name, value = value, valueRange = range,
            onValueChange = { onChange(selected, it) }, header = {
                Box(Modifier.fillMaxWidth().height(48.dp)) {
                Row(Modifier.fillMaxWidth().height(if (showTintHint) 32.dp else 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    ColorParameter.entries.forEach { parameter ->
                        EditorCompactTab(parameter.name, selected == parameter, { selected = parameter },
                            Modifier.weight(1f).testTag("${tag}_parameter_${parameter.name}"))
                    }
                    Text(value.roundToInt().toString(), color = Color.White, fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium, modifier = Modifier.widthIn(min = 32.dp))
                }
                if (showTintHint) Text("Add saturation to see the tint", color = Color(0xFFAAB4C7),
                    fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomStart))
                }
            })
    }
}
