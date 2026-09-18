package com.example.ui.alphapics.components

import android.graphics.Bitmap
import androidx.compose.runtime.*
import com.example.editor.LatestEditorRenderPipeline

internal data class BitmapPreviewState(val bitmap: Bitmap?, val error: String?, val pending: Boolean)

/**
 * Controls submit immutable state, never bitmap work. During a drag one frame completes while
 * pending samples conflate. Release creates a strict epoch so an old live frame cannot replace
 * the final result. Published bitmaps remain display-owned and are not recycled under Compose.
 */
@Composable
internal fun <Input : Any> rememberLatestBitmapPreview(
    sourceKey: Any?, input: Input?, interactive: Boolean = false, render: suspend (Input) -> Bitmap
): BitmapPreviewState {
    val currentInput by rememberUpdatedState(input)
    val currentRender by rememberUpdatedState(render)
    var bitmap by remember(sourceKey) { mutableStateOf<Bitmap?>(null) }
    var error by remember(sourceKey) { mutableStateOf<String?>(null) }
    var pending by remember(sourceKey) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val submittedRevision = remember(sourceKey, interactive) { longArrayOf(0L) }
    val pipeline = remember(sourceKey, interactive) {
        LatestEditorRenderPipeline<Input, Bitmap>(scope, continuous = interactive, render = { currentRender(it) },
            dispose = { if (!it.isRecycled) it.recycle() },
            onFrame = { bitmap = it.output; error = null; pending = it.revision != submittedRevision[0] },
            onError = { error = it.message ?: "Preview unavailable"; pending = false })
    }
    DisposableEffect(pipeline) { onDispose { pipeline.close() } }
    LaunchedEffect(pipeline) {
        snapshotFlow { currentInput }.collect { value ->
            if (value == null) { pipeline.clear(); bitmap = null; pending = false }
            else { pending = true; submittedRevision[0] = pipeline.submit(value) }
        }
    }
    return BitmapPreviewState(bitmap, error, pending)
}
