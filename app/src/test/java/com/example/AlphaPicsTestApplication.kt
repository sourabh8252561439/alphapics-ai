package com.example

import android.app.Application
import com.example.ads.DailyTokenManager

/**
 * Host tests retain local token initialization, but do not start the real Ads network runtime
 * or install the production process-restart handler into Gradle's JVM. SDK/device integration
 * is verified on Android; it cannot outlive a Robolectric sandbox safely.
 */
class AlphaPicsTestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DailyTokenManager.getAvailableTokens(this)
    }
}
