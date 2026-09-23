package com.example

import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test

class UiReadyStartupTest {
    @Test fun `optional startup waits for UI readiness and does not repeat after recreation`() {
        var starts = 0
        val startup = UiReadyStartup { starts++ }
        assertEquals(0, starts)
        repeat(5) { startup.onUiReady() }
        assertEquals(1, starts)
    }

    @Test fun `concurrent readiness signals start optional work exactly once`() {
        val starts = AtomicInteger()
        val startup = UiReadyStartup { starts.incrementAndGet() }
        val executor = Executors.newFixedThreadPool(4)
        try {
            val tasks = (1..20).map { executor.submit { startup.onUiReady() } }
            tasks.forEach { it.get(5, TimeUnit.SECONDS) }
            assertEquals(1, starts.get())
        } finally {
            executor.shutdownNow()
        }
    }
}
