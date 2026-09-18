package com.example.ui.alphapics.editor

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asComposeRenderEffect
import com.example.editor.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

internal data class InteractiveEditorPreview(
    val bitmap: Bitmap?,
    val effect: androidx.compose.ui.graphics.RenderEffect?,
    val error: String? = null
)

/** Separate fast color evaluation from spatial refinement; no original URI enters this path. */
@Composable
internal fun rememberInteractiveEditorPreview(
    source: Bitmap?,
    state: EditorState,
    mask: PersonSegmentationMask?,
    replacement: Bitmap?,
    isInteracting: Boolean,
    historyEpoch: Int = 0
): InteractiveEditorPreview {
    val expensive = !state.detail.isNeutral || !PremiumFilterCatalog.effects(state).isNeutral || !state.portrait.isNeutral ||
        !state.retouch.isNeutral || !state.selective.isNeutral || !state.transform.isNeutral || !state.background.isNeutral
    // A postage-stamp raster visibly blurs the whole photo on a phone. Keep a bounded but
    // useful live raster and retain a sharp spatial cache across tone-only interactions.
    val interactiveEdge = EditorPreviewPolicy.liveEdge(expensive)
    val currentState by rememberUpdatedState(state)
    val currentMask by rememberUpdatedState(mask)
    val currentReplacement by rememberUpdatedState(replacement)
    var small by remember(source) { mutableStateOf<Bitmap?>(null) }
    var base by remember(source) { mutableStateOf<Bitmap?>(null) }
    var sharp by remember(source) { mutableStateOf<Pair<Triple<EditorState, PersonSegmentationMask?, Bitmap?>, Bitmap>?>(null) }
    var error by remember(source) { mutableStateOf<String?>(null) }
    var cubeRevision by remember(source) { mutableIntStateOf(0) }
    val toneShader = remember(source) {
        if (Build.VERSION.SDK_INT >= 33) runCatching { EditorToneShader() }.getOrNull() else null
    }
    val scope = rememberCoroutineScope()
    val pipeline = remember(source, toneShader, interactiveEdge, historyEpoch) {
        LatestEditorRenderPipeline<Triple<EditorState, PersonSegmentationMask?, Bitmap?>, Bitmap>(
            scope = scope,
            continuous = true,
            render = { request -> EditorPreviewRenderer.render(requireNotNull(small), request.first, request.second, request.third) },
            dispose = { it.recycle() },
            onFrame = { base = it.output; error = null },
            onError = { error = it.message ?: "Preview could not update" }
        )
    }
    DisposableEffect(pipeline) { onDispose { pipeline.close() } }
    val spatialRequest = Triple(EditorColorCube.withoutTone(state), mask, replacement)
    LaunchedEffect(source, spatialRequest, isInteracting) {
        if (source == null || toneShader == null || isInteracting) return@LaunchedEffect
        if (sharp?.first == spatialRequest) return@LaunchedEffect
        if (spatialRequest.first.isDefault) { sharp = spatialRequest to source; return@LaunchedEffect }
        if (state.background.requiresPersonMask && (mask == null ||
            (state.background.mode == BackgroundMode.IMAGE && replacement == null))) return@LaunchedEffect
        var rendered: Bitmap? = null
        try {
            rendered = withContext(Dispatchers.Default) {
                EditorPreviewRenderer.render(source, spatialRequest.first, mask, replacement).also { rendered = it }
            }
            ensureActive()
            sharp = spatialRequest to requireNotNull(rendered)
            rendered = null // UI owns published bitmaps; never recycle under the render thread.
        } finally { rendered?.recycle() }
    }
    LaunchedEffect(source, interactiveEdge) {
        source ?: return@LaunchedEffect
        small = withContext(Dispatchers.Default) {
            val scale = (interactiveEdge.toFloat() / maxOf(source.width, source.height)).coerceAtMost(1f)
            Bitmap.createScaledBitmap(source, (source.width * scale).toInt().coerceAtLeast(1),
                (source.height * scale).toInt().coerceAtLeast(1), true)
        }
    }
    LaunchedEffect(source, toneShader) {
        if (toneShader == null || Build.VERSION.SDK_INT < 33) return@LaunchedEffect
        snapshotFlow { EditorColorCube.toneState(currentState) }.collectLatest { tone ->
            val started = System.nanoTime()
            val pixels = withContext(Dispatchers.Default) { EditorColorCube.pixels(tone) }
            ensureActive()
            toneShader.setCube(pixels)
            cubeRevision++
            EditorPerformanceTelemetry.sample("tone_cube_publish", System.nanoTime() - started)
        }
    }
    LaunchedEffect(small, toneShader, pipeline) {
        small ?: return@LaunchedEffect
        snapshotFlow {
            Triple(if (toneShader != null) EditorColorCube.withoutTone(currentState)
                else currentState.copy(overlays = OverlayAdjustments(frame = currentState.overlays.frame)), currentMask, currentReplacement)
        }.collectLatest { request ->
            if (!request.first.background.requiresPersonMask || (request.second != null &&
                (request.first.background.mode != BackgroundMode.IMAGE || request.third != null))) {
                if (request.first.isDefault) { pipeline.clear(); base = source; error = null }
                else pipeline.submit(request)
            } else {
                // A removed/unavailable mask must not leave the preceding background visible.
                pipeline.clear()
                base = source
            }
        }
    }
    val neutralTone = EditorColorCube.toneState(state).isDefault
    val effect = remember(toneShader, cubeRevision, neutralTone) {
        // An identity cube is still quantized. Bypass it so Reset is pixel-exact.
        if (!neutralTone && toneShader != null && cubeRevision > 0 && Build.VERSION.SDK_INT >= 33) {
            android.graphics.RenderEffect.createRuntimeShaderEffect(toneShader.shader, "image").asComposeRenderEffect()
        } else null
    }
    return InteractiveEditorPreview(sharp?.takeIf { it.first == spatialRequest }?.second ?: base ?: source, effect, error)
}
