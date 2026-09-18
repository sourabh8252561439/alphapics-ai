package com.example.editor

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class LatestEditorRenderPipelineTest {

    @Test fun `clear invalidates continuous in flight output and disposes it`() = runTest {
        val discarded = mutableListOf<Int>()
        val pipeline = LatestEditorRenderPipeline<Int, Int>(this,
            dispatcher = StandardTestDispatcher(testScheduler), continuous = true,
            render = { kotlinx.coroutines.delay(40); it }, dispose = { discarded += it })
        pipeline.submit(1); runCurrent(); pipeline.clear(); advanceUntilIdle()
        assertEquals(listOf(1), discarded)
        assertNull(pipeline.latestFrame.value)
        pipeline.submit(2); advanceUntilIdle()
        assertEquals(2, pipeline.latestFrame.value?.output)
        pipeline.close()
    }

    @Test fun `continuous worker makes progress during faster input and ends at newest sample`() = runTest {
        val frames = mutableListOf<Int>()
        val pipeline = LatestEditorRenderPipeline<Int, Int>(this,
            dispatcher = StandardTestDispatcher(testScheduler), continuous = true,
            render = { kotlinx.coroutines.delay(40); it }, onFrame = { frames += it.output })
        repeat(40) { pipeline.submit(it); advanceTimeBy(5) }
        assertTrue("Rendering must not starve until release", frames.isNotEmpty())
        advanceUntilIdle()
        assertEquals(39, frames.last())
        assertEquals(frames.distinct().sorted(), frames)
        pipeline.close()
    }

    @Test
    fun `failed render reports error and the next request still publishes`() = runTest {
        val errors = mutableListOf<String?>()
        val pipeline = LatestEditorRenderPipeline<Int, Int>(this,
            dispatcher = StandardTestDispatcher(testScheduler),
            render = { check(it != 1) { "invalid preview" }; it },
            onError = { errors += it.message })
        pipeline.submit(1)
        advanceUntilIdle()
        assertEquals(listOf("invalid preview"), errors)
        assertNull(pipeline.latestFrame.value)
        pipeline.submit(2)
        advanceUntilIdle()
        assertEquals(2, pipeline.latestFrame.value?.output)
        pipeline.close()
    }

    @Test
    fun `rapid requests publish only the latest completed preview`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val published = mutableListOf<Int>()
        val pipeline = LatestEditorRenderPipeline<Int, Int>(
            scope = this,
            dispatcher = dispatcher,
            render = { input ->
                kotlinx.coroutines.delay(25)
                input
            },
            onFrame = { frame -> published += frame.output }
        )

        pipeline.submit(0)
        runCurrent()
        repeat(50) { pipeline.submit(it + 1) }
        advanceUntilIdle()

        assertEquals(listOf(50), published)
        assertEquals(50, pipeline.latestFrame.value?.output)
        pipeline.close()
    }

    @Test
    fun `obsolete non cooperative result is rejected and disposed`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val discarded = mutableListOf<Int>()
        val pipeline = LatestEditorRenderPipeline<Int, Int>(
            scope = this,
            dispatcher = dispatcher,
            render = { input ->
                if (input == 1) {
                    withContext(NonCancellable) { kotlinx.coroutines.delay(100) }
                }
                input
            },
            dispose = discarded::add
        )

        pipeline.submit(1)
        runCurrent()
        pipeline.submit(2)
        advanceTimeBy(100)
        advanceUntilIdle()

        assertEquals(listOf(1), discarded)
        assertEquals(2, pipeline.latestFrame.value?.output)
        pipeline.close()
    }

    @Test
    fun `clear prevents an in flight frame from becoming visible`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val pipeline = LatestEditorRenderPipeline<Int, Int>(
            scope = this,
            dispatcher = dispatcher,
            render = { input ->
                kotlinx.coroutines.delay(30)
                input
            }
        )

        pipeline.submit(7)
        runCurrent()
        pipeline.clear()
        advanceUntilIdle()

        assertNull(pipeline.latestFrame.value)
        pipeline.close()
    }

    @Test
    fun `input state remains immediate while preview rendering is independent`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val session = EditorSession()
        val pipeline = LatestEditorRenderPipeline<EditorState, EditorState>(
            scope = this,
            dispatcher = dispatcher,
            render = { input ->
                kotlinx.coroutines.delay(250)
                input
            }
        )

        session.updateWorkingState { state ->
            state.copy(light = state.light.copy(exposure = 37f))
        }
        pipeline.submit(session.workingState)

        assertEquals(37f, session.workingState.light.exposure, 0.01f)
        assertNull(pipeline.latestFrame.value)
        advanceTimeBy(249)
        assertNull(pipeline.latestFrame.value)
        advanceUntilIdle()
        assertEquals(37f, pipeline.latestFrame.value?.output?.light?.exposure ?: 0f, 0.01f)
        pipeline.close()
    }

    @Test
    fun `latency tracker reports bounded p50 and p95 samples`() {
        val tracker = EditorRenderLatencyTracker(capacity = 5)
        listOf(10L, 20L, 30L, 40L, 50L, 60L).forEach(tracker::record)

        val snapshot = tracker.snapshot()

        assertEquals(5, snapshot.sampleCount)
        assertEquals(40L, snapshot.p50Millis)
        assertEquals(60L, snapshot.p95Millis)
        assertTrue(snapshot.maximumMillis >= snapshot.p95Millis)
    }
}
