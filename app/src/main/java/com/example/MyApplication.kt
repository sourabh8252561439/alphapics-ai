package com.example

import android.app.Application
import android.content.Intent
import android.util.Log
import com.example.ads.DailyTokenManager
import com.example.ads.InterstitialAdManager
import com.example.ads.RewardedAdManager
import com.google.android.gms.ads.MobileAds
import kotlin.system.exitProcess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class MyApplication : Application() {
    private val adsStartup = UiReadyStartup {
        CoroutineScope(Dispatchers.IO).launch {
            // Initialization is optional startup work, not a first-frame dependency.
            MobileAds.initialize(this@MyApplication) {
                CoroutineScope(Dispatchers.Main).launch {
                    InterstitialAdManager.preload(this@MyApplication)
                    RewardedAdManager.preload(this@MyApplication)
                }
            }
        }
    }

    internal fun onUiReady() = adsStartup.onUiReady()

    override fun onCreate() {
        super.onCreate()

        // Refresh/initialize the local 24-hour token cycle at app launch. Every protected
        // compression path also re-checks this state before doing any work.
        DailyTokenManager.getAvailableTokens(this)

        // MainActivity requests optional ad warm-up after the first uncovered UI frame.
        // Token initialization above and all on-demand ad/reward behavior remain unchanged.

        // Set up the global UncaughtExceptionHandler
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                // Log the uncaught exception silently
                Log.e("MyApplication", "Uncaught exception on thread: ${thread.name}", throwable)

                // Perform a clean restart of the MainActivity dashboard
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Log.e("MyApplication", "Failed to restart MainActivity on crash", e)
            } finally {
                // Terminate the crashed process cleanly to prevent any standard crash dialogues or hangs
                android.os.Process.killProcess(android.os.Process.myPid())
                exitProcess(10)
            }
        }
    }
}

/** Process-owned, one-shot gate; Activity recreation must not duplicate optional startup. */
internal class UiReadyStartup(private val start: () -> Unit) {
    private val started = AtomicBoolean(false)

    fun onUiReady() {
        if (started.compareAndSet(false, true)) start()
    }
}
