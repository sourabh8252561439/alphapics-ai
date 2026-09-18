package com.example.video

import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class LocalVideoTransferTest {
    @Test fun `video output transfer copies exact bytes without intermediate encoding`() = runBlocking {
        val bytes = ByteArray(200_000) { (it * 31).toByte() }
        val output = ByteArrayOutputStream()
        copyLocalVideoOutput(ByteArrayInputStream(bytes), output)
        assertArrayEquals(bytes, output.toByteArray())
    }

    @Test fun `cancellation during read prevents further output writes`() = runBlocking {
        val output = ByteArrayOutputStream()
        val job = launch {
            val active = currentCoroutineContext()
            val input = object : ByteArrayInputStream(ByteArray(200_000)) {
                override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                    return super.read(buffer, offset, length).also { active.cancel() }
                }
            }
            copyLocalVideoOutput(input, output)
        }
        job.join()
        assertTrue(job.isCancelled)
        assertEquals(0, output.size())
    }
}
