package com.example.editor

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Debug
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.BuildConfig
import java.util.concurrent.atomic.AtomicLong

/** Debug-only measurements of real callbacks, completed renders and Android window frames. */
object EditorPerformanceTelemetry {
    private const val CAPACITY = 600
    private val samples = LinkedHashMap<String, ArrayDeque<Long>>()
    private val counts = LinkedHashMap<String, Long>()
    private var peakHeapBytes = 0L
    private var peakNativeBytes = 0L
    private val lastInput = AtomicLong(0)

    fun input() { if (BuildConfig.DEBUG) lastInput.set(System.nanoTime()) }
    fun inputAgeNanos(): Long = lastInput.get().let { if (it == 0L) 0L else System.nanoTime() - it }

    @Synchronized fun sample(name: String, nanos: Long) {
        if (!BuildConfig.DEBUG) return
        val buffer = samples.getOrPut(name) { ArrayDeque() }
        if (buffer.size == CAPACITY) buffer.removeFirst()
        buffer.addLast(nanos.coerceAtLeast(0))
        val runtime = Runtime.getRuntime()
        peakHeapBytes = maxOf(peakHeapBytes, runtime.totalMemory() - runtime.freeMemory())
    }

    @Synchronized fun count(name: String) {
        if (BuildConfig.DEBUG) counts[name] = (counts[name] ?: 0) + 1
    }

    @Synchronized fun report(): String = buildString {
        append("host=${android.os.Build.MODEL} ")
        samples.forEach { (name, buffer) ->
            val sorted = buffer.sorted()
            if (sorted.isNotEmpty()) {
                fun p(f: Double) = sorted[(kotlin.math.ceil(sorted.size*f).toInt()-1).coerceIn(0,sorted.lastIndex)]/1_000_000.0
                append("$name{n=${sorted.size},p50_ms=${p(.5)},p95_ms=${p(.95)}} ")
            }
        }
        append("counts=$counts peak_java_bytes=$peakHeapBytes peak_native_bytes=$peakNativeBytes")
    }

    fun observe(window: Window): () -> Unit {
        if (!BuildConfig.DEBUG) return {}
        val thread = HandlerThread("AlphaPics-frame-metrics").apply { start() }
        val listener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
            sample("window_frame", metrics.getMetric(FrameMetrics.TOTAL_DURATION))
            if (metrics.getMetric(FrameMetrics.TOTAL_DURATION) > 16_666_667L) count("frames_over_16_7ms")
            if (dropped > 0) count("frame_metrics_callbacks_dropped")
            synchronized(this) { peakNativeBytes = maxOf(peakNativeBytes, Debug.getNativeHeapAllocatedSize()) }
        }
        window.addOnFrameMetricsAvailableListener(listener, Handler(thread.looper))
        return {
            window.removeOnFrameMetricsAvailableListener(listener)
            thread.quitSafely()
            Log.i("AlphaPicsPerformance", report())
        }
    }
}

@Composable
fun ObserveEditorPerformance() {
    val context = LocalContext.current
    DisposableEffect(context) {
        var candidate: Context? = context
        while (candidate is ContextWrapper && candidate !is Activity) {
            val next = candidate.baseContext
            if (candidate === next) break
            candidate = next
        }
        val release = (candidate as? Activity)?.window?.let(EditorPerformanceTelemetry::observe)
        onDispose { release?.invoke() }
    }
}
