package com.example.editor

import androidx.compose.runtime.Immutable
import java.io.Closeable
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.max

/** Immutable image-processing parameters shared by interactive preview and export. */
@Immutable
data class EditorRenderParameters(
    val state: EditorState
) {
    companion object {
        fun from(state: EditorState, sourceCoordinateCanvas: Boolean = false): EditorRenderParameters {
            val defaultRetouch = RetouchAdjustments()
            val defaultSelective = SelectiveAdjustments()
            val defaultOverlays = OverlayAdjustments()
            return EditorRenderParameters(
                state.copy(
                    // Source-aligned crop/portrait/retouch/mask guides must not use padded coordinates.
                    // This is preview-only; the document and exported background format stay intact.
                    background = if (sourceCoordinateCanvas) state.background.copy(
                        format = BackgroundFormat.ORIGINAL
                    ) else state.background,
                    retouch = state.retouch.copy(
                        activeMode = defaultRetouch.activeMode,
                        brushSize = defaultRetouch.brushSize,
                        brushFeather = defaultRetouch.brushFeather,
                        brushStrength = defaultRetouch.brushStrength,
                        cloneSourceOffsetX = defaultRetouch.cloneSourceOffsetX,
                        cloneSourceOffsetY = defaultRetouch.cloneSourceOffsetY,
                        showMask = false
                    ),
                    selective = state.selective.copy(
                        activeLayerId = defaultSelective.activeLayerId,
                        activeMaskTool = defaultSelective.activeMaskTool,
                        brushSize = defaultSelective.brushSize,
                        brushFeather = defaultSelective.brushFeather,
                        brushErase = defaultSelective.brushErase,
                        showMask = defaultSelective.showMask
                    ),
                    overlays = state.overlays.copy(
                        selectedTextIndex = -1,
                        selectedShapeIndex = -1,
                        selectedStickerIndex = -1,
                        drawingRedo = emptyList(),
                        activeTool = defaultOverlays.activeTool,
                        textDraft = defaultOverlays.textDraft,
                        textTemplate = defaultOverlays.textTemplate,
                        drawColorArgb = defaultOverlays.drawColorArgb,
                        drawOpacity = defaultOverlays.drawOpacity,
                        drawSize = defaultOverlays.drawSize,
                        drawEraser = false,
                        shapeTemplate = defaultOverlays.shapeTemplate,
                        stickerTemplate = defaultOverlays.stickerTemplate
                    )
                )
            )
        }
    }
}

/**
 * Canvas-only navigation. This state is deliberately separate from [EditorState], so zoom and pan
 * can never change rendered pixels, exported dimensions, history, or full-resolution output.
 */
@Immutable
data class EditorViewportState(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
) {
    fun transformBy(
        zoomChange: Float,
        panXChange: Float,
        panYChange: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        fittedImageWidth: Float,
        fittedImageHeight: Float,
        focusX: Float = viewportWidth / 2f,
        focusY: Float = viewportHeight / 2f
    ): EditorViewportState {
        if (
            viewportWidth <= 0f || viewportHeight <= 0f ||
            fittedImageWidth <= 0f || fittedImageHeight <= 0f
        ) return this

        if (!zoomChange.isFinite() || !panXChange.isFinite() || !panYChange.isFinite() ||
            !scale.isFinite() || scale <= 0f) return this
        val nextScale = (scale * zoomChange).coerceIn(MIN_SCALE, MAX_SCALE)
        // Allow repositioning even below fit, but keep at least half of the photo reachable.
        val maximumX = max(viewportWidth / 4f, (fittedImageWidth * nextScale - viewportWidth) / 2f)
        val maximumY = max(viewportHeight / 4f, (fittedImageHeight * nextScale - viewportHeight) / 2f)
        val ratio = nextScale / scale
        return EditorViewportState(
            scale = nextScale,
            offsetX = (offsetX * ratio + (focusX - viewportWidth / 2f) * (1f - ratio) + panXChange)
                .coerceIn(-maximumX, maximumX),
            offsetY = (offsetY * ratio + (focusY - viewportHeight / 2f) * (1f - ratio) + panYChange)
                .coerceIn(-maximumY, maximumY)
        )
    }

    fun toggleZoom(
        focusX: Float,
        focusY: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        fittedImageWidth: Float,
        fittedImageHeight: Float
    ): EditorViewportState {
        if (kotlin.math.abs(scale - 1f) > SCALE_EPSILON) return EditorViewportState()
        val focusPanX = (viewportWidth / 2f - focusX) * (DOUBLE_TAP_SCALE - 1f)
        val focusPanY = (viewportHeight / 2f - focusY) * (DOUBLE_TAP_SCALE - 1f)
        return transformBy(
            zoomChange = DOUBLE_TAP_SCALE,
            panXChange = focusPanX,
            panYChange = focusPanY,
            viewportWidth = viewportWidth,
            viewportHeight = viewportHeight,
            fittedImageWidth = fittedImageWidth,
            fittedImageHeight = fittedImageHeight
        )
    }

    companion object {
        const val MIN_SCALE = 0.4f
        const val MAX_SCALE = 35f
        const val DOUBLE_TAP_SCALE = 2.5f
        private const val SCALE_EPSILON = 0.001f
    }
}

@Immutable
data class EditorRenderFrame<out Output : Any>(
    val revision: Long,
    val output: Output,
    val durationMillis: Long
)

@Immutable
data class EditorRenderLatencySnapshot(
    val sampleCount: Int,
    val p50Millis: Long,
    val p95Millis: Long,
    val maximumMillis: Long
)

/** Small fixed-size latency history used for deterministic editor diagnostics. */
class EditorRenderLatencyTracker(
    private val capacity: Int = 64
) {
    private val samples = ArrayDeque<Long>(capacity)

    init {
        require(capacity > 0) { "Latency capacity must be positive" }
    }

    @Synchronized
    fun record(durationMillis: Long) {
        if (samples.size == capacity) samples.removeFirst()
        samples.addLast(durationMillis.coerceAtLeast(0L))
    }

    @Synchronized
    fun snapshot(): EditorRenderLatencySnapshot {
        if (samples.isEmpty()) return EditorRenderLatencySnapshot(0, 0L, 0L, 0L)
        val ordered = samples.sorted()
        fun percentile(value: Int): Long {
            val index = (ceil(value / 100.0 * ordered.size).toInt() - 1)
                .coerceIn(0, ordered.lastIndex)
            return ordered[index]
        }
        return EditorRenderLatencySnapshot(
            sampleCount = ordered.size,
            p50Millis = percentile(50),
            p95Millis = percentile(95),
            maximumMillis = ordered.last()
        )
    }
}

/**
 * A single-consumer render queue. By default new submissions cancel obsolete cooperative work
 * and reject obsolete revisions. Continuous live mode completes the current frame and conflates
 * pending input, publishing increasing revisions without starvation; clear/close invalidate epochs.
 * [dispose] owns only rejected/unpublished outputs. A published output is transferred to [onFrame].
 * Displayed Android bitmaps must be released by dropping UI references rather than calling
 * `Bitmap.recycle()`, because Compose/native drawing may still be reading the prior frame.
 */
class LatestEditorRenderPipeline<Input : Any, Output : Any>(
    scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val continuous: Boolean = false,
    private val render: suspend (Input) -> Output,
    private val dispose: (Output) -> Unit = {},
    private val onFrame: (EditorRenderFrame<Output>) -> Unit = {},
    private val onError: (Throwable) -> Unit = {},
    private val latencyTracker: EditorRenderLatencyTracker = EditorRenderLatencyTracker()
) : Closeable {
    private data class Request<Input : Any>(val revision: Long, val input: Input, val epoch: Long, val submittedNanos: Long = System.nanoTime())

    private val revision = AtomicLong(0L)
    private val epoch = AtomicLong(0L)
    private val requests = MutableStateFlow<Request<Input>?>(null)
    private val mutableLatestFrame = MutableStateFlow<EditorRenderFrame<Output>?>(null)
    val latestFrame: StateFlow<EditorRenderFrame<Output>?> = mutableLatestFrame.asStateFlow()

    private val renderJob: Job = scope.launch {
        val consume: suspend (Request<Input>?) -> Unit = consume@{ request ->
            request ?: return@consume
            val startedNanos = System.nanoTime()
            var completedOutput: Output? = null
            val output = try {
                withContext(dispatcher) {
                    render(request.input).also { completedOutput = it }
                }
            } catch (cancelled: CancellationException) {
                EditorPerformanceTelemetry.count("render_cancelled")
                completedOutput?.let(dispose)
                throw cancelled
            } catch (error: Exception) {
                completedOutput?.let(dispose)
                if (request.revision == revision.get()) onError(error)
                return@consume
            }
            if (request.epoch != epoch.get() || (!continuous && request.revision != revision.get())) {
                EditorPerformanceTelemetry.count("stale_disposed")
                dispose(output)
                return@consume
            }
            val durationMillis = ((System.nanoTime() - startedNanos) / 1_000_000L).coerceAtLeast(0L)
            latencyTracker.record(durationMillis)
            val frame = EditorRenderFrame(request.revision, output, durationMillis)
            mutableLatestFrame.value = frame
            onFrame(frame)
            EditorPerformanceTelemetry.sample("preview_publish", System.nanoTime() - request.submittedNanos)
        }
        // Live feedback completes one frame while the StateFlow conflates pending samples. This
        // prevents cancellation starvation on slower CPUs. A single consumer guarantees increasing
        // revisions; clear/source boundaries invalidate all in-flight results using the epoch.
        if (continuous) requests.collect(consume) else requests.collectLatest(consume)
    }

    fun submit(input: Input): Long {
        val nextRevision = revision.incrementAndGet()
        requests.value = Request(nextRevision, input, epoch.get())
        return nextRevision
    }

    fun clear() {
        epoch.incrementAndGet()
        revision.incrementAndGet()
        requests.value = null
        mutableLatestFrame.value = null
    }

    fun latencySnapshot(): EditorRenderLatencySnapshot = latencyTracker.snapshot()

    override fun close() {
        epoch.incrementAndGet()
        revision.incrementAndGet()
        requests.value = null
        mutableLatestFrame.value = null
        renderJob.cancel()
    }
}
