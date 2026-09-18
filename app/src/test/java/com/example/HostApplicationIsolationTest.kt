package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ads.DailyTokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HostApplicationIsolationTest {
    @Test fun `host startup uses the test application and initializes real local token state`() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        assertEquals(AlphaPicsTestApplication::class.java, application.javaClass)
        val preferences = application.getSharedPreferences("daily_compression_token_state", Context.MODE_PRIVATE)
        assertTrue(preferences.contains("userDailyTokens"))
        assertEquals(DailyTokenManager.INITIAL_DAILY_TOKENS, DailyTokenManager.getAvailableTokens(application))
    }
}
