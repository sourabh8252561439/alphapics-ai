package com.example.ui.alphapics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Studio-only opt-in: does not change Home, Compressor, ads or shared default controls. */
@Composable
fun AlphaPicsStudioSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    CompositionLocalProvider(LocalCompactEditorControls provides true) {
        Box(modifier.fillMaxSize().background(Color.Black), content = content)
    }
}

/** Leave the photograph room on short/landscape windows; inspector bodies already scroll. */
@Composable
fun studioInspectorHeight(preferred: Dp): Dp =
    (LocalConfiguration.current.screenHeightDp * .36f).coerceIn(112f, preferred.value).dp
