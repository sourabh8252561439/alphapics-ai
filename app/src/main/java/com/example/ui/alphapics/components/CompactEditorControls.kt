package com.example.ui.alphapics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Opt-in only. Compressor and other studio slider defaults remain unchanged. */
val LocalCompactEditorControls = staticCompositionLocalOf { false }

@Composable
internal fun ThinEditorTrack(value: Float, range: ClosedFloatingPointRange<Float>) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val fraction = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
        val start = if (rtl) size.width else 0f
        val end = if (rtl) 0f else size.width
        val y = size.height / 2f
        drawLine(Color(0xFF424242), Offset(start, y), Offset(end, y), 2.dp.toPx(), StrokeCap.Round)
        drawLine(Color.White, Offset(start, y), Offset(start + (end - start) * fraction, y),
            2.dp.toPx(), StrokeCap.Round)
    }
}
